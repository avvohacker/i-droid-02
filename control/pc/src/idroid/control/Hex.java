package idroid.control;

import java.util.Locale;

/** Parses and formats hexadecimal bytes for the CLI and error messages. */
public final class Hex {
    private Hex() {
    }

    /**
     * Accepts spaced, comma-separated, 0x-prefixed, or contiguous hex digits.
     * The whole input is validated before any byte is returned.
     */
    public static byte[] parse(String... args) {
        if (args == null || args.length == 0) {
            throw new ProtocolException("no hexadecimal bytes given; example: decode 13 41 01");
        }
        StringBuilder digits = new StringBuilder();
        StringBuilder original = new StringBuilder();
        for (String arg : args) {
            if (arg == null) {
                throw new ProtocolException("hexadecimal input contains a null argument");
            }
            if (original.length() > 0) {
                original.append(' ');
            }
            original.append(arg);
            String[] tokens = arg.trim().split("[\\s,]+");
            for (String token : tokens) {
                if (token.isEmpty()) {
                    continue;
                }
                String body = token;
                if (body.startsWith("0x") || body.startsWith("0X")) {
                    body = body.substring(2);
                }
                if (body.isEmpty()) {
                    throw new ProtocolException("invalid hexadecimal input: \"" + token + "\" has no digits");
                }
                for (int i = 0; i < body.length(); i++) {
                    char ch = body.charAt(i);
                    if (!isHexDigit(ch)) {
                        throw new ProtocolException("invalid hexadecimal input: \"" + token
                                + "\" contains a non-hexadecimal character: '" + ch + "'");
                    }
                }
                digits.append(body);
            }
        }
        if (digits.length() == 0) {
            throw new ProtocolException("no hexadecimal bytes given; example: decode 13 41 01");
        }
        if (digits.length() % 2 != 0) {
            throw new ProtocolException("invalid hexadecimal input: odd number of hex digits ("
                    + digits.length() + "): \"" + original + "\"");
        }
        byte[] result = new byte[digits.length() / 2];
        for (int i = 0; i < result.length; i++) {
            result[i] = (byte) Integer.parseInt(digits.substring(i * 2, i * 2 + 2), 16);
        }
        return result;
    }

    public static String format(byte[] bytes) {
        if (bytes == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(String.format(Locale.ROOT, "%02X", b & 0xFF));
        }
        return sb.toString();
    }

    private static boolean isHexDigit(char ch) {
        return (ch >= '0' && ch <= '9')
                || (ch >= 'a' && ch <= 'f')
                || (ch >= 'A' && ch <= 'F');
    }
}
