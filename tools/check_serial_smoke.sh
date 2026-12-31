#!/usr/bin/env bash
# check_serial_smoke.sh - test the built control/pc jar over a pseudo-terminal device node.
#
# Usage (from any directory):
#   bash tools/check_serial_smoke.sh
#
# Needs Python 3 (for the standard pty module) and JDK 17 (java, javac, jar).
# It builds control/pc/build/idroid-control.jar with tools/build_control.sh,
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
# It prints one OK line per check and finishes with `Serial smoke: N ok, 0 failed`.
# The Python helper is always stopped with kill and wait in an exit trap, and
# the temporary directory is removed. When python3 or java is missing, it
# prints one OK skip line and exits 0.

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

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

JAR_FILE="control/pc/build/idroid-control.jar"
EXPECTED_FRAME="13 41 01"
EXPECTED_REPLY="15"
SEND_SPEC="encode:GO_FORWARD"

echo "== Build =="
bash tools/build_control.sh

TMP_DIR="$(mktemp -d)"
HELPER_PID=""
FAKE_ROBOT="$TMP_DIR/fake_robot.py"
HELPER_OUT="$TMP_DIR/helper.out"
HELPER_ERR="$TMP_DIR/helper.err"
CMD_OUT="$TMP_DIR/command.out"
OK_COUNT=0
LAST_COMMAND=""
LAST_OUTPUT=""
LAST_STATUS=""
PTY_PATH=""

stop_helper() {
    if [[ -n "$HELPER_PID" ]]; then
        kill "$HELPER_PID" 2>/dev/null || true
        wait "$HELPER_PID" 2>/dev/null || true
        HELPER_PID=""
    fi
}

cleanup() {
    stop_helper
    if [[ -n "${TMP_DIR:-}" && -d "$TMP_DIR" ]]; then
        rm -rf "$TMP_DIR"
    fi
}
trap cleanup EXIT

cat >"$FAKE_ROBOT" <<'PY'
#!/usr/bin/env python3
"""Fake robot on the slave side of a pseudo-terminal pair.

Usage: fake_robot.py reply|silent

Prints the slave device path (for example /dev/pts/3), keeps the master and
slave file descriptors open, reads one 3-byte InternalWrite1 frame (ChunkType
19, hex 0x13), checks that it is 13 41 01 (GO_FORWARD), and then either
replies with 0x15 (InternalWriteOk, 21) after a short delay or stays silent
until killed. In both modes the process stays alive so the pty pair remains
open for the caller.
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


def main():
    if len(sys.argv) != 2 or sys.argv[1] not in ("reply", "silent"):
        print("usage: fake_robot.py reply|silent", file=sys.stderr, flush=True)
        return 2
    mode = sys.argv[1]

    master_fd, slave_fd = pty.openpty()
    # Raw mode makes the single reply byte visible to the reader at once and
    # turns off echo and line buffering on the slave terminal.
    tty.setraw(slave_fd)
    slave_path = os.ttyname(slave_fd)
    print(slave_path, flush=True)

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
    stop_helper
    : >"$HELPER_OUT"
    : >"$HELPER_ERR"
    LAST_COMMAND="python3 <fake_robot.py> $mode"
    LAST_OUTPUT=""
    python3 "$FAKE_ROBOT" "$mode" >"$HELPER_OUT" 2>"$HELPER_ERR" &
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

now_ms() {
    python3 -c 'import time; print(int(time.time() * 1000))'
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
echo "Serial smoke: $OK_COUNT ok, 0 failed"
