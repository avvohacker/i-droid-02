package idroid.control;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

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

    private static final String EXPECTED_COMMANDS_JSON = "["
            + "{\"name\":\"GO_FORWARD\",\"frame\":\"13 41 01\",\"module\":\"Base\"},"
            + "{\"name\":\"STAND_UP\",\"frame\":\"13 49 04\",\"module\":\"Base\"},"
            + "{\"name\":\"SIT_DOWN\",\"frame\":\"13 49 08\",\"module\":\"Base\"},"
            + "{\"name\":\"HEAD_PAN_LEFT\",\"frame\":\"13 24 01\",\"module\":\"Head\"},"
            + "{\"name\":\"HEAD_PAN_RIGHT\",\"frame\":\"13 23 01\",\"module\":\"Head\"},"
            + "{\"name\":\"HEAD_TILT_UP\",\"frame\":\"13 21 01\",\"module\":\"Head\"},"
            + "{\"name\":\"HEAD_TILT_DOWN\",\"frame\":\"13 22 01\",\"module\":\"Head\"},"
            + "{\"name\":\"ARM_MOVE\",\"frame\":\"13 81 01\",\"module\":\"Arms\"}"
            + "]";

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
        test("InternalWriteOk reply 15 decodes and re-encodes to 15", ProtocolTest::testReplyOk);
        test("InternalWriteErr reply 14 decodes and re-encodes to 14", ProtocolTest::testReplyErr);
        test("type 19 (13 41 01) is rejected as a command, not a reply", ProtocolTest::testReplyRejectsCommandType);
        test("two-byte reply (15 00) is rejected as too long", ProtocolTest::testReplyTooLong);
        test("empty reply input is rejected as too short", ProtocolTest::testReplyTooShort);
        test("CLI reply 15 exits 0 and names InternalWriteOk", ProtocolTest::testCliReplyOk);
        test("CLI reply 14 exits 0 and names InternalWriteErr", ProtocolTest::testCliReplyErr);
        test("CLI reply 13 exits 1 and names the type it got", ProtocolTest::testCliReplyRejectsCommand);
        test("simulator answers InternalWriteOk for each of the eight catalogued commands",
                ProtocolTest::testSimulatorOkForCommands);
        test("simulator answers InternalWriteErr above address 6", ProtocolTest::testSimulatorErrAboveAddress6);
        test("failNext gives one InternalWriteErr and then InternalWriteOk", ProtocolTest::testSimulatorFailNext);
        test("simulator rejects non-command frames and accepts only type 19 command frames",
                ProtocolTest::testSimulatorRejectsNonCommand);
        test("StreamLink round trip over byte-array streams", ProtocolTest::testStreamLinkRoundTrip);
        test("StreamLink over an empty input fails with the timeout message", ProtocolTest::testStreamLinkTimeout);
        test("StreamLink keeps buffered extra bytes for the next exchange", ProtocolTest::testStreamLinkBuffersExtraBytes);
        test("StreamLink.openSerial passes the configured deadline through", ProtocolTest::testOpenSerialTimeout);
        test("StreamLink slow reply times out with the configured deadline and LinkTimeoutException",
                ProtocolTest::testStreamLinkSlowReplyTimeout);
        test("RobotSession counts one write and one ok reply and rejects a bad frame",
                ProtocolTest::testRobotSession);
        test("CLI send runs the offline simulator and rejects --fail with --port", ProtocolTest::testCliSend);
        test("runner plays a clean simulator script", ProtocolTest::testRunnerCleanRun);
        test("runner stops at an Err reply from the simulator", ProtocolTest::testRunnerStopsOnErr);
        test("runner with --keep-going continues past an Err reply from the simulator",
                ProtocolTest::testRunnerKeepGoing);
        test("runner ignores comments and blank lines", ProtocolTest::testRunnerCommentsAndBlankLines);
        test("runner rejects a malformed line and stops", ProtocolTest::testRunnerMalformedLine);
        test("runner reports a timeout and stops or continues with --keep-going",
                ProtocolTest::testRunnerTimeout);
        test("runner cooperative stop flag stops before a frame and during a pause",
                ProtocolTest::testRunnerCooperativeStop);
        test("CLI run plays a script file with the offline simulator", ProtocolTest::testCliRun);
        test("CLI serve rejects bad usage", ProtocolTest::testCliServeUsage);
        test("HTTP bridge health reports simulator mode and logs the request", ProtocolTest::testBridgeHealth);
        test("HTTP bridge command list returns the eight commands", ProtocolTest::testBridgeCommands);
        test("HTTP bridge good send returns the sent frame and reply 21", ProtocolTest::testBridgeSendOk);
        test("HTTP bridge rejects an unknown command with 400 and sends no frame",
                ProtocolTest::testBridgeUnknownCommand);
        test("HTTP bridge rejects a two-byte hex frame with 400 and sends no frame",
                ProtocolTest::testBridgeShortHex);
        test("HTTP bridge returns 200 with status err for a robot error reply", ProtocolTest::testBridgeRobotErr);
        test("HTTP bridge rejects bad JSON and wrong methods with 400",
                ProtocolTest::testBridgeBadJsonAndWrongMethod);
        test("HTTP bridge stops cleanly", ProtocolTest::testBridgeStopsCleanly);
        test("HTTP bridge page returns self-contained HTML", ProtocolTest::testBridgePage);
        test("HTTP bridge page carries the log and hex ids used by its script",
                ProtocolTest::testBridgePageIds);
        test("HTTP bridge halt during a routine stops before the next frame",
                ProtocolTest::testBridgeHaltDuringRoutine);
        test("HTTP bridge rejects a second run while one is running with 409",
                ProtocolTest::testBridgeRunConcurrent);
        test("HTTP bridge halted state blocks send and run without a log line",
                ProtocolTest::testBridgeHaltedBlocksSendAndRun);
        test("HTTP bridge page carries STOP and Resume controls",
                ProtocolTest::testBridgeHaltPage);
        test("HTTP bridge run runs the demo routine and lists scripts",
                ProtocolTest::testBridgeRunHappyPath);
        test("HTTP bridge run rejects an unknown routine with 400",
                ProtocolTest::testBridgeRunUnknown);
        test("HTTP bridge run rejects a name with .. or a path separator with 400",
                ProtocolTest::testBridgeRunBadName);
        test("HTTP bridge run rejects a bad JSON body with 400",
                ProtocolTest::testBridgeRunBadJson);
        test("HTTP bridge run rejects a bad delayMs with 400",
                ProtocolTest::testBridgeRunBadDelay);
        test("command log writes ordered JSON Lines with lowercase bytes and UTC timestamps",
                ProtocolTest::testCommandLogEntries);
        test("command log records the error message for a failed command",
                ProtocolTest::testCommandLogErrorOutcome);
        test("command log write failure warns once and does not abort commands",
                ProtocolTest::testCommandLogWriteFailure);
        test("CLI run --log appends across two sessions and no log option writes no file",
                ProtocolTest::testCliRunLogAppend);
        test("HTTP bridge /api/log returns 404 when the log is off",
                ProtocolTest::testBridgeLogOff);
        test("HTTP bridge /api/log applies limit, default 50 and maximum 500",
                ProtocolTest::testBridgeLogLimit);
        test("HTTP bridge serve logs sends and routines and shows them on the page",
                ProtocolTest::testBridgeLogServeAndPage);
        test("HTTP bridge without a token works as before and warns once at startup",
                ProtocolTest::testBridgeNoTokenWarning);
        test("HTTP bridge token protects every API endpoint with 401",
                ProtocolTest::testBridgeTokenAuth);
        test("HTTP bridge halt and resume require the token and only resume re-arms",
                ProtocolTest::testBridgeHaltToken);
        test("HTTP bridge 401 with token writes no CommandLog entry",
                ProtocolTest::testBridgeTokenNoLogOn401);
        test("HTTP bridge token comparison accepts only the exact token",
                ProtocolTest::testTokenCompare);
        test("HTTP bridge page asks for a token and never embeds it",
                ProtocolTest::testBridgeTokenPage);
        test("CLI serve validates --token and accepts it without a warning",
                ProtocolTest::testCliServeTokenRuntime);
        test("CLI serve warns once without a token and still works",
                ProtocolTest::testCliServeNoTokenRuntime);
        test("CLI serve reads IDROID_TOKEN and lets --token override it",
                ProtocolTest::testCliServeEnvToken);
        test("CLI serve --host 127.0.0.1 and the default stay loopback and answer",
                ProtocolTest::testCliServeHostLoopback);
        test("CLI serve rejects bad --host values with exit code 2 and one stderr line",
                ProtocolTest::testCliServeHostUsageErrors);
        test("CLI serve refuses a non-loopback --host without a token and binds nothing",
                ProtocolTest::testCliServeHostRefusedWithoutToken);
        test("HTTP bridge host decision, warning, URL and client rule stay offline-testable",
                ProtocolTest::testBridgeHostDecision);
        test("CLI --timeout-ms is accepted in send, run, replay and serve and health reports it",
                ProtocolTest::testCliTimeoutAccepted);
        test("CLI --timeout-ms rejects bad values with exit code 2 and one stderr line",
                ProtocolTest::testCliTimeoutUsageErrors);
        test("CLI --watchdog-ms accepts 0 to 600000 and rejects bad values with exit code 2",
                ProtocolTest::testWatchdogCliUsage);
        test("HTTP bridge watchdog stops an idle routine without leaving halt set",
                ProtocolTest::testWatchdogStopsRun);
        test("HTTP bridge authenticated health requests reset the watchdog timer",
                ProtocolTest::testWatchdogAuthenticatedHealthResetsTimer);
        test("HTTP bridge 401 responses do not reset the watchdog timer",
                ProtocolTest::testWatchdog401DoesNotResetTimer);
        test("HTTP bridge watchdog is off by default",
                ProtocolTest::testWatchdogOffByDefault);
        test("HTTP bridge page carries the watchdog keepalive logic",
                ProtocolTest::testWatchdogPage);
        test("HTTP bridge keepalive interval is one third of the watchdog with a 50 ms floor",
                ProtocolTest::testWatchdogKeepaliveMillis);
        test("replay sends recorded bytes in log order", ProtocolTest::testReplaySendsInOrder);
        test("replay --from and --to select an inclusive matching range",
                ProtocolTest::testReplayRange);
        test("replay skips malformed lines and range counts only matching entries",
                ProtocolTest::testReplaySkipsMalformed);
        test("replay stops at the first failure unless --keep-going is given",
                ProtocolTest::testReplayKeepGoing);
        test("replay --dry-run prints commands, sends nothing and opens no link",
                ProtocolTest::testReplayDryRun);
        test("replay --delay-ms pauses between commands", ProtocolTest::testReplayDelay);
        test("replay rejects bad options, missing files and out-of-range bounds",
                ProtocolTest::testReplayCliErrors);
        test("doctor clean environment reports six OK lines and exits 0",
                ProtocolTest::testDoctorCleanEnvironment);
        test("doctor missing device path fails naming existence",
                ProtocolTest::testDoctorMissingDevicePath);
        test("doctor unreadable device path fails naming readability",
                ProtocolTest::testDoctorUnreadableDevicePath);
        test("doctor directory device path fails naming directory",
                ProtocolTest::testDoctorDirectoryDevicePath);
        test("doctor unwritable device path fails naming writability",
                ProtocolTest::testDoctorUnwritableDevicePath);
        test("doctor without --port warns when no candidate exists",
                ProtocolTest::testDoctorNoCandidates);
        test("doctor token value never appears in output", ProtocolTest::testDoctorTokenNotPrinted);
        test("doctor occupied bridge port warns and still exits 0", ProtocolTest::testDoctorOccupiedPort);
        test("doctor summary counts match result statuses", ProtocolTest::testDoctorSummaryCounts);
        test("CLI doctor --port missing path prints FAIL and exits 1",
                ProtocolTest::testCliDoctorMissingDevicePath);
        test("CLI doctor rejects bad usage with usage and exit code 2",
                ProtocolTest::testCliDoctorUsageErrors);
        test("Doctor.toJson clean report gives ordered checks and counts",
                ProtocolTest::testDoctorJsonCleanReport);
        test("Doctor.toJson escapes quote, backslash and control characters",
                ProtocolTest::testDoctorJsonEscaping);
        test("Doctor.toJson never contains the token value",
                ProtocolTest::testDoctorJsonTokenNotPrinted);
        test("CLI doctor --json prints one JSON line and keeps exit codes",
                ProtocolTest::testCliDoctorJson);
        test("PortProbe default state reports FREE and OCCUPIED and SELF prints held line",
                ProtocolTest::testPortProbeState);
        test("HTTP bridge /api/doctor returns JSON and follows token auth",
                ProtocolTest::testBridgeDoctorEndpoint);
        test("RobotSession swaps link at runtime and sends later writes to the new link",
                ProtocolTest::testRobotSessionSwapLink);
        test("HTTP bridge reconnect with simulator succeeds and later sends work",
                ProtocolTest::testBridgeReconnectSimulator);
        test("HTTP bridge reconnect failure returns 502 and keeps the server usable",
                ProtocolTest::testBridgeReconnectFailure);
        test("HTTP bridge reconnect while halted returns 409",
                ProtocolTest::testBridgeReconnectHalted);
        test("HTTP bridge reconnect endpoint needs the token",
                ProtocolTest::testBridgeReconnectToken);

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

    private static void testReplyOk() {
        equal(21, InternalWriteReply.CHUNK_TYPE_OK, "CHUNK_TYPE_OK constant");
        equal(1, InternalWriteReply.FRAME_LENGTH, "FRAME_LENGTH constant");
        InternalWriteReply reply = InternalWriteReply.decode(bytes("15"));
        check(reply.ok(), "reply 15 must be InternalWriteOk");
        equal("15", Hex.format(reply.encode()), "InternalWriteOk re-encoded bytes");
        equal(reply, InternalWriteReply.decode(bytes("15")), "InternalWriteOk equals");
        equal(reply.hashCode(), InternalWriteReply.decode(bytes("15")).hashCode(),
                "InternalWriteOk hashCode");
        check(reply.toString().contains("InternalWriteOk"), "InternalWriteOk toString: " + reply);
        check(InternalWriteReply.CAVEAT.contains("docs/research/bluetooth-chunks.md"),
                "reply caveat names the source document");
        check(InternalWriteReply.CAVEAT.contains("not been seen on a real robot"),
                "reply caveat says the frames were not seen on a real robot");
        check(InternalWriteReply.CAVEAT.contains("no address and no register"),
                "reply caveat says a reply has no address and no register");
        check(InternalWriteReply.CAVEAT.contains("strictly serialised"),
                "reply caveat states the serialised link condition");
        check(InternalWriteReply.CAVEAT.contains("our reading, not a documented fact"),
                "reply caveat marks the pairing rule as our reading");
    }

    private static void testReplyErr() {
        equal(20, InternalWriteReply.CHUNK_TYPE_ERR, "CHUNK_TYPE_ERR constant");
        InternalWriteReply reply = InternalWriteReply.decode(bytes("14"));
        check(!reply.ok(), "reply 14 must be InternalWriteErr");
        equal("14", Hex.format(reply.encode()), "InternalWriteErr re-encoded bytes");
        equal(reply, InternalWriteReply.decode(bytes("14")), "InternalWriteErr equals");
        equal(reply.hashCode(), InternalWriteReply.decode(bytes("14")).hashCode(),
                "InternalWriteErr hashCode");
        check(reply.toString().contains("InternalWriteErr"), "InternalWriteErr toString: " + reply);
    }

    private static void testReplyRejectsCommandType() {
        ProtocolException command = expectThrows(ProtocolException.class,
                () -> InternalWriteReply.decode(bytes("13 41 01")), "type 19 frame");
        check(command.getMessage().contains("got 19"), command.getMessage());
        check(command.getMessage().contains("0x13"), command.getMessage());
        check(command.getMessage().contains("only the two reply types are accepted here"),
                command.getMessage());
        check(command.getMessage().contains("command from the PC, not a reply"), command.getMessage());

        ProtocolException single = expectThrows(ProtocolException.class,
                () -> InternalWriteReply.decode(bytes("13")), "single type 19 frame");
        check(single.getMessage().contains("not a reply"), single.getMessage());
    }

    private static void testReplyTooLong() {
        ProtocolException tooLong = expectThrows(ProtocolException.class,
                () -> InternalWriteReply.decode(bytes("15 00")), "two-byte reply");
        check(tooLong.getMessage().contains("too long"), tooLong.getMessage());
        check(tooLong.getMessage().contains("got 2"), tooLong.getMessage());
        check(tooLong.getMessage().contains("15 00"), tooLong.getMessage());
    }

    private static void testReplyTooShort() {
        ProtocolException empty = expectThrows(ProtocolException.class,
                () -> InternalWriteReply.decode(new byte[0]), "empty reply");
        check(empty.getMessage().contains("too short"), empty.getMessage());
        check(empty.getMessage().contains("got 0"), empty.getMessage());
        ProtocolException nullFrame = expectThrows(ProtocolException.class,
                () -> InternalWriteReply.decode(null), "null reply");
        check(nullFrame.getMessage().contains("null"), nullFrame.getMessage());
    }

    private static void testCliReplyOk() {
        Result result = runCli("reply", "15");
        equal(0, result.code, "CLI reply 15 exit code");
        equal("", result.err, "CLI reply 15 stderr");
        check(result.out.contains("InternalWriteOk"), "CLI reply 15 names InternalWriteOk: " + result.out);
        check(result.out.contains("Frame: 15"), "CLI reply 15 shows the frame: " + result.out);
        check(result.out.contains("robot to PC"), "CLI reply 15 shows the direction: " + result.out);
        check(result.out.contains("the module accepted the I2C register write"),
                "CLI reply 15 shows the meaning: " + result.out);
        check(result.out.contains(InternalWriteReply.CAVEAT), "CLI reply 15 shows the caveat");
        check(!result.out.contains("does not say why the write failed"),
                "CLI reply 15 must not show the error failure line");
        check(runCli("other", "x").err.contains("encode") , "unknown mode names encode");
        check(runCli("other", "x").err.contains("decode"), "unknown mode names decode");
        check(runCli("other", "x").err.contains("reply"), "unknown mode names reply");
    }

    private static void testCliReplyErr() {
        Result result = runCli("reply", "14");
        equal(0, result.code, "CLI reply 14 exit code");
        equal("", result.err, "CLI reply 14 stderr");
        check(result.out.contains("InternalWriteErr"), "CLI reply 14 names InternalWriteErr: " + result.out);
        check(result.out.contains("Frame: 14"), "CLI reply 14 shows the frame: " + result.out);
        check(result.out.contains("robot to PC"), "CLI reply 14 shows the direction: " + result.out);
        check(result.out.contains("the module refused the I2C register write"),
                "CLI reply 14 shows the meaning: " + result.out);
        check(result.out.contains("the frame does not say why the write failed"),
                "CLI reply 14 says the frame does not give the failure reason: " + result.out);
        check(result.out.contains(InternalWriteReply.CAVEAT), "CLI reply 14 shows the caveat");
    }

    private static void testCliReplyRejectsCommand() {
        Result result = runCli("reply", "13");
        equal(1, result.code, "CLI reply 13 exit code");
        equal("", result.out, "CLI reply 13 stdout");
        check(result.err.contains("got 19"), "CLI reply 13 stderr names decimal type 19: " + result.err);
        check(result.err.contains("0x13"), "CLI reply 13 stderr names hex type 0x13: " + result.err);
        check(result.err.contains("command from the PC, not a reply"),
                "CLI reply 13 stderr says type 19 is a command, not a reply: " + result.err);
        Result missing = runCli("reply");
        equal(2, missing.code, "reply without bytes exit code");
        check(missing.err.contains("reply needs hexadecimal bytes"),
                "reply without bytes shows the reply usage: " + missing.err);
        check(missing.err.contains("reply <hex bytes>"),
                "usage lists the reply mode: " + missing.err);
    }

    private static void testSimulatorOkForCommands() {
        SimulatedLink link = new SimulatedLink();
        try {
            for (String[] row : EXPECTED) {
                Command command = CommandCatalog.requireByName(row[0]);
                byte[] reply = exchange(link, command.encoded());
                equal("15", Hex.format(reply), row[0] + " simulator reply");
                check(InternalWriteReply.decode(reply).ok(), row[0] + " simulator reply must be ok");
            }
            equal("15", Hex.format(exchange(link, bytes("13 40 01"))),
                    "simulator accepts a non-catalog type 19 frame with a valid address");
            check(SimulatedLink.CAVEAT.contains("encodes our reading of the protocol"),
                    "simulator caveat: " + SimulatedLink.CAVEAT);
            check(SimulatedLink.CAVEAT.contains("never been compared with a real robot"),
                    "simulator caveat: " + SimulatedLink.CAVEAT);
        } finally {
            link.close();
        }
    }

    private static void testSimulatorErrAboveAddress6() {
        SimulatedLink link = new SimulatedLink();
        try {
            byte[] address7 = link.exchange(bytes("13 E0 00"));
            equal("14", Hex.format(address7), "address 7 simulator reply");
            check(!InternalWriteReply.decode(address7).ok(), "address 7 reply must be InternalWriteErr");
            byte[] address7Max = exchange(link, new byte[] {19, (byte) ((7 << 5) | 31), (byte) 0xFF});
            equal("14", Hex.format(address7Max), "address 7 maximum register reply");
        } finally {
            link.close();
        }
    }

    private static void testSimulatorFailNext() {
        SimulatedLink link = new SimulatedLink();
        try {
            link.failNext();
            equal("14", Hex.format(exchange(link, bytes("13 49 04"))), "first reply after failNext");
            equal("15", Hex.format(exchange(link, bytes("13 49 04"))), "second reply after failNext");
            link.failNext();
            equal("14", Hex.format(exchange(link, bytes("13 41 01"))), "failNext again");
            equal("15", Hex.format(exchange(link, bytes("13 41 01"))), "normal behaviour resumes");
        } finally {
            link.close();
        }
    }

    private static void testSimulatorRejectsNonCommand() {
        SimulatedLink link = new SimulatedLink();
        try {
            ProtocolException replyFrame = expectThrows(ProtocolException.class,
                    () -> exchange(link, bytes("15")), "reply frame sent to simulator");
            check(replyFrame.getMessage().contains("simulator answers only command frames"),
                    replyFrame.getMessage());
            check(replyFrame.getMessage().contains("0x15"), replyFrame.getMessage());
            ProtocolException empty = expectThrows(ProtocolException.class,
                    () -> exchange(link, new byte[0]), "empty frame sent to simulator");
            check(empty.getMessage().contains("empty"), empty.getMessage());
            ProtocolException nullFrame = expectThrows(ProtocolException.class,
                    () -> exchange(link, null), "null frame sent to simulator");
            check(nullFrame.getMessage().contains("null"), nullFrame.getMessage());
        } finally {
            link.close();
        }
    }

    private static void testStreamLinkRoundTrip() {
        byte[] command = bytes("13 49 04");
        ByteArrayInputStream input = new ByteArrayInputStream(bytes("15"));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        StreamLink link = new StreamLink(input, output);
        try {
            byte[] reply = exchange(link, command);
            equal("15", Hex.format(reply), "StreamLink reply");
            check(Arrays.equals(command, output.toByteArray()),
                    "StreamLink wrote the exact frame: " + Hex.format(output.toByteArray()));
            ProtocolException nullFrame = expectThrows(ProtocolException.class,
                    () -> exchange(link, null), "null frame on StreamLink");
            check(nullFrame.getMessage().contains("null"), nullFrame.getMessage());
            ProtocolException emptyFrame = expectThrows(ProtocolException.class,
                    () -> exchange(link, new byte[0]), "empty frame on StreamLink");
            check(emptyFrame.getMessage().contains("empty"), emptyFrame.getMessage());
            ProtocolException oversized = expectThrows(ProtocolException.class,
                    () -> exchange(link, bytes("13 41 01 00")), "oversized frame on StreamLink");
            check(oversized.getMessage().contains("too long"), oversized.getMessage());
        } finally {
            link.close();
            link.close();
        }
    }

    private static void testStreamLinkTimeout() {
        ByteArrayInputStream empty = new ByteArrayInputStream(new byte[0]);
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        StreamLink link = new StreamLink(empty, output, 50L);
        try {
            ProtocolException timeout = expectThrows(ProtocolException.class,
                    () -> exchange(link, bytes("13 41 01")), "empty input timeout");
            check(timeout.getMessage().contains("timeout"), timeout.getMessage());
            check(timeout.getMessage().contains("50 ms"), timeout.getMessage());
            check(timeout.getMessage().contains("13 41 01"), timeout.getMessage());
            check(Arrays.equals(bytes("13 41 01"), output.toByteArray()),
                    "frame written before the timeout: " + Hex.format(output.toByteArray()));
        } finally {
            link.close();
        }
    }

    private static void testStreamLinkBuffersExtraBytes() {
        ByteArrayInputStream input = new ByteArrayInputStream(bytes("15 14 15"));
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        StreamLink link = new StreamLink(input, output, 50L);
        try {
            equal("15", Hex.format(exchange(link, bytes("13 49 04"))), "first buffered reply");
            equal("14", Hex.format(exchange(link, bytes("13 41 01"))), "second buffered reply");
            equal("15", Hex.format(exchange(link, bytes("13 49 04"))), "third buffered reply");
            check(Arrays.equals(bytes("13 49 04 13 41 01 13 49 04"), output.toByteArray()),
                    "every frame written: " + Hex.format(output.toByteArray()));
            equal(0, input.available(), "no unread bytes left in the stream");
        } finally {
            link.close();
        }
    }

    private static void testRobotSession() {
        SimulatedLink simulator = new SimulatedLink();
        RobotSession session = new RobotSession(simulator);
        try {
            InternalWriteReply ok = session.write(CommandCatalog.requireByName("STAND_UP").frame());
            check(ok.ok(), "session ok reply");
            equal(1L, session.writes(), "write counter");
            equal(1L, session.okReplies(), "ok counter");
            equal(0L, session.errReplies(), "err counter");
            check(session.toString().contains("writes=1"), "session toString: " + session);
            simulator.failNext();
            InternalWriteReply err = session.write(CommandCatalog.requireByName("SIT_DOWN").frame());
            check(!err.ok(), "session err reply");
            equal(2L, session.writes(), "write counter after err");
            equal(1L, session.okReplies(), "ok counter after err");
            equal(1L, session.errReplies(), "err counter after err");
        } finally {
            simulator.close();
        }

        Link badFrame = new Link() {
            @Override
            public byte[] exchange(byte[] frame) {
                return bytes("13 41 01");
            }

            @Override
            public void close() {
            }
        };
        RobotSession badSession = new RobotSession(badFrame);
        ProtocolException rejected = expectThrows(ProtocolException.class,
                () -> badSession.write(CommandCatalog.requireByName("GO_FORWARD").frame()),
                "bad reply frame");
        check(rejected.getMessage().contains("not a reply"), rejected.getMessage());
        equal(0L, badSession.writes(), "bad reply must not count as a completed write");

        Link ioFailure = new Link() {
            @Override
            public byte[] exchange(byte[] frame) throws IOException {
                throw new IOException("port closed");
            }

            @Override
            public void close() {
            }
        };
        RobotSession ioSession = new RobotSession(ioFailure);
        ProtocolException wrapped = expectThrows(ProtocolException.class,
                () -> ioSession.write(CommandCatalog.requireByName("GO_FORWARD").frame()),
                "link I/O failure");
        check(wrapped.getMessage().contains("13 41 01"), wrapped.getMessage());
        check(wrapped.getMessage().contains("port closed"), wrapped.getMessage());
    }

    private static void testCliSend() {
        Result ok = runCli("send", "encode:STAND_UP");
        equal(0, ok.code, "CLI send encode exit code");
        equal("", ok.err, "CLI send encode stderr");
        check(ok.out.contains("Command: STAND_UP"), "send shows command name: " + ok.out);
        check(ok.out.contains("Bytes sent: 13 49 04"), "send shows bytes sent: " + ok.out);
        check(ok.out.contains("Reply frame: 15"), "send shows reply frame: " + ok.out);
        check(ok.out.contains("InternalWriteOk"), "send shows InternalWriteOk: " + ok.out);
        check(ok.out.contains("the module accepted the I2C register write"),
                "send shows ok meaning: " + ok.out);
        check(ok.out.contains("writes=1"), "send shows write counter: " + ok.out);
        check(ok.out.contains("okReplies=1"), "send shows ok counter: " + ok.out);
        check(ok.out.contains("errReplies=0"), "send shows err counter: " + ok.out);
        check(ok.out.contains(InternalWriteReply.CAVEAT), "send shows reply caveat");
        check(ok.out.contains(SimulatedLink.CAVEAT), "send shows simulator caveat");

        Result hexOk = runCli("send", "hex:13", "49", "04");
        equal(0, hexOk.code, "CLI send hex exit code");
        check(hexOk.out.contains("Command: STAND_UP"), "send hex names catalog command: " + hexOk.out);

        Result fail = runCli("send", "hex:13", "49", "04", "--fail");
        equal(1, fail.code, "CLI send --fail exit code");
        equal("", fail.err, "CLI send --fail stderr");
        check(fail.out.contains("Reply frame: 14"), "send --fail shows reply frame: " + fail.out);
        check(fail.out.contains("InternalWriteErr"), "send --fail shows InternalWriteErr: " + fail.out);
        check(fail.out.contains("the module refused the I2C register write"),
                "send --fail shows err meaning: " + fail.out);
        check(fail.out.contains("does not say why the write failed"),
                "send --fail says the reason is missing: " + fail.out);
        check(fail.out.contains("errReplies=1"), "send --fail shows err counter: " + fail.out);

        Result conflict = runCli("send", "hex:13", "49", "04", "--fail", "--port",
                "/dev/rfcomm-does-not-exist");
        equal(2, conflict.code, "send --fail with --port exit code");
        equal("", conflict.out, "send --fail with --port stdout");
        check(conflict.err.contains("--fail") && conflict.err.contains("--port"),
                "send conflict message: " + conflict.err);

        equal(2, runCli("send").code, "send without command exit code");
        equal(1, runCli("send", "hex:GG").code, "send invalid hex exit code");
        equal(1, runCli("send", "encode:NOT_A_COMMAND").code, "send unknown command exit code");
        Result nonCommand = runCli("send", "hex:15", "41", "01");
        equal(1, nonCommand.code, "send reply frame as command exit code");
        equal("", nonCommand.out, "send reply frame stdout");
        check(nonCommand.err.contains("wrong chunk type"), "send reply frame stderr: " + nonCommand.err);
        Result shortFrame = runCli("send", "hex:15");
        equal(1, shortFrame.code, "send short frame exit code");
        equal("", shortFrame.out, "send short frame stdout");
        check(shortFrame.err.contains("too short"), "send short frame stderr: " + shortFrame.err);
        Result unknownMode = runCli("other", "x");
        check(unknownMode.err.contains("send"), "unknown mode message names send: " + unknownMode.err);
    }

    private static void testRunnerCleanRun() {
        SimulatedLink simulator = new SimulatedLink();
        try {
            RobotSession session = new RobotSession(simulator);
            ScriptOutcome run = runScriptLines(List.of("GO_FORWARD", "13 49 04"), session, false);
            equal(2L, run.result.sent(), "clean sent");
            equal(2L, run.result.ok(), "clean ok");
            equal(0L, run.result.err(), "clean err");
            equal(0L, run.result.timedOut(), "clean timed out");
            check(!run.result.stopped(), "clean run must not stop early");
            check(run.result.clean(), "clean run must be clean");
            equal("Line 1: sent 13 41 01 -> Ok 21\n"
                            + "Line 2: sent 13 49 04 -> Ok 21\n"
                            + "Summary: sent=2, ok=2, err=0, timed out=0\n",
                    run.out, "clean runner output");
            equal("", run.err, "clean runner stderr");
        } finally {
            simulator.close();
        }
    }

    private static void testRunnerStopsOnErr() {
        SimulatedLink simulator = new SimulatedLink();
        try {
            simulator.failNext();
            RobotSession session = new RobotSession(simulator);
            ScriptOutcome run = runScriptLines(List.of("STAND_UP", "GO_FORWARD"), session, false);
            equal(1L, run.result.sent(), "err stop sent");
            equal(0L, run.result.ok(), "err stop ok");
            equal(1L, run.result.err(), "err stop err");
            equal(0L, run.result.timedOut(), "err stop timed out");
            check(run.result.stopped(), "err stop must mark the run stopped");
            check(!run.result.clean(), "err stop must not be clean");
            equal("Line 1: sent 13 49 04 -> Err 20\n"
                            + "Summary: sent=1, ok=0, err=1, timed out=0\n",
                    run.out, "err stop runner output");
            equal("", run.err, "err stop runner stderr");
        } finally {
            simulator.close();
        }
    }

    private static void testRunnerKeepGoing() {
        SimulatedLink simulator = new SimulatedLink();
        try {
            simulator.failNext();
            RobotSession session = new RobotSession(simulator);
            ScriptOutcome run = runScriptLines(List.of("STAND_UP", "GO_FORWARD"), session, true);
            equal(2L, run.result.sent(), "keep-going sent");
            equal(1L, run.result.ok(), "keep-going ok");
            equal(1L, run.result.err(), "keep-going err");
            equal(0L, run.result.timedOut(), "keep-going timed out");
            check(!run.result.stopped(), "keep-going must reach the end");
            check(!run.result.clean(), "keep-going run with an Err must not be clean");
            equal("Line 1: sent 13 49 04 -> Err 20\n"
                            + "Line 2: sent 13 41 01 -> Ok 21\n"
                            + "Summary: sent=2, ok=1, err=1, timed out=0\n",
                    run.out, "keep-going runner output");
            equal("", run.err, "keep-going runner stderr");
        } finally {
            simulator.close();
        }
    }

    private static void testRunnerCommentsAndBlankLines() {
        SimulatedLink simulator = new SimulatedLink();
        try {
            RobotSession session = new RobotSession(simulator);
            ScriptOutcome run = runScriptLines(
                    List.of("# start", "", "   ", "  # indented comment", "GO_FORWARD", "13 49 04"),
                    session, false);
            equal(2L, run.result.sent(), "comments sent");
            equal(2L, run.result.ok(), "comments ok");
            equal(0L, run.result.err(), "comments err");
            equal(0L, run.result.timedOut(), "comments timed out");
            check(run.result.clean(), "comments run must be clean");
            equal("Line 5: sent 13 41 01 -> Ok 21\n"
                            + "Line 6: sent 13 49 04 -> Ok 21\n"
                            + "Summary: sent=2, ok=2, err=0, timed out=0\n",
                    run.out, "comments runner output");
            equal("", run.err, "comments runner stderr");
        } finally {
            simulator.close();
        }
    }

    private static void testRunnerMalformedLine() {
        SimulatedLink simulator = new SimulatedLink();
        try {
            RobotSession session = new RobotSession(simulator);
            ScriptOutcome run = runScriptLines(
                    List.of("GO_FORWARD", "NOT A FRAME", "STAND_UP"), session, true);
            equal(1L, run.result.sent(), "malformed sent");
            equal(1L, run.result.ok(), "malformed ok");
            equal(0L, run.result.err(), "malformed err");
            equal(0L, run.result.timedOut(), "malformed timed out");
            check(run.result.stopped(), "malformed line must stop the run");
            check(!run.result.clean(), "malformed run must not be clean");
            equal("Line 1: sent 13 41 01 -> Ok 21\n"
                            + "Summary: sent=1, ok=1, err=0, timed out=0\n",
                    run.out, "malformed runner output");
            check(run.err.contains("line 2"), "malformed stderr names line 2: " + run.err);
            check(run.err.contains("neither a catalog command nor a valid InternalWrite1 hex frame"),
                    "malformed stderr names the line problem: " + run.err);
        } finally {
            simulator.close();
        }
    }

    private static void testRunnerTimeout() {
        StreamLink link = new StreamLink(new ByteArrayInputStream(new byte[0]),
                new ByteArrayOutputStream(), 20L);
        try {
            RobotSession session = new RobotSession(link);
            ScriptOutcome stop = runScriptLines(List.of("GO_FORWARD", "STAND_UP"), session, false);
            equal(1L, stop.result.sent(), "timeout stop sent");
            equal(0L, stop.result.ok(), "timeout stop ok");
            equal(0L, stop.result.err(), "timeout stop err");
            equal(1L, stop.result.timedOut(), "timeout stop timed out");
            check(stop.result.stopped(), "timeout stop must stop the run");
            check(!stop.result.clean(), "timeout stop must not be clean");
            equal("Line 1: sent 13 41 01 -> timeout\n"
                            + "Summary: sent=1, ok=0, err=0, timed out=1\n",
                    stop.out, "timeout stop runner output");
            equal("", stop.err, "timeout stop runner stderr");

            ScriptOutcome keep = runScriptLines(List.of("GO_FORWARD", "STAND_UP"), session, true);
            equal(2L, keep.result.sent(), "timeout keep sent");
            equal(0L, keep.result.ok(), "timeout keep ok");
            equal(0L, keep.result.err(), "timeout keep err");
            equal(2L, keep.result.timedOut(), "timeout keep timed out");
            check(!keep.result.stopped(), "timeout keep must reach the end");
            check(!keep.result.clean(), "timeout keep must not be clean");
            equal("Line 1: sent 13 41 01 -> timeout\n"
                            + "Line 2: sent 13 49 04 -> timeout\n"
                            + "Summary: sent=2, ok=0, err=0, timed out=2\n",
                    keep.out, "timeout keep runner output");
            equal("", keep.err, "timeout keep runner stderr");
        } finally {
            link.close();
        }
    }

    private static void testRunnerCooperativeStop() {
        SimulatedLink simulator = new SimulatedLink();
        try {
            RobotSession session = new RobotSession(simulator);
            ScriptRunner.StopFlag beforeFlag = new ScriptRunner.StopFlag();
            beforeFlag.requestStop();
            ByteArrayOutputStream beforeOutBytes = new ByteArrayOutputStream();
            ByteArrayOutputStream beforeErrBytes = new ByteArrayOutputStream();
            PrintStream beforeOut = new PrintStream(beforeOutBytes, true, StandardCharsets.UTF_8);
            PrintStream beforeErr = new PrintStream(beforeErrBytes, true, StandardCharsets.UTF_8);
            ScriptRunner.Result before = ScriptRunner.runLines(
                    List.of("GO_FORWARD", "STAND_UP"), session, false,
                    beforeOut, beforeErr, 0, beforeFlag);
            beforeOut.flush();
            beforeErr.flush();
            equal(0L, before.sent(), "stop before first frame sent");
            check(before.stopped(), "stop before first frame marks stopped");
            check(before.stopRequested(), "stop before first frame records stop request");
            check(!before.clean(), "stop before first frame is not clean");
            equal(0L, session.writes(), "stop before first frame sends no frame");
            equal("Summary: sent=0, ok=0, err=0, timed out=0\n",
                    beforeOutBytes.toString(StandardCharsets.UTF_8), "stop before summary");
            equal("", beforeErrBytes.toString(StandardCharsets.UTF_8), "stop before stderr");

            ScriptRunner.StopFlag pauseFlag = new ScriptRunner.StopFlag();
            Thread stopper = new Thread(() -> {
                try {
                    Thread.sleep(60L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
                pauseFlag.requestStop();
            }, "idroid-script-stop-test");
            stopper.setDaemon(true);
            stopper.start();
            long started = System.nanoTime();
            ScriptOutcome paused = runScriptLinesWithStop(
                    List.of("GO_FORWARD", "STAND_UP", "SIT_DOWN"),
                    session, false, 2000L, pauseFlag);
            long elapsedMillis = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - started);
            joinQuietly(stopper, 2000L);
            equal(1L, paused.result.sent(), "stop during pause sent");
            equal(1L, paused.result.ok(), "stop during pause ok");
            equal(0L, paused.result.err(), "stop during pause err");
            equal(0L, paused.result.timedOut(), "stop during pause timed out");
            check(paused.result.stopped(), "stop during pause marks stopped");
            check(paused.result.stopRequested(), "stop during pause records stop request");
            check(!paused.result.clean(), "stop during pause is not clean");
            check(elapsedMillis < 1000L,
                    "stop during a 2000 ms pause must act quickly, took " + elapsedMillis + " ms");
            equal("Line 1: sent 13 41 01 -> Ok 21\n"
                            + "Summary: sent=1, ok=1, err=0, timed out=0\n",
                    paused.out, "stop during pause output");
            equal("", paused.err, "stop during pause stderr");
        } finally {
            simulator.close();
        }
    }

    private static void testCliRun() {
        Path script = null;
        try {
            script = Files.createTempFile("idroid-run-", ".txt");
            Files.writeString(script, "# demo script\nSTAND_UP\n\n13 41 01\n", StandardCharsets.UTF_8);
            Result ok = runCli("run", script.toString());
            equal(0, ok.code, "CLI run exit code");
            equal("", ok.err, "CLI run stderr");
            equal("Line 2: sent 13 49 04 -> Ok 21\n"
                            + "Line 4: sent 13 41 01 -> Ok 21\n"
                            + "Summary: sent=2, ok=2, err=0, timed out=0\n",
                    ok.out, "CLI run output");

            Result missing = runCli("run");
            equal(2, missing.code, "CLI run without file exit code");
            equal("", missing.out, "CLI run without file stdout");
            check(missing.err.contains("run needs a script file"),
                    "CLI run without file message: " + missing.err);

            Path missingPath = script.resolveSibling(script.getFileName().toString() + ".missing");
            Result unreadable = runCli("run", missingPath.toString());
            equal(1, unreadable.code, "CLI run missing file exit code");
            equal("", unreadable.out, "CLI run missing file stdout");
            check(unreadable.err.contains("cannot read script file"),
                    "CLI run missing file message: " + unreadable.err);

            Result duplicate = runCli("run", script.toString(), script.toString());
            equal(2, duplicate.code, "CLI run two files exit code");
            check(duplicate.err.contains("run takes exactly one script file"),
                    "CLI run two files message: " + duplicate.err);
            Result unknownOption = runCli("run", script.toString(), "--bogus");
            equal(2, unknownOption.code, "CLI run unknown option exit code");
            check(unknownOption.err.contains("unknown run option: --bogus"),
                    "CLI run unknown option message: " + unknownOption.err);
            Result missingPort = runCli("run", script.toString(), "--port");
            equal(2, missingPort.code, "CLI run missing --port value exit code");
            check(missingPort.err.contains("--port needs a device path"),
                    "CLI run missing --port value message: " + missingPort.err);
            Result unknownMode = runCli("other", "x");
            check(unknownMode.err.contains("run"),
                    "unknown mode message names run: " + unknownMode.err);
        } catch (IOException e) {
            throw new AssertionError("temp script I/O failed: " + e, e);
        } finally {
            if (script != null) {
                try {
                    Files.deleteIfExists(script);
                } catch (IOException ignored) {
                    // Test cleanup is best effort.
                }
            }
        }
    }

    private static void testCliServeUsage() {
        Result badPort = runCli("serve", "--port", "not-a-number");
        equal(2, badPort.code, "serve bad port exit code");
        equal("", badPort.out, "serve bad port stdout");
        check(badPort.err.contains("numeric TCP port"), "serve bad port message: " + badPort.err);

        Result outOfRange = runCli("serve", "--port", "70000");
        equal(2, outOfRange.code, "serve out of range port exit code");
        check(outOfRange.err.contains("out of range (0-65535)"),
                "serve out of range port message: " + outOfRange.err);

        Result missingPort = runCli("serve", "--port");
        equal(2, missingPort.code, "serve missing port value exit code");
        check(missingPort.err.contains("--port needs a TCP port"),
                "serve missing port value message: " + missingPort.err);

        Result missingSerial = runCli("serve", "--serial");
        equal(2, missingSerial.code, "serve missing serial value exit code");
        check(missingSerial.err.contains("--serial needs a device path"),
                "serve missing serial value message: " + missingSerial.err);

        Result missingToken = runCli("serve", "--token");
        equal(2, missingToken.code, "serve missing token value exit code");
        check(missingToken.err.contains("--token needs a value"),
                "serve missing token value message: " + missingToken.err);

        Result emptyToken = runCli("serve", "--token", "");
        equal(2, emptyToken.code, "serve empty token exit code");
        check(emptyToken.err.contains("--token needs a value"),
                "serve empty token message: " + emptyToken.err);

        Result duplicateToken = runCli("serve", "--token", "one", "--token", "two");
        equal(2, duplicateToken.code, "serve duplicate token exit code");
        check(duplicateToken.err.contains("--token given more than once"),
                "serve duplicate token message: " + duplicateToken.err);

        Result unknownOption = runCli("serve", "--bogus");
        equal(2, unknownOption.code, "serve unknown option exit code");
        check(unknownOption.err.contains("unknown serve option: --bogus"),
                "serve unknown option message: " + unknownOption.err);

        Result positional = runCli("serve", "extra");
        equal(2, positional.code, "serve positional exit code");
        check(positional.err.contains("serve takes no positional arguments"),
                "serve positional message: " + positional.err);

        Result unknownMode = runCli("other", "x");
        check(unknownMode.err.contains("serve"),
                "unknown mode message names serve: " + unknownMode.err);
    }

    private static void testBridgeHealth() {
        SimulatedLink simulator = new SimulatedLink();
        ByteArrayOutputStream logBytes = new ByteArrayOutputStream();
        PrintStream log = new PrintStream(logBytes, true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal(200, health.status, "health status");
            equal("application/json", health.contentType, "health content type");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body, "health body");
            String logs = logBytes.toString(StandardCharsets.UTF_8);
            check(logs.contains("Listening on http://127.0.0.1:" + port),
                    "listening log: " + logs);
            check(logs.contains("GET /api/health -> 200"), "request log: " + logs);
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeCommands() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            HttpResult result = httpRequest(bridge.port(), "GET", "/api/commands", null);
            equal(200, result.status, "commands status");
            equal("application/json", result.contentType, "commands content type");
            equal(EXPECTED_COMMANDS_JSON, result.body, "commands body");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeSendOk() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult commandSend = httpRequest(port, "POST", "/api/send", "{\"command\":\"GO_FORWARD\"}");
            equal(200, commandSend.status, "command send status");
            equal("application/json", commandSend.contentType, "command send content type");
            equal("{\"sent\":\"13 41 01\",\"reply\":\"21\",\"status\":\"ok\"}",
                    commandSend.body, "command send body");

            HttpResult hexSend = httpRequest(port, "POST", "/api/send", "{\"hex\":\"13 49 04\"}");
            equal(200, hexSend.status, "hex send status");
            equal("{\"sent\":\"13 49 04\",\"reply\":\"21\",\"status\":\"ok\"}",
                    hexSend.body, "hex send body");

            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":2,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "health main count after two sends");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeUnknownCommand() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult result = httpRequest(port, "POST", "/api/send", "{\"command\":\"NOT_A_COMMAND\"}");
            equal(400, result.status, "unknown command status");
            equal("application/json", result.contentType, "unknown command content type");
            check(result.body.startsWith("{\"error\":"), "unknown command error body: " + result.body);
            check(result.body.contains("unknown command: NOT_A_COMMAND"),
                    "unknown command error message: " + result.body);
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "health main count after rejected command");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeShortHex() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult result = httpRequest(port, "POST", "/api/send", "{\"hex\":\"13 41\"}");
            equal(400, result.status, "short hex status");
            equal("application/json", result.contentType, "short hex content type");
            check(result.body.startsWith("{\"error\":"), "short hex error body: " + result.body);
            check(result.body.contains("too short"), "short hex error message: " + result.body);
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "health main count after short hex");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeRobotErr() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            simulator.failNext();
            int port = bridge.port();
            HttpResult result = httpRequest(port, "POST", "/api/send", "{\"hex\":\"13 49 04\"}");
            equal(200, result.status, "robot err status");
            equal("application/json", result.contentType, "robot err content type");
            equal("{\"sent\":\"13 49 04\",\"reply\":\"20\",\"status\":\"err\"}",
                    result.body, "robot err body");
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":1,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "health main count after robot err");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeBadJsonAndWrongMethod() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult badJson = httpRequest(port, "POST", "/api/send", "{\"command\":");
            equal(400, badJson.status, "bad JSON status");
            equal("application/json", badJson.contentType, "bad JSON content type");
            check(badJson.body.startsWith("{\"error\":"), "bad JSON error body: " + badJson.body);
            check(badJson.body.contains("bad JSON"), "bad JSON error message: " + badJson.body);

            HttpResult empty = httpRequest(port, "POST", "/api/send", "{}");
            equal(400, empty.status, "empty body status");
            check(empty.body.contains("exactly one of command or hex"),
                    "empty body error message: " + empty.body);

            HttpResult both = httpRequest(port, "POST", "/api/send",
                    "{\"command\":\"GO_FORWARD\",\"hex\":\"13 41 01\"}");
            equal(400, both.status, "both command and hex status");
            check(both.body.contains("exactly one of command or hex"),
                    "both fields error message: " + both.body);

            HttpResult wrongSend = httpRequest(port, "GET", "/api/send", null);
            equal(400, wrongSend.status, "wrong send method status");
            check(wrongSend.body.contains("wrong method for /api/send"),
                    "wrong send method message: " + wrongSend.body);
            HttpResult wrongHealth = httpRequest(port, "POST", "/api/health", "{}");
            equal(400, wrongHealth.status, "wrong health method status");
            check(wrongHealth.body.contains("wrong method for /api/health"),
                    "wrong health method message: " + wrongHealth.body);
            HttpResult wrongCommands = httpRequest(port, "POST", "/api/commands", "{}");
            equal(400, wrongCommands.status, "wrong commands method status");
            check(wrongCommands.body.contains("wrong method for /api/commands"),
                    "wrong commands method message: " + wrongCommands.body);

            HttpResult notFound = httpRequest(port, "GET", "/api/nope", null);
            equal(404, notFound.status, "unknown path status");
            check(notFound.body.startsWith("{\"error\":"), "unknown path error body: " + notFound.body);

            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "health main count after rejected requests");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgePage() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult page = httpRequest(port, "GET", "/", null);
            equal(200, page.status, "page status");
            equal("text/html; charset=utf-8", page.contentType, "page content type");
            check(page.body.startsWith("<!DOCTYPE html>"), "page doctype");
            check(page.body.contains("<style>"), "page has inline style");
            check(page.body.contains("<script>"), "page has inline script");
            check(!page.body.contains("http://"), "page must not contain http://");
            check(!page.body.contains("https://"), "page must not contain https://");
            check(!page.body.contains("<link"), "page must not contain link elements");
            check(!page.body.contains("<img"), "page must not contain image elements");
            check(!page.body.contains("url("), "page must not contain CSS url()");
            check(page.body.contains("/api/scripts"), "page must reference /api/scripts");
            check(page.body.contains("/api/run"), "page must reference /api/run");
            check(page.body.contains("/api/doctor"), "page must reference /api/doctor");
            check(page.body.contains("Check environment"), "page must carry the environment button label");
            check(page.body.contains("/api/reconnect"), "page must reference /api/reconnect");
            check(page.body.contains(">Reconnect</button>"), "page must carry the Reconnect button label");
            HttpResult wrongMethod = httpRequest(port, "POST", "/", "{}");
            equal(400, wrongMethod.status, "page wrong method status");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgePageIds() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            HttpResult page = httpRequest(bridge.port(), "GET", "/", null);
            equal(200, page.status, "page status for ids");
            check(page.body.contains("<ul id='log'"), "page must carry the log container id");
            check(page.body.contains("<input id='hex-frame'"), "page must carry the hex input id");
            check(page.body.contains("<button id='hex-send'"), "page must carry the hex send id");
            check(page.body.contains("<button id='log-clear'"), "page must carry the clear log id");
            check(page.body.contains("getElementById('log')"), "page script must use the log id");
            check(page.body.contains("getElementById('hex-frame')"),
                    "page script must use the hex frame id");
            check(page.body.contains("<div id='routines'"), "page must carry the routines container id");
            check(page.body.contains("getElementById('routines')"),
                    "page script must use the routines container id");
            check(page.body.contains("<button id='doctor-button'"), "page must carry the doctor button id");
            check(page.body.contains("<ul id='doctor-checks'"), "page must carry the doctor checks id");
            check(page.body.contains("<p id='doctor-summary'"), "page must carry the doctor summary id");
            check(page.body.contains("<p id='doctor-error'"), "page must carry the doctor error id");
            check(page.body.contains("getElementById('doctor-button')"),
                    "page script must use the doctor button id");
            check(page.body.contains("getElementById('doctor-checks')"),
                    "page script must use the doctor checks id");
            check(page.body.contains("getElementById('doctor-summary')"),
                    "page script must use the doctor summary id");
            check(page.body.contains("<button id='reconnect-button'"),
                    "page must carry the reconnect button id");
            check(page.body.contains("<p id='reconnect-status'"),
                    "page must carry the reconnect status id");
            check(page.body.contains("getElementById('reconnect-button')"),
                    "page script must use the reconnect button id");
            check(page.body.contains("getElementById('reconnect-status')"),
                    "page script must use the reconnect status id");
            check(page.body.contains("apiFetch('/api/reconnect'"),
                    "page script must call /api/reconnect");
            check(page.body.contains("reconnectButton.disabled = true"),
                    "page must disable Reconnect while the request is in flight");
            check(page.body.contains("reconnectButton.disabled = false"),
                    "page must re-enable Reconnect after the request");
            check(page.body.contains("Reconnect: connected"),
                    "page must show the reconnect success status line");
            check(page.body.contains(".doctor-fail"), "page must style FAIL doctor lines");
            check(page.body.contains(".doctor-warn"), "page must style WARN doctor lines");
            check(page.body.contains("doctorError.textContent = 'HTTP ' + response.status"),
                    "page script must show the HTTP status on doctor failure");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeHaltDuringRoutine() {
        SlowLink slow = new SlowLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(slow, log, null);
        Thread runThread = null;
        final HttpResult[] runResult = new HttpResult[1];
        final Throwable[] runError = new Throwable[1];
        try {
            int port = bridge.port();
            runThread = new Thread(() -> {
                try {
                    runResult[0] = httpRequest(port, "POST", "/api/run",
                            "{\"name\":\"demo.txt\",\"delayMs\":0}");
                } catch (Throwable error) {
                    runError[0] = error;
                }
            }, "idroid-halt-run-test");
            runThread.setDaemon(true);
            runThread.start();
            boolean reachedSlowLink;
            try {
                reachedSlowLink = slow.firstFrameStarted.await(5L, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError("interrupted while waiting for the slow link", e);
            }
            check(reachedSlowLink, "routine did not reach the slow link");

            HttpResult runningHealth = httpRequest(port, "GET", "/api/health", null);
            equal(200, runningHealth.status, "health while routine runs status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":\"demo.txt\",\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                    runningHealth.body, "health while routine runs body");

            HttpResult halt = httpRequest(port, "POST", "/api/halt", null);
            equal(200, halt.status, "halt during routine status");
            equal("application/json", halt.contentType, "halt during routine content type");
            equal("{\"status\":\"halted\"}", halt.body, "halt during routine body");

            HttpResult haltedHealth = httpRequest(port, "GET", "/api/health", null);
            equal(200, haltedHealth.status, "health during halted routine status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":true,\"running\":\"demo.txt\",\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                    haltedHealth.body, "health during halted routine body");

            HttpResult commands = httpRequest(port, "GET", "/api/commands", null);
            equal(200, commands.status, "commands while halted status");
            equal(EXPECTED_COMMANDS_JSON, commands.body, "commands while halted body");
            HttpResult scripts = httpRequest(port, "GET", "/api/scripts", null);
            equal(200, scripts.status, "scripts while halted status");
            equal("[\"demo.txt\"]", scripts.body, "scripts while halted body");
            HttpResult page = httpRequest(port, "GET", "/", null);
            equal(200, page.status, "page while halted status");
            check(!page.body.contains("__COMMAND_LOG_"), "page served while halted");

            slow.releaseFirst();
            joinQuietly(runThread, 5000L);
            check(!runThread.isAlive(), "routine run request did not finish after first frame");
            check(runError[0] == null, "routine run request failed: " + runError[0]);
            check(runResult[0] != null, "routine run request gave no result");
            equal(200, runResult[0].status, "stopped run status");
            equal("{\"name\":\"demo.txt\",\"frames\":4,\"sent\":1,\"failed\":1,\"status\":\"failed\",\"stopped\":true}",
                    runResult[0].body, "stopped run body");
            equal(1, slow.frames().size(), "stop must happen before the next frame");
            equal("13 49 04", Hex.format(slow.frames().get(0)), "first frame finished normally");

            HttpResult afterRun = httpRequest(port, "GET", "/api/health", null);
            equal(200, afterRun.status, "health after stopped routine status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":1,\"halted\":true,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                    afterRun.body, "health after stopped routine body");

            HttpResult resume = httpRequest(port, "POST", "/api/resume", null);
            equal(200, resume.status, "resume status");
            equal("{\"status\":\"ok\"}", resume.body, "resume body");
            HttpResult resumedHealth = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":1,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                    resumedHealth.body, "health after resume body");
            HttpResult send = httpRequest(port, "POST", "/api/send", "{\"command\":\"GO_FORWARD\"}");
            equal(200, send.status, "send after resume status");
            equal("{\"sent\":\"13 41 01\",\"reply\":\"21\",\"status\":\"ok\"}", send.body,
                    "send after resume body");
        } finally {
            slow.releaseFirst();
            if (runThread != null) {
                joinQuietly(runThread, 5000L);
            }
            bridge.stop();
            slow.close();
        }
    }

    private static void testBridgeRunConcurrent() {
        SlowLink slow = new SlowLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(slow, log, null);
        Thread runThread = null;
        final HttpResult[] runResult = new HttpResult[1];
        final Throwable[] runError = new Throwable[1];
        try {
            int port = bridge.port();
            runThread = new Thread(() -> {
                try {
                    runResult[0] = httpRequest(port, "POST", "/api/run",
                            "{\"name\":\"demo.txt\",\"delayMs\":0}");
                } catch (Throwable error) {
                    runError[0] = error;
                }
            }, "idroid-concurrent-run-test");
            runThread.setDaemon(true);
            runThread.start();
            boolean reachedSlowLink;
            try {
                reachedSlowLink = slow.firstFrameStarted.await(5L, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new AssertionError("interrupted while waiting for the slow link", e);
            }
            check(reachedSlowLink, "first routine did not reach the slow link");

            HttpResult second = httpRequest(port, "POST", "/api/run",
                    "{\"name\":\"demo.txt\",\"delayMs\":0}");
            equal(409, second.status, "second run status");
            equal("application/json", second.contentType, "second run content type");
            equal("{\"error\":\"routine already running: demo.txt\"}", second.body,
                    "second run body");
            equal(1, slow.frames().size(), "second run must send no frame");

            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":\"demo.txt\",\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                    health.body, "health while first routine still runs");

            slow.releaseFirst();
            joinQuietly(runThread, 5000L);
            check(!runThread.isAlive(), "first routine did not finish after release");
            check(runError[0] == null, "first routine request failed: " + runError[0]);
            check(runResult[0] != null, "first routine gave no result");
            equal(200, runResult[0].status, "first routine status");
            equal("{\"name\":\"demo.txt\",\"frames\":4,\"sent\":4,\"failed\":0,\"status\":\"ok\"}",
                    runResult[0].body, "first routine body");
            equal(4, slow.frames().size(), "only the first routine sends its four frames");

            HttpResult after = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":4,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                    after.body, "health after first routine finishes");
        } finally {
            slow.releaseFirst();
            if (runThread != null) {
                joinQuietly(runThread, 5000L);
            }
            bridge.stop();
            slow.close();
        }
    }

    private static void testBridgeHaltedBlocksSendAndRun() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-bridge-halt-log-");
            Path logFile = dir.resolve("commands.jsonl");
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
            CommandLog commandLog = new CommandLog(logFile, err);
            SimulatedLink simulator = new SimulatedLink();
            PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            HttpBridge bridge = startBridge(simulator, log, commandLog);
            try {
                int port = bridge.port();
                HttpResult halt = httpRequest(port, "POST", "/api/halt", null);
                equal(200, halt.status, "halt with nothing running status");
                equal("application/json", halt.contentType, "halt content type");
                equal("{\"status\":\"halted\"}", halt.body, "halt with nothing running body");

                HttpResult health = httpRequest(port, "GET", "/api/health", null);
                equal(200, health.status, "health while halted status");
                equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":true,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                        health.body, "health while halted body");
                HttpResult commands = httpRequest(port, "GET", "/api/commands", null);
                equal(200, commands.status, "commands while halted status");
                equal(EXPECTED_COMMANDS_JSON, commands.body, "commands while halted body");
                HttpResult scripts = httpRequest(port, "GET", "/api/scripts", null);
                equal(200, scripts.status, "scripts while halted status");
                equal("[\"demo.txt\"]", scripts.body, "scripts while halted body");
                HttpResult logEntries = httpRequest(port, "GET", "/api/log", null);
                equal(200, logEntries.status, "log while halted status");
                equal("[]", logEntries.body, "log while halted body");
                HttpResult page = httpRequest(port, "GET", "/", null);
                equal(200, page.status, "page while halted status");
                check(page.body.contains("<button id='stop-button'"), "page while halted has STOP");

                HttpResult send = httpRequest(port, "POST", "/api/send",
                        "{\"command\":\"GO_FORWARD\"}");
                equal(409, send.status, "send while halted status");
                equal("application/json", send.contentType, "send while halted content type");
                equal("{\"error\":\"halted\"}", send.body, "send while halted body");
                HttpResult run = httpRequest(port, "POST", "/api/run",
                        "{\"name\":\"demo.txt\",\"delayMs\":0}");
                equal(409, run.status, "run while halted status");
                equal("application/json", run.contentType, "run while halted content type");
                equal("{\"error\":\"halted\"}", run.body, "run while halted body");

                check(commandLog.lastEntries(50).isEmpty(),
                        "halted send and run must not append to CommandLog");
                check(!Files.exists(logFile) || Files.readAllLines(logFile, StandardCharsets.UTF_8).isEmpty(),
                        "halted send and run must not write a log file line");
                HttpResult stillHalted = httpRequest(port, "GET", "/api/health", null);
                equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":true,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                        stillHalted.body, "GET requests must not re-arm the bridge");

                HttpResult resume = httpRequest(port, "POST", "/api/resume", null);
                equal(200, resume.status, "resume status");
                equal("application/json", resume.contentType, "resume content type");
                equal("{\"status\":\"ok\"}", resume.body, "resume body");
                HttpResult resumed = httpRequest(port, "GET", "/api/health", null);
                equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                        resumed.body, "health after resume");

                HttpResult sendOk = httpRequest(port, "POST", "/api/send",
                        "{\"command\":\"GO_FORWARD\"}");
                equal(200, sendOk.status, "send after resume status");
                equal("{\"sent\":\"13 41 01\",\"reply\":\"21\",\"status\":\"ok\"}",
                        sendOk.body, "send after resume body");
                equal(1, commandLog.lastEntries(50).size(), "resumed send appends one log entry");
                equal(1, Files.readAllLines(logFile, StandardCharsets.UTF_8).size(),
                        "resumed send writes one log file line");
                HttpResult afterSend = httpRequest(port, "GET", "/api/health", null);
                equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":1,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                        afterSend.body, "health after resumed send");
            } finally {
                bridge.stop();
                simulator.close();
            }
            equal("", errBytes.toString(StandardCharsets.UTF_8), "no command log warnings during halt test");
        } catch (IOException e) {
            throw new AssertionError("halt log temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testBridgeHaltPage() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            HttpResult page = httpRequest(bridge.port(), "GET", "/", null);
            equal(200, page.status, "page status for halt controls");
            check(page.body.contains("<button id='stop-button'"), "page carries STOP button id");
            check(page.body.contains("<button id='resume-button'"), "page carries Resume button id");
            check(page.body.contains(">STOP</button>"), "page labels the STOP button");
            check(page.body.contains(">Resume</button>"), "page labels the Resume button");
            check(page.body.contains("getElementById('stop-button')"), "page script uses the STOP id");
            check(page.body.contains("getElementById('resume-button')"), "page script uses the Resume id");
            check(page.body.contains("/api/halt"), "page script calls /api/halt");
            check(page.body.contains("/api/resume"), "page script calls /api/resume");
            check(page.body.contains("position: sticky"), "STOP bar stays visible at the top");
            check(page.body.contains("min-height: 4.5rem"), "STOP has a large tap target");
            check(page.body.contains("setInterval("), "page polls health state");
            check(page.body.contains("Tap again to confirm Resume"),
                    "Resume needs a second confirming tap");
            check(page.body.contains("disabled = busy || bridgeHalted"),
                    "command, routine and hex controls grey out while halted");
            check(page.body.contains("cannot recall a frame already written to the link"),
                    "page states the stop limit");
            check(page.body.contains("power switch"),
                    "page names the power switch for a moving robot");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeRunHappyPath() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult scripts = httpRequest(port, "GET", "/api/scripts", null);
            equal(200, scripts.status, "scripts status");
            equal("application/json", scripts.contentType, "scripts content type");
            equal("[\"demo.txt\"]", scripts.body, "scripts body");

            HttpResult run = httpRequest(port, "POST", "/api/run", "{\"name\":\"demo.txt\"}");
            equal(200, run.status, "run status");
            equal("application/json", run.contentType, "run content type");
            equal("{\"name\":\"demo.txt\",\"frames\":4,\"sent\":4,\"failed\":0,\"status\":\"ok\"}",
                    run.body, "run body");

            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":4,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "health main count after run");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeRunUnknown() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult result = httpRequest(port, "POST", "/api/run", "{\"name\":\"missing.txt\"}");
            equal(400, result.status, "unknown routine status");
            equal("application/json", result.contentType, "unknown routine content type");
            check(result.body.startsWith("{\"error\":"), "unknown routine error body: " + result.body);
            check(result.body.contains("unknown routine: missing.txt"),
                    "unknown routine error message: " + result.body);
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "health main count after unknown routine");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeRunBadName() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            String[] names = {"../demo.txt", "sub/demo.txt", ".."};
            for (String name : names) {
                HttpResult result = httpRequest(port, "POST", "/api/run",
                        "{\"name\":\"" + name + "\"}");
                equal(400, result.status, "bad routine name status for " + name);
                check(result.body.startsWith("{\"error\":"),
                        "bad routine name error body for " + name + ": " + result.body);
                check(result.body.contains("invalid routine name"),
                        "bad routine name error message for " + name + ": " + result.body);
            }
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "health main count after bad routine names");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeRunBadJson() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            String[] bodies = {"{\"name\":", "not json", "{}"};
            for (String body : bodies) {
                HttpResult result = httpRequest(port, "POST", "/api/run", body);
                equal(400, result.status, "bad run JSON status for " + body);
                equal("application/json", result.contentType, "bad run JSON content type");
                check(result.body.startsWith("{\"error\":"),
                        "bad run JSON error body for " + body + ": " + result.body);
            }
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "health main count after bad run JSON");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeRunBadDelay() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            String[] bodies = {
                    "{\"name\":\"demo.txt\",\"delayMs\":-1}",
                    "{\"name\":\"demo.txt\",\"delayMs\":5001}",
                    "{\"name\":\"demo.txt\",\"delayMs\":\"300\"}",
                    "{\"name\":\"demo.txt\",\"delayMs\":1.5}"
            };
            for (String body : bodies) {
                HttpResult result = httpRequest(port, "POST", "/api/run", body);
                equal(400, result.status, "bad delayMs status for " + body);
                equal("application/json", result.contentType, "bad delayMs content type");
                check(result.body.startsWith("{\"error\":"),
                        "bad delayMs error body for " + body + ": " + result.body);
                check(result.body.contains("delayMs"),
                        "bad delayMs error message for " + body + ": " + result.body);
            }
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "health main count after bad delayMs");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeStopsCleanly() {
        SimulatedLink simulator = new SimulatedLink();
        ByteArrayOutputStream logBytes = new ByteArrayOutputStream();
        PrintStream log = new PrintStream(logBytes, true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        int port = bridge.port();
        try {
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal(200, health.status, "health before stop");
            bridge.stop();
            bridge.stop();
            boolean closed = false;
            for (int attempt = 0; attempt < 40; attempt++) {
                if (!canConnect(port)) {
                    closed = true;
                    break;
                }
                try {
                    Thread.sleep(25L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
            check(closed, "port " + port + " still accepts connections after stop");
            String logs = logBytes.toString(StandardCharsets.UTF_8);
            check(logs.contains("Listening on http://127.0.0.1:" + port),
                    "listening log: " + logs);
            check(logs.contains("GET /api/health -> 200"), "request log: " + logs);
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testCommandLogEntries() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-command-log-");
            Path logFile = dir.resolve("nested").resolve("logs").resolve("commands.jsonl");
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
            CommandLog commandLog = new CommandLog(logFile, err);
            equal(0, commandLog.lastEntries(50).size(), "missing log file has no entries");
            SimulatedLink simulator = new SimulatedLink();
            try {
                RobotSession session = new RobotSession(simulator, commandLog);
                InternalWriteReply first = session.write(
                        CommandCatalog.requireByName("GO_FORWARD").frame(), "GO_FORWARD");
                check(first.ok(), "first logged reply must be ok");
                simulator.failNext();
                InternalWriteReply second = session.write(
                        CommandCatalog.requireByName("STAND_UP").frame(), "STAND_UP");
                check(!second.ok(), "second logged reply must be err");
                InternalWriteReply raw = session.write(InternalWrite1.decode(bytes("13 40 01")), null);
                check(raw.ok(), "raw frame reply must be ok");
                InternalWriteReply letters = session.write(InternalWrite1.decode(bytes("13 DF FF")), null);
                check(letters.ok(), "hex letter frame reply must be ok");
            } finally {
                simulator.close();
            }
            equal("", errBytes.toString(StandardCharsets.UTF_8), "no log warning on writable path");
            check(Files.isRegularFile(logFile), "log file and parent directories must exist");
            List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            equal(4, lines.size(), "number of log lines");
            String first = lines.get(0);
            String second = lines.get(1);
            String third = lines.get(2);
            String fourth = lines.get(3);
            check(first.startsWith("{\"timestamp\":\""), "first line shape: " + first);
            equal("GO_FORWARD", jsonField(first, "command"), "first command");
            equal("134101", jsonField(first, "bytes"), "first bytes");
            equal("15", jsonField(first, "reply"), "first reply");
            check(jsonField(first, "error") == null, "first entry must not have an error: " + first);
            equal("STAND_UP", jsonField(second, "command"), "second command");
            equal("134904", jsonField(second, "bytes"), "second bytes");
            equal("14", jsonField(second, "reply"), "second reply (robot err)");
            check(jsonField(third, "command") == null, "raw hex entry has no command field: " + third);
            equal("134001", jsonField(third, "bytes"), "third bytes");
            equal("15", jsonField(third, "reply"), "third reply");
            check(jsonField(fourth, "command") == null, "second raw hex entry has no command field: " + fourth);
            equal("13dfff", jsonField(fourth, "bytes"), "bytes use lowercase hex");
            equal("15", jsonField(fourth, "reply"), "fourth reply");
            Instant previous = null;
            for (String line : lines) {
                String timestamp = jsonField(line, "timestamp");
                check(timestamp != null, "missing timestamp: " + line);
                check(timestamp.matches("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}\\.\\d{3}Z"),
                        "timestamp must be UTC ISO-8601 with milliseconds: " + timestamp);
                Instant parsed = Instant.parse(timestamp);
                check(parsed.toString().endsWith("Z"), "timestamp must be UTC: " + timestamp);
                if (previous != null) {
                    check(!parsed.isBefore(previous), "timestamps must not go backwards");
                }
                previous = parsed;
            }
            List<String> lastTwo = commandLog.lastEntries(2);
            equal(2, lastTwo.size(), "lastEntries(2) size");
            equal(third, lastTwo.get(0), "lastEntries(2) first");
            equal(fourth, lastTwo.get(1), "lastEntries(2) second");
            equal(0, commandLog.lastEntries(0).size(), "lastEntries(0) size");
        } catch (IOException e) {
            throw new AssertionError("command log temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testCommandLogErrorOutcome() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-command-log-error-");
            Path logFile = dir.resolve("errors.jsonl");
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
            CommandLog commandLog = new CommandLog(logFile, err);
            Link ioFailure = new Link() {
                @Override
                public byte[] exchange(byte[] frame) throws IOException {
                    throw new IOException("port closed");
                }

                @Override
                public void close() {
                }
            };
            RobotSession ioSession = new RobotSession(ioFailure, commandLog);
            ProtocolException wrapped = expectThrows(ProtocolException.class,
                    () -> ioSession.write(CommandCatalog.requireByName("GO_FORWARD").frame(), "GO_FORWARD"),
                    "failed I/O command");
            check(wrapped.getMessage().contains("port closed"),
                    "I/O error message: " + wrapped.getMessage());
            StreamLink timeoutLink = new StreamLink(
                    new ByteArrayInputStream(new byte[0]), new ByteArrayOutputStream(), 20L);
            try {
                RobotSession timeoutSession = new RobotSession(timeoutLink, commandLog);
                ProtocolException timeout = expectThrows(ProtocolException.class,
                        () -> timeoutSession.write(
                                CommandCatalog.requireByName("STAND_UP").frame(), "STAND_UP"),
                        "timed out command");
                check(timeout.getMessage().contains("timeout"),
                        "timeout error message: " + timeout.getMessage());
            } finally {
                timeoutLink.close();
            }
            equal("", errBytes.toString(StandardCharsets.UTF_8), "no log warning on error entries");
            List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            equal(2, lines.size(), "error log line count");
            String first = lines.get(0);
            equal("GO_FORWARD", jsonField(first, "command"), "failed command name");
            equal("134101", jsonField(first, "bytes"), "failed command bytes");
            check(jsonField(first, "reply") == null, "failed command must not have a reply: " + first);
            String firstError = jsonField(first, "error");
            check(firstError != null && firstError.contains("port closed"),
                    "failed command error must contain the cause: " + first);
            check(firstError.contains("13 41 01"), "failed command error names the bytes: " + first);
            String second = lines.get(1);
            equal("STAND_UP", jsonField(second, "command"), "timed out command name");
            equal("134904", jsonField(second, "bytes"), "timed out command bytes");
            String secondError = jsonField(second, "error");
            check(secondError != null && secondError.contains("timeout"),
                    "timed out command error must contain timeout: " + second);
            check(secondError.contains("20 ms"), "timed out command error names the deadline: " + second);
        } catch (IOException e) {
            throw new AssertionError("command log error temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testCommandLogWriteFailure() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-command-log-fail-");
            Path blocker = dir.resolve("blocker");
            Files.writeString(blocker, "not a directory", StandardCharsets.UTF_8);
            Path logFile = blocker.resolve("commands.jsonl");
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
            CommandLog commandLog = new CommandLog(logFile, err);
            SimulatedLink simulator = new SimulatedLink();
            try {
                RobotSession session = new RobotSession(simulator, commandLog);
                InternalWriteReply first = session.write(
                        CommandCatalog.requireByName("GO_FORWARD").frame(), "GO_FORWARD");
                check(first.ok(), "first command must still succeed when log write fails");
                InternalWriteReply second = session.write(
                        CommandCatalog.requireByName("STAND_UP").frame(), "STAND_UP");
                check(second.ok(), "second command must still succeed when log write fails");
                equal(2L, session.writes(), "session continues after a log write failure");
            } finally {
                simulator.close();
            }
            String warning = errBytes.toString(StandardCharsets.UTF_8);
            equal(1, countOccurrences(warning, "cannot write command log"),
                    "log write warning must appear once: " + warning);
            check(warning.contains(logFile.toAbsolutePath().normalize().toString()),
                    "warning must name the log path: " + warning);
            check(!Files.exists(logFile), "failed log path must not create a file");
        } catch (IOException e) {
            throw new AssertionError("command log failure temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testCliRunLogAppend() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-cli-log-");
            Path script = dir.resolve("script.txt");
            Files.writeString(script, "# first session\nGO_FORWARD\n13 49 04\n", StandardCharsets.UTF_8);
            Path logFile = dir.resolve("logs").resolve("commands.jsonl");
            Result first = runCli("run", script.toString(), "--log", logFile.toString());
            equal(0, first.code, "CLI run with log exit code");
            equal("", first.err, "CLI run with log stderr");
            check(first.out.contains("Line 2: sent 13 41 01 -> Ok 21"),
                    "CLI run with log output: " + first.out);
            List<String> afterFirst = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            equal(2, afterFirst.size(), "first session log lines");
            equal("GO_FORWARD", jsonField(afterFirst.get(0), "command"), "first session command");
            equal("134101", jsonField(afterFirst.get(0), "bytes"), "first session bytes");
            equal("15", jsonField(afterFirst.get(0), "reply"), "first session reply");
            check(jsonField(afterFirst.get(1), "command") == null, "raw hex line has no command");
            equal("134904", jsonField(afterFirst.get(1), "bytes"), "raw hex line bytes");
            equal("15", jsonField(afterFirst.get(1), "reply"), "raw hex line reply");

            Path script2 = dir.resolve("script2.txt");
            Files.writeString(script2, "STAND_UP\n", StandardCharsets.UTF_8);
            Result second = runCli("run", "--log", logFile.toString(), script2.toString());
            equal(0, second.code, "second CLI run with log exit code");
            equal("", second.err, "second CLI run with log stderr");
            List<String> afterSecond = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            equal(3, afterSecond.size(), "log file is appended across two sessions");
            equal(afterFirst.get(0), afterSecond.get(0), "first session first line kept");
            equal(afterFirst.get(1), afterSecond.get(1), "first session second line kept");
            equal("STAND_UP", jsonField(afterSecond.get(2), "command"), "second session command");
            equal("134904", jsonField(afterSecond.get(2), "bytes"), "second session bytes");

            Path noLogDir = Files.createDirectory(dir.resolve("nolog"));
            Path noLogScript = noLogDir.resolve("script.txt");
            Files.writeString(noLogScript, "GO_FORWARD\n", StandardCharsets.UTF_8);
            Result plain = runCli("run", noLogScript.toString());
            equal(0, plain.code, "CLI run without log exit code");
            equal("", plain.err, "CLI run without log stderr");
            try (Stream<Path> listed = Files.list(noLogDir)) {
                equal(1L, listed.count(), "run without --log must write no file");
            }

            Result missingValue = runCli("run", script.toString(), "--log");
            equal(2, missingValue.code, "run --log missing value exit code");
            check(missingValue.err.contains("--log needs a file path"),
                    "run --log missing value message: " + missingValue.err);
            Result duplicate = runCli("run", script.toString(), "--log", logFile.toString(),
                    "--log", logFile.toString());
            equal(2, duplicate.code, "run duplicate --log exit code");
            check(duplicate.err.contains("--log given more than once"),
                    "run duplicate --log message: " + duplicate.err);

            Path blocker = dir.resolve("blocker-file");
            Files.writeString(blocker, "not a directory", StandardCharsets.UTF_8);
            Result unwritable = runCli("run", noLogScript.toString(), "--log",
                    blocker.resolve("log.jsonl").toString());
            equal(0, unwritable.code, "CLI run continues when log write fails");
            check(unwritable.out.contains("Line 1: sent 13 41 01 -> Ok 21"),
                    "CLI run still sends command after log write failure: " + unwritable.out);
            check(countOccurrences(unwritable.err, "cannot write command log") == 1,
                    "CLI run warns once on stderr: " + unwritable.err);
        } catch (IOException e) {
            throw new AssertionError("CLI log temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testBridgeLogOff() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult result = httpRequest(port, "GET", "/api/log", null);
            equal(404, result.status, "log off status");
            equal("application/json", result.contentType, "log off content type");
            equal("{\"error\":\"command log is off\"}", result.body, "log off body");
            HttpResult limited = httpRequest(port, "GET", "/api/log?limit=10", null);
            equal(404, limited.status, "log off status with limit");
            HttpResult page = httpRequest(port, "GET", "/", null);
            check(page.body.contains("Command log is off."), "page says the command log is off");
            check(page.body.contains("<ul id='command-log' class='log' hidden"),
                    "page hides the empty command log list when log is off");
            check(!page.body.contains("__COMMAND_LOG_"), "page has no unreplaced command log placeholders");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeLogLimit() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-bridge-log-limit-");
            Path logFile = dir.resolve("seed.jsonl");
            StringBuilder seeded = new StringBuilder();
            for (int i = 0; i < 510; i++) {
                seeded.append(seedEntry(i)).append('\n');
            }
            Files.writeString(logFile, seeded.toString(), StandardCharsets.UTF_8);
            SimulatedLink simulator = new SimulatedLink();
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
            CommandLog commandLog = new CommandLog(logFile, err);
            PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            HttpBridge bridge = startBridge(simulator, log, commandLog);
            try {
                int port = bridge.port();
                HttpResult defaultValue = httpRequest(port, "GET", "/api/log", null);
                equal(200, defaultValue.status, "default limit status");
                equal("application/json", defaultValue.contentType, "default limit content type");
                equal(50, countOccurrences(defaultValue.body, "\"timestamp\""), "default limit is 50");
                check(defaultValue.body.startsWith("[" + seedEntry(460) + ","),
                        "default limit starts at entry 460: " + defaultValue.body);
                check(defaultValue.body.endsWith("," + seedEntry(509) + "]"),
                        "default limit ends at entry 509");
                check(!defaultValue.body.contains("\"seq\":\"459\""),
                        "default limit excludes older entries");

                HttpResult lastTwo = httpRequest(port, "GET", "/api/log?limit=2", null);
                equal(200, lastTwo.status, "limit 2 status");
                equal("[" + seedEntry(508) + "," + seedEntry(509) + "]", lastTwo.body, "limit 2 body");

                HttpResult capped = httpRequest(port, "GET", "/api/log?limit=900", null);
                equal(200, capped.status, "large limit status");
                equal(500, countOccurrences(capped.body, "\"timestamp\""), "limit is capped at 500");
                check(capped.body.startsWith("[" + seedEntry(10) + ","),
                        "capped result starts at entry 10");
                check(capped.body.endsWith("," + seedEntry(509) + "]"),
                        "capped result ends at entry 509");
                check(!capped.body.contains("\"seq\":\"9\""), "capped result drops entry 9");

                HttpResult zero = httpRequest(port, "GET", "/api/log?limit=0", null);
                equal(200, zero.status, "limit 0 status");
                equal("[]", zero.body, "limit 0 returns an empty array");

                HttpResult bad = httpRequest(port, "GET", "/api/log?limit=abc", null);
                equal(400, bad.status, "bad limit status");
                check(bad.body.startsWith("{\"error\":\""), "bad limit error body: " + bad.body);
                HttpResult negative = httpRequest(port, "GET", "/api/log?limit=-1", null);
                equal(400, negative.status, "negative limit status");
                HttpResult empty = httpRequest(port, "GET", "/api/log?limit=", null);
                equal(400, empty.status, "empty limit status");
                HttpResult duplicate = httpRequest(port, "GET", "/api/log?limit=1&limit=2", null);
                equal(400, duplicate.status, "duplicate limit status");
                HttpResult wrongMethod = httpRequest(port, "POST", "/api/log?limit=2", "{}");
                equal(400, wrongMethod.status, "wrong log method status");
                check(wrongMethod.body.contains("wrong method for /api/log"),
                        "wrong log method message: " + wrongMethod.body);

                String manual = "{\"timestamp\":\"2026-12-28T00:00:00.000Z\",\"command\":\"MANUAL\","
                        + "\"bytes\":\"13aaff\",\"reply\":\"15\"}";
                Files.writeString(logFile, manual + "\n", StandardCharsets.UTF_8, StandardOpenOption.APPEND);
                HttpResult appended = httpRequest(port, "GET", "/api/log?limit=1", null);
                equal(200, appended.status, "manual append status");
                equal("[" + manual + "]", appended.body, "log endpoint reads back from the file");
            } finally {
                bridge.stop();
                simulator.close();
            }
            equal("", errBytes.toString(StandardCharsets.UTF_8), "no warning when log is readable");
        } catch (IOException e) {
            throw new AssertionError("bridge log limit temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static String seedEntry(int index) {
        return "{\"timestamp\":\"2026-01-01T00:00:00.000Z\",\"bytes\":\"134101\","
                + "\"reply\":\"15\",\"seq\":\"" + index + "\"}";
    }

    private static void testBridgeLogServeAndPage() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-bridge-serve-log-");
            Path logFile = dir.resolve("serve-log.jsonl");
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
            CommandLog commandLog = new CommandLog(logFile, err);
            SimulatedLink simulator = new SimulatedLink();
            PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            HttpBridge bridge = startBridge(simulator, log, commandLog);
            try {
                int port = bridge.port();
                HttpResult emptyLog = httpRequest(port, "GET", "/api/log", null);
                equal(200, emptyLog.status, "fresh log status");
                equal("[]", emptyLog.body, "fresh log body");

                HttpResult send = httpRequest(port, "POST", "/api/send", "{\"command\":\"GO_FORWARD\"}");
                equal(200, send.status, "send status with log");
                HttpResult hex = httpRequest(port, "POST", "/api/send", "{\"hex\":\"13 49 04\"}");
                equal(200, hex.status, "hex send status with log");
                HttpResult run = httpRequest(port, "POST", "/api/run",
                        "{\"name\":\"demo.txt\",\"delayMs\":0}");
                equal(200, run.status, "routine run status with log");

                HttpResult logResult = httpRequest(port, "GET", "/api/log", null);
                equal(200, logResult.status, "log after sends status");
                equal(6, countOccurrences(logResult.body, "\"timestamp\""), "six logged frames");
                equal(6, Files.readAllLines(logFile, StandardCharsets.UTF_8).size(),
                        "six lines in log file");
                check(logResult.body.contains(
                        "\"command\":\"GO_FORWARD\",\"bytes\":\"134101\",\"reply\":\"15\""),
                        "command send logged: " + logResult.body);
                check(logResult.body.contains("\"bytes\":\"134904\",\"reply\":\"15\""),
                        "hex send logged: " + logResult.body);
                check(logResult.body.contains(
                        "\"command\":\"SIT_DOWN\",\"bytes\":\"134908\",\"reply\":\"15\""),
                        "routine last frame logged: " + logResult.body);

                HttpResult lastTwo = httpRequest(port, "GET", "/api/log?limit=2", null);
                equal(2, countOccurrences(lastTwo.body, "\"timestamp\""), "limit 2 on live log");
                check(lastTwo.body.contains("\"command\":\"HEAD_PAN_RIGHT\""),
                        "limit 2 first is HEAD_PAN_RIGHT: " + lastTwo.body);
                check(lastTwo.body.contains("\"command\":\"SIT_DOWN\""),
                        "limit 2 second is SIT_DOWN: " + lastTwo.body);
                check(!lastTwo.body.contains("GO_FORWARD"), "limit 2 excludes the first send");

                HttpResult page = httpRequest(port, "GET", "/", null);
                equal(200, page.status, "page with log status");
                check(page.body.contains("<ul id='command-log'"),
                        "page carries the command log list");
                check(page.body.contains("getElementById('command-log')"),
                        "page script uses the command log id");
                check(page.body.contains("getElementById('command-log-note')"),
                        "page script uses the command log note id");
                check(page.body.contains("/api/log?limit=50"), "page script refreshes /api/log");
                check(page.body.contains("SIT_DOWN | 134908 | reply 15"),
                        "page renders the last log entry");
                check(!page.body.contains("__COMMAND_LOG_"),
                        "page has no unreplaced command log placeholders");
            } finally {
                bridge.stop();
                simulator.close();
            }
            equal("", errBytes.toString(StandardCharsets.UTF_8), "no command log warnings during serve");

            Path failLog = dir.resolve("bridge-error.jsonl");
            CommandLog failCommandLog = new CommandLog(failLog, err);
            Link failingLink = new Link() {
                @Override
                public byte[] exchange(byte[] frame) throws IOException {
                    throw new IOException("port closed");
                }

                @Override
                public void close() {
                }
            };
            PrintStream failBridgeLog = new PrintStream(
                    new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            HttpBridge failBridge = startBridge(failingLink, failBridgeLog, failCommandLog);
            try {
                int port = failBridge.port();
                HttpResult failed = httpRequest(port, "POST", "/api/send",
                        "{\"command\":\"GO_FORWARD\"}");
                equal(500, failed.status, "failed send status with log");
                check(failed.body.contains("port closed"), "failed send body: " + failed.body);
                HttpResult entries = httpRequest(port, "GET", "/api/log", null);
                equal(200, entries.status, "log after failed send status");
                equal(1, countOccurrences(entries.body, "\"timestamp\""),
                        "failed send logged one entry");
            } finally {
                failBridge.stop();
            }
            List<String> errorLines = Files.readAllLines(failLog, StandardCharsets.UTF_8);
            equal(1, errorLines.size(), "failed send wrote one log line");
            String errorLine = errorLines.get(0);
            equal("GO_FORWARD", jsonField(errorLine, "command"), "failed send command field");
            equal("134101", jsonField(errorLine, "bytes"), "failed send bytes field");
            check(jsonField(errorLine, "reply") == null,
                    "failed send must not have a reply field: " + errorLine);
            String errorMessage = jsonField(errorLine, "error");
            check(errorMessage != null && errorMessage.contains("port closed"),
                    "failed send error message: " + errorLine);
        } catch (IOException e) {
            throw new AssertionError("bridge serve log temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testBridgeNoTokenWarning() {
        SimulatedLink simulator = new SimulatedLink();
        ByteArrayOutputStream logBytes = new ByteArrayOutputStream();
        PrintStream log = new PrintStream(logBytes, true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal(200, health.status, "no-token health status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "no-token health body");
            HttpResult commands = httpRequest(port, "GET", "/api/commands", null);
            equal(200, commands.status, "no-token commands status");
            equal(EXPECTED_COMMANDS_JSON, commands.body, "no-token commands body");
            HttpResult page = httpRequest(port, "GET", "/", null);
            equal(200, page.status, "no-token page status");
        } finally {
            bridge.stop();
            simulator.close();
        }
        String logs = logBytes.toString(StandardCharsets.UTF_8);
        equal(1, countOccurrences(logs, "Warning:"), "one startup warning: " + logs);
        check(logs.contains("no --token or IDROID_TOKEN set"),
                "startup warning names --token and IDROID_TOKEN: " + logs);
        check(logs.contains("no authentication"),
                "startup warning names missing authentication: " + logs);
    }

    private static void testBridgeTokenAuth() {
        String token = "s3cret-token";
        SimulatedLink simulator = new SimulatedLink();
        ByteArrayOutputStream logBytes = new ByteArrayOutputStream();
        PrintStream log = new PrintStream(logBytes, true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log, null, token);
        try {
            int port = bridge.port();
            HttpResult page = httpRequest(port, "GET", "/", null);
            equal(200, page.status, "page still answers without a token");
            check(!page.body.contains(token), "page source must not contain the token");
            String[][] endpoints = {
                    {"GET", "/api/health", null},
                    {"GET", "/api/doctor", null},
                    {"GET", "/api/commands", null},
                    {"GET", "/api/scripts", null},
                    {"GET", "/api/log", null},
                    {"POST", "/api/send", "{\"command\":\"GO_FORWARD\"}"},
                    {"POST", "/api/run", "{\"name\":\"demo.txt\",\"delayMs\":0}"},
                    {"POST", "/api/halt", null},
                    {"POST", "/api/resume", null},
                    {"POST", "/api/reconnect", null}
            };
            for (String[] endpoint : endpoints) {
                HttpResult missing = httpRequest(port, endpoint[0], endpoint[1], endpoint[2]);
                equal(401, missing.status, "missing token status for " + endpoint[1]);
                equal("application/json", missing.contentType,
                        "missing token content type for " + endpoint[1]);
                equal("{\"error\":\"unauthorized\"}", missing.body,
                        "missing token body for " + endpoint[1]);
                HttpResult wrong = httpRequest(port, endpoint[0], endpoint[1], endpoint[2], "wrong-token");
                equal(401, wrong.status, "wrong token status for " + endpoint[1]);
                equal("application/json", wrong.contentType,
                        "wrong token content type for " + endpoint[1]);
                equal("{\"error\":\"unauthorized\"}", wrong.body,
                        "wrong token body for " + endpoint[1]);
            }
            HttpResult stillZero = httpRequest(port, "GET", "/api/health", null, token);
            equal(200, stillZero.status, "health with token status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", stillZero.body,
                    "unauthorized requests must not send frames");
            HttpResult commands = httpRequest(port, "GET", "/api/commands", null, token);
            equal(200, commands.status, "commands with token status");
            equal(EXPECTED_COMMANDS_JSON, commands.body, "commands with token body");
            HttpResult scripts = httpRequest(port, "GET", "/api/scripts", null, token);
            equal(200, scripts.status, "scripts with token status");
            equal("[\"demo.txt\"]", scripts.body, "scripts with token body");
            HttpResult logOff = httpRequest(port, "GET", "/api/log", null, token);
            equal(404, logOff.status, "authorized log with log off status");
            equal("{\"error\":\"command log is off\"}", logOff.body,
                    "authorized log with log off body");
            HttpResult send = httpRequest(port, "POST", "/api/send", "{\"command\":\"GO_FORWARD\"}", token);
            equal(200, send.status, "send with token status");
            equal("{\"sent\":\"13 41 01\",\"reply\":\"21\",\"status\":\"ok\"}", send.body,
                    "send with token body");
            HttpResult run = httpRequest(port, "POST", "/api/run",
                    "{\"name\":\"demo.txt\",\"delayMs\":0}", token);
            equal(200, run.status, "run with token status");
            equal("{\"name\":\"demo.txt\",\"frames\":4,\"sent\":4,\"failed\":0,\"status\":\"ok\"}",
                    run.body, "run with token body");
            HttpResult after = httpRequest(port, "GET", "/api/health", null, token);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":5,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", after.body,
                    "health after authorized sends");
            HttpResult wrongMethod = httpRequest(port, "GET", "/api/send", null);
            equal(401, wrongMethod.status, "wrong method without token gets 401 first");
        } finally {
            bridge.stop();
            simulator.close();
        }
        String logs = logBytes.toString(StandardCharsets.UTF_8);
        check(!logs.contains("Warning:"), "token configured must not warn: " + logs);
    }

    private static void testBridgeHaltToken() {
        String token = "halt-secret";
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log, null, token);
        try {
            int port = bridge.port();
            HttpResult noHalt = httpRequest(port, "POST", "/api/halt", null);
            equal(401, noHalt.status, "halt without token status");
            equal("{\"error\":\"unauthorized\"}", noHalt.body, "halt without token body");
            HttpResult noResume = httpRequest(port, "POST", "/api/resume", null);
            equal(401, noResume.status, "resume without token status");
            equal("{\"error\":\"unauthorized\"}", noResume.body, "resume without token body");
            HttpResult healthBefore = httpRequest(port, "GET", "/api/health", null, token);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                    healthBefore.body, "unauthorized halt must not halt");

            HttpResult halt = httpRequest(port, "POST", "/api/halt", null, token);
            equal(200, halt.status, "authorized halt status");
            equal("{\"status\":\"halted\"}", halt.body, "authorized halt body");
            HttpResult sendNoToken = httpRequest(port, "POST", "/api/send",
                    "{\"command\":\"GO_FORWARD\"}");
            equal(401, sendNoToken.status, "send without token while halted status");
            equal("{\"error\":\"unauthorized\"}", sendNoToken.body,
                    "send without token while halted body");
            HttpResult sendWhileHalted = httpRequest(port, "POST", "/api/send",
                    "{\"command\":\"GO_FORWARD\"}", token);
            equal(409, sendWhileHalted.status, "authorized send while halted status");
            equal("{\"error\":\"halted\"}", sendWhileHalted.body,
                    "authorized send while halted body");

            HttpResult wrongResume = httpRequest(port, "POST", "/api/resume", null, "wrong-token");
            equal(401, wrongResume.status, "resume with wrong token status");
            HttpResult stillHalted = httpRequest(port, "GET", "/api/health", null, token);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":true,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                    stillHalted.body, "wrong token resume must not re-arm");

            HttpResult resume = httpRequest(port, "POST", "/api/resume", null, token);
            equal(200, resume.status, "authorized resume status");
            equal("{\"status\":\"ok\"}", resume.body, "authorized resume body");
            HttpResult healthAfter = httpRequest(port, "GET", "/api/health", null, token);
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                    healthAfter.body, "authorized resume clears halted");
            HttpResult send = httpRequest(port, "POST", "/api/send",
                    "{\"command\":\"GO_FORWARD\"}", token);
            equal(200, send.status, "authorized send after resume status");
            equal("{\"sent\":\"13 41 01\",\"reply\":\"21\",\"status\":\"ok\"}",
                    send.body, "authorized send after resume body");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeTokenNoLogOn401() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-bridge-token-log-");
            Path logFile = dir.resolve("commands.jsonl");
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
            CommandLog commandLog = new CommandLog(logFile, err);
            SimulatedLink simulator = new SimulatedLink();
            PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            String token = "log-secret";
            HttpBridge bridge = startBridge(simulator, log, commandLog, token);
            try {
                int port = bridge.port();
                HttpResult sendNoHeader = httpRequest(port, "POST", "/api/send",
                        "{\"command\":\"GO_FORWARD\"}");
                equal(401, sendNoHeader.status, "send without token status");
                HttpResult sendWrong = httpRequest(port, "POST", "/api/send",
                        "{\"command\":\"GO_FORWARD\"}", "wrong");
                equal(401, sendWrong.status, "send with wrong token status");
                HttpResult runNoHeader = httpRequest(port, "POST", "/api/run",
                        "{\"name\":\"demo.txt\",\"delayMs\":0}");
                equal(401, runNoHeader.status, "run without token status");
                HttpResult logNoHeader = httpRequest(port, "GET", "/api/log", null);
                equal(401, logNoHeader.status, "log without token status");
                check(commandLog.lastEntries(50).isEmpty(), "401 must not append to CommandLog");
                check(!Files.exists(logFile) || Files.readAllLines(logFile, StandardCharsets.UTF_8).isEmpty(),
                        "401 must not write a line to the log file");
                HttpResult health = httpRequest(port, "GET", "/api/health", null, token);
                equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                        "401 must not send frames");
                HttpResult emptyLog = httpRequest(port, "GET", "/api/log", null, token);
                equal(200, emptyLog.status, "authorized log status");
                equal("[]", emptyLog.body, "authorized empty log body");
                HttpResult send = httpRequest(port, "POST", "/api/send",
                        "{\"command\":\"GO_FORWARD\"}", token);
                equal(200, send.status, "authorized send status");
                HttpResult logWrong = httpRequest(port, "GET", "/api/log", null, "wrong");
                equal(401, logWrong.status, "log with wrong token status");
                HttpResult logOk = httpRequest(port, "GET", "/api/log", null, token);
                equal(200, logOk.status, "log after authorized send status");
                equal(1, countOccurrences(logOk.body, "\"timestamp\""), "one logged frame");
                equal(1, Files.readAllLines(logFile, StandardCharsets.UTF_8).size(),
                        "one line in log file");
                check(logOk.body.contains("\"command\":\"GO_FORWARD\""),
                        "logged command: " + logOk.body);
            } finally {
                bridge.stop();
                simulator.close();
            }
            equal("", errBytes.toString(StandardCharsets.UTF_8), "no command log warnings during token test");
        } catch (IOException e) {
            throw new AssertionError("token log temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testTokenCompare() {
        check(HttpBridge.tokensEqual("secret", "secret"), "identical tokens match");
        check(!HttpBridge.tokensEqual("secret", "secreX"), "last byte mismatch");
        check(!HttpBridge.tokensEqual("secret", "xecret"), "first byte mismatch");
        check(!HttpBridge.tokensEqual("secret", "secret1"), "longer provided token");
        check(!HttpBridge.tokensEqual("secret", "secre"), "shorter provided token");
        check(!HttpBridge.tokensEqual(null, "secret"), "null expected token");
        check(!HttpBridge.tokensEqual("secret", null), "null provided token");
    }

    private static void testBridgeTokenPage() {
        String token = "page-secret-99";
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log, null, token);
        try {
            HttpResult page = httpRequest(bridge.port(), "GET", "/", null);
            equal(200, page.status, "page status with token configured");
            equal("text/html; charset=utf-8", page.contentType, "page content type with token");
            check(!page.body.contains(token), "page source must not contain the configured token");
            check(page.body.contains("id='auth-section' hidden"), "token field starts hidden");
            check(page.body.contains("id='auth-token' name='auth-token' type='password'"),
                    "page has a password-type token field");
            check(page.body.contains("X-Auth-Token"), "page script sends X-Auth-Token");
            check(page.body.contains("response.status === 401"), "page reacts to HTTP 401");
            check(page.body.contains("var authToken = '';"), "page keeps the token in a JS variable");
            check(!page.body.contains("localStorage"), "page must not use localStorage");
            check(!page.body.contains("sessionStorage"), "page must not use sessionStorage");
            check(!page.body.contains("document.cookie"), "page must not use cookies");
            check(!page.body.contains("?token="), "page must not put the token in the URL");
            check(page.body.contains("127.0.0.1"), "page states loopback only");
            check(page.body.contains("token is optional"), "page states the token is optional");
            check(page.body.contains("Any local process can read the environment variable IDROID_TOKEN"),
                    "page states local processes can read IDROID_TOKEN");
            check(page.body.contains("same user account"), "page states token limits");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testCliServeTokenRuntime() {
        ServeThread serve = startServeThread("--token", "cli-secret");
        int code = -1;
        try {
            int port = serve.port;
            HttpResult missing = httpRequest(port, "GET", "/api/health", null);
            equal(401, missing.status, "CLI token missing header status");
            equal("{\"error\":\"unauthorized\"}", missing.body, "CLI token missing header body");
            HttpResult wrong = httpRequest(port, "GET", "/api/health", null, "wrong");
            equal(401, wrong.status, "CLI token wrong header status");
            HttpResult ok = httpRequest(port, "GET", "/api/health", null, "cli-secret");
            equal(200, ok.status, "CLI token correct header status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", ok.body,
                    "CLI token health body");
            check(!serve.out().contains("Warning:"), "token set must not warn on stdout: " + serve.out());
            check(!serve.err().contains("Warning:"), "token set must not warn on stderr: " + serve.err());
        } finally {
            code = serve.stop();
        }
        equal(0, code, "token serve CLI exit code");
    }

    private static void testCliServeNoTokenRuntime() {
        ServeThread serve = startServeThread();
        int code = -1;
        try {
            int port = serve.port;
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal(200, health.status, "no-token CLI health status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", health.body,
                    "no-token CLI health body");
            HttpResult page = httpRequest(port, "GET", "/", null);
            equal(200, page.status, "no-token CLI page status");
            check(!serve.out().contains("Warning:"),
                    "startup warning goes to stderr, not stdout: " + serve.out());
            equal(1, countOccurrences(serve.err(), "Warning:"),
                    "one startup warning on stderr: " + serve.err());
            check(serve.err().contains("no authentication"),
                    "startup warning names missing authentication: " + serve.err());
        } finally {
            code = serve.stop();
        }
        equal(0, code, "no-token serve CLI exit code");
    }

    private static void testCliServeEnvToken() {
        ServeProcess envOnly = startServeProcess("env-secret");
        try {
            check(!envOnly.output().contains("Warning:"),
                    "env token must suppress the warning: " + envOnly.output());
            HttpResult missing = httpRequest(envOnly.port, "GET", "/api/health", null);
            equal(401, missing.status, "env token missing header status");
            HttpResult ok = httpRequest(envOnly.port, "GET", "/api/health", null, "env-secret");
            equal(200, ok.status, "env token health status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}", ok.body,
                    "env token health body");
        } finally {
            envOnly.stop();
        }

        ServeProcess override = startServeProcess("env-secret", "--token", "cli-secret");
        try {
            check(!override.output().contains("Warning:"),
                    "CLI token must suppress the warning: " + override.output());
            HttpResult cliOk = httpRequest(override.port, "GET", "/api/health", null, "cli-secret");
            equal(200, cliOk.status, "CLI token overrides env token");
            HttpResult envWrong = httpRequest(override.port, "GET", "/api/health", null, "env-secret");
            equal(401, envWrong.status, "env token is rejected when --token is given");
        } finally {
            override.stop();
        }
    }

    private static void testCliServeHostLoopback() {
        ServeThread explicit = startServeThread("--host", "127.0.0.1");
        int code = -1;
        try {
            int port = explicit.port;
            check(explicit.out().contains("Listening on http://127.0.0.1:" + port),
                    "explicit --host 127.0.0.1 startup line: " + explicit.out());
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal(200, health.status, "explicit --host 127.0.0.1 health status");
            check(!explicit.err().contains("unencrypted"),
                    "loopback bind must not print network warning: " + explicit.err());
            check(!explicit.err().contains("local network"),
                    "loopback bind must not print network warning: " + explicit.err());
        } finally {
            code = explicit.stop();
        }
        equal(0, code, "explicit --host 127.0.0.1 exit code");

        ServeThread defaults = startServeThread();
        int defaultCode = -1;
        try {
            check(defaults.out().contains("Listening on http://127.0.0.1:" + defaults.port),
                    "default host startup line stays loopback: " + defaults.out());
            HttpResult health = httpRequest(defaults.port, "GET", "/api/health", null);
            equal(200, health.status, "default host health status");
            check(!defaults.err().contains("unencrypted"),
                    "default bind must not print network warning: " + defaults.err());
        } finally {
            defaultCode = defaults.stop();
        }
        equal(0, defaultCode, "default host exit code");
    }

    private static void testCliServeHostUsageErrors() {
        Result missing = runCli("serve", "--host");
        equal(2, missing.code, "serve missing host value exit code");
        equal("", missing.out, "serve missing host value stdout");
        check(singleLine(missing.err) && missing.err.contains("--host"),
                "serve missing host value one-line stderr: " + missing.err);

        Result empty = runCli("serve", "--host", "");
        equal(2, empty.code, "serve empty host value exit code");
        equal("", empty.out, "serve empty host value stdout");
        check(singleLine(empty.err) && empty.err.contains("--host"),
                "serve empty host value one-line stderr: " + empty.err);

        Result spaces = runCli("serve", "--host", "127.0.0.1 extra");
        equal(2, spaces.code, "serve host value with spaces exit code");
        equal("", spaces.out, "serve host value with spaces stdout");
        check(singleLine(spaces.err) && spaces.err.contains("--host"),
                "serve host value with spaces one-line stderr: " + spaces.err);

        Result unresolvable = runCli("serve", "--host", "bad..host");
        equal(2, unresolvable.code, "serve unresolvable host value exit code");
        equal("", unresolvable.out, "serve unresolvable host value stdout");
        check(singleLine(unresolvable.err) && unresolvable.err.contains("--host"),
                "serve unresolvable host value one-line stderr: " + unresolvable.err);

        Result duplicate = runCli("serve", "--host", "127.0.0.1", "--host", "127.0.0.1");
        equal(2, duplicate.code, "serve duplicate host exit code");
        equal("", duplicate.out, "serve duplicate host stdout");
        check(singleLine(duplicate.err) && duplicate.err.contains("--host given more than once"),
                "serve duplicate host one-line stderr: " + duplicate.err);
    }

    private static void testCliServeHostRefusedWithoutToken() {
        int port = freeLoopbackPort();
        Result refused = runCli("serve", "--host", "192.0.2.10", "--port", String.valueOf(port));
        equal(1, refused.code, "serve non-loopback without token exit code");
        equal("", refused.out, "serve non-loopback without token stdout");
        check(singleLine(refused.err), "serve non-loopback refusal one-line stderr: " + refused.err);
        check(refused.err.contains("192.0.2.10") && refused.err.contains("needs a token"),
                "serve non-loopback refusal names the address and token: " + refused.err);
        check(!canReachLoopback(port), "serve non-loopback without token must not bind the port");

        int serialPort = freeLoopbackPort();
        Result beforeSerial = runCli("serve", "--host", "192.0.2.10", "--port", String.valueOf(serialPort),
                "--serial", "/dev/idroid-missing-device");
        equal(1, beforeSerial.code, "serve non-loopback refusal before serial open exit code");
        check(beforeSerial.err.contains("needs a token") && !beforeSerial.err.contains("cannot open serial"),
                "serve refuses before opening the serial device: " + beforeSerial.err);
        check(!canReachLoopback(serialPort), "serve non-loopback refusal must not bind the serial port");
    }

    private static void testBridgeHostDecision() {
        try {
            InetAddress loopback = InetAddress.getByName("127.0.0.1");
            InetAddress nonLoopback = InetAddress.getByName("192.0.2.10");
            InetAddress wildcard = InetAddress.getByName("0.0.0.0");
            check(HttpBridge.startRefusal(loopback, false) == null,
                    "loopback bind needs no token");
            check(HttpBridge.startRefusal(loopback, true) == null,
                    "loopback bind allows a token");
            check(HttpBridge.startRefusal(nonLoopback, true) == null,
                    "non-loopback bind with a token is allowed");
            String refusal = HttpBridge.startRefusal(nonLoopback, false);
            check(refusal != null && refusal.contains("192.0.2.10") && refusal.contains("needs a token"),
                    "non-loopback bind without token is refused: " + refusal);
            String warning = HttpBridge.bindWarning(nonLoopback);
            check(warning.contains("Warning:") && warning.contains("unencrypted")
                    && warning.contains("local network") && warning.contains("security boundary"),
                    "non-loopback startup warning names the risks: " + warning);
            equal("http://127.0.0.1:8080", HttpBridge.formatBaseUrl(loopback, 8080), "loopback base URL");
            equal("http://192.0.2.10:8080", HttpBridge.formatBaseUrl(nonLoopback, 8080),
                    "non-loopback base URL names the phone address");
            String ipv6 = HttpBridge.formatBaseUrl(InetAddress.getByName("::1"), 8080);
            check(ipv6.startsWith("http://[") && ipv6.endsWith("]:8080"), "IPv6 base URL brackets: " + ipv6);
            check(HttpBridge.clientAllowed(loopback, loopback, loopback),
                    "loopback bind accepts loopback clients");
            check(!HttpBridge.clientAllowed(loopback, loopback, nonLoopback),
                    "loopback bind still refuses non-loopback clients");
            check(HttpBridge.clientAllowed(nonLoopback, nonLoopback, nonLoopback),
                    "non-loopback bind accepts clients on the bound interface");
            check(!HttpBridge.clientAllowed(nonLoopback, loopback, nonLoopback),
                    "non-loopback bind refuses a request on another local interface");
            check(HttpBridge.clientAllowed(wildcard, nonLoopback, nonLoopback),
                    "wildcard bind accepts a client on a local interface");
            check(!HttpBridge.clientAllowed(loopback, loopback, null),
                    "null client address is refused");
        } catch (IOException e) {
            throw new AssertionError("cannot resolve test address: " + e, e);
        }
    }

    private static void testOpenSerialTimeout() {
        Path file = null;
        try {
            file = Files.createTempFile("idroid-open-serial-", ".bin");
            StreamLink defaultLink = StreamLink.openSerial(file.toString());
            try {
                equal(StreamLink.DEFAULT_TIMEOUT_MILLIS, timeoutOf(defaultLink),
                        "openSerial single-argument deadline");
            } finally {
                defaultLink.close();
            }
            StreamLink configuredLink = StreamLink.openSerial(file.toString(), 4321L);
            try {
                equal(4321L, timeoutOf(configuredLink), "openSerial configured deadline");
            } finally {
                configuredLink.close();
            }
            ProtocolException emptyDefault = expectThrows(ProtocolException.class,
                    () -> {
                        try {
                            StreamLink.openSerial("");
                        } catch (IOException e) {
                            throw new AssertionError("unexpected IOException: " + e, e);
                        }
                    }, "openSerial empty path");
            check(emptyDefault.getMessage().contains("must not be empty"),
                    "openSerial empty path message: " + emptyDefault.getMessage());
            ProtocolException emptyConfigured = expectThrows(ProtocolException.class,
                    () -> {
                        try {
                            StreamLink.openSerial("", 5000L);
                        } catch (IOException e) {
                            throw new AssertionError("unexpected IOException: " + e, e);
                        }
                    }, "openSerial configured empty path");
            check(emptyConfigured.getMessage().contains("must not be empty"),
                    "openSerial configured empty path message: " + emptyConfigured.getMessage());
        } catch (IOException e) {
            throw new AssertionError("openSerial temp I/O failed: " + e, e);
        } finally {
            if (file != null) {
                try {
                    Files.deleteIfExists(file);
                } catch (IOException ignored) {
                    // Test cleanup is best effort.
                }
            }
        }
    }

    private static long timeoutOf(StreamLink link) {
        try {
            Field field = StreamLink.class.getDeclaredField("timeoutMillis");
            field.setAccessible(true);
            return field.getLong(link);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("cannot read StreamLink timeout: " + e, e);
        }
    }

    private static void testStreamLinkSlowReplyTimeout() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        SlowReplyInputStream input = new SlowReplyInputStream(30000L);
        StreamLink link = new StreamLink(input, output, 60L);
        try {
            long start = System.nanoTime();
            LinkTimeoutException timeout = expectThrows(LinkTimeoutException.class,
                    () -> exchange(link, bytes("13 41 01")), "slow reply timeout");
            long elapsedMillis = (System.nanoTime() - start) / 1_000_000L;
            check(timeout.getMessage().contains("timeout"),
                    "slow reply timeout message: " + timeout.getMessage());
            check(timeout.getMessage().contains("60 ms"),
                    "slow reply timeout names configured deadline: " + timeout.getMessage());
            check(timeout.getMessage().contains("13 41 01"),
                    "slow reply timeout names sent frame: " + timeout.getMessage());
            check(!timeout.getMessage().contains("2000"),
                    "slow reply timeout must not name the default deadline: " + timeout.getMessage());
            check(elapsedMillis >= 30L && elapsedMillis < 5000L,
                    "slow reply should stop near the 60 ms deadline, took " + elapsedMillis + " ms");
            equal("13 41 01", Hex.format(output.toByteArray()),
                    "slow reply wrote the frame before timing out");
        } finally {
            link.close();
        }
    }

    private static void testCliTimeoutAccepted() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-timeout-accepted-");
            Path script = dir.resolve("script.txt");
            Files.writeString(script, "STAND_UP\n", StandardCharsets.UTF_8);
            Path logFile = dir.resolve("commands.jsonl");
            Files.writeString(logFile, replayEntry("GO_FORWARD", "134101") + "\n",
                    StandardCharsets.UTF_8);

            for (String value : new String[] {"1", "1500", "60000"}) {
                Result send = runCli("send", "encode:STAND_UP", "--timeout-ms", value);
                equal(0, send.code, "send --timeout-ms " + value + " exit code");
                check(send.out.contains("Command: STAND_UP"),
                        "send --timeout-ms " + value + " output: " + send.out);
                equal("", send.err, "send --timeout-ms " + value + " stderr");

                Result run = runCli("run", script.toString(), "--timeout-ms", value);
                equal(0, run.code, "run --timeout-ms " + value + " exit code");
                check(run.out.contains("Line 1: sent 13 49 04 -> Ok 21"),
                        "run --timeout-ms " + value + " output: " + run.out);
                equal("", run.err, "run --timeout-ms " + value + " stderr");

                Result replay = runCli("replay", "--log", logFile.toString(), "--timeout-ms", value);
                equal(0, replay.code, "replay --timeout-ms " + value + " exit code");
                check(replay.out.contains("Line 1: sent 13 41 01 -> Ok 21"),
                        "replay --timeout-ms " + value + " output: " + replay.out);
                equal("", replay.err, "replay --timeout-ms " + value + " stderr");

                ServeThread serve = startServeThread("--timeout-ms", value);
                int serveCode = -1;
                try {
                    HttpResult health = httpRequest(serve.port, "GET", "/api/health", null);
                    equal(200, health.status, "serve --timeout-ms " + value + " health status");
                    equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,"
                            + "\"running\":null,\"timeoutMs\":" + value
                            + ",\"watchdogMs\":0,\"watchdogArmed\":false,\"keepaliveMs\":0}",
                            health.body, "serve --timeout-ms " + value + " health body");
                } finally {
                    serveCode = serve.stop();
                }
                equal(0, serveCode, "serve --timeout-ms " + value + " exit code");
            }
        } catch (IOException e) {
            throw new AssertionError("timeout CLI temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testCliTimeoutUsageErrors() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-timeout-usage-");
            Path script = dir.resolve("script.txt");
            Files.writeString(script, "STAND_UP\n", StandardCharsets.UTF_8);
            Path logFile = dir.resolve("commands.jsonl");
            Files.writeString(logFile, replayEntry("GO_FORWARD", "134101") + "\n",
                    StandardCharsets.UTF_8);
            String[][] cases = {
                    {"not-whole", "--timeout-ms", "abc"},
                    {"decimal", "--timeout-ms", "1.5"},
                    {"huge", "--timeout-ms", "99999999999999999999"},
                    {"zero", "--timeout-ms", "0"},
                    {"negative", "--timeout-ms", "-1"},
                    {"above-max", "--timeout-ms", "60001"},
                    {"empty", "--timeout-ms", ""},
                    {"missing", "--timeout-ms"},
                    {"twice", "--timeout-ms", "100", "--timeout-ms", "200"}
            };
            for (String mode : new String[] {"send", "run", "replay", "serve"}) {
                for (String[] testCase : cases) {
                    List<String> argList = new ArrayList<>();
                    argList.add(mode);
                    int port = -1;
                    if ("send".equals(mode)) {
                        argList.add("encode:STAND_UP");
                    } else if ("run".equals(mode)) {
                        argList.add(script.toString());
                    } else if ("replay".equals(mode)) {
                        argList.add("--log");
                        argList.add(logFile.toString());
                    } else {
                        port = freeLoopbackPort();
                        argList.add("--port");
                        argList.add(String.valueOf(port));
                    }
                    for (int j = 1; j < testCase.length; j++) {
                        argList.add(testCase[j]);
                    }
                    Result rejected = runCli(argList.toArray(new String[0]));
                    String what = mode + " " + testCase[0];
                    equal(2, rejected.code, what + " exit code");
                    equal("", rejected.out, what + " stdout");
                    check(singleLine(rejected.err), what + " one stderr line: " + rejected.err);
                    check(rejected.err.contains("--timeout-ms"),
                            what + " names the option: " + rejected.err);
                    check(rejected.err.contains("1 to 60000"),
                            what + " names the range: " + rejected.err);
                    if (port >= 0) {
                        check(!canReachLoopback(port), what + " must not bind the port");
                    }
                }
            }
        } catch (IOException e) {
            throw new AssertionError("timeout usage temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testWatchdogKeepaliveMillis() {
        long[][] cases = {
                {0L, 0L},
                {1L, 50L},
                {149L, 50L},
                {150L, 50L},
                {151L, 50L},
                {999L, 333L},
                {1000L, 333L},
                {1001L, 333L},
                {2000L, 666L},
                {3000L, 1000L},
                {600000L, 200000L}
        };
        for (long[] item : cases) {
            equal(item[1], HttpBridge.keepaliveMillis(item[0]),
                    "keepaliveMs for watchdog " + item[0]);
        }
    }

    private static void testWatchdogCliUsage() {
        for (String value : new String[] {"0", "1000", "600000"}) {
            String expectedKeepalive = "0".equals(value) ? "0"
                    : ("1000".equals(value) ? "333" : "200000");
            ServeThread serve = startServeThread("--watchdog-ms", value);
            int serveCode = -1;
            try {
                HttpResult health = httpRequest(serve.port, "GET", "/api/health", null);
                equal(200, health.status, "serve --watchdog-ms " + value + " health status");
                equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,"
                        + "\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":" + value
                        + ",\"watchdogArmed\":false,\"keepaliveMs\":" + expectedKeepalive + "}",
                        health.body, "serve --watchdog-ms " + value + " health body");
            } finally {
                serveCode = serve.stop();
            }
            equal(0, serveCode, "serve --watchdog-ms " + value + " exit code");
        }
        String[][] cases = {
                {"not-whole", "--watchdog-ms", "abc"},
                {"decimal", "--watchdog-ms", "1.5"},
                {"huge", "--watchdog-ms", "99999999999999999999"},
                {"negative", "--watchdog-ms", "-1"},
                {"above-max", "--watchdog-ms", "600001"},
                {"empty", "--watchdog-ms", ""},
                {"missing", "--watchdog-ms"},
                {"twice", "--watchdog-ms", "100", "--watchdog-ms", "200"}
        };
        for (String[] testCase : cases) {
            int port = freeLoopbackPort();
            List<String> argList = new ArrayList<>();
            argList.add("serve");
            argList.add("--port");
            argList.add(String.valueOf(port));
            for (int j = 1; j < testCase.length; j++) {
                argList.add(testCase[j]);
            }
            Result rejected = runCli(argList.toArray(new String[0]));
            String what = "serve watchdog " + testCase[0];
            equal(2, rejected.code, what + " exit code");
            equal("", rejected.out, what + " stdout");
            check(singleLine(rejected.err), what + " one stderr line: " + rejected.err);
            check(rejected.err.contains("--watchdog-ms"), what + " names the option: " + rejected.err);
            check(rejected.err.contains("0 to 600000"), what + " names the range: " + rejected.err);
            check(!canReachLoopback(port), what + " must not bind the port");
        }
    }

    private static void testWatchdogStopsRun() {
        Path dir = null;
        SimulatedLink simulator = null;
        HttpBridge bridge = null;
        Thread runThread = null;
        final HttpResult[] runResult = new HttpResult[1];
        final Throwable[] runError = new Throwable[1];
        try {
            dir = Files.createTempDirectory("idroid-watchdog-stops-");
            Files.writeString(dir.resolve("watch.txt"), "GO_FORWARD\nSTAND_UP\n", StandardCharsets.UTF_8);
            simulator = new SimulatedLink();
            PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            bridge = startWatchdogBridge(simulator, log, dir, null, 500L);
            int port = bridge.port();
            long start = System.nanoTime();
            runThread = new Thread(() -> {
                try {
                    runResult[0] = httpRequest(port, "POST", "/api/run",
                            "{\"name\":\"watch.txt\",\"delayMs\":3000}");
                } catch (Throwable error) {
                    runError[0] = error;
                }
            }, "idroid-watchdog-stop-test");
            runThread.setDaemon(true);
            runThread.start();
            joinQuietly(runThread, 5000L);
            long elapsedMillis = (System.nanoTime() - start) / 1_000_000L;
            check(!runThread.isAlive(), "watchdog did not stop the routine in bounded time");
            check(runError[0] == null, "watchdog run request failed: " + runError[0]);
            check(runResult[0] != null, "watchdog run gave no result");
            equal(200, runResult[0].status, "watchdog stopped run status");
            check(runResult[0].body.contains("\"stopped\":true"),
                    "watchdog stopped run body: " + runResult[0].body);
            check(runResult[0].body.contains("\"stopReason\":\"watchdog\""),
                    "watchdog stop reason: " + runResult[0].body);
            check(runResult[0].body.contains("\"status\":\"failed\""),
                    "watchdog stopped run status field: " + runResult[0].body);
            check(runResult[0].body.contains("\"frames\":2,\"sent\":1"),
                    "watchdog stopped after the first frame: " + runResult[0].body);
            check(elapsedMillis < 4000L, "watchdog stop took too long: " + elapsedMillis + " ms");

            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal(200, health.status, "health after watchdog stop status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":1,\"halted\":false,"
                    + "\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":500,"
                    + "\"watchdogArmed\":false,\"keepaliveMs\":166}", health.body, "health after watchdog stop body");
            HttpResult send = httpRequest(port, "POST", "/api/send", "{\"command\":\"GO_FORWARD\"}");
            equal(200, send.status, "send after watchdog stop status");
            equal("{\"sent\":\"13 41 01\",\"reply\":\"21\",\"status\":\"ok\"}", send.body,
                    "send after watchdog stop body");
        } catch (IOException e) {
            throw new AssertionError("watchdog stop temp I/O failed: " + e, e);
        } finally {
            if (runThread != null) {
                joinQuietly(runThread, 5000L);
            }
            if (bridge != null) {
                bridge.stop();
            }
            if (simulator != null) {
                simulator.close();
            }
            deleteTree(dir);
        }
    }

    private static void testWatchdogAuthenticatedHealthResetsTimer() {
        Path dir = null;
        SimulatedLink simulator = null;
        HttpBridge bridge = null;
        Thread runThread = null;
        final HttpResult[] runResult = new HttpResult[1];
        final Throwable[] runError = new Throwable[1];
        final String token = "watchdog-secret";
        try {
            dir = Files.createTempDirectory("idroid-watchdog-reset-");
            Files.writeString(dir.resolve("watch.txt"), "GO_FORWARD\nSTAND_UP\n", StandardCharsets.UTF_8);
            simulator = new SimulatedLink();
            PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            bridge = startWatchdogBridge(simulator, log, dir, token, 1000L);
            final int port = bridge.port();
            runThread = new Thread(() -> {
                try {
                    runResult[0] = httpRequest(port, "POST", "/api/run",
                            "{\"name\":\"watch.txt\",\"delayMs\":2500}", token);
                } catch (Throwable error) {
                    runError[0] = error;
                }
            }, "idroid-watchdog-reset-test");
            runThread.setDaemon(true);
            runThread.start();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(6L);
            boolean sawArmed = false;
            String armedBody = null;
            while (runThread.isAlive() && System.nanoTime() < deadline) {
                HttpResult health = httpRequest(port, "GET", "/api/health", null, token);
                equal(200, health.status, "health while watchdog keepalive run status");
                if (health.body.contains("\"watchdogMs\":1000")
                        && health.body.contains("\"watchdogArmed\":true")
                        && health.body.contains("\"keepaliveMs\":333")
                        && health.body.contains("\"running\":\"watch.txt\"")) {
                    sawArmed = true;
                    armedBody = health.body;
                }
                try {
                    Thread.sleep(150L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError("interrupted while keeping the run alive", e);
                }
            }
            joinQuietly(runThread, 5000L);
            check(!runThread.isAlive(), "watchdog keepalive run did not finish");
            check(runError[0] == null, "watchdog keepalive run request failed: " + runError[0]);
            check(runResult[0] != null, "watchdog keepalive run gave no result");
            equal(200, runResult[0].status, "watchdog keepalive run status");
            equal("{\"name\":\"watch.txt\",\"frames\":2,\"sent\":2,\"failed\":0,\"status\":\"ok\"}",
                    runResult[0].body, "watchdog keepalive run body");
            check(sawArmed, "health during the run never reported watchdogArmed true: " + armedBody);
            HttpResult after = httpRequest(port, "GET", "/api/health", null, token);
            equal(200, after.status, "health after watchdog keepalive run status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":2,\"halted\":false,"
                    + "\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":1000,"
                    + "\"watchdogArmed\":false,\"keepaliveMs\":333}", after.body, "health after watchdog keepalive run body");
        } catch (IOException e) {
            throw new AssertionError("watchdog keepalive temp I/O failed: " + e, e);
        } finally {
            if (runThread != null) {
                joinQuietly(runThread, 5000L);
            }
            if (bridge != null) {
                bridge.stop();
            }
            if (simulator != null) {
                simulator.close();
            }
            deleteTree(dir);
        }
    }

    private static void testWatchdog401DoesNotResetTimer() {
        Path dir = null;
        SimulatedLink simulator = null;
        HttpBridge bridge = null;
        Thread runThread = null;
        final HttpResult[] runResult = new HttpResult[1];
        final Throwable[] runError = new Throwable[1];
        final String token = "watchdog-secret";
        try {
            dir = Files.createTempDirectory("idroid-watchdog-401-");
            Files.writeString(dir.resolve("watch.txt"), "GO_FORWARD\nSTAND_UP\n", StandardCharsets.UTF_8);
            simulator = new SimulatedLink();
            PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            bridge = startWatchdogBridge(simulator, log, dir, token, 500L);
            final int port = bridge.port();
            runThread = new Thread(() -> {
                try {
                    runResult[0] = httpRequest(port, "POST", "/api/run",
                            "{\"name\":\"watch.txt\",\"delayMs\":3000}", token);
                } catch (Throwable error) {
                    runError[0] = error;
                }
            }, "idroid-watchdog-401-test");
            runThread.setDaemon(true);
            runThread.start();
            long start = System.nanoTime();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(4L);
            int unauthorized = 0;
            while (runThread.isAlive() && System.nanoTime() < deadline) {
                HttpResult denied = httpRequest(port, "GET", "/api/health", null, "wrong-token");
                equal(401, denied.status, "wrong-token health during watchdog run status");
                equal("{\"error\":\"unauthorized\"}", denied.body, "wrong-token health body");
                unauthorized++;
                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError("interrupted while sending 401 requests", e);
                }
            }
            joinQuietly(runThread, 5000L);
            long elapsedMillis = (System.nanoTime() - start) / 1_000_000L;
            check(!runThread.isAlive(), "401 responses kept the routine alive");
            check(runError[0] == null, "watchdog 401 run request failed: " + runError[0]);
            check(runResult[0] != null, "watchdog 401 run gave no result");
            equal(200, runResult[0].status, "watchdog 401 run status");
            check(runResult[0].body.contains("\"stopped\":true"),
                    "watchdog 401 run body: " + runResult[0].body);
            check(runResult[0].body.contains("\"stopReason\":\"watchdog\""),
                    "watchdog 401 stop reason: " + runResult[0].body);
            check(unauthorized >= 1, "no 401 request was sent during the run");
            check(elapsedMillis < 4000L, "watchdog 401 stop took too long: " + elapsedMillis + " ms");
            HttpResult health = httpRequest(port, "GET", "/api/health", null, token);
            equal(200, health.status, "health after watchdog 401 run status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":1,\"halted\":false,"
                    + "\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":500,"
                    + "\"watchdogArmed\":false,\"keepaliveMs\":166}", health.body, "health after watchdog 401 run body");
        } catch (IOException e) {
            throw new AssertionError("watchdog 401 temp I/O failed: " + e, e);
        } finally {
            if (runThread != null) {
                joinQuietly(runThread, 5000L);
            }
            if (bridge != null) {
                bridge.stop();
            }
            if (simulator != null) {
                simulator.close();
            }
            deleteTree(dir);
        }
    }

    private static void testWatchdogOffByDefault() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        Thread runThread = null;
        final HttpResult[] runResult = new HttpResult[1];
        final Throwable[] runError = new Throwable[1];
        try {
            int port = bridge.port();
            HttpResult idle = httpRequest(port, "GET", "/api/health", null);
            equal(200, idle.status, "default health status");
            equal("{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,"
                    + "\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":0,"
                    + "\"watchdogArmed\":false,\"keepaliveMs\":0}", idle.body, "default health shows watchdog off");
            runThread = new Thread(() -> {
                try {
                    runResult[0] = httpRequest(port, "POST", "/api/run",
                            "{\"name\":\"demo.txt\",\"delayMs\":300}");
                } catch (Throwable error) {
                    runError[0] = error;
                }
            }, "idroid-watchdog-off-test");
            runThread.setDaemon(true);
            runThread.start();
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(3L);
            boolean sawRunning = false;
            while (runThread.isAlive() && System.nanoTime() < deadline) {
                HttpResult active = httpRequest(port, "GET", "/api/health", null);
                equal(200, active.status, "health while watchdog-off run status");
                if (active.body.contains("\"running\":\"demo.txt\"")) {
                    check(active.body.contains("\"watchdogMs\":0"),
                            "watchdog-off health value: " + active.body);
                    check(active.body.contains("\"watchdogArmed\":false"),
                            "watchdog-off health armed: " + active.body);
                    check(active.body.contains("\"keepaliveMs\":0"),
                            "watchdog-off health keepalive: " + active.body);
                    sawRunning = true;
                    break;
                }
                try {
                    Thread.sleep(50L);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new AssertionError("interrupted while checking the watchdog-off run", e);
                }
            }
            joinQuietly(runThread, 5000L);
            check(!runThread.isAlive(), "watchdog-off run did not finish");
            check(runError[0] == null, "watchdog-off run request failed: " + runError[0]);
            check(runResult[0] != null, "watchdog-off run gave no result");
            check(sawRunning, "health never showed the watchdog-off run as running");
            equal(200, runResult[0].status, "watchdog-off run status");
            equal("{\"name\":\"demo.txt\",\"frames\":4,\"sent\":4,\"failed\":0,\"status\":\"ok\"}",
                    runResult[0].body, "watchdog-off run body");
        } finally {
            if (runThread != null) {
                joinQuietly(runThread, 5000L);
            }
            bridge.stop();
            simulator.close();
        }
    }

    private static void testWatchdogPage() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            HttpResult page = httpRequest(bridge.port(), "GET", "/", null);
            equal(200, page.status, "watchdog page status");
            check(page.body.contains("watchdogMs"), "page reads watchdogMs from health");
            check(page.body.contains("health.keepaliveMs"),
                    "page reads keepaliveMs from health");
            check(page.body.contains("var delay = keepaliveMs;"),
                    "page uses the keepaliveMs value from health as its interval");
            check(!page.body.contains("Math.max(1000"),
                    "page does not compute the keepalive interval itself");
            check(page.body.contains("routinePending"),
                    "page tracks a routine run in progress");
            check(page.body.contains("clearInterval(keepaliveTimer)"),
                    "page stops keepalive pings when the run ends");
            check(page.body.contains("healthPollTimer"),
                    "page keeps the one-second health poll when the guard is off");
            check(page.body.contains("updateKeepalive()"),
                    "page updates the keepalive state from health responses");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static boolean singleLine(String text) {
        return !text.isEmpty() && text.endsWith("\n") && text.indexOf('\n') == text.length() - 1;
    }

    private static int freeLoopbackPort() {
        try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
            return socket.getLocalPort();
        } catch (IOException e) {
            throw new AssertionError("cannot find a free loopback port: " + e, e);
        }
    }

    private static boolean canReachLoopback(int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 250);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static void testReplaySendsInOrder() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-replay-order-");
            Path logFile = dir.resolve("commands.jsonl");
            Files.writeString(logFile,
                    replayEntry("GO_FORWARD", "134101") + "\n"
                            + replayEntry(null, "134904") + "\n"
                            + replayEntry("SIT_DOWN", "134908") + "\n",
                    StandardCharsets.UTF_8);
            List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
            PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
            ReplayRunner.ParsedLog parsed = ReplayRunner.parseLines(lines, err);
            equal(3, parsed.entries().size(), "parsed entries");
            equal(0L, parsed.skipped(), "parsed skipped");
            equal(1, parsed.entries().get(0).entryNumber(), "first entry number");
            equal(1, parsed.entries().get(0).lineNumber(), "first line number");
            equal("GO_FORWARD", parsed.entries().get(0).commandName(), "first command name");
            check(parsed.entries().get(1).commandName() == null, "raw entry has no command name");
            equal("", errBytes.toString(StandardCharsets.UTF_8), "no warnings on a valid log");
            List<ReplayRunner.Entry> selected = ReplayRunner.select(parsed, null, null);
            RecordingLink link = new RecordingLink();
            try {
                RobotSession session = new RobotSession(link);
                ReplayRunner.Result result = ReplayRunner.replay(selected, parsed.skipped(), session,
                        0, false, false, out, err);
                equal(3L, result.matched(), "replay matched");
                equal(3L, result.sent(), "replay sent");
                equal(0L, result.skipped(), "replay skipped");
                equal(0L, result.failed(), "replay failed");
                check(result.clean(), "clean replay");
                check(!result.stopped(), "replay must not stop");
            } finally {
                link.close();
            }
            List<String> sentHex = new ArrayList<>();
            for (byte[] frame : link.frames()) {
                sentHex.add(Hex.format(frame));
            }
            equal(List.of("13 41 01", "13 49 04", "13 49 08"), sentHex,
                    "sent bytes must match the log order");
            equal("", errBytes.toString(StandardCharsets.UTF_8), "replay stderr must be empty");
            String stdout = outBytes.toString(StandardCharsets.UTF_8);
            check(stdout.contains("Line 1: sent 13 41 01 -> Ok 21"), "first replay line: " + stdout);
            check(stdout.contains("Line 2: sent 13 49 04 -> Ok 21"), "second replay line: " + stdout);
            check(stdout.contains("Line 3: sent 13 49 08 -> Ok 21"), "third replay line: " + stdout);
            check(stdout.contains("Summary: matched=3, sent=3, skipped=0, failed=0"),
                    "replay summary: " + stdout);
        } catch (IOException e) {
            throw new AssertionError("replay order temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testReplayRange() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-replay-range-");
            Path logFile = dir.resolve("commands.jsonl");
            Files.writeString(logFile,
                    replayEntry("GO_FORWARD", "134101") + "\n"
                            + replayEntry("STAND_UP", "134904") + "\n"
                            + replayEntry("SIT_DOWN", "134908") + "\n"
                            + replayEntry("HEAD_PAN_LEFT", "132401") + "\n",
                    StandardCharsets.UTF_8);
            Result middle = runCli("replay", "--log", logFile.toString(),
                    "--from", "2", "--to", "3", "--delay-ms", "0");
            equal(0, middle.code, "middle range exit code");
            equal("", middle.err, "middle range stderr");
            check(middle.out.contains("Line 2: sent 13 49 04 -> Ok 21"),
                    "range must include first bound: " + middle.out);
            check(middle.out.contains("Line 3: sent 13 49 08 -> Ok 21"),
                    "range must include last bound: " + middle.out);
            check(!middle.out.contains("13 41 01"), "range must exclude entry before --from");
            check(!middle.out.contains("13 24 01"), "range must exclude entry after --to");
            check(middle.out.contains("Summary: matched=2, sent=2, skipped=0, failed=0"),
                    "middle range summary: " + middle.out);

            Result fromOnly = runCli("replay", "--log", logFile.toString(), "--from", "2");
            equal(0, fromOnly.code, "from-only exit code");
            check(fromOnly.out.contains("Line 2: sent 13 49 04 -> Ok 21"),
                    "from-only includes entry 2: " + fromOnly.out);
            check(fromOnly.out.contains("Line 4: sent 13 24 01 -> Ok 21"),
                    "from-only --to defaults to the last entry: " + fromOnly.out);
            check(!fromOnly.out.contains("13 41 01"), "from-only excludes entry 1");
            check(fromOnly.out.contains("Summary: matched=3, sent=3, skipped=0, failed=0"),
                    "from-only summary: " + fromOnly.out);

            Result toOnly = runCli("replay", "--log", logFile.toString(), "--to", "1");
            equal(0, toOnly.code, "to-only exit code");
            check(toOnly.out.contains("Line 1: sent 13 41 01 -> Ok 21"),
                    "to-only includes entry 1: " + toOnly.out);
            check(!toOnly.out.contains("13 49 04"), "to-only excludes entry 2");
            check(toOnly.out.contains("Summary: matched=1, sent=1, skipped=0, failed=0"),
                    "to-only summary: " + toOnly.out);

            Result full = runCli("replay", "--log", logFile.toString(), "--from", "1", "--to", "4");
            equal(0, full.code, "full range exit code");
            check(full.out.contains("Line 4: sent 13 24 01 -> Ok 21"),
                    "full range includes entry 4: " + full.out);
            check(full.out.contains("Summary: matched=4, sent=4, skipped=0, failed=0"),
                    "full range summary: " + full.out);
        } catch (IOException e) {
            throw new AssertionError("replay range temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testReplaySkipsMalformed() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-replay-malformed-");
            Path logFile = dir.resolve("mixed.jsonl");
            Files.writeString(logFile,
                    replayEntry("GO_FORWARD", "134101") + "\n"
                            + "this is not json\n"
                            + "{\"timestamp\":\"2026-12-28T12:00:00.000Z\"}\n"
                            + replayEntry(null, "13e101") + "\n"
                            + replayEntry(null, "134904") + "\n"
                            + "{\"bytes\":134101}\n"
                            + replayEntry("SIT_DOWN", "134908") + "\n",
                    StandardCharsets.UTF_8);
            Result ranged = runCli("replay", "--log", logFile.toString(), "--from", "2", "--to", "3");
            equal(0, ranged.code, "ranged malformed exit code");
            equal(4, countOccurrences(ranged.err, "Warning:"),
                    "one warning per bad line: " + ranged.err);
            check(ranged.err.contains("Warning: line 2: skipped: not valid JSON"),
                    "line 2 warning: " + ranged.err);
            check(ranged.err.contains("Warning: line 3: skipped: missing \"bytes\" field"),
                    "line 3 warning: " + ranged.err);
            check(ranged.err.contains("Warning: line 4: skipped: bytes failed validation"),
                    "line 4 warning: " + ranged.err);
            check(ranged.err.contains("Warning: line 6: skipped: \"bytes\" field is not a string"),
                    "line 6 warning: " + ranged.err);
            check(ranged.out.contains("Line 5: sent 13 49 04 -> Ok 21"),
                    "entry 2 must be line 5: " + ranged.out);
            check(ranged.out.contains("Line 7: sent 13 49 08 -> Ok 21"),
                    "entry 3 must be line 7: " + ranged.out);
            check(!ranged.out.contains("13 41 01"), "range must exclude entry 1");
            check(ranged.out.contains("Summary: matched=2, sent=2, skipped=4, failed=0"),
                    "ranged malformed summary: " + ranged.out);

            Result all = runCli("replay", "--log", logFile.toString());
            equal(0, all.code, "all malformed exit code");
            equal(4, countOccurrences(all.err, "Warning:"),
                    "all run gives one warning per bad line: " + all.err);
            check(all.out.contains("Line 1: sent 13 41 01 -> Ok 21"),
                    "all run sends entry 1: " + all.out);
            check(all.out.contains("Line 5: sent 13 49 04 -> Ok 21"),
                    "all run sends entry 2: " + all.out);
            check(all.out.contains("Line 7: sent 13 49 08 -> Ok 21"),
                    "all run sends entry 3: " + all.out);
            check(all.out.contains("Summary: matched=3, sent=3, skipped=4, failed=0"),
                    "all malformed summary: " + all.out);
        } catch (IOException e) {
            throw new AssertionError("replay malformed temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testReplayKeepGoing() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-replay-failure-");
            Path logFile = dir.resolve("commands.jsonl");
            Files.writeString(logFile,
                    replayEntry(null, "134101") + "\n"
                            + replayEntry(null, "134904") + "\n"
                            + replayEntry(null, "134908") + "\n",
                    StandardCharsets.UTF_8);
            List<String> lines = Files.readAllLines(logFile, StandardCharsets.UTF_8);
            PrintStream quietErr = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            ReplayRunner.ParsedLog parsed = ReplayRunner.parseLines(lines, quietErr);
            List<ReplayRunner.Entry> selected = ReplayRunner.select(parsed, null, null);

            ByteArrayOutputStream stopOutBytes = new ByteArrayOutputStream();
            ByteArrayOutputStream stopErrBytes = new ByteArrayOutputStream();
            PrintStream stopOut = new PrintStream(stopOutBytes, true, StandardCharsets.UTF_8);
            PrintStream stopErr = new PrintStream(stopErrBytes, true, StandardCharsets.UTF_8);
            RecordingLink stopLink = new RecordingLink();
            stopLink.failNext();
            try {
                RobotSession session = new RobotSession(stopLink);
                ReplayRunner.Result result = ReplayRunner.replay(selected, parsed.skipped(), session,
                        0, false, false, stopOut, stopErr);
                equal(3L, result.matched(), "stop matched");
                equal(1L, result.sent(), "stop sent");
                equal(1L, result.failed(), "stop failed");
                check(result.stopped(), "replay must stop at the first failure");
                check(!result.clean(), "stopped replay is not clean");
            } finally {
                stopLink.close();
            }
            equal(1, stopLink.frames().size(), "stop must send only the first frame");
            equal("", stopErrBytes.toString(StandardCharsets.UTF_8), "stop stderr");
            String stopText = stopOutBytes.toString(StandardCharsets.UTF_8);
            check(stopText.contains("Line 1: sent 13 41 01 -> Err 20"),
                    "stop prints Err on the first line: " + stopText);
            check(!stopText.contains("Line 2:"), "stop must not send the second entry: " + stopText);
            check(stopText.contains("Summary: matched=3, sent=1, skipped=0, failed=1"),
                    "stop summary: " + stopText);

            ByteArrayOutputStream keepOutBytes = new ByteArrayOutputStream();
            ByteArrayOutputStream keepErrBytes = new ByteArrayOutputStream();
            PrintStream keepOut = new PrintStream(keepOutBytes, true, StandardCharsets.UTF_8);
            PrintStream keepErr = new PrintStream(keepErrBytes, true, StandardCharsets.UTF_8);
            RecordingLink keepLink = new RecordingLink();
            keepLink.failNext();
            try {
                RobotSession session = new RobotSession(keepLink);
                ReplayRunner.Result result = ReplayRunner.replay(selected, parsed.skipped(), session,
                        0, true, false, keepOut, keepErr);
                equal(3L, result.matched(), "keep-going matched");
                equal(3L, result.sent(), "keep-going sent");
                equal(1L, result.failed(), "keep-going failed");
                check(!result.stopped(), "keep-going must not stop");
                check(!result.clean(), "replay with a failed send is not clean");
            } finally {
                keepLink.close();
            }
            equal(3, keepLink.frames().size(), "keep-going sends all frames");
            equal("", keepErrBytes.toString(StandardCharsets.UTF_8), "keep-going stderr");
            String keepText = keepOutBytes.toString(StandardCharsets.UTF_8);
            check(keepText.contains("Line 1: sent 13 41 01 -> Err 20"),
                    "keep-going first line: " + keepText);
            check(keepText.contains("Line 2: sent 13 49 04 -> Ok 21"),
                    "keep-going second line: " + keepText);
            check(keepText.contains("Line 3: sent 13 49 08 -> Ok 21"),
                    "keep-going third line: " + keepText);
            check(keepText.contains("Summary: matched=3, sent=3, skipped=0, failed=1"),
                    "keep-going summary: " + keepText);
        } catch (IOException e) {
            throw new AssertionError("replay failure temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testReplayDryRun() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-replay-dry-");
            Path logFile = dir.resolve("commands.jsonl");
            Files.writeString(logFile,
                    replayEntry("GO_FORWARD", "134101") + "\n"
                            + replayEntry(null, "134904") + "\n",
                    StandardCharsets.UTF_8);
            Path device = dir.resolve("serial-device");
            Files.writeString(device, "device data", StandardCharsets.UTF_8);
            Result dry = runCli("replay", "--log", logFile.toString(), "--dry-run",
                    "--port", device.toString());
            equal(0, dry.code, "dry-run exit code");
            equal("", dry.err, "dry-run stderr");
            check(dry.out.contains("Line 1: would send 13 41 01"),
                    "dry-run first line: " + dry.out);
            check(dry.out.contains("Line 2: would send 13 49 04"),
                    "dry-run second line: " + dry.out);
            check(!dry.out.contains("-> Ok"), "dry-run must not report sent replies: " + dry.out);
            check(dry.out.contains("Summary: matched=2, sent=0, skipped=0, failed=0"),
                    "dry-run summary: " + dry.out);
            equal("device data", Files.readString(device, StandardCharsets.UTF_8),
                    "dry-run must not open the serial device");

            Result missingDevice = runCli("replay", "--log", logFile.toString(), "--dry-run",
                    "--port", dir.resolve("missing-tty").toString());
            equal(0, missingDevice.code, "dry-run must not open a missing device");
            equal("", missingDevice.err, "dry-run missing device stderr");

            PrintStream quietErr = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            ReplayRunner.ParsedLog parsed = ReplayRunner.parseLines(
                    Files.readAllLines(logFile, StandardCharsets.UTF_8), quietErr);
            ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
            PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
            ReplayRunner.Result result = ReplayRunner.replay(
                    ReplayRunner.select(parsed, null, null), parsed.skipped(), null,
                    0, false, true, out, err);
            equal(2L, result.matched(), "dry-run matched");
            equal(0L, result.sent(), "dry-run sent");
            equal(0L, result.failed(), "dry-run failed");
            check(result.clean(), "dry-run result is clean");
            equal("", errBytes.toString(StandardCharsets.UTF_8), "runner dry-run stderr");
            String runnerText = outBytes.toString(StandardCharsets.UTF_8);
            check(runnerText.contains("Line 1: would send 13 41 01"),
                    "runner dry-run prints entry 1: " + runnerText);
            check(runnerText.contains("Summary: matched=2, sent=0, skipped=0, failed=0"),
                    "runner dry-run summary: " + runnerText);

            Result realMissing = runCli("replay", "--log", logFile.toString(),
                    "--port", dir.resolve("missing-tty").toString());
            equal(1, realMissing.code, "non-dry-run missing device exit code");
            check(realMissing.err.contains("cannot open serial device"),
                    "non-dry-run missing device error: " + realMissing.err);
        } catch (IOException e) {
            throw new AssertionError("replay dry-run temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testReplayDelay() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-replay-delay-");
            Path logFile = dir.resolve("commands.jsonl");
            Files.writeString(logFile,
                    replayEntry(null, "134101") + "\n"
                            + replayEntry(null, "134904") + "\n"
                            + replayEntry(null, "134908") + "\n",
                    StandardCharsets.UTF_8);
            PrintStream quietErr = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            ReplayRunner.ParsedLog parsed = ReplayRunner.parseLines(
                    Files.readAllLines(logFile, StandardCharsets.UTF_8), quietErr);
            ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
            ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
            PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
            RecordingLink link = new RecordingLink();
            ReplayRunner.Result result;
            long start = System.nanoTime();
            try {
                RobotSession session = new RobotSession(link);
                result = ReplayRunner.replay(ReplayRunner.select(parsed, null, null),
                        parsed.skipped(), session, 60L, false, false, out, err);
            } finally {
                link.close();
            }
            long elapsedMillis = (System.nanoTime() - start) / 1_000_000L;
            equal(3L, result.sent(), "delay sent");
            equal(0L, result.failed(), "delay failed");
            check(elapsedMillis >= 90L,
                    "two 60 ms pauses should take at least 90 ms, took " + elapsedMillis + " ms");
            equal(3, link.frames().size(), "delay sends all frames");
            equal("", errBytes.toString(StandardCharsets.UTF_8), "delay stderr");
        } catch (IOException e) {
            throw new AssertionError("replay delay temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testReplayCliErrors() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-replay-errors-");
            Path logFile = dir.resolve("commands.jsonl");
            Files.writeString(logFile,
                    replayEntry(null, "134101") + "\n"
                            + replayEntry(null, "134904") + "\n",
                    StandardCharsets.UTF_8);
            String logPath = logFile.toString();

            Result noArgs = runCli("replay");
            equal(2, noArgs.code, "replay without --log exit code");
            equal("", noArgs.out, "replay without --log stdout");
            check(noArgs.err.contains("replay needs --log"),
                    "replay without --log message: " + noArgs.err);
            check(noArgs.err.contains("Usage:"), "replay without --log shows usage");

            Result dryNoLog = runCli("replay", "--dry-run");
            equal(2, dryNoLog.code, "replay dry-run without --log exit code");
            check(dryNoLog.err.contains("replay needs --log"),
                    "replay dry-run without --log message: " + dryNoLog.err);

            Result missingFile = runCli("replay", "--log", dir.resolve("missing.jsonl").toString());
            equal(1, missingFile.code, "missing log file exit code");
            equal("", missingFile.out, "missing log file stdout");
            check(missingFile.err.contains("cannot read log file"),
                    "missing log file message: " + missingFile.err);
            check(missingFile.err.contains("missing.jsonl"),
                    "missing log file message names the path: " + missingFile.err);

            Result missingLogValue = runCli("replay", "--log");
            equal(2, missingLogValue.code, "missing --log value exit code");
            check(missingLogValue.err.contains("--log needs a file path"),
                    "missing --log value message: " + missingLogValue.err);

            Result duplicateLog = runCli("replay", "--log", logPath, "--log", logPath);
            equal(2, duplicateLog.code, "duplicate --log exit code");
            check(duplicateLog.err.contains("--log given more than once"),
                    "duplicate --log message: " + duplicateLog.err);

            Result missingPortValue = runCli("replay", "--log", logPath, "--port");
            equal(2, missingPortValue.code, "missing --port value exit code");
            check(missingPortValue.err.contains("--port needs a device path"),
                    "missing --port value message: " + missingPortValue.err);

            Result missingFromValue = runCli("replay", "--log", logPath, "--from");
            equal(2, missingFromValue.code, "missing --from value exit code");
            check(missingFromValue.err.contains("--from needs a positive integer"),
                    "missing --from value message: " + missingFromValue.err);

            Result missingToValue = runCli("replay", "--log", logPath, "--to");
            equal(2, missingToValue.code, "missing --to value exit code");
            check(missingToValue.err.contains("--to needs a positive integer"),
                    "missing --to value message: " + missingToValue.err);

            Result missingDelayValue = runCli("replay", "--log", logPath, "--delay-ms");
            equal(2, missingDelayValue.code, "missing --delay-ms value exit code");
            check(missingDelayValue.err.contains("--delay-ms needs an integer from 0 to 5000"),
                    "missing --delay-ms value message: " + missingDelayValue.err);

            Result duplicateFrom = runCli("replay", "--log", logPath,
                    "--from", "1", "--from", "2");
            equal(2, duplicateFrom.code, "duplicate --from exit code");
            check(duplicateFrom.err.contains("--from given more than once"),
                    "duplicate --from message: " + duplicateFrom.err);

            String[][] badOptions = {
                    {"--from", "0"},
                    {"--from", "abc"},
                    {"--to", "0"},
                    {"--to", "abc"},
                    {"--delay-ms", "-1"},
                    {"--delay-ms", "5001"},
                    {"--delay-ms", "abc"},
                    {"--bogus"},
                    {"extra"}
            };
            for (String[] extra : badOptions) {
                List<String> argList = new ArrayList<>();
                argList.add("replay");
                argList.add("--log");
                argList.add(logPath);
                argList.addAll(Arrays.asList(extra));
                Result rejected = runCli(argList.toArray(new String[0]));
                String what = "replay " + String.join(" ", extra);
                equal(2, rejected.code, what + " exit code");
                equal("", rejected.out, what + " stdout");
                check(rejected.err.startsWith("Error:"), what + " stderr: " + rejected.err);
            }

            Result badDelayRange = runCli("replay", "--log", logPath, "--delay-ms", "5001");
            check(badDelayRange.err.contains("between 0 and 5000"),
                    "delay range message: " + badDelayRange.err);
            Result zeroFrom = runCli("replay", "--log", logPath, "--from", "0");
            check(zeroFrom.err.contains("must be 1 or more"),
                    "zero --from message: " + zeroFrom.err);

            Result fromOutOfRange = runCli("replay", "--log", logPath, "--from", "5");
            equal(1, fromOutOfRange.code, "out-of-range --from exit code");
            equal("", fromOutOfRange.out, "out-of-range --from stdout");
            check(fromOutOfRange.err.contains("out of range"),
                    "out-of-range --from message: " + fromOutOfRange.err);
            check(fromOutOfRange.err.contains("2 matching entries"),
                    "out-of-range --from names entry count: " + fromOutOfRange.err);

            Result toOutOfRange = runCli("replay", "--log", logPath, "--to", "5");
            equal(1, toOutOfRange.code, "out-of-range --to exit code");
            equal("", toOutOfRange.out, "out-of-range --to stdout");
            check(toOutOfRange.err.contains("out of range"),
                    "out-of-range --to message: " + toOutOfRange.err);

            Result reversed = runCli("replay", "--log", logPath, "--from", "2", "--to", "1");
            equal(1, reversed.code, "reversed range exit code");
            equal("", reversed.out, "reversed range stdout");
            check(reversed.err.contains("after --to"),
                    "reversed range message: " + reversed.err);

            Result unknownMode = runCli("other", "x");
            check(unknownMode.err.contains("replay"),
                    "unknown mode message names replay: " + unknownMode.err);
        } catch (IOException e) {
            throw new AssertionError("replay CLI errors temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static String replayEntry(String command, String bytes) {
        return "{\"timestamp\":\"2026-12-28T12:00:00.000Z\""
                + (command == null ? "" : ",\"command\":\"" + command + "\"")
                + ",\"bytes\":\"" + bytes + "\",\"reply\":\"15\"}";
    }

    private static HttpBridge startBridge(SimulatedLink simulator, PrintStream log) {
        return startBridge((Link) simulator, log, null);
    }

    private static HttpBridge startBridge(Link link, PrintStream log, CommandLog commandLog) {
        return startBridge(link, log, commandLog, null);
    }

    private static HttpBridge startBridge(Link link, PrintStream log, CommandLog commandLog, String token) {
        try {
            HttpBridge bridge = new HttpBridge(link, HttpBridge.MODE_SIMULATOR, 0, log, commandLog, token);
            bridge.start();
            return bridge;
        } catch (IOException e) {
            throw new AssertionError("cannot start HTTP bridge: " + e, e);
        }
    }

    private static HttpBridge startWatchdogBridge(Link link, PrintStream log, Path scriptsDir,
                                                  String token, long watchdogMillis) {
        try {
            HttpBridge bridge = new HttpBridge(link, HttpBridge.MODE_SIMULATOR, 0, log,
                    scriptsDir, null, token, log, InetAddress.getByName("127.0.0.1"),
                    StreamLink.DEFAULT_TIMEOUT_MILLIS, null, watchdogMillis);
            bridge.start();
            return bridge;
        } catch (IOException e) {
            throw new AssertionError("cannot start watchdog HTTP bridge: " + e, e);
        }
    }

    private static int waitForPort(ByteArrayOutputStream outBytes, Thread thread) {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10L);
        String prefix = "Listening on http://127.0.0.1:";
        while (System.nanoTime() < deadline) {
            String text = outBytes.toString(StandardCharsets.UTF_8);
            int at = text.indexOf(prefix);
            if (at >= 0) {
                int start = at + prefix.length();
                int end = start;
                while (end < text.length() && Character.isDigit(text.charAt(end))) {
                    end++;
                }
                if (end > start) {
                    return Integer.parseInt(text.substring(start, end));
                }
            }
            if (!thread.isAlive()) {
                break;
            }
            try {
                Thread.sleep(20L);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        return -1;
    }

    private static ServeThread startServeThread(String... extraArgs) {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
        List<String> args = new ArrayList<>();
        args.add("serve");
        args.add("--port");
        args.add("0");
        args.addAll(Arrays.asList(extraArgs));
        int[] code = {Integer.MIN_VALUE};
        Thread thread = new Thread(() -> {
            code[0] = Main.run(args.toArray(new String[0]), out, err);
        }, "idroid-serve-cli-test");
        thread.setDaemon(true);
        thread.start();
        int port = waitForPort(outBytes, thread);
        if (port < 0) {
            thread.interrupt();
            joinQuietly(thread, 5000L);
            throw new AssertionError("serve CLI did not start on an ephemeral port; out="
                    + outBytes.toString(StandardCharsets.UTF_8)
                    + " err=" + errBytes.toString(StandardCharsets.UTF_8));
        }
        return new ServeThread(thread, outBytes, errBytes, port, code);
    }

    private static void joinQuietly(Thread thread, long millis) {
        try {
            thread.join(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private static String synchronizedText(StringBuilder builder) {
        synchronized (builder) {
            return builder.toString();
        }
    }

    private static ServeProcess startServeProcess(String envToken, String... extraArgs) {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add("idroid.control.Main");
        command.add("serve");
        command.add("--port");
        command.add("0");
        command.addAll(Arrays.asList(extraArgs));
        ProcessBuilder builder = new ProcessBuilder(command);
        if (envToken == null) {
            builder.environment().remove("IDROID_TOKEN");
        } else {
            builder.environment().put("IDROID_TOKEN", envToken);
        }
        builder.redirectErrorStream(true);
        Process process;
        try {
            process = builder.start();
        } catch (IOException e) {
            throw new AssertionError("cannot start serve process: " + e, e);
        }
        StringBuilder outputBuffer = new StringBuilder();
        BlockingQueue<String> lines = new LinkedBlockingQueue<>();
        Thread reader = new Thread(() -> {
            try (BufferedReader in = new BufferedReader(
                    new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = in.readLine()) != null) {
                    synchronized (outputBuffer) {
                        outputBuffer.append(line).append('\n');
                    }
                    lines.add(line);
                }
            } catch (IOException ignored) {
                // The process was stopped during cleanup.
            }
        }, "idroid-serve-process-reader");
        reader.setDaemon(true);
        reader.start();
        int port = -1;
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(15L);
        String prefix = "Listening on http://127.0.0.1:";
        try {
            while (System.nanoTime() < deadline) {
                String line = lines.poll(250L, TimeUnit.MILLISECONDS);
                if (line == null) {
                    if (!process.isAlive()) {
                        break;
                    }
                    continue;
                }
                if (line.startsWith(prefix)) {
                    String rest = line.substring(prefix.length());
                    int end = 0;
                    while (end < rest.length() && Character.isDigit(rest.charAt(end))) {
                        end++;
                    }
                    if (end > 0) {
                        port = Integer.parseInt(rest.substring(0, end));
                        break;
                    }
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        if (port < 0) {
            process.destroyForcibly();
            throw new AssertionError("serve process did not start; output=" + synchronizedText(outputBuffer));
        }
        return new ServeProcess(process, outputBuffer, port);
    }

    private static String jsonField(String line, String field) {
        String key = "\"" + field + "\":";
        int start = line.indexOf(key);
        if (start < 0) {
            return null;
        }
        int pos = start + key.length();
        if (pos >= line.length() || line.charAt(pos) != '"') {
            return null;
        }
        pos++;
        StringBuilder sb = new StringBuilder();
        while (pos < line.length()) {
            char c = line.charAt(pos++);
            if (c == '"') {
                return sb.toString();
            }
            if (c == '\\' && pos < line.length()) {
                char escape = line.charAt(pos++);
                switch (escape) {
                    case 'n':
                        sb.append('\n');
                        break;
                    case 'r':
                        sb.append('\r');
                        break;
                    case 't':
                        sb.append('\t');
                        break;
                    case 'b':
                        sb.append('\b');
                        break;
                    case 'f':
                        sb.append('\f');
                        break;
                    case 'u':
                        if (pos + 4 <= line.length()) {
                            sb.append((char) Integer.parseInt(line.substring(pos, pos + 4), 16));
                            pos += 4;
                        }
                        break;
                    default:
                        sb.append(escape);
                        break;
                }
            } else {
                sb.append(c);
            }
        }
        return null;
    }

    private static int countOccurrences(String text, String needle) {
        int count = 0;
        int from = 0;
        while (true) {
            int at = text.indexOf(needle, from);
            if (at < 0) {
                return count;
            }
            count++;
            from = at + needle.length();
        }
    }

    private static void deleteTree(Path root) {
        if (root == null) {
            return;
        }
        try (Stream<Path> paths = Files.walk(root)) {
            paths.sorted(java.util.Comparator.reverseOrder()).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                    // Best-effort cleanup of temporary test files.
                }
            });
        } catch (IOException ignored) {
            // Best-effort cleanup of temporary test files.
        }
    }

    private static HttpResult httpRequest(int port, String method, String path, String body) {
        return httpRequest(port, method, path, body, null);
    }

    private static HttpResult httpRequest(int port, String method, String path, String body, String token) {
        HttpURLConnection connection = null;
        try {
            connection = (HttpURLConnection) URI.create("http://127.0.0.1:" + port + path).toURL().openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(3000);
            connection.setReadTimeout(5000);
            connection.setInstanceFollowRedirects(false);
            if (token != null) {
                connection.setRequestProperty("X-Auth-Token", token);
            }
            if (body != null) {
                connection.setDoOutput(true);
                connection.setRequestProperty("Content-Type", "application/json");
                try (OutputStream out = connection.getOutputStream()) {
                    out.write(body.getBytes(StandardCharsets.UTF_8));
                }
            }
            int status = connection.getResponseCode();
            String contentType = connection.getContentType();
            InputStream in = status >= 400 ? connection.getErrorStream() : connection.getInputStream();
            String response = "";
            if (in != null) {
                try (InputStream stream = in) {
                    response = new String(stream.readAllBytes(), StandardCharsets.UTF_8);
                }
            }
            return new HttpResult(status, contentType, response);
        } catch (IOException e) {
            throw new AssertionError("HTTP request failed: " + method + " " + path + ": " + e, e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    private static boolean canConnect(int port) {
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("127.0.0.1", port), 300);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static ScriptOutcome runScriptLines(List<String> lines, RobotSession session, boolean keepGoing) {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
        ScriptRunner.Result result = ScriptRunner.runLines(lines, session, keepGoing, out, err);
        out.flush();
        err.flush();
        return new ScriptOutcome(result, outBytes.toString(StandardCharsets.UTF_8),
                errBytes.toString(StandardCharsets.UTF_8));
    }

    private static ScriptOutcome runScriptLinesWithStop(List<String> lines, RobotSession session,
                                                        boolean keepGoing, long delayMillis,
                                                        ScriptRunner.StopFlag stopFlag) {
        ByteArrayOutputStream outBytes = new ByteArrayOutputStream();
        ByteArrayOutputStream errBytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(outBytes, true, StandardCharsets.UTF_8);
        PrintStream err = new PrintStream(errBytes, true, StandardCharsets.UTF_8);
        ScriptRunner.Result result = ScriptRunner.runLines(
                lines, session, keepGoing, out, err, delayMillis, stopFlag);
        out.flush();
        err.flush();
        return new ScriptOutcome(result, outBytes.toString(StandardCharsets.UTF_8),
                errBytes.toString(StandardCharsets.UTF_8));
    }

    private static byte[] exchange(Link link, byte[] frame) {
        try {
            return link.exchange(frame);
        } catch (IOException e) {
            throw new AssertionError("unexpected IOException: " + e, e);
        }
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

    private static Doctor.Environment doctorEnvironment(String devicePath, List<String> candidates,
                                                       String javaVersion, String osName, String osArchitecture,
                                                       String tokenValue, boolean jarExists, boolean portFree) {
        return new Doctor.Environment(devicePath, candidates, javaVersion, osName, osArchitecture,
                tokenValue, jarExists, () -> portFree);
    }

    private static String doctorOutput(Doctor.Report report) {
        StringBuilder out = new StringBuilder();
        for (Doctor.Result result : report.results()) {
            out.append(result.line()).append('\n');
        }
        out.append(report.summary()).append('\n');
        return out.toString();
    }

    private static void checkValidJson(String text, String what) {
        int[] pos = {0};
        parseJsonValue(text, pos, what);
        skipJsonWhitespace(text, pos);
        check(pos[0] == text.length(), what + " has trailing characters at " + pos[0] + ": " + text);
    }

    private static void skipJsonWhitespace(String text, int[] pos) {
        while (pos[0] < text.length()) {
            char c = text.charAt(pos[0]);
            if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                pos[0]++;
            } else {
                break;
            }
        }
    }

    private static void parseJsonValue(String text, int[] pos, String what) {
        skipJsonWhitespace(text, pos);
        check(pos[0] < text.length(), what + " unexpected end of JSON");
        char c = text.charAt(pos[0]);
        if (c == '{') {
            pos[0]++;
            skipJsonWhitespace(text, pos);
            if (pos[0] < text.length() && text.charAt(pos[0]) == '}') {
                pos[0]++;
                return;
            }
            while (true) {
                skipJsonWhitespace(text, pos);
                parseJsonString(text, pos, what);
                skipJsonWhitespace(text, pos);
                check(pos[0] < text.length() && text.charAt(pos[0]) == ':',
                        what + " expected ':' in JSON object");
                pos[0]++;
                parseJsonValue(text, pos, what);
                skipJsonWhitespace(text, pos);
                check(pos[0] < text.length(), what + " unterminated JSON object");
                char next = text.charAt(pos[0]++);
                if (next == '}') {
                    return;
                }
                check(next == ',', what + " expected ',' or '}' in JSON object at " + (pos[0] - 1));
            }
        } else if (c == '[') {
            pos[0]++;
            skipJsonWhitespace(text, pos);
            if (pos[0] < text.length() && text.charAt(pos[0]) == ']') {
                pos[0]++;
                return;
            }
            while (true) {
                parseJsonValue(text, pos, what);
                skipJsonWhitespace(text, pos);
                check(pos[0] < text.length(), what + " unterminated JSON array");
                char next = text.charAt(pos[0]++);
                if (next == ']') {
                    return;
                }
                check(next == ',', what + " expected ',' or ']' in JSON array at " + (pos[0] - 1));
            }
        } else if (c == '"') {
            parseJsonString(text, pos, what);
        } else if (c == '-' || (c >= '0' && c <= '9')) {
            int start = pos[0];
            if (text.charAt(pos[0]) == '-') {
                pos[0]++;
            }
            check(pos[0] < text.length() && Character.isDigit(text.charAt(pos[0])),
                    what + " bad JSON number at " + start);
            if (text.charAt(pos[0]) == '0') {
                pos[0]++;
            } else {
                while (pos[0] < text.length() && Character.isDigit(text.charAt(pos[0]))) {
                    pos[0]++;
                }
            }
            if (pos[0] < text.length() && text.charAt(pos[0]) == '.') {
                pos[0]++;
                check(pos[0] < text.length() && Character.isDigit(text.charAt(pos[0])),
                        what + " bad JSON fraction");
                while (pos[0] < text.length() && Character.isDigit(text.charAt(pos[0]))) {
                    pos[0]++;
                }
            }
            if (pos[0] < text.length() && (text.charAt(pos[0]) == 'e' || text.charAt(pos[0]) == 'E')) {
                pos[0]++;
                if (pos[0] < text.length() && (text.charAt(pos[0]) == '+' || text.charAt(pos[0]) == '-')) {
                    pos[0]++;
                }
                check(pos[0] < text.length() && Character.isDigit(text.charAt(pos[0])),
                        what + " bad JSON exponent");
                while (pos[0] < text.length() && Character.isDigit(text.charAt(pos[0]))) {
                    pos[0]++;
                }
            }
        } else if (text.startsWith("true", pos[0])) {
            pos[0] += 4;
        } else if (text.startsWith("false", pos[0])) {
            pos[0] += 5;
        } else if (text.startsWith("null", pos[0])) {
            pos[0] += 4;
        } else {
            throw new AssertionError(what + " invalid JSON value at " + pos[0] + ": " + text);
        }
    }

    private static void parseJsonString(String text, int[] pos, String what) {
        check(pos[0] < text.length() && text.charAt(pos[0]) == '"',
                what + " expected JSON string at " + pos[0]);
        pos[0]++;
        while (pos[0] < text.length()) {
            char c = text.charAt(pos[0]++);
            if (c == '"') {
                return;
            }
            if (c < 0x20) {
                throw new AssertionError(what + " raw control character in JSON string at " + (pos[0] - 1));
            }
            if (c == '\\') {
                check(pos[0] < text.length(), what + " unterminated JSON escape");
                char e = text.charAt(pos[0]++);
                if (e == '"' || e == '\\' || e == '/' || e == 'b' || e == 'f' || e == 'n'
                        || e == 'r' || e == 't') {
                    continue;
                }
                if (e == 'u') {
                    for (int i = 0; i < 4; i++) {
                        check(pos[0] < text.length(), what + " short JSON unicode escape");
                        char h = text.charAt(pos[0]++);
                        boolean hex = (h >= '0' && h <= '9') || (h >= 'a' && h <= 'f')
                                || (h >= 'A' && h <= 'F');
                        check(hex, what + " bad JSON unicode escape digit: " + h);
                    }
                    continue;
                }
                throw new AssertionError(what + " bad JSON escape: " + e);
            }
        }
        throw new AssertionError(what + " unterminated JSON string");
    }

    private static void checkOneLineJson(String output, String what) {
        check(output.endsWith("\n"), what + " must end with one newline: " + output);
        check(output.indexOf('\n') == output.length() - 1, what + " must be one line: " + output);
        check(!output.contains("\r"), what + " must not contain CR: " + output);
        String json = output.substring(0, output.length() - 1);
        check(json.startsWith("{") && json.endsWith("}"), what + " must be one JSON object: " + json);
        checkValidJson(json, what);
    }

    private static void testDoctorCleanEnvironment() {
        Doctor.Report report = Doctor.run(doctorEnvironment(null, List.of("/dev/rfcomm0"),
                "17", "Linux", "amd64", "not-printed-token", true, true));
        equal(6, report.results().size(), "doctor check count");
        equal(0, report.exitCode(), "clean doctor exit code");
        equal("Doctor: 6 ok, 0 warn, 0 fail", report.summary(), "clean doctor summary");
        equal("OK Java runtime: 17", report.results().get(0).line(), "doctor Java line");
        equal("OK Platform: Linux amd64", report.results().get(1).line(), "doctor platform line");
        equal("OK device path found: /dev/rfcomm0", report.results().get(2).line(), "doctor device line");
        equal("OK bridge port: 127.0.0.1:8080 is free", report.results().get(3).line(), "doctor port line");
        equal("OK token set", report.results().get(4).line(), "doctor token line");
        equal("OK build artifact: control/pc/build/idroid-control.jar exists",
                report.results().get(5).line(), "doctor jar line");
        for (Doctor.Result result : report.results()) {
            check(result.line().startsWith("OK "), "clean doctor result must be OK: " + result.line());
        }
    }

    private static void testDoctorMissingDevicePath() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-doctor-missing-");
            Path missing = dir.resolve("rfcomm-missing");
            Doctor.Report report = Doctor.run(doctorEnvironment(missing.toString(), List.of(),
                    "17", "Linux", "amd64", null, true, true));
            equal(1, report.exitCode(), "missing device exit code");
            Doctor.Result device = report.results().get(2);
            equal(Doctor.Status.FAIL, device.status(), "missing device status");
            check(device.line().contains("device path"), "missing device names device path: " + device.line());
            check(device.line().contains("does not exist"), "missing device names existence: " + device.line());
            check(device.line().contains(missing.toString()), "missing device names the path: " + device.line());
        } catch (IOException e) {
            throw new AssertionError("doctor missing path temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testDoctorUnreadableDevicePath() {
        Path dir = null;
        Path file = null;
        Set<PosixFilePermission> original = null;
        try {
            dir = Files.createTempDirectory("idroid-doctor-unreadable-");
            file = dir.resolve("rfcomm0");
            Files.writeString(file, "", StandardCharsets.UTF_8);
            original = Files.getPosixFilePermissions(file);
            Files.setPosixFilePermissions(file, Set.of());
            check(!Files.isReadable(file), "test needs a non-root user to make the path unreadable");
            Doctor.Report report = Doctor.run(doctorEnvironment(file.toString(), List.of(),
                    "17", "Linux", "amd64", null, true, true));
            equal(1, report.exitCode(), "unreadable device exit code");
            Doctor.Result device = report.results().get(2);
            equal(Doctor.Status.FAIL, device.status(), "unreadable device status");
            check(device.line().contains("not readable"), "unreadable device names readability: " + device.line());
            check(device.line().contains(file.toString()), "unreadable device names the path: " + device.line());
        } catch (IOException e) {
            throw new AssertionError("doctor unreadable path temp I/O failed: " + e, e);
        } finally {
            if (file != null && original != null) {
                try {
                    Files.setPosixFilePermissions(file, original);
                } catch (IOException ignored) {
                    // Best-effort restore before cleanup.
                }
            }
            deleteTree(dir);
        }
    }

    private static void testDoctorDirectoryDevicePath() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-doctor-directory-");
            Doctor.Report report = Doctor.run(doctorEnvironment(dir.toString(), List.of(),
                    "17", "Linux", "amd64", null, true, true));
            equal(1, report.exitCode(), "directory device exit code");
            Doctor.Result device = report.results().get(2);
            equal(Doctor.Status.FAIL, device.status(), "directory device status");
            check(device.line().contains("is a directory"), "directory device names directory: " + device.line());
            check(device.line().contains(dir.toString()), "directory device names the path: " + device.line());
        } catch (IOException e) {
            throw new AssertionError("doctor directory path temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testDoctorUnwritableDevicePath() {
        Path dir = null;
        Path file = null;
        Set<PosixFilePermission> original = null;
        try {
            dir = Files.createTempDirectory("idroid-doctor-unwritable-");
            file = dir.resolve("rfcomm0");
            Files.writeString(file, "", StandardCharsets.UTF_8);
            original = Files.getPosixFilePermissions(file);
            Files.setPosixFilePermissions(file, Set.of(PosixFilePermission.OWNER_READ));
            check(Files.isReadable(file), "read-only device path must remain readable");
            check(!Files.isWritable(file), "test needs a non-root user to make the path unwritable");
            Doctor.Report report = Doctor.run(doctorEnvironment(file.toString(), List.of(),
                    "17", "Linux", "amd64", null, true, true));
            equal(1, report.exitCode(), "unwritable device exit code");
            Doctor.Result device = report.results().get(2);
            equal(Doctor.Status.FAIL, device.status(), "unwritable device status");
            check(device.line().contains("not writable"), "unwritable device names writability: " + device.line());
            check(device.line().contains(file.toString()), "unwritable device names the path: " + device.line());
        } catch (IOException e) {
            throw new AssertionError("doctor unwritable path temp I/O failed: " + e, e);
        } finally {
            if (file != null && original != null) {
                try {
                    Files.setPosixFilePermissions(file, original);
                } catch (IOException ignored) {
                    // Best-effort restore before cleanup.
                }
            }
            deleteTree(dir);
        }
    }

    private static void testDoctorNoCandidates() {
        Doctor.Report report = Doctor.run(doctorEnvironment(null, List.of(),
                "17", "Linux", "amd64", "not-printed-token", true, true));
        equal(0, report.exitCode(), "no candidates exit code");
        equal("WARN no device path found; bind the RFCOMM channel first or pass --port",
                report.results().get(2).line(), "no candidates warning line");
        equal("Doctor: 5 ok, 1 warn, 0 fail", report.summary(), "no candidates summary");
    }

    private static void testDoctorTokenNotPrinted() {
        String secret = "s3cr3t-IDROID-token-value-42";
        Doctor.Report report = Doctor.run(doctorEnvironment(null, List.of("/dev/rfcomm0"),
                "17", "Linux", "amd64", secret, true, true));
        String output = doctorOutput(report);
        check(output.contains("OK token set"), "token set line present: " + output);
        check(!output.contains(secret), "doctor output must not contain the token value: " + output);
        check(!output.contains("s3cr3t"), "doctor output must not contain any part of the token value: " + output);
        check(!output.contains("token-value-42"), "doctor output must not contain any part of the token value: " + output);
    }

    private static void testDoctorOccupiedPort() {
        Doctor.Report report = Doctor.run(doctorEnvironment(null, List.of("/dev/rfcomm0"),
                "17", "Linux", "amd64", "not-printed-token", true, false));
        equal(0, report.exitCode(), "occupied port exit code");
        equal("WARN bridge port: 127.0.0.1:8080 is already bound (another program holds it)",
                report.results().get(3).line(), "occupied port warning line");
        equal("Doctor: 5 ok, 1 warn, 0 fail", report.summary(), "occupied port summary");
    }

    private static void testDoctorSummaryCounts() {
        Doctor.Report report = Doctor.run(doctorEnvironment(null, List.of(),
                "11", "Linux", "amd64", null, false, false));
        String[] expected = {
                "FAIL Java runtime: 11 is below 17",
                "OK Platform: Linux amd64",
                "WARN no device path found; bind the RFCOMM channel first or pass --port",
                "WARN bridge port: 127.0.0.1:8080 is already bound (another program holds it)",
                "WARN token unset",
                "WARN build artifact: control/pc/build/idroid-control.jar not found; run bash tools/build_control.sh"
        };
        equal(expected.length, report.results().size(), "doctor summary check count");
        int ok = 0;
        int warn = 0;
        int fail = 0;
        for (int i = 0; i < expected.length; i++) {
            Doctor.Result result = report.results().get(i);
            equal(expected[i], result.line(), "doctor ordered line " + i);
            if (result.status() == Doctor.Status.OK) {
                ok++;
            } else if (result.status() == Doctor.Status.WARN) {
                warn++;
            } else if (result.status() == Doctor.Status.FAIL) {
                fail++;
            }
        }
        equal(ok, report.okCount(), "doctor ok count");
        equal(warn, report.warnCount(), "doctor warn count");
        equal(fail, report.failCount(), "doctor fail count");
        equal("Doctor: " + ok + " ok, " + warn + " warn, " + fail + " fail",
                report.summary(), "doctor summary line");
        equal(1, report.exitCode(), "doctor mixed exit code");
    }

    private static void testCliDoctorMissingDevicePath() {
        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-doctor-cli-");
            Path missing = dir.resolve("rfcomm-missing");
            Result result = runCli("doctor", "--port", missing.toString());
            equal(1, result.code, "CLI doctor missing path exit code");
            equal("", result.err, "CLI doctor missing path stderr");
            String[] lines = result.out.split("\\R");
            equal(7, lines.length, "CLI doctor output line count");
            for (int i = 0; i < 6; i++) {
                check(lines[i].startsWith("OK ") || lines[i].startsWith("WARN ")
                        || lines[i].startsWith("FAIL "), "CLI doctor result prefix: " + lines[i]);
            }
            check(lines[2].startsWith("FAIL device path: "), "CLI doctor FAIL device line: " + lines[2]);
            check(lines[2].contains(missing.toString()), "CLI doctor names missing path: " + lines[2]);
            check(lines[2].contains("does not exist"), "CLI doctor names existence: " + lines[2]);
            check(lines[6].startsWith("Doctor: "), "CLI doctor summary line last: " + lines[6]);
        } catch (IOException e) {
            throw new AssertionError("CLI doctor temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testCliDoctorUsageErrors() {
        Result bogus = runCli("doctor", "--bogus");
        equal(2, bogus.code, "doctor --bogus exit code");
        equal("", bogus.out, "doctor --bogus stdout");
        check(bogus.err.contains("Usage:"), "doctor --bogus prints usage: " + bogus.err);
        check(bogus.err.contains("doctor [--port <device>]"), "doctor usage names doctor mode: " + bogus.err);

        Result missingValue = runCli("doctor", "--port");
        equal(2, missingValue.code, "doctor --port without value exit code");
        equal("", missingValue.out, "doctor --port without value stdout");
        check(missingValue.err.contains("--port needs a device path"),
                "doctor missing port value names option: " + missingValue.err);
        check(missingValue.err.contains("Usage:"), "doctor missing port value prints usage: " + missingValue.err);

        Result emptyValue = runCli("doctor", "--port", "");
        equal(2, emptyValue.code, "doctor empty --port exit code");
        equal("", emptyValue.out, "doctor empty --port stdout");
        check(emptyValue.err.contains("Usage:"), "doctor empty --port prints usage: " + emptyValue.err);

        Result duplicate = runCli("doctor", "--port", "/dev/rfcomm0", "--port", "/dev/rfcomm1");
        equal(2, duplicate.code, "doctor repeated --port exit code");
        equal("", duplicate.out, "doctor repeated --port stdout");
        check(duplicate.err.contains("given more than once"),
                "doctor repeated --port names duplicate: " + duplicate.err);

        Result positional = runCli("doctor", "extra");
        equal(2, positional.code, "doctor positional argument exit code");
        equal("", positional.out, "doctor positional argument stdout");
        check(positional.err.contains("Usage:"), "doctor positional argument prints usage: " + positional.err);
    }

    private static void testDoctorJsonCleanReport() {
        Doctor.Report report = Doctor.run(doctorEnvironment(null, List.of("/dev/rfcomm0"),
                "17", "Linux", "amd64", "not-printed-token", true, true));
        String expected = "{\"exitCode\":0,\"ok\":6,\"warn\":0,\"fail\":0,\"checks\":["
                + "{\"name\":\"java\",\"status\":\"OK\",\"detail\":\"Java runtime: 17\"},"
                + "{\"name\":\"platform\",\"status\":\"OK\",\"detail\":\"Platform: Linux amd64\"},"
                + "{\"name\":\"device\",\"status\":\"OK\",\"detail\":\"device path found: /dev/rfcomm0\"},"
                + "{\"name\":\"bridge_port\",\"status\":\"OK\",\"detail\":\"bridge port: 127.0.0.1:8080 is free\"},"
                + "{\"name\":\"token\",\"status\":\"OK\",\"detail\":\"token set\"},"
                + "{\"name\":\"jar\",\"status\":\"OK\",\"detail\":\"build artifact: control/pc/build/idroid-control.jar exists\"}"
                + "]}";
        String json = Doctor.toJson(report);
        equal(expected, json, "clean doctor JSON");
        equal(6, report.okCount(), "clean report ok count matches JSON");
        equal(0, report.warnCount(), "clean report warn count matches JSON");
        equal(0, report.failCount(), "clean report fail count matches JSON");
        check(!json.contains("\n"), "doctor JSON must be one line");
        checkValidJson(json, "clean doctor JSON");
    }

    private static void testDoctorJsonEscaping() {
        String detail = "bad \"quote\" and \\ slash tab\tend";
        Doctor.Report report = new Doctor.Report(List.of(
                new Doctor.Result("device", Doctor.Status.WARN, detail)));
        String tabEscape = "\\" + "u0009";
        String expected = "{\"exitCode\":0,\"ok\":0,\"warn\":1,\"fail\":0,\"checks\":["
                + "{\"name\":\"device\",\"status\":\"WARN\",\"detail\":\"bad \\\"quote\\\" and \\\\ slash tab"
                + tabEscape + "end\"}]}";
        String json = Doctor.toJson(report);
        equal(expected, json, "escaped doctor JSON");
        checkValidJson(json, "escaped doctor JSON");
    }

    private static void testDoctorJsonTokenNotPrinted() {
        String secret = "s3cr3t-IDROID-token-json-88";
        Doctor.Report report = Doctor.run(doctorEnvironment(null, List.of("/dev/rfcomm0"),
                "17", "Linux", "amd64", secret, true, true));
        String json = Doctor.toJson(report);
        check(json.contains("\"name\":\"token\",\"status\":\"OK\",\"detail\":\"token set\""),
                "doctor JSON must report token set without the value: " + json);
        check(!json.contains(secret), "doctor JSON must not contain the token value: " + json);
        check(!json.contains("s3cr3t"), "doctor JSON must not contain any token part: " + json);
        check(!json.contains("token-json-88"), "doctor JSON must not contain any token part: " + json);
        checkValidJson(json, "doctor token JSON");
    }

    private static void testCliDoctorJson() {
        Result plain = runCli("doctor");
        Result json = runCli("doctor", "--json");
        equal(plain.code, json.code, "doctor --json keeps the plain exit code");
        equal(0, json.code, "doctor --json clean exit code");
        equal("", json.err, "doctor --json stderr");
        checkOneLineJson(json.out, "doctor --json");
        check(json.out.startsWith("{\"exitCode\":0,\"ok\":"), "doctor --json exitCode field: " + json.out);
        check(json.out.contains("\"checks\":["), "doctor --json checks array: " + json.out);
        equal(6, countOccurrences(json.out, "\"name\":\""), "doctor --json six checks");
        check(plain.out.contains("Doctor: "), "plain doctor still prints summary: " + plain.out);
        check(!json.out.contains("Doctor: "), "doctor --json must not print summary");
        for (String line : plain.out.split("\\R")) {
            check(!line.startsWith("{\"exitCode\":"), "plain doctor must not print JSON: " + plain.out);
        }

        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-doctor-json-");
            Path missing = dir.resolve("rfcomm-missing");
            Result missingPlain = runCli("doctor", "--port", missing.toString());
            Result missingJson = runCli("doctor", "--json", "--port", missing.toString());
            Result missingJsonAfter = runCli("doctor", "--port", missing.toString(), "--json");
            equal(1, missingPlain.code, "plain missing path exit code");
            equal(1, missingJson.code, "doctor --json missing path exit code");
            equal(missingPlain.code, missingJson.code, "doctor --json keeps missing path exit code");
            equal(1, missingJsonAfter.code, "doctor --port ... --json exit code");
            equal("", missingJson.err, "doctor --json missing path stderr");
            checkOneLineJson(missingJson.out, "doctor --json missing path");
            check(missingJson.out.startsWith("{\"exitCode\":1,"),
                    "doctor --json missing path exitCode: " + missingJson.out);
            check(missingJson.out.contains("\"name\":\"device\",\"status\":\"FAIL\""),
                    "doctor --json missing path device FAIL: " + missingJson.out);
            check(missingJson.out.contains(missing.toString()), "doctor --json names missing path: " + missingJson.out);
            checkOneLineJson(missingJsonAfter.out, "doctor --port missing --json");
            equal(missingJson.out, missingJsonAfter.out, "doctor --json option order must not change output");
        } catch (IOException e) {
            throw new AssertionError("CLI doctor JSON temp I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }

        Result bogusPlain = runCli("doctor", "--bogus");
        Result bogusJson = runCli("doctor", "--json", "--bogus");
        equal(2, bogusPlain.code, "plain bogus exit code");
        equal(2, bogusJson.code, "doctor --json --bogus exit code");
        equal("", bogusJson.out, "doctor --json --bogus stdout must be empty");
        check(bogusJson.err.contains("Usage:"), "doctor --json --bogus prints usage: " + bogusJson.err);
        check(bogusJson.err.contains("doctor [--port <device>] [--json]"),
                "doctor --json usage names doctor mode: " + bogusJson.err);
        Result duplicate = runCli("doctor", "--json", "--json");
        equal(2, duplicate.code, "doctor repeated --json exit code");
        equal("", duplicate.out, "doctor repeated --json stdout");
    }

    private static void testPortProbeState() {
        Doctor.PortProbe free = () -> true;
        Doctor.PortProbe occupied = () -> false;
        equal(Doctor.PortProbe.PortState.FREE, free.state(), "canBind true default state");
        equal(Doctor.PortProbe.PortState.OCCUPIED, occupied.state(), "canBind false default state");
        Doctor.PortProbe self = new Doctor.PortProbe() {
            @Override
            public boolean canBind() {
                return false;
            }

            @Override
            public Doctor.PortProbe.PortState state() {
                return Doctor.PortProbe.PortState.SELF;
            }
        };
        equal(Doctor.PortProbe.PortState.SELF, self.state(), "overridden SELF state");
        Doctor.Report report = Doctor.run(new Doctor.Environment(null, List.of("/dev/rfcomm0"),
                "17", "Linux", "amd64", "not-printed-token", true, self));
        equal(0, report.exitCode(), "SELF probe exit code");
        equal("OK bridge port: held by this server", report.results().get(3).line(), "SELF probe line");
        equal("Doctor: 6 ok, 0 warn, 0 fail", report.summary(), "SELF probe summary");
        Doctor.Report freeReport = Doctor.run(doctorEnvironment(null, List.of("/dev/rfcomm0"),
                "17", "Linux", "amd64", "not-printed-token", true, true));
        equal("OK bridge port: 127.0.0.1:8080 is free", freeReport.results().get(3).line(),
                "default FREE probe line unchanged");
        Doctor.Report occupiedReport = Doctor.run(doctorEnvironment(null, List.of("/dev/rfcomm0"),
                "17", "Linux", "amd64", "not-printed-token", true, false));
        equal("WARN bridge port: 127.0.0.1:8080 is already bound (another program holds it)",
                occupiedReport.results().get(3).line(), "default OCCUPIED probe line unchanged");
    }

    private static void testBridgeDoctorEndpoint() {
        SimulatedLink simulator = new SimulatedLink();
        ByteArrayOutputStream logBytes = new ByteArrayOutputStream();
        PrintStream log = new PrintStream(logBytes, true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            HttpResult doctor = httpRequest(bridge.port(), "GET", "/api/doctor", null);
            equal(200, doctor.status, "bridge doctor status");
            equal("application/json; charset=utf-8", doctor.contentType, "bridge doctor content type");
            check(!doctor.body.contains("\n") && !doctor.body.contains("\r"),
                    "bridge doctor body must be one line");
            checkValidJson(doctor.body, "bridge doctor body");
            check(doctor.body.startsWith("{\"exitCode\":"), "bridge doctor exitCode field: " + doctor.body);
            equal(6, countOccurrences(doctor.body, "\"name\":\""), "bridge doctor six checks");
            check(doctor.body.contains("\"name\":\"bridge_port\",\"status\":\"OK\",\"detail\":\"bridge port: held by this server\""),
                    "bridge doctor SELF port line: " + doctor.body);
            check(doctor.body.contains("\"name\":\"java\","), "bridge doctor java check present");
            check(doctor.body.contains("\"name\":\"platform\","), "bridge doctor platform check present");
            check(doctor.body.contains("\"name\":\"device\","), "bridge doctor device check present");
            check(doctor.body.contains("\"name\":\"token\","), "bridge doctor token check present");
            check(doctor.body.contains("\"name\":\"jar\","), "bridge doctor jar check present");
            check(doctor.body.contains("\"detail\":\"token unset\""),
                    "bridge doctor reports token unset without token: " + doctor.body);
            HttpResult wrongMethod = httpRequest(bridge.port(), "POST", "/api/doctor", "{}");
            equal(400, wrongMethod.status, "bridge doctor wrong method status");
            check(wrongMethod.body.contains("wrong method for /api/doctor"),
                    "bridge doctor wrong method body: " + wrongMethod.body);
        } finally {
            bridge.stop();
            simulator.close();
        }

        String token = "doctor-secret-token-99";
        SimulatedLink tokenSimulator = new SimulatedLink();
        PrintStream tokenLog = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge tokenBridge = startBridge(tokenSimulator, tokenLog, null, token);
        try {
            HttpResult missing = httpRequest(tokenBridge.port(), "GET", "/api/doctor", null);
            equal(401, missing.status, "bridge doctor missing token status");
            equal("{\"error\":\"unauthorized\"}", missing.body, "bridge doctor missing token body");
            HttpResult wrong = httpRequest(tokenBridge.port(), "GET", "/api/doctor", null, "wrong-token");
            equal(401, wrong.status, "bridge doctor wrong token status");
            HttpResult authorized = httpRequest(tokenBridge.port(), "GET", "/api/doctor", null, token);
            equal(200, authorized.status, "bridge doctor authorized status");
            equal("application/json; charset=utf-8", authorized.contentType,
                    "bridge doctor authorized content type");
            checkValidJson(authorized.body, "bridge doctor authorized body");
            equal(6, countOccurrences(authorized.body, "\"name\":\""), "bridge doctor authorized six checks");
            check(authorized.body.contains("\"name\":\"token\",\"status\":\"OK\",\"detail\":\"token set\""),
                    "bridge doctor reports token set: " + authorized.body);
            check(!authorized.body.contains(token), "bridge doctor JSON must not contain token value");
        } finally {
            tokenBridge.stop();
            tokenSimulator.close();
        }

        Path dir = null;
        try {
            dir = Files.createTempDirectory("idroid-doctor-bridge-");
            Path device = dir.resolve("rfcomm-test");
            Files.writeString(device, "", StandardCharsets.UTF_8);
            SimulatedLink pathSimulator = new SimulatedLink();
            PrintStream pathLog = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
            HttpBridge pathBridge = new HttpBridge(pathSimulator, HttpBridge.MODE_SIMULATOR, 0, pathLog,
                    null, null, pathLog, InetAddress.getByName("127.0.0.1"), 2000L, device.toString());
            pathBridge.start();
            try {
                HttpResult explicit = httpRequest(pathBridge.port(), "GET", "/api/doctor", null);
                equal(200, explicit.status, "bridge doctor explicit path status");
                check(explicit.body.contains("\"name\":\"device\",\"status\":\"OK\",\"detail\":\"device path: "
                                + device + " is readable and writable\""),
                        "bridge doctor uses the started device path: " + explicit.body);
            } finally {
                pathBridge.stop();
                pathSimulator.close();
            }
        } catch (IOException e) {
            throw new AssertionError("bridge doctor temp path I/O failed: " + e, e);
        } finally {
            deleteTree(dir);
        }
    }

    private static void testRobotSessionSwapLink() {
        RecordingLink first = new RecordingLink();
        RecordingLink second = new RecordingLink();
        RobotSession session = new RobotSession(first);
        try {
            session.write(CommandCatalog.requireByName("GO_FORWARD").frame());
            equal(1, first.frames().size(), "first link receives the initial write");
            check(!first.isClosed(), "first link starts open");
            session.swapLink(second);
            check(!second.isClosed(), "swapLink keeps the new link open");
            session.write(CommandCatalog.requireByName("STAND_UP").frame());
            equal(1, first.frames().size(), "old link receives no write after the swap");
            equal(1, second.frames().size(), "new link receives the write after the swap");
            equal("13 49 04", Hex.format(second.frames().get(0)), "new link frame bytes");
            session.closeLink();
            check(second.isClosed(), "closeLink closes the current link");
        } finally {
            first.close();
            second.close();
        }
    }

    private static void testBridgeReconnectSimulator() {
        RecordingLink first = new RecordingLink();
        ByteArrayOutputStream logBytes = new ByteArrayOutputStream();
        PrintStream log = new PrintStream(logBytes, true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(first, log, null);
        try {
            int port = bridge.port();
            HttpResult before = httpRequest(port, "POST", "/api/send", "{\"command\":\"GO_FORWARD\"}");
            equal(200, before.status, "send before reconnect status");
            equal(1, first.frames().size(), "old link received the send before reconnect");
            HttpResult reconnect = httpRequest(port, "POST", "/api/reconnect", null);
            equal(200, reconnect.status, "reconnect simulator status");
            equal("application/json", reconnect.contentType, "reconnect simulator content type");
            equal("{\"connected\":true}", reconnect.body, "reconnect simulator body");
            check(first.isClosed(), "reconnect closes the old link");
            HttpResult after = httpRequest(port, "POST", "/api/send", "{\"command\":\"STAND_UP\"}");
            equal(200, after.status, "send after reconnect status");
            equal("{\"sent\":\"13 49 04\",\"reply\":\"21\",\"status\":\"ok\"}", after.body,
                    "send after reconnect body");
            equal(1, first.frames().size(), "old link receives no write after reconnect");
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal(200, health.status, "health after reconnect status");
            check(health.body.contains("\"main\":2"), "health counts both sends after reconnect: " + health.body);
            HttpResult wrongMethod = httpRequest(port, "GET", "/api/reconnect", null);
            equal(400, wrongMethod.status, "reconnect wrong method status");
            check(wrongMethod.body.contains("wrong method for /api/reconnect"),
                    "reconnect wrong method body: " + wrongMethod.body);
            String logs = logBytes.toString(StandardCharsets.UTF_8);
            check(logs.contains("POST /api/reconnect -> 200"), "request log records reconnect: " + logs);
        } finally {
            bridge.stop();
            first.close();
        }
    }

    private static void testBridgeReconnectFailure() {
        Path dir = null;
        StreamLink initial = null;
        HttpBridge bridge = null;
        ByteArrayOutputStream logBytes = new ByteArrayOutputStream();
        PrintStream log = new PrintStream(logBytes, true, StandardCharsets.UTF_8);
        try {
            dir = Files.createTempDirectory("idroid-reconnect-fail-");
            Path device = dir.resolve("rfcomm-gone");
            Files.writeString(device, "", StandardCharsets.UTF_8);
            initial = StreamLink.openSerial(device.toString(), 50L);
            bridge = new HttpBridge(initial, HttpBridge.MODE_SERIAL, 0, log, null, null, log,
                    InetAddress.getByName("127.0.0.1"), 50L, device.toString());
            bridge.start();
            int port = bridge.port();
            Files.delete(device);
            HttpResult failed = httpRequest(port, "POST", "/api/reconnect", null);
            equal(502, failed.status, "reconnect failure status");
            equal("application/json", failed.contentType, "reconnect failure content type");
            check(failed.body.startsWith("{\"connected\":false,\"error\":\""),
                    "reconnect failure body: " + failed.body);
            check(failed.body.contains("rfcomm-gone"),
                    "reconnect failure error names the device path: " + failed.body);
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            equal(200, health.status, "health after failed reconnect status");
            check(health.body.contains("\"mode\":\"serial\""), "health after failed reconnect mode: " + health.body);
            HttpResult commands = httpRequest(port, "GET", "/api/commands", null);
            equal(200, commands.status, "commands after failed reconnect status");
            HttpResult send = httpRequest(port, "POST", "/api/send", "{\"command\":\"GO_FORWARD\"}");
            equal(500, send.status, "send after failed reconnect status");
            check(send.body.startsWith("{\"error\":\""), "send after failed reconnect error body: " + send.body);
            Files.writeString(device, "", StandardCharsets.UTF_8);
            HttpResult retry = httpRequest(port, "POST", "/api/reconnect", null);
            equal(200, retry.status, "reconnect retry status");
            equal("{\"connected\":true}", retry.body, "reconnect retry body");
            String logs = logBytes.toString(StandardCharsets.UTF_8);
            check(!logs.contains("Exception"), "failed reconnect must not log a stack trace: " + logs);
            check(!logs.contains("\tat "), "failed reconnect must not log stack frames: " + logs);
            check(logs.contains("POST /api/reconnect -> 502"), "request log records 502: " + logs);
        } catch (IOException e) {
            throw new AssertionError("bridge reconnect failure test I/O failed: " + e, e);
        } finally {
            if (bridge != null) {
                bridge.stop();
            }
            if (initial != null) {
                initial.close();
            }
            deleteTree(dir);
        }
    }

    private static void testBridgeReconnectHalted() {
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log);
        try {
            int port = bridge.port();
            HttpResult halt = httpRequest(port, "POST", "/api/halt", null);
            equal(200, halt.status, "halt before reconnect status");
            HttpResult blocked = httpRequest(port, "POST", "/api/reconnect", null);
            equal(409, blocked.status, "reconnect while halted status");
            equal("application/json", blocked.contentType, "reconnect while halted content type");
            equal("{\"error\":\"halted\"}", blocked.body, "reconnect while halted body");
            HttpResult health = httpRequest(port, "GET", "/api/health", null);
            check(health.body.contains("\"halted\":true"), "halted remains true after 409: " + health.body);
            HttpResult resume = httpRequest(port, "POST", "/api/resume", null);
            equal(200, resume.status, "resume before reconnect status");
            HttpResult reconnect = httpRequest(port, "POST", "/api/reconnect", null);
            equal(200, reconnect.status, "reconnect after resume status");
            equal("{\"connected\":true}", reconnect.body, "reconnect after resume body");
            HttpResult send = httpRequest(port, "POST", "/api/send", "{\"command\":\"GO_FORWARD\"}");
            equal(200, send.status, "send after resume and reconnect status");
            equal("{\"sent\":\"13 41 01\",\"reply\":\"21\",\"status\":\"ok\"}", send.body,
                    "send after resume and reconnect body");
        } finally {
            bridge.stop();
            simulator.close();
        }
    }

    private static void testBridgeReconnectToken() {
        String token = "reconnect-secret";
        SimulatedLink simulator = new SimulatedLink();
        PrintStream log = new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8);
        HttpBridge bridge = startBridge(simulator, log, null, token);
        try {
            int port = bridge.port();
            HttpResult missing = httpRequest(port, "POST", "/api/reconnect", null);
            equal(401, missing.status, "reconnect missing token status");
            equal("application/json", missing.contentType, "reconnect missing token content type");
            equal("{\"error\":\"unauthorized\"}", missing.body, "reconnect missing token body");
            HttpResult wrong = httpRequest(port, "POST", "/api/reconnect", null, "wrong-token");
            equal(401, wrong.status, "reconnect wrong token status");
            equal("{\"error\":\"unauthorized\"}", wrong.body, "reconnect wrong token body");
            HttpResult authorized = httpRequest(port, "POST", "/api/reconnect", null, token);
            equal(200, authorized.status, "reconnect authorized status");
            equal("application/json", authorized.contentType, "reconnect authorized content type");
            equal("{\"connected\":true}", authorized.body, "reconnect authorized body");
            HttpResult send = httpRequest(port, "POST", "/api/send", "{\"command\":\"GO_FORWARD\"}", token);
            equal(200, send.status, "send after authorized reconnect status");
            equal("{\"sent\":\"13 41 01\",\"reply\":\"21\",\"status\":\"ok\"}", send.body,
                    "send after authorized reconnect body");
        } finally {
            bridge.stop();
            simulator.close();
        }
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

    private static final class SlowReplyInputStream extends InputStream {
        private final long readyAtNanos;
        private boolean delivered;

        SlowReplyInputStream(long delayMillis) {
            this.readyAtNanos = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(delayMillis);
        }

        @Override
        public int available() {
            return !delivered && System.nanoTime() >= readyAtNanos ? 1 : 0;
        }

        @Override
        public int read() {
            if (delivered || System.nanoTime() < readyAtNanos) {
                return -1;
            }
            delivered = true;
            return InternalWriteReply.CHUNK_TYPE_OK;
        }
    }

    private static final class RecordingLink implements Link {
        private final SimulatedLink simulator = new SimulatedLink();
        private final List<byte[]> frames = new ArrayList<>();
        private boolean closed;

        @Override
        public byte[] exchange(byte[] frame) throws IOException {
            frames.add(frame == null ? null : frame.clone());
            return simulator.exchange(frame);
        }

        @Override
        public void close() {
            closed = true;
            simulator.close();
        }

        void failNext() {
            simulator.failNext();
        }

        List<byte[]> frames() {
            return frames;
        }

        boolean isClosed() {
            return closed;
        }
    }

    private static final class SlowLink implements Link {
        private final SimulatedLink simulator = new SimulatedLink();
        private final List<byte[]> frames = new ArrayList<>();
        final CountDownLatch firstFrameStarted = new CountDownLatch(1);
        private final CountDownLatch releaseFirstFrame = new CountDownLatch(1);

        @Override
        public byte[] exchange(byte[] frame) throws IOException {
            frames.add(frame == null ? null : frame.clone());
            if (frames.size() == 1) {
                firstFrameStarted.countDown();
                try {
                    if (!releaseFirstFrame.await(5L, TimeUnit.SECONDS)) {
                        throw new IOException("slow link release timed out");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new IOException("slow link interrupted", e);
                }
            }
            return simulator.exchange(frame);
        }

        @Override
        public void close() {
            releaseFirstFrame.countDown();
            simulator.close();
        }

        void releaseFirst() {
            releaseFirstFrame.countDown();
        }

        List<byte[]> frames() {
            return frames;
        }
    }

    private static final class ServeThread {
        final Thread thread;
        final ByteArrayOutputStream outBytes;
        final ByteArrayOutputStream errBytes;
        final int port;
        final int[] code;

        ServeThread(Thread thread, ByteArrayOutputStream outBytes, ByteArrayOutputStream errBytes,
                    int port, int[] code) {
            this.thread = thread;
            this.outBytes = outBytes;
            this.errBytes = errBytes;
            this.port = port;
            this.code = code;
        }

        String out() {
            return outBytes.toString(StandardCharsets.UTF_8);
        }

        String err() {
            return errBytes.toString(StandardCharsets.UTF_8);
        }

        int stop() {
            thread.interrupt();
            joinQuietly(thread, 5000L);
            check(!thread.isAlive(), "serve CLI thread did not stop");
            return code[0];
        }
    }

    private static final class ServeProcess {
        final Process process;
        final StringBuilder outputBuffer;
        final int port;

        ServeProcess(Process process, StringBuilder outputBuffer, int port) {
            this.process = process;
            this.outputBuffer = outputBuffer;
            this.port = port;
        }

        String output() {
            return synchronizedText(outputBuffer);
        }

        void stop() {
            process.destroy();
            try {
                if (!process.waitFor(5L, TimeUnit.SECONDS)) {
                    process.destroyForcibly();
                    process.waitFor(5L, TimeUnit.SECONDS);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                process.destroyForcibly();
            }
        }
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

    private static final class ScriptOutcome {
        final ScriptRunner.Result result;
        final String out;
        final String err;

        ScriptOutcome(ScriptRunner.Result result, String out, String err) {
            this.result = result;
            this.out = out;
            this.err = err;
        }
    }

    private static final class HttpResult {
        final int status;
        final String contentType;
        final String body;

        HttpResult(int status, String contentType, String body) {
            this.status = status;
            this.contentType = contentType;
            this.body = body;
        }
    }
}
