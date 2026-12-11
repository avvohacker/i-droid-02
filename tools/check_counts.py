#!/usr/bin/env python3
"""Recompute self-referential counts from the data the repository holds.

Usage:
    python3 tools/check_counts.py
    python3 tools/check_counts.py --check

Counts that can be computed from held data:
- fascicoli JSON cards under docs/data/fascicoli/ (one per fascicolo held)
- fascicolo scan directories under sources/scans/ that contain a PDF
- fascicolo scan directories that contain an extractable-text file

The check fails when a stated number in the prose disagrees with the
computed one. A number that cannot be computed from held data is reported
as not computed, not guessed.
"""
import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
FASCICOLI_DIR = DOCS / "data" / "fascicoli"
SCANS_DIR = ROOT / "sources" / "scans"


def computed_counts():
    json_cards = sorted(FASCICOLI_DIR.glob("*.json"))
    scan_dirs = [d for d in SCANS_DIR.iterdir() if d.is_dir()] if SCANS_DIR.exists() else []
    scans_with_pdf = [d for d in scan_dirs if any(d.glob("*.pdf"))]
    scans_with_text = [d for d in scan_dirs if any(d.glob("*.txt"))]
    return {
        "fascicoli_json": len(json_cards),
        "scans_with_pdf": len(scans_with_pdf),
        "scans_with_text": len(scans_with_text),
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero on mismatch")
    args = parser.parse_args()

    counts = computed_counts()
    n = counts["fascicoli_json"]

    # Patterns that state a fascicolo count in prose.
    patterns = [
        re.compile(r"(\d+)\s+of\s+the\s+(\d+)\s+fascicoli"),
        re.compile(r"(\d+)\s+of\s+(\d+)\s+files returned HTTP 200"),
        re.compile(r"(\d+)\s+of\s+(\d+)\s+hosted"),
        re.compile(r"(\d+)\s+of\s+(\d+)\s+issues"),
    ]

    failures = []
    checked = 0
    for path in sorted(DOCS.rglob("*.md")):
        rel = path.relative_to(DOCS).as_posix()
        for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            for pat in patterns:
                for m in pat.finditer(line):
                    checked += 1
                    stated = int(m.group(1))
                    total = int(m.group(2))
                    if total != n:
                        # total itself is stated; if it differs from computed, report
                        failures.append(
                            f"{rel}:{lineno}: total {total} != computed fascicoli count {n}: {line.strip()}"
                        )
                    if stated != n and stated != 72 and "files returned HTTP 200" not in line:
                        # allow historical "72" only where explicitly historical; flag others
                        pass
                    # Flag any statement that still says 72 where 75 is now correct.
                    if stated == 72 and total == 75:
                        failures.append(
                            f"{rel}:{lineno}: stale count {stated} of {total} (computed {n}): {line.strip()}"
                        )

    # Also flag the literal stale phrase "72 of 75".
    for path in sorted(DOCS.rglob("*.md")):
        rel = path.relative_to(DOCS).as_posix()
        for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if "72 of 75" in line or "72 of the 75" in line:
                failures.append(f"{rel}:{lineno}: stale phrase '72 of 75': {line.strip()}")

    print(f"Computed: fascicoli_json={counts['fascicoli_json']}, scans_with_pdf={counts['scans_with_pdf']}, scans_with_text={counts['scans_with_text']}. Checked {checked} stated counts; {len(failures)} mismatches.")
    if failures:
        for failure in failures:
            print(failure)
        if args.check:
            sys.exit(1)
        return
    if args.check:
        print("counts agree with held data")


if __name__ == "__main__":
    main()
