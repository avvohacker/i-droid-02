package idroid.control;

/** Signals invalid protocol bytes, fields, or frame input. */
public class ProtocolException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    public ProtocolException(String message) {
        super(message);
    }
}
