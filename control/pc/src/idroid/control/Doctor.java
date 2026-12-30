package idroid.control;

import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Local environment checks for the PC control tool.
 *
 * <p>Doctor is pure and injectable: it reads only the supplied
 * {@link Environment} and filesystem metadata for an explicit {@code --port}
 * path. It never opens a device stream, reads an environment variable, or
 * binds a socket. {@link Main} collects the real values and prints the
 * returned lines.</p>
 */
public final class Doctor {
    public static final int MINIMUM_JAVA_VERSION = 17;
    private static final String[] CHECK_NAMES = {"java", "platform", "device", "bridge_port", "token", "jar"};

    /** The result prefix and status of one doctor check. */
    public enum Status {
        OK,
        WARN,
        FAIL
    }

    /** Functional interface for the bridge port probe, injected so tests need no socket. */
    @FunctionalInterface
    public interface PortProbe {
        /** Port state reported by {@link #state()}. */
        enum PortState {
            FREE,
            OCCUPIED,
            SELF
        }

        /** Returns true when 127.0.0.1:8080 can be bound. */
        boolean canBind();

        /** Returns FREE when canBind() is true and OCCUPIED when it is false. */
        default PortState state() {
            return canBind() ? PortState.FREE : PortState.OCCUPIED;
        }
    }

    /** Values the checks need, filled by Main in real runs and by tests offline. */
    public static final class Environment {
        private final String devicePath;
        private final List<String> candidatePaths;
        private final String javaVersion;
        private final String osName;
        private final String osArchitecture;
        private final String tokenValue;
        private final boolean jarExists;
        private final PortProbe portProbe;

        public Environment(String devicePath, List<String> candidatePaths, String javaVersion,
                           String osName, String osArchitecture, String tokenValue,
                           boolean jarExists, PortProbe portProbe) {
            this.devicePath = devicePath;
            this.candidatePaths = candidatePaths == null ? List.of() : List.copyOf(candidatePaths);
            this.javaVersion = javaVersion;
            this.osName = osName;
            this.osArchitecture = osArchitecture;
            this.tokenValue = tokenValue;
            this.jarExists = jarExists;
            this.portProbe = portProbe == null ? () -> false : portProbe;
        }

        public String devicePath() {
            return devicePath;
        }

        public List<String> candidatePaths() {
            return candidatePaths;
        }

        public String javaVersion() {
            return javaVersion;
        }

        public String osName() {
            return osName;
        }

        public String osArchitecture() {
            return osArchitecture;
        }

        /** Value of IDROID_TOKEN, or null or empty when unset. Never printed by Doctor. */
        public String tokenValue() {
            return tokenValue;
        }

        public boolean tokenSet() {
            return tokenValue != null && !tokenValue.isEmpty();
        }

        public boolean jarExists() {
            return jarExists;
        }

        public PortProbe portProbe() {
            return portProbe;
        }
    }

    /** One ordered check result. */
    public static final class Result {
        private final String name;
        private final Status status;
        private final String message;

        public Result(Status status, String message) {
            this(null, status, message);
        }

        public Result(String name, Status status, String message) {
            this.name = name;
            this.status = Objects.requireNonNull(status, "status");
            this.message = Objects.requireNonNull(message, "message");
        }

        /** Stable JSON check name, or null for a result built without one. */
        public String name() {
            return name;
        }

        public Status status() {
            return status;
        }

        public String message() {
            return message;
        }

        public String line() {
            return status.name() + " " + message;
        }

        @Override
        public String toString() {
            return line();
        }
    }

    /** All check results plus their summary counts and process exit code. */
    public static final class Report {
        private final List<Result> results;

        Report(List<Result> results) {
            this.results = List.copyOf(results);
        }

        public List<Result> results() {
            return results;
        }

        public int okCount() {
            return count(Status.OK);
        }

        public int warnCount() {
            return count(Status.WARN);
        }

        public int failCount() {
            return count(Status.FAIL);
        }

        public int exitCode() {
            return failCount() == 0 ? 0 : 1;
        }

        public String summary() {
            return "Doctor: " + okCount() + " ok, " + warnCount() + " warn, " + failCount() + " fail";
        }

        private int count(Status status) {
            int total = 0;
            for (Result result : results) {
                if (result.status() == status) {
                    total++;
                }
            }
            return total;
        }
    }

    private Doctor() {
    }

    /** Runs the six ordered checks and returns the results and exit code. */
    public static Report run(Environment environment) {
        if (environment == null) {
            throw new IllegalArgumentException("environment must not be null");
        }
        List<Result> results = new ArrayList<>();
        results.add(checkJava(environment.javaVersion()));
        results.add(new Result("platform", Status.OK,
                "Platform: " + display(environment.osName()) + " " + display(environment.osArchitecture())));
        results.add(checkDevicePath(environment));
        results.add(checkBridgePort(environment.portProbe()));
        results.add(environment.tokenSet()
                ? new Result("token", Status.OK, "token set")
                : new Result("token", Status.WARN, "token unset"));
        results.add(environment.jarExists()
                ? new Result("jar", Status.OK, "build artifact: control/pc/build/idroid-control.jar exists")
                : new Result("jar", Status.WARN,
                        "build artifact: control/pc/build/idroid-control.jar not found; run bash tools/build_control.sh"));
        return new Report(results);
    }

    private static Result checkJava(String version) {
        int major = javaMajorVersion(version);
        if (major >= MINIMUM_JAVA_VERSION) {
            return new Result("java", Status.OK, "Java runtime: " + display(version));
        }
        if (major > 0) {
            return new Result("java", Status.FAIL,
                    "Java runtime: " + display(version) + " is below " + MINIMUM_JAVA_VERSION);
        }
        return new Result("java", Status.FAIL,
                "Java runtime: " + display(version) + " is not a version number; " + MINIMUM_JAVA_VERSION
                        + " or newer is required");
    }

    private static Result checkDevicePath(Environment environment) {
        if (environment.devicePath() != null) {
            return checkExplicitDevicePath(environment.devicePath());
        }
        List<String> candidates = environment.candidatePaths();
        if (candidates.isEmpty()) {
            return new Result("device", Status.WARN,
                    "no device path found; bind the RFCOMM channel first or pass --port");
        }
        if (candidates.size() == 1) {
            return new Result("device", Status.OK, "device path found: " + candidates.get(0));
        }
        return new Result("device", Status.OK, "device paths found: " + String.join(", ", candidates));
    }

    private static Result checkExplicitDevicePath(String devicePath) {
        Path path;
        try {
            path = Path.of(devicePath);
        } catch (InvalidPathException e) {
            return new Result("device", Status.FAIL, "device path: " + devicePath + " is not a valid path");
        }
        if (!Files.exists(path)) {
            return new Result("device", Status.FAIL, "device path: " + devicePath + " does not exist");
        }
        if (Files.isDirectory(path)) {
            return new Result("device", Status.FAIL, "device path: " + devicePath + " is a directory");
        }
        if (!Files.isReadable(path)) {
            return new Result("device", Status.FAIL, "device path: " + devicePath + " is not readable");
        }
        if (!Files.isWritable(path)) {
            return new Result("device", Status.FAIL, "device path: " + devicePath + " is not writable");
        }
        return new Result("device", Status.OK, "device path: " + devicePath + " is readable and writable");
    }

    private static Result checkBridgePort(PortProbe portProbe) {
        String address = HttpBridge.LOOPBACK_ADDRESS + ":" + HttpBridge.DEFAULT_PORT;
        PortProbe.PortState state = portProbe.state();
        if (state == PortProbe.PortState.SELF) {
            return new Result("bridge_port", Status.OK, "bridge port: held by this server");
        }
        if (state == PortProbe.PortState.FREE) {
            return new Result("bridge_port", Status.OK, "bridge port: " + address + " is free");
        }
        return new Result("bridge_port", Status.WARN,
                "bridge port: " + address + " is already bound (another program holds it)");
    }

    /**
     * Returns one compact JSON object for the report on a single line, with
     * checks in run order. Escaping covers only quote, backslash and control
     * characters below 0x20, which become a JSON unicode escape.
     */
    public static String toJson(Report report) {
        Objects.requireNonNull(report, "report");
        StringBuilder sb = new StringBuilder();
        sb.append("{\"exitCode\":").append(report.exitCode());
        sb.append(",\"ok\":").append(report.okCount());
        sb.append(",\"warn\":").append(report.warnCount());
        sb.append(",\"fail\":").append(report.failCount());
        sb.append(",\"checks\":[");
        List<Result> results = report.results();
        for (int i = 0; i < results.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            Result result = results.get(i);
            String name = result.name();
            if (name == null || name.isEmpty()) {
                name = i < CHECK_NAMES.length ? CHECK_NAMES[i] : "check_" + i;
            }
            sb.append("{\"name\":\"").append(escapeJson(name));
            sb.append("\",\"status\":\"").append(result.status().name());
            sb.append("\",\"detail\":\"").append(escapeJson(result.message()));
            sb.append("\"}");
        }
        sb.append("]}");
        return sb.toString();
    }

    private static String escapeJson(String value) {
        StringBuilder sb = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '"') {
                sb.append("\\\"");
            } else if (c == '\\') {
                sb.append("\\\\");
            } else if (c < 0x20) {
                sb.append('\\').append('u').append(String.format(Locale.ROOT, "%04X", (int) c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static int javaMajorVersion(String version) {
        if (version == null) {
            return -1;
        }
        String trimmed = version.trim();
        if (trimmed.isEmpty()) {
            return -1;
        }
        String[] parts = trimmed.split("\\.");
        String first = leadingDigits(parts[0]);
        if (first.isEmpty()) {
            return -1;
        }
        try {
            if ("1".equals(first) && parts.length > 1) {
                String second = leadingDigits(parts[1]);
                return second.isEmpty() ? -1 : Integer.parseInt(second);
            }
            return Integer.parseInt(first);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static String leadingDigits(String value) {
        int end = 0;
        while (end < value.length() && Character.isDigit(value.charAt(end))) {
            end++;
        }
        return value.substring(0, end);
    }

    private static String display(String value) {
        return value == null || value.isEmpty() ? "unknown" : value;
    }
}
