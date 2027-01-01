#!/usr/bin/env bash
# check_serial_smoke.sh - test the built control/pc jar over a pseudo-terminal device node.
#
# Usage (from any directory):
#   bash tools/check_serial_smoke.sh
#
# Needs Python 3 (for the standard pty module), JDK 17 (java, javac, jar) and
# curl. It builds control/pc/build/idroid-control.jar with tools/build_control.sh,
# then lets a Python fake robot own the slave side of a pty pair. The fake
# robot prints the slave device path, reads the 3-byte InternalWrite1 frame
# (ChunkType 19, hex 0x13) and checks for GO_FORWARD (13 41 01). In reply mode
# it answers with the single byte 0x15 (InternalWriteOk, 21) after a short
# delay. In silent mode it reads the frame and never answers, so the jar must
# hit its --timeout-ms deadline.
#
# The CLI send mode defines --port <device> and encode:<command> (or hex:...);
# --serial belongs to serve, not send. The checks use the existing send
# options exactly as Main prints them.
#
# Then the script starts `serve --serial <pty> --timeout-ms 500` against a
# bridge-mode fake robot that stays on the same pty pair and switches between
# reply and silent through a mode file. It proves:
#   - POST /api/send reaches the fake robot over the real device node.
#   - With the fake robot silent, POST /api/send times out.
#   - POST /api/reconnect returns HTTP 200 with connected:true while the same
#     path stays open; health still answers; the next send succeeds once the
#     fake robot answers again.
#   - POST /api/halt during a POST /api/run of scripts/demo.txt (delayMs 1000)
#     stops the run before its next frame; health reports halted:true; a send
#     while halted returns HTTP 409; resume lets the next send succeed.
#
# Finally it starts a fresh serial server with the fake robot answering,
# proves one baseline POST /api/send, then kills the fake robot so the PTY
# node disappears while the server keeps running. With a 5 s hard limit on
# each request it proves: POST /api/send returns HTTP 500 with a clean I/O
# error (not a timeout) and the server survives; GET /api/health still
# returns HTTP 200; POST /api/reconnect returns HTTP 502 with connected:false
# naming the path; a following POST /api/send returns HTTP 500 with the
# closed-link error; and the command log holds one well-formed JSON line per
# failure.
#
# It prints one OK line per check and finishes with `Serial smoke: N ok, 0 failed`.
# The Python helper, the HTTP server and any background request are stopped
# with kill and wait in an exit trap, and the temporary directory is removed.
# When python3, java or curl is missing, it prints one OK skip line and exits 0.

set -eu

# Skip cleanly when a required runtime is missing.
if ! command -v python3 >/dev/null 2>&1; then
    echo "OK skip: python3 is missing; the serial smoke test needs Python 3"
    exit 0
fi
if ! command -v java >/dev/null 2>&1; then
    echo "OK skip: java is missing; the serial smoke test needs JDK 17"
    exit 0
fi
if ! command -v curl >/dev/null 2>&1; then
    echo "OK skip: curl is missing; the serial smoke test needs curl"
    exit 0
fi

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

JAR_FILE="control/pc/build/idroid-control.jar"
EXPECTED_FRAME="13 41 01"
EXPECTED_REPLY="15"
SEND_SPEC="encode:GO_FORWARD"

echo "== Build =="
bash tools/build_control.sh

TOKEN=""
if command -v od >/dev/null 2>&1 && [[ -r /dev/urandom ]]; then
    TOKEN="$(od -An -tx1 -N16 /dev/urandom | tr -d ' \n')"
fi
if [[ -z "$TOKEN" ]]; then
    TOKEN="serial-smoke-$(date +%s)-$$-$RANDOM"
fi

TMP_DIR="$(mktemp -d)"
HELPER_PID=""
SERVER_PID=""
RUN_PID=""
FAKE_ROBOT="$TMP_DIR/fake_robot.py"
HELPER_OUT="$TMP_DIR/helper.out"
HELPER_ERR="$TMP_DIR/helper.err"
SERVER_OUT="$TMP_DIR/serve.out"
SERVER_ERR="$TMP_DIR/serve.err"
CMD_OUT="$TMP_DIR/command.out"
BODY_FILE="$TMP_DIR/body"
MODE_FILE="$TMP_DIR/robot_mode"
LOG_FILE="$TMP_DIR/command-log.jsonl"
BASE_URL=""
OK_COUNT=0
LAST_COMMAND=""
LAST_OUTPUT=""
LAST_STATUS=""
LAST_LOG_COUNT=0
ACTUAL_CODE=""
ACTUAL_BODY=""
CURL_ERR=""
LAST_ELAPSED_MS=0
PTY_PATH=""

stop_helper() {
    if [[ -n "$HELPER_PID" ]]; then
        kill "$HELPER_PID" 2>/dev/null || true
        wait "$HELPER_PID" 2>/dev/null || true
        HELPER_PID=""
    fi
}

stop_server() {
    if [[ -n "$SERVER_PID" ]]; then
        kill "$SERVER_PID" 2>/dev/null || true
        wait "$SERVER_PID" 2>/dev/null || true
        SERVER_PID=""
    fi
}

stop_run_client() {
    if [[ -n "$RUN_PID" ]]; then
        kill "$RUN_PID" 2>/dev/null || true
        wait "$RUN_PID" 2>/dev/null || true
        RUN_PID=""
    fi
}

cleanup() {
    stop_run_client
    stop_server
    stop_helper
    if [[ -n "${TMP_DIR:-}" && -d "$TMP_DIR" ]]; then
        rm -rf "$TMP_DIR"
    fi
}
trap cleanup EXIT

cat >"$FAKE_ROBOT" <<'PY'
#!/usr/bin/env python3
"""Fake robot on the slave side of a pseudo-terminal pair.

Usage:
  fake_robot.py reply|silent
  fake_robot.py bridge <mode-file>

Prints the slave device path (for example /dev/pts/3), keeps the master and
slave file descriptors open, reads 3-byte InternalWrite1 frames (ChunkType 19,
hex 0x13), and replies with 0x15 (InternalWriteOk, 21).

- reply: reads one GO_FORWARD frame (13 41 01), waits 0.1 s, writes 0x15, then
  keeps the pair open until killed.
- silent: reads one GO_FORWARD frame, never answers, and keeps the pair open
  until killed.
- bridge <mode-file>: stays on the same pty pair and reads 3-byte frames in a
  loop. When <mode-file> contains "reply" it answers each frame with 0x15;
  when it contains "silent" it reads the frame and does not answer. The caller
  switches modes by rewriting the file; the device path never changes.
"""
import os
import pty
import sys
import time
import tty

EXPECTED_FRAME = bytes.fromhex("13 41 01")  # GO_FORWARD: 13 41 01
FRAME_LENGTH = 3  # InternalWrite1 is 3 bytes; ChunkType 19 is decimal for 0x13
REPLY_OK = b"\x15"  # InternalWriteOk (21)


def read_exact(fd, count):
    data = b""
    while len(data) < count:
        chunk = os.read(fd, count - len(data))
        if not chunk:
            raise EOFError("PTY closed after %d of %d bytes" % (len(data), count))
        data += chunk
    return data


def read_mode(mode_file):
    with open(mode_file, "r", encoding="utf-8") as handle:
        return handle.read().strip()


def serve_bridge(master_fd, mode_file):
    while True:
        try:
            frame = read_exact(master_fd, FRAME_LENGTH)
        except (EOFError, OSError) as error:
            print("fake robot failed to read a frame: %s" % (error,), file=sys.stderr, flush=True)
            return 4
        if frame[0] != 0x13:
            print(
                "fake robot expected an InternalWrite1 frame starting with 13, got %s"
                % (frame.hex(" "),),
                file=sys.stderr,
                flush=True,
            )
            return 3
        try:
            mode = read_mode(mode_file)
        except OSError as error:
            print("fake robot cannot read %s: %s" % (mode_file, error), file=sys.stderr, flush=True)
            return 6
        if mode == "silent":
            continue
        if mode != "reply":
            print("fake robot unknown mode %r in %s" % (mode, mode_file), file=sys.stderr, flush=True)
            return 6
        try:
            os.write(master_fd, REPLY_OK)
        except OSError as error:
            print("fake robot failed to write the reply: %s" % (error,), file=sys.stderr, flush=True)
            return 5


def main():
    bridge_mode = len(sys.argv) == 3 and sys.argv[1] == "bridge"
    if bridge_mode:
        mode = "bridge"
        mode_file = sys.argv[2]
    elif len(sys.argv) == 2 and sys.argv[1] in ("reply", "silent"):
        mode = sys.argv[1]
        mode_file = None
    else:
        print("usage: fake_robot.py reply|silent|bridge <mode-file>", file=sys.stderr, flush=True)
        return 2

    master_fd, slave_fd = pty.openpty()
    # Raw mode makes the single reply byte visible to the reader at once and
    # turns off echo and line buffering on the slave terminal.
    tty.setraw(slave_fd)
    slave_path = os.ttyname(slave_fd)
    print(slave_path, flush=True)

    if bridge_mode:
        return serve_bridge(master_fd, mode_file)

    try:
        frame = read_exact(master_fd, FRAME_LENGTH)
    except (EOFError, OSError) as error:
        print("fake robot failed to read the frame: %s" % (error,), file=sys.stderr, flush=True)
        return 4

    if frame != EXPECTED_FRAME:
        print(
            "fake robot expected frame %s, got %s"
            % (EXPECTED_FRAME.hex(" "), frame.hex(" ")),
            file=sys.stderr,
            flush=True,
        )
        return 3

    if mode == "reply":
        time.sleep(0.1)
        try:
            os.write(master_fd, REPLY_OK)
        except OSError as error:
            print("fake robot failed to write the reply: %s" % (error,), file=sys.stderr, flush=True)
            return 5
    # In silent mode no reply is written. Keep both ends open until killed.
    while True:
        time.sleep(1.0)


if __name__ == "__main__":
    sys.exit(main())
PY

combined_output() {
    local out_file="$1"
    local err_file="$2"

    if [[ -s "$out_file" ]]; then
        printf '%s\n' '--- stdout ---'
        cat "$out_file"
    fi
    if [[ -s "$err_file" ]]; then
        printf '%s\n' '--- stderr ---'
        cat "$err_file"
    fi
}

fail() {
    local description="$1"
    local expected="$2"
    local actual="$3"
    echo "FAIL: $description" >&2
    echo "  command: ${LAST_COMMAND:-<none>}" >&2
    echo "  expected: $expected" >&2
    echo "  actual: $actual" >&2
    echo "  output:" >&2
    if [[ -n "$LAST_OUTPUT" ]]; then
        printf '%s\n' "$LAST_OUTPUT" >&2
    else
        echo "  (no output)" >&2
    fi
    if [[ -s "$HELPER_ERR" ]]; then
        echo "  fake robot stderr:" >&2
        cat "$HELPER_ERR" >&2
    fi
    if [[ -n "${SERVER_OUT:-}" && -s "$SERVER_OUT" ]]; then
        echo "  server stdout:" >&2
        cat "$SERVER_OUT" >&2
    fi
    if [[ -n "${SERVER_ERR:-}" && -s "$SERVER_ERR" ]]; then
        echo "  server stderr:" >&2
        cat "$SERVER_ERR" >&2
    fi
    echo "Serial smoke: $OK_COUNT ok, 1 failed" >&2
    exit 1
}

run_jar() {
    LAST_COMMAND="java -jar $JAR_FILE $*"
    rm -f "$CMD_OUT"
    set +e
    java -jar "$JAR_FILE" "$@" >"$CMD_OUT" 2>&1
    LAST_STATUS=$?
    set -e
    LAST_OUTPUT="$(cat "$CMD_OUT")"
}

start_helper() {
    local mode="$1"
    shift
    local -a helper_args=("$mode" "$@")
    stop_helper
    : >"$HELPER_OUT"
    : >"$HELPER_ERR"
    LAST_COMMAND="python3 <fake_robot.py> ${helper_args[*]}"
    LAST_OUTPUT=""
    python3 "$FAKE_ROBOT" "${helper_args[@]}" >"$HELPER_OUT" 2>"$HELPER_ERR" &
    HELPER_PID=$!

    local try
    for ((try = 1; try <= 100; try++)); do
        if [[ -s "$HELPER_OUT" ]]; then
            break
        fi
        if ! kill -0 "$HELPER_PID" 2>/dev/null; then
            break
        fi
        sleep 0.05
    done

    if [[ ! -s "$HELPER_OUT" ]]; then
        LAST_OUTPUT="$(cat "$HELPER_ERR")"
        fail "fake robot ($mode) did not print a PTY path" \
            "a printed slave device path under /dev/pts" \
            "helper exited or printed nothing"
    fi
    PTY_PATH="$(head -n 1 "$HELPER_OUT")"
    if [[ -z "$PTY_PATH" || ! -c "$PTY_PATH" ]]; then
        LAST_OUTPUT="$(printf '%s\n%s\n' "$(cat "$HELPER_OUT")" "$(cat "$HELPER_ERR")")"
        fail "fake robot ($mode) printed a usable PTY device path" \
            "a character device node path" \
            "path '$PTY_PATH' is empty or not a character device"
    fi
    echo "PTY path: $PTY_PATH ($mode fake robot)"
}

start_server() {
    stop_server
    : >"$SERVER_OUT"
    : >"$SERVER_ERR"
    LAST_COMMAND="java -jar $JAR_FILE serve --host 127.0.0.1 --port 0 --serial $PTY_PATH --timeout-ms 500 --token <random> --log $LOG_FILE"
    LAST_OUTPUT=""
    java -jar "$JAR_FILE" serve --host 127.0.0.1 --port 0 --serial "$PTY_PATH" \
        --timeout-ms 500 --token "$TOKEN" --log "$LOG_FILE" \
        >"$SERVER_OUT" 2>"$SERVER_ERR" &
    SERVER_PID=$!

    local listen_line=""
    local try
    for ((try = 1; try <= 100; try++)); do
        if [[ -s "$SERVER_OUT" ]]; then
            listen_line="$(grep -m 1 '^Listening on http://127\.0\.0\.1:[0-9][0-9]*$' "$SERVER_OUT" || true)"
            if [[ -n "$listen_line" ]]; then
                break
            fi
        fi
        if ! kill -0 "$SERVER_PID" 2>/dev/null; then
            break
        fi
        sleep 0.1
    done
    if [[ -z "$listen_line" ]]; then
        LAST_OUTPUT="$(combined_output "$SERVER_OUT" "$SERVER_ERR")"
        fail "serve starts on 127.0.0.1 over the serial device node" \
            "the server stays running and prints Listening on http://127.0.0.1:<port>" \
            "no usable Listening on line"
    fi
    BASE_URL="${listen_line#Listening on }"
    local port="${BASE_URL##*:}"
    if [[ ! "$port" =~ ^[0-9]+$ ]] || (( port < 1 || port > 65535 )); then
        LAST_OUTPUT="$(combined_output "$SERVER_OUT" "$SERVER_ERR")"
        fail "serve prints a usable ephemeral TCP port" \
            "a Listening on URL with a TCP port from 1 to 65535" \
            "line '$listen_line'"
    fi
    echo "Bridge on $BASE_URL with --serial $PTY_PATH ($(cat "$MODE_FILE") fake robot)"
}

now_ms() {
    python3 -c 'import time; print(int(time.time() * 1000))'
}

request() {
    local method="$1"
    local path="$2"
    local data="${3:-}"
    local max_time="${4:-15}"
    local curl_err="$TMP_DIR/request.err"
    local -a curl_args=(-sS --noproxy '*' --max-time "$max_time" -o "$BODY_FILE" -w '%{http_code}' -X "$method" -H "X-Auth-Token: $TOKEN")
    if [[ -n "$data" ]]; then
        curl_args+=(-H 'Content-Type: application/json' -d "$data")
    fi
    LAST_COMMAND="curl -sS --noproxy '*' --max-time $max_time -o <body> -w '%{http_code}' -X $method -H 'X-Auth-Token: \$TOKEN'"
    if [[ -n "$data" ]]; then
        LAST_COMMAND="$LAST_COMMAND -H 'Content-Type: application/json' -d '$data'"
    fi
    LAST_COMMAND="$LAST_COMMAND $BASE_URL$path"

    rm -f "$BODY_FILE" "$curl_err"
    CURL_ERR=""
    local start_ms end_ms
    start_ms="$(now_ms)"
    set +e
    ACTUAL_CODE="$(curl "${curl_args[@]}" "$BASE_URL$path" 2>"$curl_err")"
    local curl_status=$?
    set -e
    end_ms="$(now_ms)"
    LAST_ELAPSED_MS=$((end_ms - start_ms))
    if [[ "$curl_status" -ne 0 ]]; then
        ACTUAL_CODE="000"
    fi
    ACTUAL_BODY=""
    if [[ -f "$BODY_FILE" ]]; then
        ACTUAL_BODY="$(cat "$BODY_FILE")"
    fi
    if [[ -s "$curl_err" ]]; then
        CURL_ERR="$(cat "$curl_err")"
    fi
}

prepare_http_failure_output() {
    LAST_OUTPUT="HTTP $ACTUAL_CODE"
    if [[ -n "$ACTUAL_BODY" ]]; then
        LAST_OUTPUT="$LAST_OUTPUT
$ACTUAL_BODY"
    fi
    if [[ -n "$CURL_ERR" ]]; then
        LAST_OUTPUT="$LAST_OUTPUT
curl stderr: $CURL_ERR"
    fi
}

ok_proof() {
    local description="$1"
    local expected="$2"
    local actual="$3"
    OK_COUNT=$((OK_COUNT + 1))
    echo "OK $description"
    echo "  command: $LAST_COMMAND"
    echo "  expected: $expected"
    echo "  actual: $actual"
}

assert_exact() {
    local description="$1"
    local expected_code="$2"
    local expected_body="$3"
    local expected_text="$4"
    if [[ "$ACTUAL_CODE" != "$expected_code" ]]; then
        prepare_http_failure_output
        fail "$description" "HTTP $expected_code with body $expected_text" "HTTP $ACTUAL_CODE"
    fi
    if [[ "$ACTUAL_BODY" != "$expected_body" ]]; then
        prepare_http_failure_output
        fail "$description" "HTTP $expected_code with body $expected_text" "HTTP $ACTUAL_CODE with body $ACTUAL_BODY"
    fi
    ok_proof "$description" "HTTP $expected_code with $expected_text" "HTTP $ACTUAL_CODE $ACTUAL_BODY"
}

assert_contains() {
    local description="$1"
    local expected_code="$2"
    local expected_text="$3"
    shift 3
    local pattern
    if [[ "$ACTUAL_CODE" != "$expected_code" ]]; then
        prepare_http_failure_output
        fail "$description" "HTTP $expected_code with body containing: $*" "HTTP $ACTUAL_CODE"
    fi
    for pattern in "$@"; do
        if ! printf '%s' "$ACTUAL_BODY" | grep -Fq -- "$pattern"; then
            prepare_http_failure_output
            fail "$description" "HTTP $expected_code with body containing: $pattern" "HTTP $ACTUAL_CODE without the expected body text"
        fi
    done
    ok_proof "$description" "HTTP $expected_code with $expected_text" "HTTP $ACTUAL_CODE $ACTUAL_BODY"
}

assert_timed_exact() {
    local description="$1"
    local max_ms="$2"
    local expected_code="$3"
    local expected_body="$4"
    local expected_text="$5"
    if [[ "$ACTUAL_CODE" != "$expected_code" ]]; then
        prepare_http_failure_output
        fail "$description" "HTTP $expected_code with body $expected_text within ${max_ms} ms" "HTTP $ACTUAL_CODE"
    fi
    if [[ "$ACTUAL_BODY" != "$expected_body" ]]; then
        prepare_http_failure_output
        fail "$description" "HTTP $expected_code with body $expected_text within ${max_ms} ms" "HTTP $ACTUAL_CODE with body $ACTUAL_BODY"
    fi
    if [[ "$LAST_ELAPSED_MS" -gt "$max_ms" ]]; then
        prepare_http_failure_output
        fail "$description" "HTTP $expected_code with body $expected_text within ${max_ms} ms" \
            "HTTP $ACTUAL_CODE $ACTUAL_BODY in ${LAST_ELAPSED_MS} ms"
    fi
    ok_proof "$description" "HTTP $expected_code with $expected_text within ${max_ms} ms" \
        "HTTP $ACTUAL_CODE $ACTUAL_BODY in ${LAST_ELAPSED_MS} ms"
}

assert_timed_contains() {
    local description="$1"
    local max_ms="$2"
    local expected_code="$3"
    local expected_text="$4"
    shift 4
    local pattern
    if [[ "$ACTUAL_CODE" != "$expected_code" ]]; then
        prepare_http_failure_output
        fail "$description" "HTTP $expected_code with body containing: $* within ${max_ms} ms" "HTTP $ACTUAL_CODE"
    fi
    for pattern in "$@"; do
        if ! printf '%s' "$ACTUAL_BODY" | grep -Fq -- "$pattern"; then
            prepare_http_failure_output
            fail "$description" "HTTP $expected_code with body containing: $pattern within ${max_ms} ms" \
                "HTTP $ACTUAL_CODE without the expected body text"
        fi
    done
    if [[ "$LAST_ELAPSED_MS" -gt "$max_ms" ]]; then
        prepare_http_failure_output
        fail "$description" "HTTP $expected_code with body containing: $* within ${max_ms} ms" \
            "HTTP $ACTUAL_CODE $ACTUAL_BODY in ${LAST_ELAPSED_MS} ms"
    fi
    ok_proof "$description" "HTTP $expected_code with $expected_text within ${max_ms} ms" \
        "HTTP $ACTUAL_CODE $ACTUAL_BODY in ${LAST_ELAPSED_MS} ms"
}

fetch_log_count() {
    request GET /api/log
    if [[ "$ACTUAL_CODE" != "200" ]]; then
        prepare_http_failure_output
        fail "GET /api/log returns HTTP 200" "HTTP 200 with a JSON array" "HTTP $ACTUAL_CODE"
    fi
    LAST_LOG_COUNT="$(printf '%s' "$ACTUAL_BODY" | grep -o '{[^{}]*}' | wc -l | tr -d ' ')"
}

validate_command_log() {
    local log_file="$1"
    local vanished_error="$2"
    local closed_error="$3"
    python3 - "$log_file" "$vanished_error" "$closed_error" <<'PY'
import json
import re
import sys

log_path, vanished_error, closed_error = sys.argv[1], sys.argv[2], sys.argv[3]
try:
    with open(log_path, "r", encoding="utf-8") as handle:
        text = handle.read()
except OSError as error:
    print("cannot read command log: %s" % (error,))
    sys.exit(1)
if not text.endswith("\n"):
    print("command log does not end with a newline")
    sys.exit(1)
lines = text.splitlines()
if len(lines) != 3:
    print("expected 3 JSON lines, got %d" % len(lines))
    sys.exit(1)
timestamp_pattern = re.compile(
    r"^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\.[0-9]{3}Z$")
entries = []
for number, line in enumerate(lines, 1):
    try:
        entry = json.loads(line)
    except ValueError as error:
        print("line %d is not valid JSON: %s" % (number, error))
        sys.exit(1)
    if not isinstance(entry, dict):
        print("line %d is not a JSON object" % number)
        sys.exit(1)
    timestamp = entry.get("timestamp")
    if not isinstance(timestamp, str) or not timestamp_pattern.match(timestamp):
        print("line %d has no valid UTC timestamp" % number)
        sys.exit(1)
    if entry.get("command") != "GO_FORWARD" or entry.get("bytes") != "134101":
        print("line %d does not name GO_FORWARD with bytes 134101" % number)
        sys.exit(1)
    entries.append(entry)
if entries[0].get("reply") != "15" or "error" in entries[0]:
    print("first line is not the baseline reply 15")
    sys.exit(1)
if entries[1].get("error") != vanished_error or "reply" in entries[1]:
    print("second line does not carry the vanished-device error: %r" % (entries[1].get("error"),))
    sys.exit(1)
if entries[2].get("error") != closed_error or "reply" in entries[2]:
    print("third line does not carry the closed-link error: %r" % (entries[2].get("error"),))
    sys.exit(1)
print("3 physical lines, each one valid JSON object: reply 15, error %r, error %r"
      % (entries[1]["error"], entries[2]["error"]))
PY
}

echo
echo "== Checks =="

# Check 1: reply mode, short delay then 0x15 (InternalWriteOk).
start_helper reply
REPLY_PTY="$PTY_PATH"
run_jar send "$SEND_SPEC" --port "$REPLY_PTY" --timeout-ms 3000
if [[ "$LAST_STATUS" -ne 0 ]]; then
    fail "reply mode send exits 0 and reports InternalWriteOk" \
        "exit 0 with reply frame 15 (InternalWriteOk)" \
        "exit $LAST_STATUS"
fi
for pattern in \
    "Transport: serial device $REPLY_PTY" \
    "Bytes sent: $EXPECTED_FRAME" \
    "Reply frame: $EXPECTED_REPLY" \
    "Reply: InternalWriteOk"; do
    if ! printf '%s\n' "$LAST_OUTPUT" | grep -Fq -- "$pattern"; then
        fail "reply mode send exits 0 and reports InternalWriteOk" \
            "exit 0 with output containing: $pattern" \
            "exit 0 without the expected output line"
    fi
done
if ! kill -0 "$HELPER_PID" 2>/dev/null; then
    fail "fake robot stays open after replying" \
        "helper still running" \
        "helper exited after replying"
fi
if [[ -s "$HELPER_ERR" ]]; then
    LAST_COMMAND="cat <fake robot stderr>"
    LAST_OUTPUT="$(cat "$HELPER_ERR")"
    fail "reply mode fake robot reports no error" \
        "empty fake robot stderr" \
        "fake robot wrote an error"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK send $SEND_SPEC --port $REPLY_PTY --timeout-ms 3000 exits 0 and reports InternalWriteOk (reply 15)"

# Check 2: the pty slave is a real character device node usable by this user.
CURRENT_USER="$(id -un)"
CURRENT_UID="$(id -u)"
NODE_INFO="$(ls -ld "$REPLY_PTY" 2>&1 || true)"
LAST_COMMAND="test -c $REPLY_PTY && test -r $REPLY_PTY && test -w $REPLY_PTY"
LAST_OUTPUT="$NODE_INFO"
if [[ ! -c "$REPLY_PTY" || ! -r "$REPLY_PTY" || ! -w "$REPLY_PTY" ]]; then
    fail "device node permissions work from the current user without sudo" \
        "a character device readable and writable by current user $CURRENT_USER (uid $CURRENT_UID), with no sudo" \
        "node is not a readable and writable character device"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK device node $REPLY_PTY is a character device readable and writable by current user $CURRENT_USER (uid $CURRENT_UID); send opened it without sudo"

# Check 3: silent mode, 500 ms deadline, non-zero exit and timeout message.
stop_helper
start_helper silent
SILENT_PTY="$PTY_PATH"
START_MS="$(now_ms)"
run_jar send "$SEND_SPEC" --port "$SILENT_PTY" --timeout-ms 500
END_MS="$(now_ms)"
ELAPSED_MS=$((END_MS - START_MS))
if [[ "$LAST_STATUS" -eq 0 ]]; then
    fail "silent fake robot makes send hit the 500 ms timeout" \
        "non-zero exit with timeout: no reply after waiting 500 ms" \
        "exit 0"
fi
if ! printf '%s\n' "$LAST_OUTPUT" | grep -Fq -- "timeout: no reply after waiting 500 ms"; then
    fail "silent fake robot makes send hit the 500 ms timeout" \
        "non-zero exit with output containing: timeout: no reply after waiting 500 ms" \
        "exit $LAST_STATUS without the timeout message"
fi
if ! printf '%s\n' "$LAST_OUTPUT" | grep -Fq -- "sent $EXPECTED_FRAME"; then
    fail "silent fake robot makes send hit the 500 ms timeout" \
        "timeout message names the sent frame $EXPECTED_FRAME" \
        "exit $LAST_STATUS without the sent frame in the timeout message"
fi
if [[ "$ELAPSED_MS" -gt 5000 ]]; then
    fail "silent fake robot timeout does not hang past a few seconds" \
        "finishes within 5000 ms" \
        "took ${ELAPSED_MS} ms"
fi
if ! kill -0 "$HELPER_PID" 2>/dev/null; then
    LAST_COMMAND="kill -0 <fake robot pid>"
    LAST_OUTPUT="$(cat "$HELPER_ERR")"
    fail "silent fake robot reads the frame and keeps the pair open" \
        "helper still running with empty stderr" \
        "helper exited before the timeout check finished"
fi
if [[ -s "$HELPER_ERR" ]]; then
    LAST_COMMAND="cat <fake robot stderr>"
    LAST_OUTPUT="$(cat "$HELPER_ERR")"
    fail "silent fake robot accepts the GO_FORWARD frame" \
        "empty fake robot stderr" \
        "fake robot wrote an error"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK send $SEND_SPEC --port $SILENT_PTY --timeout-ms 500 against the silent fake robot exits $LAST_STATUS with the timeout message in ${ELAPSED_MS} ms"
stop_helper

# Check 4: missing device path, non-zero exit, clear error and no stack trace.
run_jar send "$SEND_SPEC" --port /nonexistent/device
if [[ "$LAST_STATUS" -eq 0 ]]; then
    fail "missing device node exits non-zero with a clear error" \
        "non-zero exit with Error: cannot open serial device /nonexistent/device" \
        "exit 0"
fi
if ! printf '%s\n' "$LAST_OUTPUT" | grep -Fq -- "Error: cannot open serial device /nonexistent/device:"; then
    fail "missing device node exits non-zero with a clear error" \
        "output containing: Error: cannot open serial device /nonexistent/device:" \
        "exit $LAST_STATUS without the clear error"
fi
if printf '%s\n' "$LAST_OUTPUT" | grep -Fq -- "Exception" \
    || printf '%s\n' "$LAST_OUTPUT" | grep -Eq '^[[:space:]]*at [A-Za-z]'; then
    fail "missing device node prints no stack trace" \
        "clear error line without Exception or stack frames" \
        "output contains a stack trace"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK send $SEND_SPEC --port /nonexistent/device exits $LAST_STATUS with a clear error and no stack trace"

echo
echo "== Reconnect over a real device node =="
printf 'reply\n' >"$MODE_FILE"
start_helper bridge "$MODE_FILE"
start_server

request POST /api/send '{"command":"GO_FORWARD"}'
assert_exact "POST /api/send GO_FORWARD through serve --serial $PTY_PATH reaches the fake robot over the PTY" \
    200 '{"sent":"13 41 01","reply":"21","status":"ok"}' \
    '{"sent":"13 41 01","reply":"21","status":"ok"}'

printf 'silent\n' >"$MODE_FILE"
request POST /api/send '{"command":"GO_FORWARD"}'
assert_exact "POST /api/send GO_FORWARD with the fake robot silent times out after 500 ms" \
    200 '{"sent":"13 41 01","reply":"","status":"timeout"}' \
    '{"sent":"13 41 01","reply":"","status":"timeout"}'

request POST /api/reconnect
assert_exact "POST /api/reconnect while the fake robot is silent returns 200 with connected true" \
    200 '{"connected":true}' '{"connected":true}'

request GET /api/health
assert_contains "GET /api/health after reconnect shows the server stayed alive in serial mode" 200 \
    '"ok":true, "mode":"serial" and "timeoutMs":500' \
    '"ok":true' '"mode":"serial"' '"timeoutMs":500'

LAST_COMMAND="test -c $PTY_PATH && kill -0 <fake robot pid> && test ! -s <helper stderr>"
LAST_OUTPUT=""
if [[ ! -c "$PTY_PATH" ]]; then
    fail "the same PTY path stays a character device across reconnect" \
        "character device $PTY_PATH" \
        "path is missing or not a character device"
fi
if ! kill -0 "$HELPER_PID" 2>/dev/null; then
    LAST_OUTPUT="$(cat "$HELPER_ERR")"
    fail "the fake robot stays alive across reconnect" \
        "helper still running" \
        "helper exited"
fi
if [[ -s "$HELPER_ERR" ]]; then
    LAST_OUTPUT="$(cat "$HELPER_ERR")"
    fail "the fake robot reports no error across reconnect" \
        "empty fake robot stderr" \
        "fake robot wrote an error"
fi
ok_proof "the device path stays the same character device $PTY_PATH and the fake robot stays alive" \
    "test -c $PTY_PATH, helper still running, empty helper stderr" \
    "$PTY_PATH is a character device, helper pid $HELPER_PID is running, helper stderr is empty"

printf 'reply\n' >"$MODE_FILE"
request POST /api/send '{"command":"GO_FORWARD"}'
assert_exact "POST /api/send GO_FORWARD after the fake robot resumes answering succeeds on the same device path" \
    200 '{"sent":"13 41 01","reply":"21","status":"ok"}' \
    '{"sent":"13 41 01","reply":"21","status":"ok"}'

echo
echo "== Halt during a real serial run =="
fetch_log_count
LOG_BEFORE_RUN="$LAST_LOG_COUNT"
RUN_BODY="$TMP_DIR/run.body"
RUN_CODE="$TMP_DIR/run.code"
RUN_ERR="$TMP_DIR/run.err"
RUN_COMMAND="curl -sS --noproxy '*' --max-time 15 -o <body> -w '%{http_code}' -X POST -H 'X-Auth-Token: \$TOKEN' -H 'Content-Type: application/json' -d '{\"name\":\"demo.txt\",\"delayMs\":1000}' $BASE_URL/api/run"
LAST_COMMAND="$RUN_COMMAND"
curl -sS --noproxy '*' --max-time 15 -o "$RUN_BODY" -w '%{http_code}' -X POST \
    -H "X-Auth-Token: $TOKEN" -H 'Content-Type: application/json' \
    -d '{"name":"demo.txt","delayMs":1000}' "$BASE_URL/api/run" \
    >"$RUN_CODE" 2>"$RUN_ERR" &
RUN_PID=$!

RUN_RUNNING=0
for ((try = 1; try <= 100; try++)); do
    request GET /api/health
    if [[ "$ACTUAL_CODE" == "200" && "$ACTUAL_BODY" == *'"running":"demo.txt"'* ]]; then
        RUN_RUNNING=1
        break
    fi
    if ! kill -0 "$RUN_PID" 2>/dev/null; then
        break
    fi
    sleep 0.05
done
if [[ "$RUN_RUNNING" -ne 1 ]]; then
    prepare_http_failure_output
    fail "the POST /api/run on the serial device is in flight before halt arrives" \
        "health shows \"running\":\"demo.txt\" while the run is active" \
        "the run was not observed in flight"
fi
if ! kill -0 "$RUN_PID" 2>/dev/null; then
    LAST_COMMAND="$RUN_COMMAND"
    LAST_OUTPUT="curl exit output: $(cat "$RUN_CODE" 2>/dev/null || true) $(cat "$RUN_ERR" 2>/dev/null || true)"
    fail "the POST /api/run on the serial device is still in flight when halt arrives" \
        "the run request still running" \
        "the run request finished too early"
fi

RUN_SAW_FRAME=0
for ((try = 1; try <= 100; try++)); do
    fetch_log_count
    if (( LAST_LOG_COUNT > LOG_BEFORE_RUN )); then
        RUN_SAW_FRAME=1
        break
    fi
    if ! kill -0 "$RUN_PID" 2>/dev/null; then
        break
    fi
    sleep 0.05
done
if [[ "$RUN_SAW_FRAME" -ne 1 ]]; then
    LAST_COMMAND="GET $BASE_URL/api/log"
    LAST_OUTPUT="$ACTUAL_BODY"
    fail "the serial run sends its first frame before halt arrives" \
        "more than $LOG_BEFORE_RUN log entries" \
        "log count remained $LAST_LOG_COUNT"
fi

request POST /api/halt
assert_exact "POST /api/halt during the running serial routine returns 200" \
    200 '{"status":"halted"}' '{"status":"halted"}'

set +e
wait "$RUN_PID"
RUN_WAIT=$?
set -e
RUN_PID=""
RUN_HTTP_CODE="$(cat "$RUN_CODE" 2>/dev/null || true)"
RUN_HTTP_BODY="$(cat "$RUN_BODY" 2>/dev/null || true)"
RUN_HTTP_ERR="$(cat "$RUN_ERR" 2>/dev/null || true)"
LAST_COMMAND="$RUN_COMMAND"
if [[ "$RUN_WAIT" -ne 0 || "$RUN_HTTP_CODE" != "200" ]]; then
    LAST_OUTPUT="curl exit $RUN_WAIT, HTTP $RUN_HTTP_CODE, body $RUN_HTTP_BODY, stderr $RUN_HTTP_ERR"
    fail "the halted serial run answers HTTP 200" \
        "curl exit 0 and HTTP 200" \
        "curl exit $RUN_WAIT, HTTP $RUN_HTTP_CODE, body $RUN_HTTP_BODY"
fi
if [[ "$RUN_HTTP_BODY" != *'"stopped":true'* || "$RUN_HTTP_BODY" != *'"status":"failed"'* \
    || "$RUN_HTTP_BODY" != *'"frames":4'* ]]; then
    LAST_OUTPUT="HTTP $RUN_HTTP_CODE, body $RUN_HTTP_BODY"
    fail "the halted serial run response reports the stop" \
        "HTTP 200 with body containing \"stopped\":true, \"status\":\"failed\" and \"frames\":4" \
        "body $RUN_HTTP_BODY"
fi
RUN_SENT="$(printf '%s' "$RUN_HTTP_BODY" | grep -o '"sent":[0-9]*' | head -n 1 | cut -d: -f2 || true)"
if [[ ! "$RUN_SENT" =~ ^[0-9]+$ ]] || (( RUN_SENT < 1 || RUN_SENT > 3 )); then
    LAST_OUTPUT="HTTP $RUN_HTTP_CODE, body $RUN_HTTP_BODY"
    fail "the halted serial run stops before the next frame" \
        "sent between 1 and 3 of the 4 frames" \
        "sent '$RUN_SENT'"
fi
ok_proof "the halted serial run response reports the stop before all four frames" \
    'HTTP 200 with "frames":4, "stopped":true, "status":"failed" and "sent" from 1 to 3' \
    "HTTP $RUN_HTTP_CODE $RUN_HTTP_BODY"

request GET /api/health
assert_contains "GET /api/health after the halted serial run reports halted true" 200 \
    '"halted":true and "running":null' \
    '"halted":true' '"running":null'

request POST /api/send '{"command":"GO_FORWARD"}'
assert_exact "POST /api/send while the serial bridge is halted returns 409 with the halted error" \
    409 '{"error":"halted"}' '{"error":"halted"}'

request POST /api/resume
assert_exact "POST /api/resume after the halted serial run returns 200" \
    200 '{"status":"ok"}' '{"status":"ok"}'

request POST /api/send '{"command":"GO_FORWARD"}'
assert_exact "POST /api/send GO_FORWARD after resume succeeds over the same serial device" \
    200 '{"sent":"13 41 01","reply":"21","status":"ok"}' \
    '{"sent":"13 41 01","reply":"21","status":"ok"}'

echo
echo "== Device disappears under a running server =="
rm -f "$LOG_FILE"
printf 'reply\n' >"$MODE_FILE"
start_helper bridge "$MODE_FILE"
start_server

VANISHED_ERROR="I/O error while sending command bytes 13 41 01: Input/output error"
CLOSED_ERROR="link is closed; cannot send frame 13 41 01"

request POST /api/send '{"command":"GO_FORWARD"}' 5
assert_timed_exact "POST /api/send GO_FORWARD is the baseline on the fresh serial server" \
    5000 200 '{"sent":"13 41 01","reply":"21","status":"ok"}' \
    '{"sent":"13 41 01","reply":"21","status":"ok"}'

DEAD_PTY="$PTY_PATH"
DEAD_HELPER_PID="$HELPER_PID"
LAST_COMMAND="kill <fake robot pid>; wait; test ! -e $DEAD_PTY; kill -0 <server pid>"
LAST_OUTPUT=""
stop_helper
if kill -0 "$DEAD_HELPER_PID" 2>/dev/null; then
    fail "the fake robot process is killed" \
        "fake robot pid $DEAD_HELPER_PID no longer running" \
        "fake robot process is still running"
fi
if [[ -e "$DEAD_PTY" ]]; then
    fail "the PTY node $DEAD_PTY is gone after the fake robot exits" \
        "test ! -e $DEAD_PTY" \
        "PTY node still exists"
fi
if ! kill -0 "$SERVER_PID" 2>/dev/null; then
    fail "the serial server stays alive while the device disappears" \
        "server pid $SERVER_PID still running" \
        "server process exited"
fi
ok_proof "the fake robot is killed, the PTY node $DEAD_PTY is gone and the server keeps running" \
    "fake robot dead, test ! -e $DEAD_PTY, server pid still running" \
    "fake robot pid $DEAD_HELPER_PID is gone, $DEAD_PTY does not exist, server pid $SERVER_PID is running"

request POST /api/send '{"command":"GO_FORWARD"}' 5
if ! kill -0 "$SERVER_PID" 2>/dev/null; then
    LAST_OUTPUT="server pid $SERVER_PID exited after POST /api/send"
    fail "POST /api/send after the device disappears does not kill the server" \
        "HTTP 500 clean I/O error and the server process still running" \
        "server process exited"
fi
assert_timed_exact "POST /api/send after the device disappears returns HTTP 500 with a clean I/O error, not a timeout" \
    5000 500 "{\"error\":\"$VANISHED_ERROR\"}" \
    "{\"error\":\"$VANISHED_ERROR\"}"

request GET /api/health "" 5
assert_timed_contains "GET /api/health after the vanished-device send answers HTTP 200 and reports the server alive" \
    5000 200 '"ok":true, "mode":"serial", "halted":false, "running":null and "timeoutMs":500' \
    '"ok":true' '"mode":"serial"' '"halted":false' '"running":null' '"timeoutMs":500'

RECONNECT_BODY="{\"connected\":false,\"error\":\"$DEAD_PTY (No such file or directory)\"}"
request POST /api/reconnect "" 5
assert_timed_exact "POST /api/reconnect after the device disappears returns HTTP 502 with connected false and the path error" \
    5000 502 "$RECONNECT_BODY" "$RECONNECT_BODY"

request GET /api/health "" 5
assert_timed_contains "GET /api/health after the failed reconnect answers HTTP 200 and reports the server still alive" \
    5000 200 '"ok":true, "mode":"serial", "halted":false, "running":null and "timeoutMs":500' \
    '"ok":true' '"mode":"serial"' '"halted":false' '"running":null' '"timeoutMs":500'

request POST /api/send '{"command":"GO_FORWARD"}' 5
if ! kill -0 "$SERVER_PID" 2>/dev/null; then
    LAST_OUTPUT="server pid $SERVER_PID exited after POST /api/send"
    fail "POST /api/send after the failed reconnect does not kill the server" \
        "HTTP 500 closed-link error and the server process still running" \
        "server process exited"
fi
assert_timed_exact "POST /api/send after the failed reconnect returns HTTP 500 with the documented closed-link error" \
    5000 500 "{\"error\":\"$CLOSED_ERROR\"}" \
    "{\"error\":\"$CLOSED_ERROR\"}"

LAST_COMMAND="python3 <validate_command_log> $LOG_FILE"
set +e
LOG_CHECK_OUTPUT="$(validate_command_log "$LOG_FILE" "$VANISHED_ERROR" "$CLOSED_ERROR" 2>&1)"
LOG_CHECK_STATUS=$?
set -e
if [[ "$LOG_CHECK_STATUS" -ne 0 ]]; then
    LAST_OUTPUT="$LOG_CHECK_OUTPUT"
    fail "the vanished-device failure and the closed-link failure each appear in the command log as one well-formed JSON line" \
        "3 physical JSON lines: baseline reply 15, then error entries with \"$VANISHED_ERROR\" and \"$CLOSED_ERROR\"" \
        "$LOG_CHECK_OUTPUT"
fi
ok_proof "the failed sends each appear in the command log as one well-formed JSON line" \
    "3 physical JSON lines: baseline reply 15, then the vanished-device error and the closed-link error" \
    "$LOG_CHECK_OUTPUT"

stop_server
stop_helper

echo
echo "Serial smoke: $OK_COUNT ok, 0 failed"
