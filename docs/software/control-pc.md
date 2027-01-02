---
layout: default
title: PC control (Java)
---

# PC control (Java)


Measures on this page: 0 with source (fonte), 47 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page describes our own tool in `control/pc`. It is our work, not the original De Agostini I-Droid01 PC Control software, and it is not a replacement for it. Its safety on real hardware is untested: do not connect it to a robot and assume that a command will be safe.

The tool works only on the frame format documented in our research corpus ([Bluetooth chunks](../research/bluetooth-chunks.html), [Command codes](../research/command-codes.html)). The frame format, the module addresses and the eight commands come from those documents and from our reading of them. The tool adds no new protocol facts.

## What it does today

`control/pc` is a small Java command-line tool. It has no external libraries. It encodes and decodes frames in software, it sends one write frame and reads one reply frame through a link, it can play a plain-text script of frames with `run`, and it can serve a local HTTP bridge on `127.0.0.1` by default with `serve` (or another address with `serve --host <address>` when a token is configured) and one self-contained HTML test page at `/` for a browser or phone on the same machine or local network. It runs against an offline fake robot when no serial device is given. `run --log <file>` and `serve --log <file>` append a JSON Lines command log; without `--log` nothing is logged. `replay --log <file>` sends the recorded commands again. `serve` accepts a shared-secret token: it is optional on loopback and required for a non-loopback `--host`. `doctor [--port <device>] [--json]` checks the local Java runtime, platform, device path, bridge port, token state and build artifact before a real attempt; `--json` prints one compact JSON object instead of plain lines and summary, and `GET /api/doctor` serves the same JSON from a running bridge. The page also has a Reconnect button that calls `POST /api/reconnect` to close the current link and open it again on the same device path and timeout without restarting the server. `serve --watchdog-ms <milliseconds>` adds an opt-in idle guard that stops a running routine when no authenticated `/api/*` request arrives for that long, and the page sends keepalive health requests while a run is in progress when the guard is on; `GET /api/health` reports the server-computed page interval as `keepaliveMs`.

### Frame: `InternalWrite1`

`InternalWrite1` is ChunkType 19 (hex `13`). The frame is exactly 3 bytes senza fonte:

| Byte | Field | Meaning |
|------|-------|---------|
| 0 | `ChunkType` | Always 19 (`0x13`), `InternalWrite1` |
| 1 | `(InternalAddress << 5) \| RegisterIndex` | Bits 5-7 are the module address (0-6); bits 0-4 are the register index (0-31) |
| 2 | `RegisterValue1` | One byte of data (0-255) |

Module addresses used by the tool:

| InternalAddress | Module |
|-----------------|--------|
| 0 | Brain |
| 1 | Head |
| 2 | Base |
| 3 | Voice/Motherboard |
| 4 | Arms |
| 5 | Hand |
| 6 | URC |

`InternalWrite1.decode` validates the whole frame before it returns any field. It rejects a null frame, a frame that is too short or too long, a byte 0 that is not 19, and address bits equal to 7 (outside 0-6). The constructor and `InternalWrite1.of` validate the module address (0-6), the register index (0-31) and the value (0-255). Invalid input throws `ProtocolException`, and the command line prints no partial result.

### Replies: `InternalWriteOk` and `InternalWriteErr`

A reply frame is exactly 1 byte senza fonte:

| Type | Hex | Direction | Meaning in the tool |
|------|-----|-----------|---------------------|
| `InternalWriteOk` (21) | `15` | robot to PC (UP) | the module accepted the I2C register write |
| `InternalWriteErr` (20) | `14` | robot to PC (UP) | the module refused the I2C register write |

A reply carries no address, no register index, no value and no error code. `InternalWriteErr` does not say why the write failed. Type 19 (`13`) is a command from the PC, not a reply, and `InternalWriteReply.decode` rejects it.

### Eight commands

These are the eight commands in the catalog. No other command is defined.

| Command | Frame bytes (hex) | Module (address) | Register | Value | Confidence |
|---------|-------------------|------------------|----------|-------|------------|
| `GO_FORWARD` | `13 41 01` | Base (2) | 1 | `0x01` (slow forward) | Medium |
| `STAND_UP` | `13 49 04` | Base (2) | 9 | 4 (Alza/raise) | Medium |
| `SIT_DOWN` | `13 49 08` | Base (2) | 9 | 8 (Abbassa/lower) | Medium |
| `HEAD_PAN_LEFT` | `13 24 01` | Head (1) | 4 | 1 | Medium |
| `HEAD_PAN_RIGHT` | `13 23 01` | Head (1) | 3 | 1 | Medium |
| `HEAD_TILT_UP` | `13 21 01` | Head (1) | 1 | 1 | Medium |
| `HEAD_TILT_DOWN` | `13 22 01` | Head (1) | 2 | 1 | Medium |
| `ARM_MOVE` | `13 81 01` | Arms (4) | 1 | `0x01` (raise, no displacement) | Low |

Every command output shows its confidence and the command caveat. `ARM_MOVE` is Low confidence. The command text says that the frame format and the register index come from the source, that the value is the minimum of the documented range, and that these commands have not been tested on a real robot.

### Command log

`run --log <file>` and `serve --log <file>` append one JSON object per line (JSON Lines) for every command the tool writes to the link. Without `--log` the log is off and nothing is written, so callers that do not use the option see no change. Parent directories are created on first write. If a log write fails, the tool reports it once on stderr and the command continues. The log holds raw command bytes only and their outcome: no reply payload beyond the one-byte reply code, no script text, no HTTP request body and no robot state.

Each JSON object has:

- `timestamp`: an ISO-8601 UTC time with milliseconds, for example `2026-12-28T12:35:17.390Z`.
- `command`: the catalog command name when the caller gave one. The field is omitted for a raw hex frame.
- `bytes`: the exact command bytes as contiguous lowercase hex.
- `reply` or `error`: the outcome. A valid reply is its single byte as lowercase hex (`15` for `InternalWriteOk`, `14` for `InternalWriteErr`); a failed exchange records the error message instead of `reply`.

One real line from `run script.txt --log state/commands.jsonl`:

```json
{"timestamp":"2026-12-28T12:35:17.390Z","command":"GO_FORWARD","bytes":"134101","reply":"15"}
```

`CommandLog` appends with UTF-8 and creates missing parent directories. `RobotSession` records the outcome after a valid reply decode or the error after a failed exchange, and `--log` never changes a command result. `ScriptRunner` passes the catalog command name for a command line and no name for a raw hex line. `HttpBridge` reads the file back for the API and the page; `GET /api/log?limit=N` returns the last N entries as a JSON array, with `limit` defaulting to 50 and capped at 500. `limit=0` returns HTTP 200 with `[]`, a missing log file returns `[]`, and `limit` above 500 (for example `limit=501`) returns HTTP 200 with at most the last 500 entries. A negative `limit` or any other value that is not a non-negative integer returns HTTP 400 with `{"error":"limit must be a non-negative integer"}`; a repeated `limit` returns HTTP 400 with `{"error":"limit given more than once"}`. If no log is configured, `GET /api/log` answers HTTP 404 with `{"error":"command log is off"}`. The page at `GET /` shows the last entries in a Command log section and refreshes them after each send and routine run.

### Links, simulator and session

- `Link` is the interface for one frame out and one reply frame back. Exchanges are strictly serialised, one call in flight at a time. A `Link` must be safe to close twice and must reject a null or empty frame.
- `SimulatedLink` is the offline fake robot. It answers a type 19 frame with an internal address 0-6 with `InternalWriteOk`, a type 19 frame with an internal address above 6 with `InternalWriteErr`, and rejects any other chunk type. `failNext()` makes exactly the next reply `InternalWriteErr`; normal behaviour resumes after that. It rejects null and empty frames and can be closed.
- `StreamLink` implements `Link` over plain `java.io` input and output streams. It writes and flushes one frame, then waits for one reply byte. The reply deadline defaults to 2000 ms senza fonte (`StreamLink.DEFAULT_TIMEOUT_MILLIS`) and can be set from 1 to 60000 ms senza fonte with `--timeout-ms`. On timeout it throws `LinkTimeoutException` (a `ProtocolException`) naming the bytes sent and the configured milliseconds waited. It rejects a null, empty or oversized frame (longer than 3 bytes senza fonte). If one read returns more than one byte, byte 0 is the reply for that exchange and the extra bytes stay in an internal pending buffer for the next exchanges. `exchange` and `close` are `synchronized`; closing twice is safe. `StreamLink.openSerial(devicePath)` opens the path with `FileInputStream` and `FileOutputStream` only; `StreamLink.openSerial(devicePath, timeoutMillis)` passes another deadline through, and the single-argument overload uses the default.
- `RobotSession` holds one `Link` and an optional `CommandLog` (null turns logging off). `write(InternalWrite1)` and `write(InternalWrite1, String)` are `synchronized`: they encode the command, exchange the frame, decode the reply, and count one write and one ok or err reply after a valid decode. The overload takes the command name (null for a raw hex frame) and records the reply or error in the command log without letting a log failure abort the command. `write(InternalWrite1)` delegates with no command name. A successful write returns the decoded reply. An `IOException` becomes a `ProtocolException` whose message names the command bytes. It also exposes the counters and a `toString` summary.
- `ScriptRunner` plays a plain-text script through a `RobotSession`. Each script line is a catalog command name or a raw `InternalWrite1` frame in hex; blank lines and lines starting with `#` are ignored. It prints one line per step with the line number, the frame sent and the reply (`Ok 21`, `Err 20` or `timeout`), then one summary line with the counts sent, ok, err and timed out. By default it stops at the first `InternalWriteErr` or timeout; `--keep-going` continues to the end. A malformed line stops the run with an error, even with `--keep-going`. An overload used by the HTTP bridge adds an optional pause between frames and a cooperative stop flag (`StopFlag`, with `requestStop()`); the flag is checked before every frame and the pause is split into steps of at most 100 ms senza fonte.
- `ReplayRunner` replays a JSON Lines command log through a `RobotSession`. It parses each physical line: a matching entry is a valid JSON object with a string `bytes` field that passes `Hex.parse` and `InternalWrite1.decode`. Any other line (not valid JSON, no string `bytes` field, or bytes that fail validation) is skipped with one warning on stderr that names its physical line number. `--from` and `--to` are 1-based inclusive bounds over matching entries only, so malformed lines do not take a number. It prints one line per command (`Line N: sent XX XX XX -> Ok 21`, `Err 20`, `timeout`, or `Line N: would send XX XX XX` in a dry run) and a final summary `Summary: matched=..., sent=..., skipped=..., failed=...`. By default it stops at the first send failure; `--keep-going` continues. `--delay-ms` pauses between commands; a dry run never needs or opens a link, and a malformed log line never stops the run.
- `Doctor` runs the `doctor [--port <device>] [--json]` checks in order: Java runtime (`java.specification.version`, `OK` at 17 or above, `FAIL` below 17), platform (`os.name` and `os.arch`, always `OK`), device path (with `--port`, the path must exist, not be a directory, and be readable and writable, and the first failing property is a `FAIL`; without `--port`, existing `/dev/rfcomm*` entries and on macOS `/dev/tty.*` entries whose name contains `rfcomm` are listed as `OK`, or `WARN no device path found; bind the RFCOMM channel first or pass --port`), bridge port (`127.0.0.1:8080`, probed with one `ServerSocket` opened and closed at once; a bound port is `WARN`, not `FAIL`; inside the bridge server the probe reports `SELF` and the line is `OK bridge port: held by this server`), token environment (`OK token set` or `WARN token unset`, never the value or any part of it), and build artifact (`control/pc/build/idroid-control.jar` exists as `OK`, missing as `WARN`). Each result is one line prefixed `OK`, `WARN` or `FAIL`, followed by `Doctor: N ok, N warn, N fail`; exit code 0 means no failure, 1 means at least one `FAIL`, and 2 means bad usage. With `--json` (also combined with `--port <device>`), it prints only one compact JSON object on a single line with keys `exitCode`, `ok`, `warn`, `fail`, `checks` in that order and one `{name, status, detail}` entry per check in run order (names `java`, `platform`, `device`, `bridge_port`, `token`, `jar`); escaping covers only `"` as `\"`, `\` as `\\` and control characters below 0x20 as `\u00XX` (uppercase hex digits), with no spaces and no trailing comma, and the exit code and token-value rule are unchanged. Example: `{"exitCode":0,"ok":4,"warn":2,"fail":0,"checks":[{"name":"java","status":"OK","detail":"Java runtime: 17"},...]}`. `Doctor` takes an injectable `Doctor.Environment` with the device path, existing candidate paths, Java version, OS name and architecture, token state, jar existence flag and a `PortProbe` interface, so tests need no socket and no device; `PortProbe` keeps `boolean canBind()` and adds nested `PortState {FREE, OCCUPIED, SELF}` plus a default `state()` method returning `FREE` for true and `OCCUPIED` for false, so existing lambdas still compile and a probe can override `state()` to `SELF`; `Main` collects the real values and prints the report. The doctor mode cannot prove a real RFCOMM link works; it only shows that the path and permissions look right.
- `HttpBridge` is the local HTTP bridge for `serve`. It uses the JDK `com.sun.net.httpserver.HttpServer` from module `jdk.httpserver`, binds to `127.0.0.1` by default, and with `--host <address>` binds the resolved address when a token is configured. While bound to loopback it refuses non-loopback requests with HTTP 403; while bound to a non-loopback address it accepts clients that arrive on that interface. `GET /` serves one self-contained HTML test page with `Content-Type: text/html; charset=utf-8`; all CSS (Cascading Style Sheets) and JavaScript are inline and it loads no external resource, font, image or web address. The page shows the health mode and frame count, builds one button per catalog command from `/api/commands`, builds one button per routine from `/api/scripts`, sends commands and raw hex through `/api/send`, runs routines through `/api/run`, appends one log line with time, command, frame and reply for each send and time, routine name and result for each routine run, refreshes health after every send or routine run, has an Environment panel with a button that calls `/api/doctor` with the same in-memory token handling and shows one coloured status line per check plus a closing count line (or the HTTP status when the request fails), has a `Reconnect` button next to that panel button that calls `POST /api/reconnect` with the same token handling, disables itself while the request is in flight and shows one status line (`Reconnecting...`, `Reconnect: connected` or `Reconnect failed: HTTP <status> <error>`), has a raw hex field and a clear button, and uses one column with large tap targets for narrow screens. It also has a full-width sticky STOP button at the top that calls `/api/halt` in one tap, polls health about once per second to show a halt started in another tab (with `--watchdog-ms` above 0, during a run it instead sends a keepalive `GET /api/health` every `keepaliveMs` milliseconds reported by the server and stops the pings when the run ends; with the guard off the one-second poll is unchanged), greys out the command, routine and hex controls while halted, and shows a Resume button that needs two taps to confirm before calling `/api/resume`. `GET /api/health` returns `ok`, `mode`, `main` (the count of valid frames the bridge has sent since it started), `halted` (`true` or `false`), `running` (the routine name or `null`), `timeoutMs` (the configured reply deadline in milliseconds), `watchdogMs` (the configured idle guard in milliseconds, `0` when off), `watchdogArmed` (`true` only while a run is in progress with the guard on) and `keepaliveMs` (the page keepalive interval in milliseconds computed by the server: `0` when the guard is off, otherwise `max(50, watchdogMs / 3)` with integer division, so `500` gives `166`, `1000` gives `333`, `2000` gives `666`, `3000` gives `1000` and `600000` gives `200000`). `GET /api/doctor` answers HTTP 200 with `Content-Type: application/json; charset=utf-8` and the compact JSON of `doctor --json` (`exitCode`, `ok`, `warn`, `fail`, ordered `checks` with `name`, `status`, `detail`; names `java`, `platform`, `device`, `bridge_port`, `token`, `jar`), built from the running machine and bridge: Java version, OS name and architecture, the `--serial` device path or discovered candidates, token set state only (never the value), `control/pc/build/idroid-control.jar` existence, and the bridge port; because the server holds the port, its bridge port check says `OK bridge port: held by this server`. The doctor mode cannot prove a real RFCOMM link works; it only shows that the path and permissions look right. `GET /api/commands` returns the eight catalog commands with frame hex and module. `GET /api/scripts` returns the sorted names of regular files in the `scripts/` folder next to `control/pc` (found from the working directory as `scripts`, `../scripts` or `../../scripts`); symlinks that point outside the folder are skipped. The repository includes `scripts/demo.txt` with `STAND_UP`, `HEAD_PAN_LEFT`, `HEAD_PAN_RIGHT` and `SIT_DOWN`. `POST /api/run` accepts `{"name":"<routine>"}` and an optional integer `delayMs` from 0 to 5000 (default 300 ms senza fonte), runs the script through `ScriptRunner` on the same link with a cooperative stop flag checked before every frame and the pause split into steps of at most 100 ms senza fonte, and returns `name`, `frames`, `sent`, `failed` and `status` (`ok` or `failed`), plus `"stopped":true` when a halt caused the early end; a second `POST /api/run` while a routine is running answers HTTP 409 with `{"error":"routine already running: <name>"}` and sends no frame, because two scripts writing to one serial link at once would interleave frames. `POST /api/halt` and `POST /api/resume` take no body: halt enters the halted state, asks a running routine to stop before its next frame and answers `{"status":"halted"}`; only resume clears it and answers `{"status":"ok"}`. While halted, `POST /api/send`, `POST /api/run` and `POST /api/reconnect` answer HTTP 409 with `{"error":"halted"}` and send no frame and write no command-log line, while `GET /api/health`, `/api/doctor`, `/api/commands`, `/api/scripts`, `/api/log` and `GET /` keep working; a frame already being written to the link finishes and is not recalled. `POST /api/reconnect` takes no body and answers HTTP 200 with `{"connected":true}` after closing the current link, opening a new link on the same `--serial` device path and `--timeout-ms` value the server started with (a fresh `SimulatedLink` in simulator mode), and swapping it into the `RobotSession`; commands sent afterwards go out on the new link, `RobotSession.write` stays synchronized, and no sleep loops or polling are used. It answers HTTP 502 with `{"connected":false,"error":"..."}` and keeps the server running without a stack trace when opening fails (the old link stays closed and a later reconnect can retry), HTTP 409 with `{"error":"halted"}` while halted, HTTP 400 on a wrong method, and the same HTTP 401/403 token and loopback rules as the other `/api/` routes. A name with `..`, `/` or `\`, an empty name, an unknown name, a resolved path outside `scripts/`, bad JSON, an unknown field or a bad `delayMs` is HTTP 400 with an error object and sends no frame; no file outside `scripts/` is read. A valid routine run is HTTP 200 even when `status` is `failed`. `POST /api/send` accepts exactly one of `command` or `hex`, sends one frame through one `RobotSession`, and returns `sent`, `reply` (`21` for Ok, `20` for Err, or an empty string on timeout) and `status` (`ok`, `err` or `timeout`). A robot `InternalWriteErr` reply is HTTP 200 with status `err`, because the bridge worked. Bad JSON, an unknown command, a frame that is not three bytes or a wrong method is HTTP 400 with an error object and sends no frame. The server uses a worker pool so halt, resume, health and read-only endpoints answer while a routine runs; link operations are serialized with a lock, so two writes never interleave on the link. `GET /api/log?limit=N` returns the last N entries from the configured command log as a JSON array, read back from the file: default 50, maximum 500; `limit=0` returns `[]`, `limit=501` is clamped to the last 500 entries, a negative or non-integer limit returns HTTP 400 with `{"error":"limit must be a non-negative integer"}`, and a repeated limit returns HTTP 400 with `{"error":"limit given more than once"}`; it answers HTTP 404 with an error object when the log is off. The page shows the last log entries in a Command log section, refreshed after each send and routine run. When a token is configured with `serve --token` or `IDROID_TOKEN`, every `/api/` request must carry the exact token in the `X-Auth-Token` header or gets HTTP 401 with `{"error":"unauthorized"}` and sends no command, frame or command-log entry; `GET /` stays open, and the page asks for the token in a password-type field when an API call gets 401, keeps it in a JavaScript variable in memory only and sends it on every API call, with no token in the URL or page source. Tokens are compared as UTF-8 bytes senza fonte in a loop with no early exit. By default the bridge listens on `127.0.0.1` only and is not a security boundary. A non-loopback `--host` requires a token, which then travels unencrypted on the local network; the token is optional on loopback only, any local process can read the environment variable, and the token is not protection against a local attacker with the same user account.
- The CLI (`idroid.control.Main`) has eight modes: `encode`, `decode`, `reply`, `send`, `run`, `replay`, `serve` and `doctor`; `doctor --json` prints one compact JSON object. Exit code 0 means success, 1 means invalid input, unknown command, refused write, stopped or malformed script run, failed replay, out-of-range replay bounds, a log file that cannot be read, serve bind, serial open failure or a non-loopback `--host` without a token, a `doctor` check failure, or protocol or I/O error, and 2 means wrong command-line usage, including a missing, empty, space-containing or unresolvable `--host` or bad `doctor` usage. `serve` runs until stopped; Ctrl+C stops it.

## How to use it today

This is our own tool, not the original De Agostini software. No part of it has reached a real robot in our tests.

### 1. Build with JDK 17

JDK 17 or newer is the only requirement. It supplies `java`, `javac` and `jar`, and no external libraries are needed. From the repository root, build and smoke-test the tool with one command:

```sh
bash tools/build_control.sh
```

The script does this work:

- It prints the output of `java -version` and `javac -version`. It stops with a clear error when `javac` is missing or older than 17, when `java` is missing or older than 17, or when `jar` is missing.
- It compiles `control/pc/src/idroid/control/*.java` into `control/pc/build/classes` with `javac --release 17`. This is the source layout in `control/pc`.
- It packages `control/pc/build/idroid-control.jar` with the manifest entry `Main-Class: idroid.control.Main`.
- It runs `java -jar control/pc/build/idroid-control.jar encode GO_FORWARD` and checks that the output shows `Bytes: 13 41 01`.
- It runs `java -jar control/pc/build/idroid-control.jar decode 13 41 01` and checks that the output shows `Frame: 13 41 01`. If a smoke run prints different output, the script exits with a non-zero code and shows the wrong output.

The script runs these commands from the repository root:

```sh
javac --release 17 -d control/pc/build/classes control/pc/src/idroid/control/*.java
jar --create --file control/pc/build/idroid-control.jar --main-class idroid.control.Main -C control/pc/build/classes .
java -jar control/pc/build/idroid-control.jar encode GO_FORWARD
java -jar control/pc/build/idroid-control.jar decode 13 41 01
```

The jar contains the compiled `idroid.control` classes from the `src/idroid/control` layout (including inner classes) and `META-INF/MANIFEST.MF` with `Main-Class: idroid.control.Main`. It contains no test classes, source files or external libraries. The jar is built locally and never committed: `control/pc/build/` is in `.gitignore`, so the classes and the jar stay out of Git.

For Windows and macOS shells: the script is a Bash script. On macOS, run `bash tools/build_control.sh` in Terminal. On Windows, run it in Git Bash or WSL. In `cmd.exe` or PowerShell, run the `javac`, `jar` and `java` commands above directly with Windows paths.

### 2. Use the eight CLI modes

Run each command from `control/pc` with `java -cp build/classes idroid.control.Main` (or, after `bash tools/build_control.sh`, from the repository root with `java -jar control/pc/build/idroid-control.jar`):

```sh
java -cp build/classes idroid.control.Main encode GO_FORWARD
java -cp build/classes idroid.control.Main decode 13 41 01
java -cp build/classes idroid.control.Main reply 15
java -cp build/classes idroid.control.Main send encode:STAND_UP
java -cp build/classes idroid.control.Main run script.txt
java -cp build/classes idroid.control.Main run script.txt --log control-log.jsonl
java -cp build/classes idroid.control.Main serve --port 8080
java -cp build/classes idroid.control.Main serve --port 8080 --log control-log.jsonl
java -cp build/classes idroid.control.Main replay --log control-log.jsonl
java -cp build/classes idroid.control.Main doctor
java -cp build/classes idroid.control.Main doctor --port /dev/rfcomm0
```

- `encode <command-name>` shows the frame bytes and the confidence of one documented command.
- `decode <hex bytes>` explains an `InternalWrite1` frame field by field. It names the module, register index, value, and the catalog command when the bytes match one of the eight commands.
- `reply <hex bytes>` explains an `InternalWriteOk` or `InternalWriteErr` reply frame and prints the reply caveat.
- `send <command> [--port <device>] [--timeout-ms <ms>] [--fail]` sends one write through the offline simulator or a serial device and reads one reply. The command takes `encode:<command-name>` or `hex:<bytes>`. `--timeout-ms <ms>` sets the reply deadline for the serial link, default 2000, range 1 to 60000. It prints the command name, the bytes sent, the transport, the reply frame and type, the meaning, the session counters, and the caveats.
- `run <script-file> [--keep-going] [--port <path>] [--log <file>] [--timeout-ms <ms>]` reads a plain-text script, one entry per line. Each entry is one of the eight catalog command names or a raw `InternalWrite1` frame in hex. Blank lines and lines starting with `#` are ignored. It prints one line per step with the script line number, the frame sent and the reply (`Ok 21`, `Err 20` or `timeout`), then a summary line with the counts sent, ok, err and timed out. It stops at the first Err reply or timeout unless `--keep-going` is given. `--port <path>` uses the serial device instead of the offline simulator. `--log <file>` appends each written command and its outcome to a JSON Lines log; without it no log is written. `--timeout-ms <ms>` sets the reply deadline for every exchange in the run, default 2000, range 1 to 60000.
- `replay --log <file> [--from N] [--to N] [--delay-ms N] [--dry-run] [--keep-going] [--port <device>] [--timeout-ms <ms>]` reads a JSON Lines command log and sends its recorded commands again. `--log` is required. Each line is checked as JSON and its `bytes` field is decoded through the existing `InternalWrite1` decode path before anything goes out. A line that is not valid JSON, lacks a string `bytes` field or has bytes that fail validation is skipped with one warning on stderr naming its physical line number. `--from` and `--to` are optional 1-based inclusive bounds over matching entries only (lines that are valid log entries); malformed lines do not take a number, and `--to` defaults to the last matching entry. `--delay-ms N` is the pause between commands, from 0 to 5000, default 0. `--dry-run` prints what would be sent (`Line N: would send XX XX XX`) and sends nothing; it never opens the simulator or a serial device, and its summary keeps `sent=0`. By default the replay stops at the first send failure; `--keep-going` continues after an error. `--port <device>` uses a serial device instead of the offline simulator, with the same pairing and binding requirement as `run --port`. `--timeout-ms <ms>` sets the reply deadline for every exchange in the replay, default 2000, range 1 to 60000. Each sent command prints `Line N: sent XX XX XX -> Ok 21`, `Err 20` or `timeout`, and the final line is `Summary: matched=..., sent=..., skipped=..., failed=...`, where `matched` is the number of selected matching entries, `sent` is the number of send attempts, `skipped` is the number of invalid log lines and `failed` is the number of failed sends. An out-of-range `--from`/`--to` or an unreadable log file is an error with exit code 1; bad options are exit code 2.
- `serve [--port <tcp-port>] [--host <address>] [--serial <device>] [--log <file>] [--token <value>] [--timeout-ms <ms>] [--watchdog-ms <ms>]` starts the local HTTP bridge on `127.0.0.1` by default, or on the resolved `--host` address. `--port` is the TCP port, default `8080`; `0` asks the operating system for a free port. `--host` defaults to `127.0.0.1`; a non-loopback address needs a token and fails closed without one. See the `--host` subsection below. `--log <file>` writes each command the bridge sends to a JSON Lines command log; without it the log is off and `GET /api/log` answers HTTP 404. `--token <value>` turns on the `X-Auth-Token` check on every API request; without it the bridge reads the environment variable `IDROID_TOKEN`, and on loopback without either it stays open as before and prints one warning line at startup; a non-loopback `--host` needs a token. With a token, a missing or wrong `X-Auth-Token` header gets HTTP 401 with `{"error":"unauthorized"}` and sends nothing; `GET /` stays open and asks for the token in a password-type field when an API call gets 401. See the optional access token section below and the `--host` subsection below for phone access. Without `--serial` it uses the offline simulator; with `--serial <device>` it uses that serial device with the same pairing and binding requirement as `send --port`. `--timeout-ms <ms>` sets the reply deadline for the serial link, default 2000, range 1 to 60000; `GET /api/health` reports it as `timeoutMs`. `--watchdog-ms <ms>` is an opt-in idle guard on `serve`, default 0 (off), range 0 to 600000 inclusive; a non-numeric, empty, missing, repeated or out-of-range value exits with code 2 and one stderr line naming the option and range, before any socket is bound. While a `POST /api/run` is in progress and the guard is on, silence since the last authenticated `/api/*` request reaching the value stops the run through the cooperative stop flag that `POST /api/halt` uses; the run response keeps its fields and adds `"stopped":true` and `"stopReason":"watchdog"`, the server stays alive, the link stays open and halt is not set, so a later `POST /api/send` still works. An HTTP 401 response does not count as activity, and a request after the guard fired does not restart the stopped run. No run in progress means no timer. `GET /api/health` reports `watchdogMs`, `watchdogArmed` and `keepaliveMs`, and the page sends keepalive health requests at `keepaliveMs` milliseconds during a run when the guard is on. `keepaliveMs` is computed once in Java as `0` when the guard is off, otherwise `max(50, watchdogMs / 3)` with integer division; for `watchdogMs >= 3000` this keeps the earlier one-third interval, and values below 150 ms senza fonte use the 50 ms senza fonte minimum. Measurements with the built jar showed the old fixed 1000 ms senza fonte page interval failed to keep a 500 ms senza fonte guard run alive, and at 1000 ms senza fonte it was only just inside the guard. It prints the listening address at start and one line per request. `GET /` serves the self-contained HTML page on the bound address; open the printed address (by default `http://127.0.0.1:8080/`) in a browser on the same machine, or on a phone when a non-loopback `--host` and token are configured. The page refreshes the health mode and frame count, lists the eight commands as buttons from `/api/commands`, lists routines from `GET /api/scripts` as buttons, sends through `/api/send`, runs a routine through `POST /api/run` with `{"name":"demo.txt"}`, appends time, command, frame and reply or routine result to a log, has a raw hex field and a clear button, uses one column with large tap targets, and loads no external resource or web address. It shows the last command log entries in a Command log section and refreshes them after each send and routine run. `GET /api/health` returns `ok`, `mode`, the frame count `main`, `halted`, `running` and `timeoutMs`; the page has a full-width STOP button that calls `/api/halt` in one tap, shows the halted state, greys out the command, routine and hex controls, and shows a Resume button that needs two taps to confirm before calling `/api/resume`, and health is polled so a halt started in another tab appears; `GET /api/log?limit=N` returns the last N entries from the command log file as a JSON array (default 50, maximum 500; larger values are capped; HTTP 404 with a short error when the log is off; HTTP 400 for a bad `limit`); `GET /api/commands` lists the eight commands with frame hex and module; `GET /api/scripts` lists the sorted routine file names from the `scripts/` folder next to `control/pc`; `POST /api/send` takes `{"command":"GO_FORWARD"}` or `{"hex":"13 41 01"}` and returns the sent frame, reply code and status; `POST /api/run` takes `{"name":"demo.txt"}` and an optional `delayMs` and returns `name`, `frames`, `sent`, `failed` and `status`. The example `scripts/demo.txt` plays `STAND_UP`, `HEAD_PAN_LEFT`, `HEAD_PAN_RIGHT` and `SIT_DOWN`. Bad JSON, an unknown command, a frame that is not three bytes, a bad routine name, a bad `delayMs` or a wrong method gets HTTP 400 with an error and sends no frame; a robot Err reply gets HTTP 200 with status `err`. By default the bridge is loopback only and is not a security boundary; a non-loopback `--host` needs a token, which then travels unencrypted on the local network. On loopback the token is optional, any local process can read `IDROID_TOKEN`, and the token does not protect against a local attacker with the same user account. It uses a worker thread pool, so halt, resume, health and the read-only endpoints answer while a routine runs, and link writes are serialized with a lock so two writes never interleave on the link.
- `doctor [--port <device>]` checks the local environment in order and prints one `OK`, `WARN` or `FAIL` line per check, then `Doctor: N ok, N warn, N fail`. It checks Java runtime 17 or above, OS name and architecture, the `--port` path (exists, not a directory, readable and writable) or existing candidate paths (`/dev/rfcomm*` and on macOS `/dev/tty.*` containing `rfcomm`), whether `127.0.0.1:8080` is free (a bound port is `WARN`, not `FAIL`), whether `IDROID_TOKEN` is set (`OK token set` or `WARN token unset`, never the value), and whether `control/pc/build/idroid-control.jar` exists. Exit code 0 means no `FAIL`, 1 means at least one `FAIL`, and 2 means bad usage. The doctor mode cannot prove a real RFCOMM link works; it only shows that the path and permissions look right.

`--timeout-ms <milliseconds>` is accepted by `send`, `run`, `replay` and `serve`. It sets the reply deadline from 1 to 60000 inclusive; the default is 2000 ms senza fonte (`StreamLink.DEFAULT_TIMEOUT_MILLIS`). A value that is not a whole number, is 0, is negative, is above 60000, is empty, or is given twice is a usage error: one line on stderr naming the option and the accepted range, exit code 2, and nothing is sent and no socket is bound. With the offline simulator the option is accepted and stored but changes nothing, because the simulator answers at once.

Example replay command and summary:

```sh
java -cp build/classes idroid.control.Main replay --log control-log.jsonl --from 1 --to 2
```

```text
Line 1: sent 13 41 01 -> Ok 21
Line 2: sent 13 49 04 -> Ok 21
Summary: matched=2, sent=2, skipped=0, failed=0
```

`decode`, `reply` and the `hex:` part of `send` accept spaced bytes (`13 41 01`), one quoted string (`"13 41 01"`), comma-separated bytes (`13,41,01`), `0x` prefixes (`0x13 0x41 0x01`), or contiguous hex digits (`134101`). Hex digits are case-insensitive.

#### Emergency stop for `serve`

`POST /api/halt` with no body puts the bridge in the halted state and asks a running routine to stop as soon as it can. It answers HTTP 200 with `{"status":"halted"}`, including when no routine is running. The stop flag in `ScriptRunner` is checked before every frame, and the pause between frames is split into steps of at most 100 ms senza fonte so a stop during a pause acts quickly. A frame already being written to the link finishes normally and no later frame is started; `/api/run` keeps its response fields and adds `"stopped":true` when the halt caused the early end. The stop cannot recall a frame already written to the link.

Only one routine can run at a time. A second `POST /api/run` while a routine is
running answers HTTP 409 with `{"error":"routine already running: <name>"}`,
where `<name>` is the running routine, and sends no frame. The bridge refuses it
immediately instead of queueing behind the first request, because two scripts
writing to one serial link at once would interleave frames on the wire. The
running routine holds the link lock for its whole run and finishes normally
with its response unchanged.

While the bridge is halted, `POST /api/send` and `POST /api/run` answer HTTP 409 with `{"error":"halted"}`, send no frame and write no command-log line. `GET /api/health`, `GET /api/commands`, `GET /api/scripts`, `GET /api/log` and `GET /` keep working. Only `POST /api/resume` with no body clears the halted state; it answers HTTP 200 with `{"status":"ok"}`, and nothing else re-arms the bridge. When a token is configured, both endpoints need the same `X-Auth-Token` header as the other `/api/` endpoints.

The page keeps a full-width STOP button at the top. One tap calls `/api/halt`; while halted the page shows the state clearly, greys out the command, routine and hex controls, and shows a Resume button that needs two taps (the second confirms) before it calls `/api/resume`. Health is polled about once per second so a halt started in another tab appears on the page. A panic stop of a moving robot is still the power switch: this stop only blocks future frames from the bridge and cannot undo motion or recall a frame already written to the link.

#### Reconnect for `serve`

`POST /api/reconnect` with no body closes the current link, opens it again on the same `--serial` device path and `--timeout-ms` value the server started with (or a fresh `SimulatedLink` in simulator mode), and swaps it into `RobotSession` so later commands go out on the new link. It answers HTTP 200 with `{"connected":true}`. When opening fails it answers HTTP 502 with `{"connected":false,"error":"..."}`, keeps the old link closed and the server running with no stack trace; read-only endpoints keep answering and a later reconnect can retry. While halted it answers HTTP 409 with `{"error":"halted"}`, like `/api/send`. A wrong method is HTTP 400, and with a token configured a missing or wrong `X-Auth-Token` is HTTP 401; the loopback 403 rule is unchanged. The page has a `Reconnect` button next to `Check environment` in the Environment panel, with one status line and the button disabled while the request is in flight.

#### Optional access token for `serve`

`serve` listens on `127.0.0.1` by default. On loopback, the access token is optional: pass `--token <value>` or set the environment variable `IDROID_TOKEN` (the command-line option wins when both are set). Without either, a loopback bridge stays open as before and prints one warning line at startup. A non-loopback `--host` requires a token and refuses to bind without one. With a token, every request to `/api/health`, `/api/doctor`, `/api/commands`, `/api/send`, `/api/run`, `/api/halt`, `/api/resume`, `/api/reconnect`, `/api/scripts` and `/api/log` must send the exact value in the HTTP header `X-Auth-Token`; a missing or wrong value gets HTTP 401 with `{"error":"unauthorized"}` and sends no command and no command-log entry. The token is compared as bytes in a constant-time loop with no early exit. `GET /` serves the page without a token. When an API call answers 401, the page shows a password-type field, keeps the token only in a JavaScript variable in memory, and sends it on every API call; the token is not put in the URL or in the page source. Any local process can read the environment variable `IDROID_TOKEN`. This token is not protection against a local attacker with the same user account: the bridge is a local convenience and not a security boundary. On a non-loopback bind the token travels unencrypted on the local network and the bridge is still not a security boundary.

#### Reach the page from a phone with `--host`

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

`tools/check_host_smoke.sh` binds the built jar to a real non-loopback IPv4
address and to IPv6 loopback `::1`, and checks the token rule there. No test
or real run needs root or opens the page from a real phone. The network path
between a phone and a PC, firewall rules, a real phone, and the token warning
display on a phone are untested.

### 3. Use the offline simulator

Without `--port`, `send`, `run` and `replay` use `SimulatedLink`; `serve` uses `SimulatedLink` when `--serial` is absent. They need no Bluetooth adapter and no serial port. For example:

```sh
java -cp build/classes idroid.control.Main send encode:STAND_UP
java -cp build/classes idroid.control.Main send hex:13 49 04 --fail
```

The first example prints `Transport: offline simulator (SimulatedLink)`, an `InternalWriteOk` reply for `STAND_UP`, and `writes=1, okReplies=1, errReplies=0`. The second adds `--fail`, gets one `InternalWriteErr` reply, and exits with code 1. `--fail` is rejected with exit code 2 when it is used together with `--port`. While `serve` runs without `--serial`, its `/api/health` response has `"mode":"simulator"` and every send goes to the same offline simulator.

### 4. Real hardware requirements

To use `--port`, the Bluetooth device must already be paired and exposed by the operating system as a serial RFCOMM device. The Java code does not discover devices, pair, configure Bluetooth, or check that the other end is an i-Droid 01 or understands chunk type 19. It only opens the device path with plain `java.io`.

Linux: bind an already paired Bluetooth address to RFCOMM channel 0. This creates `/dev/rfcomm0`:

```sh
sudo rfcomm bind 0 <BD_ADDR> 1
```

Release it when done with `sudo rfcomm release 0`.

macOS: pair the robot in System Settings > Bluetooth. The paired serial device appears as `/dev/tty.*`; pass that path to `--port`.

Then pass the path to `send`, `run` or `replay`, or to `serve --serial`:

```sh
java -cp build/classes idroid.control.Main send hex:13 49 04 --port /dev/rfcomm0
java -cp build/classes idroid.control.Main run script.txt --port /dev/rfcomm0
java -cp build/classes idroid.control.Main replay --log control-log.jsonl --port /dev/rfcomm0
java -cp build/classes idroid.control.Main serve --serial /dev/rfcomm0
```

The `send` transport line then reads `Transport: serial device <path> (must already be paired and bound by the operating system)`. If the device cannot be opened, the tool prints an error and exits with code 1. The serial device path is the only Bluetooth integration; it depends on the operating system driver and on the robot being paired and in range.

### 5. Run the Java tests

From `control/pc`:

```sh
mkdir -p build/test-classes
javac --release 17 -cp build/classes -d build/test-classes test/idroid/control/*.java
java -cp build/classes:build/test-classes idroid.control.ProtocolTest
```

The test runner has 115 checks and needs no external library. The tests use in-memory byte streams, the offline simulator, small fake `Link` implementations, temporary files and directories, and the HTTP bridge on a loopback ephemeral port. They fetch `GET /` and check the HTML content type, that the page body has no external web address, and that the page carries the result log, command log, routines container, hex field, environment panel button/checks/summary/error ids and reconnect button/status ids used by its inline script, references `/api/doctor` and `/api/reconnect`, disables the Reconnect button while its request is in flight, and styles the doctor status lines. The bridge tests also list `scripts/demo.txt`, run it through `POST /api/run`, and check HTTP 400 for an unknown routine, a name with `..` or a path separator, bad routine JSON and a bad `delayMs`. The command log tests check entry order, lowercase bytes, UTC ISO-8601 timestamps, `lastEntries` and `/api/log` limits (default 50, maximum 500), append across two `run --log` sessions, error entries for a failed exchange, no file without `--log`, a warning once on stderr when the log cannot be written, and the page section. The routine concurrency test checks that a second `POST /api/run` during a slow fake-link routine gets HTTP 409 with `{"error":"routine already running: demo.txt"}`, health keeps naming `demo.txt`, the first run sends all four frames, and the slow link sees exactly four frames. The replay tests check send order with `SimulatedLink` and a recording `Link`, inclusive `--from`/`--to` bounds and defaults, malformed-line warnings with ranges that count only matching entries, stopping at the first failure versus `--keep-going`, `--dry-run` output without opening a link or serial device, the `--delay-ms` pause, and bad options, missing files and out-of-range bounds. The token tests check that a bridge without a token still answers requests and prints one startup warning, that a missing or wrong `X-Auth-Token` gets HTTP 401 with `{"error":"unauthorized"}` on every API path, that the exact token gets HTTP 200, that a 401 writes no `CommandLog` line, that `GET /` stays open and carries the password-type token field without the token value, that token comparison accepts only exact matches, and that `serve` reads `IDROID_TOKEN` with `--token` taking precedence. The host option tests check that `--host 127.0.0.1` and the default start and answer only on loopback, that bad `--host` values exit with code 2 and one stderr line, that a non-loopback `--host` without a token exits with code 1 and binds nothing, and the start decision, warning, URL and client rule helpers offline without binding a non-loopback interface. The emergency stop tests check the cooperative stop flag before a frame and during a 2000 ms senza fonte pause, halt during a routine with a slow fake link stopping before the next frame and returning `"stopped":true`, send and run while halted answering 409 with no log line, resume making a send work again, health reporting `halted` and `running`, halt with nothing running still halting, `/api/halt` and `/api/resume` answering 401 without the token, and the page carrying the STOP and Resume ids. The reconnect tests check that `RobotSession.swapLink` sends later writes to the new link while `write` stays synchronized, that simulator reconnect returns HTTP 200 with `{"connected":true}`, closes the old link and sends later commands on the new one, that a missing temporary serial path returns HTTP 502 with `{"connected":false,"error":"..."}`, names the path, writes no stack trace, keeps health and commands answering, makes send fail on the closed link and succeeds on a retry after the path is recreated, that reconnect while halted returns HTTP 409 `{"error":"halted"}` and works after resume, and that the endpoint answers HTTP 401 without the right token and HTTP 200 with it. The timeout option tests check that `--timeout-ms` accepts 1, 1500 and 60000 in `send`, `run`, `replay` and `serve`, that `GET /api/health` reports the configured `timeoutMs`, that bad values (not a whole number, decimal, huge, 0, negative, above 60000, empty, missing and repeated) exit with code 2 and one stderr line naming the option and range with no output and no bound port, that `StreamLink.openSerial(path, timeout)` keeps the deadline on a temporary file, and that a slow in-memory reply throws `LinkTimeoutException` naming the configured deadline. The watchdog tests check that `--watchdog-ms` accepts 0, 1000 and 600000, that a non-numeric, decimal, huge, negative, above-600000, empty, missing or repeated value exits with code 2 and one stderr line naming the option and range with no output and no bound port, that `GET /api/health` reports `watchdogMs`, `watchdogArmed` and `keepaliveMs` by default and during a run, that a routine with no further request stops by the watchdog with `"stopped":true` and `"stopReason":"watchdog"` and a later send still works, that authenticated health requests keep a longer run alive, that HTTP 401 responses do not reset the timer, that `HttpBridge.keepaliveMillis` returns the expected value at 0, 1, 149, 150, 151, 999, 1000, 1001, 2000, 3000 and 600000, and that the page reads `keepaliveMs` from health and uses it without computing its own interval. The doctor tests check a clean environment (all `OK`, exit code 0), missing, unreadable, directory and unwritable device paths (`FAIL`, exit code 1, with the failing property named), the no-candidate `WARN` line, an occupied bridge port (`WARN`, exit code 0), summary count agreement, that a set token value never appears in output or JSON, `Doctor.toJson` clean order and counts, quote/backslash/tab escaping, the default `PortProbe.state()` values and the `SELF` line `OK bridge port: held by this server` with exit code 0, the CLI `doctor --port <missing>` (`FAIL`, exit code 1), `doctor --bogus` (usage, exit code 2), `doctor --json` single-line JSON with the same exit codes (including `--json --port <missing>` and `--json --bogus`), and `GET /api/doctor` on a tokenless loopback bridge (200, `application/json; charset=utf-8`, six checks, `SELF` line) and with a token (401 without the header, 200 with it). No test opens a real RFCOMM or serial hardware device, contacts a remote host, contacts a real robot, binds a non-loopback address or needs root; the bridge tests use only the loopback interface, and `tools/check_serial_smoke.sh` opens a Linux pseudo-terminal device node (`/dev/pts/...`) from the current user. The watchdog tests and `tools/check_watchdog_smoke.sh` use the offline simulator and loopback HTTP only; the page keepalive script is also executed under Node.js with a fake page by `tools/check_page_js_smoke.sh`, but it has not run in a real browser or on a real phone, and no test simulates a real phone losing Wi-Fi, a real serial link staying open across a guard stop, or a real robot stopped by the guard.

### 6. HTTP bridge smoke test

From the repository root, `bash tools/check_bridge_smoke.sh` builds the jar and
tests the real HTTP bridge. It needs only JDK 17 and `curl`; when `curl` or
`java` is missing it prints one `OK skip` line and exits 0. The script runs
`bash tools/build_control.sh`, starts
`java -jar control/pc/build/idroid-control.jar serve --port 0 --token smoke-token-123 --log <temporary file>`
in the background with stdout and stderr in a temporary directory, reads the
port from `Listening on http://127.0.0.1:PORT` (polling at most 100 times, 100
ms senza fonte apart), and sends real HTTP requests with
`curl -s -o body -w '%{http_code}'`. The server binds `127.0.0.1` only and uses
an ephemeral port. `--log` turns on the command log so `GET /api/log?limit=2`
returns the two successful writes; without `--log` the same endpoint answers
HTTP 404 with `{"error":"command log is off"}`.

It prints one `OK` line per check, ends with `Smoke: 14 ok, 0 failed`, and
stops on the first failure with the request, the expected result, the actual
HTTP code and the actual body. An exit trap always stops the server with `kill`
and `wait` and removes the temporary directory. The 14 checks cover: health
with no token and with a wrong token (401 both), health with the token (200
and the nine keys, including `watchdogMs`, `watchdogArmed` and `keepaliveMs`), send
`GO_FORWARD` (200 and simulator reply `21`), commands
(200 and `GO_FORWARD`), halt (200), send while halted (409), resume (200), send
after resume (200), reconnect (200 and `{"connected":true}`), doctor (200 and
a `checks` key), the page at `/` without a token (200 and markup), a two-byte
frame `13 41` (400 with the frame-too-short error), and `GET /api/log?limit=2`
(200 and two entries). The smoke test proves that the built jar starts and
serves real loopback HTTP with the token against the offline simulator. It
does not open a real serial device or RFCOMM link, contact a real robot, bind
a non-loopback address or drive a real browser or phone.

### 7. Serial smoke test

From the repository root, `bash tools/check_serial_smoke.sh` tests the built
jar against a real operating-system device node, with no serial hardware. It
needs Python 3, JDK 17 and `curl`; when `python3`, `java` or `curl` is missing
it prints one `OK skip` line and exits 0. The script runs
`bash tools/build_control.sh` and uses `control/pc/build/idroid-control.jar`.

A Python 3 helper uses the standard `pty` module (`pty.openpty()`) to create a
pseudo-terminal pair, sets the slave terminal to raw mode, prints the slave
path from `os.ttyname(slave_fd)` (for example `/dev/pts/3`), and keeps both
ends open. It plays the fake robot on the master side: it reads the 3-byte
`InternalWrite1` frame (ChunkType 19 decimal, hex `0x13`), checks that the
payload is `13 41 01` (`GO_FORWARD`), and in `reply` mode answers after a short
delay with the single byte `0x15` (`InternalWriteOk`, 21); in `silent` mode it
reads the frame and never answers. For the bridge proofs it has a second mode,
`bridge <mode-file>`: it stays on the same pty pair and reads 3-byte frames in
a loop, answering each with `0x15` while the mode file says `reply` and
staying silent while it says `silent`. The CLI `send` mode uses the existing
`encode:<command>` and `--port <device>` options; the bridge proofs use the
existing `serve --host 127.0.0.1 --port 0 --serial <device> --timeout-ms 500 --token <random> --log <temporary file>`
options and the existing `POST /api/run` `delayMs` option, with their current
defaults. No option was added to `serve`, `send` or `run`.

The script prints one `OK` line per check, ends with
`Serial smoke: 24 ok, 0 failed`, and stops on the first failure with the
command, the expected result, the actual result and the output. Each new
bridge check also prints the command, expected result and actual result under
its `OK` line. An exit trap always stops the background HTTP server, the Python
helper and any background request with `kill` and `wait` and removes the
temporary directory. The 24 checks cover the four `send` checks first:

- `send encode:GO_FORWARD --port <pty> --timeout-ms 3000`: exit 0 with
  `Bytes sent: 13 41 01`, `Reply frame: 15` and `Reply: InternalWriteOk`
  against the reply-mode fake robot.
- The pty path is a character device node readable and writable by the current
  user, and `send` opens it without `sudo`.
- `send encode:GO_FORWARD --port <pty> --timeout-ms 500`: non-zero exit with
  the timeout error naming the 500 ms senza fonte deadline and the sent frame `13 41 01`
  against the silent fake robot, finishing under 5 seconds.
- `send encode:GO_FORWARD --port /nonexistent/device`: non-zero exit with
  `Error: cannot open serial device /nonexistent/device: ...` and no stack
  trace.

Then bridge proofs run against a pty pair while a server stays running on
`127.0.0.1` with an ephemeral port:

- Reconnect over a real device node. `POST /api/send {"command":"GO_FORWARD"}`
  through `serve --serial <pty>` returns HTTP 200 with
  `{"sent":"13 41 01","reply":"21","status":"ok"}`. With the fake robot
  switched to `silent`, the next `POST /api/send` returns HTTP 200 with
  `{"sent":"13 41 01","reply":"","status":"timeout"}` after the 500 ms senza fonte
  deadline. `POST /api/reconnect` returns HTTP 200 with
  `{"connected":true}` and the server stays alive: `GET /api/health` returns
  HTTP 200 with `"ok":true`, `"mode":"serial"` and `"timeoutMs":500`. The same
  pty path stays a character device and the fake robot stays running with
  empty stderr. After the fake robot switches back to `reply`, the next
  `POST /api/send` returns HTTP 200 with `{"sent":"13 41 01","reply":"21","status":"ok"}`
  on the same device path.
- Halt during a real serial run. `POST /api/run` for `scripts/demo.txt` with
  `delayMs` 1000 runs over the serial device. Once health reports
  `"running":"demo.txt"` and the log shows the first answered frame,
  `POST /api/halt` returns HTTP 200 with `{"status":"halted"}`. The run's own
  HTTP 200 response keeps `"frames":4` and adds `"stopped":true` and
  `"status":"failed"`, with `"sent"` from 1 to 3. `GET /api/health` returns
  HTTP 200 with `"halted":true` and `"running":null`. `POST /api/send` while
  halted returns HTTP 409 with `{"error":"halted"}`. `POST /api/resume`
  returns HTTP 200 with `{"status":"ok"}`, and the next `POST /api/send`
  returns HTTP 200 with `{"sent":"13 41 01","reply":"21","status":"ok"}` over
  the same serial device.
- Device disappearance under a running server. A fresh
  `serve --serial <pty> --timeout-ms 500 --token <random> --log <temporary file>`
  starts with the fake robot answering, and one baseline `POST /api/send`
  returns HTTP 200 with `{"sent":"13 41 01","reply":"21","status":"ok"}`.
  The fake robot is then killed; its exit closes the pty master side and the
  `/dev/pts/N` node disappears while the same server process keeps running,
  with no restart. Each following request has a hard `curl --max-time 5` limit
  and must finish within 5 seconds senza fonte. `POST /api/send` returns HTTP 500 with
  `{"error":"I/O error while sending command bytes 13 41 01: Input/output error"}`
  in tens of milliseconds: this is a clean I/O error, not a silent timeout,
  and the server stays alive. `GET /api/health` returns HTTP 200 with
  `"ok":true`, `"mode":"serial"`, `"halted":false`, `"running":null` and
  `"timeoutMs":500`. `POST /api/reconnect` returns HTTP 502 with
  `{"connected":false,"error":"/dev/pts/N (No such file or directory)"}` naming
  the missing path, and `GET /api/health` still returns HTTP 200 with the same
  alive fields. The next `POST /api/send` returns HTTP 500 with
  `{"error":"link is closed; cannot send frame 13 41 01"}`, bounded and
  without hanging the server. The `--log` file holds exactly three physical
  lines, each one valid JSON object: the baseline reply `15`, the
  vanished-device I/O error and the closed-link error; the script parses each
  line with Python `json.loads` and checks the UTC timestamp, command, bytes
  and error text.

The serial smoke test proves that `StreamLink.openSerial` opens a real
operating-system character device node from the current user, writes a frame
and reads the reply byte, and that the timeout deadline and missing-path error
work in the built jar. With the real jar over the same pseudo-terminal device
node and a loopback HTTP bridge, it also proves that `serve --serial` times
out when the fake robot stops answering, that `POST /api/reconnect` reopens
the same path and returns `{"connected":true}` while the server stays alive,
that a later send works once the fake robot answers again, and that
`POST /api/halt` during a real serial routine stops it with `"stopped":true`,
health reports `"halted":true`, send is refused with HTTP 409 and resume lets
the next send succeed. It also proves, on the same kind of pseudo-terminal
device node, what a running serial server does when the device disappears:
after the fake robot is killed and the pty node is gone, the next
`POST /api/send` returns HTTP 500 with a clean I/O error rather than a silent
timeout, `GET /api/health` still returns HTTP 200, `POST /api/reconnect`
returns HTTP 502 with `connected:false` naming the path, a following
`POST /api/send` returns HTTP 500 with the closed-link error, and each failed
send is written to the `--log` file as one well-formed JSON line. It does not
prove real RFCOMM over Bluetooth, a real `/dev/tty.*` device on macOS, a real
Bluetooth adapter, a pulled cable or a crashed Bluetooth driver on real
hardware, removal of a real serial device on real drivers, real robot timing,
or real hardware failure behavior; no real serial adapter or robot was used.

### 8. Host smoke test

From the repository root, `bash tools/check_host_smoke.sh` starts the built jar
on a real network address and checks the token rule there. It needs JDK 17 and
`curl`. If the jar is missing, the script builds it with
`bash tools/build_control.sh`; when `java` or `curl` is missing it prints one
`OK skip` line and exits 0. When no non-loopback IPv4 address is available it
prints one `OK skip` line naming that reason and exits 0.

The script picks the first usable non-loopback IPv4 address from
`hostname -I` (falling back to `ip -4 addr`). It starts
`java -jar control/pc/build/idroid-control.jar serve --host <address> --port 0 --token <random> --log <temporary file>`
in the background, reads the printed `Listening on http://...:PORT` line, and
uses an ephemeral port. `--log` turns on the command log. For the IPv4 address
and again for IPv6 loopback `::1` when available, it checks: `GET /api/health`
with no token gives HTTP 401; `GET /api/health` with the right `X-Auth-Token`
gives HTTP 200; `GET /` without a token gives HTTP 200; and
`GET /api/commands` with the token gives HTTP 200. Without any `--token` (and
with `IDROID_TOKEN` unset) the same `--host <address>` must exit 1 with the
refusal line and no listening line. `--host not-an-address` must exit 2 with
the resolution error. If IPv6 `::1` is unavailable, one `OK skip` line says so.

The script prints one `OK` line per check, ends with
`Host smoke: 12 ok, 0 failed` when IPv6 is available (7 checks without it),
and stops on the first failure with the command, the expected result, the
actual result and the captured output. An exit trap kills any server it
started and removes the temporary directory and log. The host smoke test
proves that the built jar binds a real non-loopback IPv4 address and IPv6
loopback `::1`, enforces the token on those bindings, refuses a non-loopback
bind without a token with exit 1, and rejects an unresolvable host with exit
2. It does not prove the network path from a real phone on the same network,
firewall rules, a real Bluetooth adapter, or macOS behavior.

### 9. Concurrency smoke test

From the repository root, `bash tools/check_concurrency_smoke.sh` starts the
built jar and sends overlapping HTTP requests. It needs JDK 17 and `curl`;
when `java` or `curl` is missing it prints one `OK skip` line and exits 0. The
script runs `bash tools/build_control.sh`, starts
`java -jar control/pc/build/idroid-control.jar serve --host 127.0.0.1 --port 0 --token <random> --log <temporary file>`,
and uses `scripts/demo.txt` with `delayMs` 1000 (three pauses of one second)
to keep a run busy. It prints one `OK` line per check, ends with
`Concurrency smoke: 21 ok, 0 failed`, and stops on the first failure with the
command, the expected result, the actual result and the output. An exit trap
kills the server with `kill` and `wait` and removes the temporary directory
and log. The 21 checks cover:

- `serve` starts on `127.0.0.1` with an ephemeral port, a token and `--log`.
- While the first `POST /api/run` is in flight, a second `POST /api/run`
  answers HTTP 409 with `{"error":"routine already running: demo.txt"}`. The
  first run completes with all four frames, and the log has exactly its four
  entries; the refused run wrote no frame.
- `POST /api/halt` during a running routine answers HTTP 200; the run's own
  response reports `"stopped":true` and `"status":"failed"` before all four
  frames; the log confirms that it stopped before writing all four frames.
- `GET /api/health` while halted reports `"halted":true` and `"running":null`.
  `POST /api/send` and `POST /api/run` while halted answer HTTP 409 with
  `{"error":"halted"}` and write no log entry. `POST /api/resume` answers HTTP
  200, health reports `"halted":false`, and the next `POST /api/run` completes
  all four frames.
- Eight simultaneous `POST /api/send` requests for the eight catalog commands
  all answer HTTP 200 with `"reply":"21"`. `GET /api/log` then has exactly
  eight new entries, each valid JSON with the exact 3-byte frame, reply `"15"`,
  no interleaving or truncation, and the eight timestamps are in nondecreasing
  order.
- With 510 extra valid JSON Lines entries appended to the temporary log,
  `GET /api/log?limit=0` returns HTTP 200 with `[]`, `GET /api/log?limit=-1`
  returns HTTP 400 with `{"error":"limit must be a non-negative integer"}`, and
  `GET /api/log?limit=501` returns HTTP 200 clamped to the last 500 entries.

The concurrency smoke test proves that the built jar refuses a second routine
on the same link, stops a routine on halt and runs again after resume,
serialises eight simultaneous sends without interleaving or truncating log
entries, and matches the documented `/api/log` limit answers on loopback. It
uses the offline simulator only; it does not open a real serial device or
RFCOMM link, contact a real robot, or prove concurrent behaviour on real
hardware.

### 10. Watchdog smoke test

From the repository root, `bash tools/check_watchdog_smoke.sh` tests the built
jar's opt-in idle guard with real loopback HTTP. It needs Python 3, JDK 17 and
`curl`; when `python3`, `java` or `curl` is missing it prints one `OK skip`
line and exits 0. The script runs `bash tools/build_control.sh`, starts
`java -jar control/pc/build/idroid-control.jar serve --host 127.0.0.1 --port 0 --token <random> --watchdog-ms 1000`,
and also starts fresh servers with `--watchdog-ms 500` and `--watchdog-ms 1000`
for the reported keepalive interval checks. It uses `scripts/demo.txt` with
`delayMs` 1250 (three pauses of 1250 ms senza fonte). Every `curl` call uses
`--max-time 5`. It prints one `OK` line per check, ends with `Watchdog smoke: 16 ok, 0 failed`, and stops on the first failure with the command, the expected result, the actual result and the output. An exit trap kills any background `curl` and the server with `kill` and `wait` and removes the temporary directory and log. The 16 checks cover:

- `GET /api/health` on the idle watchdog server answers HTTP 200 with
  `"watchdogMs":1000`, `"watchdogArmed":false` and `"keepaliveMs":333`.
- A `POST /api/run` with no further request is stopped by the guard in bounded
  time (observed about 1020 ms senza fonte) and answers HTTP 200 with exactly
  `{"name":"demo.txt","frames":4,"sent":1,"failed":1,"status":"failed","stopped":true,"stopReason":"watchdog"}`.
- `GET /api/health` after that stop answers HTTP 200 with `"main":1`,
  `"halted":false`, `"running":null`, `"watchdogMs":1000`,
  `"watchdogArmed":false` and `"keepaliveMs":333`, so the server stays alive
  and the timer is disarmed.
- `POST /api/send` after the guard stop answers HTTP 200 with
  `{"sent":"13 41 01","reply":"21","status":"ok"}`, so halt is not left set.
- A `POST /api/run` with `GET /api/health` every 300 ms senza fonte completes with HTTP 200
  and `{"name":"demo.txt","frames":4,"sent":4,"failed":0,"status":"ok"}`
  (not stopped), observed in about 4.0 s.
- A `GET /api/health` while that run is in progress answers HTTP 200 with
  `"watchdogMs":1000`, `"watchdogArmed":true`, `"keepaliveMs":333` and
  `"running":"demo.txt"`.
- A `POST /api/run` with wrong-token `GET /api/health` requests every 300 ms senza fonte
  (HTTP 401 each) still stops by the guard with HTTP 200 and the same stopped
  body as the silent run.
- `GET /api/health` after that 401 run answers HTTP 200 with `"main":7`,
  `"halted":false`, `"running":null`, `"watchdogArmed":false` and
  `"keepaliveMs":333`.
- With no `--watchdog-ms` option, `GET /api/health` answers HTTP 200 with
  `"watchdogMs":0`, `"watchdogArmed":false` and `"keepaliveMs":0`.
- With the guard off, the same `POST /api/run` completes with HTTP 200 and
  `{"name":"demo.txt","frames":4,"sent":4,"failed":0,"status":"ok"}`,
  observed in about 3.8 s senza fonte.
- On a `--watchdog-ms 500` server, `GET /api/health` answers HTTP 200 with
  `"watchdogMs":500`, `"watchdogArmed":false` and `"keepaliveMs":166`.
- On the `--watchdog-ms 500` server, authenticated pings every reported
  `keepaliveMs` (166 ms senza fonte) complete the run with HTTP 200 and `status: ok`.
- On the `--watchdog-ms 500` server, a run with no request stops with
  `"stopped":true` and `"stopReason":"watchdog"`.
- On a `--watchdog-ms 1000` server, `GET /api/health` answers HTTP 200 with
  `"watchdogMs":1000`, `"watchdogArmed":false` and `"keepaliveMs":333`.
- On the `--watchdog-ms 1000` server, authenticated pings every reported
  `keepaliveMs` (333 ms senza fonte) complete the run with HTTP 200 and `status: ok`.
- On the `--watchdog-ms 1000` server, a run with no request stops with
  `"stopped":true` and `"stopReason":"watchdog"`.

#### Measured keepalive behaviour before the change

With the built jar (`control/pc/build/idroid-control.jar`) and `scripts/demo.txt`
with `delayMs` 1250, the earlier fixed 1000 ms senza fonte page interval behaved as follows:

- At `--watchdog-ms 500`, the run with no request stopped with
  `{"name":"demo.txt","frames":4,"sent":1,"failed":1,"status":"failed","stopped":true,"stopReason":"watchdog"}`;
  the runs with authenticated `GET /api/health` every 1000 ms senza fonte and at
  `max(1000, watchdogMs / 3)` (also 1000 ms senza fonte) stopped with the same body,
  because no ping arrived before the 500 ms senza fonte guard fired.
- At `--watchdog-ms 1000`, the run with no request stopped with the same stopped
  body (sent 1, failed 1); the runs with pings every 1000 ms senza fonte completed with
  `{"name":"demo.txt","frames":4,"sent":4,"failed":0,"status":"ok"}` because the
  ping arrived just inside the guard.
- At `--watchdog-ms 2000`, the no-request run stopped with sent 2 and failed 1;
  the 1000 ms senza fonte ping runs completed with status ok and sent 4.
- At `--watchdog-ms 3000`, the no-request run stopped with sent 3 and failed 1;
  the 1000 ms senza fonte ping runs completed with status ok and sent 4.

The measurements showed no reason to change the interval for `watchdogMs >= 3000`;
`keepaliveMs` keeps `floor(watchdogMs / 3)` there.

The watchdog smoke test proves the option and JSON behaviour with the built jar
over loopback HTTP and the offline simulator. It does not open a real serial
link, drive a real browser or phone, simulate a lost Wi-Fi connection or real
network path, or send to a real robot; the page keepalive script is also
executed under Node.js with a fake page by the page JavaScript smoke test
below, not in a real browser.

### 11. Page JavaScript smoke test

`bash tools/check_page_js_smoke.sh` runs the control page's inline JavaScript
from the real served page under Node.js. It needs Node.js (checked first with
`node --version`), Python 3, JDK 17 and `curl`. When `node`, `python3`, `java`
or `curl` is missing, it prints one `OK skip` line and exits 0. The script runs
`bash tools/build_control.sh` and uses
`control/pc/build/idroid-control.jar`. It starts
`java -jar control/pc/build/idroid-control.jar serve --host 127.0.0.1 --port 0 --token <random> --log <temporary file>`,
asks the operating system for an ephemeral port, fetches `GET /` with `curl`
and the `X-Auth-Token` header, and extracts the inline `<script>` block into a
temporary file. It fails loudly when `GET /` is not HTTP 200 or the HTML has
no non-empty inline `<script>` block.

The extracted script runs under `node` with a minimal fake page supplied inside
the smoke script. `document.getElementById` and `document.querySelector` return
stub elements that record their state, text, children, event listeners and
clicks. A `fetch` stub records each request method, path, headers and body and
returns JSON chosen per path. `setInterval` and `setTimeout` record their
delays without firing. A `localStorage` stub records every write. The script
prints one `OK` line per check, with command, expected and actual values, and
finishes with `Page JS smoke: 7 ok, 0 failed`. An exit trap kills and waits for
the server and removes the temporary directory. The 7 checks cover: with
health answering `keepaliveMs: 0` and `running: "demo.txt"` the page sets no
keepalive timer; with health answering `keepaliveMs: 666`, `watchdogMs: 2000`
and `running: "demo.txt"` it sets exactly one active timer at 666 ms senza fonte, catching
a regression to `max(1000, watchdogMs / 3)`; setting `#hex-frame` to
`13 41 01` and clicking `#hex-send` issues `POST /api/send` with the
`X-Auth-Token` header and body `{"hex":"13 41 01"}`; clicking `#stop-button`
issues `POST /api/halt`; the first click on `#resume-button` while halted
issues no request and changes its text to `Tap again to confirm Resume`; the
second click issues `POST /api/resume`; and the token never reaches
`localStorage` (0 writes recorded).

The forced-failure mode `bash tools/check_page_js_smoke.sh --force-fail` uses
one deliberately wrong expected value (667 ms senza fonte instead of 666 ms senza fonte for the
keepalive timer), exits 1 with a clean `FAIL` block, and still kills and waits
for the server and removes the temporary directory, leaving no orphan process.
The workflow now enumerates 56 checks, including
`Check control/pc page JavaScript smoke test`.

The page JavaScript smoke test proves that the inline script served by the real
jar can be extracted and executed under Node.js with a fake page, and that the
listed timers, requests, auth header, button states and storage writes happen.
It does not prove behaviour in a real browser's DOM and event loop: no browser
engine executes the page, no timer callback actually fires, no layout or CSS is
rendered, and `fetch` returns stubbed JSON instead of real HTTP. It does not
prove behaviour on a real phone, a real network, a lost Wi-Fi connection or a
real robot.

## What has NOT been tried on a real robot

Nothing in `control/pc` has been tested on real hardware. Every statement below comes only from the fascicoli, from our reading of them, or from the offline simulator and the tests. The tool has never sent a frame to a real robot, and no real robot has ever sent a reply to it.

- The `InternalWrite1` frame format: type 19, exactly 3 bytes senza fonte, the bit split in byte 1, the module address range 0-6, the register index range 0-31 and the value range 0-255. These come from the protocol and I2C documents in the corpus. The tool implements and validates them, but they have not been observed on hardware.
- The module address mapping 0-6 (Brain, Head, Base, Voice/Motherboard, Arms, Hand, URC). It comes from the documents. It has not been checked against a real robot.
- The eight commands and their bytes. The frames and confidence come from the command documents and our choices for values. The command output itself says that these commands have not been tested on a real robot.
- The reply frames `InternalWriteOk` (21, `15`) and `InternalWriteErr` (20, `14`), their one-byte length, their direction and their meaning. They come from the Bluetooth chunk document. These frames have not been seen on a real robot. The rule that one reply can be paired with one write only through strict serialisation is our reading, not a documented fact; it has not been tested on hardware.
- The `SimulatedLink` behaviour: Ok for address 0-6, Err above 6, rejection of other chunk types, and the forced error from `failNext()`. This simulator encodes our reading of the protocol and has never been compared with a real robot. `failNext()` is a test feature, not robot behaviour.
- The serial transport: `StreamLink`, `StreamLink.openSerial`, the `--port` and `--timeout-ms` options, the Linux `rfcomm bind` command, `/dev/rfcomm0`, and the macOS `/dev/tty.*` path. The Java test runner exercises `StreamLink` over byte-array streams and a temporary file for `openSerial`; `tools/check_serial_smoke.sh` runs the built jar over a Linux pseudo-terminal slave device node (`/dev/pts/...`) against a fake robot on the master side, covering the reply and silent-timeout paths of `send` and, through `serve --serial` on the same device node, the `/api/send` timeout, `POST /api/reconnect`, halt and resume during a running routine, and device disappearance (the fake robot is killed so the pty node is gone while the server keeps running). No test opens a real RFCOMM device, a macOS `/dev/tty.*` device, or a Bluetooth adapter, no test removes a real serial device or cable, and no test uses a real Bluetooth driver. The reply deadline (default 2000 ms senza fonte), its `--timeout-ms` range, the timeout message, serialisation and extra-byte buffering are tested with in-memory streams, a temporary file and the pseudo-terminal only; their behaviour on a real Bluetooth link, real robot timing and real hardware failure is untested. The `doctor` mode cannot prove a real RFCOMM link works; it only shows that the path and permissions look right.
- The `RobotSession` counters and its error handling. They are tested with the simulator, byte-array streams and fake `Link` objects only. They have not been tested with real replies from a real robot.
- The script runner: `run`, `--keep-going`, `--port`, `--log`, the script file format, its timeout handling, and the cooperative stop flag. `run` is tested only with `SimulatedLink` and in-memory `StreamLink` streams. No test or real run has sent a script to a real robot. Stopping on a real Err or timeout, continuing after one with `--keep-going`, running a script over a real RFCOMM device, and the routine pause and stop timing on real hardware are untested on hardware; the offline test checks only that a stop during a 2000 ms senza fonte pause finishes well under one second.
- The log replayer: `replay`, `ReplayRunner`, `--from`, `--to`, `--delay-ms`, `--dry-run`, `--keep-going`, `--port` and `--timeout-ms`. It is tested offline with `SimulatedLink`, a recording `Link`, temporary log files and loopback-only or absent serial paths. No replay has run against a real robot or a real RFCOMM device, no real serial timeout or real robot reply has been replayed, and `--port` was checked only for a missing device path and for `--dry-run` not opening it.
- The command log: `CommandLog`, `--log`, `GET /api/log` and the page section. They are tested offline with `SimulatedLink`, temporary files and loopback HTTP. A real robot session log, two processes writing the same log file at once, log rotation or truncation while `serve` runs, a full disk, and permission failures other than an unwritable path are untested; no real browser or phone has displayed the page command log section.
- The HTTP bridge and its page: `serve`, `--port`, `--host`, `--serial`, `--timeout-ms`, `--log`, `--token`, `IDROID_TOKEN`, `X-Auth-Token`, HTTP 401, the API endpoints including `GET /api/log`, `GET /api/doctor`, `POST /api/halt`, `POST /api/resume`, `POST /api/reconnect`, `GET /`, their JSON and HTML output, the request log, HTTP 400 on bad input and HTTP 403 on a non-loopback client. The bridge is tested in-process with `SimulatedLink`, a slow fake link and a temporary regular file through `StreamLink` on a loopback ephemeral port, and `tools/check_bridge_smoke.sh` starts the built jar with `serve --port 0 --token ... --log <temporary file>` and sends real HTTP requests over loopback to the simulator-backed bridge. The page tests fetch the HTML over loopback and check its markup and ids; the page JavaScript smoke test also runs the inline script under Node.js with a fake page and clicks the send, STOP and Resume controls there, but no test renders the page in a real browser or on a phone, clicks the environment panel button, clicks Reconnect, watches a live health poll or real timer, or makes the page send to a real robot. Reconnect is tested with the simulator, a temporary regular file and the Linux pseudo-terminal device node in `tools/check_serial_smoke.sh`, not on a real RFCOMM device; no test proves that a real RFCOMM link is restored or that its configured deadline is used on real hardware after reconnect. Reconnect and send after the device disappears are tested only by killing the fake robot and closing the loopback-side pseudo-terminal in that script; no test proves how a real USB serial adapter, a pulled cable, a real RFCOMM device or a crashed Bluetooth driver behaves. `GET /api/doctor` is tested only with the simulator and an explicit temporary device path, not on a real RFCOMM device, and the doctor mode still cannot prove a real RFCOMM link works; it only shows that the path and permissions look right. The routine buttons, routine log lines, `/api/scripts` and `/api/run` are tested against `scripts/demo.txt` with the simulator and over the pseudo-terminal device node through `serve --serial` in `tools/check_serial_smoke.sh`, not with a real robot; the page routine buttons are not clicked in a browser. The emergency stop during a routine is tested with a slow fake link and over the pseudo-terminal device node, not with a real RFCOMM link or a real robot, so how quickly a stop reaches real hardware and whether the robot stops moving are untested; the panic stop for a moving robot is still the power switch. No test or real run has started `serve --serial` on a real RFCOMM device, sent commands through the bridge to a real robot, or exercised the `/api/send` timeout response on a real serial link; `tools/check_serial_smoke.sh` exercises the timeout, reconnect, device-disappearance and halt/resume paths only over the pseudo-terminal device node. `GET /api/health` reports `timeoutMs` in the loopback simulator tests and over the pseudo-terminal; a configured deadline on a real RFCOMM link through `serve --serial` is untested. The 403 branch for a non-loopback client on a loopback bind is checked only through the client-rule helper; no test sends a request from a second host or a real phone. By default the bridge is loopback only; `--host` can bind a non-loopback address only with a token. `tools/check_host_smoke.sh` starts the built jar on a real non-loopback IPv4 address and on IPv6 loopback `::1`, checks the token rule and endpoints there, and checks the no-token refusal and bad-host usage error. `tools/check_concurrency_smoke.sh` starts the built jar on loopback with the simulator, checks the 409 refusal of a second routine, halt during a run followed by resume, 8 simultaneous sends and the `/api/log` limits, and does not prove concurrent access to a real serial link or a real robot. No test or real run needs root, opens the page from a real phone, or proves the network path between a phone and a PC, firewall rules, or the token warning display on a phone. The token is optional on loopback only and is not a security boundary; on a non-loopback bind it travels unencrypted on the local network. The token prompt and retry flow in the page script were not exercised in a real browser; the page JavaScript smoke test enters the token and checks the X-Auth-Token header and that localStorage records no write in a fake page, while token in page memory, URL and page source checks are static HTML tests, and the timing of the token comparison was not measured against an attacker. Any local process can read `IDROID_TOKEN`, and a local attacker with the same user account can read the token or the page memory. The watchdog (`--watchdog-ms`) is tested with the simulator and loopback HTTP in the Java tests and `tools/check_watchdog_smoke.sh`: the guard stops a silent run, authenticated `/api/health` requests reset the timer, 401 responses do not, the guard off leaves the long run complete, and at 500 ms senza fonte and 1000 ms senza fonte the reported `keepaliveMs` (166 ms senza fonte and 333 ms senza fonte) pings let the run finish. The page keepalive script is checked with static HTML tests and with the Node.js fake-page smoke test (timers recorded, not fired), and has not run in a real browser or on a real phone, so the browser timer itself, its jitter, and the 50 ms senza fonte lower floor at very small watchdog values are untested in a live page; no test simulates a real phone losing Wi-Fi, a dropped network path, a real serial link staying open across a guard stop, or a real robot stopped by the guard.
- What a real robot does when it receives these frames: whether it accepts chunk type 19, whether it answers with type 20 or 21, how long it takes, what happens on a malformed or partial reply, and whether a register write has the expected effect. All of this is unknown to us.
- Safety on real hardware. A write can change a register on a module, and we do not know the effect on a real robot. The tool has no hardware safety checks. Treat it as untested on hardware and do not run it against a robot without your own bench checks.

`control/pc` is our own control tool. It is not the original De Agostini PC Control software, and its safety on real hardware is untested.
