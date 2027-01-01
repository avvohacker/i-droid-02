#!/usr/bin/env bash
# check_watchdog_smoke.sh - test serve --watchdog-ms with the built jar and curl.
#
# Usage (from any directory):
#   bash tools/check_watchdog_smoke.sh
#
# Needs Python 3 (for millisecond timestamps), JDK 17 (java, javac, jar) and
# curl. It builds control/pc/build/idroid-control.jar with
# tools/build_control.sh and starts `serve --host 127.0.0.1 --port 0 --token
# <random> --watchdog-ms 1000` with the offline simulator. It proves:
#   - POST /api/run with delayMs 1250 and no further request stops by the
#     watchdog in bounded time, returns HTTP 200 with stopped:true and
#     stopReason:watchdog, keeps the server alive, leaves halted false, and
#     lets a later POST /api/send work.
#   - The same long run completes when GET /api/health is requested with the
#     token every 300 ms, and health reports watchdogMs 1000 and
#     watchdogArmed true while the run is in progress.
#   - Wrong-token GET /api/health requests every 300 ms (HTTP 401) do not keep
#     the run alive; it still stops by the watchdog.
#   - With no --watchdog-ms option (default 0), the same long run completes
#     and health reports watchdogMs 0, watchdogArmed false and keepaliveMs 0.
#   - At --watchdog-ms 500 and 1000, health reports keepaliveMs 166 and 333,
#     pings at that reported interval let the run finish, and no pings stop
#     the same run with stopped:true and stopReason:watchdog.
#
# Every curl uses --max-time 5 so no request can hang. It prints one OK line
# per check and finishes with `Watchdog smoke: N ok, 0 failed`. The exit trap
# kills and waits for any background curl and the server, and removes the
# temporary directory. When python3, java or curl is missing, it prints one
# OK skip line and exits 0.

set -eu

if ! command -v python3 >/dev/null 2>&1; then
    echo "OK skip: python3 is missing; the watchdog smoke test needs Python 3"
    exit 0
fi
if ! command -v java >/dev/null 2>&1; then
    echo "OK skip: java is missing; the watchdog smoke test needs JDK 17"
    exit 0
fi
if ! command -v curl >/dev/null 2>&1; then
    echo "OK skip: curl is missing; the watchdog smoke test needs curl"
    exit 0
fi

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

JAR_FILE="control/pc/build/idroid-control.jar"
TOKEN=""
if command -v od >/dev/null 2>&1 && [[ -r /dev/urandom ]]; then
    TOKEN="$(od -An -tx1 -N16 /dev/urandom | tr -d ' \n')"
fi
if [[ -z "$TOKEN" ]]; then
    TOKEN="watchdog-smoke-$(date +%s)-$$-$RANDOM"
fi
WATCHDOG_MS=1000
RUN_DELAY_MS=1250
WATCHDOG_STOP_BODY='{"name":"demo.txt","frames":4,"sent":1,"failed":1,"status":"failed","stopped":true,"stopReason":"watchdog"}'
COMPLETE_BODY='{"name":"demo.txt","frames":4,"sent":4,"failed":0,"status":"ok"}'

echo "== Build =="
bash tools/build_control.sh

TMP_DIR="$(mktemp -d)"
SERVER_PID=""
RUN_PID=""
SERVER_OUT="$TMP_DIR/serve.out"
SERVER_ERR="$TMP_DIR/serve.err"
BODY_FILE="$TMP_DIR/body"
RUN_BODY="$TMP_DIR/run.body"
RUN_CODE="$TMP_DIR/run.code"
RUN_ERR="$TMP_DIR/run.err"
BASE_URL=""
ACTUAL_CODE=""
ACTUAL_BODY=""
CURL_ERR=""
LAST_COMMAND=""
LAST_OUTPUT=""
OK_COUNT=0
RUN_COMMAND=""
RUN_START_MS=0
RUN_ELAPSED_MS=0
RUN_WAIT_STATUS=0
RUN_HTTP_CODE=""
RUN_HTTP_BODY=""
RUN_HTTP_ERR=""

stop_run_client() {
    if [[ -n "$RUN_PID" ]]; then
        kill "$RUN_PID" 2>/dev/null || true
        wait "$RUN_PID" 2>/dev/null || true
        RUN_PID=""
    fi
}

stop_server() {
    if [[ -n "$SERVER_PID" ]]; then
        kill "$SERVER_PID" 2>/dev/null || true
        wait "$SERVER_PID" 2>/dev/null || true
        SERVER_PID=""
    fi
}

cleanup() {
    stop_run_client
    stop_server
    if [[ -n "${TMP_DIR:-}" && -d "$TMP_DIR" ]]; then
        rm -rf "$TMP_DIR"
    fi
}
trap cleanup EXIT

now_ms() {
    python3 -c 'import time; print(int(time.time() * 1000))'
}

fail() {
    local description="$1"
    local expected="$2"
    local actual="$3"
    echo "FAIL: $description" >&2
    echo "  command: $LAST_COMMAND" >&2
    echo "  expected: $expected" >&2
    echo "  actual: $actual" >&2
    if [[ -n "$LAST_OUTPUT" ]]; then
        echo "  output: $LAST_OUTPUT" >&2
    fi
    if [[ -s "$SERVER_OUT" ]]; then
        echo "--- server stdout ---" >&2
        cat "$SERVER_OUT" >&2
    fi
    if [[ -s "$SERVER_ERR" ]]; then
        echo "--- server stderr ---" >&2
        cat "$SERVER_ERR" >&2
    fi
    echo "Watchdog smoke: $OK_COUNT ok, 1 failed" >&2
    exit 1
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

request() {
    local method="$1"
    local path="$2"
    local token_mode="$3"
    local data="${4:-}"
    local curl_err="$TMP_DIR/request.err"
    local -a curl_args=(-sS --noproxy '*' --max-time 5 -o "$BODY_FILE" -w '%{http_code}' -X "$method")
    case "$token_mode" in
        token) curl_args+=(-H "X-Auth-Token: $TOKEN") ;;
        wrong) curl_args+=(-H "X-Auth-Token: wrong-token") ;;
        none) ;;
    esac
    if [[ -n "$data" ]]; then
        curl_args+=(-H 'Content-Type: application/json' -d "$data")
    fi
    LAST_COMMAND="curl -sS --noproxy '*' --max-time 5 -o <body> -w '%{http_code}' -X $method"
    case "$token_mode" in
        token) LAST_COMMAND="$LAST_COMMAND -H 'X-Auth-Token: <token>'" ;;
        wrong) LAST_COMMAND="$LAST_COMMAND -H 'X-Auth-Token: wrong-token'" ;;
    esac
    if [[ -n "$data" ]]; then
        LAST_COMMAND="$LAST_COMMAND -H 'Content-Type: application/json' -d '$data'"
    fi
    LAST_COMMAND="$LAST_COMMAND $BASE_URL$path"

    rm -f "$BODY_FILE" "$curl_err"
    CURL_ERR=""
    LAST_OUTPUT=""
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

prepare_http_failure_output() {
    LAST_OUTPUT="HTTP $ACTUAL_CODE body: $ACTUAL_BODY"
    if [[ -n "$CURL_ERR" ]]; then
        LAST_OUTPUT="$LAST_OUTPUT; curl stderr: $CURL_ERR"
    fi
}

assert_exact() {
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
    ok_proof "$description" "HTTP $expected_code $expected_body" "HTTP $ACTUAL_CODE $ACTUAL_BODY"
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

start_server() {
    local label="$1"
    shift
    stop_server
    : >"$SERVER_OUT"
    : >"$SERVER_ERR"
    LAST_COMMAND="java -jar $JAR_FILE serve --host 127.0.0.1 --port 0 --token <token> $*"
    LAST_OUTPUT=""
    java -jar "$JAR_FILE" serve --host 127.0.0.1 --port 0 --token "$TOKEN" "$@" \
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
        LAST_OUTPUT="$(cat "$SERVER_OUT" "$SERVER_ERR" 2>/dev/null || true)"
        fail "serve starts on 127.0.0.1 ($label)" \
            "the server stays running and prints Listening on http://127.0.0.1:<port>" \
            "no usable Listening on line"
    fi
    BASE_URL="${listen_line#Listening on }"
    local port="${BASE_URL##*:}"
    if [[ ! "$port" =~ ^[0-9]+$ ]] || (( port < 1 || port > 65535 )); then
        LAST_OUTPUT="$listen_line"
        fail "serve prints a usable ephemeral TCP port" \
            "a Listening on URL with a TCP port from 1 to 65535" \
            "line '$listen_line'"
    fi
    echo "Bridge on $BASE_URL ($label)"
}

start_run() {
    local data="$1"
    rm -f "$RUN_BODY" "$RUN_CODE" "$RUN_ERR"
    RUN_COMMAND="curl -sS --noproxy '*' --max-time 5 -o <body> -w '%{http_code}' -X POST -H 'X-Auth-Token: <token>' -H 'Content-Type: application/json' -d '$data' $BASE_URL/api/run"
    curl -sS --noproxy '*' --max-time 5 -o "$RUN_BODY" -w '%{http_code}' \
        -X POST -H "X-Auth-Token: $TOKEN" -H 'Content-Type: application/json' \
        -d "$data" "$BASE_URL/api/run" >"$RUN_CODE" 2>"$RUN_ERR" &
    RUN_PID=$!
    RUN_START_MS="$(now_ms)"
}

wait_run() {
    local wait_status
    set +e
    wait "$RUN_PID"
    wait_status=$?
    set -e
    RUN_PID=""
    RUN_ELAPSED_MS=$(( $(now_ms) - RUN_START_MS ))
    RUN_WAIT_STATUS=$wait_status
    RUN_HTTP_CODE="$(cat "$RUN_CODE" 2>/dev/null || true)"
    RUN_HTTP_BODY="$(cat "$RUN_BODY" 2>/dev/null || true)"
    RUN_HTTP_ERR="$(cat "$RUN_ERR" 2>/dev/null || true)"
}

check_run_response() {
    local description="$1"
    local expected_body="$2"
    local detail="$3"
    LAST_COMMAND="$RUN_COMMAND"
    if [[ "$RUN_WAIT_STATUS" -ne 0 || "$RUN_HTTP_CODE" != "200" ]]; then
        LAST_OUTPUT="curl exit $RUN_WAIT_STATUS, HTTP $RUN_HTTP_CODE, body $RUN_HTTP_BODY, stderr $RUN_HTTP_ERR"
        fail "$description" \
            "curl exit 0 and HTTP 200 with body $expected_body (curl --max-time 5)" \
            "curl exit $RUN_WAIT_STATUS, HTTP $RUN_HTTP_CODE, body $RUN_HTTP_BODY, stderr $RUN_HTTP_ERR"
    fi
    if [[ "$RUN_HTTP_BODY" != "$expected_body" ]]; then
        LAST_OUTPUT="HTTP $RUN_HTTP_CODE, body $RUN_HTTP_BODY"
        fail "$description" \
            "HTTP 200 with body $expected_body" \
            "HTTP $RUN_HTTP_CODE with body $RUN_HTTP_BODY"
    fi
    ok_proof "$description" \
        "HTTP 200 with $expected_body (curl --max-time 5 bounds the wait)" \
        "HTTP $RUN_HTTP_CODE $RUN_HTTP_BODY in $RUN_ELAPSED_MS ms ($detail)"
}

echo
echo "== Watchdog on =="
start_server "watchdog ${WATCHDOG_MS} ms" --watchdog-ms "$WATCHDOG_MS"

request GET /api/health token
assert_exact "GET /api/health on the idle watchdog server reports watchdogMs 1000, watchdogArmed false and keepaliveMs 333" \
    200 "{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":${WATCHDOG_MS},\"watchdogArmed\":false,\"keepaliveMs\":333}"

start_run "{\"name\":\"demo.txt\",\"delayMs\":${RUN_DELAY_MS}}"
wait_run
check_run_response "POST /api/run with no further request stops by the watchdog in bounded time" \
    "$WATCHDOG_STOP_BODY" "no requests after the run started"

request GET /api/health token
assert_exact "GET /api/health after the watchdog stop returns 200, halted false, running null, watchdogArmed false and keepaliveMs 333" \
    200 "{\"ok\":true,\"mode\":\"simulator\",\"main\":1,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":${WATCHDOG_MS},\"watchdogArmed\":false,\"keepaliveMs\":333}"

request POST /api/send token '{"command":"GO_FORWARD"}'
assert_exact "POST /api/send after the watchdog stop works, so halt is not left set" \
    200 '{"sent":"13 41 01","reply":"21","status":"ok"}'

echo
echo "== Keepalive with authenticated health requests =="
start_run "{\"name\":\"demo.txt\",\"delayMs\":${RUN_DELAY_MS}}"
KEEPALIVE_PINGS=0
KEEPALIVE_ARMED_SEEN=0
KEEPALIVE_ARMED_BODY=""
KEEPALIVE_LAST_BODY=""
while kill -0 "$RUN_PID" 2>/dev/null; do
    request GET /api/health token
    if [[ "$ACTUAL_CODE" != "200" ]]; then
        prepare_http_failure_output
        fail "GET /api/health with the token during the keepalive run returns HTTP 200" \
            "HTTP 200 with health JSON" "HTTP $ACTUAL_CODE"
    fi
    KEEPALIVE_PINGS=$((KEEPALIVE_PINGS + 1))
    KEEPALIVE_LAST_BODY="$ACTUAL_BODY"
    if printf '%s' "$ACTUAL_BODY" | grep -Fq -- "\"watchdogMs\":${WATCHDOG_MS}" \
        && printf '%s' "$ACTUAL_BODY" | grep -Fq -- '"watchdogArmed":true' \
        && printf '%s' "$ACTUAL_BODY" | grep -Fq -- '"keepaliveMs":333' \
        && printf '%s' "$ACTUAL_BODY" | grep -Fq -- '"running":"demo.txt"'; then
        KEEPALIVE_ARMED_SEEN=1
        KEEPALIVE_ARMED_BODY="$ACTUAL_BODY"
    fi
    sleep 0.3
done
wait_run
check_run_response "POST /api/run with GET /api/health every 300 ms completes and reports it was not stopped" \
    "$COMPLETE_BODY" "$KEEPALIVE_PINGS health pings every 300 ms"

LAST_COMMAND="curl -sS --noproxy '*' --max-time 5 -o <body> -w '%{http_code}' -X GET -H 'X-Auth-Token: <token>' $BASE_URL/api/health"
if [[ "$KEEPALIVE_ARMED_SEEN" -ne 1 ]]; then
    LAST_OUTPUT="last health body: $KEEPALIVE_LAST_BODY"
    fail "GET /api/health while the keepalive run is in progress reports watchdogMs 1000, watchdogArmed true and keepaliveMs 333" \
        "HTTP 200 with \"watchdogMs\":1000, \"watchdogArmed\":true, \"keepaliveMs\":333 and \"running\":\"demo.txt\"" \
        "never observed while the run was active"
fi
ok_proof "GET /api/health while the keepalive run is in progress reports watchdogMs 1000, watchdogArmed true and keepaliveMs 333" \
    "HTTP 200 with \"watchdogMs\":1000, \"watchdogArmed\":true, \"keepaliveMs\":333 and \"running\":\"demo.txt\"" \
    "HTTP 200 $KEEPALIVE_ARMED_BODY"

echo
echo "== 401 responses must not keep the run alive =="
start_run "{\"name\":\"demo.txt\",\"delayMs\":${RUN_DELAY_MS}}"
UNAUTHORIZED_PINGS=0
while kill -0 "$RUN_PID" 2>/dev/null; do
    request GET /api/health wrong
    if [[ "$ACTUAL_CODE" != "401" || "$ACTUAL_BODY" != '{"error":"unauthorized"}' ]]; then
        prepare_http_failure_output
        fail "GET /api/health with a wrong token during the run returns HTTP 401" \
            'HTTP 401 with body {"error":"unauthorized"}' \
            "HTTP $ACTUAL_CODE with body $ACTUAL_BODY"
    fi
    UNAUTHORIZED_PINGS=$((UNAUTHORIZED_PINGS + 1))
    sleep 0.3
done
wait_run
check_run_response "POST /api/run with wrong-token health requests every 300 ms still stops by the watchdog" \
    "$WATCHDOG_STOP_BODY" "$UNAUTHORIZED_PINGS HTTP 401 health pings every 300 ms"

request GET /api/health token
assert_exact "GET /api/health after the 401 run returns 200, halted false, running null, watchdogArmed false and keepaliveMs 333" \
    200 "{\"ok\":true,\"mode\":\"simulator\",\"main\":7,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":${WATCHDOG_MS},\"watchdogArmed\":false,\"keepaliveMs\":333}"

echo
echo "== Watchdog off by default =="
stop_server
start_server "watchdog off by default"

request GET /api/health token
assert_exact "GET /api/health with no --watchdog-ms reports watchdogMs 0, watchdogArmed false and keepaliveMs 0" \
    200 '{"ok":true,"mode":"simulator","main":0,"halted":false,"running":null,"timeoutMs":2000,"watchdogMs":0,"watchdogArmed":false,"keepaliveMs":0}'

start_run "{\"name\":\"demo.txt\",\"delayMs\":${RUN_DELAY_MS}}"
wait_run
check_run_response "POST /api/run with the watchdog off completes the same long run" \
    "$COMPLETE_BODY" "no --watchdog-ms option, no requests during the run"

check_keepalive_interval() {
    local watchdog_ms="$1"
    local expected_keepalive_ms="$2"
    local keepalive_interval_ms
    local keepalive_pings
    echo
    echo "== Keepalive from health at watchdog ${watchdog_ms} ms =="
    start_server "watchdog ${watchdog_ms} ms keepalive" --watchdog-ms "$watchdog_ms"
    request GET /api/health token
    assert_exact "GET /api/health with --watchdog-ms ${watchdog_ms} reports watchdogMs ${watchdog_ms}, watchdogArmed false and keepaliveMs ${expected_keepalive_ms}" \
        200 "{\"ok\":true,\"mode\":\"simulator\",\"main\":0,\"halted\":false,\"running\":null,\"timeoutMs\":2000,\"watchdogMs\":${watchdog_ms},\"watchdogArmed\":false,\"keepaliveMs\":${expected_keepalive_ms}}"
    keepalive_interval_ms="$(printf '%s' "$ACTUAL_BODY" | python3 -c 'import json, sys; print(json.load(sys.stdin)["keepaliveMs"])' 2>/dev/null || echo 0)"
    if [[ "$keepalive_interval_ms" != "$expected_keepalive_ms" ]]; then
        LAST_COMMAND="GET /api/health on the ${watchdog_ms} ms server"
        LAST_OUTPUT="$ACTUAL_BODY"
        fail "GET /api/health reports keepaliveMs ${expected_keepalive_ms} for watchdog ${watchdog_ms} ms" \
            "keepaliveMs ${expected_keepalive_ms}" "keepaliveMs ${keepalive_interval_ms}"
    fi

    start_run "{\"name\":\"demo.txt\",\"delayMs\":${RUN_DELAY_MS}}"
    keepalive_pings=0
    while kill -0 "$RUN_PID" 2>/dev/null; do
        request GET /api/health token
        if [[ "$ACTUAL_CODE" != "200" ]]; then
            prepare_http_failure_output
            fail "GET /api/health at keepaliveMs ${keepalive_interval_ms} during the ${watchdog_ms} ms run returns HTTP 200" \
                "HTTP 200 with health JSON" "HTTP $ACTUAL_CODE"
        fi
        keepalive_pings=$((keepalive_pings + 1))
        python3 -c "import time; time.sleep(${keepalive_interval_ms} / 1000.0)"
    done
    wait_run
    check_run_response "POST /api/run with pings every reported keepaliveMs ${keepalive_interval_ms} at watchdog ${watchdog_ms} ms completes" \
        "$COMPLETE_BODY" "$keepalive_pings health pings every ${keepalive_interval_ms} ms"

    start_run "{\"name\":\"demo.txt\",\"delayMs\":${RUN_DELAY_MS}}"
    wait_run
    check_run_response "POST /api/run with no request at watchdog ${watchdog_ms} ms stops by the watchdog with stopReason watchdog" \
        "$WATCHDOG_STOP_BODY" "no requests after the run started"
}

check_keepalive_interval 500 166
check_keepalive_interval 1000 333

echo
echo "Watchdog smoke: $OK_COUNT ok, 0 failed"
