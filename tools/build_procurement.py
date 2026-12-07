#!/usr/bin/env python3
"""Generate docs/procurement.md.

Usage:
    python3 tools/build_procurement.py
    python3 tools/build_procurement.py --check

Every row in the bill of materials (docs/research/bom.md) that carries at
least one documented sourcing constraint becomes one procurement row.
Components known only by name go to the "Not enough to source" section.
No part number is invented and no commercial recommendation is made.
"""

import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
BOM = ROOT / "docs" / "research" / "bom.md"
OUTPUT = ROOT / "docs" / "procurement.md"

WORD_TO_NUM = {
    "one": 1, "two": 2, "three": 3, "four": 4, "five": 5,
    "six": 6, "seven": 7, "eight": 8, "nine": 9, "ten": 10,
    "eleven": 11, "twelve": 12, "thirteen": 13, "fourteen": 14,
    "fifteen": 15, "sixteen": 16, "seventeen": 17, "eighteen": 18,
    "nineteen": 19, "twenty": 20,
}


def md_escape(text):
    return text.replace("|", "\\|").replace("\n", " ").strip()


def parse_bom_rows():
    lines = BOM.read_text(encoding="utf-8").splitlines()
    in_bom = False
    rows = []
    for line in lines:
        if line.startswith("## Bill of materials"):
            in_bom = True
            continue
        if in_bom and (line.startswith("## Components by phase") or line.startswith("## Discrepancies")):
            break
        if not (in_bom and line.strip().startswith("|") and "---" not in line):
            continue
        cols = [c.strip() for c in line.strip().strip("|").split("|")]
        if len(cols) < 5:
            continue
        if cols[0] == "Component (as stated)":
            continue
        rows.append({
            "component": cols[0],
            "fascicolo": cols[3],
        })
    return rows


GENERIC = {
    "temperature sensor": {
        "cls": "Temperature sensor (level L2: National/TI LM35 or equivalent)",
        "constraints": [
            "analog output 10 mV per degree C; 4-30 V supply; -55 to +150 C range; under 60 uA drain (level L2, [2][3])",
        ],
        "missing": [],
    },
    "liquid crystal display": {
        "cls": "16x2 character LCD module (level L2: Xiamen Ocular GDM1602H or equivalent)",
        "constraints": [
            "16x2 character LCD (level L2, [2][3])",
            "HD44780-compatible interface (functional substitute criterion, level L2, [2][3])",
        ],
        "missing": [
            "pinout and supply voltage not stated in the fascicoli; verify before replacement (level L2, [2][3])",
        ],
    },
    "cmos camera": {
        "cls": "VGA CMOS camera module (level L2: Sino-Pro SP2030x / Pixel Plus P02030NC or equivalent)",
        "constraints": [
            "VGA CMOS sensor (level L2, [2][3])",
            "parallel digital output compatible with the i.MXL video port (level L2, [2][3])",
            "2.5-3.3 V I/O (level L2, [2][3])",
        ],
        "missing": [
            "pinout and clock not stated (level L2, [2][3])",
        ],
    },
    "ultrasonic receiver": {
        "cls": "40 kHz ultrasonic transducer (level L2: ChinaSound CUR10G1A-40 / CUT10G1A-40 or equivalent)",
        "constraints": [
            "40 kHz (level L2, [2][3])",
            "9.9 x 6.0 mm (level L2, [2][3])",
            "260-1000 mm range (level L2, [2][3])",
            "55 degree beam (level L2, [2][3])",
        ],
        "missing": [
            "no public datasheet found; electrical interface and drive circuit not stated (level L2, [2][3])",
        ],
    },
}


def wire_count(comp):
    m = re.search(r"(\w+)-wire", comp, re.IGNORECASE)
    if not m:
        return None
    word = m.group(1).lower()
    if word.isdigit():
        return int(word)
    return WORD_TO_NUM.get(word)


def analyze(row):
    comp = row["component"]
    constraints = []
    missing = []
    cls = None

    # quantity
    qm = re.match(r"^(\d+)\s+(.*)$", comp)
    qty = int(qm.group(1)) if qm else 1
    base = qm.group(2) if qm else comp

    # generic component mapping
    low = base.lower()
    for key, info in GENERIC.items():
        if key in low:
            cls = info["cls"]
            constraints.extend(info["constraints"])
            missing.extend(info["missing"])
            break

    # screw dimensions
    dims = re.findall(r"(\d+(?:\.\d+)?)\s*x\s*(\d+(?:\.\d+)?)\s*mm", comp, re.IGNORECASE)
    if dims:
        if cls is None:
            cls = "Metric screw (class by diameter and length)"
        for d, l in dims:
            constraints.append(f"screw, {d} mm diameter x {l} mm length (as stated, [23])")
        missing.append("head type, thread pitch, material, plating and strength class not stated in the fascicoli ([23])")

    # resistor values
    rvals = re.findall(r"(\d+(?:\.\d+)?)\s*(kΩ|Ω|mΩ)", comp, re.IGNORECASE)
    if rvals:
        if cls is None:
            cls = "Resistor (class by value)"
        for val, unit in rvals:
            constraints.append(f"resistor, {val} {unit} (as stated, [23])")
        missing.append("power rating, tolerance, temperature coefficient and package not stated ([23])")

    # wire counts
    wc = wire_count(comp)
    if wc is not None:
        if cls is None:
            cls = "Multi-conductor cable (class by conductor count)"
        constraints.append(f"cable with {wc} conductors (as stated, [23])")
        missing.append("conductor gauge, insulation type, length and connector not stated ([23])")

    # other stated dimensions (generic)
    other_dims = re.findall(r"(\d+(?:\.\d+)?)\s*x\s*(\d+(?:\.\d+)?)\s*mm", comp, re.IGNORECASE)
    # already handled above

    if cls is None and constraints:
        cls = "Component with a documented dimensional constraint"

    # de-duplicate missing
    seen = set()
    uniq_missing = []
    for m in missing:
        if m not in seen:
            seen.add(m)
            uniq_missing.append(m)

    has_constraint = len(constraints) > 0
    return {
        "component": comp,
        "qty": qty,
        "fascicolo": row["fascicolo"],
        "cls": cls,
        "constraints": constraints,
        "missing": uniq_missing,
        "has_constraint": has_constraint,
    }


def render(rows):
    analyzed = [analyze(r) for r in rows]
    sourced = [a for a in analyzed if a["has_constraint"]]
    not_enough = [a for a in analyzed if not a["has_constraint"]]
    complete = [a for a in sourced if not a["missing"]]

    lines = []
    lines.append("---")
    lines.append("layout: default")
    lines.append("title: Procurement")
    lines.append("---")
    lines.append("")
    lines.append("# Procurement: sourcing from the corpus")
    lines.append("")
    lines.append("This page is generated by `tools/build_procurement.py` from `docs/research/bom.md`. It lists every component of the bill of materials that carries at least one documented sourcing constraint, with the class of component to look for and the data that is still missing. No part number is invented and no commercial recommendation is made: the \"what to look for\" column is a class, not a product code.")
    lines.append("")
    lines.append("Source level is L1 (De Agostini fascicoli, [23]) for every bill-of-materials row; level L2 (RoboTech slides, [2][3]) constraints are marked where they are used.")
    lines.append("")
    lines.append("## Summary")
    lines.append("")
    lines.append(f"- Bill of materials rows read: {len(rows)}.")
    lines.append(f"- Rows with at least one documented constraint: {len(sourced)}.")
    lines.append(f"- Rows with a complete documented specification (no missing data): {len(complete)}.")
    lines.append(f"- Rows with a partial specification (some data missing): {len(sourced) - len(complete)}.")
    lines.append(f"- Rows with not enough to source (no documented constraint): {len(not_enough)}.")
    lines.append("")
    lines.append("## Procurement rows")
    lines.append("")
    lines.append("| Component (as stated in the bill of materials) | Qty | Fascicolo | What to look for | Documented constraints | Missing to source |")
    lines.append("|---|---|---|---|---|---|")
    for a in sourced:
        what = a["cls"] or ""
        if a["missing"]:
            what = what + " (partial)"
        constraints = "; ".join(a["constraints"]) if a["constraints"] else ""
        missing = "; ".join(a["missing"]) if a["missing"] else "none documented as missing"
        lines.append(
            f"| {md_escape(a['component'])} | {a['qty']} | {a['fascicolo']} | "
            f"{md_escape(what)} | {md_escape(constraints)} | {md_escape(missing)} |"
        )
    lines.append("")
    lines.append("## Not enough to source")
    lines.append("")
    lines.append("These components are named in the bill of materials but carry no documented dimensional, electrical or material constraint beyond their name. They cannot be sourced from this corpus alone; measure or identify them on the physical unit first.")
    lines.append("")
    lines.append(f"Count: {len(not_enough)}.")
    lines.append("")
    if not_enough:
        lines.append("| Component (as stated) | Fascicolo |")
        lines.append("|---|---|")
        for a in not_enough:
            lines.append(f"| {md_escape(a['component'])} | {a['fascicolo']} |")
        lines.append("")
    lines.append("## Cross-reference")
    lines.append("")
    lines.append("- [Bill of materials](research/bom.html) for the full list of 300 rows.")
    lines.append("- [Replacements for aged parts](repairs/replacements.html) for selection criteria on capacitors, cells, motors, belts, microphones, connectors and rubber parts.")
    lines.append("- [Modules index](hardware/modules/index.html) for the level L2 component identifications.")
    lines.append("- [Gaps](gaps.html) for the open gaps that block sourcing.")
    lines.append("")
    lines.append("All rights reserved.")
    lines.append("")
    return "\n".join(lines)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if procurement.md is out of date")
    args = parser.parse_args()

    content = render(parse_bom_rows())

    if args.check:
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("procurement.md is out of date", file=sys.stderr)
            sys.exit(1)
        print("procurement.md is up to date")
        return

    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT} ({content.count(chr(10))} lines)")


if __name__ == "__main__":
    main()
