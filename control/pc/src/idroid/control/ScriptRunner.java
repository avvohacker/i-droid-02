package idroid.control;

import java.io.PrintStream;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Plays a plain-text script of commands and raw frames through a
 * {@link RobotSession}.
 *
 * <p>Script format: one entry per line. Leading and trailing whitespace is
 * removed. Blank lines and lines starting with {@code #} are ignored. Every
 * other line is either one of the eight catalog command names (case-sensitive)
 * or a raw {@link InternalWrite1} frame in hexadecimal, using the same forms as
 * {@link Hex#parse} (for example {@code 13 41 01}, {@code 13,41,01},
 * {@code 0x13 0x41 0x01} or {@code 134101}). Inline comments are not supported.
 * A malformed line stops the run before it is sent, even with
 * {@code keepGoing}.</p>
 *
 * <p>Output: one line per sent frame, {@code Line N: sent XX XX XX -> Ok 21},
 * {@code -> Err 20} or {@code -> timeout}, where N is the 1-based line number
 * in the script, then one summary line
 * {@code Summary: sent=..., ok=..., err=..., timed out=...}.</p>
 *
 * <p>By default the runner stops at the first Err reply or timeout. With
 * {@code keepGoing} it continues to the end. The runner never opens a device
 * itself; the caller supplies the {@link RobotSession} and its {@link Link}.</p>
 */
public final class ScriptRunner {
    private ScriptRunner() {
    }

    /**
     * Cooperative stop flag shared with another thread. Calling
     * {@link #requestStop()} asks a running script to end before its next
     * frame, including during the pause between frames.
     */
    public static final class StopFlag {
        private volatile boolean stopRequested;

        /** Requests that a running script stop as soon as it can. */
        public void requestStop() {
            stopRequested = true;
        }

        /** True after {@link #requestStop()} has been called. */
        public boolean isStopRequested() {
            return stopRequested;
        }
    }

    /** Result of one script run. */
    public static final class Result {
        private final long sent;
        private final long ok;
        private final long err;
        private final long timedOut;
        private final boolean stopped;
        private final boolean stopRequested;

        private Result(long sent, long ok, long err, long timedOut, boolean stopped,
                       boolean stopRequested) {
            this.sent = sent;
            this.ok = ok;
            this.err = err;
            this.timedOut = timedOut;
            this.stopped = stopped;
            this.stopRequested = stopRequested;
        }

        public long sent() {
            return sent;
        }

        public long ok() {
            return ok;
        }

        public long err() {
            return err;
        }

        public long timedOut() {
            return timedOut;
        }

        /** True when the run stopped before the end of the script. */
        public boolean stopped() {
            return stopped;
        }

        /** True when a cooperative stop request caused the run to end early. */
        public boolean stopRequested() {
            return stopRequested;
        }

        /** True when every step was sent and got an Ok reply. */
        public boolean clean() {
            return !stopped && err == 0 && timedOut == 0 && ok == sent;
        }
    }

    /**
     * Runs one parsed script. The caller owns the session, its link, and the
     * streams; this method does not open or close a device.
     */
    public static Result runLines(List<String> lines, RobotSession session, boolean keepGoing,
                                  PrintStream out, PrintStream err) {
        return runLines(lines, session, keepGoing, out, err, 0);
    }

    /**
     * Runs one parsed script with an optional pause between frames. The pause
     * is applied before every frame after the first one. A negative delay is
     * rejected. The caller owns the session, its link, and the streams; this
     * method does not open or close a device.
     */
    public static Result runLines(List<String> lines, RobotSession session, boolean keepGoing,
                                  PrintStream out, PrintStream err, long delayMillis) {
        return runLines(lines, session, keepGoing, out, err, delayMillis, null);
    }

    /**
     * Runs one parsed script with a cooperative stop flag. The pause between
     * frames is split into steps of at most 100 ms so a stop request during a
     * pause acts quickly. The stop flag is checked before every frame; a frame
     * already being written finishes normally and no later frame is started.
     * A null flag turns cooperative stop off. The caller owns the session, its
     * link, and the streams; this method does not open or close a device.
     */
    public static Result runLines(List<String> lines, RobotSession session, boolean keepGoing,
                                  PrintStream out, PrintStream err, long delayMillis,
                                  StopFlag stopFlag) {
        if (lines == null) {
            throw new ProtocolException("script lines must not be null");
        }
        if (session == null) {
            throw new ProtocolException("session must not be null");
        }
        if (out == null) {
            throw new ProtocolException("output stream must not be null");
        }
        if (err == null) {
            throw new ProtocolException("error stream must not be null");
        }
        if (delayMillis < 0) {
            throw new ProtocolException("delay between frames must be 0 or more");
        }
        long sent = 0;
        long ok = 0;
        long errCount = 0;
        long timedOut = 0;
        boolean stopped = false;
        boolean stopRequested = false;
        boolean sentAny = false;
        frameLoop:
        for (int index = 0; index < lines.size(); index++) {
            int lineNumber = index + 1;
            String raw = lines.get(index);
            if (raw == null) {
                err.println("Error: line " + lineNumber + ": null line");
                stopped = true;
                break;
            }
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) {
                continue;
            }
            if (stopFlag != null && stopFlag.isStopRequested()) {
                stopped = true;
                stopRequested = true;
                break;
            }
            InternalWrite1 frame;
            String commandName;
            try {
                Optional<Command> command = CommandCatalog.findByName(line);
                commandName = command.isPresent() ? command.get().name() : null;
                frame = command.isPresent() ? command.get().frame() : parseLine(line);
            } catch (ProtocolException e) {
                err.println("Error: line " + lineNumber + ": " + e.getMessage());
                stopped = true;
                break;
            }
            if (sentAny && delayMillis > 0) {
                long remaining = delayMillis;
                while (remaining > 0) {
                    if (stopFlag != null && stopFlag.isStopRequested()) {
                        stopped = true;
                        stopRequested = true;
                        break frameLoop;
                    }
                    long step = Math.min(100L, remaining);
                    try {
                        Thread.sleep(step);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        err.println("Error: interrupted while waiting between frames");
                        stopped = true;
                        break frameLoop;
                    }
                    remaining -= step;
                }
            }
            if (stopFlag != null && stopFlag.isStopRequested()) {
                stopped = true;
                stopRequested = true;
                break;
            }
            String sentHex = Hex.format(frame.encode());
            sent++;
            sentAny = true;
            try {
                InternalWriteReply reply = session.write(frame, commandName);
                if (reply.ok()) {
                    ok++;
                    out.println("Line " + lineNumber + ": sent " + sentHex + " -> Ok "
                            + InternalWriteReply.CHUNK_TYPE_OK);
                } else {
                    errCount++;
                    out.println("Line " + lineNumber + ": sent " + sentHex + " -> Err "
                            + InternalWriteReply.CHUNK_TYPE_ERR);
                    if (!keepGoing) {
                        stopped = true;
                        break;
                    }
                }
            } catch (LinkTimeoutException e) {
                timedOut++;
                out.println("Line " + lineNumber + ": sent " + sentHex + " -> timeout");
                if (!keepGoing) {
                    stopped = true;
                    break;
                }
            } catch (ProtocolException e) {
                err.println("Error: line " + lineNumber + ": " + e.getMessage());
                stopped = true;
                break;
            }
        }
        out.println(String.format(Locale.ROOT,
                "Summary: sent=%d, ok=%d, err=%d, timed out=%d",
                sent, ok, errCount, timedOut));
        return new Result(sent, ok, errCount, timedOut, stopped, stopRequested);
    }

    private static InternalWrite1 parseLine(String line) {
        Optional<Command> command = CommandCatalog.findByName(line);
        if (command.isPresent()) {
            return command.get().frame();
        }
        try {
            byte[] raw = Hex.parse(line);
            return InternalWrite1.decode(raw);
        } catch (ProtocolException e) {
            throw new ProtocolException(
                    "neither a catalog command nor a valid InternalWrite1 hex frame: " + e.getMessage());
        }
    }
}
