package idroid.control;

/** Signals that a link read deadline passed before a reply frame arrived. */
public final class LinkTimeoutException extends ProtocolException {
    private static final long serialVersionUID = 1L;

    public LinkTimeoutException(String message) {
        super(message);
    }
}
