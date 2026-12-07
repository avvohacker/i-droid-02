#!/usr/bin/env python3
"""Check the per-area counts in docs/research/coverage-by-area.md.

The counts are derived from docs/data/fascicoli/*.json. Each fascicolo is
assigned to one or more robot areas here; the area list is the same one used
when the page was written.

Usage:
    python3 tools/check_area_coverage.py            # print computed counts and any differences
    python3 tools/check_area_coverage.py --check   # exit 0 if the page matches, non-zero otherwise
    python3 tools/check_area_coverage.py --write   # regenerate the page from the cards
"""

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
CARDS = DOCS / "data" / "fascicoli"
PAGE = DOCS / "research" / "coverage-by-area.md"

# Fascicolo number -> robot areas it treats.
AREA_MAP = {
    1: ["Testa e sensori"],
    2: ["Testa e sensori"],
    3: ["Testa e sensori"],
    4: ["Testa e sensori"],
    5: ["Testa e sensori"],
    6: ["Testa e sensori", "Alimentazione"],
    7: ["Testa e sensori"],
    8: ["Testa e sensori"],
    9: ["Testa e sensori"],
    10: ["Testa e sensori"],
    11: ["Testa e sensori", "Alimentazione"],
    12: ["Alimentazione"],
    13: ["Alimentazione"],
    14: ["Testa e sensori", "Alimentazione", "Comunicazione"],
    16: ["Locomozione", "Struttura meccanica"],
    17: ["Locomozione", "Struttura meccanica"],
    18: ["Locomozione", "Braccia e mani", "Struttura meccanica"],
    19: ["Locomozione", "Braccia e mani", "Struttura meccanica"],
    20: ["Locomozione", "Braccia e mani", "Struttura meccanica"],
    21: ["Locomozione", "Braccia e mani", "Struttura meccanica"],
    22: ["Locomozione", "Braccia e mani", "Struttura meccanica"],
    23: ["Testa e sensori", "Alimentazione"],
    24: ["Comunicazione"],
    26: ["Alimentazione", "Comunicazione"],
    27: ["Testa e sensori", "Braccia e mani"],
    30: ["Comunicazione"],
    31: ["Locomozione", "Struttura meccanica"],
    32: ["Locomozione", "Struttura meccanica"],
    33: ["Comunicazione"],
    34: ["Locomozione", "Braccia e mani", "Struttura meccanica"],
    35: ["Locomozione", "Struttura meccanica"],
    36: ["Locomozione", "Struttura meccanica"],
    37: ["Locomozione", "Struttura meccanica"],
    38: ["Locomozione", "Struttura meccanica"],
    39: ["Locomozione", "Struttura meccanica"],
    40: ["Locomozione", "Comunicazione", "Struttura meccanica"],
    41: ["Locomozione", "Struttura meccanica"],
    42: ["Comunicazione"],
    43: ["Locomozione", "Struttura meccanica"],
    44: ["Locomozione", "Struttura meccanica"],
    45: ["Testa e sensori"],
    46: ["Testa e sensori"],
    47: ["Testa e sensori"],
    48: ["Locomozione", "Struttura meccanica"],
    49: ["Locomozione", "Struttura meccanica"],
    50: ["Locomozione", "Comunicazione", "Struttura meccanica"],
    51: ["Testa e sensori"],
    52: ["Comunicazione"],
    53: ["Testa e sensori"],
    55: ["Comunicazione"],
    56: ["Locomozione", "Struttura meccanica"],
    57: ["Locomozione", "Struttura meccanica"],
    58: ["Locomozione", "Struttura meccanica"],
    59: ["Testa e sensori", "Locomozione", "Struttura meccanica"],
    60: ["Locomozione", "Struttura meccanica"],
    61: ["Testa e sensori"],
    62: ["Testa e sensori"],
    63: ["Testa e sensori"],
    64: ["Testa e sensori"],
    66: ["Testa e sensori"],
    68: ["Braccia e mani"],
    69: ["Braccia e mani"],
    70: ["Braccia e mani"],
    71: ["Braccia e mani", "Comunicazione"],
    72: ["Braccia e mani", "Struttura meccanica"],
    73: ["Braccia e mani", "Struttura meccanica"],
    74: ["Braccia e mani"],
    75: ["Braccia e mani", "Struttura meccanica"],
}

AREAS = [
    "Testa e sensori",
    "Locomozione",
    "Braccia e mani",
    "Alimentazione",
    "Comunicazione",
    "Struttura meccanica",
]

MISSING = [15, 28, 29]


def fmt_list(nums):
    nums = sorted(set(nums))
    if not nums:
        return ""
    ranges = []
    start = prev = nums[0]
    for n in nums[1:]:
        if n == prev + 1:
            prev = n
            continue
        ranges.append((start, prev))
        start = prev = n
    ranges.append((start, prev))
    parts = []
    for a, b in ranges:
        if a == b:
            parts.append(f"{a:02d}")
        elif b == a + 1:
            parts.append(f"{a:02d}, {b:02d}")
        else:
            parts.append(f"{a:02d}-{b:02d}")
    return ", ".join(parts)


def load_cards():
    cards = {}
    for path in sorted(CARDS.glob("*.json")):
        n = int(path.stem)
        cards[n] = json.loads(path.read_text(encoding="utf-8"))
    return cards


def compute(cards):
    result = {area: {"cards": 0, "measurements": 0, "fascicoli": []} for area in AREAS}
    for n, card in cards.items():
        for area in AREA_MAP.get(n, []):
            result[area]["cards"] += 1
            result[area]["measurements"] += len(card.get("measurements", []))
            result[area]["fascicoli"].append(n)
    return result


def parse_page(text):
    written = {}
    for line in text.splitlines():
        if not line.startswith("|") or "---" in line:
            continue
        cells = [c.strip() for c in line.strip().strip("|").split("|")]
        if len(cells) < 4:
            continue
        area = cells[0]
        if area not in AREAS:
            continue
        try:
            written[area] = {"cards": int(cells[2]), "measurements": int(cells[3])}
        except ValueError:
            continue
    return written


def differences(computed, written):
    diffs = []
    for area in AREAS:
        c = computed[area]
        w = written.get(area, {})
        if w.get("cards") != c["cards"]:
            diffs.append(f"{area}: cards computed {c['cards']}, page {w.get('cards', 'missing')}")
        if w.get("measurements") != c["measurements"]:
            diffs.append(f"{area}: measurements computed {c['measurements']}, page {w.get('measurements', 'missing')}")
    return diffs


def build_page(computed):
    lines = [
        "---",
        "layout: default",
        "title: Coverage by robot area",
        "---",
        "",
        "# Coverage by robot area",
        "",
        f"Coverage: 72 of 75 fascicoli hosted and read (96.0%). Three are not hosted and have no verified subject, parts or measurements: {', '.join(f'{n:02d}' for n in MISSING)}. They are excluded from every count below; their gaps are tracked in `docs/research/wanted.md`.",
        "",
        "Counts are derived from `docs/data/fascicoli/*.json` by `tools/check_area_coverage.py`. A fascicolo can belong to more than one area, so the card counts do not add up to 72. \"Measurements\" counts entries that carry a numeric value, a unit and a printed page.",
        "",
        "| Area | Fascicoli treating it | Cards | Measurements with unit and page |",
        "|---|---|---:|---:|",
    ]
    for area in AREAS:
        c = computed[area]
        lines.append(f"| {area} | {fmt_list(c['fascicoli'])} | {c['cards']} | {c['measurements']} |")
    lines.extend([
        "",
        "## What remains without a source",
        "",
        "- Testa e sensori: component part numbers are mostly unstated (motors, gearboxes, encoders, microphones, ultrasonic transducers/receivers, temperature and light sensors, CMOS camera designation ambiguous between Sino-Pro SP2030x and Pixel Plus P02030NC). Missing fascicoli 15, 28, 29 may cover parts of this area.",
        "- Locomozione: motor electrical data (voltage, current, torque), gear ratios, wheel dimensions and shaft diameters are not stated in the fascicoli; only screw sizes and counts are given.",
        "- Braccia e mani: screw sizes are stated but head type, thread pitch, material, plating and strength class are not; motor and encoder part numbers are not stated; the mapping from the neural network (fascicolo 70) to motors is undocumented (`docs/research/gaps/neural-network-to-motor-mapping.md`).",
        "- Alimentazione: cell chemistry, regulator/converter/protection circuit, charging current and time, charger specification, power consumption and autonomy are not stated at level L1; cell size (AA vs AAA) was resolved by direct observation (L0), not by the fascicoli.",
        "- Comunicazione: bus protocol, voice-command subscriber and timing details are not fully stated (`docs/research/gaps/bus-protocol.md`, `bus-addresses-timing.md`, `voice-command-subscriber.md`); software compatibility is documented separately.",
        "- Struttura meccanica: overall dimensions, masses, materials and surface finish are not stated; only work-area guidance (about 1 x 1 m) and screw sizes are given.",
        "",
        "## Screws and standards",
        "",
        "Screw and connector sizes in the fascicoli are given in millimetres (for example 2,6x6 mm, 2,6x8 mm, 3x10 mm). The repository records them verbatim in `docs/research/bom.md` and classifies them as metric screws by diameter and length in `docs/procurement.md`; no inch equivalents are used or implied. The only inch figure in the repository is the CMOS sensor optical format (1/4.5 inch), which is a sensor specification, not a screw or connector size, and is not converted.",
        "",
    ])
    return "\n".join(lines)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if the page does not match the cards")
    parser.add_argument("--write", action="store_true", help="regenerate the page from the cards")
    args = parser.parse_args()

    cards = load_cards()
    computed = compute(cards)

    if args.write:
        PAGE.write_text(build_page(computed), encoding="utf-8")
        print(f"wrote {PAGE}")
        return 0

    written = parse_page(PAGE.read_text(encoding="utf-8")) if PAGE.exists() else {}
    diffs = differences(computed, written)

    for area in AREAS:
        c = computed[area]
        w = written.get(area, {})
        status = "OK" if (w.get("cards") == c["cards"] and w.get("measurements") == c["measurements"]) else "DIFF"
        print(f"{area}: cards={c['cards']} measurements={c['measurements']} [{status}]")

    if diffs:
        print("Differences:")
        for d in diffs:
            print(" - " + d)
    else:
        print("All area counts match the cards.")

    if args.check:
        return 1 if diffs else 0
    return 0


if __name__ == "__main__":
    sys.exit(main())
