#!/usr/bin/env python3
"""Generate docs/bench-sheet.html.

Usage:
    python3 tools/build_bench_sheet.py
    python3 tools/build_bench_sheet.py --check

A single printable page (A4, narrow margins, no site menu) for use at the
bench: the safety points already recorded in the corpus, followed by the open
measurements ordered from low risk to medium and medium-high risk. Each
measure carries a checkbox, a space for the measured value and a space for
the date, to be filled in by hand. No value is invented: where no source
declares an expected value, the entry says "not documented".

The reload command and a link to measurement-form.html are printed at the
bottom.
"""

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


def render():
    def sort_key(it):
        rid = it["id"]
        m = re.match(r"^M(\d+)$", rid)
        if m:
            secondary = (0, int(m.group(1)))
        else:
            secondary = (1, rid)
        return (risk_rank(it["risk"]), secondary)

    items = sorted(bmf.collect(), key=sort_key)
    today = date.today().isoformat()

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
    parts.append("    .measure-head { display: flex; align-items: baseline; gap: 2mm; margin: 0 0 1.5mm; }")
    parts.append("    .cb { width: 4mm; height: 4mm; border: 1px solid var(--ink); display: inline-block; flex: none; margin-top: 0.5mm; }")
    parts.append("    .mid { font-weight: 700; font-size: 10.5pt; }")
    parts.append("    .title { font-weight: 600; }")
    parts.append("    .band { font-size: 8.5pt; font-weight: 700; padding: 0.5mm 1.5mm; border: 1px solid var(--rule); border-radius: 1mm; }")
    parts.append("    .band-low { background: #e8f2e8; }")
    parts.append("    .band-medium { background: #f5f0e0; }")
    parts.append("    .band-high { background: #f2e0e0; }")
    parts.append("    .row { margin: 0.8mm 0; }")
    parts.append("    .label { font-weight: 600; }")
    parts.append("    .hand { display: flex; gap: 3mm; margin: 1.5mm 0 0; }")
    parts.append("    .hand span { flex: 1; border-bottom: 1px solid var(--ink); min-height: 5mm; padding: 0 1mm; font-size: 8.5pt; color: #666; }")
    parts.append("    .footer { margin-top: 4mm; font-size: 8.5pt; border-top: 1px solid var(--rule); padding-top: 2mm; }")
    parts.append("    .footer code { font-size: 8pt; }")
    parts.append("    @media print {")
    parts.append("      body { margin: 0; }")
    parts.append("      .sheet { padding: 6mm 8mm; max-width: none; }")
    parts.append("      .measure { page-break-inside: avoid; }")
    parts.append("      a { color: #000; text-decoration: none; }")
    parts.append("    }")
    parts.append("    @page { size: A4 portrait; margin: 10mm; }")
    parts.append("  </style>")
    parts.append("</head>")
    parts.append("<body>")
    parts.append('  <div class="sheet">')
    parts.append(f"    <h1>i-Droid 01 bench sheet</h1>")
    parts.append(f'    <p class="meta">Generated {today} from the corpus. Fill in by hand at the bench; copy the results into measurements/values.yaml.</p>')

    parts.append("    <h2>Safety reminder (from the corpus only)</h2>")
    parts.append('    <div class="safety"><ul>')
    for point in safety_points:
        parts.append(f"      <li>{html.escape(point)}</li>")
    parts.append("    </ul></div>")

    parts.append("    <h2>Measures (low risk first, then medium and medium-high)</h2>")
    for it in items:
        band = risk_label(it["risk"])
        low = it["risk"].lower()
        if "high" in low:
            band_class = "band-high"
        elif "medium" in low:
            band_class = "band-medium"
        else:
            band_class = "band-low"
        parts.append('    <div class="measure">')
        parts.append('      <div class="measure-head">')
        parts.append('        <span class="cb"></span>')
        parts.append(f'        <span class="mid">{html.escape(it["id"])}</span>')
        parts.append(f'        <span class="title">{html.escape(it["title"])}</span>')
        parts.append(f'        <span class="band {band_class}">{html.escape(band)}</span>')
        parts.append("      </div>")
        parts.append(f'      <div class="row"><span class="label">What to measure: </span>{html.escape(it["what"])}</div>')
        parts.append(f'      <div class="row"><span class="label">Instrument: </span>{html.escape(it["instrument"])}</div>')
        parts.append(f'      <div class="row"><span class="label">Measurement point: </span>{html.escape(it["where"])}</div>')
        parts.append(f'      <div class="row"><span class="label">Expected value (documented): </span>{html.escape(it["expected"])}</div>')
        parts.append('      <div class="hand">')
        parts.append('        <span>Measured value: </span>')
        parts.append('        <span>Unit: </span>')
        parts.append('        <span>Date: </span>')
        parts.append("      </div>")
        parts.append("    </div>")

    parts.append("    <div class=\"footer\">")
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
    print(f"wrote {OUTPUT} ({content.count(chr(10))} lines)")


if __name__ == "__main__":
    main()
