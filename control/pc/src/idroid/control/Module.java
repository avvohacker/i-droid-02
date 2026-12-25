package idroid.control;

import java.util.Optional;

/** Internal I2C module addresses used in byte 1 of an InternalWrite1 frame. */
public enum Module {
    BRAIN(0, "Brain"),
    HEAD(1, "Head"),
    BASE(2, "Base"),
    VOICE_MOTHERBOARD(3, "Voice/Motherboard"),
    ARMS(4, "Arms"),
    HAND(5, "Hand"),
    URC(6, "URC");

    public static final int MIN_ADDRESS = 0;
    public static final int MAX_ADDRESS = 6;

    private final int address;
    private final String label;

    Module(int address, String label) {
        this.address = address;
        this.label = label;
    }

    public int address() {
        return address;
    }

    public String label() {
        return label;
    }

    public static Optional<Module> find(int address) {
        for (Module module : values()) {
            if (module.address == address) {
                return Optional.of(module);
            }
        }
        return Optional.empty();
    }

    public static Module fromAddress(int address) {
        return find(address).orElseThrow(() -> new ProtocolException(
                "InternalAddress " + address + " is out of range (0-6); valid modules: " + validList()));
    }

    public static String validList() {
        StringBuilder sb = new StringBuilder();
        for (Module module : values()) {
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(module.address).append(' ').append(module.label);
        }
        return sb.toString();
    }
}
