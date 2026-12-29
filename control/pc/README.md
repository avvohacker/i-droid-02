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
- One exchange sends one frame and reads one reply frame. The read deadline
  is 2000 ms by default (`StreamLink.DEFAULT_TIMEOUT_MILLIS`). On timeout the
  exchange fails with a `ProtocolException` naming the bytes sent and the
  milliseconds waited.
- Exchanges are strictly serialised: one write in flight at a time. A reply
  carries no address and no register, so the PC cannot match a late reply to
  a write. `RobotSession.write` and `StreamLink.exchange` are `synchronized`.
- If a read returns more than one byte, byte 0 is the reply for that exchange
  and the extra bytes stay in an internal pending buffer for the next
  exchange calls.
- The link does not check that the robot is an i-Droid 01 or that the other
  end understands chunk type 19.

### Offline simulator

Without `--port`, `send` and `run` use `SimulatedLink`, a deterministic fake
robot. `serve` also uses `SimulatedLink` when `--serial` is absent. A type 19 frame with an internal address 0-6 gets `InternalWriteOk`; a
type 19 frame with an internal address above 6 gets `InternalWriteErr`; any
other chunk type is rejected because the simulator answers only command
frames. `send --fail` makes exactly the next reply `InternalWriteErr`, then
normal behaviour resumes.

Caveat: this simulator encodes our reading of the protocol and has never been
compared with a real robot.

`send` examples, from `control/pc` after compiling:

```sh
java -cp build/classes idroid.control.Main send encode:STAND_UP
java -cp build/classes idroid.control.Main send hex:13 49 04
java -cp build/classes idroid.control.Main send hex:13 49 04 --fail
java -cp build/classes idroid.control.Main send hex:13 49 04 --port /dev/rfcomm0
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

Exit codes for `send`: 0 accepted, 1 refused or protocol or I/O error, 2 wrong
command-line usage.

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
  a stopped or malformed script run, or protocol or I/O error.
- `2`: wrong command-line usage.

Errors go to standard error and name the problem. For example:

```text
Error: frame too short: InternalWrite1 needs exactly 3 bytes, got 2 (13 41)
```

## Script runner: `run`

`run` plays a plain-text script through the same `RobotSession`/`Link` loop as
`send`. Without `--port` it uses the offline simulator (`SimulatedLink`). With
`--port <path>` it uses `StreamLink.openSerial(path)`, with the same pairing
and binding requirement as `send`.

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
```

The simulator caveat applies to every run without `--port`: this simulator
encodes our reading of the protocol and has never been compared with a real
robot. A real serial run has not been tested on hardware.

## Local HTTP bridge: `serve`

`serve` starts a local HTTP server on `127.0.0.1` only, so a browser or a
phone on the same machine can send commands without a serial terminal. It uses
`com.sun.net.httpserver.HttpServer` from the JDK module `jdk.httpserver`; no
external libraries are needed. Without `--serial` it uses the offline
simulator (`SimulatedLink`). With `--serial <device>` it uses that serial
device through `StreamLink.openSerial`, with the same pairing and binding
requirement as `send --port`.

An optional shared-secret token turns on the `X-Auth-Token` check on every
`/api/` request. Pass `--token <value>` or set the environment variable
`IDROID_TOKEN`; `--token` wins when both are set. Without either the bridge
stays open as before and prints one warning line at startup. With a token, a
missing or wrong `X-Auth-Token` header gets HTTP 401 with
`{"error":"unauthorized"}` and sends nothing. `GET /` stays open, and the
page asks for the token in a password-type field when an API call gets 401.

From `control/pc` after compiling:

```sh
java -cp build/classes idroid.control.Main serve
java -cp build/classes idroid.control.Main serve --port 8080
java -cp build/classes idroid.control.Main serve --port 8080 --serial /dev/rfcomm0
java -cp build/classes idroid.control.Main serve --port 8080 --token my-token
```

`--port <tcp-port>` sets the TCP port (default `8080`; `0` asks the operating
system for a free port and prints the actual port). `--serial <device>` selects
the serial device instead of the simulator. The server prints the listening
address at start and one line per request:

```text
Listening on http://127.0.0.1:8080
GET / -> 200
GET /api/health -> 200
GET /api/commands -> 200
GET /api/scripts -> 200
POST /api/send -> 200
POST /api/run -> 200
```

The server uses a worker thread pool so `/api/halt`, `/api/resume`,
`/api/health` and the read-only endpoints answer while a routine runs. Link
operations are still serialized with a lock, so two writes never interleave on
the link. API responses are JSON (JavaScript Object Notation) with
`Content-Type: application/json`; `GET /` returns the HTML page with
`Content-Type: text/html; charset=utf-8`.

### The page: `GET /`

Open `http://127.0.0.1:8080/` in a browser on the same machine after starting
`serve`. If `--port` uses another port, open the address the server prints.
This is a plain test surface, not a finished product. The page is one
self-contained HTML (Hypertext Markup Language) document: all CSS (Cascading
Style Sheets) and JavaScript are inline, and it loads no external resource,
font, image or web address.

What each control does:

- The status line at the top loads `GET /api/health` and shows the mode
  (`simulator` or `serial`), the frame count (`main`), the halted state and the
  running routine when there is one. It refreshes after every send or routine
  run and is polled about once per second, so a halt started in another tab
  appears on the page.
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

The page is local only. The server binds to `127.0.0.1` only. The token is
optional: without `--token` or `IDROID_TOKEN` any local process or user on the
same machine can send commands while the server runs. Any local process can
read the environment variable `IDROID_TOKEN`, and the token is not protection
against a local attacker with the same user account; it is not a security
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
{"ok":true,"mode":"simulator","main":0,"halted":false,"running":null}
```

`mode` is `simulator` or `serial`. `main` is the number of valid frames the
bridge has sent since it started; it goes up for each send the bridge
attempts, including an `err` or `timeout` reply, and for each frame sent by a
routine run. `halted` is `true` while the bridge is halted. `running` is the
name of the routine currently running, or `null` when no routine is running.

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
written finishes normally and is not interrupted.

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

While halted, `POST /api/send` and `POST /api/run` answer HTTP 409 with
`{"error":"halted"}`, send no frame and write no command-log line.
`GET /api/health`, `GET /api/commands`, `GET /api/scripts`, `GET /api/log` and
`GET /` keep working. When a token is configured, both endpoints require
`X-Auth-Token` like the other `/api/` endpoints and answer HTTP 401 without
it.

The emergency stop only blocks future frames from the bridge. A panic stop of
a moving robot is still the power switch.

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

### Security and scope

- The server binds to `127.0.0.1` only. It refuses requests whose remote
  address is not the loopback interface with HTTP 403.
- Authentication is an optional shared-secret token with `--token <value>` or
  `IDROID_TOKEN`; without it any local process or user on the same machine can
  send commands while the server runs. With a token, every API request needs
  `X-Auth-Token` and a missing or wrong header gets HTTP 401. Any local process
  can read `IDROID_TOKEN`, and the token is not protection against a local
  attacker with the same user account.
- The routine endpoints read only regular files inside the local `scripts/`
  folder. The client supplies a file name, never a path.
- The bridge is a local convenience, not a security boundary. Do not expose it
  through a proxy, tunnel or port forward to another machine. It uses no TLS.
- Without `--serial`, every command goes to the offline simulator, which
  encodes our reading of the protocol and has never been compared with a real
  robot. With `--serial`, the same real-hardware caveats as `send` apply: the
  serial device must already be paired and bound, and the bridge has not been
  tried on real hardware.
- `serve` runs until stopped (Ctrl+C). A bind failure or serial open failure
  exits with code 1; wrong usage exits with code 2.

## Tests

From `control/pc`:

```sh
mkdir -p build/test-classes
javac --release 17 -cp build/classes -d build/test-classes test/idroid/control/*.java
java -cp build/classes:build/test-classes idroid.control.ProtocolTest
```

The test runner has 77 checks. It covers the eight commands and their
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
bad `delayMs`, clean stop, halt during a slow fake-link routine stopping
before the next frame with `stopped:true`, send and run blocked while halted
with no log line, resume making send work again, halt with nothing running,
the new endpoints with token auth, and the HTML page at `GET /` with 200,
`text/html; charset=utf-8`, no `http://` or `https://` in the body, and the
log, routines, hex, STOP and Resume ids used by the inline script). No test
opens a serial device or contacts a real robot.

## Layout

```text
scripts/demo.txt        example routine played by serve and POST /api/run
control/pc/
  README.md
  src/idroid/control/   protocol model, command catalog, hex parser, link, simulator, script runner, HTTP bridge, session, CLI
  test/idroid/control/  dependency-free test runner
```

## License

All rights reserved.
