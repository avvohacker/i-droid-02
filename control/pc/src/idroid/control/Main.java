package idroid.control;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Command-line entry point for encoding and decoding InternalWrite1 frames. */
public final class Main {
    private static final String USAGE =
            "Usage:\n"
                    + "  encode <command-name>   show the frame bytes and confidence of a documented command\n"
                    + "  decode <hex bytes>      explain an InternalWrite1 frame field by field\n"
                    + "Examples:\n"
                    + "  encode GO_FORWARD\n"
                    + "  decode 13 41 01\n"
                    + "  decode \"13 41 01\"\n";

    private Main() {
    }

    public static void main(String[] args) {
        int exitCode = run(args, System.out, System.err);
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    public static int run(String[] args, PrintStream out, PrintStream err) {
        if (args == null || args.length == 0) {
            err.println("Error: missing mode.");
            printUsage(err);
            return 2;
        }
        String mode = args[0];
        if ("encode".equals(mode)) {
            if (args.length != 2) {
                err.println("Error: encode needs exactly one command name.");
                printUsage(err);
                return 2;
            }
            try {
                Command command = CommandCatalog.requireByName(args[1]);
                out.print(formatEncode(command));
                return 0;
            } catch (ProtocolException e) {
                err.println("Error: " + e.getMessage());
                return 1;
            }
        }
        if ("decode".equals(mode)) {
            if (args.length < 2) {
                err.println("Error: decode needs hexadecimal bytes, for example: decode 13 41 01");
                printUsage(err);
                return 2;
            }
            try {
                String[] hexArgs = Arrays.copyOfRange(args, 1, args.length);
                byte[] raw = Hex.parse(hexArgs);
                InternalWrite1 frame = InternalWrite1.decode(raw);
                out.print(formatDecode(frame, raw));
                return 0;
            } catch (ProtocolException e) {
                err.println("Error: " + e.getMessage());
                return 1;
            }
        }
        err.println("Error: unknown mode: " + mode);
        printUsage(err);
        return 2;
    }

    private static void printUsage(PrintStream err) {
        err.print(USAGE);
    }

    private static String formatEncode(Command command) {
        StringBuilder sb = new StringBuilder();
        sb.append("Command: ").append(command.name()).append('\n');
        sb.append("Bytes: ").append(Hex.format(command.encoded())).append('\n');
        sb.append("Fields: ").append(describeFields(command.frame())).append('\n');
        appendConfidence(sb, command);
        return sb.toString();
    }

    private static String formatDecode(InternalWrite1 frame, byte[] raw) {
        int type = raw[0] & 0xFF;
        int addressAndRegister = raw[1] & 0xFF;
        int value = raw[2] & 0xFF;
        StringBuilder sb = new StringBuilder();
        sb.append("Frame: ").append(Hex.format(raw)).append('\n');
        sb.append("Valid InternalWrite1 frame.\n");
        sb.append(String.format(Locale.ROOT,
                "  Byte 0: 0x%02X (%d) = ChunkType InternalWrite1: write one byte to an internal module register\n",
                type, type));
        sb.append(String.format(Locale.ROOT,
                "  Byte 1: 0x%02X = (InternalAddress %d (%s) << 5) | RegisterIndex %d\n",
                addressAndRegister, frame.module().address(), frame.module().label(), frame.registerIndex()));
        sb.append(String.format(Locale.ROOT,
                "          RegisterIndex range: %d-%d; InternalAddress range: %d-%d\n",
                InternalWrite1.REGISTER_INDEX_MIN, InternalWrite1.REGISTER_INDEX_MAX,
                Module.MIN_ADDRESS, Module.MAX_ADDRESS));
        sb.append(String.format(Locale.ROOT,
                "  Byte 2: 0x%02X (%d) = RegisterValue1 (range %d-%d)\n",
                value, value, InternalWrite1.REGISTER_VALUE_MIN, InternalWrite1.REGISTER_VALUE_MAX));
        Optional<Command> match = CommandCatalog.findByFrame(raw);
        if (match.isPresent()) {
            Command command = match.get();
            sb.append("Catalog command: ").append(command.name()).append('\n');
            appendConfidence(sb, command);
        } else {
            sb.append("Catalog command: none (valid frame, but not one of the eight documented commands)\n");
        }
        return sb.toString();
    }

    private static String describeFields(InternalWrite1 frame) {
        int type = InternalWrite1.CHUNK_TYPE;
        int addressAndRegister = (frame.module().address() << 5) | frame.registerIndex();
        return String.format(Locale.ROOT,
                "ChunkType %d (0x%02X, InternalWrite1), Byte 1 0x%02X = InternalAddress %d (%s), "
                        + "RegisterIndex %d, Byte 2 0x%02X = RegisterValue1 %d",
                type, type, addressAndRegister, frame.module().address(), frame.module().label(),
                frame.registerIndex(), frame.value(), frame.value());
    }

    private static void appendConfidence(StringBuilder sb, Command command) {
        sb.append("Confidence: ").append(command.confidence().label()).append('\n');
        sb.append("Confidence detail: ").append(command.confidenceDetail()).append('\n');
        sb.append("Caveat: ").append(Command.DISCLAIMER).append('\n');
    }
}
