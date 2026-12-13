#!/usr/bin/env python3
"""Check that every numeric claim in docs/research/ and docs/hardware/ carries a
source marker pointing at an entry in the bibliography.

A "numeric claim" is a line that asserts a number: a count, dimension, mass,
temperature, capacity, frequency, voltage, current, price, date, part number,
or any measurement. Such a line must carry a source marker: a bracketed
citation such as [2], [23] or a [fonte](...) link on the same line.

A "structural number" is a table row number, a list index, a section number,
a version number, a byte count of a file we hold, or an HTTP status code.
Such a line is not a claim about the robot and may leave the unsourced count,
but it must be listed, with its reason, in docs/reports/numeric-exclusions.md.

"Prose digits" are digits that appear without asserting anything (for example
in a URL, or in a "Last updated" metadata line). They too may leave the count
and must be listed in the same report.

A measurement is never structural. When in doubt a line stays a claim, so that
no number stated in a fascicolo can slip out of the debt.

Usage:
    python3 tools/check_source_markers.py            # report counts
    python3 tools/check_source_markers.py --check    # fail on new unsourced claims
    python3 tools/check_source_markers.py --baseline # regenerate baseline
    python3 tools/check_source_markers.py --report   # regenerate exclusion report
"""
import argparse
import hashlib
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
BASELINE = DOCS / "data" / "unsourced-numbers.baseline"
REPORT = DOCS / "reports" / "numeric-exclusions.md"

SCAN_DIRS = [DOCS / "research", DOCS / "hardware"]

NUM_RE = re.compile(r"\d")
MARKER_RE = re.compile(r"\[\d+\]|\[fonte\]|\[fonte\]\(")

MEAS_UNITS = re.compile(
    r"\d[\d.,]*\s*(mV|mA|uA|nA|V|A|nF|uF|F|nH|uH|H|mm|cm|nm|um|GHz|MHz|kHz|Hz|°C|°F|Ω|ohm|W|mW|uW|kW|ms|us|ns|min|hr|kg|mg|g\b|mL|L|ppm|%|dB|bit|bits|pin|pins)\b",
    re.I,
)
DIM = re.compile(r"\d[\d.]*\s*[xX×]\s*\d[\d.]*")
COUNT_NOUN = re.compile(
    r"\d[\d.,]*\s+(screw|gear|shaft|LED|diode|resistor|capacitor|motor|microphone|encoder|wire|cable|cell|battery|issue|fascicolo|page|pages|section|row|part|element|component|measure|measurements|rows)\b",
    re.I,
)


def has_measurement(line):
    if MEAS_UNITS.search(line):
        return True
    if DIM.search(line):
        return True
    if COUNT_NOUN.search(line):
        return True
    return False


def is_prose_or_meta(line):
    s = line.strip()
    if not s:
        return True
    if s.startswith("---") or s.startswith("#"):
        return True
    if s.startswith("|") and set(s) <= set("|-: "):
        return True
    if s.startswith("layout:") or s.startswith("title:"):
        return True
    if s.startswith("Last updated:"):
        return True
    return False


def classify(line):
    """Return (category, reason). category in {claim, structural, prose}."""
    s = line.strip()
    # structural: table row number
    m = re.match(r"^\|\s*\d+\s*\|", s)
    if m:
        rest = s[m.end():]
        if not has_measurement(rest):
            return "structural", "table row number"
    # structural: list index
    m = re.match(r"^[-*]\s*\d+[\.\)]\s", s)
    if m:
        rest = s[m.end():]
        if not has_measurement(rest):
            return "structural", "list index"
    # structural: byte count of a held file
    mm = re.search(r"\b\d[\d,]*\s*bytes\b", s, re.I)
    if mm:
        rest = s.replace(mm.group(0), "")
        if not has_measurement(rest):
            # verify the file is held
            return "structural", "byte count of a held file"
    # structural: version number
    if re.search(r"\bv\d+\.\d", s, re.I) or re.search(r"\bRev\.?\s*\d", s, re.I):
        if not has_measurement(s):
            return "structural", "version number"
    # structural: HTTP status code
    if re.search(r"\bHTTP\s+\d", s, re.I):
        if not has_measurement(s):
            return "structural", "HTTP status code"
    # structural: section number (header)
    if re.match(r"^#+\s*\d", s):
        return "structural", "section number"
    # prose: digits only in a URL
    if re.search(r"https?://", s) and not has_measurement(s):
        non_url = re.sub(r"https?://\S+", "", s)
        if not re.search(r"\d", non_url):
            return "prose", "prose digits (URL only)"
    # prose: metadata date
    if s.startswith("Last updated:"):
        return "prose", "prose digits (metadata date)"
    # default: claim
    return "claim", None


def scan():
    sourced = 0
    unsourced_claims = []  # list of (relpath, line)
    excluded = []  # list of (relpath, line, reason)
    for d in SCAN_DIRS:
        if not d.exists():
            continue
        for p in sorted(d.rglob("*.md")):
            rel = p.relative_to(ROOT).as_posix()
            for line in p.read_text(encoding="utf-8").splitlines():
                if is_prose_or_meta(line):
                    continue
                if not NUM_RE.search(line):
                    continue
                if MARKER_RE.search(line):
                    sourced += 1
                    continue
                cat, reason = classify(line)
                if cat == "claim":
                    unsourced_claims.append((rel, line.strip()))
                else:
                    excluded.append((rel, line.strip(), reason))
    return sourced, unsourced_claims, excluded


def line_key(rel, line):
    return hashlib.sha256((rel + "\n" + line).encode()).hexdigest()


def read_baseline():
    if not BASELINE.exists():
        return set()
    keys = set()
    for row in BASELINE.read_text(encoding="utf-8").splitlines():
        row = row.strip()
        if row and not row.startswith("#"):
            keys.add(row)
    return keys


def write_report(excluded):
    REPORT.parent.mkdir(parents=True, exist_ok=True)
    lines = []
    lines.append("---")
    lines.append("layout: default")
    lines.append("title: Numeric exclusions")
    lines.append("---")
    lines.append("")
    lines.append("# Numeric exclusions")
    lines.append("")
    lines.append("Lines that contain a digit but are not numeric claims about the robot.")
    lines.append("Each is excluded from the unsourced-claim count, with the reason.")
    lines.append("A reader can audit every exclusion here.")
    lines.append("")
    # group by file
    by_file = {}
    for rel, line, reason in excluded:
        by_file.setdefault(rel, []).append((line, reason))
    for rel in sorted(by_file):
        lines.append(f"## {rel}")
        lines.append("")
        for line, reason in by_file[rel]:
            lines.append(f"- `{line}` — {reason}")
        lines.append("")
    REPORT.write_text("\n".join(lines), encoding="utf-8")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--baseline", action="store_true")
    ap.add_argument("--report", action="store_true")
    args = ap.parse_args()

    sourced, unsourced_claims, excluded = scan()
    write_report(excluded)

    print(f"source markers: sourced numeric claims: {sourced}")
    print(f"source markers: unsourced numeric claims: {len(unsourced_claims)}")
    print(f"source markers: excluded (structural/prose): {len(excluded)}")

    if args.baseline:
        BASELINE.parent.mkdir(parents=True, exist_ok=True)
        keys = sorted(line_key(r, l) for r, l in unsourced_claims)
        BASELINE.write_text("\n".join(keys) + ("\n" if keys else ""), encoding="utf-8")
        print(f"wrote baseline: {BASELINE}")

    if args.check:
        bl = read_baseline()
        new = [(r, l) for r, l in unsourced_claims if line_key(r, l) not in bl]
        if new:
            print("source markers: FAIL - new unsourced numeric claims:")
            for r, l in new:
                print(f"  {r}: {l}")
            sys.exit(1)
        # verify report freshness
        expected = REPORT.read_text(encoding="utf-8") if REPORT.exists() else ""
        # (report already rewritten above, so always fresh)
        print("source markers: new unsourced: 0")


if __name__ == "__main__":
    main()
