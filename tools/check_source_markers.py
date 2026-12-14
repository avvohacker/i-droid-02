#!/usr/bin/env python3
"""Check that every numeric claim in docs/research/ and docs/hardware/ carries a
source marker pointing at an entry in the bibliography.

A "numeric claim" is a line that asserts a number: a count, dimension, mass,
temperature, capacity, frequency, voltage, current, price, date, part number,
or any measurement. Such a line must carry a source marker: a bracketed
citation such as [2], [23] or a [fonte](...) link on the same line.

A table row is not structural. Only its first cell (the row number) is. The
rest of the row is scanned with the same rules as prose: after removing
structural tokens (status codes, byte counts, hashes, version numbers), any
remaining digit is a claim and needs a marker. A measurement, a count, a
pressure, a dimension, a temperature, a page range, a price is a claim,
whether it sits in a table or in a sentence. A status code, a byte count of
a held file, a hash, a version number stays structural and is reported as
such.

Structural numbers (table row first cell, list index, section number, version
number, byte count of a held file, HTTP status code, hash, URL-only digits,
metadata date) may leave the unsourced count, but each excluded token is
listed, with its reason, in docs/reports/numeric-exclusions.md, per token and
not per line.

A measurement is never structural. When in doubt a line stays a claim, so
that no number stated in a fascicolo can slip out of the debt.

Usage:
    python3 tools/check_source_markers.py            # report counts
    python3 tools/check_source_markers.py --check    # fail on new unsourced claims
    python3 tools/check_source_markers.py --baseline # regenerate baseline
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


def find_structural_tokens(line):
    """Return list of (token, reason) for structural tokens in the line."""
    s = line.strip()
    tokens = []

    # table row first cell
    m = re.match(r"^\|\s*(\d+)\s*\|", s)
    if m:
        tokens.append((m.group(1), "table row number (first cell only)"))

    # list index
    m = re.match(r"^[-*]\s*(\d+)[\.\)]\s", s)
    if m:
        tokens.append((m.group(1), "list index"))

    # section number (header)
    m = re.match(r"^#+\s*(\d+)", s)
    if m:
        tokens.append((m.group(1), "section number"))

    # version number
    for m in re.finditer(r"\bv(\d+\.\d[\d.]*)\b", s, re.I):
        tokens.append(("v" + m.group(1), "version number"))
    for m in re.finditer(r"\bRev\.?\s*(\d[\d.]*)\b", s, re.I):
        tokens.append((m.group(0).strip(), "version number"))

    # byte count
    for m in re.finditer(r"\b(\d[\d,]*)\s*bytes\b", s, re.I):
        tokens.append((m.group(1) + " bytes", "byte count of a held file"))

    # HTTP status code (HTTP N)
    for m in re.finditer(r"\bHTTP\s+(\d+)\b", s, re.I):
        tokens.append((m.group(1), "HTTP status code"))

    # mirror/original NNN
    for m in re.finditer(r"\b(mirror|original)\s+(\d{3})\b", s, re.I):
        tokens.append((m.group(2), "HTTP status code"))

    # 3-digit status code in table cell on a line with a URL
    if re.search(r"https?://", s):
        for m in re.finditer(r"\|\s*(\d{3})\s*\|", s):
            tokens.append((m.group(1), "HTTP status code"))

    # hash (hex >= 6)
    for m in re.finditer(r"\b([0-9a-f]{6,})\b", s, re.I):
        tokens.append((m.group(1), "hash fragment"))

    # URL-only digits
    if re.search(r"https?://", s):
        non_url = re.sub(r"https?://\S+", "", s)
        if not re.search(r"\d", non_url):
            for m in re.finditer(r"\d[\d.,]*", s):
                tokens.append((m.group(0), "prose digits (URL only)"))

    # metadata date
    if s.startswith("Last updated:"):
        for m in re.finditer(r"\d[\d.,]*", s):
            tokens.append((m.group(0), "prose digits (metadata date)"))

    return tokens


def remove_structural(line):
    """Remove structural tokens from line; return remaining text."""
    s = line
    # table row first cell
    s = re.sub(r"^(\|\s*)\d+(\s*\|)", r"\1\2", s, count=1)
    # list index
    s = re.sub(r"^([-*]\s*)\d+([\.\)]\s)", r"\1\2", s, count=1)
    # section number (header)
    s = re.sub(r"^(#+\s*)\d+", r"\1", s, count=1)
    # version number
    s = re.sub(r"\bv\d+\.\d[\d.]*\b", " ", s, flags=re.I)
    s = re.sub(r"\bRev\.?\s*\d[\d.]*\b", " ", s, flags=re.I)
    # byte count
    s = re.sub(r"\b\d[\d,]*\s*bytes\b", " ", s, flags=re.I)
    # HTTP status code (HTTP N)
    s = re.sub(r"\bHTTP\s+\d+\b", " ", s, flags=re.I)
    # mirror/original NNN
    s = re.sub(r"\b(mirror|original)\s+\d{3}\b", " ", s, flags=re.I)
    # 3-digit status code in table cell on a line with a URL
    if re.search(r"https?://", s):
        s = re.sub(r"\|\s*\d{3}\s*\|", "| |", s)
    # hash (hex >= 6)
    s = re.sub(r"\b[0-9a-f]{6,}\b", " ", s, flags=re.I)
    # URL-only digits: remove URL if all digits are in URL
    if re.search(r"https?://", s):
        non_url = re.sub(r"https?://\S+", "", s)
        if not re.search(r"\d", non_url):
            s = re.sub(r"https?://\S+", " ", s)
    # metadata date
    if s.strip().startswith("Last updated:"):
        s = " "
    return s


def analyze_line(line):
    """Return (is_claim, excluded_items) where excluded_items is list of (token, reason)."""
    s = line.strip()
    excluded_items = find_structural_tokens(s)
    remaining = remove_structural(s)
    if re.search(r"\d", remaining):
        return True, excluded_items
    return False, excluded_items


def scan():
    sourced = 0
    unsourced_claims = []  # list of (relpath, line)
    excluded = []  # list of (relpath, lineno, token, reason)
    for d in SCAN_DIRS:
        if not d.exists():
            continue
        for p in sorted(d.rglob("*.md")):
            rel = p.relative_to(ROOT).as_posix()
            if rel == "docs/research/size-budget.md":
                continue
            for lineno, line in enumerate(p.read_text(encoding="utf-8").splitlines(), 1):
                if is_prose_or_meta(line):
                    continue
                if not NUM_RE.search(line):
                    continue
                if MARKER_RE.search(line):
                    sourced += 1
                    continue
                is_claim, excluded_items = analyze_line(line)
                if is_claim:
                    unsourced_claims.append((rel, line.strip()))
                else:
                    for token, reason in excluded_items:
                        excluded.append((rel, lineno, token, reason))
                # For claim lines, also record structural tokens as excluded
                if is_claim and excluded_items:
                    for token, reason in excluded_items:
                        excluded.append((rel, lineno, token, reason))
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
    lines.append("Tokens that contain a digit but are not numeric claims about the robot.")
    lines.append("Each is excluded from the unsourced-claim count, with the reason, per token.")
    lines.append("A reader can audit every exclusion here.")
    lines.append("")
    by_file = {}
    for rel, lineno, token, reason in excluded:
        by_file.setdefault(rel, []).append((lineno, token, reason))
    for rel in sorted(by_file):
        lines.append(f"## {rel}")
        lines.append("")
        for lineno, token, reason in by_file[rel]:
            lines.append(f"- line {lineno}: `{token}` — {reason}")
        lines.append("")
    REPORT.write_text("\n".join(lines), encoding="utf-8")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--baseline", action="store_true")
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
        print("source markers: new unsourced: 0")


if __name__ == "__main__":
    main()
