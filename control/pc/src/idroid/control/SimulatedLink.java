package idroid.control;

import java.util.Locale;

/**
 * Deterministic offline fake robot for the write-then-read loop.
 *
 * <p>Behaviour follows our reading of the protocol: a type 19 frame with an
 * internal address 0-6 gets InternalWriteOk, a type 19 frame with an internal
 * address above 6 gets InternalWriteErr, and any other chunk type is rejected
 * because the simulator answers only command frames.</p>
 *
 * <p>Caveat: this simulator encodes our reading of the protocol and has never
 * been compared with a real robot.</p>
 */
public final class SimulatedLink implements Link {
    public static final String CAVEAT =
            "This simulator encodes our reading of the protocol and has never been compared with a real robot.";

    private boolean failNext;
    private boolean closed;

    @Override
    public synchronized byte[] exchange(byte[] frame) {
        if (frame == null) {
            throw new ProtocolException("frame is null; SimulatedLink needs a frame to send");
        }
        if (frame.length == 0) {
            throw new ProtocolException("frame is empty; SimulatedLink needs a frame to send");
        }
        if (closed) {
            throw new ProtocolException("link is closed; cannot send frame " + Hex.format(frame));
        }
        int type = frame[0] & 0xFF;
        if (type != InternalWrite1.CHUNK_TYPE) {
            throw new ProtocolException(String.format(Locale.ROOT,
                    "simulator answers only command frames (InternalWrite1, ChunkType 19); "
                            + "got chunk type %d (0x%02X)",
                    type, type));
        }
        if (frame.length < InternalWrite1.FRAME_LENGTH) {
            throw new ProtocolException("frame too short: InternalWrite1 needs exactly 3 bytes, got "
                    + frame.length + " (" + Hex.format(frame) + ")");
        }
        if (frame.length > InternalWrite1.FRAME_LENGTH) {
            throw new ProtocolException("frame too long: InternalWrite1 needs exactly 3 bytes, got "
                    + frame.length + " (" + Hex.format(frame) + ")");
        }
        int address = (frame[1] & 0xFF) >>> 5;
        boolean forced = failNext;
        failNext = false;
        if (forced || address > Module.MAX_ADDRESS) {
            return new byte[] {(byte) InternalWriteReply.CHUNK_TYPE_ERR};
        }
        return new byte[] {(byte) InternalWriteReply.CHUNK_TYPE_OK};
    }

    /** Makes exactly the next reply InternalWriteErr; normal behaviour resumes after that. */
    public synchronized void failNext() {
        failNext = true;
    }

    @Override
    public synchronized void close() {
        closed = true;
    }
}
