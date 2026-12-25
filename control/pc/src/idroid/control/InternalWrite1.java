package idroid.control;

import java.util.Locale;
import java.util.Objects;

/**
 * Documented InternalWrite1 frame (ChunkType 19, three bytes):
 * type, (InternalAddress &lt;&lt; 5) | RegisterIndex, RegisterValue1.
 */
public final class InternalWrite1 {
    public static final int CHUNK_TYPE = 19;
    public static final int FRAME_LENGTH = 3;
    public static final int REGISTER_INDEX_MIN = 0;
    public static final int REGISTER_INDEX_MAX = 31;
    public static final int REGISTER_VALUE_MIN = 0;
    public static final int REGISTER_VALUE_MAX = 255;

    private final Module module;
    private final int registerIndex;
    private final int value;

    public InternalWrite1(Module module, int registerIndex, int value) {
        if (module == null) {
            throw new ProtocolException("module must not be null");
        }
        if (registerIndex < REGISTER_INDEX_MIN || registerIndex > REGISTER_INDEX_MAX) {
            throw new ProtocolException("register index " + registerIndex + " is out of range (0-31)");
        }
        if (value < REGISTER_VALUE_MIN || value > REGISTER_VALUE_MAX) {
            throw new ProtocolException("register value " + value + " is out of range (0-255)");
        }
        this.module = module;
        this.registerIndex = registerIndex;
        this.value = value;
    }

    /** Builds a frame from a numeric InternalAddress, validating the address range. */
    public static InternalWrite1 of(int address, int registerIndex, int value) {
        return new InternalWrite1(Module.fromAddress(address), registerIndex, value);
    }

    /** Decodes exactly one complete InternalWrite1 frame, or rejects the whole input. */
    public static InternalWrite1 decode(byte[] frame) {
        if (frame == null) {
            throw new ProtocolException("frame is null; InternalWrite1 needs exactly 3 bytes");
        }
        int length = frame.length;
        if (length < FRAME_LENGTH) {
            throw new ProtocolException("frame too short: InternalWrite1 needs exactly 3 bytes, got "
                    + length + " (" + Hex.format(frame) + ")");
        }
        if (length > FRAME_LENGTH) {
            throw new ProtocolException("frame too long: InternalWrite1 needs exactly 3 bytes, got "
                    + length + " (" + Hex.format(frame) + ")");
        }
        int type = frame[0] & 0xFF;
        if (type != CHUNK_TYPE) {
            throw new ProtocolException(String.format(Locale.ROOT,
                    "wrong chunk type: expected 19 (0x13, InternalWrite1), got %d (0x%02X)",
                    type, type));
        }
        int addressAndRegister = frame[1] & 0xFF;
        int address = (addressAndRegister >>> 5) & 0x07;
        int register = addressAndRegister & 0x1F;
        if (address > Module.MAX_ADDRESS) {
            throw new ProtocolException(String.format(Locale.ROOT,
                    "internal address %d (bits 5-7 of byte 1 = 0x%02X) is out of range (0-6); "
                            + "valid modules: %s",
                    address, addressAndRegister, Module.validList()));
        }
        Module module = Module.fromAddress(address);
        int registerValue = frame[2] & 0xFF;
        return new InternalWrite1(module, register, registerValue);
    }

    public byte[] encode() {
        return new byte[] {
                (byte) CHUNK_TYPE,
                (byte) ((module.address() << 5) | registerIndex),
                (byte) value
        };
    }

    public Module module() {
        return module;
    }

    public int registerIndex() {
        return registerIndex;
    }

    public int value() {
        return value;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof InternalWrite1)) {
            return false;
        }
        InternalWrite1 that = (InternalWrite1) other;
        return registerIndex == that.registerIndex
                && value == that.value
                && module == that.module;
    }

    @Override
    public int hashCode() {
        return Objects.hash(module, registerIndex, value);
    }

    @Override
    public String toString() {
        return String.format(Locale.ROOT,
                "InternalWrite1[module=%d (%s), register=%d, value=%d (0x%02X)]",
                module.address(), module.label(), registerIndex, value, value);
    }
}
