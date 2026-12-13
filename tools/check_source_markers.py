#!/usr/bin/env python3
"""Check that every numeric claim in docs/research/ and docs/hardware/ carries a
source marker pointing at an entry in the bibliography.

A "numeric claim" is a line that contains a digit. A "source marker" is a
bracketed citation such as [2], [23] or a [fonte](...) link on the same line.
Lines that contain a digit but no marker are "unsourced". The existing
unsourced lines are recorded in the baseline file (docs/data/unsourced-
numbers.baseline); only a NEW unsourced line (not in the baseline) fails
the check.

Usage:
    python3 tools/check_source_markers.py            # report counts
    python3 tools/check_source_markers.py --check    # fail on new unsourced lines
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


def scan():
    sourced = 0
    unsourced = []  # list of (relpath, line)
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
                else:
                    unsourced.append((rel, line.strip()))
    return sourced, unsourced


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


def write_baseline(keys):
    BASELINE.parent.mkdir(parents=True, exist_ok=True)
    BASELINE.write_text("\n".join(sorted(keys)) + "\n", encoding="utf-8")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--baseline", action="store_true")
    args = ap.parse_args()

    sourced, unsourced = scan()
    keys = {line_key(rel, line) for rel, line in unsourced}
    baseline = read_baseline()

    new_unsourced = [(rel, line) for rel, line in unsourced
                     if line_key(rel, line) not in baseline]

    print(f"source markers: sourced numeric claims: {sourced}")
    print(f"source markers: unsourced numeric claims: {len(unsourced)} "
          f"(baseline holds {len(baseline)})")
    print(f"source markers: new unsourced: {len(new_unsourced)}")

    if args.baseline:
        write_baseline(keys)
        print(f"wrote baseline: {BASELINE}")
        return 0

    if args.check:
        if new_unsourced:
            print("source markers: FAIL - new unsourced numeric claims:")
            for rel, line in new_unsourced:
                print(f"  {rel}: {line}")
            return 1
        print("source markers: PASS")
        return 0

    return 0


if __name__ == "__main__":
    sys.exit(main())
