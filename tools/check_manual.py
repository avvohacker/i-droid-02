#!/usr/bin/env python3
"""Check docs/manual.md.

Usage:
    python3 tools/check_manual.py

Fails if the manual contains a numeric token that does not already appear
in the corpus (docs/ and measurements/). This prevents the manual from
introducing data that is not grounded in the corpus.
"""

import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MANUAL = ROOT / "docs" / "manual.md"

NUM_RE = re.compile(r"\b\d+(?:[.,]\d+)?\b")


def numbers_in(text):
    return set(NUM_RE.findall(text))


def main():
    if not MANUAL.exists():
        print("docs/manual.md is missing", file=sys.stderr)
        sys.exit(1)

    manual_numbers = numbers_in(MANUAL.read_text(encoding="utf-8"))

    allowed = set()
    for base in (ROOT / "docs", ROOT / "measurements"):
        if not base.exists():
            continue
        for path in base.rglob("*"):
            if not path.is_file():
                continue
            if path == MANUAL:
                continue
            try:
                text = path.read_text(encoding="utf-8")
            except (UnicodeDecodeError, OSError):
                continue
            allowed |= numbers_in(text)

    missing = sorted(manual_numbers - allowed, key=lambda x: (len(x), x))
    if missing:
        print("Numbers in docs/manual.md not found in the corpus:", file=sys.stderr)
        for value in missing:
            print(f"  {value}", file=sys.stderr)
        sys.exit(1)
    print(f"manual.md is grounded ({len(manual_numbers)} distinct numbers checked)")


if __name__ == "__main__":
    main()
