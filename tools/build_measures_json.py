#!/usr/bin/env python3
"""Generate docs/measures.json, a flat list of every measure in the corpus.

Usage:
    python3 tools/build_measures_json.py
    python3 tools/build_measures_json.py --check
"""

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
OUTPUT = DOCS / "measures.json"
FASCICOLI = DOCS / "data" / "fascicoli"
DATASHEETS = DOCS / "data" / "datasheets"


def qualifier_from_context(context):
    low = (context or "").lower()
    if "typical" in low:
        return "typical"
    if "max" in low:
        return "max"
    if "min" in low:
        return "min"
    return ""


def load_measures():
    measures = []
    # fascicoli
    for path in sorted(FASCICOLI.glob("*.json")):
        data = json.loads(path.read_text(encoding="utf-8"))
        n = data["fascicolo"]
        for idx, m in enumerate(data.get("measurements", []), 1):
            measures.append({
                "id": f"F{n:02d}-{idx:03d}",
                "sigla": f"fascicolo {n}",
                "grandezza": m.get("context", ""),
                "valore": m.get("value", ""),
                "unità": m.get("unit", ""),
                "source_key": m.get("source_key", f"fascicolo {n}"),
                "source_page": m.get("source_page", m.get("page")),
                "datasheet_key": m.get("datasheet_key"),
                "datasheet_page": m.get("datasheet_page"),
                "datasheet_value": m.get("datasheet_value"),
                "datasheet_unit": m.get("datasheet_unit"),
                "datasheet_verdict": m.get("datasheet_verdict"),
                "no_page_reason": m.get("no_page_reason"),
                "qualifier": qualifier_from_context(m.get("context", "")),
                "note": m.get("note"),
                "ours": m.get("ours"),
                "derived": m.get("derived"),
            })
    # datasheets
    for path in sorted(DATASHEETS.glob("*.json")):
        data = json.loads(path.read_text(encoding="utf-8"))
        sigla = data.get("sigle") or data.get("sigla") or path.stem.upper()
        for idx, m in enumerate(data.get("measurements", []), 1):
            measures.append({
                "id": f"{sigla}-{idx:03d}",
                "sigla": sigla,
                "grandezza": m.get("context", ""),
                "valore": m.get("value", ""),
                "unità": m.get("unit", ""),
                "source_key": m.get("source_key", sigla),
                "source_page": m.get("source_page", m.get("page")),
                "datasheet_key": m.get("datasheet_key"),
                "datasheet_page": m.get("datasheet_page"),
                "datasheet_value": m.get("datasheet_value"),
                "datasheet_unit": m.get("datasheet_unit"),
                "datasheet_verdict": m.get("datasheet_verdict"),
                "no_page_reason": m.get("no_page_reason"),
                "qualifier": qualifier_from_context(m.get("context", "")),
                "note": m.get("note"),
                "ours": m.get("ours"),
                "derived": m.get("derived"),
            })
    return measures


def render():
    return {"version": 1, "measures": load_measures()}


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true",
                        help="exit non-zero if measures.json is out of date")
    args = parser.parse_args()

    content = json.dumps(render(), indent=2, ensure_ascii=False) + "\n"
    if args.check:
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("measures.json is out of date", file=sys.stderr)
            sys.exit(1)
        print(f"measures.json is up to date ({len(json.loads(content)['measures'])} measures)")
        return
    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT} ({len(json.loads(content)['measures'])} measures)")


if __name__ == "__main__":
    main()
