package idroid.control;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/** Dependency-free tests for the PC control protocol core and CLI. */
public final class ProtocolTest {
    private static final String[][] EXPECTED = {
            {"GO_FORWARD", "13 41 01", "Medium", "Base", "1", "1"},
            {"STAND_UP", "13 49 04", "Medium", "Base", "9", "4"},
            {"SIT_DOWN", "13 49 08", "Medium", "Base", "9", "8"},
            {"HEAD_PAN_LEFT", "13 24 01", "Medium", "Head", "4", "1"},
            {"HEAD_PAN_RIGHT", "13 23 01", "Medium", "Head", "3", "1"},
            {"HEAD_TILT_UP", "13 21 01", "Medium", "Head", "1", "1"},
            {"HEAD_TILT_DOWN", "13 22 01", "Medium", "Head", "2", "1"},
            {"ARM_MOVE", "13 81 01", "Low", "Arms", "1", "1"},
    };

    private static int passed;
    private static int failed;

    private ProtocolTest() {
    }

    public static void main(String[] args) {
        test("catalog has the eight documented commands", ProtocolTest::testEightCommands);
        test("register index bounds (0-31) and value bounds (0-255)", ProtocolTest::testRegisterBounds);
        test("internal address bounds (0-6) and module names", ProtocolTest::testAddressBounds);
        test("wrong chunk type byte", ProtocolTest::testWrongTypeByte);
        test("frame too short or too long", ProtocolTest::testFrameLength);
        test("decode round-trip", ProtocolTest::testRoundTrip);
        test("CLI encode shows bytes, confidence, and caveat", ProtocolTest::testCliEncode);
        test("CLI decode explains fields and matches commands", ProtocolTest::testCliDecode);
        test("CLI rejects malformed input without partial output", ProtocolTest::testCliErrors);
        test("hex input parsing", ProtocolTest::testHexParsing);

        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void testEightCommands() {
        equal(8, CommandCatalog.all().size(), "number of commands");
        Set<String> expectedNames = new HashSet<>();
        for (String[] row : EXPECTED) {
            String name = row[0];
            expectedNames.add(name);
            Command command = CommandCatalog.requireByName(name);
            equal(name, command.name(), name + " name");
            equal(row[1], Hex.format(command.encoded()), name + " encoded bytes");
            equal(row[2], command.confidence().label(), name + " confidence");
            check(!command.confidenceDetail().isBlank(), name + " has a confidence detail");
            InternalWrite1 frame = command.frame();
            equal(row[3], frame.module().label(), name + " module");
            equal(Integer.parseInt(row[4]), frame.registerIndex(), name + " register");
            equal(Integer.parseInt(row[5]), frame.value(), name + " value");
            equal(frame, InternalWrite1.decode(command.encoded()), name + " decoded frame");
        }
        equal(expectedNames, new HashSet<>(CommandCatalog.names()),
                "catalog contains exactly the eight documented commands");
    }

    private static void testRegisterBounds() {
        equal("13 00 00", Hex.format(new InternalWrite1(Module.BRAIN, 0, 0).encode()),
                "minimum register and value");
        equal("13 1F FF", Hex.format(new InternalWrite1(Module.BRAIN, 31, 255).encode()),
                "maximum register and value");

        ProtocolException low = expectThrows(ProtocolException.class,
                () -> new InternalWrite1(Module.HEAD, -1, 0), "register -1");
        check(low.getMessage().contains("out of range (0-31)"),
                "register -1 message: " + low.getMessage());
        ProtocolException high = expectThrows(ProtocolException.class,
                () -> new InternalWrite1(Module.HEAD, 32, 0), "register 32");
        check(high.getMessage().contains("out of range (0-31)"),
                "register 32 message: " + high.getMessage());

        ProtocolException valueLow = expectThrows(ProtocolException.class,
                () -> new InternalWrite1(Module.BASE, 0, -1), "value -1");
        check(valueLow.getMessage().contains("out of range (0-255)"),
                "value -1 message: " + valueLow.getMessage());
        ProtocolException valueHigh = expectThrows(ProtocolException.class,
                () -> new InternalWrite1(Module.BASE, 0, 256), "value 256");
        check(valueHigh.getMessage().contains("out of range (0-255)"),
                "value 256 message: " + valueHigh.getMessage());

        equal(0, InternalWrite1.decode(bytes("13 00 00")).registerIndex(), "decoded register 0");
        equal(31, InternalWrite1.decode(bytes("13 1F 00")).registerIndex(), "decoded register 31");
        equal(0, InternalWrite1.decode(bytes("13 00 00")).value(), "decoded value 0");
        equal(255, InternalWrite1.decode(bytes("13 00 FF")).value(), "decoded value 255");
    }

    private static void testAddressBounds() {
        String[] labels = {
                "Brain", "Head", "Base", "Voice/Motherboard", "Arms", "Hand", "URC"
        };
        equal(7, Module.values().length, "number of modules");
        for (int address = 0; address <= 6; address++) {
            Module module = Module.fromAddress(address);
            equal(address, module.address(), "address " + address);
            equal(labels[address], module.label(), "label for address " + address);
            byte[] frame = InternalWrite1.of(address, 0, 0).encode();
            equal(Hex.format(new byte[] {19, (byte) (address << 5), 0}), Hex.format(frame),
                    "encoded address " + address);
        }
        equal("13 DF FF", Hex.format(InternalWrite1.of(6, 31, 255).encode()),
                "maximum valid address byte");

        ProtocolException negative = expectThrows(ProtocolException.class,
                () -> Module.fromAddress(-1), "address -1");
        check(negative.getMessage().contains("out of range (0-6)"),
                "address -1 message: " + negative.getMessage());
        ProtocolException tooHigh = expectThrows(ProtocolException.class,
                () -> Module.fromAddress(7), "address 7");
        check(tooHigh.getMessage().contains("out of range (0-6)"),
                "address 7 message: " + tooHigh.getMessage());
        ProtocolException fromFrameFactory = expectThrows(ProtocolException.class,
                () -> InternalWrite1.of(7, 0, 0), "factory address 7");
        check(fromFrameFactory.getMessage().contains("out of range (0-6)"),
                "factory address 7 message: " + fromFrameFactory.getMessage());

        ProtocolException decoded = expectThrows(ProtocolException.class,
                () -> InternalWrite1.decode(bytes("13 E0 00")), "decoded address 7");
        check(decoded.getMessage().contains("out of range (0-6)"),
                "decoded address 7 message: " + decoded.getMessage());
        check(decoded.getMessage().contains("internal address 7"),
                "decoded address 7 should name the address: " + decoded.getMessage());

        InternalWrite1 maxFrame = InternalWrite1.decode(bytes("13 DF FF"));
        equal(Module.URC, maxFrame.module(), "decoded module URC");
        equal(31, maxFrame.registerIndex(), "decoded register 31");
        equal(255, maxFrame.value(), "decoded value 255");
    }

    private static void testWrongTypeByte() {
        ProtocolException first = expectThrows(ProtocolException.class,
                () -> InternalWrite1.decode(bytes("12 41 01")), "type 18 frame");
        check(first.getMessage().contains("wrong chunk type"), first.getMessage());
        check(first.getMessage().contains("expected 19"), first.getMessage());
        check(first.getMessage().contains("0x13"), first.getMessage());

        ProtocolException second = expectThrows(ProtocolException.class,
                () -> InternalWrite1.decode(bytes("14 41 01")), "type 20 frame");
        check(second.getMessage().contains("wrong chunk type"), second.getMessage());

        Result result = runCli("decode", "12", "41", "01");
        equal(1, result.code, "wrong-type CLI exit code");
        equal("", result.out, "wrong-type CLI stdout");
        check(result.err.contains("wrong chunk type"), "wrong-type CLI stderr: " + result.err);
    }

    private static void testFrameLength() {
        ProtocolException empty = expectThrows(ProtocolException.class,
                () -> InternalWrite1.decode(new byte[0]), "0-byte frame");
        check(empty.getMessage().contains("too short"), empty.getMessage());
        check(empty.getMessage().contains("exactly 3 bytes"), empty.getMessage());
        check(empty.getMessage().contains("got 0"), empty.getMessage());

        ProtocolException one = expectThrows(ProtocolException.class,
                () -> InternalWrite1.decode(bytes("13")), "1-byte frame");
        check(one.getMessage().contains("too short"), one.getMessage());
        check(one.getMessage().contains("got 1"), one.getMessage());

        ProtocolException two = expectThrows(ProtocolException.class,
                () -> InternalWrite1.decode(bytes("13 41")), "2-byte frame");
        check(two.getMessage().contains("too short"), two.getMessage());
        check(two.getMessage().contains("got 2"), two.getMessage());

        ProtocolException four = expectThrows(ProtocolException.class,
                () -> InternalWrite1.decode(bytes("13 41 01 00")), "4-byte frame");
        check(four.getMessage().contains("too long"), four.getMessage());
        check(four.getMessage().contains("exactly 3 bytes"), four.getMessage());
        check(four.getMessage().contains("got 4"), four.getMessage());
    }

    private static void testRoundTrip() {
        for (String[] row : EXPECTED) {
            Command command = CommandCatalog.requireByName(row[0]);
            byte[] raw = command.encoded();
            InternalWrite1 decoded = InternalWrite1.decode(raw);
            equal(command.frame(), decoded, row[0] + " round-trip fields");
            check(Arrays.equals(raw, decoded.encode()), row[0] + " round-trip bytes");
        }
        int[] registers = {0, 1, 15, 31};
        int[] values = {0, 1, 127, 255};
        for (int address = 0; address <= 6; address++) {
            for (int register : registers) {
                for (int value : values) {
                    InternalWrite1 original = InternalWrite1.of(address, register, value);
                    byte[] encoded = original.encode();
                    InternalWrite1 decoded = InternalWrite1.decode(encoded);
                    equal(original, decoded, "round-trip " + address + "/" + register + "/" + value);
                    equal(original.hashCode(), decoded.hashCode(), "hashCode round-trip");
                    check(Arrays.equals(encoded, decoded.encode()), "re-encoded bytes round-trip");
                }
            }
        }
    }

    private static void testCliEncode() {
        for (String[] row : EXPECTED) {
            Result result = runCli("encode", row[0]);
            equal(0, result.code, row[0] + " encode exit code");
            equal("", result.err, row[0] + " encode stderr");
            check(result.out.contains("Command: " + row[0]), row[0] + " name in output");
            check(result.out.contains("Bytes: " + row[1]), row[0] + " bytes in output");
            check(result.out.contains("Confidence: " + row[2]), row[0] + " confidence in output");
            check(!result.out.contains("Confidence: " + ("Medium".equals(row[2]) ? "Low" : "Medium")),
                    row[0] + " must show only its own confidence");
            check(result.out.contains(Command.DISCLAIMER), row[0] + " caveat in output");
            check(result.out.contains("not been tested on a real robot"),
                    row[0] + " robot caveat in output");
            check(result.out.contains("minimum of the documented range"),
                    row[0] + " minimum-value caveat in output");
            check(result.out.contains("I2C register document"),
                    row[0] + " I2C document caveat in output");
        }
    }

    private static void testCliDecode() {
        Result forward = runCli("decode", "13", "41", "01");
        equal(0, forward.code, "decode GO_FORWARD exit code");
        equal("", forward.err, "decode GO_FORWARD stderr");
        check(forward.out.contains("Byte 0:"), "decode shows byte 0");
        check(forward.out.contains("Byte 1:"), "decode shows byte 1");
        check(forward.out.contains("Byte 2:"), "decode shows byte 2");
        check(forward.out.contains("ChunkType InternalWrite1"), "decode shows chunk type");
        check(forward.out.contains("InternalAddress 2 (Base)"), "decode shows module Base");
        check(forward.out.contains("RegisterIndex 1"), "decode shows register 1");
        check(forward.out.contains("RegisterValue1"), "decode shows value field");
        check(forward.out.contains("Catalog command: GO_FORWARD"), "decode matches GO_FORWARD");
        check(forward.out.contains("Confidence: Medium"), "decode shows Medium confidence");
        check(forward.out.contains(Command.DISCLAIMER), "decode shows caveat");

        Result arm = runCli("decode", "13", "81", "01");
        equal(0, arm.code, "decode ARM_MOVE exit code");
        check(arm.out.contains("InternalAddress 4 (Arms)"), "decode shows Arms");
        check(arm.out.contains("Catalog command: ARM_MOVE"), "decode matches ARM_MOVE");
        check(arm.out.contains("Confidence: Low"), "decode shows Low confidence");
        check(arm.out.contains(Command.DISCLAIMER), "decode ARM_MOVE shows caveat");

        Result unknown = runCli("decode", "13", "40", "01");
        equal(0, unknown.code, "decode valid non-command exit code");
        check(unknown.out.contains("InternalAddress 2 (Base)"), "non-command module");
        check(unknown.out.contains("RegisterIndex 0"), "non-command register");
        check(unknown.out.contains("Catalog command: none"), "non-command catalog result");
        check(!unknown.out.contains("Confidence:"), "non-command has no command confidence");
    }

    private static void testCliErrors() {
        Result noArgs = runCli();
        equal(2, noArgs.code, "no arguments exit code");
        check(noArgs.err.contains("Usage:"), "no arguments shows usage");
        equal("", noArgs.out, "no arguments stdout");

        equal(2, runCli("encode").code, "encode without name exit code");
        equal(2, runCli("decode").code, "decode without bytes exit code");
        equal(2, runCli("other", "x").code, "unknown mode exit code");

        Result unknownCommand = runCli("encode", "NOT_A_COMMAND");
        equal(1, unknownCommand.code, "unknown command exit code");
        equal("", unknownCommand.out, "unknown command stdout");
        check(unknownCommand.err.contains("unknown command: NOT_A_COMMAND"),
                "unknown command message: " + unknownCommand.err);
        check(unknownCommand.err.contains("GO_FORWARD")
                        && unknownCommand.err.contains("ARM_MOVE"),
                "unknown command lists available commands: " + unknownCommand.err);

        Result lowercase = runCli("encode", "go_forward");
        equal(1, lowercase.code, "command names are case-sensitive");
        equal("", lowercase.out, "lowercase command stdout");

        assertCliRejected(new String[] {"decode", "13", "4G", "01"},
                "invalid hexadecimal input", "bad hex digit");
        assertCliRejected(new String[] {"decode", "13410"},
                "odd number of hex digits", "odd hex digits");
        assertCliRejected(new String[] {"decode", ""},
                "no hexadecimal bytes", "empty hex input");
        assertCliRejected(new String[] {"decode", "0x"},
                "has no digits", "bare 0x prefix");
        assertCliRejected(new String[] {"decode", "zz"},
                "non-hexadecimal character", "letters outside hex");
        assertCliRejected(new String[] {"decode", "13", "41"},
                "too short", "CLI short frame");
        assertCliRejected(new String[] {"decode", "13", "41", "01", "00"},
                "too long", "CLI long frame");
        assertCliRejected(new String[] {"decode", "13", "E0", "00"},
                "out of range (0-6)", "CLI address 7");
        assertCliRejected(new String[] {"decode", "12", "41", "01"},
                "wrong chunk type", "CLI wrong type");
    }

    private static void testHexParsing() {
        byte[] expected = {0x13, 0x41, 0x01};
        check(Arrays.equals(expected, Hex.parse("13 41 01")), "spaced hex");
        check(Arrays.equals(expected, Hex.parse("134101")), "contiguous hex");
        check(Arrays.equals(expected, Hex.parse("0x13", "0x41", "0x01")), "0x-prefixed hex");
        check(Arrays.equals(expected, Hex.parse("13,41,01")), "comma-separated hex");
        check(Arrays.equals(new byte[] {0x13, (byte) 0xAB, 0x0F}, Hex.parse("13 ab 0f")),
                "lowercase digits");
        equal("13 AB 0F", Hex.format(Hex.parse("13 ab 0f")), "format uppercase");
    }

    private static void assertCliRejected(String[] args, String expectedText, String what) {
        Result result = runCli(args);
        equal(1, result.code, what + " exit code");
        equal("", result.out, what + " must not print partial output on stdout");
        check(result.err.contains(expectedText),
                what + " stderr must contain \"" + expectedText + "\": " + result.err);
    }

    private static byte[] bytes(String hex) {
        return Hex.parse(hex);
    }

    private static Result runCli(String... args) {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
        int code = Main.run(args, out, err);
        out.flush();
        err.flush();
        return new Result(code, outBytes.toString(StandardCharsets.UTF_8),
                errBytes.toString(StandardCharsets.UTF_8));
    }

    private static void test(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS " + name);
        } catch (Throwable failure) {
            failed++;
            System.out.println("FAIL " + name + ": " + failure.getMessage());
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void equal(Object expected, Object actual, String what) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(what + ": expected <" + expected + "> but was <" + actual + ">");
        }
    }

    private static <T extends Throwable> T expectThrows(Class<T> type, Runnable action, String what) {
        try {
            action.run();
        } catch (Throwable thrown) {
            if (type.isInstance(thrown)) {
                return type.cast(thrown);
            }
            throw new AssertionError(what + ": expected " + type.getSimpleName()
                    + " but got " + thrown, thrown);
        }
        throw new AssertionError(what + ": expected " + type.getSimpleName() + " but nothing was thrown");
    }

    private static final class Result {
        final int code;
        final String out;
        final String err;

        Result(int code, String out, String err) {
            this.code = code;
            this.out = out;
            this.err = err;
        }
    }
}
