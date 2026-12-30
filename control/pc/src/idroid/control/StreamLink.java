package idroid.control;

import java.io.ByteArrayOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.TimeUnit;

/**
 * {@link Link} over plain {@link InputStream} and {@link OutputStream}.
 *
 * <p>The default read deadline is 2000 ms; the constructor and the
 * {@link #openSerial(String, long)} overload accept another deadline. A frame
 * is written and flushed, then the link waits until one reply byte arrives or
 * the deadline passes. On timeout it throws {@link LinkTimeoutException} (a
 * {@link ProtocolException}) naming the bytes sent and the configured
 * milliseconds waited.</p>
 *
 * <p>Extra bytes rule: if one read returns more than one byte, byte 0 is the
 * reply for this exchange and the remaining bytes stay in an internal pending
 * buffer. Each later exchange sends its frame and then consumes the next
 * buffered byte as its reply. This keeps later reply frames instead of
 * discarding them; a reply still carries no address or register, so callers
 * must keep exchanges strictly serialised.</p>
 */
public final class StreamLink implements Link {
    public static final long DEFAULT_TIMEOUT_MILLIS = 2000L;
    private static final int MAX_FRAME_LENGTH = InternalWrite1.FRAME_LENGTH;

    private final InputStream input;
    private final OutputStream output;
    private final long timeoutMillis;
    private final ByteArrayOutputStream pending = new ByteArrayOutputStream();
    private boolean closed;

    /** Creates a stream link with the default 2000 ms read deadline. */
    public StreamLink(InputStream input, OutputStream output) {
        this(input, output, DEFAULT_TIMEOUT_MILLIS);
    }

    /** Creates a stream link with a configurable read deadline in milliseconds. */
    public StreamLink(InputStream input, OutputStream output, long timeoutMillis) {
        if (input == null) {
            throw new ProtocolException("input stream must not be null");
        }
        if (output == null) {
            throw new ProtocolException("output stream must not be null");
        }
        if (timeoutMillis < 0) {
            throw new ProtocolException("read deadline must not be negative: " + timeoutMillis);
        }
        this.input = input;
        this.output = output;
        this.timeoutMillis = timeoutMillis;
    }

    /**
     * Opens a serial device path as a stream link with the default deadline.
     *
     * <p>The RFCOMM channel must already be paired and bound by the operating
     * system before this call, for example /dev/rfcomm0 on Linux (bound with
     * the rfcomm tool) or /dev/tty.* on macOS. This method only opens the
     * device path with {@link FileInputStream} and {@link FileOutputStream}; it
     * does not pair, configure, or connect Bluetooth itself. If opening the
     * output stream fails, the input stream is closed.</p>
     */
    public static StreamLink openSerial(String devicePath) throws IOException {
        return openSerial(devicePath, DEFAULT_TIMEOUT_MILLIS);
    }

    /**
     * Opens a serial device path as a stream link with the given read deadline
     * in milliseconds.
     *
     * <p>The same pairing and binding requirement applies as for the
     * single-argument overload. This method only opens the device path with
     * {@link FileInputStream} and {@link FileOutputStream}; it does not pair,
     * configure, or connect Bluetooth itself. If opening the output stream
     * fails or the deadline is rejected, the already opened streams are
     * closed.</p>
     */
    public static StreamLink openSerial(String devicePath, long timeoutMillis) throws IOException {
        if (devicePath == null || devicePath.isEmpty()) {
            throw new ProtocolException("serial device path must not be empty");
        }
        FileInputStream input = new FileInputStream(devicePath);
        FileOutputStream output;
        try {
            output = new FileOutputStream(devicePath);
        } catch (IOException | RuntimeException e) {
            try {
                input.close();
            } catch (IOException ignored) {
                // Closing the input stream after the output open failed is best effort.
            }
            throw e;
        }
        try {
            return new StreamLink(input, output, timeoutMillis);
        } catch (RuntimeException e) {
            try {
                input.close();
            } catch (IOException ignored) {
                // Closing streams after a rejected deadline is best effort.
            }
            try {
                output.close();
            } catch (IOException ignored) {
                // Closing streams after a rejected deadline is best effort.
            }
            throw e;
        }
    }

    @Override
    public synchronized byte[] exchange(byte[] frame) throws IOException {
        validateFrame(frame);
        if (closed) {
            throw new ProtocolException("link is closed; cannot send frame " + Hex.format(frame));
        }
        output.write(frame);
        output.flush();
        if (pending.size() > 0) {
            return popPendingByte();
        }
        long deadlineNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(timeoutMillis);
        while (true) {
            int available = input.available();
            if (available > 0) {
                byte[] buffer = new byte[Math.min(available, 1024)];
                int read = input.read(buffer);
                if (read > 0) {
                    for (int i = 1; i < read; i++) {
                        pending.write(buffer[i]);
                    }
                    return new byte[] {buffer[0]};
                }
                if (read < 0) {
                    throw timeout(frame);
                }
            }
            long remainingNanos = deadlineNanos - System.nanoTime();
            if (remainingNanos <= 0) {
                throw timeout(frame);
            }
            long sleepMillis = Math.max(1L, Math.min(10L,
                    TimeUnit.NANOSECONDS.toMillis(remainingNanos)));
            try {
                Thread.sleep(sleepMillis);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new ProtocolException("interrupted while waiting for reply; sent "
                        + Hex.format(frame) + " with a " + timeoutMillis + " ms deadline");
            }
        }
    }

    @Override
    public synchronized void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            input.close();
        } catch (IOException ignored) {
            // Closing is best effort and safe to repeat.
        }
        try {
            output.close();
        } catch (IOException ignored) {
            // Closing is best effort and safe to repeat.
        }
    }

    private static void validateFrame(byte[] frame) {
        if (frame == null) {
            throw new ProtocolException("frame is null; link needs a frame to send");
        }
        if (frame.length == 0) {
            throw new ProtocolException("frame is empty; link needs a frame to send");
        }
        if (frame.length > MAX_FRAME_LENGTH) {
            throw new ProtocolException("frame too long for the link: got " + frame.length
                    + " bytes (" + Hex.format(frame) + "); the largest documented frame is "
                    + MAX_FRAME_LENGTH + " bytes (InternalWrite1)");
        }
    }

    private byte[] popPendingByte() {
        byte[] buffered = pending.toByteArray();
        pending.reset();
        for (int i = 1; i < buffered.length; i++) {
            pending.write(buffered[i]);
        }
        return new byte[] {buffered[0]};
    }

    private LinkTimeoutException timeout(byte[] frame) {
        return new LinkTimeoutException("timeout: no reply after waiting " + timeoutMillis
                + " ms; sent " + Hex.format(frame));
    }
}
