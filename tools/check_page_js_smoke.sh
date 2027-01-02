#!/usr/bin/env bash
# check_page_js_smoke.sh - run the served control page inline JavaScript under node.
#
# Usage (from any directory):
#   bash tools/check_page_js_smoke.sh
#   bash tools/check_page_js_smoke.sh --force-fail
#
# Needs Node.js, Python 3 (for extracting the inline <script> block), JDK 17
# (java, javac, jar) and curl. It builds control/pc/build/idroid-control.jar
# with tools/build_control.sh and starts:
#   serve --host 127.0.0.1 --port 0 --token <random> --log <temporary file>
# with the offline simulator. It fetches GET / with curl and the token header,
# extracts the inline <script> block into a temporary file, and runs that
# script under node with a minimal fake page supplied below: stub DOM elements
# that record their state, a fetch stub that records method, path, headers and
# body and returns chosen JSON, setInterval/setTimeout stubs that record delays
# without firing, and a localStorage stub that records writes.
#
# It proves:
#   - With health answering keepaliveMs 0, the page sets no keepalive timer.
#   - With health answering keepaliveMs 666, the page sets one active timer at
#     666 ms, not max(1000, watchdogMs / 3).
#   - Pressing Send issues POST /api/send with the X-Auth-Token header and the
#     command bytes in the body.
#   - Pressing STOP issues POST /api/halt; Resume takes two taps: the first tap
#     issues no request, the second tap issues POST /api/resume.
#   - The token never reaches localStorage (no write at all in the page).
#
# --force-fail uses one deliberately wrong expected value (667 ms instead of
# 666 ms for the keepalive timer) so the script exits 1 with a clean message.
#
# It prints one OK line per check, with command, expected and actual values,
# and finishes with `Page JS smoke: N ok, 0 failed`. The exit trap kills and
# waits for the server and removes the temporary directory. When node, python3,
# java or curl is missing, it prints one OK skip line and exits 0.

set -eu

if ! command -v node >/dev/null 2>&1; then
    echo "OK skip: node is missing; the page JavaScript smoke test needs Node.js"
    exit 0
fi
NODE_VERSION="$(node --version)"
if ! command -v python3 >/dev/null 2>&1; then
    echo "OK skip: python3 is missing; the page JavaScript smoke test needs Python 3"
    exit 0
fi
if ! command -v java >/dev/null 2>&1; then
    echo "OK skip: java is missing; the page JavaScript smoke test needs JDK 17"
    exit 0
fi
if ! command -v curl >/dev/null 2>&1; then
    echo "OK skip: curl is missing; the page JavaScript smoke test needs curl"
    exit 0
fi

FORCE_FAIL=0
if [[ $# -gt 0 ]]; then
    if [[ $# -eq 1 && "$1" == "--force-fail" ]]; then
        FORCE_FAIL=1
    else
        echo "usage: $0 [--force-fail]" >&2
        exit 2
    fi
fi

echo "Node.js runtime: $NODE_VERSION"

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

JAR_FILE="control/pc/build/idroid-control.jar"

echo "== Build =="
bash tools/build_control.sh

TOKEN=""
if command -v od >/dev/null 2>&1 && [[ -r /dev/urandom ]]; then
    TOKEN="$(od -An -tx1 -N16 /dev/urandom | tr -d ' \n')"
fi
if [[ -z "$TOKEN" ]]; then
    TOKEN="page-js-smoke-$(date +%s)-$$-$RANDOM"
fi

TMP_DIR="$(mktemp -d)"
SERVER_PID=""
SERVER_OUT="$TMP_DIR/serve.out"
SERVER_ERR="$TMP_DIR/serve.err"
PAGE_HTML="$TMP_DIR/page.html"
PAGE_JS="$TMP_DIR/page-inline.js"
HARNESS_JS="$TMP_DIR/page_harness.js"
NODE_OUT="$TMP_DIR/node.out"
NODE_ERR="$TMP_DIR/node.err"
EXTRACT_OUT="$TMP_DIR/extract.out"
CURL_ERR_FILE="$TMP_DIR/curl.err"
LOG_FILE="$TMP_DIR/command-log.jsonl"
BASE_URL=""
LAST_COMMAND=""
LAST_OUTPUT=""

cleanup() {
    if [[ -n "${SERVER_PID:-}" ]]; then
        kill "$SERVER_PID" 2>/dev/null || true
        wait "$SERVER_PID" 2>/dev/null || true
        SERVER_PID=""
    fi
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
    if [[ -n "$LAST_OUTPUT" ]]; then
        echo "  output:" >&2
        printf '%s\n' "$LAST_OUTPUT" >&2
    else
        echo "  output: (no output)" >&2
    fi
    if [[ -s "$SERVER_OUT" ]]; then
        echo "  server stdout:" >&2
        cat "$SERVER_OUT" >&2
    fi
    if [[ -s "$SERVER_ERR" ]]; then
        echo "  server stderr:" >&2
        cat "$SERVER_ERR" >&2
    fi
    echo "Page JS smoke: 0 ok, 1 failed" >&2
    exit 1
}

start_server() {
    : >"$SERVER_OUT"
    : >"$SERVER_ERR"
    LAST_COMMAND="java -jar $JAR_FILE serve --host 127.0.0.1 --port 0 --token <token> --log $LOG_FILE"
    LAST_OUTPUT=""
    java -jar "$JAR_FILE" serve --host 127.0.0.1 --port 0 --token "$TOKEN" \
        --log "$LOG_FILE" >"$SERVER_OUT" 2>"$SERVER_ERR" &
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
        LAST_OUTPUT="$(printf '%s\n%s\n' "$(cat "$SERVER_OUT" 2>/dev/null || true)" "$(cat "$SERVER_ERR" 2>/dev/null || true)")"
        fail "serve starts on 127.0.0.1 with token and an ephemeral port" \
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
    echo "Bridge on $BASE_URL (token set, ephemeral port, log $LOG_FILE)"
}

echo
echo "== Fetch page and extract inline script =="
start_server

LAST_COMMAND="curl -sS --noproxy '*' --max-time 5 -H 'X-Auth-Token: <token>' -o <page.html> -w '%{http_code}' $BASE_URL/"
set +e
HTTP_CODE="$(curl -sS --noproxy '*' --max-time 5 -H "X-Auth-Token: $TOKEN" \
    -o "$PAGE_HTML" -w '%{http_code}' "$BASE_URL/" 2>"$CURL_ERR_FILE")"
CURL_STATUS=$?
set -e
if [[ "$CURL_STATUS" -ne 0 ]]; then
    LAST_OUTPUT="curl exit $CURL_STATUS: $(cat "$CURL_ERR_FILE" 2>/dev/null || true)"
    fail "GET / with token answers HTTP 200 with the page HTML" \
        "HTTP 200 and an HTML page" \
        "curl exit $CURL_STATUS"
fi
if [[ "$HTTP_CODE" != "200" ]]; then
    LAST_OUTPUT="HTTP $HTTP_CODE; body: $(head -c 500 "$PAGE_HTML" 2>/dev/null || true)"
    fail "GET / with token answers HTTP 200 with the page HTML" \
        "HTTP 200 and the page HTML" \
        "HTTP $HTTP_CODE"
fi
echo "GET / -> HTTP $HTTP_CODE, $(wc -c <"$PAGE_HTML" | tr -d ' ') bytes"

LAST_COMMAND="python3 <extract inline script> $PAGE_HTML $PAGE_JS"
set +e
python3 - "$PAGE_HTML" "$PAGE_JS" >"$EXTRACT_OUT" 2>&1 <<'PY'
import re
import sys

html_path, script_path = sys.argv[1], sys.argv[2]
with open(html_path, "r", encoding="utf-8") as handle:
    html = handle.read()
match = re.search(r"<script(?:\s[^>]*)?>(.*?)</script>", html, re.DOTALL | re.IGNORECASE)
if match is None or not match.group(1).strip():
    print("no non-empty inline <script> block in GET / HTML", file=sys.stderr)
    sys.exit(1)
with open(script_path, "w", encoding="utf-8") as handle:
    handle.write(match.group(1))
print("extracted %d characters of inline JavaScript" % len(match.group(1)))
PY
EXTRACT_STATUS=$?
set -e
LAST_OUTPUT="$(cat "$EXTRACT_OUT" 2>/dev/null || true)"
if [[ "$EXTRACT_STATUS" -ne 0 || ! -s "$PAGE_JS" ]]; then
    fail "GET / HTML carries an inline <script> block" \
        "one non-empty inline <script> block" \
        "script block missing or empty"
fi
echo "$LAST_OUTPUT"

cat >"$HARNESS_JS" <<'JS'
'use strict';

const fs = require('fs');
const vm = require('vm');

const pageScriptPath = process.argv[2];
const token = process.argv[3];
const forceFail = process.argv[4] === '1';

let okCount = 0;

function pass(description, command, expected, actual) {
  okCount += 1;
  console.log('OK ' + description);
  console.log('  command: ' + command);
  console.log('  expected: ' + expected);
  console.log('  actual: ' + actual);
}

function fail(description, command, expected, actual) {
  console.error('FAIL: ' + description);
  console.error('  command: ' + command);
  console.error('  expected: ' + expected);
  console.error('  actual: ' + actual);
  console.error('Page JS smoke: ' + okCount + ' ok, 1 failed');
  process.exit(1);
}

function check(description, command, expected, actual, ok) {
  if (ok) {
    pass(description, command, expected, actual);
  } else {
    fail(description, command, expected, actual);
  }
}

function makeElement(tagName, id) {
  return {
    tagName: String(tagName || 'div').toUpperCase(),
    id: id || '',
    value: '',
    textContent: '',
    hidden: false,
    disabled: false,
    className: '',
    type: '',
    children: [],
    listeners: Object.create(null),
    events: [],
    focused: false,
    appendChild(child) {
      this.children.push(child);
      return child;
    },
    addEventListener(type, handler) {
      if (!this.listeners[type]) {
        this.listeners[type] = [];
      }
      this.listeners[type].push(handler);
    },
    focus() {
      this.focused = true;
    },
    click() {
      this.events.push('click');
      const handlers = this.listeners.click || [];
      for (const handler of handlers) {
        handler({ type: 'click', target: this, preventDefault() {} });
      }
    }
  };
}

const elements = new Map();
const queriedElements = new Map();
const queriedSelectors = [];

const documentStub = {
  getElementById(id) {
    const key = String(id);
    if (!elements.has(key)) {
      elements.set(key, makeElement('div', key));
    }
    return elements.get(key);
  },
  querySelector(selector) {
    const key = String(selector);
    queriedSelectors.push(key);
    if (!queriedElements.has(key)) {
      queriedElements.set(key, makeElement('div', key));
    }
    return queriedElements.get(key);
  },
  createElement(tagName) {
    return makeElement(tagName, '');
  }
};

const localStorageWrites = [];
const localStorageStub = {
  getItem() {
    return null;
  },
  setItem(key, value) {
    localStorageWrites.push({ operation: 'setItem', key: String(key), value: String(value) });
  },
  removeItem(key) {
    localStorageWrites.push({ operation: 'removeItem', key: String(key), value: null });
  },
  clear() {
    localStorageWrites.push({ operation: 'clear', key: null, value: null });
  }
};

let nextTimerId = 1;
const recordedIntervals = [];
const recordedTimeouts = [];
const activeIntervals = new Map();

function setIntervalStub(fn, delay) {
  const entry = { id: nextTimerId++, fn, delay: Number(delay), cleared: false };
  recordedIntervals.push(entry);
  activeIntervals.set(entry.id, entry);
  return entry.id;
}

function clearIntervalStub(id) {
  const entry = activeIntervals.get(id);
  if (entry) {
    entry.cleared = true;
  }
  activeIntervals.delete(id);
}

function setTimeoutStub(fn, delay) {
  const entry = { id: nextTimerId++, fn, delay: Number(delay), cleared: false };
  recordedTimeouts.push(entry);
  return entry.id;
}

function clearTimeoutStub(id) {
  const entry = recordedTimeouts.find((item) => item.id === id);
  if (entry) {
    entry.cleared = true;
  }
}

let healthState = {
  ok: true,
  mode: 'simulator',
  main: 0,
  halted: false,
  running: 'demo.txt',
  timeoutMs: 2000,
  watchdogMs: 2000,
  watchdogArmed: true,
  keepaliveMs: 0
};

const fetchCalls = [];

function responseFor(method, path) {
  if (path === '/api/health') {
    return { status: 200, body: JSON.stringify(healthState) };
  }
  if (path === '/api/commands') {
    return { status: 200, body: JSON.stringify([{ name: 'GO_FORWARD', frame: '13 41 01' }]) };
  }
  if (path === '/api/scripts') {
    return { status: 200, body: JSON.stringify([]) };
  }
  if (path === '/api/log?limit=50' || path === '/api/log') {
    return { status: 200, body: JSON.stringify([]) };
  }
  if (path === '/api/doctor') {
    return { status: 200, body: JSON.stringify({ ok: true, warn: 0, fail: 0, checks: [] }) };
  }
  if (path === '/api/reconnect' && method === 'POST') {
    return { status: 200, body: JSON.stringify({ connected: true }) };
  }
  if (path === '/api/send' && method === 'POST') {
    return { status: 200, body: JSON.stringify({ sent: '13 41 01', reply: '21', status: 'ok' }) };
  }
  if (path === '/api/halt' && method === 'POST') {
    return { status: 200, body: JSON.stringify({ status: 'halted' }) };
  }
  if (path === '/api/resume' && method === 'POST') {
    return { status: 200, body: JSON.stringify({ status: 'ok' }) };
  }
  return { status: 404, body: JSON.stringify({ error: 'not found' }) };
}

function fetchStub(url, init) {
  init = init || {};
  const record = {
    method: init.method || 'GET',
    path: String(url),
    headers: init.headers ? Object.assign({}, init.headers) : {},
    body: init.body === undefined ? null : String(init.body)
  };
  fetchCalls.push(record);
  const result = responseFor(record.method, record.path);
  return Promise.resolve({
    status: result.status,
    ok: result.status >= 200 && result.status < 300,
    async text() {
      return result.body;
    },
    async json() {
      return JSON.parse(result.body);
    }
  });
}

const sandbox = {
  document: documentStub,
  fetch: fetchStub,
  setInterval: setIntervalStub,
  clearInterval: clearIntervalStub,
  setTimeout: setTimeoutStub,
  clearTimeout: clearTimeoutStub,
  localStorage: localStorageStub,
  console,
  navigator: {},
  window: null
};
const context = vm.createContext(sandbox);
sandbox.window = sandbox;

async function settle(rounds) {
  for (let i = 0; i < rounds; i += 1) {
    await Promise.resolve();
  }
  await new Promise((resolve) => setImmediate(resolve));
  for (let i = 0; i < rounds; i += 1) {
    await Promise.resolve();
  }
}

function activeDelays() {
  return Array.from(activeIntervals.values()).map((entry) => entry.delay);
}

function recordedIntervalText() {
  return recordedIntervals
    .map((entry) => String(entry.delay) + (entry.cleared ? ' (cleared)' : ''))
    .join(', ') || 'none';
}

function simpleCallText(call) {
  return call ? call.method + ' ' + call.path : 'no request';
}

async function main() {
  const pageScript = fs.readFileSync(pageScriptPath, 'utf8');
  try {
    vm.runInContext(pageScript, context, { filename: 'served-page-inline.js' });
  } catch (error) {
    fail(
      'extracted inline page script executes under node',
      'node <page_harness.js> <extracted-page-script.js> <token>',
      'the inline script runs without throwing',
      error && error.stack ? error.stack : String(error)
    );
  }

  await settle(50);
  const delaysZero = activeDelays();
  check(
    'health keepaliveMs 0 sets no keepalive timer',
    'node <fake page harness>: GET /api/health answers keepaliveMs 0 and running "demo.txt"; page script settles',
    '0 active keepalive timers (no active interval)',
    delaysZero.length === 0
      ? '0 active intervals; recorded setInterval delays: ' + recordedIntervalText()
      : 'active interval delays: ' + delaysZero.join(', ') + '; recorded setInterval delays: ' + recordedIntervalText(),
    delaysZero.length === 0
  );

  healthState = {
    ok: true,
    mode: 'simulator',
    main: 0,
    halted: false,
    running: 'demo.txt',
    timeoutMs: 2000,
    watchdogMs: 2000,
    watchdogArmed: true,
    keepaliveMs: 666
  };
  const tokenInput = documentStub.getElementById('auth-token');
  tokenInput.value = token;
  documentStub.getElementById('auth-submit').click();
  await settle(80);
  const delays666 = activeDelays();
  const expectedDelay = forceFail ? 667 : 666;
  const timerOk = delays666.length === 1 && delays666[0] === expectedDelay;
  check(
    'health keepaliveMs 666 sets one keepalive timer at 666 ms',
    'node <fake page harness>: enter the token and click #auth-submit so GET /api/health answers keepaliveMs 666 and running "demo.txt"',
    'exactly 1 active keepalive timer at ' + expectedDelay + ' ms',
    delays666.length + ' active interval(s) with delays [' + delays666.join(', ') + ']; recorded setInterval delays: ' + recordedIntervalText(),
    timerOk
  );

  const callsBeforeSend = fetchCalls.length;
  const hexInput = documentStub.getElementById('hex-frame');
  hexInput.value = '13 41 01';
  documentStub.getElementById('hex-send').click();
  await settle(80);
  const sendCalls = fetchCalls.slice(callsBeforeSend).filter((call) => call.path === '/api/send');
  const sendCall = sendCalls.length === 1 ? sendCalls[0] : (sendCalls[sendCalls.length - 1] || null);
  const sendHeaderOk = !!sendCall && sendCall.headers['X-Auth-Token'] === token;
  const sendBodyOk = !!sendCall && sendCall.body === '{"hex":"13 41 01"}';
  let sendActual = 'no POST /api/send request';
  if (sendCall) {
    sendActual = sendCall.method + ' ' + sendCall.path
      + ' | X-Auth-Token: ' + (sendHeaderOk ? '<token>' : JSON.stringify(sendCall.headers['X-Auth-Token'] || null))
      + ' | body: ' + sendCall.body;
  }
  check(
    'pressing send issues POST /api/send with X-Auth-Token and the command bytes in the body',
    'node <fake page harness>: set #hex-frame to "13 41 01" and click #hex-send',
    'POST /api/send | X-Auth-Token: <token> | body: {"hex":"13 41 01"}',
    sendActual,
    sendCalls.length === 1 && !!sendCall && sendCall.method === 'POST' && sendHeaderOk && sendBodyOk
  );

  healthState.halted = true;
  const callsBeforeStop = fetchCalls.length;
  documentStub.getElementById('stop-button').click();
  await settle(80);
  const stopCalls = fetchCalls.slice(callsBeforeStop).filter((call) => call.path === '/api/halt');
  const stopCall = stopCalls.length === 1 ? stopCalls[0] : (stopCalls[stopCalls.length - 1] || null);
  check(
    'pressing STOP issues POST /api/halt',
    'node <fake page harness>: click #stop-button while health answers halted true',
    'POST /api/halt',
    simpleCallText(stopCall),
    stopCalls.length === 1 && !!stopCall && stopCall.method === 'POST'
  );

  const resumeButton = documentStub.getElementById('resume-button');
  const callsBeforeResume1 = fetchCalls.length;
  resumeButton.click();
  await settle(20);
  const resume1Calls = fetchCalls.slice(callsBeforeResume1);
  check(
    'the first Resume tap issues no request',
    'node <fake page harness>: click #resume-button once while halted',
    '0 new requests; #resume-button text "Tap again to confirm Resume"',
    resume1Calls.length + ' new request(s)'
      + (resume1Calls.length ? ': ' + resume1Calls.map(simpleCallText).join(', ') : '')
      + '; #resume-button text ' + JSON.stringify(resumeButton.textContent),
    resume1Calls.length === 0 && resumeButton.textContent === 'Tap again to confirm Resume'
  );

  healthState.halted = false;
  const callsBeforeResume2 = fetchCalls.length;
  resumeButton.click();
  await settle(80);
  const resumeCalls = fetchCalls.slice(callsBeforeResume2).filter((call) => call.path === '/api/resume');
  const resumeCall = resumeCalls.length === 1 ? resumeCalls[0] : (resumeCalls[resumeCalls.length - 1] || null);
  check(
    'the second Resume tap issues POST /api/resume',
    'node <fake page harness>: click #resume-button a second time while halted',
    'POST /api/resume',
    simpleCallText(resumeCall),
    resumeCalls.length === 1 && !!resumeCall && resumeCall.method === 'POST'
  );

  const tokenInStorage = JSON.stringify(localStorageWrites).includes(token);
  const shownWrites = localStorageWrites.map((write) => ({
    operation: write.operation,
    key: write.key,
    value: write.value && write.value.includes(token) ? '<token>' : write.value
  }));
  check(
    'the token never reaches localStorage',
    'node <fake page harness>: inspect stubbed localStorage writes after authentication and all interactions',
    '0 localStorage writes; token absent from all stored keys and values',
    localStorageWrites.length === 0
      ? '0 writes: []'
      : localStorageWrites.length + ' write(s): ' + JSON.stringify(shownWrites),
    localStorageWrites.length === 0 && !tokenInStorage
  );

  console.log('');
  console.log('Page JS smoke: ' + okCount + ' ok, 0 failed');
}

main().catch((error) => {
  fail(
    'page JavaScript smoke harness finishes without an unexpected error',
    'node <page_harness.js> <extracted-page-script.js> <token>',
    'all assertions run and pass',
    error && error.stack ? error.stack : String(error)
  );
});
JS

echo
echo "== Run extracted page JavaScript under node $NODE_VERSION =="
LAST_COMMAND="node <page_harness.js> <extracted-page-script.js> <token>"
if [[ "$FORCE_FAIL" -eq 1 ]]; then
    LAST_COMMAND="$LAST_COMMAND --force-fail"
fi
set +e
node "$HARNESS_JS" "$PAGE_JS" "$TOKEN" "$FORCE_FAIL" >"$NODE_OUT" 2>"$NODE_ERR"
NODE_STATUS=$?
set -e
cat "$NODE_OUT"
if [[ -s "$NODE_ERR" ]]; then
    cat "$NODE_ERR" >&2
fi
if [[ "$NODE_STATUS" -ne 0 ]]; then
    if ! grep -q '^FAIL:' "$NODE_ERR"; then
        LAST_OUTPUT="$(cat "$NODE_ERR" 2>/dev/null || true)"
        fail "node runs the extracted inline page script under the fake page" \
            "the script runs and all page assertions pass" \
            "node exited $NODE_STATUS"
    fi
    if [[ -s "$SERVER_OUT" ]]; then
        echo "  server stdout:" >&2
        cat "$SERVER_OUT" >&2
    fi
    if [[ -s "$SERVER_ERR" ]]; then
        echo "  server stderr:" >&2
        cat "$SERVER_ERR" >&2
    fi
    exit 1
fi

exit 0
