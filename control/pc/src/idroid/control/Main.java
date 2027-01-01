package idroid.control;

import java.io.IOException;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Command-line entry point for encoding commands and decoding InternalWrite1 and reply frames. */
public final class Main {
    private static final long MIN_TIMEOUT_MILLIS = 1L;
    private static final long MAX_TIMEOUT_MILLIS = 60000L;
    private static final long MIN_WATCHDOG_MILLIS = 0L;
    private static final long MAX_WATCHDOG_MILLIS = 600000L;
    private static final String USAGE =
            "Usage:\n"
                    + "  encode <command-name>   show the frame bytes and confidence of a documented command\n"
                    + "  decode <hex bytes>      explain an InternalWrite1 frame field by field\n"
                    + "  reply <hex bytes>       explain an InternalWriteOk or InternalWriteErr reply frame\n"
                    + "  send <command> [--port <device>] [--timeout-ms <ms>] [--fail]\n"
                    + "                          send one write through the simulator or --port, and read the reply\n"
                    + "  run <script-file> [--keep-going] [--port <device>] [--log <file>] [--timeout-ms <ms>]\n"
                    + "                          send each command or raw hex frame in a script, one per line\n"
                    + "  serve [--port <tcp-port>] [--host <address>] [--serial <device>] [--log <file>] [--token <value>] [--timeout-ms <ms>] [--watchdog-ms <ms>]\n"
                    + "                          start the local HTTP bridge (default host 127.0.0.1; another host needs a token)\n"
                    + "  replay --log <file> [--from N] [--to N] [--delay-ms N] [--dry-run] [--keep-going] [--port <device>] [--timeout-ms <ms>]\n"
                    + "                          send the commands recorded in a JSON Lines command log again\n"
                    + "  doctor [--port <device>] [--json]\n"
                    + "                          check the Java runtime, platform, device path, bridge port, token and jar\n"
                    + "                          (--json prints one JSON object and no plain lines or summary)\n"
                    + "Examples:\n"
                    + "  encode GO_FORWARD\n"
                    + "  decode 13 41 01\n"
                    + "  decode \"13 41 01\"\n"
                    + "  reply 15\n"
                    + "  send encode:STAND_UP\n"
                    + "  send hex:13 49 04\n"
                    + "  send hex:13 49 04 --fail\n"
                    + "  send hex:13 49 04 --port /dev/rfcomm0\n"
                    + "  run script.txt\n"
                    + "  run script.txt --keep-going\n"
                    + "  run script.txt --port /dev/rfcomm0\n"
                    + "  run script.txt --log control-log.jsonl\n"
                    + "  serve\n"
                    + "  serve --port 8080\n"
                    + "  serve --port 8080 --serial /dev/rfcomm0\n"
                    + "  serve --port 8080 --log control-log.jsonl\n"
                    + "  serve --port 8080 --token my-token\n"
                    + "  serve --port 8080 --host 192.168.1.10 --token my-token\n"
                    + "  serve --port 8080 --watchdog-ms 30000\n"
                    + "  replay --log control-log.jsonl\n"
                    + "  replay --log control-log.jsonl --from 2 --to 4 --delay-ms 300\n"
                    + "  replay --log control-log.jsonl --dry-run\n"
                    + "  doctor\n"
                    + "  doctor --port /dev/rfcomm0\n"
                    + "  doctor --json\n";

    private Main() {
    }

    public static void main(String[] args) {
        int exitCode = run(args, System.out, System.err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    public static int run(String[] args, PrintStream out, PrintStream err) {
        if (args == null || args.length == 0) {
            err.println("Error: missing mode.");
            printUsage(err);
            return 2;
        }
        String mode = args[0];
        if ("encode".equals(mode)) {
            if (args.length != 2) {
                err.println("Error: encode needs exactly one command name.");
                printUsage(err);
                return 2;
            }
            try {
                Command command = CommandCatalog.requireByName(args[1]);
                out.print(formatEncode(command));
                return 0;
            } catch (ProtocolException e) {
                err.println("Error: " + e.getMessage());
                return 1;
            }
        }
        if ("decode".equals(mode)) {
            if (args.length < 2) {
                err.println("Error: decode needs hexadecimal bytes, for example: decode 13 41 01");
                printUsage(err);
                return 2;
            }
            try {
                String[] hexArgs = Arrays.copyOfRange(args, 1, args.length);
                byte[] raw = Hex.parse(hexArgs);
                InternalWrite1 frame = InternalWrite1.decode(raw);
                out.print(formatDecode(frame, raw));
                return 0;
            } catch (ProtocolException e) {
                err.println("Error: " + e.getMessage());
                return 1;
            }
        }
        if ("reply".equals(mode)) {
            if (args.length < 2) {
                err.println("Error: reply needs hexadecimal bytes, for example: reply 15");
                printUsage(err);
                return 2;
            }
            try {
                String[] hexArgs = Arrays.copyOfRange(args, 1, args.length);
                byte[] raw = Hex.parse(hexArgs);
                InternalWriteReply frame = InternalWriteReply.decode(raw);
                out.print(formatReply(frame, raw));
                return 0;
            } catch (ProtocolException e) {
                err.println("Error: " + e.getMessage());
                return 1;
            }
        }
        if ("send".equals(mode)) {
            return runSend(args, out, err);
        }
        if ("run".equals(mode)) {
            return runScriptMode(args, out, err);
        }
        if ("replay".equals(mode)) {
            return runReplayMode(args, out, err);
        }
        if ("serve".equals(mode)) {
            return runServeMode(args, out, err);
        }
        if ("doctor".equals(mode)) {
            return runDoctorMode(args, out, err);
        }
        err.println("Error: unknown mode: " + mode
                + " (expected encode, decode, reply, send, run, replay, serve, or doctor)");
        printUsage(err);
        return 2;
    }

    private static int runSend(String[] args, PrintStream out, PrintStream err) {
        if (args.length < 2) {
            err.println("Error: send needs a command, for example: send encode:STAND_UP or send hex:13 49 04");
            printUsage(err);
            return 2;
        }
        String spec = args[1];
        boolean hexMode;
        String firstValue;
        if (spec.startsWith("encode:")) {
            hexMode = false;
            firstValue = spec.substring("encode:".length());
        } else if (spec.startsWith("hex:")) {
            hexMode = true;
            firstValue = spec.substring("hex:".length());
        } else {
            err.println("Error: send needs encode:<command-name> or hex:<bytes>, got: " + spec);
            printUsage(err);
            return 2;
        }
        if (firstValue.isEmpty()) {
            err.println("Error: send needs a value after " + (hexMode ? "hex:" : "encode:"));
            printUsage(err);
            return 2;
        }
        List<String> hexTokens = new ArrayList<>();
        if (hexMode) {
            hexTokens.add(firstValue);
        }
        String port = null;
        boolean fail = false;
        Long timeoutMillis = null;
        for (int i = 2; i < args.length; i++) {
            String arg = args[i];
            if ("--port".equals(arg)) {
                if (port != null) {
                    err.println("Error: --port given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --port needs a device path, for example: --port /dev/rfcomm0");
                    printUsage(err);
                    return 2;
                }
                port = args[++i];
                if (port.isEmpty() || port.startsWith("--")) {
                    err.println("Error: --port needs a device path, for example: --port /dev/rfcomm0");
                    printUsage(err);
                    return 2;
                }
            } else if ("--timeout-ms".equals(arg)) {
                if (timeoutMillis != null) {
                    err.println(timeoutError("given more than once"));
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println(timeoutError("needs a whole number value"));
                    return 2;
                }
                String value = args[++i];
                if (value.isEmpty()) {
                    err.println(timeoutError("needs a whole number value"));
                    return 2;
                }
                long parsed = parseTimeoutMillis(value, err);
                if (parsed == 0L) {
                    return 2;
                }
                timeoutMillis = parsed;
            } else if ("--fail".equals(arg)) {
                fail = true;
            } else if (arg.startsWith("--")) {
                err.println("Error: unknown send option: " + arg);
                printUsage(err);
                return 2;
            } else if (hexMode) {
                hexTokens.add(arg);
            } else {
                err.println("Error: encode: takes a command name and no extra argument: " + arg);
                printUsage(err);
                return 2;
            }
        }
        if (fail && port != null) {
            err.println("Error: --fail only works with the offline simulator and cannot be used with --port.");
            printUsage(err);
            return 2;
        }
        long timeout = timeoutMillis == null ? StreamLink.DEFAULT_TIMEOUT_MILLIS : timeoutMillis;
        InternalWrite1 frame;
        String commandName;
        try {
            if (hexMode) {
                byte[] raw = Hex.parse(hexTokens.toArray(new String[0]));
                frame = InternalWrite1.decode(raw);
                Optional<Command> match = CommandCatalog.findByFrame(raw);
                commandName = match.isPresent()
                        ? match.get().name()
                        : "none (valid InternalWrite1 frame, not one of the eight documented commands)";
            } else {
                Command command = CommandCatalog.requireByName(firstValue);
                frame = command.frame();
                commandName = command.name();
            }
        } catch (ProtocolException e) {
            err.println("Error: " + e.getMessage());
            return 1;
        }
        Link link;
        if (port != null) {
            try {
                link = StreamLink.openSerial(port, timeout);
            } catch (IOException e) {
                err.println("Error: cannot open serial device " + port + ": " + e.getMessage());
                return 1;
            }
        } else {
            SimulatedLink simulator = new SimulatedLink();
            if (fail) {
                simulator.failNext();
            }
            link = simulator;
        }
        try {
            RobotSession session = new RobotSession(link);
            InternalWriteReply reply = session.write(frame);
            out.print(formatSend(commandName, frame.encode(), reply, session, port));
            return reply.ok() ? 0 : 1;
        } catch (ProtocolException e) {
            err.println("Error: " + e.getMessage());
            return 1;
        } finally {
            link.close();
        }
    }

    private static int runScriptMode(String[] args, PrintStream out, PrintStream err) {
        String file = null;
        String port = null;
        String logFile = null;
        boolean keepGoing = false;
        Long timeoutMillis = null;
        for (int i = 1; i < args.length; i++) {
            String arg = args[i];
            if ("--keep-going".equals(arg)) {
                keepGoing = true;
            } else if ("--log".equals(arg)) {
                if (logFile != null) {
                    err.println("Error: --log given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --log needs a file path, for example: --log control-log.jsonl");
                    printUsage(err);
                    return 2;
                }
                logFile = args[++i];
                if (logFile.isEmpty() || logFile.startsWith("--")) {
                    err.println("Error: --log needs a file path, for example: --log control-log.jsonl");
                    printUsage(err);
                    return 2;
                }
            } else if ("--port".equals(arg)) {
                if (port != null) {
                    err.println("Error: --port given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --port needs a device path, for example: --port /dev/rfcomm0");
                    printUsage(err);
                    return 2;
                }
                port = args[++i];
                if (port.isEmpty() || port.startsWith("--")) {
                    err.println("Error: --port needs a device path, for example: --port /dev/rfcomm0");
                    printUsage(err);
                    return 2;
                }
            } else if ("--timeout-ms".equals(arg)) {
                if (timeoutMillis != null) {
                    err.println(timeoutError("given more than once"));
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println(timeoutError("needs a whole number value"));
                    return 2;
                }
                String value = args[++i];
                if (value.isEmpty()) {
                    err.println(timeoutError("needs a whole number value"));
                    return 2;
                }
                long parsed = parseTimeoutMillis(value, err);
                if (parsed == 0L) {
                    return 2;
                }
                timeoutMillis = parsed;
            } else if (arg.startsWith("--")) {
                err.println("Error: unknown run option: " + arg);
                printUsage(err);
                return 2;
            } else if (file == null) {
                file = arg;
            } else {
                err.println("Error: run takes exactly one script file.");
                printUsage(err);
                return 2;
            }
        }
        if (file == null) {
            err.println("Error: run needs a script file, for example: run script.txt");
            printUsage(err);
            return 2;
        }
        long timeout = timeoutMillis == null ? StreamLink.DEFAULT_TIMEOUT_MILLIS : timeoutMillis;
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(file), StandardCharsets.UTF_8);
        } catch (IOException | InvalidPathException e) {
            err.println("Error: cannot read script file " + file + ": " + e.getMessage());
            return 1;
        }
        CommandLog commandLog = null;
        if (logFile != null) {
            try {
                commandLog = new CommandLog(Path.of(logFile), err);
            } catch (InvalidPathException e) {
                err.println("Error: invalid --log file path: " + logFile);
                printUsage(err);
                return 2;
            }
        }
        Link link;
        if (port != null) {
            try {
                link = StreamLink.openSerial(port, timeout);
            } catch (IOException e) {
                err.println("Error: cannot open serial device " + port + ": " + e.getMessage());
                return 1;
            }
        } else {
            link = new SimulatedLink();
        }
        try {
            RobotSession session = new RobotSession(link, commandLog);
            ScriptRunner.Result result = ScriptRunner.runLines(lines, session, keepGoing, out, err);
            return result.clean() ? 0 : 1;
        } finally {
            link.close();
        }
    }

    private static int runReplayMode(String[] args, PrintStream out, PrintStream err) {
        String logFile = null;
        String port = null;
        Integer from = null;
        Integer to = null;
        Long delayMs = null;
        boolean dryRun = false;
        boolean keepGoing = false;
        Long timeoutMillis = null;
        for (int i = 1; i < args.length; i++) {
            String arg = args[i];
            if ("--dry-run".equals(arg)) {
                dryRun = true;
            } else if ("--keep-going".equals(arg)) {
                keepGoing = true;
            } else if ("--log".equals(arg)) {
                if (logFile != null) {
                    err.println("Error: --log given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --log needs a file path, for example: --log control-log.jsonl");
                    printUsage(err);
                    return 2;
                }
                logFile = args[++i];
                if (logFile.isEmpty() || logFile.startsWith("--")) {
                    err.println("Error: --log needs a file path, for example: --log control-log.jsonl");
                    printUsage(err);
                    return 2;
                }
            } else if ("--port".equals(arg)) {
                if (port != null) {
                    err.println("Error: --port given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --port needs a device path, for example: --port /dev/rfcomm0");
                    printUsage(err);
                    return 2;
                }
                port = args[++i];
                if (port.isEmpty() || port.startsWith("--")) {
                    err.println("Error: --port needs a device path, for example: --port /dev/rfcomm0");
                    printUsage(err);
                    return 2;
                }
            } else if ("--timeout-ms".equals(arg)) {
                if (timeoutMillis != null) {
                    err.println(timeoutError("given more than once"));
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println(timeoutError("needs a whole number value"));
                    return 2;
                }
                String value = args[++i];
                if (value.isEmpty()) {
                    err.println(timeoutError("needs a whole number value"));
                    return 2;
                }
                long parsed = parseTimeoutMillis(value, err);
                if (parsed == 0L) {
                    return 2;
                }
                timeoutMillis = parsed;
            } else if ("--from".equals(arg)) {
                if (from != null) {
                    err.println("Error: --from given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --from needs a positive integer, for example: --from 2");
                    printUsage(err);
                    return 2;
                }
                String value = args[++i];
                if (value.isEmpty() || value.startsWith("--")) {
                    err.println("Error: --from needs a positive integer, for example: --from 2");
                    printUsage(err);
                    return 2;
                }
                int parsed;
                try {
                    parsed = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    err.println("Error: --from needs a positive integer, got: " + value);
                    printUsage(err);
                    return 2;
                }
                if (parsed < 1) {
                    err.println("Error: --from must be 1 or more, got: " + parsed);
                    printUsage(err);
                    return 2;
                }
                from = parsed;
            } else if ("--to".equals(arg)) {
                if (to != null) {
                    err.println("Error: --to given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --to needs a positive integer, for example: --to 3");
                    printUsage(err);
                    return 2;
                }
                String value = args[++i];
                if (value.isEmpty() || value.startsWith("--")) {
                    err.println("Error: --to needs a positive integer, for example: --to 3");
                    printUsage(err);
                    return 2;
                }
                int parsed;
                try {
                    parsed = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    err.println("Error: --to needs a positive integer, got: " + value);
                    printUsage(err);
                    return 2;
                }
                if (parsed < 1) {
                    err.println("Error: --to must be 1 or more, got: " + parsed);
                    printUsage(err);
                    return 2;
                }
                to = parsed;
            } else if ("--delay-ms".equals(arg)) {
                if (delayMs != null) {
                    err.println("Error: --delay-ms given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --delay-ms needs an integer from 0 to "
                            + ReplayRunner.MAX_DELAY_MILLIS + ", for example: --delay-ms 300");
                    printUsage(err);
                    return 2;
                }
                String value = args[++i];
                if (value.isEmpty() || value.startsWith("--")) {
                    err.println("Error: --delay-ms needs an integer from 0 to "
                            + ReplayRunner.MAX_DELAY_MILLIS + ", for example: --delay-ms 300");
                    printUsage(err);
                    return 2;
                }
                long parsed;
                try {
                    parsed = Long.parseLong(value);
                } catch (NumberFormatException e) {
                    err.println("Error: --delay-ms needs an integer from 0 to "
                            + ReplayRunner.MAX_DELAY_MILLIS + ", got: " + value);
                    printUsage(err);
                    return 2;
                }
                if (parsed < 0 || parsed > ReplayRunner.MAX_DELAY_MILLIS) {
                    err.println("Error: --delay-ms must be between 0 and "
                            + ReplayRunner.MAX_DELAY_MILLIS + ", got: " + parsed);
                    printUsage(err);
                    return 2;
                }
                delayMs = parsed;
            } else if (arg.startsWith("--")) {
                err.println("Error: unknown replay option: " + arg);
                printUsage(err);
                return 2;
            } else {
                err.println("Error: replay takes no positional arguments, got: " + arg);
                printUsage(err);
                return 2;
            }
        }
        if (logFile == null) {
            err.println("Error: replay needs --log <file>, for example: replay --log control-log.jsonl");
            printUsage(err);
            return 2;
        }
        long timeout = timeoutMillis == null ? StreamLink.DEFAULT_TIMEOUT_MILLIS : timeoutMillis;
        List<String> lines;
        try {
            lines = Files.readAllLines(Path.of(logFile), StandardCharsets.UTF_8);
        } catch (IOException | InvalidPathException e) {
            String message = e.getMessage();
            err.println("Error: cannot read log file " + logFile + ": "
                    + (message == null || message.isEmpty() ? e.getClass().getSimpleName() : message));
            return 1;
        }
        ReplayRunner.ParsedLog parsed = ReplayRunner.parseLines(lines, err);
        List<ReplayRunner.Entry> selected;
        try {
            selected = ReplayRunner.select(parsed, from, to);
        } catch (ProtocolException e) {
            err.println("Error: " + e.getMessage());
            return 1;
        }
        long delay = delayMs == null ? 0L : delayMs;
        if (dryRun || selected.isEmpty()) {
            ReplayRunner.Result result = ReplayRunner.replay(selected, parsed.skipped(), null,
                    delay, keepGoing, dryRun, out, err);
            if (dryRun) {
                return 0;
            }
            return result.clean() ? 0 : 1;
        }
        Link link;
        if (port != null) {
            try {
                link = StreamLink.openSerial(port, timeout);
            } catch (IOException e) {
                err.println("Error: cannot open serial device " + port + ": " + e.getMessage());
                return 1;
            }
        } else {
            link = new SimulatedLink();
        }
        try {
            RobotSession session = new RobotSession(link);
            ReplayRunner.Result result = ReplayRunner.replay(selected, parsed.skipped(), session,
                    delay, keepGoing, false, out, err);
            return result.clean() ? 0 : 1;
        } finally {
            link.close();
        }
    }

    private static int runServeMode(String[] args, PrintStream out, PrintStream err) {
        int tcpPort = HttpBridge.DEFAULT_PORT;
        String hostArg = HttpBridge.LOOPBACK_ADDRESS;
        String serial = null;
        String logFile = null;
        String tokenArg = null;
        boolean portSeen = false;
        boolean hostSeen = false;
        boolean tokenSeen = false;
        Long timeoutMillis = null;
        Long watchdogMillis = null;
        for (int i = 1; i < args.length; i++) {
            String arg = args[i];
            if ("--port".equals(arg)) {
                if (portSeen) {
                    err.println("Error: --port given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --port needs a TCP port, for example: --port 8080");
                    printUsage(err);
                    return 2;
                }
                String value = args[++i];
                try {
                    tcpPort = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    err.println("Error: --port needs a numeric TCP port (0-65535), got: " + value);
                    printUsage(err);
                    return 2;
                }
                if (tcpPort < 0 || tcpPort > 65535) {
                    err.println("Error: --port out of range (0-65535): " + tcpPort);
                    printUsage(err);
                    return 2;
                }
                portSeen = true;
            } else if ("--host".equals(arg)) {
                if (hostSeen) {
                    err.println("Error: --host given more than once.");
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --host needs an address, for example: --host 127.0.0.1");
                    return 2;
                }
                hostArg = args[++i];
                if (hostArg.isEmpty() || hostArg.startsWith("--")) {
                    err.println("Error: --host needs a non-empty address, for example: --host 127.0.0.1");
                    return 2;
                }
                if (containsWhitespace(hostArg)) {
                    err.println("Error: --host must not contain spaces: " + hostArg);
                    return 2;
                }
                hostSeen = true;
            } else if ("--timeout-ms".equals(arg)) {
                if (timeoutMillis != null) {
                    err.println(timeoutError("given more than once"));
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println(timeoutError("needs a whole number value"));
                    return 2;
                }
                String value = args[++i];
                if (value.isEmpty()) {
                    err.println(timeoutError("needs a whole number value"));
                    return 2;
                }
                long parsed = parseTimeoutMillis(value, err);
                if (parsed == 0L) {
                    return 2;
                }
                timeoutMillis = parsed;
            } else if ("--watchdog-ms".equals(arg)) {
                if (watchdogMillis != null) {
                    err.println(watchdogError("given more than once"));
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println(watchdogError("needs a whole number value"));
                    return 2;
                }
                String value = args[++i];
                if (value.isEmpty()) {
                    err.println(watchdogError("needs a whole number value"));
                    return 2;
                }
                long parsed = parseWatchdogMillis(value, err);
                if (parsed < 0L) {
                    return 2;
                }
                watchdogMillis = parsed;
            } else if ("--serial".equals(arg)) {
                if (serial != null) {
                    err.println("Error: --serial given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --serial needs a device path, for example: --serial /dev/rfcomm0");
                    printUsage(err);
                    return 2;
                }
                serial = args[++i];
                if (serial.isEmpty() || serial.startsWith("--")) {
                    err.println("Error: --serial needs a device path, for example: --serial /dev/rfcomm0");
                    printUsage(err);
                    return 2;
                }
            } else if ("--log".equals(arg)) {
                if (logFile != null) {
                    err.println("Error: --log given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --log needs a file path, for example: --log control-log.jsonl");
                    printUsage(err);
                    return 2;
                }
                logFile = args[++i];
                if (logFile.isEmpty() || logFile.startsWith("--")) {
                    err.println("Error: --log needs a file path, for example: --log control-log.jsonl");
                    printUsage(err);
                    return 2;
                }
            } else if ("--token".equals(arg)) {
                if (tokenSeen) {
                    err.println("Error: --token given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --token needs a value, for example: --token my-token");
                    printUsage(err);
                    return 2;
                }
                tokenArg = args[++i];
                if (tokenArg.isEmpty() || tokenArg.startsWith("--")) {
                    err.println("Error: --token needs a value, for example: --token my-token");
                    printUsage(err);
                    return 2;
                }
                tokenSeen = true;
            } else if (arg.startsWith("--")) {
                err.println("Error: unknown serve option: " + arg);
                printUsage(err);
                return 2;
            } else {
                err.println("Error: serve takes no positional arguments, got: " + arg);
                printUsage(err);
                return 2;
            }
        }
        long timeout = timeoutMillis == null ? StreamLink.DEFAULT_TIMEOUT_MILLIS : timeoutMillis;
        long watchdog = watchdogMillis == null ? 0L : watchdogMillis;
        InetAddress bindAddress;
        try {
            bindAddress = InetAddress.getByName(hostArg);
        } catch (UnknownHostException e) {
            err.println("Error: --host cannot resolve " + hostArg + ": " + e.getMessage());
            return 2;
        }
        String token = tokenArg;
        if (!tokenSeen) {
            String envToken = System.getenv("IDROID_TOKEN");
            if (envToken != null && !envToken.isEmpty()) {
                token = envToken;
            }
        }
        String refusal = HttpBridge.startRefusal(bindAddress, token != null);
        if (refusal != null) {
            err.println(refusal);
            return 1;
        }
        CommandLog commandLog = null;
        if (logFile != null) {
            try {
                commandLog = new CommandLog(Path.of(logFile), err);
            } catch (InvalidPathException e) {
                err.println("Error: invalid --log file path: " + logFile);
                printUsage(err);
                return 2;
            }
        }
        Link link;
        if (serial != null) {
            try {
                link = StreamLink.openSerial(serial, timeout);
            } catch (IOException e) {
                err.println("Error: cannot open serial device " + serial + ": " + e.getMessage());
                return 1;
            }
        } else {
            link = new SimulatedLink();
        }
        HttpBridge bridge;
        try {
            bridge = new HttpBridge(link, serial == null ? HttpBridge.MODE_SIMULATOR
                    : HttpBridge.MODE_SERIAL, tcpPort, out, commandLog, token, err, bindAddress, timeout, serial,
                    watchdog);
        } catch (IOException e) {
            err.println("Error: cannot start HTTP server on " + bindAddress.getHostAddress()
                    + ":" + tcpPort + ": " + e.getMessage());
            return 1;
        }
        Runtime.getRuntime().addShutdownHook(new Thread(bridge::stop, "idroid-http-bridge-stop"));
        bridge.start();
        try {
            bridge.await();
            return 0;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            bridge.stop();
            return 0;
        }
    }

    private static int runDoctorMode(String[] args, PrintStream out, PrintStream err) {
        String port = null;
        boolean json = false;
        for (int i = 1; i < args.length; i++) {
            String arg = args[i];
            if ("--port".equals(arg)) {
                if (port != null) {
                    err.println("Error: --port given more than once.");
                    printUsage(err);
                    return 2;
                }
                if (i + 1 >= args.length) {
                    err.println("Error: --port needs a device path, for example: --port /dev/rfcomm0");
                    printUsage(err);
                    return 2;
                }
                port = args[++i];
                if (port.isEmpty() || port.startsWith("--")) {
                    err.println("Error: --port needs a device path, for example: --port /dev/rfcomm0");
                    printUsage(err);
                    return 2;
                }
            } else if ("--json".equals(arg)) {
                if (json) {
                    err.println("Error: --json given more than once.");
                    printUsage(err);
                    return 2;
                }
                json = true;
            } else if (arg.startsWith("--")) {
                err.println("Error: unknown doctor option: " + arg);
                printUsage(err);
                return 2;
            } else {
                err.println("Error: doctor takes no positional arguments, got: " + arg);
                printUsage(err);
                return 2;
            }
        }
        Doctor.Report report = Doctor.run(realDoctorEnvironment(port));
        if (json) {
            out.println(Doctor.toJson(report));
        } else {
            for (Doctor.Result result : report.results()) {
                out.println(result.line());
            }
            out.println(report.summary());
        }
        return report.exitCode();
    }

    private static Doctor.Environment realDoctorEnvironment(String port) {
        String osName = System.getProperty("os.name", "");
        String osArchitecture = System.getProperty("os.arch", "");
        String javaVersion = System.getProperty("java.specification.version", "");
        String token = System.getenv("IDROID_TOKEN");
        List<String> candidates = port == null ? findDeviceCandidates(osName) : List.of();
        return new Doctor.Environment(port, candidates, javaVersion, osName, osArchitecture,
                token, buildArtifactExists(), Main::canBindBridgePort);
    }

    static List<String> findDeviceCandidates(String osName) {
        List<String> found = new ArrayList<>();
        Path dev = Path.of("/dev");
        if (!Files.isDirectory(dev)) {
            return found;
        }
        boolean macOS = osName != null && osName.toLowerCase(Locale.ROOT).contains("mac");
        try (DirectoryStream<Path> entries = Files.newDirectoryStream(dev)) {
            for (Path entry : entries) {
                String name = entry.getFileName().toString();
                String lower = name.toLowerCase(Locale.ROOT);
                boolean rfcomm = name.startsWith("rfcomm");
                boolean macTty = macOS && name.startsWith("tty.") && lower.contains("rfcomm");
                if (rfcomm || macTty) {
                    found.add(entry.toString());
                }
            }
        } catch (IOException | SecurityException e) {
            return found;
        }
        found.sort(String::compareTo);
        return found;
    }

    static boolean buildArtifactExists() {
        if (Files.exists(Path.of("control", "pc", "build", "idroid-control.jar"))) {
            return true;
        }
        // When run from control/pc (the documented classpath commands), the
        // same jar is at build/idroid-control.jar.
        return Files.exists(Path.of("build", "idroid-control.jar"));
    }

    private static boolean canBindBridgePort() {
        try (ServerSocket socket = new ServerSocket()) {
            socket.bind(new InetSocketAddress(
                    InetAddress.getByName(HttpBridge.LOOPBACK_ADDRESS), HttpBridge.DEFAULT_PORT));
            return true;
        } catch (IOException | SecurityException e) {
            return false;
        }
    }

    private static long parseTimeoutMillis(String value, PrintStream err) {
        long parsed;
        try {
            parsed = Long.parseLong(value);
        } catch (NumberFormatException e) {
            err.println(timeoutError("must be a whole number, got: " + value));
            return 0L;
        }
        if (parsed < MIN_TIMEOUT_MILLIS || parsed > MAX_TIMEOUT_MILLIS) {
            err.println(timeoutError("out of range, got: " + parsed));
            return 0L;
        }
        return parsed;
    }

    private static String timeoutError(String detail) {
        return "Error: --timeout-ms " + detail + "; accepted range is 1 to 60000.";
    }

    private static long parseWatchdogMillis(String value, PrintStream err) {
        long parsed;
        try {
            parsed = Long.parseLong(value);
        } catch (NumberFormatException e) {
            err.println(watchdogError("must be a whole number, got: " + value));
            return -1L;
        }
        if (parsed < MIN_WATCHDOG_MILLIS || parsed > MAX_WATCHDOG_MILLIS) {
            err.println(watchdogError("out of range, got: " + parsed));
            return -1L;
        }
        return parsed;
    }

    private static String watchdogError(String detail) {
        return "Error: --watchdog-ms " + detail + "; accepted range is 0 to 600000.";
    }

    private static boolean containsWhitespace(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private static void printUsage(PrintStream err) {
        err.print(USAGE);
    }

    private static String formatEncode(Command command) {
        StringBuilder sb = new StringBuilder();
        sb.append("Command: ").append(command.name()).append('\n');
        sb.append("Bytes: ").append(Hex.format(command.encoded())).append('\n');
        sb.append("Fields: ").append(describeFields(command.frame())).append('\n');
        appendConfidence(sb, command);
        return sb.toString();
    }

    private static String formatDecode(InternalWrite1 frame, byte[] raw) {
        int type = raw[0] & 0xFF;
        int addressAndRegister = raw[1] & 0xFF;
        int value = raw[2] & 0xFF;
        StringBuilder sb = new StringBuilder();
        sb.append("Frame: ").append(Hex.format(raw)).append('\n');
        sb.append("Valid InternalWrite1 frame.\n");
        sb.append(String.format(Locale.ROOT,
                "  Byte 0: 0x%02X (%d) = ChunkType InternalWrite1: write one byte to an internal module register\n",
                type, type));
        sb.append(String.format(Locale.ROOT,
                "  Byte 1: 0x%02X = (InternalAddress %d (%s) << 5) | RegisterIndex %d\n",
                addressAndRegister, frame.module().address(), frame.module().label(), frame.registerIndex()));
        sb.append(String.format(Locale.ROOT,
                "          RegisterIndex range: %d-%d; InternalAddress range: %d-%d\n",
                InternalWrite1.REGISTER_INDEX_MIN, InternalWrite1.REGISTER_INDEX_MAX,
                Module.MIN_ADDRESS, Module.MAX_ADDRESS));
        sb.append(String.format(Locale.ROOT,
                "  Byte 2: 0x%02X (%d) = RegisterValue1 (range %d-%d)\n",
                value, value, InternalWrite1.REGISTER_VALUE_MIN, InternalWrite1.REGISTER_VALUE_MAX));
        Optional<Command> match = CommandCatalog.findByFrame(raw);
        if (match.isPresent()) {
            Command command = match.get();
            sb.append("Catalog command: ").append(command.name()).append('\n');
            appendConfidence(sb, command);
        } else {
            sb.append("Catalog command: none (valid frame, but not one of the eight documented commands)\n");
        }
        return sb.toString();
    }

    private static String formatReply(InternalWriteReply frame, byte[] raw) {
        int type = raw[0] & 0xFF;
        String name = frame.ok() ? "InternalWriteOk" : "InternalWriteErr";
        StringBuilder sb = new StringBuilder();
        sb.append("Frame: ").append(Hex.format(raw)).append('\n');
        sb.append("Valid ").append(name).append(" reply frame.\n");
        sb.append(String.format(Locale.ROOT,
                "  Byte 0: 0x%02X (%d) = ChunkType %s\n", type, type, name));
        sb.append("Direction: robot to PC (UP)\n");
        sb.append("Meaning: ").append(frame.ok()
                ? "the module accepted the I2C register write"
                : "the module refused the I2C register write").append('\n');
        sb.append("Fields: none; a reply carries no address, no register index, no value, and no error code\n");
        if (!frame.ok()) {
            sb.append("Failure reason: the frame does not say why the write failed.\n");
        }
        sb.append("Caveat: ").append(InternalWriteReply.CAVEAT).append('\n');
        return sb.toString();
    }

    private static String formatSend(String commandName, byte[] sent, InternalWriteReply reply,
                                     RobotSession session, String port) {
        StringBuilder sb = new StringBuilder();
        sb.append("Command: ").append(commandName).append('\n');
        sb.append("Bytes sent: ").append(Hex.format(sent)).append('\n');
        if (port == null) {
            sb.append("Transport: offline simulator (SimulatedLink)\n");
        } else {
            sb.append("Transport: serial device ").append(port)
                    .append(" (must already be paired and bound by the operating system)\n");
        }
        sb.append("Reply frame: ").append(Hex.format(reply.encode())).append('\n');
        sb.append("Reply: ").append(reply.ok() ? "InternalWriteOk" : "InternalWriteErr").append('\n');
        if (reply.ok()) {
            sb.append("Meaning: the module accepted the I2C register write\n");
        } else {
            sb.append("Meaning: the module refused the I2C register write; "
                    + "the frame does not say why the write failed\n");
        }
        sb.append("Session: ").append(session).append('\n');
        sb.append("Caveat: ").append(InternalWriteReply.CAVEAT).append('\n');
        if (port == null) {
            sb.append("Simulator caveat: ").append(SimulatedLink.CAVEAT).append('\n');
        }
        return sb.toString();
    }

    private static String describeFields(InternalWrite1 frame) {
        int type = InternalWrite1.CHUNK_TYPE;
        int addressAndRegister = (frame.module().address() << 5) | frame.registerIndex();
        return String.format(Locale.ROOT,
                "ChunkType %d (0x%02X, InternalWrite1), Byte 1 0x%02X = InternalAddress %d (%s), "
                        + "RegisterIndex %d, Byte 2 0x%02X = RegisterValue1 %d",
                type, type, addressAndRegister, frame.module().address(), frame.module().label(),
                frame.registerIndex(), frame.value(), frame.value());
    }

    private static void appendConfidence(StringBuilder sb, Command command) {
        sb.append("Confidence: ").append(command.confidence().label()).append('\n');
        sb.append("Confidence detail: ").append(command.confidenceDetail()).append('\n');
        sb.append("Caveat: ").append(Command.DISCLAIMER).append('\n');
    }
}
