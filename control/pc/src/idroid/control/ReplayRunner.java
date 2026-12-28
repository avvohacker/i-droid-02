package idroid.control;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Replays commands from a JSON Lines command log through a
 * {@link RobotSession}.
 *
 * <p>Each physical file line is checked. A matching entry is a valid JSON
 * object with a string {@code bytes} field that passes {@link Hex#parse} and
 * {@link InternalWrite1#decode}. A line that is not valid JSON, lacks a
 * string {@code bytes} field or carries bytes that fail validation is skipped
 * with one warning on the error stream naming its physical line number.</p>
 *
 * <p>The from and to range is 1-based and inclusive over matching entries
 * only, so malformed lines do not take a number. The summary line is
 * {@code Summary: matched=..., sent=..., skipped=..., failed=...}. The runner
 * never opens a link itself; the caller supplies the {@link RobotSession} and
 * its {@link Link}. A dry run needs no session and prints what would be sent
 * without sending anything.</p>
 */
public final class ReplayRunner {
    public static final long MAX_DELAY_MILLIS = 5000L;

    private ReplayRunner() {
    }

    /** One valid log entry ready to replay. */
    public static final class Entry {
        private final int lineNumber;
        private final int entryNumber;
        private final InternalWrite1 frame;
        private final String commandName;

        private Entry(int lineNumber, int entryNumber, InternalWrite1 frame, String commandName) {
            this.lineNumber = lineNumber;
            this.entryNumber = entryNumber;
            this.frame = frame;
            this.commandName = commandName;
        }

        /** 1-based physical line number in the log file. */
        public int lineNumber() {
            return lineNumber;
        }

        /** 1-based position among matching entries only. */
        public int entryNumber() {
            return entryNumber;
        }

        public InternalWrite1 frame() {
            return frame;
        }

        /** Command name from the log entry, or null when absent. */
        public String commandName() {
            return commandName;
        }
    }

    /** All matching entries and the number of skipped lines. */
    public static final class ParsedLog {
        private final List<Entry> entries;
        private final long skipped;

        private ParsedLog(List<Entry> entries, long skipped) {
            this.entries = List.copyOf(entries);
            this.skipped = skipped;
        }

        public List<Entry> entries() {
            return entries;
        }

        public long skipped() {
            return skipped;
        }
    }

    /** Result of one replay. */
    public static final class Result {
        private final long matched;
        private final long sent;
        private final long skipped;
        private final long failed;
        private final boolean stopped;

        private Result(long matched, long sent, long skipped, long failed, boolean stopped) {
            this.matched = matched;
            this.sent = sent;
            this.skipped = skipped;
            this.failed = failed;
            this.stopped = stopped;
        }

        public long matched() {
            return matched;
        }

        public long sent() {
            return sent;
        }

        public long skipped() {
            return skipped;
        }

        public long failed() {
            return failed;
        }

        public boolean stopped() {
            return stopped;
        }

        /** True when the replay did not stop and no send failed. */
        public boolean clean() {
            return !stopped && failed == 0;
        }
    }

    /**
     * Parses all lines in order. Invalid lines get one warning each and are
     * skipped; valid lines become matching entries with a physical line number
     * and a 1-based matching-entry number.
     */
    public static ParsedLog parseLines(List<String> lines, PrintStream err) {
        if (lines == null) {
            throw new ProtocolException("log lines must not be null");
        }
        if (err == null) {
            throw new ProtocolException("error stream must not be null");
        }
        List<Entry> entries = new ArrayList<>();
        long skipped = 0;
        for (int index = 0; index < lines.size(); index++) {
            int lineNumber = index + 1;
            String raw = lines.get(index);
            try {
                ParsedLine parsed = parseLine(raw);
                entries.add(new Entry(lineNumber, entries.size() + 1, parsed.frame, parsed.commandName));
            } catch (ProtocolException e) {
                err.println("Warning: line " + lineNumber + ": skipped: " + e.getMessage());
                skipped++;
            } catch (RuntimeException e) {
                err.println("Warning: line " + lineNumber + ": skipped: " + describe(e));
                skipped++;
            }
        }
        err.flush();
        return new ParsedLog(entries, skipped);
    }

    /**
     * Selects matching entries with optional 1-based inclusive bounds; a null
     * bound defaults to the first entry or the last entry.
     */
    public static List<Entry> select(ParsedLog parsed, Integer from, Integer to) {
        if (parsed == null) {
            throw new ProtocolException("parsed log must not be null");
        }
        List<Entry> all = parsed.entries();
        int total = all.size();
        if (from != null && from < 1) {
            throw new ProtocolException("--from must be 1 or more, got: " + from);
        }
        if (to != null && to < 1) {
            throw new ProtocolException("--to must be 1 or more, got: " + to);
        }
        if (total == 0) {
            if (from == null && to == null) {
                return List.of();
            }
            throw new ProtocolException("requested range is out of range: log has no matching entries");
        }
        int first = from == null ? 1 : from;
        int last = to == null ? total : to;
        if (first > total) {
            throw new ProtocolException("--from " + first + " is out of range: log has "
                    + total + " matching " + entryWord(total));
        }
        if (last > total) {
            throw new ProtocolException("--to " + last + " is out of range: log has "
                    + total + " matching " + entryWord(total));
        }
        if (first > last) {
            throw new ProtocolException("--from " + first + " is after --to " + last);
        }
        return List.copyOf(all.subList(first - 1, last));
    }

    /**
     * Replays the selected entries. In a dry run no session is used and
     * nothing is sent; each line shows what would be sent. A negative or
     * oversized delay is rejected.
     */
    public static Result replay(List<Entry> selected, long skippedCount, RobotSession session,
                                long delayMillis, boolean keepGoing, boolean dryRun,
                                PrintStream out, PrintStream err) {
        if (selected == null) {
            throw new ProtocolException("selected entries must not be null");
        }
        if (out == null) {
            throw new ProtocolException("output stream must not be null");
        }
        if (err == null) {
            throw new ProtocolException("error stream must not be null");
        }
        if (delayMillis < 0 || delayMillis > MAX_DELAY_MILLIS) {
            throw new ProtocolException("delay between commands must be between 0 and "
                    + MAX_DELAY_MILLIS);
        }
        if (!dryRun && session == null && !selected.isEmpty()) {
            throw new ProtocolException("session must not be null unless --dry-run is used");
        }
        long sent = 0;
        long failed = 0;
        boolean stopped = false;
        boolean attemptedAny = false;
        for (Entry entry : selected) {
            String sentHex = Hex.format(entry.frame().encode());
            if (dryRun) {
                out.println("Line " + entry.lineNumber() + ": would send " + sentHex);
                continue;
            }
            if (attemptedAny && delayMillis > 0) {
                try {
                    Thread.sleep(delayMillis);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    err.println("Error: interrupted while waiting between commands");
                    stopped = true;
                    break;
                }
            }
            attemptedAny = true;
            sent++;
            try {
                InternalWriteReply reply = session.write(entry.frame());
                if (reply.ok()) {
                    out.println("Line " + entry.lineNumber() + ": sent " + sentHex + " -> Ok "
                            + InternalWriteReply.CHUNK_TYPE_OK);
                } else {
                    failed++;
                    out.println("Line " + entry.lineNumber() + ": sent " + sentHex + " -> Err "
                            + InternalWriteReply.CHUNK_TYPE_ERR);
                    if (!keepGoing) {
                        stopped = true;
                        break;
                    }
                }
            } catch (LinkTimeoutException e) {
                failed++;
                out.println("Line " + entry.lineNumber() + ": sent " + sentHex + " -> timeout");
                if (!keepGoing) {
                    stopped = true;
                    break;
                }
            } catch (ProtocolException e) {
                failed++;
                err.println("Error: line " + entry.lineNumber() + ": " + e.getMessage());
                if (!keepGoing) {
                    stopped = true;
                    break;
                }
            }
        }
        out.println(String.format(Locale.ROOT,
                "Summary: matched=%d, sent=%d, skipped=%d, failed=%d",
                selected.size(), sent, skippedCount, failed));
        out.flush();
        return new Result(selected.size(), sent, skippedCount, failed, stopped);
    }

    private static ParsedLine parseLine(String raw) {
        if (raw == null) {
            throw new ProtocolException("line is null");
        }
        String line = raw.trim();
        JsonParser parser = new JsonParser(line);
        ParsedObject object;
        try {
            object = parser.parseObject();
            parser.skipWhitespace();
            if (!parser.atEnd()) {
                throw new ProtocolException("unexpected trailing characters at position " + parser.position());
            }
        } catch (ProtocolException e) {
            throw new ProtocolException("not valid JSON: " + e.getMessage());
        }
        if (!object.bytesSeen) {
            throw new ProtocolException("missing \"bytes\" field");
        }
        if (!object.bytesIsString) {
            throw new ProtocolException("\"bytes\" field is not a string");
        }
        InternalWrite1 frame;
        try {
            byte[] rawBytes = Hex.parse(object.bytes);
            frame = InternalWrite1.decode(rawBytes);
        } catch (ProtocolException e) {
            throw new ProtocolException("bytes failed validation: " + e.getMessage());
        }
        return new ParsedLine(frame, object.command);
    }

    private static String entryWord(int count) {
        return count == 1 ? "entry" : "entries";
    }

    private static String describe(Throwable error) {
        String message = error.getMessage();
        return message == null || message.isEmpty() ? error.getClass().getSimpleName() : message;
    }

    private static final class ParsedLine {
        final InternalWrite1 frame;
        final String commandName;

        ParsedLine(InternalWrite1 frame, String commandName) {
            this.frame = frame;
            this.commandName = commandName;
        }
    }

    private static final class ParsedObject {
        final boolean bytesSeen;
        final boolean bytesIsString;
        final String bytes;
        final String command;

        ParsedObject(boolean bytesSeen, boolean bytesIsString, String bytes, String command) {
            this.bytesSeen = bytesSeen;
            this.bytesIsString = bytesIsString;
            this.bytes = bytes;
            this.command = command;
        }
    }

    private static final class JsonParser {
        private final String text;
        private int pos;

        JsonParser(String text) {
            this.text = text;
        }

        ParsedObject parseObject() {
            skipWhitespace();
            expect('{');
            boolean bytesSeen = false;
            boolean bytesIsString = false;
            String bytes = null;
            String command = null;
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return new ParsedObject(false, false, null, null);
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                if ("bytes".equals(key)) {
                    if (bytesSeen) {
                        throw new ProtocolException("duplicate \"bytes\" field");
                    }
                    bytesSeen = true;
                    if (peek('"')) {
                        bytes = parseString();
                        bytesIsString = true;
                    } else {
                        skipValue();
                        bytesIsString = false;
                    }
                } else if ("command".equals(key)) {
                    if (peek('"')) {
                        command = parseString();
                    } else {
                        skipValue();
                    }
                } else {
                    skipValue();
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
            return new ParsedObject(bytesSeen, bytesIsString, bytes, command);
        }

        private void skipValue() {
            skipWhitespace();
            if (pos >= text.length()) {
                throw new ProtocolException("unexpected end of JSON");
            }
            char c = text.charAt(pos);
            if (c == '"') {
                parseString();
            } else if (c == '{') {
                skipObject();
            } else if (c == '[') {
                skipArray();
            } else if (c == 't') {
                expectLiteral("true");
            } else if (c == 'f') {
                expectLiteral("false");
            } else if (c == 'n') {
                expectLiteral("null");
            } else if (c == '-' || isDigit(c)) {
                skipNumber();
            } else {
                throw new ProtocolException("invalid JSON value at position " + pos);
            }
        }

        private void skipObject() {
            expect('{');
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return;
            }
            while (true) {
                skipWhitespace();
                parseString();
                skipWhitespace();
                expect(':');
                skipValue();
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                    continue;
                }
                if (peek('}')) {
                    pos++;
                    return;
                }
                throw new ProtocolException("expected ',' or '}' at position " + pos);
            }
        }

        private void skipArray() {
            expect('[');
            skipWhitespace();
            if (peek(']')) {
                pos++;
                return;
            }
            while (true) {
                skipValue();
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                    continue;
                }
                if (peek(']')) {
                    pos++;
                    return;
                }
                throw new ProtocolException("expected ',' or ']' at position " + pos);
            }
        }

        private void skipNumber() {
            if (peek('-')) {
                pos++;
            }
            if (pos >= text.length()) {
                throw new ProtocolException("unterminated number");
            }
            char first = text.charAt(pos);
            if (first == '0') {
                pos++;
            } else if (first >= '1' && first <= '9') {
                pos++;
                while (pos < text.length() && isDigit(text.charAt(pos))) {
                    pos++;
                }
            } else {
                throw new ProtocolException("invalid number at position " + pos);
            }
            if (peek('.')) {
                pos++;
                if (!peekDigit()) {
                    throw new ProtocolException("invalid number at position " + pos);
                }
                while (peekDigit()) {
                    pos++;
                }
            }
            if (peek('e') || peek('E')) {
                pos++;
                if (peek('+') || peek('-')) {
                    pos++;
                }
                if (!peekDigit()) {
                    throw new ProtocolException("invalid number at position " + pos);
                }
                while (peekDigit()) {
                    pos++;
                }
            }
        }

        private void expectLiteral(String literal) {
            if (!text.startsWith(literal, pos)) {
                throw new ProtocolException("invalid JSON literal at position " + pos);
            }
            pos += literal.length();
        }

        private String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < text.length()) {
                char c = text.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c < 0x20) {
                    throw new ProtocolException("control character in JSON string at position " + (pos - 1));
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
                            int code = 0;
                            for (int i = 0; i < 4; i++) {
                                int digit = Character.digit(text.charAt(pos + i), 16);
                                if (digit < 0) {
                                    throw new ProtocolException("invalid unicode escape");
                                }
                                code = (code << 4) | digit;
                            }
                            sb.append((char) code);
                            pos += 4;
                            break;
                        default:
                            throw new ProtocolException("invalid escape sequence at position " + (pos - 1));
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

        boolean peekDigit() {
            return pos < text.length() && isDigit(text.charAt(pos));
        }

        private static boolean isDigit(char c) {
            return c >= '0' && c <= '9';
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

        int position() {
            return pos;
        }
    }
}
