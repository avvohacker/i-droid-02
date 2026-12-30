package idroid.control;

import java.io.IOException;
import java.util.Locale;

/**
 * One serialised writer over a {@link Link}. Each write sends one
 * InternalWrite1 frame and decodes the single reply frame.
 */
public final class RobotSession {
    private Link link;
    private final CommandLog commandLog;
    private long writes;
    private long okReplies;
    private long errReplies;

    /** Creates a session without a command log. */
    public RobotSession(Link link) {
        this(link, null);
    }

    /** Creates a session with an optional command log; null turns logging off. */
    public RobotSession(Link link, CommandLog commandLog) {
        if (link == null) {
            throw new ProtocolException("link must not be null");
        }
        this.link = link;
        this.commandLog = commandLog;
    }

    /**
     * Swaps the link used by later writes. The caller closes the old link when
     * needed. This method and write() are synchronized, so an exchange cannot
     * interleave with the swap.
     */
    public synchronized void swapLink(Link newLink) {
        if (newLink == null) {
            throw new ProtocolException("link must not be null");
        }
        this.link = newLink;
    }

    /** Closes the current link. Safe to call more than once. */
    public synchronized void closeLink() {
        link.close();
    }

    /**
     * Sends one command and returns its reply. The method is synchronized so
     * two writes can never overlap on the link.
     */
    public synchronized InternalWriteReply write(InternalWrite1 cmd) {
        return write(cmd, null);
    }

    /**
     * Sends one command and returns its reply. The command name is optional;
     * pass null for a raw hex frame. When a command log is configured, the
     * sent bytes and the outcome are recorded and no log failure aborts the
     * command.
     */
    public synchronized InternalWriteReply write(InternalWrite1 cmd, String commandName) {
        if (cmd == null) {
            throw new ProtocolException("command must not be null");
        }
        byte[] frame = cmd.encode();
        byte[] raw;
        try {
            raw = link.exchange(frame);
        } catch (IOException e) {
            String message = "I/O error while sending command bytes "
                    + Hex.format(frame) + ": " + e.getMessage();
            if (commandLog != null) {
                commandLog.recordError(commandName, frame, message);
            }
            throw new ProtocolException(message);
        } catch (RuntimeException e) {
            if (commandLog != null) {
                commandLog.recordError(commandName, frame, describe(e));
            }
            throw e;
        }
        InternalWriteReply reply;
        try {
            reply = InternalWriteReply.decode(raw);
        } catch (RuntimeException e) {
            if (commandLog != null) {
                commandLog.recordError(commandName, frame, describe(e));
            }
            throw e;
        }
        writes++;
        if (reply.ok()) {
            okReplies++;
        } else {
            errReplies++;
        }
        if (commandLog != null) {
            commandLog.recordReply(commandName, frame, reply);
        }
        return reply;
    }

    private static String describe(Throwable error) {
        String message = error.getMessage();
        return message == null || message.isEmpty() ? error.getClass().getSimpleName() : message;
    }

    public synchronized long writes() {
        return writes;
    }

    public synchronized long okReplies() {
        return okReplies;
    }

    public synchronized long errReplies() {
        return errReplies;
    }

    @Override
    public synchronized String toString() {
        return String.format(Locale.ROOT,
                "RobotSession[writes=%d, okReplies=%d, errReplies=%d]",
                writes, okReplies, errReplies);
    }
}
