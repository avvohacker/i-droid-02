#!/usr/bin/env bash
# check_bridge_smoke.sh - start the built control/pc jar and test its HTTP bridge with curl.
#
# Usage (from any directory):
#   bash tools/check_bridge_smoke.sh
#
# Needs JDK 17 (java, javac, jar) and curl. It builds the jar with
# tools/build_control.sh, starts `serve --port 0 --token smoke-token-123`
# with a temporary command log in the background on 127.0.0.1, reads the
# chosen port from the startup line, and checks each endpoint with curl.
# It prints one OK line per check and finishes with `Smoke: N ok, 0 failed`.
# The server is always stopped in a trap with kill and wait, and the
# temporary directory is removed. When curl or java is missing, it prints
# one OK skip line and exits 0.

set -eu

# Skip cleanly only when curl or Java is missing.
if ! command -v curl >/dev/null 2>&1; then
    echo "OK skip: curl is missing; the HTTP bridge smoke test needs curl"
    exit 0
fi
if ! command -v java >/dev/null 2>&1; then
    echo "OK skip: java is missing; the HTTP bridge smoke test needs JDK 17"
    exit 0
fi

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

JAR_FILE="control/pc/build/idroid-control.jar"
TOKEN="smoke-token-123"

echo "== Build =="
bash tools/build_control.sh

TMP_DIR="$(mktemp -d)"
SERVER_PID=""
STDOUT_FILE="$TMP_DIR/serve.out"
STDERR_FILE="$TMP_DIR/serve.err"
BODY_FILE="$TMP_DIR/body"
COMMAND_LOG="$TMP_DIR/command-log.jsonl"

cleanup() {
    if [[ -n "$SERVER_PID" ]]; then
        kill "$SERVER_PID" 2>/dev/null || true
        wait "$SERVER_PID" 2>/dev/null || true
    fi
    rm -rf "$TMP_DIR"
}
trap cleanup EXIT

echo
echo "== Start bridge =="
# --log turns on the command log, so GET /api/log can answer 200 with entries.
java -jar "$JAR_FILE" serve --port 0 --token "$TOKEN" --log "$COMMAND_LOG" \
    >"$STDOUT_FILE" 2>"$STDERR_FILE" &
SERVER_PID=$!

LISTEN_LINE=""
for ((try = 1; try <= 100; try++)); do
    if [[ -s "$STDOUT_FILE" ]]; then
        LISTEN_LINE="$(grep -m 1 '^Listening on http://127\.0\.0\.1:[0-9][0-9]*$' "$STDOUT_FILE" || true)"
        if [[ -n "$LISTEN_LINE" ]]; then
            break
        fi
    fi
    if ! kill -0 "$SERVER_PID" 2>/dev/null; then
        break
    fi
    sleep 0.1
done

if [[ -z "$LISTEN_LINE" ]]; then
    echo "FAIL: server did not print 'Listening on http://127.0.0.1:PORT' within 100 tries of 100 ms" >&2
    echo "--- server stdout ---" >&2
    cat "$STDOUT_FILE" >&2
    echo "--- server stderr ---" >&2
    cat "$STDERR_FILE" >&2
    exit 1
fi

PORT="${LISTEN_LINE##*:}"
if [[ ! "$PORT" =~ ^[0-9]+$ ]]; then
    echo "FAIL: cannot read a TCP port from: $LISTEN_LINE" >&2
    exit 1
fi
BASE_URL="http://127.0.0.1:$PORT"
echo "Server: $BASE_URL"

OK_COUNT=0
LAST_REQUEST=""
ACTUAL_CODE=""
ACTUAL_BODY=""

fail() {
    local description="$1"
    local expected="$2"
    echo "FAIL: $description" >&2
    echo "  request: $LAST_REQUEST" >&2
    echo "  expected: $expected" >&2
    echo "  actual code: $ACTUAL_CODE" >&2
    echo "  actual body: $ACTUAL_BODY" >&2
    echo "Smoke: $OK_COUNT ok, 1 failed" >&2
    exit 1
}

# request <method> <path> <token-mode> [json-body]
# token-mode is token, wrong or none.
request() {
    local method="$1"
    local path="$2"
    local token_mode="$3"
    local data="${4:-}"
    local -a curl_args=(-s -o "$BODY_FILE" -w '%{http_code}' -X "$method")
    case "$token_mode" in
        token) curl_args+=(-H "X-Auth-Token: $TOKEN") ;;
        wrong) curl_args+=(-H "X-Auth-Token: wrong-token") ;;
        none) ;;
    esac
    if [[ -n "$data" ]]; then
        curl_args+=(-H "Content-Type: application/json" -d "$data")
    fi
    LAST_REQUEST="$method $path"
    case "$token_mode" in
        token) LAST_REQUEST="$LAST_REQUEST (X-Auth-Token: $TOKEN)" ;;
        wrong) LAST_REQUEST="$LAST_REQUEST (X-Auth-Token: wrong-token)" ;;
    esac
    if [[ -n "$data" ]]; then
        LAST_REQUEST="$LAST_REQUEST body: $data"
    fi
    rm -f "$BODY_FILE"
    if ! ACTUAL_CODE="$(curl "${curl_args[@]}" "$BASE_URL$path")"; then
        ACTUAL_CODE="000"
    fi
    if [[ -f "$BODY_FILE" ]]; then
        ACTUAL_BODY="$(cat "$BODY_FILE")"
    else
        ACTUAL_BODY=""
    fi
}

# check <description> <expected-code> <fixed-string> [fixed-string ...]
check() {
    local description="$1"
    local expected_code="$2"
    shift 2
    if [[ "$ACTUAL_CODE" != "$expected_code" ]]; then
        fail "$description" "HTTP $expected_code with body containing: $*"
    fi
    local pattern
    for pattern in "$@"; do
        if ! printf '%s' "$ACTUAL_BODY" | grep -Fq -- "$pattern"; then
            fail "$description" "HTTP $expected_code with body containing: $pattern"
        fi
    done
    OK_COUNT=$((OK_COUNT + 1))
    echo "OK $description (HTTP $ACTUAL_CODE)"
}

echo
echo "== Checks =="

request GET /api/health none
check "GET /api/health with no token returns 401" 401 '{"error":"unauthorized"}'

request GET /api/health wrong
check "GET /api/health with a wrong token returns 401" 401 '{"error":"unauthorized"}'

request GET /api/health token
check "GET /api/health with the token returns 200 and the eight health keys" 200 \
    '{"ok":true,"mode":"simulator","main":0,"halted":false,"running":null,"timeoutMs":2000,"watchdogMs":0,"watchdogArmed":false,"keepaliveMs":0}'

request POST /api/send token '{"command":"GO_FORWARD"}'
check "POST /api/send GO_FORWARD returns 200 and the simulator reply" 200 \
    '{"sent":"13 41 01","reply":"21","status":"ok"}'

request GET /api/commands token
check "GET /api/commands returns 200 and lists GO_FORWARD" 200 '"name":"GO_FORWARD"'

request POST /api/halt token
check "POST /api/halt returns 200" 200 '{"status":"halted"}'

request POST /api/send token '{"hex":"13 49 04"}'
check "POST /api/send while halted returns 409" 409 '{"error":"halted"}'

request POST /api/resume token
check "POST /api/resume returns 200" 200 '{"status":"ok"}'

request POST /api/send token '{"hex":"13 49 04"}'
check "POST /api/send after resume returns 200" 200 \
    '{"sent":"13 49 04","reply":"21","status":"ok"}'

request POST /api/reconnect token
check "POST /api/reconnect returns 200 with a healthy link" 200 '{"connected":true}'

request GET /api/doctor token
check "GET /api/doctor returns 200 and a checks key" 200 '"checks":['

request GET / none
check "GET / without a token returns 200 and the page markup" 200 \
    '<!DOCTYPE html>' 'i-Droid 02 control bridge' "id='reconnect-button'"

request POST /api/send token '{"hex":"13 41"}'
check "POST /api/send with the malformed frame 13 41 returns 400" 400 \
    '{"error":"frame too short: InternalWrite1 needs exactly 3 bytes, got 2 (13 41)"}'

request GET '/api/log?limit=2' token
if [[ "$ACTUAL_CODE" != "200" ]]; then
    fail "GET /api/log?limit=2 returns the last two entries" "HTTP 200 with two entries"
fi
for pattern in '"bytes":"134101"' '"bytes":"134904"'; do
    if ! printf '%s' "$ACTUAL_BODY" | grep -Fq -- "$pattern"; then
        fail "GET /api/log?limit=2 returns the last two entries" \
            "HTTP 200 with two entries containing $pattern"
    fi
done
LOG_ENTRY_COUNT="$(printf '%s' "$ACTUAL_BODY" | grep -Fo '"timestamp"' | wc -l | tr -d ' ')"
if [[ "$LOG_ENTRY_COUNT" != "2" ]]; then
    fail "GET /api/log?limit=2 returns the last two entries" \
        "HTTP 200 with 2 entries, got $LOG_ENTRY_COUNT"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK GET /api/log?limit=2 returns the last two entries (HTTP 200)"

echo
echo "Smoke: $OK_COUNT ok, 0 failed"
