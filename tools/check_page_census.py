#!/usr/bin/env python3
"""Check that fascicolo sheets agree with the page census.

Usage:
    python3 tools/check_page_census.py            # exit 0 if all agree
    python3 tools/check_page_census.py --check     # same, for CI
    python3 tools/check_page_census.py --census PATH --docs-dir DIR

Reads docs/reports/page-census.md, extracts the fascicolo -> pages-held
mapping from its table, then verifies that every fascicolo listed in the
census has a structured card (docs/data/fascicoli/NN.json) whose
pages_printed field matches, and that every fascicolo sheet
(docs/data/fascicoli/NN.md) whose "Pages held" line is present matches
the census.
"""
import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_CENSUS = ROOT / "docs" / "reports" / "page-census.md"
DEFAULT_DOCS = ROOT / "docs"


def _norm(pages):
    """Normalize a page range string: strip leading zeros from each number."""
    parts = pages.split("-")
    return "-".join(str(int(p)) for p in parts if p.strip().isdigit())


def parse_census(text):
    """Return dict fascicolo_int -> pages_held_string."""
    result = {}
    in_table = False
    for line in text.splitlines():
        line = line.strip()
        if not line.startswith("|"):
            in_table = False
            continue
        cells = [c.strip() for c in line.strip("|").split("|")]
        if len(cells) < 2:
            continue
        # header row
        if cells[0].lower().startswith("fascicolo"):
            in_table = True
            continue
        if cells[0].startswith("---") or cells[0].startswith(":"):
            continue
        if not in_table:
            continue
        try:
            fasc = int(cells[0])
        except ValueError:
            continue
        pages = cells[1]
        if pages and pages != "Pages held":
            result[fasc] = pages
    return result


def check(census_path, docs_dir):
    text = Path(census_path).read_text(encoding="utf-8")
    census = parse_census(text)
    errors = []
    # Check every fascicolo in the census has a JSON card with matching pages.
    for fasc, pages in sorted(census.items()):
        json_path = Path(docs_dir) / "data" / "fascicoli" / f"{fasc:02d}.json"
        if not json_path.exists():
            errors.append(f"fascicolo {fasc}: no structured card ({json_path})")
            continue
        data = json.loads(json_path.read_text(encoding="utf-8"))
        json_pages = data.get("pages_printed", "")
        if _norm(json_pages) != _norm(pages):
            errors.append(
                f"fascicolo {fasc}: census says {pages!r}, "
                f"card says {json_pages!r}")
    # Check every .md sheet that states "Pages held" matches the census.
    sheets_dir = Path(docs_dir) / "data" / "fascicoli"
    for md_path in sorted(sheets_dir.glob("*.md")):
        m = re.match(r"(\d+)\.md", md_path.name)
        if not m:
            continue
        fasc = int(m.group(1))
        if fasc not in census:
            errors.append(
                f"fascicolo {fasc}: sheet exists but fascicolo not in census")
            continue
        sheet_text = md_path.read_text(encoding="utf-8")
        for line in sheet_text.splitlines():
            m2 = re.search(r"Pages held:\s*(\S+)", line)
            if m2:
                sheet_pages = m2.group(1).rstrip(".")
                if _norm(sheet_pages) != _norm(census[fasc]):
                    errors.append(
                        f"fascicolo {fasc}: census says {census[fasc]!r}, "
                        f"sheet says {sheet_pages!r}")
    return errors, census


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    parser.add_argument("--census", type=Path, default=DEFAULT_CENSUS)
    parser.add_argument("--docs-dir", type=Path, default=DEFAULT_DOCS)
    args = parser.parse_args()

    errors, census = check(args.census, args.docs_dir)
    if errors:
        for e in errors:
            print(e, file=sys.stderr)
        sys.exit(1)
    print(f"page census agrees with {len(census)} fascicoli")
    return 0


if __name__ == "__main__":
    main()
