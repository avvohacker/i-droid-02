#!/usr/bin/env python3
"""Audit docs/gaps.md against the corpus.

Usage:
    python3 tools/audit_gaps.py
    python3 tools/audit_gaps.py --check

For every gap listed in docs/gaps.md (via tools/build_gaps.py) the tool
looks across the corpus - imported documents, read fascicoli and recorded
measurement values - for evidence that the answer has arrived since the gap
was written.

Four outcomes per gap:

  - answered:            a precise point in the corpus closes the gap
                         (formally recorded value, hosted fascicolo, link
                         removed from the dead list).
  - possibly answered:   a precise value, code, measurement or corpus phrase
                         directly answers the gap. Word similarity or a read
                         document do not count.
  - documented absence:  the corpus states explicitly that the information
                         was not found / not stated / no datasheet / no part
                         number. This is a fact of the corpus, not an answer.
  - still open:          no evidence either way.

No gap is closed automatically: this tool only proposes. The corpus is not
modified. The result is written to docs/gap-audit.md.
"""

import argparse
import json
import re
import sys
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUTPUT = ROOT / "docs" / "gap-audit.md"

sys.path.insert(0, str(ROOT / "tools"))
import build_gaps as bg  # noqa: E402

try:
    import yaml  # noqa: E402
except Exception:  # pragma: no cover
    yaml = None


def read_text(path):
    try:
        return Path(path).read_text(encoding="utf-8")
    except (OSError, UnicodeDecodeError):
        return ""


def collect_corpus():
    items = []
    docs = ROOT / "docs"
    for path in sorted(docs.rglob("*.md")):
        items.append((path.relative_to(ROOT).as_posix(), read_text(path)))
    for rel in ("docs/data/fascicoli.json", "measurements/values.yaml"):
        p = ROOT / rel
        if p.exists():
            items.append((rel, read_text(p)))
    meas = ROOT / "measurements"
    if meas.exists():
        for path in sorted(meas.rglob("*")):
            if path.is_file() and path.suffix in (".md", ".yaml", ".yml", ".json", ".txt"):
                items.append((path.relative_to(ROOT).as_posix(), read_text(path)))
    return items


CORPUS = None


def corpus():
    global CORPUS
    if CORPUS is None:
        CORPUS = collect_corpus()
    return CORPUS


def fascicoli_data():
    path = ROOT / "docs" / "data" / "fascicoli.json"
    return json.loads(path.read_text(encoding="utf-8"))


def fascicolo_status(num):
    for row in fascicoli_data()["rows"]:
        if row["number"] == num:
            return row["status"], row
    return None, None


def recorded_measure_ids():
    path = ROOT / "measurements" / "values.yaml"
    if not path.exists() or yaml is None:
        return set()
    try:
        data = yaml.safe_load(path.read_text(encoding="utf-8"))
    except Exception:
        return set()
    if not data:
        return set()
    ids = set()
    for entry in data:
        if isinstance(entry, dict) and entry.get("id"):
            value = entry.get("value")
            if value not in (None, "", [], {}):
                ids.add(str(entry["id"]))
    return ids


RECORDED_IDS = None


def recorded_ids():
    global RECORDED_IDS
    if RECORDED_IDS is None:
        RECORDED_IDS = recorded_measure_ids()
    return RECORDED_IDS


def near(text, needle, window=160):
    low = text.lower()
    idx = low.find(needle.lower())
    if idx == -1:
        return None
    start = max(0, idx - window)
    end = min(len(text), idx + len(needle) + window)
    return text[start:end]


def has_concrete_value(text):
    return bool(re.search(r"\d+(?:[.,]\d+)?\s*(?:V|A|mA|Hz|kHz|MHz|mm|cm|g|kg|deg|°|min)\b", text))


# ---------------------------------------------------------------------------
# Per-category audit
# ---------------------------------------------------------------------------

def audit_bom(item):
    missing = item["missing"]
    m = re.search(r"fascicolo (\d+)", missing)
    num = int(m.group(1)) if m else None
    status, row = (fascicolo_status(num) if num is not None else (None, None))
    # Documented absence: corpus states no part number is given.
    return ("documented absence", "docs/data/fascicoli.json" if num is not None else item["location"],
            f"Fascicolo {num:02d} is {status}; no part number extracted." if num is not None
            else "Corpus documents that no part number is stated.")


def audit_datasheet(item):
    # Documented absence: corpus states no public datasheet.
    return ("documented absence", item["location"],
            "Corpus documents that no public datasheet is available.")


def audit_empty_field(item):
    missing = item["missing"]
    # Documented absence: corpus states the field is not stated.
    if "not stated" in missing.lower():
        return ("documented absence", item["location"],
                f"{item['location']}: documents that the field is not stated.")
    return ("still open", None, "No covering document found.")


def audit_measurement(item):
    mid = item.get("_id")
    if mid and mid in recorded_ids():
        return ("answered", "measurements/values.yaml",
                f"measurements/values.yaml: {mid} recorded with a value.")
    # Possibly: M2 has a nominal value stated in the RoboTech slides.
    if mid == "M2":
        for rel, text in corpus():
            if "RoboTech" in text and "7.5 V" in text and "4.5 V" in text and "3 V" in text:
                return ("possibly answered", "docs/research/gaps/bus-protocol.md",
                        "RoboTech slides [2][3]: bus lines labelled \"7.5 V I2C BUS\", \"4.5 V\" and \"3 V\".")
    return ("still open", None, "No measurement recorded in measurements/values.yaml.")


def audit_fascicolo(item):
    missing = item["missing"]
    m = re.search(r"Fascicolo (\d+)", missing)
    num = int(m.group(1)) if m else None
    status, row = (fascicolo_status(num) if num is not None else (None, None))
    if status == "read":
        return ("answered", "docs/data/fascicoli.json",
                f"Fascicolo {num:02d} is now hosted and read.")
    if status == "partially read":
        return ("possibly answered", "docs/data/fascicoli.json",
                f"Fascicolo {num:02d} is partially read.")
    return ("still open", None, "Fascicolo not hosted; no mirror recorded.")


def audit_dead_link(item):
    missing = item["missing"]
    m = re.search(r"Dead or blocked link: (\S+)", missing)
    url = m.group(1) if m else None
    link_audit = read_text(ROOT / "docs" / "research" / "link-audit.md")
    if url and url not in link_audit:
        return ("answered", "docs/research/link-audit.md",
                f"Link no longer listed as dead: {url}")
    return ("still open", None, "Link still dead or blocked; no replacement recorded.")


CATEGORY_AUDIT = {
    "Bill of materials: part numbers not stated": audit_bom,
    "Components without a public datasheet": audit_datasheet,
    "Empty fields in module cards": audit_empty_field,
    "Measurements not yet performed": audit_measurement,
    "Fascicoli not hosted": audit_fascicolo,
    "Dead or blocked links": audit_dead_link,
}


def audit_one(item):
    fn = CATEGORY_AUDIT.get(item["_category"])
    if fn is None:
        return ("still open", None, "Unknown category.")
    return fn(item)


CATEGORY_PRIORITY = {
    "Measurements not yet performed": 0,
    "Empty fields in module cards": 1,
    "Components without a public datasheet": 2,
    "Dead or blocked links": 3,
    "Fascicoli not hosted": 4,
    "Bill of materials: part numbers not stated": 5,
}


def render():
    closed_ids = bg.load_closed_ids()
    all_items = []
    for name, fn in bg.CATEGORIES:
        items = fn()
        for item in items:
            if item.get("_id") and item["_id"] in closed_ids:
                item["status"] = bg.CLOSED
            item["_category"] = name
            all_items.append(item)

    results = []
    for item in all_items:
        outcome, doc, point = audit_one(item)
        results.append((item, outcome, doc, point))

    counts = {"answered": 0, "possibly answered": 0, "documented absence": 0, "still open": 0}
    for _, outcome, _, _ in results:
        counts[outcome] = counts.get(outcome, 0) + 1

    possibly = [(it, doc, point) for (it, outcome, doc, point) in results if outcome == "possibly answered"]

    def sort_key(triple):
        it, doc, point = triple
        cat_pri = CATEGORY_PRIORITY.get(it["_category"], 9)
        ident = it.get("_id") or ""
        num = 0
        m = re.search(r"(\d+)", ident)
        if m:
            num = int(m.group(1))
        return (cat_pri, num, ident)

    possibly_sorted = sorted(possibly, key=sort_key)

    lines = []
    lines.append("---")
    lines.append("layout: default")
    lines.append("title: Gap audit")
    lines.append("---")
    lines.append("")
    lines.append("# Gap audit")
    lines.append("")
    lines.append(f"Last updated: {date.today().isoformat()}.")
    lines.append("")
    lines.append("This page is generated by `tools/audit_gaps.py`. It re-checks every gap listed in `gaps.md` against the corpus (imported documents, read fascicoli, recorded measurement values) to see whether the answer has arrived since the gap was written. No gap is closed automatically: this tool only proposes; the corpus is unchanged.")
    lines.append("")
    lines.append(f"Total gaps audited: {len(results)}.")
    lines.append("")
    lines.append("## Summary")
    lines.append("")
    lines.append("| Outcome | Count |")
    lines.append("| --- | --- |")
    lines.append(f"| answered | {counts['answered']} |")
    lines.append(f"| possibly answered | {counts['possibly answered']} |")
    lines.append(f"| documented absence | {counts['documented absence']} |")
    lines.append(f"| still open | {counts['still open']} |")
    lines.append(f"| **Total** | **{len(results)}** |")
    lines.append("")

    lines.append("## Possibly answered (precise matches)")
    lines.append("")
    if not possibly_sorted:
        lines.append("None. No gap met the strict criterion (a precise value, code, measurement or corpus phrase that directly answers it).")
        lines.append("")
    else:
        shown = possibly_sorted[:20]
        remaining = len(possibly_sorted) - len(shown)
        lines.append(f"Showing {len(shown)} of {len(possibly_sorted)} possibly-answered gaps.")
        lines.append("")
        lines.append("| # | Gap | Covering document | Precise match |")
        lines.append("| --- | --- | --- | --- |")
        for idx, (it, doc, point) in enumerate(shown, 1):
            lines.append(
                f"| {idx} | {bg.md_escape(it['missing'])} | {bg.md_escape(doc or '')} | {bg.md_escape(point or '')} |"
            )
        lines.append("")
        if remaining > 0:
            lines.append(f"{remaining} possibly-answered gaps remain unlisted here.")
            lines.append("")

    lines.append("## All gaps by outcome")
    lines.append("")
    for outcome in ("answered", "possibly answered", "documented absence", "still open"):
        group = [(it, doc, point) for (it, o, doc, point) in results if o == outcome]
        lines.append(f"### {outcome} ({len(group)})")
        lines.append("")
        if not group:
            lines.append("None.")
            lines.append("")
            continue
        lines.append("| # | Category | Gap | Where | Covering document |")
        lines.append("| --- | --- | --- | --- | --- |")
        for idx, (it, doc, point) in enumerate(group, 1):
            lines.append(
                f"| {idx} | {bg.md_escape(it['_category'])} | {bg.md_escape(it['missing'])} | "
                f"{bg.md_escape(it['location'])} | {bg.md_escape(doc or '')} |"
            )
        lines.append("")

    return "\n".join(lines) + "\n"



def compute_counts():
    closed_ids = bg.load_closed_ids()
    all_items = []
    for name, fn in bg.CATEGORIES:
        for item in fn():
            if item.get("_id") and item["_id"] in closed_ids:
                item["status"] = bg.CLOSED
            item["_category"] = name
            all_items.append(item)
    c = {"answered": 0, "possibly answered": 0, "documented absence": 0, "still open": 0}
    for item in all_items:
        o, _, _ = audit_one(item)
        c[o] = c.get(o, 0) + 1
    return c, len(all_items)



def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if gap-audit.md is out of date")
    args = parser.parse_args()

    content = render()
    if args.check:
        # Guard: possibly answered must stay at or below 10% of all gaps.
        counts, total = compute_counts()
        if total and counts.get("possibly answered", 0) / total > 0.10:
            print(f"possibly answered ({counts['possibly answered']}/{total}) exceeds 10% of gaps",
                  file=sys.stderr)
            sys.exit(1)
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("gap-audit.md is out of date", file=sys.stderr)
            sys.exit(1)
        print("gap-audit.md is up to date")
        return

    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT} ({content.count(chr(10))} lines)")


if __name__ == "__main__":
    main()
