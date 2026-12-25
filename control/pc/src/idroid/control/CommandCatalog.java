package idroid.control;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/** The eight documented commands in docs/research/command-codes.md. */
public final class CommandCatalog {
    private static final List<Command> COMMANDS = List.of(
            new Command("GO_FORWARD",
                    new InternalWrite1(Module.BASE, 1, 0x01),
                    Confidence.MEDIUM,
                    "The chunk format and register index come from the source. "
                            + "The value 0x01 (slow forward) is our choice from the documented range."),
            new Command("STAND_UP",
                    new InternalWrite1(Module.BASE, 9, 4),
                    Confidence.MEDIUM,
                    "Register index and module come from i2c-protocol.html. "
                            + "Value 4 (Alza/raise) comes from the documented register values. "
                            + "The PC Control guide confirms key 8 triggers stand up."),
            new Command("SIT_DOWN",
                    new InternalWrite1(Module.BASE, 9, 8),
                    Confidence.MEDIUM,
                    "Register index and module come from i2c-protocol.html. "
                            + "Value 8 (Abbassa/lower) comes from the documented register values. "
                            + "The PC Control guide confirms key 2 triggers sit down."),
            new Command("HEAD_PAN_LEFT",
                    new InternalWrite1(Module.HEAD, 4, 1),
                    Confidence.MEDIUM,
                    "Register and module come from the source. "
                            + "Value 1 (one position left) is our choice from the documented range 1-12."),
            new Command("HEAD_PAN_RIGHT",
                    new InternalWrite1(Module.HEAD, 3, 1),
                    Confidence.MEDIUM,
                    "Register and module come from the source. "
                            + "Value 1 (one position right) is our choice from the documented range 1-12."),
            new Command("HEAD_TILT_UP",
                    new InternalWrite1(Module.HEAD, 1, 1),
                    Confidence.MEDIUM,
                    "Register and module come from the source. "
                            + "Value 1 (one position up) is our choice from the documented range 1-4."),
            new Command("HEAD_TILT_DOWN",
                    new InternalWrite1(Module.HEAD, 2, 1),
                    Confidence.MEDIUM,
                    "Register and module come from the source. "
                            + "Value 1 (one position down) is our choice from the documented range 1-4."),
            new Command("ARM_MOVE",
                    new InternalWrite1(Module.ARMS, 1, 0x01),
                    Confidence.LOW,
                    "Register and module come from the source. "
                            + "Value 0x01 means command 1 (raise) with displacement 0. "
                            + "Which arm and which movement is our interpretation.")
    );

    private CommandCatalog() {
    }

    public static List<Command> all() {
        return COMMANDS;
    }

    public static Optional<Command> findByName(String name) {
        if (name == null) {
            return Optional.empty();
        }
        for (Command command : COMMANDS) {
            if (command.name().equals(name)) {
                return Optional.of(command);
            }
        }
        return Optional.empty();
    }

    public static Optional<Command> findByFrame(byte[] frame) {
        if (frame == null) {
            return Optional.empty();
        }
        for (Command command : COMMANDS) {
            if (Arrays.equals(command.encoded(), frame)) {
                return Optional.of(command);
            }
        }
        return Optional.empty();
    }

    public static Command requireByName(String name) {
        Optional<Command> found = findByName(name);
        if (found.isPresent()) {
            return found.get();
        }
        throw new ProtocolException("unknown command: " + name
                + "; available commands: " + String.join(", ", names()));
    }

    public static List<String> names() {
        return COMMANDS.stream().map(Command::name).collect(Collectors.toUnmodifiableList());
    }
}
