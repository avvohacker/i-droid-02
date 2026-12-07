#!/usr/bin/env python3
"""Verify measures shared between JSON files and Markdown tables.

Usage:
    python3 tools/verify_measures.py
    python3 tools/verify_measures.py --check

Reads measures from docs/research/hardware/*.json when that directory exists,
otherwise from docs/data/fascicoli/*.json. Each JSON measure is expected to
carry "value", "unit" and "page" (and, for fascicolo files, "fascicolo" is
taken from the file name). Markdown tables are scanned for rows that declare
a value, a unit and a page; a table may also carry a fascicolo column.

Both directions are checked when at least one such table exists:
  * every measure cited in a table must exist in the JSON with the same
    value, unit and page (and fascicolo when the table names one);
  * every measure in the JSON must appear in at least one table.

The script exits with status 1 when a mismatch is found.
"""

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
JSON_DIRS = [DOCS / "research" / "hardware", DOCS / "data" / "fascicoli"]


def json_measures():
    measures = []
    for directory in JSON_DIRS:
        if not directory.exists():
            continue
        for path in sorted(directory.glob("*.json")):
            try:
                data = json.loads(path.read_text(encoding="utf-8"))
            except (OSError, json.JSONDecodeError):
                continue
            if not isinstance(data, dict):
                continue
            fascicolo = data.get("fascicolo")
            if fascicolo is None:
                match = re.fullmatch(r"(\d+)", path.stem)
                fascicolo = int(match.group(1)) if match else None
            for item in data.get("measurements", []) or []:
                if not isinstance(item, dict):
                    continue
                measures.append({
                    "value": str(item.get("value", "")).strip(),
                    "unit": str(item.get("unit", "")).strip(),
                    "page": item.get("page"),
                    "fascicolo": fascicolo,
                    "source": path.relative_to(DOCS).as_posix(),
                })
        # Stop at the first directory that exists and yielded measures.
        if measures:
            break
    return measures


def markdown_tables():
    tables = []
    for path in sorted(DOCS.rglob("*.md")):
        lines = path.read_text(encoding="utf-8").splitlines()
        block = []
        for line in lines + [""]:
            if line.strip().startswith("|"):
                block.append(line)
            else:
                if len(block) >= 2:
                    tables.append((path, block))
                block = []
    return tables


def split_cells(line):
    return [cell.strip() for cell in line.strip().strip("|").split("|")]


def parse_table(path, block):
    if len(block) < 3:
        return []
    header = split_cells(block[0])
    separator = split_cells(block[1])
    if not all(re.fullmatch(r":?-{3,}:?", cell) for cell in separator if cell):
        return []
    lower = [h.lower() for h in header]
    value_idx = next((i for i, h in enumerate(lower) if "value" in h or "valore" in h), None)
    unit_idx = next((i for i, h in enumerate(lower) if "unit" in h or "unità" in h or "unita" in h), None)
    page_idx = next((i for i, h in enumerate(lower) if "page" in h or "pagina" in h), None)
    fascicolo_idx = next((i for i, h in enumerate(lower) if "fascicolo" in h), None)
    if value_idx is None or unit_idx is None or page_idx is None:
        return []
    rows = []
    for line in block[2:]:
        cells = split_cells(line)
        if len(cells) != len(header):
            continue
        try:
            page = int(cells[page_idx])
        except (ValueError, IndexError):
            continue
        fascicolo = None
        if fascicolo_idx is not None:
            try:
                fascicolo = int(cells[fascicolo_idx])
            except (ValueError, IndexError):
                fascicolo = None
        rows.append({
            "value": cells[value_idx].strip(),
            "unit": cells[unit_idx].strip(),
            "page": page,
            "fascicolo": fascicolo,
            "file": path.relative_to(DOCS).as_posix(),
        })
    return rows


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if a measure does not match")
    args = parser.parse_args()

    measures = json_measures()
    cited = []
    for path, block in markdown_tables():
        cited.extend(parse_table(path, block))

    failures = []

    # Forward: every cited measure must exist in the JSON.
    for row in cited:
        matches = [
            m for m in measures
            if m["value"] == row["value"]
            and m["unit"] == row["unit"]
            and m["page"] == row["page"]
            and (row["fascicolo"] is None or m["fascicolo"] == row["fascicolo"])
        ]
        if not matches:
            failures.append(
                f"{row['file']}: cited measure {row['value']} {row['unit']} on page {row['page']} "
                f"is not present in the JSON measures"
            )

    # Reverse: every JSON measure must appear in at least one table, but only
    # when at least one table with measure columns exists.
    if cited:
        for measure in measures:
            matches = [
                row for row in cited
                if row["value"] == measure["value"]
                and row["unit"] == measure["unit"]
                and row["page"] == measure["page"]
                and (row["fascicolo"] is None or row["fascicolo"] == measure["fascicolo"])
            ]
            if not matches:
                failures.append(
                    f"{measure['source']}: measure {measure['value']} {measure['unit']} on page {measure['page']} "
                    f"is not cited in any Markdown table"
                )

    print(f"Compared {len(cited)} cited measures against {len(measures)} JSON measures; {len(failures)} discrepancies.")
    if failures:
        for failure in failures:
            print(failure)
        if args.check:
            sys.exit(1)
        return
    if args.check:
        print("measures are consistent")

if __name__ == "__main__":
    main()