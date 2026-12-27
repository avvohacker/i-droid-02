package idroid.control;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

/**
 * Local HTTP bridge for a {@link RobotSession}.
 *
 * <p>The server binds to 127.0.0.1 only and uses only the JDK module
 * {@code jdk.httpserver}. It uses the default {@link HttpServer} executor and a
 * synchronized handler, so requests are handled one at a time and two requests
 * never interleave on the link.</p>
 *
 * <p>Endpoints, all with {@code Content-Type: application/json}:
 * {@code GET /api/health}, {@code GET /api/commands} and
 * {@code POST /api/send}. Requests from a non-loopback address get HTTP 403.
 * Bad JSON, an unknown command, a frame that is not three bytes and a wrong
 * method get HTTP 400 with an error object and send no frame.</p>
 *
 * <p>There is no authentication. The bridge is a local convenience, not a
 * security boundary.</p>
 */
public final class HttpBridge {
    public static final int DEFAULT_PORT = 8080;
    public static final String LOOPBACK_ADDRESS = "127.0.0.1";
    public static final String MODE_SIMULATOR = "simulator";
    public static final String MODE_SERIAL = "serial";

    private final HttpServer server;
    private final Link link;
    private final RobotSession session;
    private final String mode;
    private final PrintStream log;
    private final CountDownLatch stopped = new CountDownLatch(1);
    private long framesSent;
    private boolean started;
    private boolean stopRequested;

    /**
     * Creates a bridge on 127.0.0.1. Port 0 lets the operating system pick a
     * free port. On failure, the supplied link is closed.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log) throws IOException {
        if (link == null) {
            throw new ProtocolException("link must not be null");
        }
        if (!MODE_SIMULATOR.equals(mode) && !MODE_SERIAL.equals(mode)) {
            throw new ProtocolException("mode must be simulator or serial");
        }
        if (port < 0 || port > 65535) {
            throw new ProtocolException("TCP port out of range (0-65535): " + port);
        }
        if (log == null) {
            throw new ProtocolException("log stream must not be null");
        }
        HttpServer created;
        try {
            created = HttpServer.create(new InetSocketAddress(LOOPBACK_ADDRESS, port), 0);
        } catch (IOException | RuntimeException e) {
            link.close();
            throw e;
        }
        this.server = created;
        this.link = link;
        this.session = new RobotSession(link);
        this.mode = mode;
        this.log = log;
        this.server.createContext("/", this::handle);
        this.server.setExecutor(null);
    }

    /** Creates a bridge backed by the offline simulator. */
    public static HttpBridge simulator(int port, PrintStream log) throws IOException {
        return new HttpBridge(new SimulatedLink(), MODE_SIMULATOR, port, log);
    }

    /** Creates a bridge backed by a serial device path. */
    public static HttpBridge serial(String devicePath, int port, PrintStream log) throws IOException {
        StreamLink serialLink = StreamLink.openSerial(devicePath);
        try {
            return new HttpBridge(serialLink, MODE_SERIAL, port, log);
        } catch (IOException | RuntimeException e) {
            serialLink.close();
            throw e;
        }
    }

    /** Returns the bound TCP port, including an ephemeral port chosen for port 0. */
    public int port() {
        return server.getAddress().getPort();
    }

    /** Returns the base URL, for example http://127.0.0.1:8080. */
    public String baseUrl() {
        return "http://" + LOOPBACK_ADDRESS + ":" + port();
    }

    /** Starts serving and prints the listening address once. */
    public synchronized void start() {
        if (stopRequested) {
            throw new IllegalStateException("bridge is stopped");
        }
        if (started) {
            return;
        }
        started = true;
        server.start();
        log.println("Listening on " + baseUrl());
        log.flush();
    }

    /** Stops the server, closes the link and releases any waiter. Safe to repeat. */
    public void stop() {
        boolean signal = false;
        synchronized (this) {
            if (!stopRequested) {
                stopRequested = true;
                signal = true;
                if (started) {
                    server.stop(0);
                }
                link.close();
            }
        }
        if (signal) {
            stopped.countDown();
        }
    }

    /** Waits until {@link #stop()} is called. */
    public void await() throws InterruptedException {
        stopped.await();
    }

    private synchronized void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        Response response;
        try {
            response = route(exchange, method, path);
        } catch (ProtocolException e) {
            response = new Response(500, errorJson(e.getMessage()));
        } catch (RuntimeException e) {
            response = new Response(500, errorJson("internal error: " + e.getMessage()));
        } catch (IOException e) {
            response = new Response(500, errorJson("I/O error: " + e.getMessage()));
        }
        try {
            log.println(method + " " + path + " -> " + response.status);
            log.flush();
            respond(exchange, response.status, response.json);
        } finally {
            exchange.close();
        }
    }

    private Response route(HttpExchange exchange, String method, String path) throws IOException {
        InetAddress remote = exchange.getRemoteAddress().getAddress();
        if (remote == null || !remote.isLoopbackAddress()) {
            return new Response(403, errorJson("requests must come from the loopback interface"));
        }
        if ("/api/health".equals(path)) {
            if (!"GET".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/health: " + method + "; expected GET"));
            }
            return new Response(200, healthJson());
        }
        if ("/api/commands".equals(path)) {
            if (!"GET".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/commands: " + method + "; expected GET"));
            }
            return new Response(200, commandsJson());
        }
        if ("/api/send".equals(path)) {
            if (!"POST".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/send: " + method + "; expected POST"));
            }
            return handleSend(exchange);
        }
        return new Response(404, errorJson("not found: " + path));
    }

    private Response handleSend(HttpExchange exchange) throws IOException {
        String body;
        try (InputStream in = exchange.getRequestBody()) {
            body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        Map<String, String> fields;
        try {
            fields = parseJsonObject(body);
        } catch (ProtocolException e) {
            return new Response(400, errorJson("bad JSON: " + e.getMessage()));
        }
        for (String key : fields.keySet()) {
            if (!"command".equals(key) && !"hex".equals(key)) {
                return new Response(400, errorJson("unknown field: " + key));
            }
        }
        String command = fields.get("command");
        String hex = fields.get("hex");
        if ((command == null) == (hex == null)) {
            return new Response(400, errorJson("body must contain exactly one of command or hex"));
        }
        InternalWrite1 frame;
        try {
            if (command != null) {
                frame = CommandCatalog.requireByName(command).frame();
            } else {
                frame = InternalWrite1.decode(Hex.parse(hex));
            }
        } catch (ProtocolException e) {
            return new Response(400, errorJson(e.getMessage()));
        }
        String sentHex = Hex.format(frame.encode());
        framesSent++;
        try {
            InternalWriteReply reply = session.write(frame);
            String replyCode = String.valueOf(reply.ok()
                    ? InternalWriteReply.CHUNK_TYPE_OK : InternalWriteReply.CHUNK_TYPE_ERR);
            String status = reply.ok() ? "ok" : "err";
            return new Response(200, "{\"sent\":" + quote(sentHex)
                    + ",\"reply\":" + quote(replyCode)
                    + ",\"status\":" + quote(status) + "}");
        } catch (LinkTimeoutException e) {
            return new Response(200, "{\"sent\":" + quote(sentHex)
                    + ",\"reply\":\"\",\"status\":\"timeout\"}");
        } catch (ProtocolException e) {
            return new Response(500, errorJson(e.getMessage()));
        }
    }

    private String healthJson() {
        return "{\"ok\":true,\"mode\":" + quote(mode) + ",\"main\":" + framesSent + "}";
    }

    private String commandsJson() {
        List<String> entries = new ArrayList<>();
        for (Command command : CommandCatalog.all()) {
            entries.add("{\"name\":" + quote(command.name())
                    + ",\"frame\":" + quote(Hex.format(command.encoded()))
                    + ",\"module\":" + quote(command.frame().module().label()) + "}");
        }
        return "[" + String.join(",", entries) + "]";
    }

    private static void respond(HttpExchange exchange, int status, String json) throws IOException {
        byte[] payload = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, payload.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(payload);
        }
    }

    private static String errorJson(String message) {
        return "{\"error\":" + quote(message == null ? "error" : message) + "}";
    }

    private static String quote(String value) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.append('"').toString();
    }

    private static Map<String, String> parseJsonObject(String text) {
        JsonParser parser = new JsonParser(text);
        Map<String, String> fields = parser.parseObject();
        parser.skipWhitespace();
        if (!parser.atEnd()) {
            throw new ProtocolException("unexpected trailing characters");
        }
        return fields;
    }

    private static final class Response {
        final int status;
        final String json;

        Response(int status, String json) {
            this.status = status;
            this.json = json;
        }
    }

    private static final class JsonParser {
        private final String text;
        private int pos;

        JsonParser(String text) {
            if (text == null) {
                throw new ProtocolException("body must not be null");
            }
            this.text = text;
        }

        Map<String, String> parseObject() {
            skipWhitespace();
            expect('{');
            Map<String, String> fields = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return fields;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                if (!peek('"')) {
                    throw new ProtocolException("value for \"" + key + "\" must be a JSON string");
                }
                String value = parseString();
                if (fields.put(key, value) != null) {
                    throw new ProtocolException("duplicate field: " + key);
                }
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                    continue;
                }
                if (peek('}')) {
                    pos++;
                    break;
                }
                throw new ProtocolException("expected ',' or '}' at position " + pos);
            }
            return fields;
        }

        String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < text.length()) {
                char c = text.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c < 0x20) {
                    throw new ProtocolException("control character in JSON string");
                }
                if (c == '\\') {
                    if (pos >= text.length()) {
                        throw new ProtocolException("unterminated escape in JSON string");
                    }
                    char escape = text.charAt(pos++);
                    switch (escape) {
                        case '"':
                            sb.append('"');
                            break;
                        case '\\':
                            sb.append('\\');
                            break;
                        case '/':
                            sb.append('/');
                            break;
                        case 'b':
                            sb.append('\b');
                            break;
                        case 'f':
                            sb.append('\f');
                            break;
                        case 'n':
                            sb.append('\n');
                            break;
                        case 'r':
                            sb.append('\r');
                            break;
                        case 't':
                            sb.append('\t');
                            break;
                        case 'u':
                            if (pos + 4 > text.length()) {
                                throw new ProtocolException("short unicode escape");
                            }
                            String digits = text.substring(pos, pos + 4);
                            try {
                                sb.append((char) Integer.parseInt(digits, 16));
                            } catch (NumberFormatException e) {
                                throw new ProtocolException("bad unicode escape");
                            }
                            pos += 4;
                            break;
                        default:
                            throw new ProtocolException("unsupported escape \\" + escape);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new ProtocolException("unterminated JSON string");
        }

        void skipWhitespace() {
            while (pos < text.length()) {
                char c = text.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                    pos++;
                } else {
                    break;
                }
            }
        }

        boolean peek(char c) {
            return pos < text.length() && text.charAt(pos) == c;
        }

        void expect(char c) {
            skipWhitespace();
            if (!peek(c)) {
                throw new ProtocolException("expected '" + c + "' at position " + pos);
            }
            pos++;
        }

        boolean atEnd() {
            return pos >= text.length();
        }
    }
}
