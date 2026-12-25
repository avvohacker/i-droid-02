package idroid.control;

/** Confidence level given by docs/research/command-codes.md to a command. */
public enum Confidence {
    MEDIUM("Medium"),
    LOW("Low");

    private final String label;

    Confidence(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
