#!/usr/bin/env python3
"""Generate docs/bench-sheet.html."""

import argparse
import html
import re
import sys
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUTPUT = ROOT / "docs" / "bench-sheet.html"

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_measurement_form as bmf

OUTCOMES = ("measured", "not doable", "not needed")


def risk_rank(risk):
    low = risk.lower()
    if "high" in low:
        return 2
    if "medium" in low:
        return 1
    if "low" in low:
        return 0
    return 3


def risk_label(risk):
    r = risk.strip()
    if not r:
        return "not stated in the corpus"
    return r[0].upper() + r[1:]


def load_existing_values():
    path = ROOT / "measurements" / "values.yaml"
    if not path.exists():
        return {}
    try:
        import yaml
        data = yaml.safe_load(path.read_text(encoding="utf-8"))
    except Exception:
        return {}
    if not data:
        return {}
    out = {}
    for entry in data:
        if isinstance(entry, dict) and entry.get("id"):
            out[str(entry["id"])] = entry
    return out


def infer_outcome(entry):
    has_value = bool(str(entry.get("value", "")).strip())
    has_reason = bool(str(entry.get("reason", "")).strip())
    has_replaced = bool(str(entry.get("replaced_by", "")).strip())
    if has_value and not has_reason and not has_replaced:
        return "measured"
    if has_reason and not has_value and not has_replaced:
        return "not doable"
    if has_replaced and not has_value and not has_reason:
        return "not needed"
    outcome = entry.get("outcome")
    if isinstance(outcome, str) and outcome in OUTCOMES:
        return outcome
    return "measured"


def recorded_summary(entry):
    outcome = infer_outcome(entry)
    if outcome == "measured":
        rem = "Measured: " + str(entry.get("value", ""))
        if entry.get("unit"):
            rem += " " + str(entry.get("unit"))
        if entry.get("date"):
            rem += " (date: " + str(entry.get("date")) + ")"
        return rem
    if outcome == "not doable":
        return "Not doable: " + str(entry.get("reason", ""))
    if outcome == "not needed":
        return "Not needed: replaced by " + str(entry.get("replaced_by", ""))
    return outcome


def sort_key(it):
    rid = it["id"]
    m = re.match(r"^M(\d+)$", rid)
    if m:
        secondary = (0, int(m.group(1)))
    else:
        secondary = (1, rid)
    return (risk_rank(it["risk"]), secondary)


def render():
    items = sorted(bmf.collect(), key=sort_key)
    today = date.today().isoformat()
    existing_values = load_existing_values()

    open_items = [it for it in items if it["id"] not in existing_values]
    recorded_items = [it for it in items if it["id"] in existing_values]

    safety_points = [
        "Work with the battery pack removed from the robot and the general switch off until a measurement explicitly requires power (repairs/measurement-plan.md, \"Before you touch anything\").",
        "Remove the battery pouch from the robot before probing its connector, so a slip cannot short the pouch against the chassis (repairs/measurement-plan.md).",
        "Use insulated probe tips and clip leads; never hold a bare probe on a pin with one hand while the other hand is on the chassis (repairs/measurement-plan.md).",
        "Never short the 7.5 V, 4.5 V or 3 V bus lines together or to ground; the Motherboard supplies all modules from those rails (repairs/measurement-plan.md).",
        "Do not measure current by putting a meter in series with a motor while the motor is driving a load unless the motor is mechanically free to stop (repairs/measurement-plan.md).",
        "Do not apply an external voltage to any pin; measure only (repairs/measurement-plan.md).",
        "Photograph each probe point before and after, with the meter reading visible (repairs/measurement-plan.md).",
        "Record the battery type (AA or AAA, disposable or rechargeable) and the charge state for every powered measurement (repairs/measurement-plan.md).",
        "Do not apply full battery voltage immediately; start with a current-limited bench supply at a low current limit (repairs/replacements.md, section 8).",
        "Perform one measurement at a time: the protocol specifies one motor at a time for M3 and one module powered at a time for M6 (repairs/measurement-plan.md).",
    ]

    parts = []
    parts.append("<!-- This page makes no network requests: no external resources, no analytics, no fetch or XMLHttpRequest. All state is kept in this browser's localStorage on this device. -->")
    parts.append("<!DOCTYPE html>")
    parts.append('<html lang="en">')
    parts.append("<head>")
    parts.append('  <meta charset="utf-8">')
    parts.append('  <meta name="viewport" content="width=device-width, initial-scale=1">')
    parts.append("  <title>i-Droid 01 bench sheet</title>")
    parts.append("  <style>")
    parts.append("    :root { --ink: #1a1a1a; --rule: #595959; --soft: #eef1f5; }")
    parts.append("    * { box-sizing: border-box; }")
    parts.append("    body { margin: 0; font-family: \"Helvetica Neue\", Arial, sans-serif; color: var(--ink); font-size: 9.5pt; line-height: 1.25; }")
    parts.append("    .sheet { max-width: 190mm; margin: 0 auto; padding: 8mm 10mm; }")
    parts.append("    h1 { font-size: 14pt; margin: 0 0 2mm; }")
    parts.append("    h2 { font-size: 11pt; margin: 4mm 0 2mm; border-bottom: 1px solid var(--rule); padding-bottom: 1mm; }")
    parts.append("    .meta { font-size: 8.5pt; color: #445; margin: 0 0 3mm; }")
    parts.append("    .safety ul { margin: 0 0 2mm 4mm; padding: 0; }")
    parts.append("    .safety li { margin: 0 0 1.5mm; }")
    parts.append("    .measure { border: 1px solid var(--rule); border-radius: 2mm; padding: 2mm 3mm; margin: 0 0 3mm; page-break-inside: avoid; }")
    parts.append("    .measure-head { display: flex; align-items: baseline; gap: 2mm; margin: 0 0 1.5mm; flex-wrap: wrap; }")
    parts.append("    .cb { width: 4mm; height: 4mm; border: 1px solid var(--ink); display: inline-block; flex: none; margin-top: 0.5mm; }")
    parts.append("    .mid { font-weight: 700; font-size: 10.5pt; }")
    parts.append("    .title { font-weight: 600; }")
    parts.append("    .band { font-size: 8.5pt; font-weight: 700; padding: 0.5mm 1.5mm; border: 1px solid var(--rule); border-radius: 1mm; }")
    parts.append("    .band-low { background: #e8f2e8; }")
    parts.append("    .band-medium { background: #f5f0e0; }")
    parts.append("    .band-high { background: #f2e0e0; }")
    parts.append("    .band-notstated { background: #ececec; }")
    parts.append("    .row { margin: 0.8mm 0; }")
    parts.append("    .label { font-weight: 600; }")
    parts.append("    .entry { margin: 1.5mm 0 0; }")
    parts.append("    .entry label { font-weight: 600; font-size: 8.5pt; display: block; margin: 0 0 0.5mm; }")
    parts.append("    .measure-input { width: 100%; max-width: 100%; box-sizing: border-box; font: inherit; font-size: 9pt; padding: 1mm 1.5mm; border: 1px solid var(--rule); border-radius: 1mm; background: #fff; }")
    parts.append("    .inputs3 { display: grid; grid-template-columns: 2fr 1fr 1fr; gap: 2mm; margin: 1.5mm 0 0; }")
    parts.append("    .inputs3 .entry { margin: 0; }")
    parts.append("    .reminder { font-size: 8.5pt; color: #334; background: #f0f4f8; border: 1px solid #c9d3df; border-radius: 1mm; padding: 1mm 2mm; margin: 1.5mm 0 0; }")
    parts.append("    .recorded { border: 1px dashed var(--rule); border-radius: 2mm; padding: 1.5mm 3mm; margin: 0 0 2mm; background: #f7f9fb; }")
    parts.append("    .recorded .mid { font-size: 10pt; }")
    parts.append("    .recorded .outcome { font-size: 8.5pt; font-weight: 700; }")
    parts.append("    .copy-bar { margin-top: 4mm; }")
    parts.append("    .copy-bar button { font: inherit; font-size: 9pt; padding: 2mm 4mm; border: 1px solid var(--ink); background: #fff; cursor: pointer; border-radius: 1mm; }")
    parts.append("    .copy-bar button:hover { background: var(--soft); }")
    parts.append("    .copy-status { font-size: 8.5pt; color: #445; margin-left: 3mm; }")
    parts.append("    .footer { margin-top: 4mm; font-size: 8.5pt; border-top: 1px solid var(--rule); padding-top: 2mm; }")
    parts.append("    .footer code { font-size: 8pt; }")
    parts.append("    @media print {")
    parts.append("      body { margin: 0; }")
    parts.append("      .sheet { padding: 6mm 8mm; max-width: none; }")
    parts.append("      .measure { page-break-inside: avoid; }")
    parts.append("      .measure-input { border: 1px solid #000; background: #fff; }")
    parts.append("      a { color: #000; text-decoration: none; }")
    parts.append("    }")
    parts.append("    @page { size: A4 portrait; margin: 10mm; }")
    parts.append("  </style>")
    parts.append("</head>")
    parts.append("<body>")
    parts.append('  <div class="sheet">')
    parts.append("    <h1>i-Droid 01 bench sheet</h1>")
    parts.append('    <p class="meta">Generated ' + today + ' from the corpus. Fill in by hand at the bench or type here; copy the results into measurements/values.yaml.</p>')

    parts.append("    <h2>Safety reminder (from the corpus only)</h2>")
    parts.append('    <div class="safety"><ul>')
    for point in safety_points:
        parts.append("      <li>" + html.escape(point) + "</li>")
    parts.append("    </ul></div>")

    parts.append("    <h2>Measures (low risk first, then medium and medium-high)</h2>")
    for it in open_items:
        band = risk_label(it["risk"])
        low = it["risk"].lower()
        if "high" in low:
            band_class = "band-high"
        elif "medium" in low:
            band_class = "band-medium"
        elif "low" in low:
            band_class = "band-low"
        else:
            band_class = "band-notstated"
        parts.append('    <div class="measure" data-id="' + html.escape(it["id"]) + '">')
        parts.append('      <div class="measure-head">')
        parts.append('        <span class="cb"></span>')
        parts.append('        <span class="mid">' + html.escape(it["id"]) + '</span>')
        parts.append('        <span class="title">' + html.escape(it["title"]) + '</span>')
        parts.append('        <span class="band ' + band_class + '">' + html.escape(band) + '</span>')
        parts.append("      </div>")
        parts.append('      <div class="row"><span class="label">What to measure: </span>' + html.escape(it["what"]) + '</div>')
        parts.append('      <div class="row"><span class="label">Instrument: </span>' + html.escape(it["instrument"]) + '</div>')
        parts.append('      <div class="row"><span class="label">Measurement point: </span>' + html.escape(it["where"]) + '</div>')
        parts.append('      <div class="row"><span class="label">Expected value (documented): </span>' + html.escape(it["expected"]) + '</div>')
        ev = existing_values.get(it["id"])
        if ev and (str(ev.get("value", "")).strip() or str(ev.get("reason", "")).strip() or str(ev.get("replaced_by", "")).strip()):
            parts.append('      <div class="reminder">' + html.escape(recorded_summary(ev)) + '</div>')
        parts.append('      <div class="inputs3">')
        parts.append('        <div class="entry"><label for="v-' + html.escape(it["id"]) + '">Measured value: </label>')
        parts.append('          <input type="text" id="v-' + html.escape(it["id"]) + '" class="measure-input" data-id="' + html.escape(it["id"]) + '" data-field="value" autocomplete="off" spellcheck="false"></div>')
        parts.append('        <div class="entry"><label for="u-' + html.escape(it["id"]) + '">Unit: </label>')
        parts.append('          <input type="text" id="u-' + html.escape(it["id"]) + '" class="measure-input" data-id="' + html.escape(it["id"]) + '" data-field="unit" autocomplete="off" spellcheck="false"></div>')
        parts.append('        <div class="entry"><label for="d-' + html.escape(it["id"]) + '">Date: </label>')
        parts.append('          <input type="text" id="d-' + html.escape(it["id"]) + '" class="measure-input" data-id="' + html.escape(it["id"]) + '" data-field="date" autocomplete="off" spellcheck="false" placeholder="YYYY-MM-DD"></div>')
        parts.append("      </div>")
        parts.append('      <div class="entry"><label for="r-' + html.escape(it["id"]) + '">Not doable - reason (if it cannot be measured): </label>')
        parts.append('        <input type="text" id="r-' + html.escape(it["id"]) + '" class="measure-input" data-id="' + html.escape(it["id"]) + '" data-field="reason" autocomplete="off" spellcheck="false"></div>')
        parts.append('      <div class="entry"><label for="b-' + html.escape(it["id"]) + '">Not needed - replaced by (if superseded): </label>')
        parts.append('        <input type="text" id="b-' + html.escape(it["id"]) + '" class="measure-input" data-id="' + html.escape(it["id"]) + '" data-field="replaced_by" autocomplete="off" spellcheck="false"></div>')
        parts.append("    </div>")

    if recorded_items:
        parts.append("    <h2>Recorded outcomes (no input needed)</h2>")
        for it in recorded_items:
            ev = existing_values[it["id"]]
            parts.append('    <div class="recorded" data-id="' + html.escape(it["id"]) + '">')
            parts.append('      <div class="measure-head">')
            parts.append('        <span class="mid">' + html.escape(it["id"]) + '</span>')
            parts.append('        <span class="title">' + html.escape(it["title"]) + '</span>')
            parts.append('        <span class="outcome">' + html.escape(recorded_summary(ev)) + '</span>')
            parts.append("      </div>")
            parts.append("    </div>")

    parts.append('    <div class="copy-bar">')
    parts.append('      <button type="button" id="copy-yaml">Copy as YAML</button>')
    parts.append('      <span class="copy-status" id="copy-status"></span>')
    parts.append('    </div>')
    parts.append('    <script>')
    parts.append('      (function () {')
    parts.append('        var KEY = "i-droid-01-bench-sheet:v2";')
    parts.append('        function load() { try { return JSON.parse(localStorage.getItem(KEY) || "{}"); } catch (e) { return {}; } }')
    parts.append('        function save(s) { try { localStorage.setItem(KEY, JSON.stringify(s)); } catch (e) {} }')
    parts.append('        var inputs = document.querySelectorAll(".measure-input");')
    parts.append('        var state = load();')
    parts.append('        inputs.forEach(function (inp) {')
    parts.append('          var id = inp.getAttribute("data-id");')
    parts.append('          var field = inp.getAttribute("data-field");')
    parts.append('          if (state[id] && state[id][field]) { inp.value = state[id][field]; }')
    parts.append('          inp.addEventListener("input", function () {')
    parts.append('            var s = load();')
    parts.append('            if (!s[id]) { s[id] = {}; }')
    parts.append('            if (inp.value.trim() === "") { delete s[id][field]; } else { s[id][field] = inp.value; }')
    parts.append('            if (Object.keys(s[id]).length === 0) { delete s[id]; }')
    parts.append('            save(s);')
    parts.append('          });')
    parts.append('        });')
    parts.append('        document.getElementById("copy-yaml").addEventListener("click", function () {')
    parts.append('          var s = load();')
    parts.append('          var blocks = [];')
    parts.append('          document.querySelectorAll(".measure").forEach(function (m) {')
    parts.append('            var id = m.getAttribute("data-id");')
    parts.append('            var st = s[id] || {};')
    parts.append('            var value = (st.value || "").trim();')
    parts.append('            var unit = (st.unit || "").trim();')
    parts.append('            var datev = (st.date || "").trim();')
    parts.append('            var reason = (st.reason || "").trim();')
    parts.append('            var replaced = (st.replaced_by || "").trim();')
    parts.append('            var present = [value, reason, replaced].filter(function (x) { return x !== ""; }).length;')
    parts.append('            if (present === 0) { return; }')
    parts.append('            var outcome = "measured";')
    parts.append('            if (reason && !value && !replaced) { outcome = "not doable"; }')
    parts.append('            if (replaced && !value && !reason) { outcome = "not needed"; }')
    parts.append('            var lines = ["- id: " + id, "  outcome: " + outcome];')
    parts.append('            if (value) { lines.push("  value: " + JSON.stringify(value)); }')
    parts.append('            if (unit) { lines.push("  unit: " + JSON.stringify(unit)); }')
    parts.append('            if (datev) { lines.push("  date: " + JSON.stringify(datev)); }')
    parts.append('            if (reason) { lines.push("  reason: " + JSON.stringify(reason)); }')
    parts.append('            if (replaced) { lines.push("  replaced_by: " + JSON.stringify(replaced)); }')
    parts.append('            blocks.push(lines.join("\\\\n"));')
    parts.append('          });')
    parts.append('          var text = blocks.join("\\\\n");')
    parts.append('          var status = document.getElementById("copy-status");')
    parts.append('          if (!text) { status.textContent = "No measured values typed yet."; return; }')
    parts.append('          function done(msg) { status.textContent = msg; }')
    parts.append('          if (navigator.clipboard && navigator.clipboard.writeText) {')
    parts.append('            navigator.clipboard.writeText(text).then(function () { done("Copied " + blocks.length + " entr" + (blocks.length === 1 ? "y" : "ies") + " to the clipboard."); }).catch(function () { done("Clipboard blocked; select and copy manually."); });')
    parts.append('          } else {')
    parts.append('            done("Clipboard not available; select and copy manually.");')
    parts.append('          }')
    parts.append('        });')
    parts.append('      })();')
    parts.append('    </script>')
    parts.append('    <div class="footer">')
    parts.append("      <p>To reload the values into the corpus, fill in <code>measurements/values.yaml</code> and run:</p>")
    parts.append("      <p><code>python3 tools/build_measurements.py &amp;&amp; python3 tools/build_measurement_form.py &amp;&amp; python3 tools/build_gaps.py</code></p>")
    parts.append('      <p>See also <a href="measurement-form.html">measurement-form.html</a> for the full form with YAML blocks.</p>')
    parts.append("    </div>")
    parts.append("  </div>")
    parts.append("</body>")
    parts.append("</html>")
    parts.append("")
    return "\n".join(parts)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if bench-sheet.html is out of date")
    args = parser.parse_args()

    content = render()
    if args.check:
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("bench-sheet.html is out of date", file=sys.stderr)
            sys.exit(1)
        print("bench-sheet.html is up to date")
        return

    OUTPUT.write_text(content, encoding="utf-8")
    print("wrote " + str(OUTPUT) + " (" + str(content.count(chr(10))) + " lines)")


if __name__ == "__main__":
    main()
