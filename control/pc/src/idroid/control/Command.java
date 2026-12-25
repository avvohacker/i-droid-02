package idroid.control;

/** One of the eight documented commands, with its frame and visible confidence. */
public final class Command {
    public static final String DISCLAIMER =
            "These bytes come from the protocol format and the I2C register document "
                    + "(docs/research/command-codes.md). The chosen value is the minimum of the "
                    + "documented range. These commands have not been tested on a real robot.";

    private final String name;
    private final InternalWrite1 frame;
    private final Confidence confidence;
    private final String confidenceDetail;

    public Command(String name, InternalWrite1 frame, Confidence confidence, String confidenceDetail) {
        if (name == null || name.isBlank()) {
            throw new ProtocolException("command name must not be empty");
        }
        if (frame == null) {
            throw new ProtocolException("command frame must not be null");
        }
        if (confidence == null) {
            throw new ProtocolException("command confidence must not be null");
        }
        if (confidenceDetail == null || confidenceDetail.isBlank()) {
            throw new ProtocolException("command confidence detail must not be empty");
        }
        this.name = name;
        this.frame = frame;
        this.confidence = confidence;
        this.confidenceDetail = confidenceDetail;
    }

    public String name() {
        return name;
    }

    public InternalWrite1 frame() {
        return frame;
    }

    public byte[] encoded() {
        return frame.encode();
    }

    public Confidence confidence() {
        return confidence;
    }

    public String confidenceDetail() {
        return confidenceDetail;
    }
}
