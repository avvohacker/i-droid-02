#!/usr/bin/env bash
# check_host_smoke.sh - test the built control/pc jar on real network addresses.
#
# Usage (from any directory):
#   bash tools/check_host_smoke.sh
#
# Needs JDK 17 and curl. If the jar is missing, it builds
# control/pc/build/idroid-control.jar with tools/build_control.sh. It picks a
# non-loopback IPv4 address from the first usable result of `hostname -I`
# (falling back to `ip -4 addr`), starts `serve --host <address> --port 0
# --token <random> --log <temporary file>`, reads the printed port, and checks
# the token rule and endpoints over real HTTP. It repeats the token checks on
# IPv6 loopback ::1 when that address is available, checks that a non-loopback
# host without a token exits 1 with the refusal and no listening line, and
# checks that `--host not-an-address` exits 2.
#
# It prints one OK line per check, one OK skip line if IPv6 is unavailable,
# and a final `Host smoke: N ok, N failed` line. A failed assertion prints the
# command, expected result, actual result and captured output. An exit trap
# kills the server and removes the temporary directory and log.

set -eu

# Skip cleanly when a required runtime is missing.
if ! command -v java >/dev/null 2>&1; then
    echo "OK skip: java is missing; the host smoke test needs JDK 17"
    exit 0
fi
if ! command -v curl >/dev/null 2>&1; then
    echo "OK skip: curl is missing; the host smoke test needs curl"
    exit 0
fi

JAR_FILE="control/pc/build/idroid-control.jar"

is_nonloopback_ipv4() {
    local addr="$1"
    local IFS=.
    local -a parts=()
    local octet value

    [[ "$addr" =~ ^([0-9]{1,3}\.){3}[0-9]{1,3}$ ]] || return 1
    read -r -a parts <<< "$addr"
    [[ "${#parts[@]}" -eq 4 ]] || return 1
    for octet in "${parts[@]}"; do
        [[ "$octet" =~ ^[0-9]{1,3}$ ]] || return 1
        value=$((10#$octet))
        if (( value > 255 )); then
            return 1
        fi
    done
    [[ "${parts[0]}" != "127" ]] || return 1
    [[ "$addr" != "0.0.0.0" ]] || return 1
    return 0
}

pick_ipv4() {
    local candidate line

    if command -v hostname >/dev/null 2>&1; then
        for candidate in $(hostname -I 2>/dev/null || true); do
            if is_nonloopback_ipv4 "$candidate"; then
                printf '%s\n' "$candidate"
                return 0
            fi
        done
    fi
    if command -v ip >/dev/null 2>&1; then
        while IFS= read -r line; do
            case "$line" in
                *" inet "*)
                    candidate="${line#* inet }"
                    candidate="${candidate%%/*}"
                    candidate="${candidate%% *}"
                    if is_nonloopback_ipv4 "$candidate"; then
                        printf '%s\n' "$candidate"
                        return 0
                    fi
                    ;;
            esac
        done < <(ip -4 -o addr show 2>/dev/null || true)
    fi
    return 1
}

ipv6_available() {
    if command -v python3 >/dev/null 2>&1; then
        python3 - <<'PY'
import socket
import sys

sock = None
try:
    sock = socket.socket(socket.AF_INET6, socket.SOCK_STREAM)
    sock.bind(("::1", 0))
except OSError:
    sys.exit(1)
finally:
    if sock is not None:
        sock.close()
PY
        return $?
    fi
    if command -v ip >/dev/null 2>&1; then
        ip -6 addr show dev lo 2>/dev/null | grep -q 'inet6 ::1/'
        return $?
    fi
    return 1
}

HOST="$(pick_ipv4 || true)"
if [[ -z "$HOST" ]]; then
    echo "OK skip: no non-loopback IPv4 address is available; the host smoke test needs a real network interface"
    exit 0
fi

SCRIPT_PATH="${BASH_SOURCE[0]}"
if [[ "$SCRIPT_PATH" == */* ]]; then
    SCRIPT_DIR="${SCRIPT_PATH%/*}"
else
    SCRIPT_DIR="."
fi
ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
cd "$ROOT"

TOKEN=""
if command -v od >/dev/null 2>&1 && [[ -r /dev/urandom ]]; then
    TOKEN="$(od -An -tx1 -N16 /dev/urandom | tr -d ' \n')"
fi
if [[ -z "$TOKEN" ]]; then
    TOKEN="host-smoke-$(date +%s)-$$-$RANDOM"
fi

TMP_DIR="$(mktemp -d)"
SERVER_PID=""
SERVER_OUT=""
SERVER_ERR=""
BASE_URL=""
BODY_FILE="$TMP_DIR/body"
LAST_COMMAND=""
LAST_OUTPUT=""
LAST_STATUS=""
ACTUAL_CODE=""
ACTUAL_BODY=""
CURL_ERR=""
OK_COUNT=0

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

stop_server() {
    if [[ -n "${SERVER_PID:-}" ]]; then
        kill "$SERVER_PID" 2>/dev/null || true
        wait "$SERVER_PID" 2>/dev/null || true
        SERVER_PID=""
    fi
    SERVER_OUT=""
    SERVER_ERR=""
}

cleanup() {
    stop_server
    if [[ -n "${TMP_DIR:-}" && -d "$TMP_DIR" ]]; then
        rm -rf "$TMP_DIR"
    fi
}
trap cleanup EXIT

fail() {
    local description="$1"
    local expected="$2"
    local actual="$3"

    echo "FAIL: $description" >&2
    echo "  command: ${LAST_COMMAND:-<none>}" >&2
    echo "  expected: $expected" >&2
    echo "  actual: $actual" >&2
    echo "  output:" >&2
    if [[ -n "${LAST_OUTPUT:-}" ]]; then
        printf '%s\n' "$LAST_OUTPUT" >&2
    else
        echo "  (no output)" >&2
    fi
    if [[ -n "${SERVER_OUT:-}" && -s "$SERVER_OUT" ]]; then
        echo "  server stdout:" >&2
        cat "$SERVER_OUT" >&2
    fi
    if [[ -n "${SERVER_ERR:-}" && -s "$SERVER_ERR" ]]; then
        echo "  server stderr:" >&2
        cat "$SERVER_ERR" >&2
    fi
    echo "Host smoke: $OK_COUNT ok, 1 failed" >&2
    exit 1
}

# Build only when the jar is missing.
if [[ ! -f "$JAR_FILE" ]]; then
    echo "== Build =="
    LAST_COMMAND="bash tools/build_control.sh"
    if ! bash tools/build_control.sh >"$TMP_DIR/build.out" 2>&1; then
        LAST_OUTPUT="$(cat "$TMP_DIR/build.out")"
        fail "the missing jar builds with tools/build_control.sh" \
            "exit 0 and $JAR_FILE present" \
            "build failed"
    fi
    cat "$TMP_DIR/build.out"
    if [[ ! -f "$JAR_FILE" ]]; then
        LAST_OUTPUT="$(cat "$TMP_DIR/build.out")"
        fail "the missing jar builds with tools/build_control.sh" \
            "exit 0 and $JAR_FILE present" \
            "build finished without $JAR_FILE"
    fi
fi

start_server() {
    local host="$1"
    local label="$2"
    local out_file="$TMP_DIR/${label}.out"
    local err_file="$TMP_DIR/${label}.err"
    local log_file="$TMP_DIR/${label}-log.jsonl"
    local listen_line=""
    local port=""
    local try

    stop_server
    SERVER_OUT="$out_file"
    SERVER_ERR="$err_file"
    : >"$out_file"
    : >"$err_file"
    LAST_COMMAND="java -jar $JAR_FILE serve --host $host --port 0 --token $TOKEN --log $log_file"
    java -jar "$JAR_FILE" serve --host "$host" --port 0 --token "$TOKEN" --log "$log_file" \
        >"$out_file" 2>"$err_file" &
    SERVER_PID=$!

    for ((try = 1; try <= 100; try++)); do
        if [[ -s "$out_file" ]]; then
            listen_line="$(grep -m 1 '^Listening on http://' "$out_file" || true)"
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
        LAST_OUTPUT="$(combined_output "$out_file" "$err_file")"
        SERVER_OUT=""
        SERVER_ERR=""
        local actual="no Listening on line after 10 seconds"
        if ! kill -0 "$SERVER_PID" 2>/dev/null; then
            set +e
            wait "$SERVER_PID"
            local status=$?
            set -e
            SERVER_PID=""
            actual="server exited with status $status without a Listening on line"
        fi
        fail "serve --host $host starts and prints Listening on" \
            "the server stays running and prints Listening on http:// with a TCP port" \
            "$actual"
    fi

    BASE_URL="${listen_line#Listening on }"
    port="${BASE_URL##*:}"
    if [[ ! "$port" =~ ^[0-9]+$ ]] || (( port < 1 || port > 65535 )); then
        LAST_OUTPUT="$(combined_output "$out_file" "$err_file")"
        SERVER_OUT=""
        SERVER_ERR=""
        fail "serve --host $host prints a usable TCP port" \
            "a Listening on URL with a TCP port from 1 to 65535" \
            "line '$listen_line'"
    fi

    if [[ "$host" == *:* ]]; then
        if [[ ! "$listen_line" =~ ^Listening\ on\ http://\[[0-9a-fA-F:]+\]:[0-9]+$ ]]; then
            LAST_OUTPUT="$(combined_output "$out_file" "$err_file")"
            SERVER_OUT=""
            SERVER_ERR=""
            fail "serve --host $host prints a bracketed IPv6 listening URL" \
                "Listening on http://[IPv6-address]:port" \
                "line '$listen_line'"
        fi
    else
        if [[ "$listen_line" != "Listening on http://$host:$port" ]]; then
            LAST_OUTPUT="$(combined_output "$out_file" "$err_file")"
            SERVER_OUT=""
            SERVER_ERR=""
            fail "serve --host $host listens on the selected IPv4 address" \
                "Listening on http://$host:<port>" \
                "line '$listen_line'"
        fi
    fi

    OK_COUNT=$((OK_COUNT + 1))
    echo "OK serve --host $host --port 0 --token <random> --log <temporary> prints $listen_line"
}

request() {
    local method="$1"
    local path="$2"
    local token_mode="$3"
    local curl_err="$TMP_DIR/curl.err"
    local -a curl_args=(-sS --noproxy '*' --max-time 5 -o "$BODY_FILE" -w '%{http_code}' -X "$method")

    case "$token_mode" in
        token)
            curl_args+=(-H "X-Auth-Token: $TOKEN")
            LAST_COMMAND="curl -sS --noproxy '*' --max-time 5 -o <body> -w '%{http_code}' -X $method -H 'X-Auth-Token: $TOKEN' $BASE_URL$path"
            ;;
        none)
            LAST_COMMAND="curl -sS --noproxy '*' --max-time 5 -o <body> -w '%{http_code}' -X $method $BASE_URL$path"
            ;;
        *)
            LAST_COMMAND="curl (invalid token mode $token_mode)"
            ;;
    esac

    rm -f "$BODY_FILE" "$curl_err"
    CURL_ERR=""
    set +e
    ACTUAL_CODE="$(curl "${curl_args[@]}" "$BASE_URL$path" 2>"$curl_err")"
    local curl_status=$?
    set -e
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

check_http() {
    local description="$1"
    local expected_code="$2"
    shift 2
    local pattern

    if [[ "$ACTUAL_CODE" != "$expected_code" ]]; then
        LAST_OUTPUT="HTTP $ACTUAL_CODE"
        if [[ -n "$ACTUAL_BODY" ]]; then
            LAST_OUTPUT="$LAST_OUTPUT
$ACTUAL_BODY"
        fi
        if [[ -n "$CURL_ERR" ]]; then
            LAST_OUTPUT="$LAST_OUTPUT
curl stderr: $CURL_ERR"
        fi
        fail "$description" "HTTP $expected_code with body containing: $*" "HTTP $ACTUAL_CODE"
    fi
    for pattern in "$@"; do
        if ! printf '%s' "$ACTUAL_BODY" | grep -Fq -- "$pattern"; then
            LAST_OUTPUT="HTTP $ACTUAL_CODE
$ACTUAL_BODY"
            fail "$description" "HTTP $expected_code with body containing: $pattern" "HTTP $ACTUAL_CODE without the expected body text"
        fi
    done
    OK_COUNT=$((OK_COUNT + 1))
    echo "OK $description (HTTP $ACTUAL_CODE)"
}

run_token_checks() {
    local label="$1"
    local host="$2"

    start_server "$host" "$label"

    request GET /api/health none
    check_http "GET /api/health on $BASE_URL with no token returns 401" 401 '{"error":"unauthorized"}'

    request GET /api/health token
    check_http "GET /api/health on $BASE_URL with X-Auth-Token returns 200 and the eight health keys" 200 \
        '{"ok":true,"mode":"simulator","main":0,"halted":false,"running":null,"timeoutMs":2000,"watchdogMs":0,"watchdogArmed":false,"keepaliveMs":0}'

    request GET / none
    check_http "GET / on $BASE_URL without a token returns 200 and the page markup" 200 \
        '<!DOCTYPE html>' 'i-Droid 02 control bridge'

    request GET /api/commands token
    check_http "GET /api/commands on $BASE_URL with X-Auth-Token returns 200 and lists GO_FORWARD" 200 \
        '"name":"GO_FORWARD"'

    stop_server
}

run_limited() {
    local seconds="$1"
    local out_file="$2"
    local err_file="$3"
    shift 3
    local try

    : >"$out_file"
    : >"$err_file"
    "$@" >"$out_file" 2>"$err_file" &
    SERVER_PID=$!

    for ((try = 1; try <= seconds * 10; try++)); do
        if ! kill -0 "$SERVER_PID" 2>/dev/null; then
            set +e
            wait "$SERVER_PID"
            LAST_STATUS=$?
            set -e
            SERVER_PID=""
            LAST_OUTPUT="$(combined_output "$out_file" "$err_file")"
            return 0
        fi
        sleep 0.1
    done

    kill "$SERVER_PID" 2>/dev/null || true
    set +e
    wait "$SERVER_PID" 2>/dev/null
    set -e
    SERVER_PID=""
    LAST_STATUS=124
    LAST_OUTPUT="$(combined_output "$out_file" "$err_file")"
    return 0
}

echo
echo "== Checks =="

run_token_checks "ipv4" "$HOST"

# Check that a non-loopback bind without a token refuses to start.
REFUSAL_OUT="$TMP_DIR/refusal.out"
REFUSAL_ERR="$TMP_DIR/refusal.err"
LAST_COMMAND="env -u IDROID_TOKEN java -jar $JAR_FILE serve --host $HOST --port 0"
run_limited 5 "$REFUSAL_OUT" "$REFUSAL_ERR" \
    env -u IDROID_TOKEN java -jar "$JAR_FILE" serve --host "$HOST" --port 0
if [[ "$LAST_STATUS" != "1" ]]; then
    actual="exit $LAST_STATUS"
    if [[ "$LAST_STATUS" == "124" ]]; then
        actual="still running after 5 seconds (timeout)"
    fi
    fail "serve --host $HOST without a token exits 1 with the refusal" \
        "exit 1, the token refusal line, and no Listening on line" \
        "$actual"
fi
if ! grep -Fq -- "Error: --host $HOST is not a loopback address and needs a token" "$REFUSAL_ERR"; then
    fail "serve --host $HOST without a token prints the refusal" \
        "stderr containing: Error: --host $HOST is not a loopback address and needs a token" \
        "exit 1 without the refusal line"
fi
if grep -Fq -- "Listening on " "$REFUSAL_OUT" || grep -Fq -- "Listening on " "$REFUSAL_ERR"; then
    fail "serve --host $HOST without a token does not start listening" \
        "no Listening on line" \
        "the refusal run printed a Listening on line"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK serve --host $HOST without a token exits 1 with the token refusal and no listening line"

# Repeat the token checks on IPv6 loopback when ::1 is available.
if ipv6_available; then
    run_token_checks "ipv6" "::1"
else
    echo "OK skip: IPv6 loopback ::1 is unavailable; skipped the IPv6 token checks"
fi

# Check that an unresolvable host is a usage error with exit code 2.
BAD_HOST_OUT="$TMP_DIR/bad-host.out"
BAD_HOST_ERR="$TMP_DIR/bad-host.err"
LAST_COMMAND="env -u IDROID_TOKEN java -jar $JAR_FILE serve --host not-an-address --port 0"
run_limited 5 "$BAD_HOST_OUT" "$BAD_HOST_ERR" \
    env -u IDROID_TOKEN java -jar "$JAR_FILE" serve --host not-an-address --port 0
if [[ "$LAST_STATUS" != "2" ]]; then
    actual="exit $LAST_STATUS"
    if [[ "$LAST_STATUS" == "124" ]]; then
        actual="still running after 5 seconds (timeout)"
    fi
    fail "serve --host not-an-address exits 2" \
        "exit 2 with the host resolution error and no Listening on line" \
        "$actual"
fi
if ! grep -Fq -- "Error: --host cannot resolve not-an-address" "$BAD_HOST_ERR"; then
    fail "serve --host not-an-address prints the resolution error" \
        "stderr containing: Error: --host cannot resolve not-an-address" \
        "exit 2 without the resolution error line"
fi
if grep -Fq -- "Listening on " "$BAD_HOST_OUT" || grep -Fq -- "Listening on " "$BAD_HOST_ERR"; then
    fail "serve --host not-an-address does not start listening" \
        "no Listening on line" \
        "the invalid-host run printed a Listening on line"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK serve --host not-an-address exits 2 with a clear resolution error and no listening line"

echo
echo "Host smoke: $OK_COUNT ok, 0 failed"
