package idroid.control;

import java.util.Locale;
import java.util.Objects;

/**
 * Documented InternalWrite reply frames (ChunkType 20 and 21, one byte):
 * InternalWriteErr [20] and InternalWriteOk [21]. The reply carries no
 * address, register index, value, or error code.
 */
public final class InternalWriteReply {
    public static final int CHUNK_TYPE_OK = 21;
    public static final int CHUNK_TYPE_ERR = 20;
    public static final int FRAME_LENGTH = 1;
    public static final String CAVEAT =
            "The two reply types (20, InternalWriteErr, and 21, InternalWriteOk) and their one-byte "
                    + "frames come from docs/research/bluetooth-chunks.md. These frames have not been "
                    + "seen on a real robot. A reply carries no address and no register, so the PC "
                    + "can only pair it with a write if the link is strictly serialised, one write at "
                    + "a time. That pairing rule is our reading, not a documented fact.";

    private final int chunkType;

    private InternalWriteReply(int chunkType) {
        if (chunkType != CHUNK_TYPE_OK && chunkType != CHUNK_TYPE_ERR) {
            throw new ProtocolException("reply chunk type " + chunkType
                    + " is not InternalWriteOk (21) or InternalWriteErr (20)");
        }
        this.chunkType = chunkType;
    }

    /** Decodes exactly one complete InternalWrite reply frame, or rejects the whole input. */
    public static InternalWriteReply decode(byte[] frame) {
        if (frame == null) {
            throw new ProtocolException("frame is null; InternalWriteReply needs exactly 1 byte");
        }
        int length = frame.length;
        if (length < FRAME_LENGTH) {
            throw new ProtocolException("frame too short: InternalWriteReply needs exactly 1 byte, got "
                    + length + " (" + Hex.format(frame) + ")");
        }
        int type = frame[0] & 0xFF;
        if (type != CHUNK_TYPE_OK && type != CHUNK_TYPE_ERR) {
            throw new ProtocolException(String.format(Locale.ROOT,
                    "wrong chunk type: expected 20 (0x14, InternalWriteErr) or 21 (0x15, InternalWriteOk), "
                            + "got %d (0x%02X); only the two reply types are accepted here; "
                            + "type 19 (0x13, InternalWrite1) is a command from the PC, not a reply",
                    type, type));
        }
        if (length > FRAME_LENGTH) {
            throw new ProtocolException("frame too long: InternalWriteReply needs exactly 1 byte, got "
                    + length + " (" + Hex.format(frame) + ")");
        }
        return new InternalWriteReply(type);
    }

    public boolean ok() {
        return chunkType == CHUNK_TYPE_OK;
    }

    public byte[] encode() {
        return new byte[] {(byte) chunkType};
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof InternalWriteReply)) {
            return false;
        }
        InternalWriteReply that = (InternalWriteReply) other;
        return chunkType == that.chunkType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(chunkType);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT, "InternalWriteReply[type=%d (0x%02X, %s), ok=%s]",
                chunkType, chunkType, ok() ? "InternalWriteOk" : "InternalWriteErr", ok());
    }
}
