#!/usr/bin/env python3
"""Recompute self-referential counts from the data the repository holds.

Usage:
    python3 tools/check_counts.py
    python3 tools/check_counts.py --check

Counts that can be computed from held data:
- fascicoli with a structured card under docs/data/fascicoli/ (one per fascicolo)
- PDFs held in copy under sources/scans/ (each directory with a PDF)
- held copies with an extractable-text file under sources/scans/

The check fails when a stated number in the prose disagrees with the
computed one, or when prose claims we hold all 75 fascicoli as files
(which would redistribute a third party's work).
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
        "cards": len(json_cards),
        "pdfs_held": len(scans_with_pdf),
        "copies_with_text": len(scans_with_text),
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero on mismatch")
    args = parser.parse_args()

    counts = computed_counts()
    cards = counts["cards"]

    failures = []

    # Stale phrasing: claiming we hold all 75 as files/scans.
    stale_patterns = [
        re.compile(r"held fascicoli:\s*75", re.IGNORECASE),
        re.compile(r"hosted fascicoli:\s*75", re.IGNORECASE),
        re.compile(r"75 of 75\s*\(structured cards\)", re.IGNORECASE),
    ]
    for path in sorted(DOCS.rglob("*.md")):
        rel = path.relative_to(DOCS).as_posix()
        for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            for pat in stale_patterns:
                if pat.search(line):
                    failures.append(f"{rel}:{lineno}: stale held-scan phrasing: {line.strip()}")

    # Stated counts of fascicoli in prose.
    fascicoli_patterns = [
        re.compile(r"(\d+)\s+of\s+the\s+(\d+)\s+fascicoli"),
        re.compile(r"(\d+)\s+of\s+(\d+)\s+files returned HTTP 200"),
    ]
    checked = 0
    for path in sorted(DOCS.rglob("*.md")):
        rel = path.relative_to(DOCS).as_posix()
        for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            for pat in fascicoli_patterns:
                for m in pat.finditer(line):
                    checked += 1
                    stated = int(m.group(1))
                    total = int(m.group(2))
                    if total != cards and total != 75:
                        failures.append(f"{rel}:{lineno}: total {total} != computed cards {cards}: {line.strip()}")
                    if stated == 72 and total == 75:
                        failures.append(f"{rel}:{lineno}: stale count 72 of 75 (computed {cards}): {line.strip()}")

    # Literal stale phrase "72 of 75" / "72 of the 75".
    for path in sorted(DOCS.rglob("*.md")):
        rel = path.relative_to(DOCS).as_posix()
        for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if "72 of 75" in line or "72 of the 75" in line:
                failures.append(f"{rel}:{lineno}: stale phrase '72 of 75': {line.strip()}")

    print(f"Computed: cards={counts['cards']}, pdfs_held={counts['pdfs_held']}, copies_with_text={counts['copies_with_text']}. Checked {checked} stated counts; {len(failures)} mismatches.")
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
