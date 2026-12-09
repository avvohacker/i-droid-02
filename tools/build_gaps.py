#!/usr/bin/env python3
"""Generate docs/gaps.md.

Usage:
    python3 tools/build_gaps.py
    python3 tools/build_gaps.py --check

Every open gap in the corpus is listed with its location and a closure note.
No gap is invented: each entry is read from repository data.
"""

import argparse
import json
import re
import sys
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUTPUT = ROOT / "docs" / "gaps.md"

NEEDS_DECISION = "needs decision"
NEEDS_MEASUREMENT = "needs measurement"
NEEDS_SOURCE = "needs source"
CLOSED = "closed"


def md_escape(text):
    return text.replace("|", "\\|").replace("\n", " ").strip()


def classify_component(name):
    low = name.lower()
    if any(k in low for k in ("tool", "screwdriver", "tweezers", "torch", "cacciavite", "pinzette")):
        return "Hand tools"
    if any(k in low for k in ("screw", "vite", "bolt", "nut", "fastener")):
        return "Fasteners"
    if any(k in low for k in ("motor", "servo", "gear")):
        return "Motors and actuators"
    if any(k in low for k in ("sensor", "ultrasonic", "microphone", "mic", "touch")):
        return "Sensors"
    if any(k in low for k in ("cable", "wire", "connector", "plug")):
        return "Cables and connectors"
    if any(k in low for k in ("battery", "cell")):
        return "Power"
    if any(k in low for k in ("led", "lamp", "light")):
        return "Electronics and lighting"
    if any(k in low for k in ("resistor", "capacitor", "pcb", "board", "circuit")):
        return "Electronics"
    if any(k in low for k in ("plastic", "cover", "mask", "head", "ear", "box", "casing", "support", "body", "front", "rear", "left", "right", "part")):
        return "Plastic and mechanical parts"
    return "Other"


def bom_gaps():
    items = []
    path = ROOT / "docs" / "research" / "bom.md"
    lines = path.read_text(encoding="utf-8").splitlines()
    in_bom = False
    for line in lines:
        if line.startswith("## Bill of materials"):
            in_bom = True
            continue
        if in_bom and (line.startswith("## Components by phase") or line.startswith("## Discrepancies")):
            break
        if not (in_bom and line.strip().startswith("|") and "---" not in line):
            continue
        cols = [c.strip() for c in line.strip().strip("|").split("|")]
        if len(cols) < 4:
            continue
        if "not stated" not in cols[1].lower():
            continue
        component = cols[0]
        fascicolo = cols[3]
        items.append({
            "missing": f"Part number not stated for {component} (fascicolo {fascicolo}).",
            "location": "research/bom.md",
            "closure": "Identify the manufacturer part number from the module page or the physical component; if none exists, keep it recorded as not stated.",
            "status": NEEDS_SOURCE,
            "_type": classify_component(component),
        })
    return items


SOURCE_MARK_RE = re.compile(
    r"\s*\[fonte\]\([^)]*\)|\s+senza fonte(?=[\s.;,:)]|$)")


def strip_source_marks(text):
    """Remove `fonte` / `senza fonte` marks (tools/build_source_marks.py).

    Quoted lines are copied into generated pages at a different depth, so a
    relative register link such as `../../measures.json#...` would point
    outside `docs/`. The mark is generated on the source page only.
    """
    return SOURCE_MARK_RE.sub("", text)


def datasheet_gaps():
    items = []
    for path in sorted((ROOT / "docs" / "hardware").rglob("*.md")):
        for line in path.read_text(encoding="utf-8").splitlines():
            if "no public datasheet" not in line.lower():
                continue
            rel = path.relative_to(ROOT / "docs").as_posix()
            items.append({
                "missing": md_escape(strip_source_marks(line.strip().lstrip("- ").rstrip())),
                "location": rel,
                "closure": "Locate a public datasheet or measure the part on a real unit before choosing a substitute.",
                "status": NEEDS_SOURCE,
            })
    return items


MEASUREMENT_TERMS = ("pinout", "signal level", "voltage", "current", "tension", "connection", "interface", "chemistry", "dimensions", "size")
SOURCE_TERMS = ("mounting", "not described", "not stated in the slides", "not stated in the fascicoli", "function", "datasheet")


def empty_field_gaps():
    items = []
    for path in sorted((ROOT / "docs" / "hardware").rglob("*.md")):
        for lineno, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            low = line.lower()
            if "not stated" not in low:
                continue
            if "no fascicolo states a manufacturer part number" in low:
                continue
            if "part number" in low:
                continue
            rel = path.relative_to(ROOT / "docs").as_posix()
            text = strip_source_marks(line.strip().lstrip("- ").rstrip())
            has_measurement = any(term in low for term in MEASUREMENT_TERMS)
            has_source = any(term in low for term in SOURCE_TERMS)
            if has_measurement:
                status = NEEDS_MEASUREMENT
                closure = "Measure the value on a real unit and record it in repairs/measurement-sheet.md."
                if has_source:
                    text = text + " (ambiguous: classified as needs measurement)"
            else:
                status = NEEDS_SOURCE
                closure = "Locate the information in a source or on the physical unit."
            item = {
                "missing": md_escape(text),
                "location": rel,
                "closure": closure,
                "status": status,
            }
            if status == NEEDS_MEASUREMENT:
                item["_id"] = f"FIELD-{rel.replace('/', '-')}-{lineno}"
            items.append(item)
    return items


def measurement_gaps():
    items = []
    path = ROOT / "docs" / "repairs" / "measurement-plan.md"
    for line in path.read_text(encoding="utf-8").splitlines():
        m = re.match(r"^### (M\d+) - (.+)$", line.strip())
        if not m:
            continue
        mid, title = m.groups()
        items.append({
            "missing": f"{mid} - {title} has not been measured on a real unit.",
            "location": "repairs/measurement-plan.md",
            "closure": "Perform the measurement and record the value in measurements/values.yaml.",
            "status": NEEDS_MEASUREMENT,
            "_id": mid,
        })
    return items


def unread_fascicoli_gaps():
    items = []
    data = json.loads((ROOT / "docs" / "data" / "fascicoli.json").read_text(encoding="utf-8"))
    for row in data["rows"]:
        if row.get("status") == "read":
            continue
        items.append({
            "missing": f"Fascicolo {row['number']:02d} ({row['topic']}) is not hosted: status '{row['status']}'.",
            "location": "data/fascicoli.json, research/coverage.md, research/wanted.md",
            "closure": "Locate a copy or a mirror of the fascicolo and extract its component list.",
            "status": NEEDS_SOURCE,
        })
    return items


def dead_link_gaps():
    items = []
    path = ROOT / "docs" / "research" / "link-audit.md"
    lines = path.read_text(encoding="utf-8").splitlines()
    in_dead = False
    for line in lines:
        if line.startswith("## Dead or blocked"):
            in_dead = True
            continue
        if in_dead and line.startswith("## "):
            break
        if not (in_dead and line.strip().startswith("|") and "---" not in line):
            continue
        cols = [c.strip() for c in line.strip().strip("|").split("|")]
        if len(cols) < 2 or cols[0] == "URL":
            continue
        items.append({
            "missing": f"Dead or blocked link: {cols[0]} (HTTP {cols[1].replace('HTTP ', '')}).",
            "location": "research/link-audit.md",
            "closure": "Find a working mirror or replacement source, or mark the citation as unverifiable.",
            "status": NEEDS_SOURCE,
        })
    return items


CATEGORIES = [
    ("Bill of materials: part numbers not stated", bom_gaps),
    ("Components without a public datasheet", datasheet_gaps),
    ("Empty fields in module cards", empty_field_gaps),
    ("Measurements not yet performed", measurement_gaps),
    ("Fascicoli not hosted", unread_fascicoli_gaps),
    ("Dead or blocked links", dead_link_gaps),
]


def load_closed_ids(values_path=None):
    if values_path is None:
        values_path = ROOT / "measurements" / "values.yaml"
    values_path = Path(values_path)
    if not values_path.exists():
        return set()
    try:
        import yaml
        data = yaml.safe_load(values_path.read_text(encoding="utf-8"))
    except Exception:
        return set()
    if not data:
        return set()
    ids = set()
    for entry in data:
        if isinstance(entry, dict) and entry.get("id"):
            ids.add(str(entry["id"]))
    return ids


def render(values_path=None):
    closed_ids = load_closed_ids(values_path)
    all_items = []
    category_counts = []
    for name, fn in CATEGORIES:
        items = fn()
        for item in items:
            if item.get("_id") and item["_id"] in closed_ids:
                item["status"] = CLOSED
        category_counts.append((name, len(items)))
        for item in items:
            item["_category"] = name
            all_items.append(item)

    status_counts = {}
    for item in all_items:
        status_counts[item["status"]] = status_counts.get(item["status"], 0) + 1

    lines = []
    lines.append("---")
    lines.append("layout: default")
    lines.append("title: Gaps")
    lines.append("---")
    lines.append("")
    lines.append("# Gaps")
    lines.append("")
    lines.append(f"Last updated: {date.today().isoformat()}.")
    lines.append("")
    lines.append("This page is generated by `tools/build_gaps.py` from repository data. It lists every open gap in the corpus: what is missing, where it is recorded, and how it can be closed. No gap is invented here; each entry is read from a source file.")
    lines.append("")
    lines.append(f"Total open gaps: {len(all_items)}.")
    lines.append("")
    lines.append("## Summary by category")
    lines.append("")
    lines.append("| Category | Count |")
    lines.append("| --- | --- |")
    for name, count in category_counts:
        lines.append(f"| {name} | {count} |")
    lines.append(f"| **Total** | **{len(all_items)}** |")
    lines.append("")
    lines.append("## Summary by status")
    lines.append("")
    lines.append("| Status | Count |")
    lines.append("| --- | --- |")
    for status in (NEEDS_DECISION, NEEDS_MEASUREMENT, NEEDS_SOURCE, CLOSED):
        lines.append(f"| {status} | {status_counts.get(status, 0)} |")
    lines.append("")

    for name, _ in CATEGORIES:
        items = [i for i in all_items if i["_category"] == name]
        lines.append(f"## {name} ({len(items)})")
        lines.append("")
        if not items:
            lines.append("None.")
            lines.append("")
            continue
        if name.startswith("Bill of materials"):
            type_counts = {}
            for item in items:
                t = item.get("_type", "Other")
                type_counts[t] = type_counts.get(t, 0) + 1
            lines.append("Counts by component type (derived from the component name in research/bom.md):")
            lines.append("")
            lines.append("| Type | Count |")
            lines.append("| --- | --- |")
            for t in sorted(type_counts):
                lines.append(f"| {t} | {type_counts[t]} |")
            lines.append("")
        lines.append("| # | Missing | Where in the corpus | How to close | Status |")
        lines.append("| --- | --- | --- | --- | --- |")
        for idx, item in enumerate(items, 1):
            lines.append(
                f"| {idx} | {md_escape(item['missing'])} | {md_escape(item['location'])} | "
                f"{md_escape(item['closure'])} | {item['status']} |"
            )
        lines.append("")

    return "\n".join(lines) + "\n"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if gaps.md is out of date")
    parser.add_argument("--values", default=None, help="path to measurements/values.yaml")
    args = parser.parse_args()

    content = render(values_path=args.values)
    if args.check:
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("gaps.md is out of date", file=sys.stderr)
            sys.exit(1)
        print("gaps.md is up to date")
        return

    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT} ({content.count(chr(10))} lines)")


if __name__ == "__main__":
    main()
