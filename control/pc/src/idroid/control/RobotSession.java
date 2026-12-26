package idroid.control;

import java.io.IOException;
import java.util.Locale;

/**
 * One serialised writer over a {@link Link}. Each write sends one
 * InternalWrite1 frame and decodes the single reply frame.
 */
public final class RobotSession {
    private final Link link;
    private long writes;
    private long okReplies;
    private long errReplies;

    public RobotSession(Link link) {
        if (link == null) {
            throw new ProtocolException("link must not be null");
        }
        this.link = link;
    }

    /**
     * Sends one command and returns its reply. The method is synchronized so
     * two writes can never overlap on the link.
     */
    public synchronized InternalWriteReply write(InternalWrite1 cmd) {
        if (cmd == null) {
            throw new ProtocolException("command must not be null");
        }
        byte[] frame = cmd.encode();
        byte[] raw;
        try {
            raw = link.exchange(frame);
        } catch (IOException e) {
            throw new ProtocolException("I/O error while sending command bytes "
                    + Hex.format(frame) + ": " + e.getMessage());
        }
        InternalWriteReply reply = InternalWriteReply.decode(raw);
        writes++;
        if (reply.ok()) {
            okReplies++;
        } else {
            errReplies++;
        }
        return reply;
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
