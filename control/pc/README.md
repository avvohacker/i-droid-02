# PC control (Java)

First building block of the PC control app for the i-Droid 01 robot. It works
on the documented Bluetooth frame format. It uses the operating system's
RFCOMM serial device or an offline simulator; it does not use a Bluetooth
library or change firmware.

Sources:

- [Command codes](../../docs/research/command-codes.md)
- [Bluetooth chunks](../../docs/research/bluetooth-chunks.md)

## Protocol frame: `InternalWrite1`

`InternalWrite1` is ChunkType 19 (hex `13`). The frame is exactly 3 bytes:

| Byte | Field | Meaning |
|------|-------|---------|
| 0 | `ChunkType` | Always 19 (`0x13`), `InternalWrite1` |
| 1 | `(InternalAddress << 5) | RegisterIndex` | Bits 5-7 are the module address (0-6); bits 0-4 are the register index (0-31) |
| 2 | `RegisterValue1` | One byte of data (0-255) |

Module addresses:

| InternalAddress | Module |
|-----------------|--------|
| 0 | Brain |
| 1 | Head |
| 2 | Base |
| 3 | Voice/Motherboard |
| 4 | Arms |
| 5 | Hand |
| 6 | URC |

The decoder validates the whole frame before it returns any field:

- wrong number of bytes (too short or too long);
- byte 0 not equal to 19;
- address bits 5-7 equal to 7 (outside 0-6);
- invalid hexadecimal input from the command line.

The encoder validates the register index (0-31), the module address (0-6), and
the value (0-255). Invalid input is rejected with an error message, and the
command line prints no partial result.

## Reply frames: `InternalWriteOk` and `InternalWriteErr`

Each `InternalWrite1` write gets one reply frame from the robot to the PC. The
reply is exactly 1 byte and carries no address, register index, value, or
error code:

| Type | Hex | Direction | Length | Meaning |
|------|-----|-----------|--------|---------|
| `InternalWriteOk` (21) | `15` | UP, robot to PC | 1 byte | the module accepted the I2C register write |
| `InternalWriteErr` (20) | `14` | UP, robot to PC | 1 byte | the module refused the I2C register write |

Type 19 (`13`, `InternalWrite1`) is a command from the PC, not a reply. The
`reply` mode accepts the same hex forms as `decode`:

```sh
java -cp build/classes idroid.control.Main reply 15
```

Example output:

```text
Frame: 15
Valid InternalWriteOk reply frame.
  Byte 0: 0x15 (21) = ChunkType InternalWriteOk
Direction: robot to PC (UP)
Meaning: the module accepted the I2C register write
Fields: none; a reply carries no address, no register index, no value, and no error code
Caveat: The two reply types (20, InternalWriteErr, and 21, InternalWriteOk) and their one-byte frames come from docs/research/bluetooth-chunks.md. These frames have not been seen on a real robot. A reply carries no address and no register, so the PC can only pair it with a write if the link is strictly serialised, one write at a time. That pairing rule is our reading, not a documented fact.
```

For `14` (`InternalWriteErr`) the output also has a line saying that the frame
does not say why the write failed.

Caveat: the two types and their one-byte frames come from
`docs/research/bluetooth-chunks.md`. The frames have not been seen on a real
robot. Because a reply carries no address and no register, the PC can only
pair it with a write if the link is strictly serialised, one write at a time.
That pairing rule is our reading, not a documented fact.

## Transport: serial RFCOMM and the offline simulator

No external Bluetooth library is used. BlueCove and its forks are
unmaintained, and the JDK alone has no Bluetooth stack. The PC uses the
operating system's paired RFCOMM channel as a serial device: `/dev/rfcomm0`
on Linux and `/dev/tty.*` on macOS, opened with plain `java.io`.

The channel must already be paired and bound by the operating system before
the Java code opens it. The Java code does not discover devices, pair, or
configure Bluetooth.

Linux: bind an already paired address to RFCOMM channel 0. This creates
`/dev/rfcomm0`:

```sh
sudo rfcomm bind 0 <BD_ADDR> 1
```

Release it when done with `sudo rfcomm release 0`.

macOS: pair the robot in System Settings > Bluetooth. The paired serial
device appears as `/dev/tty.*`; pass that path to `--port`.

Limits:

- The serial device path is the only Bluetooth integration. It depends on
the operating system driver and on the robot being paired and in range.
- One exchange sends one frame and reads one reply frame. The reply deadline
  is 2000 ms by default (`StreamLink.DEFAULT_TIMEOUT_MILLIS`) and can be set
  with `--timeout-ms <milliseconds>` from 1 to 60000 inclusive on `send`, `run`,
  `replay` and `serve`. On timeout the exchange fails with a
  `LinkTimeoutException` (a `ProtocolException`) naming the bytes sent and the
  configured milliseconds waited.
- Exchanges are strictly serialised: one write in flight at a time. A reply
  carries no address and no register, so the PC cannot match a late reply to
  a write. `RobotSession.write` and `StreamLink.exchange` are `synchronized`.
- If a read returns more than one byte, byte 0 is the reply for that exchange
  and the extra bytes stay in an internal pending buffer for the next
  exchange calls.
- The link does not check that the robot is an i-Droid 01 or that the other
  end understands chunk type 19.

### Doctor check: `doctor`

`doctor [--port <device>] [--json]` checks the local setup before a real attempt. It
prints one line per check, prefixed `OK`, `WARN` or `FAIL`, then the closing
line `Doctor: N ok, N warn, N fail`. With `--json`, it prints only one compact
JSON object on a single line (no plain lines and no summary), keeps the same
exit code, and still works with `--port <device>`. Exit code 0 means no check
failed, 1 means at least one check failed, and 2 means wrong command-line usage.

Checks, in order:

1. Java runtime: reports `java.specification.version`; `OK` at 17 or above,
   `FAIL` below 17.
2. Platform: reports `os.name` and `os.arch` as `OK`.
3. Device path: with `--port`, the exact path must exist, must not be a
   directory, and must be readable and writable (`Files.exists`,
   `Files.isDirectory`, `Files.isReadable`, `Files.isWritable`); the first
   failing property is a `FAIL`. Without `--port`, it lists existing
   `/dev/rfcomm*` entries and, on macOS, existing `/dev/tty.*` entries whose
   name contains `rfcomm` as `OK`. When none exists it prints
   `WARN no device path found; bind the RFCOMM channel first or pass --port`.
4. Bridge port: probes `127.0.0.1:8080` by opening and closing one
   `ServerSocket`. A free port is `OK`; a bound port is
   `WARN bridge port: 127.0.0.1:8080 is already bound (another program holds it)`,
   not `FAIL`. Inside a running bridge server the port is held by that server,
   so the probe reports `SELF` and the line is
   `OK bridge port: held by this server`.
5. Token environment: prints `OK token set` or `WARN token unset` for
   `IDROID_TOKEN`. It never prints the value or any part of it.
6. Build artifact: checks that `control/pc/build/idroid-control.jar` exists,
   as `OK`, or `WARN` with the build command when it is missing.

The doctor mode cannot prove a real RFCOMM (Radio Frequency Communication)
link works; it only shows that the path and permissions look right. It does
not pair Bluetooth, open a device stream, send a frame, or check that the
robot is in range.

Example commands, from `control/pc` after compiling:

```sh
java -cp build/classes idroid.control.Main doctor
java -cp build/classes idroid.control.Main doctor --port /dev/rfcomm0
```

Real output of `doctor` on a Linux machine with no bound RFCOMM device and no
`IDROID_TOKEN` set (exit code 0):

```text
OK Java runtime: 17
OK Platform: Linux amd64
WARN no device path found; bind the RFCOMM channel first or pass --port
OK bridge port: 127.0.0.1:8080 is free
WARN token unset
OK build artifact: control/pc/build/idroid-control.jar exists
Doctor: 4 ok, 2 warn, 0 fail
```

With `--json` (also combined with `--port <device>`), `doctor` prints only one
compact JSON object on a single line, with no plain lines and no summary, and
keeps the same exit code. The keys appear in this order: `exitCode`, `ok`,
`warn`, `fail`, `checks`; each check is `{"name":...,"status":...,"detail":...}`
in run order with names `java`, `platform`, `device`, `bridge_port`, `token` and
`jar`. The shape is:
`{"exitCode":0,"ok":4,"warn":2,"fail":0,"checks":[{"name":"java","status":"OK","detail":"Java runtime: 17"},...]}`
A full example line from a Linux machine with no bound RFCOMM device and no
token:

```json
{"exitCode":0,"ok":4,"warn":2,"fail":0,"checks":[{"name":"java","status":"OK","detail":"Java runtime: 17"},{"name":"platform","status":"OK","detail":"Platform: Linux amd64"},{"name":"device","status":"WARN","detail":"no device path found; bind the RFCOMM channel first or pass --port"},{"name":"bridge_port","status":"OK","detail":"bridge port: 127.0.0.1:8080 is free"},{"name":"token","status":"WARN","detail":"token unset"},{"name":"jar","status":"OK","detail":"build artifact: control/pc/build/idroid-control.jar exists"}]}
```

The token check never prints the value or any part of it, in JSON too. String
escaping covers only `"` as `\"`, `\` as `\\` and control characters below
0x20 as `\u00XX` (uppercase hex digits); no spaces are added and there is no
trailing comma.

### Offline simulator

Without `--port`, `send` and `run` use `SimulatedLink`, a deterministic fake
robot. `serve` also uses `SimulatedLink` when `--serial` is absent. A type 19 frame with an internal address 0-6 gets `InternalWriteOk`; a
type 19 frame with an internal address above 6 gets `InternalWriteErr`; any
other chunk type is rejected because the simulator answers only command
frames. `send --fail` makes exactly the next reply `InternalWriteErr`, then
normal behaviour resumes.

Caveat: this simulator encodes our reading of the protocol and has never been
compared with a real robot.

With the offline simulator the option is accepted and stored but changes
nothing, because the simulator answers at once.

`send` examples, from `control/pc` after compiling:

```sh
java -cp build/classes idroid.control.Main send encode:STAND_UP
java -cp build/classes idroid.control.Main send hex:13 49 04
java -cp build/classes idroid.control.Main send hex:13 49 04 --fail
java -cp build/classes idroid.control.Main send hex:13 49 04 --port /dev/rfcomm0
java -cp build/classes idroid.control.Main send hex:13 49 04 --port /dev/rfcomm0 --timeout-ms 500
```

Real output of `send encode:STAND_UP` (exit code 0):

```text
Command: STAND_UP
Bytes sent: 13 49 04
Transport: offline simulator (SimulatedLink)
Reply frame: 15
Reply: InternalWriteOk
Meaning: the module accepted the I2C register write
Session: RobotSession[writes=1, okReplies=1, errReplies=0]
Caveat: The two reply types (20, InternalWriteErr, and 21, InternalWriteOk) and their one-byte frames come from docs/research/bluetooth-chunks.md. These frames have not been seen on a real robot. A reply carries no address and no register, so the PC can only pair it with a write if the link is strictly serialised, one write at a time. That pairing rule is our reading, not a documented fact.
Simulator caveat: This simulator encodes our reading of the protocol and has never been compared with a real robot.
```

Real output of `send hex:13 49 04` (exit code 0, matches catalog command
`STAND_UP`):

```text
Command: STAND_UP
Bytes sent: 13 49 04
Transport: offline simulator (SimulatedLink)
Reply frame: 15
Reply: InternalWriteOk
Meaning: the module accepted the I2C register write
Session: RobotSession[writes=1, okReplies=1, errReplies=0]
Caveat: The two reply types (20, InternalWriteErr, and 21, InternalWriteOk) and their one-byte frames come from docs/research/bluetooth-chunks.md. These frames have not been seen on a real robot. A reply carries no address and no register, so the PC can only pair it with a write if the link is strictly serialised, one write at a time. That pairing rule is our reading, not a documented fact.
Simulator caveat: This simulator encodes our reading of the protocol and has never been compared with a real robot.
```

Real output of `send hex:13 49 04 --fail` (exit code 1):

```text
Command: STAND_UP
Bytes sent: 13 49 04
Transport: offline simulator (SimulatedLink)
Reply frame: 14
Reply: InternalWriteErr
Meaning: the module refused the I2C register write; the frame does not say why the write failed
Session: RobotSession[writes=1, okReplies=0, errReplies=1]
Caveat: The two reply types (20, InternalWriteErr, and 21, InternalWriteOk) and their one-byte frames come from docs/research/bluetooth-chunks.md. These frames have not been seen on a real robot. A reply carries no address and no register, so the PC can only pair it with a write if the link is strictly serialised, one write at a time. That pairing rule is our reading, not a documented fact.
Simulator caveat: This simulator encodes our reading of the protocol and has never been compared with a real robot.
```

With `--port`, output has the same shape and the transport line reads
`Transport: serial device <path> (must already be paired and bound by the operating system)`.
`--fail` is rejected with exit code 2 when used together with `--port`.
`--timeout-ms <milliseconds>` sets the reply deadline on the serial link
(default 2000, range 1 to 60000 inclusive). A missing, empty, non-numeric,
out-of-range or repeated value is a usage error: one stderr line naming the
option and the accepted range, exit code 2, nothing sent and no socket bound.

Exit codes for `send`: 0 accepted, 1 refused or protocol or I/O error, 2 wrong
command-line usage, including a bad `--timeout-ms` value.

## Commands

These are the eight commands from the table in
[command-codes.md](../../docs/research/command-codes.md). No other command is
defined here.

| Command | Frame bytes (hex) | Module (address) | Register | Value | Confidence |
|---------|-------------------|------------------|----------|-------|------------|
| `GO_FORWARD` | `13 41 01` | Base (2) | 1 (`FWD_REG`) | `0x01` (slow forward) | Medium |
| `STAND_UP` | `13 49 04` | Base (2) | 9 (`BASE_REG`) | 4 (Alza/raise) | Medium |
| `SIT_DOWN` | `13 49 08` | Base (2) | 9 (`BASE_REG`) | 8 (Abbassa/lower) | Medium |
| `HEAD_PAN_LEFT` | `13 24 01` | Head (1) | 4 (`PAN_REG_LEFT`) | 1 | Medium |
| `HEAD_PAN_RIGHT` | `13 23 01` | Head (1) | 3 (`PAN_REG_RIGHT`) | 1 | Medium |
| `HEAD_TILT_UP` | `13 21 01` | Head (1) | 1 (`TILT_REG_UP`) | 1 | Medium |
| `HEAD_TILT_DOWN` | `13 22 01` | Head (1) | 2 (`TILT_REG_DOWN`) | 1 | Medium |
| `ARM_MOVE` | `13 81 01` | Arms (4) | 1 (`LEFT_ARM_REG`) | `0x01` (raise, no displacement) | Low |

Confidence is part of every command and is shown by every command output:

> These bytes come from the protocol format and the I2C register document
> (`docs/research/command-codes.md`). The chosen value is the minimum of the
> documented range. These commands have not been tested on a real robot.

The page gives these details:

- `GO_FORWARD`: the chunk format and register index come from the source. The
  value `0x01` (slow forward) is our choice from the documented range.
- `STAND_UP` and `SIT_DOWN`: values 4 and 8 come from the documented `BASE_REG`
  values; the PC Control guide confirms key 8 and key 2.
- Head commands: the value 1 is our choice from the documented ranges (1-12
  for pan, 1-4 for tilt).
- `ARM_MOVE`: Low confidence. Value `0x01` means command 1 (raise) with
  displacement 0; which arm and which movement is our interpretation.

## Build and run

Requirements: JDK 17 or newer (`java` and `javac` on `PATH`). No external
libraries are needed. The HTTP bridge uses `com.sun.net.httpserver.HttpServer`
from the JDK module `jdk.httpserver`.

From `control/pc`:

```sh
mkdir -p build/classes
javac --release 17 -d build/classes src/idroid/control/*.java
```

Encode a command:

```sh
java -cp build/classes idroid.control.Main encode GO_FORWARD
```

Example output:

```text
Command: GO_FORWARD
Bytes: 13 41 01
Fields: ChunkType 19 (0x13, InternalWrite1), Byte 1 0x41 = InternalAddress 2 (Base), RegisterIndex 1, Byte 2 0x01 = RegisterValue1 1
Confidence: Medium
Confidence detail: The chunk format and register index come from the source. The value 0x01 (slow forward) is our choice from the documented range.
Caveat: These bytes come from the protocol format and the I2C register document (docs/research/command-codes.md). The chosen value is the minimum of the documented range. These commands have not been tested on a real robot.
```

Decode a frame:

```sh
java -cp build/classes idroid.control.Main decode 13 41 01
```

`decode` accepts spaced bytes (`13 41 01`), one quoted string (`"13 41 01"`),
comma-separated bytes (`13,41,01`), `0x` prefixes (`0x13 0x41 0x01`), or
contiguous hex digits (`134101`). Hex digits are case-insensitive. `reply` and
the `hex:` part of `send` accept the same forms.

Exit codes:

- `0`: success.
- `1`: invalid frame, invalid hexadecimal input, unknown command, refused write,
  a stopped or malformed script run, serve bind or serial open failure, a
  non-loopback `--host` without a token, a `doctor` check failure, or protocol
  or I/O error.
- `2`: wrong command-line usage, including a missing, empty, space-containing
  or unresolvable `--host`, a missing, empty, non-numeric, out-of-range or
  repeated `--timeout-ms` or `--watchdog-ms`, or bad `doctor` usage.

Errors go to standard error and name the problem. For example:

```text
Error: frame too short: InternalWrite1 needs exactly 3 bytes, got 2 (13 41)
```

## Script runner: `run`

`run` plays a plain-text script through the same `RobotSession`/`Link` loop as
`send`. Without `--port` it uses the offline simulator (`SimulatedLink`). With
`--port <path>` it uses `StreamLink.openSerial(path, timeoutMillis)`, with the
same pairing and binding requirement as `send`. `--timeout-ms <milliseconds>`
sets the reply deadline for every exchange in the run (default 2000, range 1
to 60000 inclusive). A bad value is a usage error: one stderr line naming the
option and the accepted range, exit code 2, before the script is read and
before any link is opened.

Script format, one entry per line:

- Leading and trailing whitespace is removed.
- Blank lines and lines starting with `#` are ignored.
- Every other line is one of the eight catalog command names (case-sensitive,
  for example `STAND_UP`) or a raw `InternalWrite1` frame in hexadecimal, using
  the same forms as `decode` (for example `13 41 01`, `13,41,01`,
  `0x13 0x41 0x01`, or `134101`).
- Inline comments are not supported. A malformed line stops the run before it
  is sent, with an error naming the line number, and exits with code 1 even
  when `--keep-going` is given.

`run` prints one line per sent frame: the 1-based script line number, the
frame bytes sent in hex, and the reply (`Ok 21`, `Err 20`, or `timeout`). It
ends with one summary line with the counts sent, ok, err and timed out. By
default it stops at the first `InternalWriteErr` reply or timeout;
`--keep-going` continues to the end. The exit code is 0 only when every step
got `InternalWriteOk`; an Err reply, timeout, protocol error or malformed line
exits 1.

Example script `script.txt`:

```text
# stand up, then move forward
STAND_UP
13 41 01
```

Run it against the offline simulator, from `control/pc` after compiling:

```sh
java -cp build/classes idroid.control.Main run script.txt
```

Exact console output of this simulator run (exit code 0):

```text
Line 2: sent 13 49 04 -> Ok 21
Line 3: sent 13 41 01 -> Ok 21
Summary: sent=2, ok=2, err=0, timed out=0
```

Against a paired serial device, with or without `--keep-going`:

```sh
java -cp build/classes idroid.control.Main run script.txt --port /dev/rfcomm0
java -cp build/classes idroid.control.Main run script.txt --keep-going --port /dev/rfcomm0
java -cp build/classes idroid.control.Main run script.txt --port /dev/rfcomm0 --timeout-ms 500
```

The simulator caveat applies to every run without `--port`: this simulator
encodes our reading of the protocol and has never been compared with a real
robot. A real serial run has not been tested on hardware.

## Local HTTP bridge: `serve`

`serve` starts a local HTTP server on `127.0.0.1` by default, so a browser or
a phone on the same machine can send commands without a serial terminal. With
`--host <address>` and a token, a phone on the local network can open the
page. It uses
`com.sun.net.httpserver.HttpServer` from the JDK module `jdk.httpserver`; no
external libraries are needed. Without `--serial` it uses the offline
simulator (`SimulatedLink`). With `--serial <device>` it uses that serial
device through `StreamLink.openSerial` with the configured `--timeout-ms`
deadline, with the same pairing and binding requirement as `send --port`.

An optional shared-secret token turns on the `X-Auth-Token` check on every
`/api/` request. Pass `--token <value>` or set the environment variable
`IDROID_TOKEN`; `--token` wins when both are set. On loopback, without either
the bridge stays open as before and prints one warning line at startup; a
non-loopback `--host` requires a token and refuses to bind without one. With a token, a
missing or wrong `X-Auth-Token` header gets HTTP 401 with
`{"error":"unauthorized"}` and sends nothing. `GET /` stays open, and the
page asks for the token in a password-type field when an API call gets 401.

From `control/pc` after compiling:

```sh
java -cp build/classes idroid.control.Main serve
java -cp build/classes idroid.control.Main serve --port 8080
java -cp build/classes idroid.control.Main serve --port 8080 --timeout-ms 500
java -cp build/classes idroid.control.Main serve --port 8080 --watchdog-ms 30000
java -cp build/classes idroid.control.Main serve --port 8080 --serial /dev/rfcomm0
java -cp build/classes idroid.control.Main serve --port 8080 --token my-token
java -cp build/classes idroid.control.Main serve --port 8080 --host 192.168.1.10 --token my-token
```

`--port <tcp-port>` sets the TCP port (default `8080`; `0` asks the operating
system for a free port and prints the actual port). `--host <address>` sets the
bind address (default `127.0.0.1`); see the `--host` subsection below.
`--serial <device>` selects the serial device instead of the simulator.
`--timeout-ms <milliseconds>` sets the reply deadline for the serial link
(default 2000, range 1 to 60000 inclusive) and is reported by `GET /api/health`
as `timeoutMs`. A bad value is a usage error: one stderr line naming the
option and the accepted range, exit code 2, and no socket is bound.
`--watchdog-ms <milliseconds>` is an opt-in idle guard on a running routine:
default `0` (off), allowed range 0 to 600000 inclusive. A non-numeric,
empty, missing, repeated or out-of-range value is a usage error: one stderr
line naming the option and the accepted range, exit code 2, and no socket is
bound. While a `POST /api/run` is in progress and the guard is on, the server
measures the time since the last request that passed authentication on any
`/api/*` endpoint. If that silence reaches `--watchdog-ms`, the run stops
through the same cooperative stop flag as `POST /api/halt`; the run response
reports `"stopped":true` and `"stopReason":"watchdog"`, the server stays
alive, the link stays open and the halted state is not set, so a later
`POST /api/send` still works. An HTTP 401 response does not count as activity
and does not reset the timer. No run in progress means no timer. `GET
/api/health` reports `watchdogMs`, `watchdogArmed` and `keepaliveMs`.
`keepaliveMs` is computed once in Java: `0` when the guard is off, otherwise
`max(50, watchdogMs / 3)` with integer division. For `watchdogMs >= 3000` this
keeps the earlier one-third interval; values below 150 ms use the 50 ms
minimum. The page reads `keepaliveMs` from health and does not compute the
interval itself. With the built jar, the old fixed 1000 ms page interval
failed to keep a 500 ms guard run alive, and at 1000 ms it was only just
inside the guard; the Java value gives 166 ms for 500 ms and 333 ms for
1000 ms. The server prints the
listening address at start and one line per request:

```text
Listening on http://127.0.0.1:8080
GET / -> 200
GET /api/health -> 200
GET /api/doctor -> 200
GET /api/commands -> 200
GET /api/scripts -> 200
POST /api/send -> 200
POST /api/run -> 200
POST /api/reconnect -> 200
```

The server uses a worker thread pool so `/api/halt`, `/api/resume`,
`/api/health` and the read-only endpoints answer while a routine runs. Link
operations are still serialized with a lock, so two writes never interleave on
the link. API responses are JSON (JavaScript Object Notation) with
`Content-Type: application/json`, except `GET /api/doctor`, which uses
`Content-Type: application/json; charset=utf-8`; `GET /` returns the HTML page with
`Content-Type: text/html; charset=utf-8`.

### Reach the page from a phone with `--host`

`serve` binds to `127.0.0.1` by default. `--host <address>` chooses another
address, for example the PC's local network address:

```sh
java -cp build/classes idroid.control.Main serve --host 192.168.1.10 --port 8080 --token my-token
```

The value must resolve through `InetAddress.getByName`. A missing or empty
value, a value with spaces, or an address that cannot be resolved is a usage
error: one line on stderr, exit code 2, before any socket is bound.
`--host 127.0.0.1` (explicit or the default) keeps the loopback-only
behaviour, including HTTP 403 for non-loopback clients. When bound to a
non-loopback address, the server accepts clients that arrive on that interface
and prints a startup line naming the address a phone can open, for example
`Listening on http://192.168.1.10:8080`. A non-loopback bind also prints one
warning line: the token travels unencrypted on the local network, and the
bridge is still not a security boundary.

Fail closed: a resolved address that is not a loopback address and no token
configured (`--token` or `IDROID_TOKEN`) is refused with one line on stderr
saying that address needs a token, exit code 1, and no socket is bound. With a
non-loopback address, configure a token; the token check stays on every
`/api/` request as described above. Exit code 1 also covers bind and serial
open failures; exit code 2 covers wrong usage, including bad `--host` values.

`bash tools/check_host_smoke.sh` binds the built jar to a real non-loopback
IPv4 address and to IPv6 loopback `::1`, and checks the token rule there. No
test or real run needs root or opens the page from a real phone. The network
path between a phone and a PC, firewall rules, a real phone, and the token
warning display on a phone are untested.

### The page: `GET /`

Open the address the server prints (`http://127.0.0.1:8080/` by default) in a
browser on the same machine after starting `serve`. With a non-loopback
`--host` and a token, open the printed address from a phone on the local
network.
This is a plain test surface, not a finished product. The page is one
self-contained HTML (Hypertext Markup Language) document: all CSS (Cascading
Style Sheets) and JavaScript are inline, and it loads no external resource,
font, image or web address.

What each control does:

- The status line at the top loads `GET /api/health` and shows the mode
  (`simulator` or `serial`), the frame count (`main`), the halted state and the
  running routine when there is one. It refreshes after every send or routine
  run and is polled about once per second, so a halt started in another tab
  appears on the page. With `--watchdog-ms` above 0, during a run the page
  stops that one-second poll and sends a keepalive `GET /api/health` every
  `keepaliveMs` milliseconds reported by the server (`0` when the guard is off;
  otherwise `max(50, watchdogMs / 3)`), then stops the pings when the run ends.
  With the guard off, the page keeps its one-second poll as before.
- The Environment panel has a `Check environment` button that calls
  `GET /api/doctor` with the same in-memory token handling as the other calls.
  It shows one line per check with the status in front (`OK` normal, `WARN` on
  the pale yellow the page already uses for Resume, `FAIL` on the pale red and
  dark red the page already uses for errors), then the closing count line
  `Doctor: N ok, N warn, N fail`. If the request fails, it shows the HTTP
  status, for example `HTTP 401`.
- Next to `Check environment` is a `Reconnect` button that calls
  `POST /api/reconnect` with the same token handling. The button is disabled
  while the request is in flight. One status line shows `Reconnecting...`, then
  `Reconnect: connected` on success or
  `Reconnect failed: HTTP <status> <error>` on failure, and health refreshes
  afterwards. The rest of the page stays usable if reconnect fails.
- A full-width STOP button stays visible at the top. One tap calls
  `POST /api/halt`. While the bridge is halted the page shows that state
  clearly and greys out the command, routine and hex controls. A Resume button
  appears while halted; the first tap only arms it and a second tap confirms
  and calls `POST /api/resume`. A frame already written to the link cannot be
  recalled, and a moving robot still needs the power switch as its panic stop.
- The command buttons are created at load time from `GET /api/commands`: one
  button for each of the eight commands, showing the command name and its
  three frame bytes. Pressing one sends `POST /api/send` with
  `{"command":"<command-name>"}`.
- The routine buttons are created at load time from `GET /api/scripts`: one
  button for each routine file in the `scripts/` folder next to `control/pc`
  (the repository root `scripts/` folder when you start `serve` from
  `control/pc`). Pressing one sends `POST /api/run` with
  `{"name":"<file-name>"}` and uses the default pause of 300 ms between
  frames. The example `scripts/demo.txt` plays `STAND_UP`, `HEAD_PAN_LEFT`,
  `HEAD_PAN_RIGHT`, `SIT_DOWN`.
- The raw hex (hexadecimal) text field and the `Send hex frame` button send
  `POST /api/send` with `{"hex":"<value>"}`. They accept the same hex forms as
  the rest of the tool. Pressing Enter in the field also sends.
- The result log appends one line for each send: time, command (or `raw hex`),
  the frame sent and the reply (`ok 21`, `err 20` or `timeout`). A routine run
  appends time, `routine <name>`, and the result
  `frames: N | sent: N | failed: N | status: ok|failed`, with
  `| stopped: true` added when a halt ended the routine early. A rejected
  request appends an error line.
- The `Clear log` button clears the result log.
- When a token is configured, the first API call gets HTTP 401 and the page
  shows a password-type token field. The page keeps the token in a JavaScript
  variable in memory only, clears the field after use, and sends
  `X-Auth-Token` on every API call. It never puts the token in the URL or in
  the page source.
- The layout is one column with large tap targets for a narrow phone screen.
  The page works with no network access beyond the local bridge.

By default the page is local only. The server binds to `127.0.0.1` only unless
`--host` asks for another address; a non-loopback `--host` needs a token. On
loopback the token is optional: without `--token` or `IDROID_TOKEN` any local
process or user on the same machine can send commands while the server runs.
Any local process can read the environment variable `IDROID_TOKEN`, and the
token is not protection against a local attacker with the same user account;
it is not a security boundary. On a non-loopback bind the token travels
unencrypted on the local network and the bridge is still not a security
boundary. Do not expose the page or the bridge through a proxy, tunnel or port
forward. Without `--serial`,
the page sends to the offline simulator; with `--serial`, the same
real-hardware caveats apply.

### `GET /api/health`

```sh
curl -s http://127.0.0.1:8080/api/health
```

Exact output on a fresh simulator server:

```json
{"ok":true,"mode":"simulator","main":0,"halted":false,"running":null,"timeoutMs":2000,"watchdogMs":0,"watchdogArmed":false,"keepaliveMs":0}
```

`mode` is `simulator` or `serial`. `main` is the number of valid frames the
bridge has sent since it started; it goes up for each send the bridge
attempts, including an `err` or `timeout` reply, and for each frame sent by a
routine run. `halted` is `true` while the bridge is halted. `running` is the
name of the routine currently running, or `null` when no routine is running.
`timeoutMs` is the configured reply deadline in milliseconds (`--timeout-ms`,
default `2000`). With the offline simulator the value is accepted and stored
and reported here even though the simulator answers at once. `watchdogMs` is
the configured idle guard value in milliseconds (`--watchdog-ms`, default `0`
for off). `watchdogArmed` is `true` only while a routine run is in progress
with the guard on; it is `false` when no run is active or the guard is off.
`keepaliveMs` is the page keepalive interval in milliseconds computed by the
server: `0` when the guard is off, otherwise `max(50, watchdogMs / 3)` with
integer division (for example `500` gives `166`, `1000` gives `333`, `2000`
gives `666`, `3000` gives `1000` and `600000` gives `200000`).

### `GET /api/doctor`

```sh
curl -s http://127.0.0.1:8080/api/doctor
```

This endpoint uses the same token header and loopback rules as the other
`/api/` endpoints. It answers HTTP 200 with
`Content-Type: application/json; charset=utf-8` and the body from
`Doctor.toJson`: `exitCode`, `ok`, `warn`, `fail` and an ordered `checks` array
of `{name,status,detail}` objects with names `java`, `platform`, `device`,
`bridge_port`, `token` and `jar`. Values come from the running machine and
bridge: Java runtime, OS name and architecture, the device path given with
`--serial` or the discovered candidates when there is none, whether a token is
set (never its value), whether `control/pc/build/idroid-control.jar` exists,
and the bridge port. Because the server holds its own port, the port check in
this endpoint prints `OK bridge port: held by this server` instead of probing a
new bind. The doctor mode cannot prove a real RFCOMM link works; it only shows
that the path and permissions look right.

### `GET /api/commands`

```sh
curl -s http://127.0.0.1:8080/api/commands
```

Exact output:

```json
[{"name":"GO_FORWARD","frame":"13 41 01","module":"Base"},{"name":"STAND_UP","frame":"13 49 04","module":"Base"},{"name":"SIT_DOWN","frame":"13 49 08","module":"Base"},{"name":"HEAD_PAN_LEFT","frame":"13 24 01","module":"Head"},{"name":"HEAD_PAN_RIGHT","frame":"13 23 01","module":"Head"},{"name":"HEAD_TILT_UP","frame":"13 21 01","module":"Head"},{"name":"HEAD_TILT_DOWN","frame":"13 22 01","module":"Head"},{"name":"ARM_MOVE","frame":"13 81 01","module":"Arms"}]
```

Frames use the same uppercase, space-separated hex format as the rest of the
tool.

### `GET /api/scripts`

```sh
curl -s http://127.0.0.1:8080/api/scripts
```

Exact output with the example routine:

```json
["demo.txt"]
```

This returns the sorted JSON list of routine file names in the `scripts/`
folder next to `control/pc` (repository root). The bridge looks for that
folder from its working directory as `scripts`, then `../scripts`, then
`../../scripts`; when started from `control/pc`, the last one is the repository
root `scripts/` folder. Only regular files inside that folder are listed;
symbolic links that point outside the folder are skipped. If the folder is
missing or cannot be read, the list is empty. A routine name is the exact file
name, including the extension.

### Routines folder and `POST /api/run`

Routines are plain-text script files in `scripts/` next to `control/pc`, one
frame per line in the format `ScriptRunner` parses for `run`: a catalog
command name or a raw `InternalWrite1` frame in hex. Blank lines and lines
starting with `#` are ignored. The repository includes `scripts/demo.txt` with
four lines:

```text
STAND_UP
HEAD_PAN_LEFT
HEAD_PAN_RIGHT
SIT_DOWN
```

Play the example routine with the default pause of 300 ms between frames:

```sh
curl -s -X POST -H 'Content-Type: application/json' -d '{"name":"demo.txt"}' http://127.0.0.1:8080/api/run
```

Exact output:

```json
{"name":"demo.txt","frames":4,"sent":4,"failed":0,"status":"ok"}
```

`delayMs` is optional: an integer number of milliseconds from 0 to 5000,
default 300. The pause is between frames, so a four-frame routine has three
pauses. The body must contain `name` as a string and may contain `delayMs` as
an integer; any other field or type returns HTTP 400. A name with `..`, `/` or
`\`, an empty name, an unknown name, or a resolved path that leaves `scripts/`
(including through a symbolic link) returns HTTP 400 before the bridge reads a
file or sends a frame. Bad JSON returns HTTP 400 too.

The bridge runs the routine through the existing `ScriptRunner` on the same
link and with the same one-request-at-a-time guard as `/api/send`. It stops at
the first `InternalWriteErr` reply, timeout or malformed line. `frames` is the
number of nonblank, non-comment script lines; `sent` is the number of frames
sent; `failed` is the number of Err replies and timeouts, or 1 when the runner
stops with no reply error; `status` is `ok` when the run finishes cleanly and
`failed` otherwise. A valid run returns HTTP 200 even when `status` is
`failed`, because the bridge worked. `main` in `/api/health` goes up by
`sent`. When `POST /api/halt` stops the routine before its next frame, the
response keeps these fields and adds `"stopped":true`; a frame already being
written finishes normally and is not interrupted. With `--watchdog-ms` on,
when no authenticated `/api/*` request arrives for that long during the run,
the guard stops it through the same cooperative stop flag and the response
keeps the fields and adds both `"stopped":true` and
`"stopReason":"watchdog"`. Observed HTTP 200 body for `scripts/demo.txt` with
`delayMs` 1250 and `--watchdog-ms 1000`:

```json
{"name":"demo.txt","frames":4,"sent":1,"failed":1,"status":"failed","stopped":true,"stopReason":"watchdog"}
```

A manual halt does not add `stopReason`. After a guard stop the server stays
alive, the link stays open and `halted` stays `false`, so `POST /api/send`
answers HTTP 200. A request that arrives after the guard fired does not
restart the stopped run.

Only one routine can run at a time. A second `POST /api/run` that arrives while
a routine is running answers HTTP 409 with
`{"error":"routine already running: <name>"}`, where `<name>` is the routine
that is already running, and sends no frame. The bridge checks the running
slot before it waits for the link lock, so the second request is refused
immediately instead of queueing behind the first. Two scripts writing to one
serial link at once would interleave frames on the wire, so the bridge refuses
the second routine. The routine holds the link lock for its whole run, and the
first routine finishes normally with its response unchanged.

### `POST /api/halt` and `POST /api/resume`

Halt the bridge and ask a running routine to stop before its next frame:

```sh
curl -s -X POST http://127.0.0.1:8080/api/halt
```

Exact output:

```json
{"status":"halted"}
```

`POST /api/halt` takes no body and answers HTTP 200 even when no routine is
running. It enters the halted state and sets the cooperative stop flag checked
by `ScriptRunner` before every frame; the pause between frames is split into
steps of at most 100 ms so a stop during a pause acts quickly. The stop does
not interrupt a frame already being written to the link and cannot recall it.

Resume the bridge:

```sh
curl -s -X POST http://127.0.0.1:8080/api/resume
```

Exact output:

```json
{"status":"ok"}
```

`POST /api/resume` takes no body, clears the halted state and answers HTTP 200.
Nothing else re-arms the bridge: only `/api/resume` clears the halted state.

While halted, `POST /api/send`, `POST /api/run` and `POST /api/reconnect`
answer HTTP 409 with `{"error":"halted"}`, send no frame and write no
command-log line. `GET /api/health`, `GET /api/doctor`, `GET /api/commands`,
`GET /api/scripts`, `GET /api/log` and `GET /` keep working. When a token is
configured, these endpoints require `X-Auth-Token` like the other `/api/`
endpoints and answer HTTP 401 without it.

The emergency stop only blocks future frames from the bridge. A panic stop of
a moving robot is still the power switch.

### `POST /api/reconnect`

Close the current link and open it again on the same device path and timeout
the server started with:

```sh
curl -s -X POST http://127.0.0.1:8080/api/reconnect
```

Exact output:

```json
{"connected":true}
```

`POST /api/reconnect` takes no body. It holds the same link lock as send and
run, closes the current link, opens a new one and swaps it into the session, so
commands sent after a reconnect go out on the new link. In simulator mode it
opens a fresh `SimulatedLink`. With `--serial`, it calls
`StreamLink.openSerial` with the `--serial` path and `--timeout-ms` value the
server started with; if no serial path is configured, it fails. No sleep loops
or polling are used, and `RobotSession.write` stays synchronized.

Status codes:

- HTTP 200 with `{"connected":true}` when the new link opens.
- HTTP 502 with `{"connected":false,"error":"..."}` when opening the link
  fails. The old link stays closed, the error text names the cause, the server
  keeps running and writes no stack trace. Read-only endpoints and the page
  keep answering, while `POST /api/send` returns HTTP 500 with an error object
  on the closed link until a later reconnect succeeds.
- HTTP 409 with `{"error":"halted"}` while the bridge is halted, like
  `/api/send`.
- HTTP 400 with `{"error":"..."}` on a wrong method.
- HTTP 401 with `{"error":"unauthorized"}` when a token is configured and
  `X-Auth-Token` is missing or wrong, and HTTP 403 for a non-loopback client on
  a loopback bind, like every `/api/` route.

### `POST /api/send`

Send a catalog command:

```sh
curl -s -X POST -H 'Content-Type: application/json' -d '{"command":"GO_FORWARD"}' http://127.0.0.1:8080/api/send
```

Exact output:

```json
{"sent":"13 41 01","reply":"21","status":"ok"}
```

Send a raw three-byte `InternalWrite1` frame in hex:

```sh
curl -s -X POST -H 'Content-Type: application/json' -d '{"hex":"13 49 04"}' http://127.0.0.1:8080/api/send
```

Exact output:

```json
{"sent":"13 49 04","reply":"21","status":"ok"}
```

The request body must contain exactly one of `command` or `hex`. `sent` is
the frame in uppercase, space-separated hex. `reply` is `21` for
`InternalWriteOk`, `20` for `InternalWriteErr`, or an empty string on timeout.
`status` is `ok`, `err` or `timeout`.

- An `InternalWriteOk` reply returns HTTP 200 with `"status":"ok"`.
- An `InternalWriteErr` reply returns HTTP 200 with `"status":"err"`, because
  the bridge worked even though the robot refused the write.
- A read timeout returns HTTP 200 with `"reply":""` and `"status":"timeout"`.
- Bad JSON, an unknown command, a frame that is not three bytes, a wrong
  method or a body that is not exactly one of `command` or `hex` returns HTTP
  400 with `{"error":"..."}` and sends no frame.

For example, an unknown command returns HTTP 400:

```sh
curl -s -X POST -H 'Content-Type: application/json' -d '{"command":"NOPE"}' http://127.0.0.1:8080/api/send
```

Exact output:

```json
{"error":"unknown command: NOPE; available commands: GO_FORWARD, STAND_UP, SIT_DOWN, HEAD_PAN_LEFT, HEAD_PAN_RIGHT, HEAD_TILT_UP, HEAD_TILT_DOWN, ARM_MOVE"}
```

### `GET /api/log`

Read the command log (requires `--log <file>` at startup):

```sh
curl -s 'http://127.0.0.1:8080/api/log?limit=5'
```

Without `limit`, the endpoint returns the last 50 entries as a JSON array.
`limit` must be a non-negative integer; `limit=0` returns HTTP 200 with `[]`.
A negative value or any other value that is not a non-negative integer returns
HTTP 400 with `{"error":"limit must be a non-negative integer"}`. A value
above 500 is clamped to 500, so `limit=501` returns HTTP 200 with at most the
last 500 entries. A repeated `limit` returns HTTP 400 with
`{"error":"limit given more than once"}`. A missing log file returns `[]`. If
no log is configured, `GET /api/log` answers HTTP 404 with
`{"error":"command log is off"}`. Each array element is one JSON object from
the command log in file order; a bad `limit` sends nothing.

### Security and scope

- By default the server binds to `127.0.0.1` only and refuses requests whose
  remote address is not the loopback interface with HTTP 403. `--host <address>`
  can bind another address; a non-loopback address requires a token and accepts
  clients arriving on that interface. With `--host 127.0.0.1` or the default,
  the loopback-only rule is unchanged.
- Authentication is a shared-secret token with `--token <value>` or
  `IDROID_TOKEN`; it is optional on loopback, and required for a non-loopback
  `--host`. On loopback without it any local process or user on the same
  machine can send commands while the server runs. With a token, every API
  request needs `X-Auth-Token` and a missing or wrong header gets HTTP 401.
  Any local process can read `IDROID_TOKEN`, and the token is not protection
  against a local attacker with the same user account. On a non-loopback bind
  the token travels unencrypted on the local network and the bridge is still
  not a security boundary.
- The routine endpoints read only regular files inside the local `scripts/`
  folder. The client supplies a file name, never a path.
- The bridge is a local convenience, not a security boundary. Do not expose it
  through a proxy, tunnel or port forward to another machine. It uses no TLS.
- Without `--serial`, every command goes to the offline simulator, which
  encodes our reading of the protocol and has never been compared with a real
  robot. With `--serial`, the same real-hardware caveats as `send` apply: the
  serial device must already be paired and bound, and the bridge has not been
  tried on real hardware.
- `serve` runs until stopped (Ctrl+C). A bind failure, serial open failure or
  a non-loopback `--host` without a token exits with code 1; wrong usage,
  including a missing, empty, space-containing or unresolvable `--host` or a
  bad `--timeout-ms` or `--watchdog-ms` value, exits with code 2.

## HTTP bridge smoke test

`bash tools/check_bridge_smoke.sh` starts the built jar and talks real HTTP to
its bridge. It needs only JDK 17 and `curl`. When `curl` or `java` is missing,
it prints one `OK skip` line and exits 0. Run it from the repository root (or
any directory):

```sh
bash tools/check_bridge_smoke.sh
```

The script runs `bash tools/build_control.sh` and uses
`control/pc/build/idroid-control.jar`. It starts
`java -jar control/pc/build/idroid-control.jar serve --port 0 --token smoke-token-123 --log <temporary file>`
in the background with stdout and stderr in a temporary directory, polls the
`Listening on http://127.0.0.1:PORT` line at most 100 times at 100 ms
intervals, and stops with the captured output if the line never appears. It
uses an ephemeral port on `127.0.0.1` only. `--log` turns on the command log so
`GET /api/log?limit=2` can return the two successful writes; without `--log`
the bridge answers HTTP 404 with `{"error":"command log is off"}`.

Each request uses `curl -s -o body -w '%{http_code}'`. The script prints one
`OK` line per check, ends with `Smoke: 14 ok, 0 failed`, and stops on the first
failure with the request, the expected result, the actual HTTP code and the
actual body. It always stops the server in an exit trap with `kill` and `wait`
and removes the temporary directory. The 14 checks cover:

- `GET /api/health` with no token and with a wrong token: HTTP 401 with
  `{"error":"unauthorized"}` both times.
- `GET /api/health` with `X-Auth-Token: smoke-token-123`: HTTP 200 with the
  health JSON (`ok`, `mode`, `main`, `halted`, `running`, `timeoutMs`,
  `watchdogMs`, `watchdogArmed`, `keepaliveMs`).
- `POST /api/send` with `{"command":"GO_FORWARD"}` and the token: HTTP 200 with
  `{"sent":"13 41 01","reply":"21","status":"ok"}`, the `InternalWriteOk`
  reply from the offline simulator.
- `GET /api/commands`: HTTP 200 and the list contains `GO_FORWARD`.
- `POST /api/halt`: HTTP 200; `POST /api/send` with `{"hex":"13 49 04"}` while
  halted: HTTP 409 with `{"error":"halted"}`; `POST /api/resume`: HTTP 200;
  `POST /api/send` with the same frame again: HTTP 200.
- `POST /api/reconnect`: HTTP 200 with `{"connected":true}`.
- `GET /api/doctor`: HTTP 200 and a `checks` key.
- `GET /` with no token: HTTP 200 and the page markup.
- `POST /api/send` with the malformed frame `{"hex":"13 41"}`: HTTP 400 with
  `{"error":"frame too short: InternalWrite1 needs exactly 3 bytes, got 2 (13 41)"}`.
- `GET /api/log?limit=2` after the writes: HTTP 200 and the two entries.

The smoke test proves that the built jar starts, serves the bridge over real
loopback HTTP with the token, and answers with the simulator. It does not open
a real serial device or RFCOMM link, contact a real robot, bind a non-loopback
address or drive a real browser or phone.

## Serial smoke test

`bash tools/check_serial_smoke.sh` tests the built jar against a real
operating-system device node, with no serial hardware. It needs Python 3,
JDK 17 and `curl`. When `python3`, `java` or `curl` is missing, it prints one
`OK skip` line and exits 0. Run it from the repository root (or any directory):

```sh
bash tools/check_serial_smoke.sh
```

The script runs `bash tools/build_control.sh` and uses
`control/pc/build/idroid-control.jar`. A Python helper uses the standard `pty`
module to create a pseudo-terminal pair, prints the slave path from
`os.ttyname(slave_fd)` (for example `/dev/pts/3`), and keeps both ends open.
It plays a fake robot: it reads the 3-byte `InternalWrite1` frame (ChunkType
19 decimal, hex `0x13`), checks that the frame is `13 41 01` (`GO_FORWARD`),
and in `reply` mode answers after a short delay with the single byte `0x15`
(`InternalWriteOk`, 21); in `silent` mode it reads the frame and never answers.
For the bridge proofs it has a `bridge <mode-file>` mode: it stays on the same
pty pair and reads 3-byte frames in a loop, answering each with `0x15` while
the mode file says `reply` and staying silent while it says `silent`. The CLI
`send` mode uses the existing `encode:<command>` and `--port <device>` options;
the bridge proofs use the existing `serve --serial <device>`, `--timeout-ms`,
`--token`, `--port`, `--host` and `--log` options and the existing
`POST /api/run` `delayMs` option, with their current defaults. No option was
added to `serve`, `send` or `run`.

The script prints one `OK` line per check, ends with
`Serial smoke: 24 ok, 0 failed`, and stops on the first failure with the
command, the expected result, the actual result and the output. The bridge
checks also print the command, expected result and actual result under each
`OK` line. An exit trap always stops the background HTTP server, the Python
helper and any background request with `kill` and `wait`, and removes the
temporary directory. The 24 checks cover:

- `send encode:GO_FORWARD --port <pty> --timeout-ms 3000`: exit 0 with
  `Bytes sent: 13 41 01`, `Reply frame: 15` and `Reply: InternalWriteOk`
  against the reply-mode fake robot.
- The pty path is a character device node readable and writable by the current
  user, and `send` opens it without `sudo`.
- `send encode:GO_FORWARD --port <pty> --timeout-ms 500`: non-zero exit with
  `timeout: no reply after waiting 500 ms; sent 13 41 01` against the silent
  fake robot, finishing under 5 seconds.
- `send encode:GO_FORWARD --port /nonexistent/device`: non-zero exit with
  `Error: cannot open serial device /nonexistent/device: ...` and no stack
  trace.
- `POST /api/send {"command":"GO_FORWARD"}` through
  `serve --host 127.0.0.1 --port 0 --serial <pty> --timeout-ms 500 --token <random> --log <temporary file>`:
  HTTP 200 with `{"sent":"13 41 01","reply":"21","status":"ok"}` from the
  answering fake robot over the real device node.
- With the fake robot switched to `silent`,
  `POST /api/send {"command":"GO_FORWARD"}` returns HTTP 200 with
  `{"sent":"13 41 01","reply":"","status":"timeout"}` after the 500 ms
  deadline.
- `POST /api/reconnect` while the fake robot is silent returns HTTP 200 with
  `{"connected":true}`.
- `GET /api/health` after reconnect returns HTTP 200 and reports `"ok":true`,
  `"mode":"serial"` and `"timeoutMs":500`, so the server stays alive.
- The same pty path stays a character device, the fake robot stays running and
  its stderr is empty across reconnect; the server is never restarted and the
  device path never changes.
- After the fake robot switches back to `reply`,
  `POST /api/send {"command":"GO_FORWARD"}` returns HTTP 200 with
  `{"sent":"13 41 01","reply":"21","status":"ok"}` on the same device path.
- `POST /api/run` for `scripts/demo.txt` with `delayMs` 1000 starts over the
  serial device; once health shows `"running":"demo.txt"` and the log has the
  first answered frame, `POST /api/halt` returns HTTP 200 with
  `{"status":"halted"}`.
- The halted run's own HTTP 200 response keeps `"frames":4` and adds
  `"stopped":true` and `"status":"failed"`, with `"sent"` between 1 and 3, so
  the halt stopped the run before its next frame.
- `GET /api/health` after the halted run returns HTTP 200 with `"halted":true`
  and `"running":null`.
- `POST /api/send {"command":"GO_FORWARD"}` while halted returns HTTP 409 with
  `{"error":"halted"}` and sends no frame.
- `POST /api/resume` returns HTTP 200 with `{"status":"ok"}`.
- `POST /api/send {"command":"GO_FORWARD"}` after resume returns HTTP 200 with
  `{"sent":"13 41 01","reply":"21","status":"ok"}` over the same serial
  device.
- Device disappearance, on a fresh serial server started with `--log`: one
  baseline `POST /api/send {"command":"GO_FORWARD"}` returns HTTP 200 with
  `{"sent":"13 41 01","reply":"21","status":"ok"}` well within the hard
  `curl --max-time 5` limit and the 5000 ms elapsed check.
- The fake robot process is killed, so its exit closes the pty master side and
  the `/dev/pts/N` node no longer exists, while the same server process keeps
  running (the server is not restarted).
- `POST /api/send {"command":"GO_FORWARD"}` after the device disappears
  returns HTTP 500 with
  `{"error":"I/O error while sending command bytes 13 41 01: Input/output error"}`
  in well under the 5000 ms limit. This is a clean I/O error, not a silent
  timeout, and the server process stays alive.
- `GET /api/health` after that failed send returns HTTP 200 with `"ok":true`,
  `"mode":"serial"`, `"halted":false`, `"running":null` and `"timeoutMs":500`,
  so the server is alive.
- `POST /api/reconnect` returns HTTP 502 with
  `{"connected":false,"error":"/dev/pts/N (No such file or directory)"}`, the
  path that disappeared.
- `GET /api/health` after the failed reconnect still returns HTTP 200 with the
  same alive fields.
- `POST /api/send {"command":"GO_FORWARD"}` after the failed reconnect returns
  HTTP 500 with `{"error":"link is closed; cannot send frame 13 41 01"}` in
  well under the 5000 ms limit, and the server stays alive.
- The temporary `--log` file holds exactly three single-line JSON objects, one
  per physical line: the baseline reply `15`, the vanished-device I/O error
  and the closed-link error. The script parses each line with Python
  `json.loads` and checks the UTC timestamp, command, bytes and error text, so
  no line is broken or split.

The serial smoke test proves that `StreamLink.openSerial` opens a real
operating-system character device node from the current user, writes a frame
and reads the reply byte, and that the timeout deadline and missing-path error
work in the built jar. It also proves, with the real jar over the same
pseudo-terminal device node and a loopback HTTP bridge, that `serve --serial`
times out when the fake robot stops answering, that `POST /api/reconnect`
reopens the same path and returns `{"connected":true}` while the server stays
alive, that a later send works once the fake robot answers again, and that
`POST /api/halt` during a real serial routine stops it with `"stopped":true`,
health reports `"halted":true`, send is refused with HTTP 409 and resume lets
the next send succeed. It also proves what happens when the device disappears
under a running serial server: after the fake robot is killed and the pty node
is gone, the next `POST /api/send` returns HTTP 500 with a clean I/O error
(not a silent timeout) and leaves the server alive, `GET /api/health` still
returns HTTP 200, `POST /api/reconnect` returns HTTP 502 with `connected:false`
naming the missing path, a following `POST /api/send` returns HTTP 500 with
the closed-link error, and each failed send appears in the `--log` file as one
well-formed JSON line. It does not prove real RFCOMM over Bluetooth, a real
`/dev/tty.*` device on macOS, a real Bluetooth adapter, a real pulled cable or
crashed Bluetooth driver, removal of a real serial device on real drivers,
real robot timing, or real hardware failure behavior; no real serial adapter
or robot was used.

## Host smoke test

`bash tools/check_host_smoke.sh` starts the built jar on a real network
address and checks the token rule there. It needs JDK 17 and `curl`. If the jar
is missing, the script builds it with `bash tools/build_control.sh`. When
`java` or `curl` is missing, it prints one `OK skip` line and exits 0; when no
non-loopback IPv4 address is available, it prints one `OK skip` line naming
that reason and exits 0. Run it from the repository root (or any directory):

```sh
bash tools/check_host_smoke.sh
```

The script picks the first usable non-loopback IPv4 address from
`hostname -I` (falling back to `ip -4 addr`). It starts
`java -jar control/pc/build/idroid-control.jar serve --host <address> --port 0 --token <random> --log <temporary file>`,
reads the printed `Listening on http://...:PORT` line, and uses an ephemeral
port. `--log` turns on the command log. For the IPv4 address and again for
IPv6 loopback `::1` when available, it checks: `GET /api/health` with no token
gives HTTP 401; `GET /api/health` with the right `X-Auth-Token` gives HTTP 200;
`GET /` without a token gives HTTP 200; and `GET /api/commands` with the token
gives HTTP 200. Without any `--token` (and with `IDROID_TOKEN` unset) the same
`--host <address>` must exit 1 with the refusal line and no listening line.
`--host not-an-address` must exit 2 with the resolution error. If IPv6 `::1` is
unavailable, one `OK skip` line says so. The script prints one `OK` line per
check, ends with `Host smoke: 12 ok, 0 failed` when IPv6 is available (7 checks
without it), and stops on the first failure with the command, the expected
result, the actual result and the captured output. An exit trap kills any
server it started and removes the temporary directory and log.

The host smoke test proves that the built jar binds a real non-loopback IPv4
address and IPv6 loopback `::1`, enforces the token on those bindings, refuses
a non-loopback bind without a token with exit 1, and rejects an unresolvable
host with exit 2. It does not prove the network path from a real phone on the
same network, firewall rules, a real Bluetooth adapter, or macOS behavior.

## Concurrency smoke test

`bash tools/check_concurrency_smoke.sh` starts the built jar and sends
overlapping HTTP requests. It needs JDK 17 and `curl`. When `java` or `curl` is
missing, it prints one `OK skip` line and exits 0. Run it from the repository
root (or any directory):

```sh
bash tools/check_concurrency_smoke.sh
```

The script runs `bash tools/build_control.sh` and uses
`control/pc/build/idroid-control.jar`. It starts
`java -jar control/pc/build/idroid-control.jar serve --host 127.0.0.1 --port 0 --token <random> --log <temporary file>`.
It uses `scripts/demo.txt` with `delayMs` 1000 (three pauses of one second) so
a run stays busy long enough for a second request and for a halt. It prints
one `OK` line per check, ends with `Concurrency smoke: 21 ok, 0 failed`, and
stops on the first failure with the command, the expected result, the actual
result and the output. An exit trap always kills the server with `kill` and
`wait` and removes the temporary directory and log. The 21 checks cover:

- `serve` starts on `127.0.0.1` with an ephemeral port, a token and `--log`.
- While the first `POST /api/run` is in flight, a second `POST /api/run`
  answers HTTP 409 with `{"error":"routine already running: demo.txt"}`.
  The first run then completes with all four frames, and the log has exactly
  its four entries; the refused run wrote no frame.
- `POST /api/halt` during a running routine answers HTTP 200, and the run's own
  response reports `"stopped":true` with `"status":"failed"` before all
  four frames. The log shows that the halted run stopped before writing all
  four frames.
- `GET /api/health` while halted reports `"halted":true` and `"running":null`.
  `POST /api/send` and `POST /api/run` while halted answer HTTP 409 with
  `{"error":"halted"}` and write no log entry. `POST /api/resume` answers
  HTTP 200, health reports `"halted":false`, and the next `POST /api/run`
  completes all four frames.
- Eight simultaneous `POST /api/send` requests for the eight catalog commands
  all answer HTTP 200 with the simulator reply `"reply":"21"`. `GET /api/log`
  then has exactly eight new entries; each entry is valid JSON with the exact
  3-byte frame, reply `"15"`, no interleaving or truncation, and the eight
  timestamps are in nondecreasing order.
- With 510 extra valid JSON Lines entries appended to the temporary log,
  `GET /api/log?limit=0` returns HTTP 200 with `[]`,
  `GET /api/log?limit=-1` returns HTTP 400 with
  `{"error":"limit must be a non-negative integer"}`, and
  `GET /api/log?limit=501` returns HTTP 200 clamped to the last 500 entries.

The concurrency smoke test proves that the built jar refuses a second routine
on the same link, stops a routine on halt and runs again after resume,
serialises eight simultaneous sends without interleaving or truncating log
entries, and matches the documented `/api/log` limit answers on loopback. It
uses the offline simulator only; it does not open a real serial device or
RFCOMM link, contact a real robot, or prove concurrent behaviour on real
hardware.

## Watchdog smoke test

`bash tools/check_watchdog_smoke.sh` tests the built jar's opt-in idle guard
with real loopback HTTP. It needs Python 3, JDK 17 and `curl`. When
`python3`, `java` or `curl` is missing, it prints one `OK skip` line and exits
0. Run it from the repository root (or any directory):

```sh
bash tools/check_watchdog_smoke.sh
```

The script runs `bash tools/build_control.sh` and uses
`control/pc/build/idroid-control.jar`. It starts
`java -jar control/pc/build/idroid-control.jar serve --host 127.0.0.1 --port 0 --token <random> --watchdog-ms 1000`,
and also starts fresh servers with `--watchdog-ms 500` and `--watchdog-ms 1000`
for the reported keepalive interval checks. It uses `scripts/demo.txt` with
`delayMs` 1250 (three pauses of 1250 ms). Every `curl` call uses `--max-time 5`.
It prints one `OK` line per check, ends with `Watchdog smoke: 16 ok, 0 failed`,
and stops on the first failure with the command, the expected result, the
actual result and the output. An exit trap kills any background `curl` and the
server with `kill` and `wait` and removes the temporary directory and log. The
16 checks cover:

- `GET /api/health` on the idle watchdog server answers HTTP 200 with
  `"watchdogMs":1000`, `"watchdogArmed":false` and `"keepaliveMs":333`.
- A `POST /api/run` with no further request is stopped by the guard in bounded
  time (observed about 1020 ms) and answers HTTP 200 with exactly
  `{"name":"demo.txt","frames":4,"sent":1,"failed":1,"status":"failed","stopped":true,"stopReason":"watchdog"}`.
- `GET /api/health` after that stop answers HTTP 200 with `"main":1`,
  `"halted":false`, `"running":null`, `"watchdogMs":1000`,
  `"watchdogArmed":false` and `"keepaliveMs":333`, so the server stays alive
  and the timer is disarmed.
- `POST /api/send` after the guard stop answers HTTP 200 with
  `{"sent":"13 41 01","reply":"21","status":"ok"}`, so halt is not left set.
- A `POST /api/run` with `GET /api/health` every 300 ms completes with HTTP 200
  and `{"name":"demo.txt","frames":4,"sent":4,"failed":0,"status":"ok"}`
  (not stopped), observed in about 4.0 s.
- A `GET /api/health` while that run is in progress answers HTTP 200 with
  `"watchdogMs":1000`, `"watchdogArmed":true`, `"keepaliveMs":333` and
  `"running":"demo.txt"`.
- A `POST /api/run` with wrong-token `GET /api/health` requests every 300 ms
  (HTTP 401 each) still stops by the guard with HTTP 200 and the same stopped
  body as the silent run.
- `GET /api/health` after that 401 run answers HTTP 200 with `"main":7`,
  `"halted":false`, `"running":null`, `"watchdogArmed":false` and
  `"keepaliveMs":333`.
- With no `--watchdog-ms` option, `GET /api/health` answers HTTP 200 with
  `"watchdogMs":0`, `"watchdogArmed":false` and `"keepaliveMs":0`.
- With the guard off, the same `POST /api/run` completes with HTTP 200 and
  `{"name":"demo.txt","frames":4,"sent":4,"failed":0,"status":"ok"}`,
  observed in about 3.8 s.
- On a `--watchdog-ms 500` server, `GET /api/health` answers HTTP 200 with
  `"watchdogMs":500`, `"watchdogArmed":false` and `"keepaliveMs":166`.
- On the `--watchdog-ms 500` server, authenticated pings every reported
  `keepaliveMs` (166 ms) complete the run with HTTP 200 and `status: ok`.
- On the `--watchdog-ms 500` server, a run with no request stops with
  `"stopped":true` and `"stopReason":"watchdog"`.
- On a `--watchdog-ms 1000` server, `GET /api/health` answers HTTP 200 with
  `"watchdogMs":1000`, `"watchdogArmed":false` and `"keepaliveMs":333`.
- On the `--watchdog-ms 1000` server, authenticated pings every reported
  `keepaliveMs` (333 ms) complete the run with HTTP 200 and `status: ok`.
- On the `--watchdog-ms 1000` server, a run with no request stops with
  `"stopped":true` and `"stopReason":"watchdog"`.

The watchdog smoke test proves the option and JSON behaviour with the built jar
over loopback HTTP and the offline simulator. It does not open a real serial
link, drive a real browser or phone, simulate a lost Wi-Fi connection or real
network path, or send to a real robot; the page keepalive script is also
executed under Node.js with a fake page by the page JavaScript smoke test, not
in a real browser.

## Page JavaScript smoke test

`bash tools/check_page_js_smoke.sh` runs the control page's inline JavaScript
from the real served page under Node.js. It needs Node.js (checked first with
`node --version`), Python 3, JDK 17 and `curl`. When `node`, `python3`, `java`
or `curl` is missing, it prints one `OK skip` line and exits 0. Run it from the
repository root (or any directory):

```sh
bash tools/check_page_js_smoke.sh
```

The script runs `bash tools/build_control.sh` and uses
`control/pc/build/idroid-control.jar`. It starts
`java -jar control/pc/build/idroid-control.jar serve --host 127.0.0.1 --port 0 --token <random> --log <temporary file>`,
asks the operating system for an ephemeral port, fetches `GET /` with `curl`
and the `X-Auth-Token` header, and extracts the inline `<script>` block from
the served HTML into a temporary file. It fails loudly when `GET /` is not
HTTP 200 or the HTML has no non-empty inline `<script>` block.

The extracted script runs under `node` with a minimal fake page supplied inside
the smoke script. `document.getElementById` and `document.querySelector` return
stub elements that record their state, text, children, event listeners and
clicks. A `fetch` stub records each request method, path, headers and body and
returns JSON chosen per path. `setInterval` and `setTimeout` record their
delays without firing. A `localStorage` stub records every write. The script
prints one `OK` line per check, with command, expected and actual values, ends
with `Page JS smoke: 7 ok, 0 failed`, and stops on the first failure. An exit
trap kills and waits for the server and removes the temporary directory. The
7 checks cover:

- With health answering `keepaliveMs: 0` and `running: "demo.txt"`, the page
  sets no keepalive timer.
- With health answering `keepaliveMs: 666`, `watchdogMs: 2000` and
  `running: "demo.txt"`, the page sets exactly one active timer at 666 ms.
  This catches a regression to `max(1000, watchdogMs / 3)`, which would use
  1000 ms.
- Setting `#hex-frame` to `13 41 01` and clicking `#hex-send` issues
  `POST /api/send` with the `X-Auth-Token` header and body
  `{"hex":"13 41 01"}`.
- Clicking `#stop-button` issues `POST /api/halt`.
- The first click on `#resume-button` while halted issues no request and
  changes its text to `Tap again to confirm Resume`.
- The second click on `#resume-button` issues `POST /api/resume`.
- The token never reaches `localStorage`; the stub records 0 writes.

The forced-failure mode uses one deliberately wrong expected value (667 ms
instead of 666 ms for the keepalive timer):

```sh
bash tools/check_page_js_smoke.sh --force-fail
```

It exits 1 with a clean `FAIL` block showing the command, expected and actual
values, and the exit trap still kills and waits for the server and removes the
temporary directory, leaving no orphan process. The workflow now enumerates
56 checks, including `Check control/pc page JavaScript smoke test`.

The page JavaScript smoke test proves that the inline script served by the real
jar can be extracted and executed under Node.js with a fake page, and that the
listed timers, requests, auth header, button states and storage writes happen.
It does not prove behaviour in a real browser's DOM and event loop: no browser
engine executes the page, no timer callback actually fires, no layout or CSS is
rendered, and `fetch` returns stubbed JSON instead of real HTTP. It does not
prove behaviour on a real phone, a real network, a lost Wi-Fi connection or a
real robot.

## Tests

From `control/pc`:

```sh
mkdir -p build/test-classes
javac --release 17 -cp build/classes -d build/test-classes test/idroid/control/*.java
java -cp build/classes:build/test-classes idroid.control.ProtocolTest
```

The test runner has 115 checks. It covers the eight commands and their
confidence, register limits (0-31), address limits (0-6), a wrong type byte,
frames that are too short or too long, the encode/decode round-trip,
malformed command-line input, the `InternalWriteOk` and `InternalWriteErr`
reply frames, the offline simulator, `StreamLink` over byte-array streams,
`RobotSession`, the `send` mode, the `run` script runner (clean run, Err stop,
`--keep-going`, comments and blank lines, malformed line, timeout, cooperative
stop flag before a frame and during a pause, and the CLI file mode), and the
local HTTP bridge on a loopback ephemeral port with the simulator (`serve`
usage, health including `halted` and `running`, command list, send by command
and hex, unknown command, two-byte hex, robot Err, bad JSON, wrong methods,
routine listing and run, unknown routine, bad routine name, bad routine JSON,
bad `delayMs`, a second `POST /api/run` while a slow fake-link routine runs
returning HTTP 409 with `{"error":"routine already running: demo.txt"}` with
health still naming the first routine and the first run finishing all four
frames, clean stop, halt during a slow fake-link routine stopping
before the next frame with `stopped:true`, send and run blocked while halted
with no log line, resume making send work again, halt with nothing running,
the `POST /api/reconnect` endpoint with token auth, and the HTML page at `GET /` with 200,
`text/html; charset=utf-8`, no `http://` or `https://` in the body, and the log, routines, hex, STOP, Resume, environment panel and reconnect button/status ids used by the inline script, and that the page references `/api/doctor` and `/api/reconnect`, disables the Reconnect button while its request is in flight, and styles the doctor status lines). The reconnect tests check that `RobotSession.swapLink` sends later writes to the new link while `write` stays synchronized, that simulator reconnect returns HTTP 200 with `{"connected":true}`, closes the old link and sends later commands on the new one, that a missing temporary serial path returns HTTP 502 with `{"connected":false,"error":"..."}`, names the path, writes no stack trace, keeps health and commands answering, makes send fail on the closed link and succeeds on a retry after the path is recreated, that reconnect while halted returns HTTP 409 `{"error":"halted"}` and works after resume, and that the endpoint answers HTTP 401 without the right token and HTTP 200 with it. The host
option tests check that `--host 127.0.0.1` and the default start and answer on
loopback, that bad `--host` values exit with code 2 and one stderr line, that
a non-loopback `--host` without a token exits with code 1 and binds nothing,
and the start decision, warning, URL and client rule helpers offline without
binding a non-loopback interface; `tools/check_host_smoke.sh` covers real
non-loopback IPv4 and IPv6 loopback bindings. The timeout option tests check that
`--timeout-ms` accepts 1, 1500 and 60000 in `send`, `run`, `replay` and
`serve`, that `/api/health` reports the configured `timeoutMs`, that bad
values (not a whole number, decimal, huge, 0, negative, above 60000, empty,
missing and repeated) exit with code 2 and one stderr line with no output and
no bound port, that `StreamLink.openSerial(path, timeout)` keeps the deadline
on a temporary file, and that a slow in-memory reply throws
`LinkTimeoutException` naming the configured deadline. The watchdog tests
check that `--watchdog-ms` accepts 0, 1000 and 600000, that a non-numeric,
decimal, huge, negative, above-600000, empty, missing or repeated value exits
with code 2 and one stderr line naming the option and range with no output and
no bound port, that `GET /api/health` reports `watchdogMs`, `watchdogArmed`
and `keepaliveMs` by default and during a run, that a routine with no further
request stops by the watchdog with `"stopped":true` and
`"stopReason":"watchdog"` and a later send still works, that authenticated
health requests keep a longer run alive, that HTTP 401 responses do not reset
the timer, that `HttpBridge.keepaliveMillis` returns the expected value at 0,
1, 149, 150, 151, 999, 1000, 1001, 2000, 3000 and 600000, and that the page
reads `keepaliveMs` from health and uses it without computing its own
interval. The doctor tests check
a clean environment (all `OK`, exit code 0), missing, unreadable, directory
and unwritable device paths (`FAIL`, exit code 1, with the failing property
named), the no-candidate `WARN` line, an occupied bridge port (`WARN`, exit
code 0), summary count agreement, that a set token value never appears in
output or JSON, `Doctor.toJson` clean order and counts, quote/backslash/tab
escaping, the default `PortProbe.state()` values and the `SELF` line
`OK bridge port: held by this server` with exit code 0, the CLI
`doctor --port <missing>` (`FAIL`, exit code 1), `doctor --bogus` (usage, exit
code 2), `doctor --json` single-line JSON with the same exit codes (including
`--json --port <missing>` and `--json --bogus`), and `GET /api/doctor` on a
tokenless loopback bridge (200, `application/json; charset=utf-8`, six checks,
`SELF` line) and with a token (401 without the header, 200 with it). No test
opens a real RFCOMM or serial hardware device, needs root or contacts a real
robot. The Java tests do not bind a non-loopback address; the serial smoke test
opens a Linux pseudo-terminal device node (`/dev/pts/...`) from the current
user, and the host smoke test binds a real non-loopback IPv4 address and IPv6
loopback `::1` from the current user. The concurrency smoke test uses the
built jar on loopback with the simulator. The watchdog smoke test uses the
built jar on loopback with the simulator and does not open a real serial link,
drive a real browser or phone, simulate a lost Wi-Fi connection or real
network path, or send to a real robot. The page JavaScript smoke test executes
the inline page script under Node.js with a fake page, stubbed `fetch` and
recorded timers, not in a real browser's DOM and event loop, on a real phone
or over a real network. None of the smoke tests uses real RFCOMM, macOS
`/dev/tty.*`, a Bluetooth adapter, a real robot or a real phone.
Reconnect is tested with the simulator, a temporary regular file and a Linux
pseudo-terminal device node (`/dev/pts/...`), not on a real RFCOMM device.

## Layout

```text
scripts/demo.txt        example routine played by serve and POST /api/run
control/pc/
  README.md
  src/idroid/control/   protocol model, command catalog, hex parser, link, simulator, script runner, HTTP bridge, session, doctor checks, CLI
  test/idroid/control/  dependency-free test runner
```

## License

All rights reserved.
