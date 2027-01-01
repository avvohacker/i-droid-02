package idroid.control;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Local HTTP bridge for a {@link RobotSession}.
 *
 * <p>The server binds to 127.0.0.1 by default and uses only the JDK module
 * {@code jdk.httpserver}. A non-loopback bind address needs a token and fails
 * closed without one. It uses a cached worker pool so halt, resume, health and
 * the read-only endpoints answer while a routine runs. Link operations are
 * still serialized, so two requests never interleave on the link.</p>
 *
 * <p>{@code GET /} serves one self-contained HTML page with inline CSS and
 * JavaScript and no external resources. API responses use
 * {@code Content-Type: application/json}; {@code GET /api/doctor} uses
 * {@code Content-Type: application/json; charset=utf-8}. The endpoints are
 * {@code GET /api/health}, {@code GET /api/doctor}, {@code GET /api/commands},
 * {@code GET /api/scripts}, {@code GET /api/log}, {@code POST /api/send},
 * {@code POST /api/run}, {@code POST /api/halt}, {@code POST /api/resume} and
 * {@code POST /api/reconnect}. While bound to loopback, requests from a
 * non-loopback address get HTTP 403; a non-loopback bind accepts clients that
 * arrive on that interface. Bad JSON, an unknown command, a frame that is not three bytes, a bad
 * routine name, a bad delay, a bad log limit and a wrong method get HTTP 400
 * with an error object and send no frame. {@code GET /api/log} answers HTTP
 * 404 when no command log is configured. {@code POST /api/halt} enters the
 * halted state and asks a running routine to stop before its next frame;
 * while halted {@code POST /api/send}, {@code POST /api/run} and
 * {@code POST /api/reconnect} answer HTTP 409 with {@code {"error":"halted"}}.
 * With {@code --watchdog-ms N} (N > 0), a routine run also stops through the
 * same cooperative stop flag when no authenticated {@code /api/} request has
 * arrived for N milliseconds; the run response then adds
 * {@code "stopReason":"watchdog"}, while the halted state stays clear so a
 * later send still works. {@code GET /api/health} reports the configured
 * {@code watchdogMs}, whether the timer is currently armed
 * ({@code watchdogArmed}) and the page keepalive interval
 * ({@code keepaliveMs}, 0 when the guard is off).
 * A second {@code POST /api/run} while a routine is running answers HTTP 409
 * with {@code {"error":"routine already running: <name>"}} and sends no
 * frame, because two scripts writing to one serial link at once would
 * interleave frames. Only {@code POST /api/resume} clears
 * the halted state. When a token is configured, every {@code /api/} request
 * must carry it in the {@code X-Auth-Token} header or gets HTTP 401 with
 * {@code {"error":"unauthorized"}}. {@code GET /} never needs the token.</p>
 *
 * <p>The token is optional on loopback and required for a non-loopback bind.
 * It is not a security boundary: the bridge is a local convenience, any local
 * process can read the environment variable {@code IDROID_TOKEN}, and on a
 * non-loopback bind the token travels unencrypted on the local network.</p>
 */
public final class HttpBridge {
    public static final int DEFAULT_PORT = 8080;
    public static final String LOOPBACK_ADDRESS = "127.0.0.1";
    public static final String MODE_SIMULATOR = "simulator";
    public static final String MODE_SERIAL = "serial";
    private static final String JSON_CONTENT_TYPE = "application/json";
    private static final String DOCTOR_CONTENT_TYPE = "application/json; charset=utf-8";
    private static final String HTML_CONTENT_TYPE = "text/html; charset=utf-8";
    private static final Doctor.PortProbe BRIDGE_PORT_PROBE = new Doctor.PortProbe() {
        @Override
        public boolean canBind() {
            return false;
        }

        @Override
        public Doctor.PortProbe.PortState state() {
            return Doctor.PortProbe.PortState.SELF;
        }
    };
    private static final long DEFAULT_ROUTINE_DELAY_MS = 300;
    private static final long MIN_ROUTINE_DELAY_MS = 0;
    private static final long MAX_ROUTINE_DELAY_MS = 5000;
    private static final String PAGE_HTML = """
            <!DOCTYPE html>
            <html lang='en'>
            <head>
            <meta charset='utf-8'>
            <meta name='viewport' content='width=device-width, initial-scale=1'>
            <title>i-Droid 02 control bridge - test surface</title>
            <style>
            * { box-sizing: border-box; }
            body { margin: 0; background: #f4f4f4; color: #111; font: 1rem/1.4 system-ui, Arial, sans-serif; }
            main { max-width: 40rem; margin: 0 auto; padding: 0.75rem; }
            h1 { font-size: 1.3rem; margin: 0.25rem 0 0.5rem; }
            h2 { font-size: 1.05rem; margin: 1.25rem 0 0.5rem; }
            .note { color: #333; font-size: 0.9rem; }
            .status { margin: 0.25rem 0; padding: 0.6rem 0.75rem; border: 1px solid #333; border-radius: 0.35rem; background: #fff; font-weight: 700; overflow-wrap: anywhere; }
            .commands { display: grid; grid-template-columns: 1fr; gap: 0.5rem; }
            button { display: block; width: 100%; min-height: 3rem; padding: 0.65rem 0.75rem; border: 1px solid #333; border-radius: 0.35rem; background: #fff; color: #111; font: inherit; cursor: pointer; }
            button:disabled { opacity: 0.55; cursor: not-allowed; }
            button.secondary { background: #e6e6e6; }
            [hidden] { display: none !important; }
            .emergency-bar { position: sticky; top: 0; z-index: 10; margin: 0 -0.75rem 0.5rem; padding: 0.5rem 0.75rem; background: #f4f4f4; border-bottom: 1px solid #333; }
            .stop-button { min-height: 4.5rem; margin: 0; background: #9b0000; color: #fff; border: 2px solid #111; font-size: 1.3rem; font-weight: 700; letter-spacing: 0.08em; }
            .stop-button:active { background: #6f0000; }
            .resume-button { margin-top: 0.5rem; background: #fff3cd; color: #111; border: 2px solid #111; font-weight: 700; }
            .halt-banner { margin: 0.5rem 0 0; padding: 0.65rem 0.75rem; border: 2px solid #9b0000; border-radius: 0.35rem; background: #ffe5e5; color: #111; font-weight: 700; }
            input:disabled { background: #ddd; color: #555; opacity: 0.75; cursor: not-allowed; }
            .command-button { display: flex; flex-direction: column; align-items: flex-start; gap: 0.15rem; text-align: left; }
            .command-name { font-weight: 700; }
            .command-frame { font-family: monospace; font-size: 0.9rem; }
            label { display: block; margin: 0.25rem 0; font-weight: 700; }
            #hex-frame, #auth-token { display: block; width: 100%; min-height: 3rem; margin: 0.25rem 0 0.5rem; padding: 0.5rem 0.65rem; border: 1px solid #333; border-radius: 0.35rem; background: #fff; color: #111; font-family: monospace; font-size: 1rem; }
            .error { color: #9b0000; font-weight: 700; }
            .doctor-list { list-style: none; margin: 0.5rem 0 0; padding: 0; border: 1px solid #777; border-radius: 0.35rem; background: #fff; }
            .doctor-list li { padding: 0.5rem 0.65rem; border-bottom: 1px solid #ccc; font-family: monospace; font-size: 0.9rem; overflow-wrap: anywhere; }
            .doctor-list li:last-child { border-bottom: 0; }
            .doctor-ok { color: #111; }
            .doctor-warn { background: #fff3cd; color: #111; font-weight: 700; }
            .doctor-fail { background: #ffe5e5; color: #9b0000; font-weight: 700; }
            .button-row { display: grid; grid-template-columns: repeat(auto-fit, minmax(8rem, 1fr)); gap: 0.5rem; }
            .log-head { display: flex; flex-direction: column; align-items: stretch; gap: 0.5rem; margin-top: 1.25rem; }
            .log-head h2 { margin: 0; }
            .log { list-style: none; margin: 0.5rem 0 0; padding: 0; border: 1px solid #777; border-radius: 0.35rem; background: #fff; min-height: 4rem; font-family: monospace; }
            .log:empty::before { content: 'No results yet.'; display: block; padding: 0.65rem; color: #555; font-family: sans-serif; }
            .log li { padding: 0.5rem 0.65rem; border-bottom: 1px solid #ccc; font-size: 0.9rem; overflow-wrap: anywhere; }
            .log li:last-child { border-bottom: 0; }
            #command-log:empty::before { content: none; }
            </style>
            </head>
            <body>
            <main>
            <div class='emergency-bar'>
            <button id='stop-button' type='button' class='stop-button' aria-label='Emergency stop'>STOP</button>
            <button id='resume-button' type='button' class='resume-button' hidden>Resume</button>
            <p id='halt-banner' class='halt-banner' role='alert' hidden>Bridge halted. Commands, routines and raw hex are blocked. Tap Resume twice to re-arm the bridge.</p>
            </div>
            <h1>i-Droid 02 control bridge</h1>
            <p class='note'>Test surface for local use only. By default the bridge listens on 127.0.0.1 only; a non-loopback address needs a token.</p>
            <section>
            <h2>Emergency stop</h2>
            <p class='note'>STOP halts the bridge and asks a running routine to stop before its next frame. It cannot recall a frame already written to the link. While halted, commands, routines and raw hex are blocked until Resume is confirmed twice. For a moving robot, the emergency stop is still the power switch.</p>
            </section>
            <section>
            <h2>Access and token</h2>
            <p class='note'>The token is optional on loopback only; a non-loopback address needs it. Any local process can read the environment variable IDROID_TOKEN. It is not protection against a local attacker with the same user account.</p>
            </section>
            <section id='auth-section' hidden>
            <h2>Access token</h2>
            <p class='note'>This bridge requires a token. Enter it below; the token stays in this tab's memory only.</p>
            <label for='auth-token'>Token</label>
            <input id='auth-token' name='auth-token' type='password' autocomplete='off' spellcheck='false'>
            <button id='auth-submit' type='button' class='secondary'>Use token</button>
            <p id='auth-error' class='error' role='alert' hidden></p>
            </section>
            <section>
            <h2>Status</h2>
            <p id='status' class='status' role='status' aria-live='polite'>Loading bridge status...</p>
            </section>
            <section>
            <h2>Environment</h2>
            <p class='note'>Check the local Java runtime, platform, device path, bridge port, token and build artifact, or reopen the robot link without restarting the server.</p>
            <div class='button-row'>
            <button id='doctor-button' type='button' class='secondary'>Check environment</button>
            <button id='reconnect-button' type='button' class='secondary'>Reconnect</button>
            </div>
            <p id='reconnect-status' class='status' role='status' aria-live='polite' hidden></p>
            <p id='doctor-error' class='error' role='alert' hidden></p>
            <ul id='doctor-checks' class='doctor-list' aria-live='polite' aria-label='Environment checks'></ul>
            <p id='doctor-summary' class='status' role='status' aria-live='polite' hidden></p>
            </section>
            <section>
            <h2>Commands</h2>
            <div id='commands' class='commands'></div>
            <p id='commands-error' class='error' role='alert' hidden></p>
            </section>
            <section>
            <h2>Routines</h2>
            <div id='routines' class='commands'></div>
            <p id='routines-error' class='error' role='alert' hidden></p>
            <p class='note'>Routines are script files in the scripts folder next to control/pc.</p>
            </section>
            <section>
            <h2>Raw hex frame</h2>
            <label for='hex-frame'>Three hex bytes, for example 13 41 01</label>
            <input id='hex-frame' name='hex-frame' type='text' inputmode='text' autocomplete='off' spellcheck='false' placeholder='13 41 01'>
            <button id='hex-send' type='button' class='secondary'>Send hex frame</button>
            <p class='note'>Spaced, comma-separated, 0x-prefixed or contiguous bytes are accepted.</p>
            </section>
            <section>
            <div class='log-head'>
            <h2>Result log</h2>
            <button id='log-clear' type='button' class='secondary'>Clear log</button>
            </div>
            <ul id='log' class='log' aria-live='polite' aria-label='Result log'></ul>
            </section>
            <section>
            <h2>Command log</h2>
            <p id='command-log-note' class='note'>__COMMAND_LOG_NOTE__</p>
            <ul id='command-log' class='log'__COMMAND_LOG_HIDDEN__ aria-live='polite' aria-label='Command log'>__COMMAND_LOG_ENTRIES__</ul>
            </section>
            </main>
            <script>
            (function () {
              'use strict';

              var statusEl = document.getElementById('status');
              var commandsEl = document.getElementById('commands');
              var commandsError = document.getElementById('commands-error');
              var hexInput = document.getElementById('hex-frame');
              var hexSend = document.getElementById('hex-send');
              var logEl = document.getElementById('log');
              var clearButton = document.getElementById('log-clear');
              var routinesEl = document.getElementById('routines');
              var routinesError = document.getElementById('routines-error');
              var commandLogEl = document.getElementById('command-log');
              var commandLogNote = document.getElementById('command-log-note');
              var authSection = document.getElementById('auth-section');
              var tokenInput = document.getElementById('auth-token');
              var tokenSubmit = document.getElementById('auth-submit');
              var authError = document.getElementById('auth-error');
              var stopButton = document.getElementById('stop-button');
              var resumeButton = document.getElementById('resume-button');
              var haltBanner = document.getElementById('halt-banner');
              var doctorButton = document.getElementById('doctor-button');
              var doctorError = document.getElementById('doctor-error');
              var doctorChecks = document.getElementById('doctor-checks');
              var doctorSummary = document.getElementById('doctor-summary');
              var reconnectButton = document.getElementById('reconnect-button');
              var reconnectStatus = document.getElementById('reconnect-status');
              var authToken = '';
              var commandButtons = [];
              var routineButtons = [];
              var busy = false;
              var bridgeHalted = false;
              var resumeArmed = false;
              var routinePending = false;
              var lastHealthRunning = false;
              var watchdogMs = 0;
              var keepaliveMs = 0;
              var keepaliveTimer = null;
              var keepaliveDelay = 0;
              var healthPollTimer = null;

              function showTokenPrompt() {
                var wasHidden = authSection.hidden;
                authSection.hidden = false;
                if (wasHidden) {
                  tokenInput.focus();
                }
              }

              function showAuthError(message) {
                authError.hidden = false;
                authError.textContent = message;
              }

              async function apiFetch(url, options) {
                options = options || {};
                var headers = {};
                if (options.headers) {
                  for (var name in options.headers) {
                    if (Object.prototype.hasOwnProperty.call(options.headers, name)) {
                      headers[name] = options.headers[name];
                    }
                  }
                }
                if (authToken) {
                  headers['X-Auth-Token'] = authToken;
                }
                var init = {
                  method: options.method || 'GET',
                  headers: headers,
                  cache: 'no-store'
                };
                if (options.body !== undefined) {
                  init.body = options.body;
                }
                var response = await fetch(url, init);
                if (response.status === 401) {
                  showTokenPrompt();
                }
                return response;
              }

              function updateControls() {
                var disabled = busy || bridgeHalted;
                hexInput.disabled = disabled;
                hexSend.disabled = disabled;
                for (var i = 0; i < commandButtons.length; i++) {
                  commandButtons[i].disabled = disabled;
                }
                for (var j = 0; j < routineButtons.length; j++) {
                  routineButtons[j].disabled = disabled;
                }
              }

              function setBusy(value) {
                busy = value;
                updateControls();
              }

              function applyHaltedState(halted) {
                if (halted !== bridgeHalted) {
                  bridgeHalted = halted;
                  resumeArmed = false;
                  resumeButton.textContent = 'Resume';
                }
                haltBanner.hidden = !bridgeHalted;
                resumeButton.hidden = !bridgeHalted;
                updateControls();
              }

              function addLog(command, sent, reply) {
                var item = document.createElement('li');
                item.textContent = new Date().toLocaleTimeString()
                  + ' | ' + command + ' | sent: ' + sent + ' | reply: ' + reply;
                logEl.appendChild(item);
              }

              function stopKeepalive() {
                if (keepaliveTimer !== null) {
                  clearInterval(keepaliveTimer);
                  keepaliveTimer = null;
                }
                keepaliveDelay = 0;
              }

              function updateKeepalive() {
                var active = keepaliveMs > 0 && (routinePending || lastHealthRunning);
                if (!active) {
                  stopKeepalive();
                } else {
                  var delay = keepaliveMs;
                  if (keepaliveTimer === null || keepaliveDelay !== delay) {
                    stopKeepalive();
                    keepaliveDelay = delay;
                    keepaliveTimer = setInterval(function () {
                      refreshHealth();
                    }, delay);
                  }
                }
                if (watchdogMs > 0) {
                  if (healthPollTimer !== null) {
                    clearInterval(healthPollTimer);
                    healthPollTimer = null;
                  }
                } else if (healthPollTimer === null) {
                  healthPollTimer = setInterval(function () {
                    refreshHealth();
                  }, 1000);
                }
              }

              async function refreshHealth() {
                try {
                  var response = await apiFetch('/api/health');
                  if (!response.ok) {
                    throw new Error('HTTP ' + response.status);
                  }
                  var health = await response.json();
                  var halted = health.halted === true;
                  applyHaltedState(halted);
                  watchdogMs = typeof health.watchdogMs === 'number' ? health.watchdogMs : 0;
                  keepaliveMs = typeof health.keepaliveMs === 'number' && health.keepaliveMs > 0
                    ? health.keepaliveMs : 0;
                  lastHealthRunning = health.running !== null && health.running !== undefined;
                  updateKeepalive();
                  var running = health.running ? ' | Running: ' + health.running : '';
                  statusEl.textContent = 'Mode: ' + health.mode + ' | Frames sent: ' + health.main
                    + (halted ? ' | HALTED' : '') + running;
                  return true;
                } catch (err) {
                  statusEl.textContent = 'Health error: ' + err.message;
                  lastHealthRunning = false;
                  updateKeepalive();
                  return false;
                }
              }

              async function refreshDoctor() {
                doctorError.hidden = true;
                doctorError.textContent = '';
                try {
                  var response = await apiFetch('/api/doctor');
                  if (!response.ok) {
                    doctorChecks.textContent = '';
                    doctorSummary.hidden = true;
                    doctorError.hidden = false;
                    doctorError.textContent = 'HTTP ' + response.status;
                    return;
                  }
                  var data = await response.json();
                  var checks = Array.isArray(data.checks) ? data.checks : [];
                  doctorChecks.textContent = '';
                  for (var i = 0; i < checks.length; i++) {
                    var entry = checks[i] || {};
                    var status = String(entry.status || '');
                    var item = document.createElement('li');
                    item.className = status === 'FAIL' ? 'doctor-fail' : (status === 'WARN' ? 'doctor-warn' : 'doctor-ok');
                    item.textContent = status + ' ' + String(entry.detail || '');
                    doctorChecks.appendChild(item);
                  }
                  doctorSummary.textContent = 'Doctor: ' + data.ok + ' ok, ' + data.warn + ' warn, ' + data.fail + ' fail';
                  doctorSummary.hidden = false;
                } catch (err) {
                  doctorChecks.textContent = '';
                  doctorSummary.hidden = true;
                  doctorError.hidden = false;
                  doctorError.textContent = 'Doctor error: ' + err.message;
                }
              }

              async function reconnectLink() {
                if (reconnectButton.disabled) {
                  return;
                }
                reconnectButton.disabled = true;
                reconnectStatus.hidden = false;
                reconnectStatus.textContent = 'Reconnecting...';
                try {
                  var response = await apiFetch('/api/reconnect', { method: 'POST' });
                  var text = await response.text();
                  var data = null;
                  try {
                    data = JSON.parse(text);
                  } catch (parseError) {
                    data = null;
                  }
                  if (response.ok && data && data.connected === true) {
                    reconnectStatus.textContent = 'Reconnect: connected';
                  } else {
                    var errorMessage = data && data.error ? data.error : 'request failed';
                    reconnectStatus.textContent = 'Reconnect failed: HTTP ' + response.status + ' ' + errorMessage;
                  }
                  await refreshHealth();
                } catch (err) {
                  reconnectStatus.textContent = 'Reconnect failed: ' + err.message;
                } finally {
                  reconnectButton.disabled = false;
                }
              }

              function commandLogLine(entry) {
                entry = entry || {};
                var line = String(entry.timestamp || '') + ' | '
                  + (entry.command ? entry.command : 'raw hex') + ' | '
                  + String(entry.bytes || '') + ' | ';
                if (entry.reply) {
                  return line + 'reply ' + entry.reply;
                }
                if (entry.error) {
                  return line + 'error: ' + entry.error;
                }
                return line + 'no outcome';
              }

              async function refreshCommandLog() {
                try {
                  var response = await apiFetch('/api/log?limit=50');
                  if (response.status === 404) {
                    commandLogEl.textContent = '';
                    commandLogEl.hidden = true;
                    commandLogNote.textContent = 'Command log is off.';
                    return;
                  }
                  if (!response.ok) {
                    throw new Error('HTTP ' + response.status);
                  }
                  var entries = await response.json();
                  if (!Array.isArray(entries)) {
                    throw new Error('log is not a list');
                  }
                  commandLogEl.textContent = '';
                  commandLogEl.hidden = false;
                  for (var i = 0; i < entries.length; i++) {
                    var item = document.createElement('li');
                    item.textContent = commandLogLine(entries[i]);
                    commandLogEl.appendChild(item);
                  }
                  commandLogNote.textContent = entries.length === 0
                    ? 'No commands logged yet.'
                    : 'Last ' + entries.length + ' entries from the command log.';
                } catch (err) {
                  commandLogNote.textContent = 'Command log error: ' + err.message;
                }
              }

              function replyText(data) {
                if (data.status === 'ok' || data.status === 'err') {
                  return data.status + (data.reply ? ' ' + data.reply : '');
                }
                if (data.status === 'timeout') {
                  return 'timeout';
                }
                return data.status || 'unknown';
              }

              async function sendFrame(payload, commandLabel) {
                if (busy || bridgeHalted) {
                  return;
                }
                setBusy(true);
                try {
                  var response = await apiFetch('/api/send', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify(payload)
                  });
                  var text = await response.text();
                  var data = null;
                  try {
                    data = JSON.parse(text);
                  } catch (parseError) {
                    data = null;
                  }
                  if (!response.ok) {
                    var errorMessage = data && data.error ? data.error : 'HTTP ' + response.status;
                    addLog(commandLabel, '-', 'error: ' + errorMessage);
                  } else if (data && typeof data === 'object') {
                    addLog(commandLabel, data.sent || '-', replyText(data));
                  } else {
                    addLog(commandLabel, '-', 'error: bad response');
                  }
                } catch (err) {
                  addLog(commandLabel, '-', 'error: ' + err.message);
                } finally {
                  await refreshHealth();
                  await refreshCommandLog();
                  setBusy(false);
                }
              }

              function makeCommandButton(command) {
                var button = document.createElement('button');
                button.type = 'button';
                button.className = 'command-button';
                button.disabled = busy || bridgeHalted;
                var name = document.createElement('span');
                name.className = 'command-name';
                name.textContent = command.name;
                var frame = document.createElement('span');
                frame.className = 'command-frame';
                frame.textContent = command.frame;
                button.appendChild(name);
                button.appendChild(frame);
                button.addEventListener('click', function () {
                  sendFrame({ command: command.name }, command.name);
                });
                commandButtons.push(button);
                return button;
              }

              async function loadCommands() {
                commandsError.hidden = true;
                commandsError.textContent = '';
                commandsEl.textContent = '';
                commandButtons = [];
                try {
                  var response = await apiFetch('/api/commands');
                  if (!response.ok) {
                    throw new Error('HTTP ' + response.status);
                  }
                  var commands = await response.json();
                  if (!Array.isArray(commands)) {
                    throw new Error('commands is not a list');
                  }
                  for (var i = 0; i < commands.length; i++) {
                    commandsEl.appendChild(makeCommandButton(commands[i]));
                  }
                } catch (err) {
                  commandsError.hidden = false;
                  commandsError.textContent = 'Cannot load commands: ' + err.message;
                }
              }

              function addRoutineLog(routineName, resultText) {
                var item = document.createElement('li');
                item.textContent = new Date().toLocaleTimeString()
                  + ' | routine ' + routineName + ' | ' + resultText;
                logEl.appendChild(item);
              }

              function routineResultText(data) {
                return 'frames: ' + data.frames + ' | sent: ' + data.sent
                  + ' | failed: ' + data.failed + ' | status: ' + data.status
                  + (data.stopped ? ' | stopped: true' : '');
              }

              async function sendRoutine(routineName) {
                if (busy || bridgeHalted) {
                  return;
                }
                setBusy(true);
                routinePending = true;
                updateKeepalive();
                try {
                  var response = await apiFetch('/api/run', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ name: routineName })
                  });
                  var text = await response.text();
                  var data = null;
                  try {
                    data = JSON.parse(text);
                  } catch (parseError) {
                    data = null;
                  }
                  if (!response.ok) {
                    var errorMessage = data && data.error ? data.error : 'HTTP ' + response.status;
                    addRoutineLog(routineName, 'error: ' + errorMessage);
                  } else if (data && typeof data === 'object') {
                    addRoutineLog(routineName, routineResultText(data));
                  } else {
                    addRoutineLog(routineName, 'error: bad response');
                  }
                } catch (err) {
                  addRoutineLog(routineName, 'error: ' + err.message);
                } finally {
                  routinePending = false;
                  await refreshHealth();
                  await refreshCommandLog();
                  setBusy(false);
                  updateKeepalive();
                }
              }

              function makeRoutineButton(routineName) {
                var button = document.createElement('button');
                button.type = 'button';
                button.className = 'command-button';
                button.disabled = busy || bridgeHalted;
                var name = document.createElement('span');
                name.className = 'command-name';
                name.textContent = routineName;
                var note = document.createElement('span');
                note.className = 'command-frame';
                note.textContent = 'run routine';
                button.appendChild(name);
                button.appendChild(note);
                button.addEventListener('click', function () {
                  sendRoutine(routineName);
                });
                routineButtons.push(button);
                return button;
              }

              async function loadRoutines() {
                routinesError.hidden = true;
                routinesError.textContent = '';
                routinesEl.textContent = '';
                routineButtons = [];
                try {
                  var response = await apiFetch('/api/scripts');
                  if (!response.ok) {
                    throw new Error('HTTP ' + response.status);
                  }
                  var routines = await response.json();
                  if (!Array.isArray(routines)) {
                    throw new Error('routines is not a list');
                  }
                  for (var i = 0; i < routines.length; i++) {
                    routinesEl.appendChild(makeRoutineButton(routines[i]));
                  }
                } catch (err) {
                  routinesError.hidden = false;
                  routinesError.textContent = 'Cannot load routines: ' + err.message;
                }
              }

              async function applyToken() {
                var candidate = tokenInput.value;
                if (candidate === '') {
                  showAuthError('Enter a token.');
                  tokenInput.focus();
                  return;
                }
                authToken = candidate;
                tokenInput.value = '';
                authError.hidden = true;
                authError.textContent = '';
                var ok = await refreshHealth();
                if (!ok) {
                  showAuthError('Token was not accepted.');
                  tokenInput.focus();
                  return;
                }
                authSection.hidden = true;
                await loadCommands();
                await loadRoutines();
                await refreshCommandLog();
                await refreshDoctor();
              }

              async function emergencyStop() {
                try {
                  var response = await apiFetch('/api/halt', { method: 'POST' });
                  if (!response.ok) {
                    throw new Error('HTTP ' + response.status);
                  }
                  await refreshHealth();
                } catch (err) {
                  statusEl.textContent = 'Halt error: ' + err.message;
                }
              }

              async function resumeBridge() {
                if (!bridgeHalted) {
                  return;
                }
                if (!resumeArmed) {
                  resumeArmed = true;
                  resumeButton.textContent = 'Tap again to confirm Resume';
                  return;
                }
                resumeArmed = false;
                resumeButton.textContent = 'Resume';
                try {
                  var response = await apiFetch('/api/resume', { method: 'POST' });
                  if (!response.ok) {
                    throw new Error('HTTP ' + response.status);
                  }
                  await refreshHealth();
                } catch (err) {
                  statusEl.textContent = 'Resume error: ' + err.message;
                }
              }

              stopButton.addEventListener('click', function () {
                emergencyStop();
              });
              resumeButton.addEventListener('click', function () {
                resumeBridge();
              });
              tokenSubmit.addEventListener('click', function () {
                applyToken();
              });
              tokenInput.addEventListener('keydown', function (event) {
                if (event.key === 'Enter') {
                  event.preventDefault();
                  applyToken();
                }
              });
              hexSend.addEventListener('click', function () {
                sendFrame({ hex: hexInput.value.trim() }, 'raw hex');
              });
              hexInput.addEventListener('keydown', function (event) {
                if (event.key === 'Enter' && !busy && !bridgeHalted) {
                  event.preventDefault();
                  sendFrame({ hex: hexInput.value.trim() }, 'raw hex');
                }
              });
              clearButton.addEventListener('click', function () {
                logEl.textContent = '';
              });
              doctorButton.addEventListener('click', function () {
                refreshDoctor();
              });
              reconnectButton.addEventListener('click', function () {
                reconnectLink();
              });

              healthPollTimer = setInterval(function () {
                refreshHealth();
              }, 1000);
              refreshHealth();
              loadCommands();
              loadRoutines();
              refreshCommandLog();
            })();
            </script>
            </body>
            </html>
            """;

    private final HttpServer server;
    private final InetAddress bindAddress;
    private final RobotSession session;
    private final String mode;
    private final long timeoutMillis;
    private final PrintStream log;
    private final PrintStream warning;
    private final CommandLog commandLog;
    private final Path scriptsDir;
    private final String devicePath;
    private final String token;
    private final ExecutorService executor;
    private final long watchdogMillis;
    private final long keepaliveMillis;
    private final Object stateLock = new Object();
    private final Object linkLock = new Object();
    private final CountDownLatch stopped = new CountDownLatch(1);
    private volatile long framesSent;
    private boolean started;
    private boolean stopRequested;
    private boolean halted;
    private String runningRoutine;
    private ScriptRunner.StopFlag activeStop;
    private long lastApiActivityNanos;
    private boolean watchdogArmed;
    private boolean watchdogTriggered;
    private Thread watchdogThread;

    /**
     * Creates a bridge on 127.0.0.1. Port 0 lets the operating system pick a
     * free port. On failure, the supplied link is closed.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log) throws IOException {
        this(link, mode, port, log, defaultScriptsDir(), null);
    }

    /** Creates a bridge on 127.0.0.1 with an optional command log. */
    public HttpBridge(Link link, String mode, int port, PrintStream log, CommandLog commandLog) throws IOException {
        this(link, mode, port, log, defaultScriptsDir(), commandLog);
    }

    /**
     * Creates a bridge on 127.0.0.1 with an explicit routines directory.
     * Relative paths are resolved against the current working directory.
     * On failure, the supplied link is closed.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, Path scriptsDir) throws IOException {
        this(link, mode, port, log, scriptsDir, null);
    }

    /**
     * Creates a bridge on 127.0.0.1 with an explicit routines directory and an
     * optional command log. A null command log turns logging off. Relative
     * paths are resolved against the current working directory. On failure,
     * the supplied link is closed.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, Path scriptsDir,
                      CommandLog commandLog) throws IOException {
        this(link, mode, port, log, scriptsDir, commandLog, null, log);
    }

    /**
     * Creates a bridge on 127.0.0.1 with an optional command log and an
     * optional shared-secret token. A null or empty token turns authentication
     * off and the startup warning goes to the log stream.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, CommandLog commandLog,
                      String token) throws IOException {
        this(link, mode, port, log, defaultScriptsDir(), commandLog, token, log);
    }

    /**
     * Creates a bridge on 127.0.0.1 with an optional command log, an optional
     * shared-secret token and a separate stream for the startup warning.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, CommandLog commandLog,
                      String token, PrintStream warning) throws IOException {
        this(link, mode, port, log, defaultScriptsDir(), commandLog, token, warning);
    }

    /**
     * Creates a bridge bound to the given resolved address with an optional
     * command log, an optional shared-secret token and a separate stream for
     * the startup warnings. A non-loopback address without a token is refused
     * before any socket is bound and the supplied link is closed.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, CommandLog commandLog,
                      String token, PrintStream warning, InetAddress bindAddress) throws IOException {
        this(link, mode, port, log, defaultScriptsDir(), commandLog, token, warning, bindAddress);
    }

    /**
     * Creates a bridge bound to the given resolved address with an optional
     * command log, an optional shared-secret token, a separate stream for the
     * startup warnings and the configured reply deadline reported by
     * {@code GET /api/health}. A non-loopback address without a token is
     * refused before any socket is bound and the supplied link is closed.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, CommandLog commandLog,
                      String token, PrintStream warning, InetAddress bindAddress,
                      long timeoutMillis) throws IOException {
        this(link, mode, port, log, defaultScriptsDir(), commandLog, token, warning, bindAddress,
                timeoutMillis, null);
    }

    /**
     * Creates a bridge bound to the given resolved address with an optional
     * command log, an optional shared-secret token, a separate stream for the
     * startup warnings, the configured reply deadline reported by
     * {@code GET /api/health}, and the serial device path the server was
     * started with. The device path is used only by {@code GET /api/doctor};
     * null means no explicit serial device was given.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, CommandLog commandLog,
                      String token, PrintStream warning, InetAddress bindAddress,
                      long timeoutMillis, String devicePath) throws IOException {
        this(link, mode, port, log, defaultScriptsDir(), commandLog, token, warning, bindAddress,
                timeoutMillis, devicePath);
    }

    /**
     * Creates a bridge bound to the given resolved address with an optional
     * command log, an optional shared-secret token, a separate stream for the
     * startup warnings, the configured reply deadline, the serial device path
     * and the opt-in idle watchdog in milliseconds.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, CommandLog commandLog,
                      String token, PrintStream warning, InetAddress bindAddress,
                      long timeoutMillis, String devicePath, long watchdogMillis) throws IOException {
        this(link, mode, port, log, defaultScriptsDir(), commandLog, token, warning, bindAddress,
                timeoutMillis, devicePath, watchdogMillis);
    }

    /**
     * Creates a bridge on 127.0.0.1 with an explicit routines directory, an
     * optional command log, an optional shared-secret token and a stream for
     * the startup warning. A null command log turns logging off. A null or
     * empty token turns authentication off. Relative paths are resolved against
     * the current working directory. On failure, the supplied link is closed.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, Path scriptsDir,
                      CommandLog commandLog, String token, PrintStream warning) throws IOException {
        this(link, mode, port, log, scriptsDir, commandLog, token, warning, loopbackBindAddress());
    }

    /**
     * Creates a bridge bound to the given resolved address with an explicit
     * routines directory, an optional command log, an optional shared-secret
     * token and a stream for startup warnings. A non-loopback address without
     * a token is refused before any socket is bound and the supplied link is
     * closed. Relative paths are resolved against the current working
     * directory. On failure, the supplied link is closed.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, Path scriptsDir,
                      CommandLog commandLog, String token, PrintStream warning,
                      InetAddress bindAddress) throws IOException {
        this(link, mode, port, log, scriptsDir, commandLog, token, warning, bindAddress,
                StreamLink.DEFAULT_TIMEOUT_MILLIS);
    }

    /**
     * Creates a bridge bound to the given resolved address with an explicit
     * routines directory, an optional command log, an optional shared-secret
     * token, a stream for startup warnings and the configured reply deadline
     * reported by {@code GET /api/health}. A non-loopback address without a
     * token is refused before any socket is bound and the supplied link is
     * closed. Relative paths are resolved against the current working
     * directory. On failure, the supplied link is closed.
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, Path scriptsDir,
                      CommandLog commandLog, String token, PrintStream warning,
                      InetAddress bindAddress, long timeoutMillis) throws IOException {
        this(link, mode, port, log, scriptsDir, commandLog, token, warning, bindAddress,
                timeoutMillis, null);
    }

    /**
     * Creates a bridge bound to the given resolved address with an explicit
     * routines directory, an optional command log, an optional shared-secret
     * token, a stream for startup warnings, the configured reply deadline
     * reported by {@code GET /api/health}, and the serial device path the
     * server was started with for {@code GET /api/doctor}. The idle watchdog
     * is off (0 ms).
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, Path scriptsDir,
                      CommandLog commandLog, String token, PrintStream warning,
                      InetAddress bindAddress, long timeoutMillis, String devicePath) throws IOException {
        this(link, mode, port, log, scriptsDir, commandLog, token, warning, bindAddress,
                timeoutMillis, devicePath, 0L);
    }

    /**
     * Creates a bridge bound to the given resolved address with an explicit
     * routines directory, an optional command log, an optional shared-secret
     * token, a stream for startup warnings, the configured reply deadline,
     * the serial device path for {@code GET /api/doctor}, and the opt-in idle
     * watchdog in milliseconds (0 turns it off; 600000 is the maximum).
     */
    public HttpBridge(Link link, String mode, int port, PrintStream log, Path scriptsDir,
                      CommandLog commandLog, String token, PrintStream warning,
                      InetAddress bindAddress, long timeoutMillis, String devicePath,
                      long watchdogMillis) throws IOException {
        if (link == null) {
            throw new ProtocolException("link must not be null");
        }
        if (!MODE_SIMULATOR.equals(mode) && !MODE_SERIAL.equals(mode)) {
            throw new ProtocolException("mode must be simulator or serial");
        }
        if (port < 0 || port > 65535) {
            throw new ProtocolException("TCP port out of range (0-65535): " + port);
        }
        if (log == null) {
            throw new ProtocolException("log stream must not be null");
        }
        if (warning == null) {
            throw new ProtocolException("warning stream must not be null");
        }
        if (scriptsDir == null) {
            throw new ProtocolException("scripts directory must not be null");
        }
        if (bindAddress == null) {
            throw new ProtocolException("bind address must not be null");
        }
        if (timeoutMillis < 1L || timeoutMillis > 60000L) {
            link.close();
            throw new ProtocolException("timeout must be between 1 and 60000 ms: " + timeoutMillis);
        }
        if (watchdogMillis < 0L || watchdogMillis > 600000L) {
            link.close();
            throw new ProtocolException("watchdog must be between 0 and 600000 ms: " + watchdogMillis);
        }
        String normalizedToken = token == null || token.isEmpty() ? null : token;
        String refusal = startRefusal(bindAddress, normalizedToken != null);
        if (refusal != null) {
            link.close();
            throw new ProtocolException(refusal);
        }
        HttpServer created;
        try {
            created = HttpServer.create(new InetSocketAddress(bindAddress, port), 0);
        } catch (IOException | RuntimeException e) {
            link.close();
            throw e;
        }
        this.server = created;
        this.bindAddress = bindAddress;
        this.session = new RobotSession(link, commandLog);
        this.mode = mode;
        this.timeoutMillis = timeoutMillis;
        this.watchdogMillis = watchdogMillis;
        this.keepaliveMillis = keepaliveMillis(watchdogMillis);
        this.lastApiActivityNanos = System.nanoTime();
        this.log = log;
        this.warning = warning;
        this.commandLog = commandLog;
        this.scriptsDir = scriptsDir.toAbsolutePath().normalize();
        this.devicePath = devicePath == null || devicePath.isEmpty() ? null : devicePath;
        this.token = normalizedToken;
        this.executor = Executors.newCachedThreadPool(runnable -> {
            Thread thread = new Thread(runnable, "idroid-http-bridge");
            thread.setDaemon(true);
            return thread;
        });
        this.server.createContext("/", this::handle);
        this.server.setExecutor(this.executor);
    }

    /** Creates a bridge backed by the offline simulator. */
    public static HttpBridge simulator(int port, PrintStream log) throws IOException {
        return new HttpBridge(new SimulatedLink(), MODE_SIMULATOR, port, log);
    }

    /** Creates a bridge backed by a serial device path. */
    public static HttpBridge serial(String devicePath, int port, PrintStream log) throws IOException {
        StreamLink serialLink = StreamLink.openSerial(devicePath);
        try {
            return new HttpBridge(serialLink, MODE_SERIAL, port, log, null, null, log,
                    loopbackBindAddress(), StreamLink.DEFAULT_TIMEOUT_MILLIS, devicePath);
        } catch (IOException | RuntimeException e) {
            serialLink.close();
            throw e;
        }
    }

    private static Path defaultScriptsDir() {
        Path cwd = Path.of("").toAbsolutePath().normalize();
        Path candidate = cwd.resolve("scripts").normalize();
        if (Files.isDirectory(candidate)) {
            return candidate;
        }
        candidate = cwd.resolve("..").resolve("scripts").normalize();
        if (Files.isDirectory(candidate)) {
            return candidate;
        }
        candidate = cwd.resolve("..").resolve("..").resolve("scripts").normalize();
        if (Files.isDirectory(candidate)) {
            return candidate;
        }
        return cwd.resolve("scripts").normalize();
    }

    private static InetAddress loopbackBindAddress() {
        try {
            return InetAddress.getByName(LOOPBACK_ADDRESS);
        } catch (UnknownHostException e) {
            throw new IllegalStateException("cannot resolve loopback address " + LOOPBACK_ADDRESS, e);
        }
    }

    /**
     * Returns null when the bridge may bind to the resolved address, or one
     * stderr error line when a non-loopback address has no token. This is the
     * single fail-closed start decision and does not touch any socket.
     */
    static String startRefusal(InetAddress address, boolean hasToken) {
        if (address == null) {
            return "Error: --host address must not be null.";
        }
        if (address.isLoopbackAddress() || hasToken) {
            return null;
        }
        return "Error: --host " + address.getHostAddress()
                + " is not a loopback address and needs a token; use --token or IDROID_TOKEN, or bind 127.0.0.1.";
    }

    /** Returns the one startup warning line for a non-loopback bind address. */
    static String bindWarning(InetAddress address) {
        return "Warning: non-loopback bind at " + address.getHostAddress()
                + ": the token travels unencrypted on the local network, and the bridge is still not a security boundary.";
    }

    /** Formats the base URL for a resolved bind address and port. */
    static String formatBaseUrl(InetAddress address, int port) {
        String host = address.getHostAddress();
        if (host.indexOf(':') >= 0) {
            host = "[" + host + "]";
        }
        return "http://" + host + ":" + port;
    }

    /**
     * Returns whether a request may reach the bridge: loopback bind accepts
     * only loopback clients; a specific non-loopback bind accepts requests
     * whose local address is that bound interface; a wildcard bind accepts
     * requests on any interface. This does not touch any socket.
     */
    static boolean clientAllowed(InetAddress boundAddress, InetAddress localAddress, InetAddress remoteAddress) {
        if (boundAddress == null || remoteAddress == null) {
            return false;
        }
        if (boundAddress.isLoopbackAddress()) {
            return remoteAddress.isLoopbackAddress();
        }
        if (boundAddress.isAnyLocalAddress()) {
            return true;
        }
        return localAddress != null && localAddress.equals(boundAddress);
    }

    /** Returns the bound TCP port, including an ephemeral port chosen for port 0. */
    public int port() {
        return server.getAddress().getPort();
    }

    /** Returns the base URL, for example http://127.0.0.1:8080. */
    public String baseUrl() {
        return formatBaseUrl(bindAddress, port());
    }

    /** Starts serving and prints the listening address once. */
    public synchronized void start() {
        if (stopRequested) {
            throw new IllegalStateException("bridge is stopped");
        }
        if (started) {
            return;
        }
        started = true;
        if (token == null) {
            warning.println("Warning: no --token or IDROID_TOKEN set; the bridge has no authentication.");
            warning.flush();
        }
        if (!bindAddress.isLoopbackAddress()) {
            warning.println(bindWarning(bindAddress));
            warning.flush();
        }
        server.start();
        log.println("Listening on " + baseUrl());
        log.flush();
    }

    /** Stops the server, closes the link and releases any waiter. Safe to repeat. */
    public void stop() {
        boolean signal = false;
        synchronized (this) {
            if (!stopRequested) {
                stopRequested = true;
                signal = true;
                if (started) {
                    server.stop(0);
                }
                session.closeLink();
            }
        }
        if (signal) {
            executor.shutdownNow();
            stopped.countDown();
        }
    }

    /** Waits until {@link #stop()} is called. */
    public void await() throws InterruptedException {
        stopped.await();
    }

    private void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        Response response;
        try {
            response = route(exchange, method, path);
        } catch (ProtocolException e) {
            response = new Response(500, errorJson(e.getMessage()));
        } catch (RuntimeException e) {
            response = new Response(500, errorJson("internal error: " + e.getMessage()));
        } catch (IOException e) {
            response = new Response(500, errorJson("I/O error: " + e.getMessage()));
        }
        try {
            log.println(method + " " + path + " -> " + response.status);
            log.flush();
            respond(exchange, response);
        } finally {
            exchange.close();
        }
    }

    private Response route(HttpExchange exchange, String method, String path) throws IOException {
        InetAddress remote = exchange.getRemoteAddress().getAddress();
        InetAddress local = exchange.getLocalAddress().getAddress();
        if (!clientAllowed(bindAddress, local, remote)) {
            String message = bindAddress.isLoopbackAddress()
                    ? "requests must come from the loopback interface"
                    : "requests must arrive on the bound interface";
            return new Response(403, errorJson(message));
        }
        if ("/".equals(path)) {
            if (!"GET".equals(method)) {
                return new Response(400, errorJson("wrong method for /: " + method + "; expected GET"));
            }
            return new Response(200, HTML_CONTENT_TYPE, pageHtml());
        }
        if (path.startsWith("/api/")) {
            if (token != null && !authorized(exchange)) {
                return new Response(401, JSON_CONTENT_TYPE, errorJson("unauthorized"));
            }
            noteApiActivity();
        }
        if ("/api/halt".equals(path)) {
            if (!"POST".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/halt: " + method + "; expected POST"));
            }
            return handleHalt();
        }
        if ("/api/resume".equals(path)) {
            if (!"POST".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/resume: " + method + "; expected POST"));
            }
            return handleResume();
        }
        if ("/api/reconnect".equals(path)) {
            if (!"POST".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/reconnect: " + method + "; expected POST"));
            }
            return handleReconnect();
        }
        if ("/api/health".equals(path)) {
            if (!"GET".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/health: " + method + "; expected GET"));
            }
            return new Response(200, healthJson());
        }
        if ("/api/doctor".equals(path)) {
            if (!"GET".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/doctor: " + method + "; expected GET"));
            }
            return handleDoctor();
        }
        if ("/api/commands".equals(path)) {
            if (!"GET".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/commands: " + method + "; expected GET"));
            }
            return new Response(200, commandsJson());
        }
        if ("/api/scripts".equals(path)) {
            if (!"GET".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/scripts: " + method + "; expected GET"));
            }
            return new Response(200, scriptsJson());
        }
        if ("/api/log".equals(path)) {
            if (!"GET".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/log: " + method + "; expected GET"));
            }
            return handleLog(exchange);
        }
        if ("/api/send".equals(path)) {
            if (!"POST".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/send: " + method + "; expected POST"));
            }
            return handleSend(exchange);
        }
        if ("/api/run".equals(path)) {
            if (!"POST".equals(method)) {
                return new Response(400, errorJson("wrong method for /api/run: " + method + "; expected POST"));
            }
            return handleRun(exchange);
        }
        return new Response(404, errorJson("not found: " + path));
    }

    private boolean authorized(HttpExchange exchange) {
        String provided = exchange.getRequestHeaders().getFirst("X-Auth-Token");
        return provided != null && tokensEqual(token, provided);
    }

    private void noteApiActivity() {
        synchronized (stateLock) {
            lastApiActivityNanos = System.nanoTime();
        }
    }

    private void watchRun(ScriptRunner.StopFlag stopFlag) {
        long limitNanos = watchdogMillis * 1_000_000L;
        try {
            while (!stopFlag.isStopRequested()) {
                long remainingNanos;
                synchronized (stateLock) {
                    if (activeStop != stopFlag || watchdogThread != Thread.currentThread()) {
                        return;
                    }
                    long elapsed = System.nanoTime() - lastApiActivityNanos;
                    remainingNanos = limitNanos - elapsed;
                    if (remainingNanos <= 0L) {
                        watchdogTriggered = true;
                        watchdogArmed = false;
                        activeStop.requestStop();
                        return;
                    }
                }
                long sleepMillis = Math.min(20L,
                        Math.max(1L, (remainingNanos + 999_999L) / 1_000_000L));
                Thread.sleep(sleepMillis);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Returns the page keepalive interval for a watchdog value: 0 when the
     * guard is off, otherwise one third of the guard with a 50 ms minimum.
     */
    static long keepaliveMillis(long watchdogMillis) {
        if (watchdogMillis <= 0L) {
            return 0L;
        }
        return Math.max(50L, watchdogMillis / 3L);
    }

    /** Compares two tokens as bytes in constant time without an early exit. */
    static boolean tokensEqual(String expected, String provided) {
        if (expected == null || provided == null) {
            return false;
        }
        byte[] leftBytes = expected.getBytes(StandardCharsets.UTF_8);
        byte[] rightBytes = provided.getBytes(StandardCharsets.UTF_8);
        int max = Math.max(leftBytes.length, rightBytes.length);
        int diff = leftBytes.length ^ rightBytes.length;
        for (int i = 0; i < max; i++) {
            int left = i < leftBytes.length ? leftBytes[i] & 0xFF : 0;
            int right = i < rightBytes.length ? rightBytes[i] & 0xFF : 0;
            diff |= left ^ right;
        }
        return diff == 0;
    }

    private Response handleHalt() {
        synchronized (stateLock) {
            halted = true;
            if (activeStop != null) {
                activeStop.requestStop();
            }
        }
        return new Response(200, "{\"status\":\"halted\"}");
    }

    private Response handleResume() {
        synchronized (stateLock) {
            halted = false;
        }
        return new Response(200, "{\"status\":\"ok\"}");
    }

    private Response handleReconnect() {
        synchronized (linkLock) {
            if (isHalted()) {
                return haltedConflict();
            }
            Link replacement;
            try {
                session.closeLink();
                replacement = openReconnectLink();
            } catch (IOException | RuntimeException e) {
                String message = e.getMessage();
                if (message == null || message.isEmpty()) {
                    message = e.getClass().getSimpleName();
                }
                return new Response(502, "{\"connected\":false,\"error\":" + quote(message) + "}");
            }
            session.swapLink(replacement);
            return new Response(200, "{\"connected\":true}");
        }
    }

    private Link openReconnectLink() throws IOException {
        if (MODE_SERIAL.equals(mode)) {
            if (devicePath == null) {
                throw new ProtocolException("no serial device path configured");
            }
            return StreamLink.openSerial(devicePath, timeoutMillis);
        }
        return new SimulatedLink();
    }

    private boolean isHalted() {
        synchronized (stateLock) {
            return halted;
        }
    }

    private static Response haltedConflict() {
        return new Response(409, errorJson("halted"));
    }

    private static Response routineRunningConflict(String runningName) {
        String message = "routine already running";
        if (runningName != null && !runningName.isEmpty()) {
            message += ": " + runningName;
        }
        return new Response(409, errorJson(message));
    }

    private Response handleSend(HttpExchange exchange) throws IOException {
        if (isHalted()) {
            return haltedConflict();
        }
        String body;
        try (InputStream in = exchange.getRequestBody()) {
            body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        Map<String, String> fields;
        try {
            fields = parseJsonObject(body);
        } catch (ProtocolException e) {
            return new Response(400, errorJson("bad JSON: " + e.getMessage()));
        }
        for (String key : fields.keySet()) {
            if (!"command".equals(key) && !"hex".equals(key)) {
                return new Response(400, errorJson("unknown field: " + key));
            }
        }
        String command = fields.get("command");
        String hex = fields.get("hex");
        if ((command == null) == (hex == null)) {
            return new Response(400, errorJson("body must contain exactly one of command or hex"));
        }
        InternalWrite1 frame;
        try {
            if (command != null) {
                frame = CommandCatalog.requireByName(command).frame();
            } else {
                frame = InternalWrite1.decode(Hex.parse(hex));
            }
        } catch (ProtocolException e) {
            return new Response(400, errorJson(e.getMessage()));
        }
        String sentHex = Hex.format(frame.encode());
        synchronized (linkLock) {
            if (isHalted()) {
                return haltedConflict();
            }
            framesSent++;
            try {
                InternalWriteReply reply = session.write(frame, command);
                String replyCode = String.valueOf(reply.ok()
                        ? InternalWriteReply.CHUNK_TYPE_OK : InternalWriteReply.CHUNK_TYPE_ERR);
                String status = reply.ok() ? "ok" : "err";
                return new Response(200, "{\"sent\":" + quote(sentHex)
                        + ",\"reply\":" + quote(replyCode)
                        + ",\"status\":" + quote(status) + "}");
            } catch (LinkTimeoutException e) {
                return new Response(200, "{\"sent\":" + quote(sentHex)
                        + ",\"reply\":\"\",\"status\":\"timeout\"}");
            } catch (ProtocolException e) {
                return new Response(500, errorJson(e.getMessage()));
            }
        }
    }

    private Response handleRun(HttpExchange exchange) throws IOException {
        synchronized (stateLock) {
            if (halted) {
                return haltedConflict();
            }
            if (runningRoutine != null || activeStop != null) {
                return routineRunningConflict(runningRoutine);
            }
        }
        String body;
        try (InputStream in = exchange.getRequestBody()) {
            body = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        Map<String, Object> fields;
        try {
            fields = parseJsonObjectWithValues(body);
        } catch (ProtocolException e) {
            return new Response(400, errorJson("bad JSON: " + e.getMessage()));
        }
        for (String key : fields.keySet()) {
            if (!"name".equals(key) && !"delayMs".equals(key)) {
                return new Response(400, errorJson("unknown field: " + key));
            }
        }
        Object nameValue = fields.get("name");
        if (!(nameValue instanceof String)) {
            return new Response(400, errorJson("name must be a string"));
        }
        String name = (String) nameValue;
        long delayMs = DEFAULT_ROUTINE_DELAY_MS;
        Object delayValue = fields.get("delayMs");
        if (delayValue != null) {
            if (!(delayValue instanceof Long)) {
                return new Response(400, errorJson("delayMs must be an integer number"));
            }
            delayMs = (Long) delayValue;
            if (delayMs < MIN_ROUTINE_DELAY_MS || delayMs > MAX_ROUTINE_DELAY_MS) {
                return new Response(400, errorJson("delayMs must be between "
                        + MIN_ROUTINE_DELAY_MS + " and " + MAX_ROUTINE_DELAY_MS));
            }
        }
        Path routine;
        try {
            routine = resolveRoutine(name);
        } catch (ProtocolException e) {
            return new Response(400, errorJson(e.getMessage()));
        }
        List<String> lines;
        try {
            lines = Files.readAllLines(routine, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return new Response(500, errorJson("cannot read routine " + name + ": " + e.getMessage()));
        }
        int frames = 0;
        for (String line : lines) {
            if (line == null) {
                continue;
            }
            String trimmed = line.trim();
            if (!trimmed.isEmpty() && !trimmed.startsWith("#")) {
                frames++;
            }
        }
        PrintStream sink = new PrintStream(OutputStream.nullOutputStream(), false, StandardCharsets.UTF_8);
        ScriptRunner.StopFlag stopFlag = new ScriptRunner.StopFlag();
        Thread guardThread = null;
        synchronized (stateLock) {
            if (halted) {
                return haltedConflict();
            }
            if (runningRoutine != null || activeStop != null) {
                return routineRunningConflict(runningRoutine);
            }
            runningRoutine = name;
            activeStop = stopFlag;
            watchdogTriggered = false;
            if (watchdogMillis > 0L) {
                guardThread = new Thread(() -> watchRun(stopFlag), "idroid-watchdog");
                guardThread.setDaemon(true);
                watchdogThread = guardThread;
                watchdogArmed = true;
            }
        }
        if (guardThread != null) {
            guardThread.start();
        }
        synchronized (linkLock) {
            try {
                synchronized (stateLock) {
                    if (halted) {
                        return haltedConflict();
                    }
                }
                ScriptRunner.Result result;
                try {
                    result = ScriptRunner.runLines(lines, session, false, sink, sink, delayMs, stopFlag);
                } catch (ProtocolException e) {
                    return new Response(500, errorJson(e.getMessage()));
                }
                framesSent += result.sent();
                long failed = result.err() + result.timedOut();
                if (result.stopped() && failed == 0) {
                    failed = 1;
                }
                String status = result.clean() ? "ok" : "failed";
                boolean stoppedByWatchdog;
                synchronized (stateLock) {
                    stoppedByWatchdog = watchdogTriggered && result.stopRequested();
                }
                String stoppedField = result.stopRequested() ? ",\"stopped\":true" : "";
                String reasonField = stoppedByWatchdog ? ",\"stopReason\":\"watchdog\"" : "";
                return new Response(200, "{\"name\":" + quote(name)
                        + ",\"frames\":" + frames
                        + ",\"sent\":" + result.sent()
                        + ",\"failed\":" + failed
                        + ",\"status\":" + quote(status) + stoppedField + reasonField + "}");
            } finally {
                if (guardThread != null) {
                    guardThread.interrupt();
                }
                synchronized (stateLock) {
                    if (activeStop == stopFlag) {
                        activeStop = null;
                        runningRoutine = null;
                    }
                    if (watchdogThread == guardThread) {
                        watchdogThread = null;
                    }
                    watchdogArmed = false;
                }
                if (guardThread != null) {
                    try {
                        guardThread.join(100L);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
    }

    private Path resolveRoutine(String name) throws ProtocolException {
        if (name == null || name.isEmpty()) {
            throw new ProtocolException("routine name must not be empty");
        }
        if (name.contains("..") || name.indexOf('/') >= 0 || name.indexOf('\\') >= 0) {
            throw new ProtocolException("invalid routine name: " + name);
        }
        Path candidate;
        try {
            candidate = scriptsDir.resolve(name).normalize();
        } catch (InvalidPathException e) {
            throw new ProtocolException("invalid routine name: " + name);
        }
        if (!candidate.startsWith(scriptsDir) || candidate.equals(scriptsDir)) {
            throw new ProtocolException("invalid routine name: " + name);
        }
        if (!Files.isRegularFile(candidate)) {
            throw new ProtocolException("unknown routine: " + name);
        }
        try {
            Path realDir = scriptsDir.toRealPath();
            Path realFile = candidate.toRealPath();
            if (!realFile.startsWith(realDir) || realFile.equals(realDir)) {
                throw new ProtocolException("invalid routine name: " + name);
            }
        } catch (IOException e) {
            throw new ProtocolException("unknown routine: " + name);
        }
        return candidate;
    }

    private Response handleLog(HttpExchange exchange) {
        if (commandLog == null) {
            return new Response(404, errorJson("command log is off"));
        }
        int limit = CommandLog.DEFAULT_LIMIT;
        boolean limitSeen = false;
        String query = exchange.getRequestURI().getRawQuery();
        if (query != null && !query.isEmpty()) {
            for (String part : query.split("&")) {
                if (part.isEmpty()) {
                    continue;
                }
                int equals = part.indexOf('=');
                String key = equals >= 0 ? part.substring(0, equals) : part;
                String value = equals >= 0 ? part.substring(equals + 1) : "";
                if (!"limit".equals(key)) {
                    continue;
                }
                if (limitSeen) {
                    return new Response(400, errorJson("limit given more than once"));
                }
                limitSeen = true;
                if (value.isEmpty()) {
                    return new Response(400, errorJson("limit must be a non-negative integer"));
                }
                try {
                    limit = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    return new Response(400, errorJson("limit must be a non-negative integer"));
                }
                if (limit < 0) {
                    return new Response(400, errorJson("limit must be a non-negative integer"));
                }
                if (limit > CommandLog.MAX_LIMIT) {
                    limit = CommandLog.MAX_LIMIT;
                }
            }
        }
        try {
            List<String> entries = commandLog.lastEntries(limit);
            return new Response(200, "[" + String.join(",", entries) + "]");
        } catch (IOException | RuntimeException e) {
            String message = e.getMessage();
            return new Response(500, errorJson("cannot read command log: "
                    + (message == null || message.isEmpty() ? e.getClass().getSimpleName() : message)));
        }
    }

    private String pageHtml() {
        List<String> entries = new ArrayList<>();
        String note;
        if (commandLog == null) {
            note = "Command log is off.";
        } else {
            try {
                entries = commandLog.lastEntries(CommandLog.DEFAULT_LIMIT);
                note = entries.isEmpty()
                        ? "No commands logged yet."
                        : "Last " + entries.size() + " entries from the command log.";
            } catch (IOException | RuntimeException e) {
                String message = e.getMessage();
                note = "Cannot read command log: "
                        + (message == null || message.isEmpty() ? e.getClass().getSimpleName() : message);
            }
        }
        StringBuilder items = new StringBuilder();
        for (String line : entries) {
            items.append("<li>").append(escapeHtml(formatLogLine(line))).append("</li>");
        }
        return PAGE_HTML
                .replace("__COMMAND_LOG_HIDDEN__", commandLog == null ? " hidden" : "")
                .replace("__COMMAND_LOG_NOTE__", escapeHtml(note))
                .replace("__COMMAND_LOG_ENTRIES__", items.toString());
    }

    private static String formatLogLine(String jsonLine) {
        try {
            Map<String, String> fields = parseJsonObject(jsonLine);
            StringBuilder sb = new StringBuilder();
            sb.append(fields.getOrDefault("timestamp", "")).append(" | ");
            String command = fields.get("command");
            sb.append(command == null || command.isEmpty() ? "raw hex" : command).append(" | ");
            sb.append(fields.getOrDefault("bytes", ""));
            String reply = fields.get("reply");
            String error = fields.get("error");
            if (reply != null) {
                sb.append(" | reply ").append(reply);
            } else if (error != null) {
                sb.append(" | error: ").append(error);
            }
            return sb.toString();
        } catch (ProtocolException e) {
            return jsonLine;
        }
    }

    private static String escapeHtml(String value) {
        if (value == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '&':
                    sb.append("&amp;");
                    break;
                case '<':
                    sb.append("&lt;");
                    break;
                case '>':
                    sb.append("&gt;");
                    break;
                case '"':
                    sb.append("&quot;");
                    break;
                case '\'':
                    sb.append("&#39;");
                    break;
                default:
                    sb.append(c);
                    break;
            }
        }
        return sb.toString();
    }

    private String scriptsJson() {
        List<String> names = new ArrayList<>();
        try (DirectoryStream<Path> entries = Files.newDirectoryStream(scriptsDir)) {
            Path realDir = scriptsDir.toRealPath();
            for (Path entry : entries) {
                if (!Files.isRegularFile(entry)) {
                    continue;
                }
                try {
                    if (!entry.toRealPath().startsWith(realDir)) {
                        continue;
                    }
                } catch (IOException e) {
                    continue;
                }
                names.add(entry.getFileName().toString());
            }
        } catch (IOException | RuntimeException e) {
            return "[]";
        }
        Collections.sort(names);
        List<String> quoted = new ArrayList<>();
        for (String name : names) {
            quoted.add(quote(name));
        }
        return "[" + String.join(",", quoted) + "]";
    }

    private Response handleDoctor() {
        String osName = System.getProperty("os.name", "");
        String osArchitecture = System.getProperty("os.arch", "");
        String javaVersion = System.getProperty("java.specification.version", "");
        List<String> candidates = devicePath == null ? Main.findDeviceCandidates(osName) : List.of();
        Doctor.Environment environment = new Doctor.Environment(
                devicePath, candidates, javaVersion, osName, osArchitecture,
                token == null ? null : "set", Main.buildArtifactExists(), BRIDGE_PORT_PROBE);
        return new Response(200, DOCTOR_CONTENT_TYPE, Doctor.toJson(Doctor.run(environment)));
    }

    private String healthJson() {
        boolean isHalted;
        String running;
        boolean armed;
        synchronized (stateLock) {
            isHalted = halted;
            running = runningRoutine;
            armed = watchdogArmed;
        }
        return "{\"ok\":true,\"mode\":" + quote(mode) + ",\"main\":" + framesSent
                + ",\"halted\":" + isHalted
                + ",\"running\":" + (running == null ? "null" : quote(running))
                + ",\"timeoutMs\":" + timeoutMillis
                + ",\"watchdogMs\":" + watchdogMillis
                + ",\"watchdogArmed\":" + armed
                + ",\"keepaliveMs\":" + keepaliveMillis + "}";
    }

    private String commandsJson() {
        List<String> entries = new ArrayList<>();
        for (Command command : CommandCatalog.all()) {
            entries.add("{\"name\":" + quote(command.name())
                    + ",\"frame\":" + quote(Hex.format(command.encoded()))
                    + ",\"module\":" + quote(command.frame().module().label()) + "}");
        }
        return "[" + String.join(",", entries) + "]";
    }

    private static void respond(HttpExchange exchange, Response response) throws IOException {
        byte[] payload = response.body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", response.contentType);
        exchange.sendResponseHeaders(response.status, payload.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(payload);
        }
    }

    private static String errorJson(String message) {
        return "{\"error\":" + quote(message == null ? "error" : message) + "}";
    }

    private static String quote(String value) {
        StringBuilder sb = new StringBuilder("\"");
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '"':
                    sb.append("\\\"");
                    break;
                case '\\':
                    sb.append("\\\\");
                    break;
                case '\b':
                    sb.append("\\b");
                    break;
                case '\f':
                    sb.append("\\f");
                    break;
                case '\n':
                    sb.append("\\n");
                    break;
                case '\r':
                    sb.append("\\r");
                    break;
                case '\t':
                    sb.append("\\t");
                    break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format(Locale.ROOT, "\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                    break;
            }
        }
        return sb.append('"').toString();
    }

    private static Map<String, String> parseJsonObject(String text) {
        JsonParser parser = new JsonParser(text);
        Map<String, String> fields = parser.parseObject();
        parser.skipWhitespace();
        if (!parser.atEnd()) {
            throw new ProtocolException("unexpected trailing characters");
        }
        return fields;
    }

    private static Map<String, Object> parseJsonObjectWithValues(String text) {
        JsonParser parser = new JsonParser(text);
        Map<String, Object> fields = parser.parseObjectWithValues();
        parser.skipWhitespace();
        if (!parser.atEnd()) {
            throw new ProtocolException("unexpected trailing characters");
        }
        return fields;
    }

    private static final class Response {
        final int status;
        final String contentType;
        final String body;

        Response(int status, String json) {
            this(status, JSON_CONTENT_TYPE, json);
        }

        Response(int status, String contentType, String body) {
            this.status = status;
            this.contentType = contentType;
            this.body = body;
        }
    }

    private static final class JsonParser {
        private final String text;
        private int pos;

        JsonParser(String text) {
            if (text == null) {
                throw new ProtocolException("body must not be null");
            }
            this.text = text;
        }

        Map<String, String> parseObject() {
            skipWhitespace();
            expect('{');
            Map<String, String> fields = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return fields;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                if (!peek('"')) {
                    throw new ProtocolException("value for \"" + key + "\" must be a JSON string");
                }
                String value = parseString();
                if (fields.put(key, value) != null) {
                    throw new ProtocolException("duplicate field: " + key);
                }
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                    continue;
                }
                if (peek('}')) {
                    pos++;
                    break;
                }
                throw new ProtocolException("expected ',' or '}' at position " + pos);
            }
            return fields;
        }

        Map<String, Object> parseObjectWithValues() {
            skipWhitespace();
            expect('{');
            Map<String, Object> fields = new LinkedHashMap<>();
            skipWhitespace();
            if (peek('}')) {
                pos++;
                return fields;
            }
            while (true) {
                skipWhitespace();
                String key = parseString();
                skipWhitespace();
                expect(':');
                skipWhitespace();
                Object value = parseValue();
                if (fields.put(key, value) != null) {
                    throw new ProtocolException("duplicate field: " + key);
                }
                skipWhitespace();
                if (peek(',')) {
                    pos++;
                    continue;
                }
                if (peek('}')) {
                    pos++;
                    break;
                }
                throw new ProtocolException("expected ',' or '}' at position " + pos);
            }
            return fields;
        }

        Object parseValue() {
            skipWhitespace();
            if (peek('"')) {
                return parseString();
            }
            if (peek('-') || (pos < text.length() && isDigit(text.charAt(pos)))) {
                return parseInteger();
            }
            throw new ProtocolException("value must be a JSON string or integer");
        }

        Long parseInteger() {
            int start = pos;
            if (peek('-')) {
                pos++;
            }
            if (pos >= text.length()) {
                throw new ProtocolException("unterminated number");
            }
            char first = text.charAt(pos);
            if (first == '0') {
                pos++;
                if (pos < text.length() && isDigit(text.charAt(pos))) {
                    throw new ProtocolException("leading zero in number");
                }
            } else if (first >= '1' && first <= '9') {
                pos++;
                while (pos < text.length() && isDigit(text.charAt(pos))) {
                    pos++;
                }
            } else {
                throw new ProtocolException("invalid number at position " + pos);
            }
            if (pos < text.length()) {
                char next = text.charAt(pos);
                if (next == '.' || next == 'e' || next == 'E') {
                    throw new ProtocolException("delayMs must be an integer");
                }
            }
            try {
                return Long.valueOf(text.substring(start, pos));
            } catch (NumberFormatException e) {
                throw new ProtocolException("number out of range");
            }
        }

        private static boolean isDigit(char c) {
            return c >= '0' && c <= '9';
        }

        String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (pos < text.length()) {
                char c = text.charAt(pos++);
                if (c == '"') {
                    return sb.toString();
                }
                if (c < 0x20) {
                    throw new ProtocolException("control character in JSON string");
                }
                if (c == '\\') {
                    if (pos >= text.length()) {
                        throw new ProtocolException("unterminated escape in JSON string");
                    }
                    char escape = text.charAt(pos++);
                    switch (escape) {
                        case '"':
                            sb.append('"');
                            break;
                        case '\\':
                            sb.append('\\');
                            break;
                        case '/':
                            sb.append('/');
                            break;
                        case 'b':
                            sb.append('\b');
                            break;
                        case 'f':
                            sb.append('\f');
                            break;
                        case 'n':
                            sb.append('\n');
                            break;
                        case 'r':
                            sb.append('\r');
                            break;
                        case 't':
                            sb.append('\t');
                            break;
                        case 'u':
                            if (pos + 4 > text.length()) {
                                throw new ProtocolException("short unicode escape");
                            }
                            String digits = text.substring(pos, pos + 4);
                            try {
                                sb.append((char) Integer.parseInt(digits, 16));
                            } catch (NumberFormatException e) {
                                throw new ProtocolException("bad unicode escape");
                            }
                            pos += 4;
                            break;
                        default:
                            throw new ProtocolException("unsupported escape \\" + escape);
                    }
                } else {
                    sb.append(c);
                }
            }
            throw new ProtocolException("unterminated JSON string");
        }

        void skipWhitespace() {
            while (pos < text.length()) {
                char c = text.charAt(pos);
                if (c == ' ' || c == '\t' || c == '\n' || c == '\r') {
                    pos++;
                } else {
                    break;
                }
            }
        }

        boolean peek(char c) {
            return pos < text.length() && text.charAt(pos) == c;
        }

        void expect(char c) {
            skipWhitespace();
            if (!peek(c)) {
                throw new ProtocolException("expected '" + c + "' at position " + pos);
            }
            pos++;
        }

        boolean atEnd() {
            return pos >= text.length();
        }
    }
}
