#!/usr/bin/env bash
# check_concurrency_smoke.sh - test concurrency behaviour of the built control/pc jar.
#
# Usage (from any directory):
#   bash tools/check_concurrency_smoke.sh
#
# Needs JDK 17 and curl. It builds control/pc/build/idroid-control.jar with
# tools/build_control.sh, starts `serve --host 127.0.0.1 --port 0 --token
# <random> --log <temporary file>`, and uses scripts/demo.txt with pause
# --delayMs 1000 (three pauses of one second) to keep a routine running long
# enough to test overlapping requests:
#   1. A second POST /api/run while one routine runs must answer HTTP 409
#      with {"error":"routine already running: <name>"}.
#   2. POST /api/halt during a run stops it before the next frame, health
#      reports halted, send and run answer HTTP 409, and resume lets the next
#      run work.
#   3. Eight simultaneous POST /api/send requests get valid replies, and
#      GET /api/log has exactly eight new valid entries in timestamp order
#      with no interleaved or truncated hex.
#   4. GET /api/log?limit=0, ?limit=-1 and ?limit=501 match the documented
#      answers (empty array, HTTP 400, and the cap at 500 entries).
#
# It prints one OK line per check and finishes with
# `Concurrency smoke: N ok, 0 failed`. A failed assertion prints the command,
# expected result, actual result and captured output. An exit trap kills the
# server and removes the temporary directory and log. When java or curl is
# missing, it prints one OK skip line and exits 0.

set -eu

if ! command -v java >/dev/null 2>&1; then
    echo "OK skip: java is missing; the concurrency smoke test needs JDK 17"
    exit 0
fi
if ! command -v curl >/dev/null 2>&1; then
    echo "OK skip: curl is missing; the concurrency smoke test needs curl"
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

JAR_FILE="control/pc/build/idroid-control.jar"
TOKEN=""
if command -v od >/dev/null 2>&1 && [[ -r /dev/urandom ]]; then
    TOKEN="$(od -An -tx1 -N16 /dev/urandom | tr -d ' \n')"
fi
if [[ -z "$TOKEN" ]]; then
    TOKEN="concurrency-smoke-$(date +%s)-$$-$RANDOM"
fi

TMP_DIR="$(mktemp -d)"
LOG_FILE="$TMP_DIR/command-log.jsonl"
SERVER_OUT="$TMP_DIR/serve.out"
SERVER_ERR="$TMP_DIR/serve.err"
SERVER_PID=""
BASE_URL=""
BODY_FILE="$TMP_DIR/body"
CURL_ERR=""
LAST_COMMAND=""
LAST_OUTPUT=""
ACTUAL_CODE=""
ACTUAL_BODY=""
OK_COUNT=0
LAST_LOG_COUNT=0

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
    echo "Concurrency smoke: $OK_COUNT ok, 1 failed" >&2
    exit 1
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

echo "== Build =="
LAST_COMMAND="bash tools/build_control.sh"
set +e
bash tools/build_control.sh >"$TMP_DIR/build.out" 2>&1
BUILD_STATUS=$?
set -e
if [[ "$BUILD_STATUS" -ne 0 ]]; then
    LAST_OUTPUT="$(cat "$TMP_DIR/build.out")"
    fail "the jar builds with tools/build_control.sh" \
        "exit 0 and $JAR_FILE present" \
        "build exited $BUILD_STATUS"
fi
cat "$TMP_DIR/build.out"
if [[ ! -f "$JAR_FILE" ]]; then
    LAST_OUTPUT="$(cat "$TMP_DIR/build.out")"
    fail "the jar builds with tools/build_control.sh" \
        "exit 0 and $JAR_FILE present" \
        "build finished without $JAR_FILE"
fi

echo
echo "== Start server =="
LAST_COMMAND="java -jar $JAR_FILE serve --host 127.0.0.1 --port 0 --token $TOKEN --log $LOG_FILE"
: >"$SERVER_OUT"
: >"$SERVER_ERR"
java -jar "$JAR_FILE" serve --host 127.0.0.1 --port 0 --token "$TOKEN" --log "$LOG_FILE" \
    >"$SERVER_OUT" 2>"$SERVER_ERR" &
SERVER_PID=$!

LISTEN_LINE=""
for ((try = 1; try <= 100; try++)); do
    if [[ -s "$SERVER_OUT" ]]; then
        LISTEN_LINE="$(grep -m 1 '^Listening on http://127\.0\.0\.1:[0-9][0-9]*$' "$SERVER_OUT" || true)"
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
    LAST_OUTPUT="$(combined_output "$SERVER_OUT" "$SERVER_ERR")"
    fail "serve starts on 127.0.0.1 with an ephemeral port" \
        "the server stays running and prints Listening on http://127.0.0.1:<port>" \
        "no usable Listening on line"
fi
BASE_URL="${LISTEN_LINE#Listening on }"
PORT="${BASE_URL##*:}"
if [[ ! "$PORT" =~ ^[0-9]+$ ]] || (( PORT < 1 || PORT > 65535 )); then
    LAST_OUTPUT="$(combined_output "$SERVER_OUT" "$SERVER_ERR")"
    fail "serve prints a usable ephemeral TCP port" \
        "a Listening on URL with a TCP port from 1 to 65535" \
        "line '$LISTEN_LINE'"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK serve --host 127.0.0.1 --port 0 --token <random> --log <temporary> prints $LISTEN_LINE"

request() {
    local method="$1"
    local path="$2"
    local token_mode="$3"
    local data="${4:-}"
    local curl_err="$TMP_DIR/request.err"
    local -a curl_args=(-sS --noproxy '*' --max-time 15 -o "$BODY_FILE" -w '%{http_code}' -X "$method")

    case "$token_mode" in
        token)
            curl_args+=(-H "X-Auth-Token: $TOKEN")
            ;;
        none)
            ;;
        *)
            LAST_COMMAND="curl (invalid token mode $token_mode)"
            ;;
    esac
    if [[ -n "$data" ]]; then
        curl_args+=(-H 'Content-Type: application/json' -d "$data")
    fi
    LAST_COMMAND="curl -sS --noproxy '*' --max-time 15 -o <body> -w '%{http_code}' -X $method"
    if [[ "$token_mode" == "token" ]]; then
        LAST_COMMAND="$LAST_COMMAND -H 'X-Auth-Token: $TOKEN'"
    fi
    if [[ -n "$data" ]]; then
        LAST_COMMAND="$LAST_COMMAND -H 'Content-Type: application/json' -d '$data'"
    fi
    LAST_COMMAND="$LAST_COMMAND $BASE_URL$path"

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

assert_response() {
    local description="$1"
    local expected_code="$2"
    local expected_body="$3"

    if [[ "$ACTUAL_CODE" != "$expected_code" ]]; then
        prepare_http_failure_output
        fail "$description" "HTTP $expected_code with body $expected_body" "HTTP $ACTUAL_CODE"
    fi
    if [[ "$ACTUAL_BODY" != "$expected_body" ]]; then
        prepare_http_failure_output
        fail "$description" "HTTP $expected_code with body $expected_body" "HTTP $ACTUAL_CODE with body $ACTUAL_BODY"
    fi
    OK_COUNT=$((OK_COUNT + 1))
    echo "OK $description (HTTP $ACTUAL_CODE)"
}

assert_contains() {
    local description="$1"
    local expected_code="$2"
    shift 2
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
    OK_COUNT=$((OK_COUNT + 1))
    echo "OK $description (HTTP $ACTUAL_CODE)"
}

fetch_log_count() {
    request GET /api/log token
    if [[ "$ACTUAL_CODE" != "200" ]]; then
        prepare_http_failure_output
        fail "GET /api/log returns HTTP 200" "HTTP 200 with a JSON array" "HTTP $ACTUAL_CODE"
    fi
    LAST_LOG_COUNT="$(printf '%s' "$ACTUAL_BODY" | grep -o '{[^{}]*}' | wc -l | tr -d ' ')"
}

echo
echo "== Checks =="

# Check 1: a second POST /api/run while the first is in flight is refused.
RUN1_BODY="$TMP_DIR/run1.body"
RUN1_CODE="$TMP_DIR/run1.code"
RUN1_ERR="$TMP_DIR/run1.err"
RUN1_COMMAND="curl -sS --noproxy '*' --max-time 15 -o <body> -w '%{http_code}' -X POST -H 'X-Auth-Token: $TOKEN' -H 'Content-Type: application/json' -d '{\"name\":\"demo.txt\",\"delayMs\":1000}' $BASE_URL/api/run"
LAST_COMMAND="$RUN1_COMMAND"
curl -sS --noproxy '*' --max-time 15 -o "$RUN1_BODY" -w '%{http_code}' -X POST \
    -H "X-Auth-Token: $TOKEN" -H 'Content-Type: application/json' \
    -d '{"name":"demo.txt","delayMs":1000}' "$BASE_URL/api/run" \
    >"$RUN1_CODE" 2>"$RUN1_ERR" &
RUN1_PID=$!

RUN1_RUNNING=0
for ((try = 1; try <= 100; try++)); do
    request GET /api/health token
    if [[ "$ACTUAL_CODE" == "200" && "$ACTUAL_BODY" == *'"running":"demo.txt"'* ]]; then
        RUN1_RUNNING=1
        break
    fi
    if ! kill -0 "$RUN1_PID" 2>/dev/null; then
        break
    fi
    sleep 0.05
done
if [[ "$RUN1_RUNNING" -ne 1 ]]; then
    prepare_http_failure_output
    fail "the first POST /api/run is in flight before the second arrives" \
        "health shows \"running\":\"demo.txt\" while the first run is waiting" \
        "the first run was not observed in flight"
fi
if ! kill -0 "$RUN1_PID" 2>/dev/null; then
    LAST_COMMAND="$RUN1_COMMAND"
    LAST_OUTPUT="curl exit output: $(cat "$RUN1_CODE" 2>/dev/null || true) $(cat "$RUN1_ERR" 2>/dev/null || true)"
    fail "the first POST /api/run is still in flight when the second arrives" \
        "the first request still running" \
        "the first request finished too early"
fi

request POST /api/run token '{"name":"demo.txt","delayMs":0}'
assert_response "a second POST /api/run while the first routine runs returns 409 with a clear message" \
    409 '{"error":"routine already running: demo.txt"}'

set +e
wait "$RUN1_PID"
RUN1_WAIT=$?
set -e
RUN1_HTTP_CODE="$(cat "$RUN1_CODE" 2>/dev/null || true)"
RUN1_HTTP_BODY="$(cat "$RUN1_BODY" 2>/dev/null || true)"
RUN1_HTTP_ERR="$(cat "$RUN1_ERR" 2>/dev/null || true)"
if [[ "$RUN1_WAIT" -ne 0 || "$RUN1_HTTP_CODE" != "200" \
    || "$RUN1_HTTP_BODY" != '{"name":"demo.txt","frames":4,"sent":4,"failed":0,"status":"ok"}' ]]; then
    LAST_COMMAND="$RUN1_COMMAND"
    LAST_OUTPUT="curl exit $RUN1_WAIT, HTTP $RUN1_HTTP_CODE, body $RUN1_HTTP_BODY, stderr $RUN1_HTTP_ERR"
    fail "the first routine run completes normally after the refused second run" \
        "curl exit 0, HTTP 200 with body {\"name\":\"demo.txt\",\"frames\":4,\"sent\":4,\"failed\":0,\"status\":\"ok\"}" \
        "curl exit $RUN1_WAIT, HTTP $RUN1_HTTP_CODE, body $RUN1_HTTP_BODY"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK the first POST /api/run completes with all four frames (HTTP 200)"

fetch_log_count
if [[ "$LAST_LOG_COUNT" != "4" ]]; then
    LAST_COMMAND="GET $BASE_URL/api/log"
    LAST_OUTPUT="$ACTUAL_BODY"
    fail "the refused second run sends no frame" \
        "4 log entries from the first run only" \
        "$LAST_LOG_COUNT log entries"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK the refused second run wrote no frame; the log has exactly 4 entries"

# Check 2: halt in the middle of a running routine, then resume.
fetch_log_count
LOG_BEFORE_HALT="$LAST_LOG_COUNT"
RUN2_BODY="$TMP_DIR/run2.body"
RUN2_CODE="$TMP_DIR/run2.code"
RUN2_ERR="$TMP_DIR/run2.err"
RUN2_COMMAND="curl -sS --noproxy '*' --max-time 15 -o <body> -w '%{http_code}' -X POST -H 'X-Auth-Token: $TOKEN' -H 'Content-Type: application/json' -d '{\"name\":\"demo.txt\",\"delayMs\":1000}' $BASE_URL/api/run"
LAST_COMMAND="$RUN2_COMMAND"
curl -sS --noproxy '*' --max-time 15 -o "$RUN2_BODY" -w '%{http_code}' -X POST \
    -H "X-Auth-Token: $TOKEN" -H 'Content-Type: application/json' \
    -d '{"name":"demo.txt","delayMs":1000}' "$BASE_URL/api/run" \
    >"$RUN2_CODE" 2>"$RUN2_ERR" &
RUN2_PID=$!

RUN2_RUNNING=0
for ((try = 1; try <= 100; try++)); do
    request GET /api/health token
    if [[ "$ACTUAL_CODE" == "200" && "$ACTUAL_BODY" == *'"running":"demo.txt"'* ]]; then
        RUN2_RUNNING=1
        break
    fi
    if ! kill -0 "$RUN2_PID" 2>/dev/null; then
        break
    fi
    sleep 0.05
done
if [[ "$RUN2_RUNNING" -ne 1 ]]; then
    prepare_http_failure_output
    fail "the routine for the halt check is in flight" \
        "health shows \"running\":\"demo.txt\"" \
        "the routine was not observed in flight"
fi

HALT_SAW_FRAME=0
for ((try = 1; try <= 100; try++)); do
    fetch_log_count
    if (( LAST_LOG_COUNT > LOG_BEFORE_HALT )); then
        HALT_SAW_FRAME=1
        break
    fi
    if ! kill -0 "$RUN2_PID" 2>/dev/null; then
        break
    fi
    sleep 0.05
done
if [[ "$HALT_SAW_FRAME" -ne 1 ]]; then
    LAST_COMMAND="GET $BASE_URL/api/log"
    LAST_OUTPUT="$ACTUAL_BODY"
    fail "the routine sends its first frame before halt arrives" \
        "more than $LOG_BEFORE_HALT log entries" \
        "log count remained $LAST_LOG_COUNT"
fi

request POST /api/halt token
assert_response "POST /api/halt in the middle of the run returns 200" 200 '{"status":"halted"}'

set +e
wait "$RUN2_PID"
RUN2_WAIT=$?
set -e
RUN2_HTTP_CODE="$(cat "$RUN2_CODE" 2>/dev/null || true)"
RUN2_HTTP_BODY="$(cat "$RUN2_BODY" 2>/dev/null || true)"
RUN2_HTTP_ERR="$(cat "$RUN2_ERR" 2>/dev/null || true)"
if [[ "$RUN2_WAIT" -ne 0 || "$RUN2_HTTP_CODE" != "200" ]]; then
    LAST_COMMAND="$RUN2_COMMAND"
    LAST_OUTPUT="curl exit $RUN2_WAIT, HTTP $RUN2_HTTP_CODE, body $RUN2_HTTP_BODY, stderr $RUN2_HTTP_ERR"
    fail "the halted run answers HTTP 200" \
        "curl exit 0 and HTTP 200" \
        "curl exit $RUN2_WAIT, HTTP $RUN2_HTTP_CODE, body $RUN2_HTTP_BODY"
fi
if [[ "$RUN2_HTTP_BODY" != *'"stopped":true'* || "$RUN2_HTTP_BODY" != *'"status":"failed"'* \
    || "$RUN2_HTTP_BODY" != *'"frames":4'* ]]; then
    LAST_COMMAND="$RUN2_COMMAND"
    LAST_OUTPUT="HTTP $RUN2_HTTP_CODE, body $RUN2_HTTP_BODY"
    fail "the halted run response reports the stop" \
        "HTTP 200 with body containing \"stopped\":true, \"status\":\"failed\" and \"frames\":4" \
        "body $RUN2_HTTP_BODY"
fi
RUN2_SENT="$(printf '%s' "$RUN2_HTTP_BODY" | grep -o '"sent":[0-9]*' | head -n 1 | cut -d: -f2 || true)"
if [[ ! "$RUN2_SENT" =~ ^[0-9]+$ ]] || (( RUN2_SENT < 1 || RUN2_SENT > 3 )); then
    LAST_COMMAND="$RUN2_COMMAND"
    LAST_OUTPUT="HTTP $RUN2_HTTP_CODE, body $RUN2_HTTP_BODY"
    fail "the halted run stops before the next frame" \
        "sent between 1 and 3 of the 4 frames" \
        "sent '$RUN2_SENT'"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK the halted run response reports the stop before all four frames (HTTP 200: $RUN2_HTTP_BODY)"

fetch_log_count
if (( LAST_LOG_COUNT <= LOG_BEFORE_HALT || LAST_LOG_COUNT >= LOG_BEFORE_HALT + 4 )); then
    LAST_COMMAND="GET $BASE_URL/api/log"
    LAST_OUTPUT="$ACTUAL_BODY"
    fail "the halted run stops before writing all four frames" \
        "1 to 3 new log entries after $LOG_BEFORE_HALT" \
        "$LAST_LOG_COUNT total log entries"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK the halted run stopped before writing all four frames (log entries $LOG_BEFORE_HALT -> $LAST_LOG_COUNT)"

request GET /api/health token
assert_contains "GET /api/health while halted reports halted true and running null" 200 \
    '"halted":true' '"running":null'

fetch_log_count
LOG_WHILE_HALTED="$LAST_LOG_COUNT"
request POST /api/send token '{"command":"GO_FORWARD"}'
assert_response "POST /api/send while halted returns 409 with the halted error" 409 '{"error":"halted"}'
request POST /api/run token '{"name":"demo.txt","delayMs":0}'
assert_response "POST /api/run while halted returns 409 with the halted error" 409 '{"error":"halted"}'
fetch_log_count
if [[ "$LAST_LOG_COUNT" != "$LOG_WHILE_HALTED" ]]; then
    LAST_COMMAND="GET $BASE_URL/api/log"
    LAST_OUTPUT="$ACTUAL_BODY"
    fail "send and run while halted write no log entries" \
        "$LOG_WHILE_HALTED log entries" \
        "$LAST_LOG_COUNT log entries"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK POST /api/send and POST /api/run while halted wrote no log entries"

request POST /api/resume token
assert_response "POST /api/resume clears the halted state" 200 '{"status":"ok"}'
request GET /api/health token
assert_contains "GET /api/health after resume reports halted false" 200 '"halted":false' '"running":null'
request POST /api/run token '{"name":"demo.txt","delayMs":0}'
assert_response "a new POST /api/run after resume runs all four frames" 200 \
    '{"name":"demo.txt","frames":4,"sent":4,"failed":0,"status":"ok"}'

# Check 3: eight simultaneous POST /api/send requests and the command log.
fetch_log_count
LOG_BEFORE_SENDS="$LAST_LOG_COUNT"
SEND_COMMANDS=(GO_FORWARD STAND_UP SIT_DOWN HEAD_PAN_LEFT HEAD_PAN_RIGHT HEAD_TILT_UP HEAD_TILT_DOWN ARM_MOVE)
SEND_FRAMES=("13 41 01" "13 49 04" "13 49 08" "13 24 01" "13 23 01" "13 21 01" "13 22 01" "13 81 01")
SEND_HEX=(134101 134904 134908 132401 132301 132101 132201 138101)
SEND_PIDS=()
SEND_WAIT=()

for ((i = 0; i < 8; i++)); do
    curl -sS --noproxy '*' --max-time 15 -o "$TMP_DIR/send-$i.body" -w '%{http_code}' -X POST \
        -H "X-Auth-Token: $TOKEN" -H 'Content-Type: application/json' \
        -d "{\"command\":\"${SEND_COMMANDS[$i]}\"}" "$BASE_URL/api/send" \
        >"$TMP_DIR/send-$i.code" 2>"$TMP_DIR/send-$i.err" &
    SEND_PIDS[$i]=$!
done
for ((i = 0; i < 8; i++)); do
    set +e
    wait "${SEND_PIDS[$i]}"
    SEND_WAIT[$i]=$?
    set -e
done

for ((i = 0; i < 8; i++)); do
    SEND_CODE="$(cat "$TMP_DIR/send-$i.code" 2>/dev/null || true)"
    SEND_BODY="$(cat "$TMP_DIR/send-$i.body" 2>/dev/null || true)"
    SEND_ERR="$(cat "$TMP_DIR/send-$i.err" 2>/dev/null || true)"
    EXPECTED_SEND_BODY="{\"sent\":\"${SEND_FRAMES[$i]}\",\"reply\":\"21\",\"status\":\"ok\"}"
    if [[ "${SEND_WAIT[$i]}" -ne 0 || "$SEND_CODE" != "200" || "$SEND_BODY" != "$EXPECTED_SEND_BODY" ]]; then
        LAST_COMMAND="curl -sS --noproxy '*' --max-time 15 -o <body> -w '%{http_code}' -X POST -H 'X-Auth-Token: $TOKEN' -H 'Content-Type: application/json' -d '{\"command\":\"${SEND_COMMANDS[$i]}\"}' $BASE_URL/api/send"
        LAST_OUTPUT="curl exit ${SEND_WAIT[$i]}, HTTP $SEND_CODE, body $SEND_BODY, stderr $SEND_ERR"
        fail "all 8 simultaneous POST /api/send requests return HTTP 200 with reply 21" \
            "HTTP 200 with body $EXPECTED_SEND_BODY for ${SEND_COMMANDS[$i]}" \
            "request $i: curl exit ${SEND_WAIT[$i]}, HTTP $SEND_CODE, body $SEND_BODY"
    fi
done
OK_COUNT=$((OK_COUNT + 1))
echo "OK 8 simultaneous POST /api/send requests all return HTTP 200 with reply 21"

request GET /api/log token
if [[ "$ACTUAL_CODE" != "200" ]]; then
    prepare_http_failure_output
    fail "GET /api/log after the 8 concurrent sends returns HTTP 200" \
        "HTTP 200 with a JSON array" \
        "HTTP $ACTUAL_CODE"
fi
LOG_BODY="$ACTUAL_BODY"
TOTAL_AFTER_SENDS="$(printf '%s' "$LOG_BODY" | grep -o '{[^{}]*}' | wc -l | tr -d ' ')"
EXPECTED_TOTAL=$((LOG_BEFORE_SENDS + 8))
if [[ "$TOTAL_AFTER_SENDS" != "$EXPECTED_TOTAL" ]]; then
    LAST_COMMAND="GET $BASE_URL/api/log"
    LAST_OUTPUT="$LOG_BODY"
    fail "GET /api/log has exactly 8 new entries after the 8 concurrent sends" \
        "$EXPECTED_TOTAL total entries" \
        "$TOTAL_AFTER_SENDS total entries"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK GET /api/log has exactly 8 new entries after the 8 concurrent sends (total $TOTAL_AFTER_SENDS)"

printf '%s' "$LOG_BODY" | grep -o '{[^{}]*}' >"$TMP_DIR/all-log-entries"
tail -n 8 "$TMP_DIR/all-log-entries" >"$TMP_DIR/new-log-entries"
NEW_ENTRY_COUNT="$(wc -l <"$TMP_DIR/new-log-entries" | tr -d ' ')"
if [[ "$NEW_ENTRY_COUNT" != "8" ]]; then
    LAST_COMMAND="GET $BASE_URL/api/log"
    LAST_OUTPUT="$LOG_BODY"
    fail "the last 8 log entries are available for validation" "8 entries" "$NEW_ENTRY_COUNT entries"
fi
for ((i = 0; i < 8; i++)); do
    ENTRY_PATTERN="^\\{\"timestamp\":\"[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}\\.[0-9]{3}Z\",\"command\":\"${SEND_COMMANDS[$i]}\",\"bytes\":\"${SEND_HEX[$i]}\",\"reply\":\"15\"\\}\$"
    MATCH_COUNT="$(grep -Ec -- "$ENTRY_PATTERN" "$TMP_DIR/new-log-entries" || true)"
    if [[ "$MATCH_COUNT" != "1" ]]; then
        LAST_COMMAND="GET $BASE_URL/api/log"
        LAST_OUTPUT="$LOG_BODY"
        fail "each new log entry has a complete frame, a valid reply and no interleaved or truncated hex" \
            "one valid entry for ${SEND_COMMANDS[$i]} with bytes ${SEND_HEX[$i]} and reply 15" \
            "$MATCH_COUNT matching entries"
    fi
done
OK_COUNT=$((OK_COUNT + 1))
echo "OK each of the 8 new log entries is valid with a complete 3-byte frame and reply 15 (no interleaving or truncation)"

TIMESTAMPS="$(sed -n 's/^.*"timestamp":"\([^"]*\)".*$/\1/p' "$TMP_DIR/new-log-entries")"
TIMESTAMP_COUNT="$(printf '%s\n' "$TIMESTAMPS" | grep -c . || true)"
if [[ "$TIMESTAMP_COUNT" != "8" ]]; then
    LAST_COMMAND="GET $BASE_URL/api/log"
    LAST_OUTPUT="$LOG_BODY"
    fail "the 8 new log entries have valid timestamps" "8 ISO-8601 UTC timestamps" "$TIMESTAMP_COUNT timestamps"
fi
SORTED_TIMESTAMPS="$(printf '%s\n' "$TIMESTAMPS" | LC_ALL=C sort)"
if [[ "$TIMESTAMPS" != "$SORTED_TIMESTAMPS" ]]; then
    LAST_COMMAND="GET $BASE_URL/api/log"
    LAST_OUTPUT="$LOG_BODY"
    fail "the 8 new log entries are in a sane timestamp order" \
        "timestamps in nondecreasing order" \
        "timestamps out of order"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK the 8 new log entries are in nondecreasing timestamp order"

# Check 4: documented /api/log limit answers. Append enough valid JSON Lines
# entries to the temporary log so the 500-entry cap is observable.
{
    for ((i = 1; i <= 510; i++)); do
        printf '{"timestamp":"2026-01-01T00:00:00.000Z","command":"SEED","bytes":"134101","reply":"15","seq":"%d"}\n' "$i"
    done
} >>"$LOG_FILE"

request GET '/api/log?limit=0' token
assert_response "GET /api/log?limit=0 returns HTTP 200 with an empty array" 200 '[]'

request GET '/api/log?limit=-1' token
assert_response "GET /api/log?limit=-1 returns HTTP 400 with the documented error" 400 \
    '{"error":"limit must be a non-negative integer"}'

request GET '/api/log?limit=501' token
if [[ "$ACTUAL_CODE" != "200" ]]; then
    prepare_http_failure_output
    fail "GET /api/log?limit=501 is clamped to 500 entries" "HTTP 200 with the last 500 entries" "HTTP $ACTUAL_CODE"
fi
LIMIT_501_COUNT="$(printf '%s' "$ACTUAL_BODY" | grep -o '{[^{}]*}' | wc -l | tr -d ' ')"
if [[ "$LIMIT_501_COUNT" != "500" ]]; then
    LAST_COMMAND="GET $BASE_URL/api/log?limit=501"
    LAST_OUTPUT="$ACTUAL_BODY"
    fail "GET /api/log?limit=501 is clamped to 500 entries" "500 entries" "$LIMIT_501_COUNT entries"
fi
if [[ "$ACTUAL_BODY" != *'"seq":"11"'* || "$ACTUAL_BODY" != *'"seq":"510"'* || "$ACTUAL_BODY" == *'"seq":"10"'* ]]; then
    LAST_COMMAND="GET $BASE_URL/api/log?limit=501"
    LAST_OUTPUT="$ACTUAL_BODY"
    fail "GET /api/log?limit=501 returns the last 500 entries" \
        "entries from seq 11 through seq 510" \
        "unexpected first or last entry"
fi
OK_COUNT=$((OK_COUNT + 1))
echo "OK GET /api/log?limit=501 is clamped to the documented 500 entries"

echo
echo "Concurrency smoke: $OK_COUNT ok, 0 failed"
