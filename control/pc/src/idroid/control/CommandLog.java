package idroid.control;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Appends one JSON object per line (JSON Lines) for every command written to a
 * link.
 *
 * <p>Each object has a UTC ISO-8601 timestamp, the command name when the caller
 * gave one, the exact command bytes as lowercase hexadecimal, and the outcome:
 * the reply byte as lowercase hexadecimal, or the error message. The log holds
 * raw command bytes only and their outcome; the file is plain local data and is
 * never uploaded.</p>
 *
 * <p>Parent directories are created on the first write. A log write failure
 * never aborts a command: the first failure prints one warning on the error
 * stream and later failures stay silent.</p>
 */
public final class CommandLog {
    public static final int DEFAULT_LIMIT = 50;
    public static final int MAX_LIMIT = 500;
    private static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.ROOT)
                    .withZone(ZoneOffset.UTC);

    private final Path path;
    private final PrintStream err;
    private boolean warned;

    /** Creates a log for one file; nothing is written until the first command. */
    public CommandLog(Path path, PrintStream err) {
        if (path == null) {
            throw new ProtocolException("log path must not be null");
        }
        if (err == null) {
            throw new ProtocolException("error stream must not be null");
        }
        this.path = path.toAbsolutePath().normalize();
        this.err = err;
    }

    /** Returns the absolute normalized file path. */
    public Path path() {
        return path;
    }

    /** Records a command that got a reply from the link. */
    public synchronized void recordReply(String commandName, byte[] bytes, InternalWriteReply reply) {
        if (reply == null) {
            recordError(commandName, bytes, "missing reply");
            return;
        }
        String replyHex = String.format(Locale.ROOT, "%02x", reply.encode()[0] & 0xFF);
        append(formatEntry(commandName, bytes, replyHex, null));
    }

    /** Records a command whose exchange failed with an error message. */
    public synchronized void recordError(String commandName, byte[] bytes, String errorMessage) {
        String message = errorMessage == null || errorMessage.isEmpty() ? "unknown error" : errorMessage;
        append(formatEntry(commandName, bytes, null, message));
    }

    /**
     * Returns the last entries as raw JSON object strings, oldest first. A
     * missing log file has no entries. Non-object lines are skipped.
     */
    public synchronized List<String> lastEntries(int limit) throws IOException {
        List<String> entries = new ArrayList<>();
        if (limit <= 0) {
            return entries;
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(path, StandardCharsets.UTF_8);
        } catch (NoSuchFileException e) {
            return entries;
        }
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.startsWith("{") && trimmed.endsWith("}") && trimmed.length() >= 2) {
                entries.add(trimmed);
            }
        }
        if (entries.size() <= limit) {
            return entries;
        }
        return new ArrayList<>(entries.subList(entries.size() - limit, entries.size()));
    }

    private void append(String line) {
        try {
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.writeString(path, line + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.WRITE, StandardOpenOption.APPEND);
        } catch (IOException | RuntimeException e) {
            if (!warned) {
                warned = true;
                err.println("Warning: cannot write command log " + path + ": " + describe(e));
                err.flush();
            }
        }
    }

    private static String formatEntry(String commandName, byte[] bytes, String replyHex,
                                      String errorMessage) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\"timestamp\":\"").append(TIMESTAMP_FORMAT.format(Instant.now())).append('"');
        if (commandName != null && !commandName.isEmpty()) {
            sb.append(",\"command\":").append(quote(commandName));
        }
        sb.append(",\"bytes\":").append(quote(lowerHex(bytes)));
        if (replyHex != null) {
            sb.append(",\"reply\":").append(quote(replyHex));
        } else {
            sb.append(",\"error\":").append(quote(errorMessage));
        }
        return sb.append('}').toString();
    }

    private static String lowerHex(byte[] bytes) {
        if (bytes == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format(Locale.ROOT, "%02x", b & 0xFF));
        }
        return sb.toString();
    }

    private static String describe(Throwable error) {
        String message = error.getMessage();
        return message == null || message.isEmpty() ? error.getClass().getSimpleName() : message;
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
}
