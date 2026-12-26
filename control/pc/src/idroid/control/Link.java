package idroid.control;

import java.io.IOException;

/**
 * One frame out, one reply frame back.
 *
 * <p>Contract: {@code exchange} sends exactly one frame and returns exactly the
 * one reply frame. Exchanges are strictly serialised: only one call may be in
 * flight at a time, because a reply carries no address and no register, so a
 * late reply cannot be tied to a particular write.</p>
 *
 * <p>Every implementation must be safe to close (closing twice is allowed) and
 * must reject a null or empty frame with {@link ProtocolException}.</p>
 */
public interface Link extends AutoCloseable {
    byte[] exchange(byte[] frame) throws IOException;

    /** Closes the link and releases its resources. Closing twice is safe. */
    @Override
    void close();
}
