#!/usr/bin/env python3
"""Verify that slide citations name the slide number.

Usage:
    python3 tools/check_slide_citations.py
    python3 tools/check_slide_citations.py --check

A citation that points at the held RoboTech slides (the pattern
"RoboTech slides [2][3]" together with "held file") must give the slide
number it rests on, not "[2][3]" alone. This is the hole that let wrong
sentences through: a sentence that cites the slides must cite the slide
by number (and the page in the held PDF).
"""
import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"

SLIDE_RE = re.compile(r"RoboTech slides \[2\]\[3\]")
SLIDE_NUMBER_RE = re.compile(r"slides?\s+\d")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero on failure")
    args = parser.parse_args()

    failures = []
    for path in sorted(DOCS.rglob("*.md")):
        rel = path.relative_to(DOCS).as_posix()
        for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if not SLIDE_RE.search(line):
                continue
            if "held file" not in line:
                continue
            if not SLIDE_NUMBER_RE.search(line):
                failures.append(f"{rel}:{lineno}: slide citation without slide number: {line.strip()}")

    print(f"Checked slide citations; {len(failures)} without a slide number.")
    if failures:
        for failure in failures:
            print(failure)
        if args.check:
            sys.exit(1)
        return
    if args.check:
        print("slide citations name a slide number")


if __name__ == "__main__":
    main()
