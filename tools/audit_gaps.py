#!/usr/bin/env python3
"""Audit docs/gaps.md against the corpus.

Usage:
    python3 tools/audit_gaps.py
    python3 tools/audit_gaps.py --check

For every gap listed in docs/gaps.md (via tools/build_gaps.py) the tool
looks across the corpus - imported documents, read fascicoli and recorded
measurement values - for evidence that the answer has arrived since the gap
was written.

Three outcomes per gap:

  - answered:         a precise point in the corpus closes the gap.
  - possibly answered: a document covers the topic; a human must confirm.
  - still open:       no evidence found.

No gap is closed automatically: this tool only proposes. The corpus is not
modified. The result is written to docs/gap-audit.md.
"""

import argparse
import json
import re
import sys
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
        return path.read_text(encoding="utf-8")
    except (OSError, UnicodeDecodeError):
        return ""


def collect_corpus():
    """Return a list of (relative_path, text) for every corpus document."""
    items = []
    docs = ROOT / "docs"
    for path in sorted(docs.rglob("*.md")):
        items.append((path.relative_to(ROOT).as_posix(), read_text(path)))
    # Machine-readable data files that count as corpus.
    for rel in ("docs/data/fascicoli.json", "measurements/values.yaml"):
        p = ROOT / rel
        if p.exists():
            items.append((rel, read_text(p)))
    # Any other markdown/notes under measurements.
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
    """Return set of measure ids that have a recorded value in values.yaml."""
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
            # Consider it recorded only if a value field is present and non-empty.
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


def find_covering_doc(keywords, exclude_path=None):
    """Find the corpus document (other than exclude_path) with the most
    keyword hits. Returns relative path or None."""
    best = None
    best_score = 0
    low_keywords = [k.lower() for k in keywords if k]
    for rel, text in corpus():
        if exclude_path and rel == exclude_path:
            continue
        low = text.lower()
        score = sum(low.count(kw) for kw in low_keywords)
        if score > best_score:
            best_score = score
            best = rel
    if best_score == 0:
        return None
    return best


def has_concrete_value(text):
    """Heuristic: text contains a number with a unit, suggesting a recorded value."""
    return bool(re.search(r"\d+(?:[.,]\d+)?\s*(?:V|A|mA|Hz|kHz|MHz|mm|cm|g|kg|deg|°|min|s\b)", text))


# ---------------------------------------------------------------------------
# Per-category audit
# ---------------------------------------------------------------------------

def audit_bom(item):
    missing = item["missing"]
    m = re.search(r"fascicolo (\d+)", missing)
    num = int(m.group(1)) if m else None
    status, row = (fascicolo_status(num) if num is not None else (None, None))
    component = missing
    # strip prefix
    component = re.sub(r"^Part number not stated for ", "", component)
    component = re.sub(r" \(fascicolo \d+\)\.$", "", component).strip()
    # Possibly: fascicolo read or partially read.
    if status in ("read", "partially read"):
        covering = None
        if row and row.get("sections"):
            covering = row["sections"][0]
        if covering is None:
            covering = "docs/data/fascicoli.json"
        return ("possibly answered", covering,
                f"Fascicolo {num:02d} is {status}; part number may be in it but is not extracted.")
    return ("still open", None, "Source fascicolo not available; no part number recorded.")


def audit_datasheet(item):
    missing = item["missing"]
    # Extract a distinctive token from the missing line.
    tokens = []
    for tok in re.findall(r"[A-Za-z0-9][A-Za-z0-9+-]{3,}", missing):
        if tok.lower() not in ("public", "datasheet", "function", "status", "restoration", "functional", "substitute", "criterion"):
            tokens.append(tok)
    distinctive = tokens[:6]
    # Possibly: an imported document covers the component.
    covering = find_covering_doc(distinctive, exclude_path=item["location"])
    if covering is not None:
        return ("possibly answered", covering, f"{covering}: component discussed; datasheet may be there.")
    return ("still open", None, "No imported document covers this component.")


def audit_empty_field(item):
    missing = item["missing"]
    location = item["location"]
    # Determine module -> fascicolo. Most modules depend on fascicolo 14.
    # Use find_covering_doc on distinctive tokens.
    tokens = [t for t in re.findall(r"[A-Za-z]{4,}", missing) if t.lower() not in ("stated", "fascicoli", "slides", "ambiguous", "classified", "measurement")]
    distinctive = (tokens[:6] if tokens else [location])
    # Possibly: covering document exists (fascicolo 14 read, or slides).
    covering = find_covering_doc(distinctive, exclude_path=location)
    if covering is not None:
        return ("possibly answered", covering, f"{covering}: field discussed; value may be there.")
    # Fall back: fascicolo 14 is read.
    status, row = fascicolo_status(14)
    if status in ("read", "partially read"):
        return ("possibly answered", "docs/data/fascicoli.json",
                "Fascicolo 14 is read; the field may be in it but is not extracted.")
    return ("still open", None, "No covering document found.")


def audit_measurement(item):
    mid = item.get("_id")
    # Precise: recorded value.
    if mid and mid in recorded_ids():
        return ("answered", "measurements/values.yaml", f"measurements/values.yaml: {mid} recorded with a value.")
    return ("still open", None, "No measurement recorded in measurements/values.yaml.")


def audit_fascicolo(item):
    missing = item["missing"]
    m = re.search(r"Fascicolo (\d+)", missing)
    num = int(m.group(1)) if m else None
    status, row = (fascicolo_status(num) if num is not None else (None, None))
    if status == "read":
        return ("answered", "docs/data/fascicoli.json", f"Fascicolo {num:02d} is now hosted and read.")
    if status == "partially read":
        return ("possibly answered", "docs/data/fascicoli.json", f"Fascicolo {num:02d} is partially read.")
    # Possibly: a mirror mentioned in sources-sweep or wanted.
    for rel in ("docs/research/sources-sweep.md", "docs/research/wanted.md"):
        text = read_text(ROOT / rel)
        if num is not None and str(num) in text and ("mirror" in text.lower() or "found" in text.lower()):
            return ("possibly answered", rel, f"{rel}: mentions a mirror or copy.")
    return ("still open", None, "Fascicolo not hosted; no mirror recorded.")


def audit_dead_link(item):
    missing = item["missing"]
    m = re.search(r"Dead or blocked link: (\S+)", missing)
    url = m.group(1) if m else None
    # Precise: URL no longer in the dead list.
    link_audit = read_text(ROOT / "docs" / "research" / "link-audit.md")
    if url and url not in link_audit:
        return ("answered", "docs/research/link-audit.md", f"Link no longer listed as dead: {url}")
    # Possibly: a mirror/replacement recorded.
    for rel in ("docs/research/sources-sweep.md", "docs/research/wanted.md", "docs/research/link-audit.md"):
        text = read_text(ROOT / rel)
        if url and url in text:
            low = text.lower()
            if "mirror" in low or "replacement" in low or "alternative" in low:
                return ("possibly answered", rel, f"{rel}: records a mirror or replacement.")
    # Possibly: sources-sweep mentions recovery.
    covering = find_covering_doc([url] if url else [], exclude_path="docs/research/link-audit.md")
    if covering is not None:
        return ("possibly answered", covering, f"{covering}: link discussed; status may have changed.")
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
    outcome, doc, point = fn(item)
    return outcome, doc, point


# ---------------------------------------------------------------------------
# Render
# ---------------------------------------------------------------------------

CATEGORY_PRIORITY = {
    "Measurements not yet performed": 0,
    "Empty fields in module cards": 1,
    "Components without a public datasheet": 2,
    "Dead or blocked links": 3,
    "Fascicoli not hosted": 4,
    "Bill of materials: part numbers not stated": 5,
}


def render():
    # Reuse build_gaps to get the structured gap list (same as gaps.md).
    closed_ids = bg.load_closed_ids()
    all_items = []
    for name, fn in bg.CATEGORIES:
        items = fn()
        for item in items:
            if item.get("_id") and item["_id"] in closed_ids:
                item["status"] = bg.CLOSED
            item["_category"] = name
            all_items.append(item)

    # Audit each.
    results = []
    for item in all_items:
        outcome, doc, point = audit_one(item)
        results.append((item, outcome, doc, point))

    counts = {"answered": 0, "possibly answered": 0, "still open": 0}
    for _, outcome, _, _ in results:
        counts[outcome] = counts.get(outcome, 0) + 1

    possibly = [(it, doc, point) for (it, outcome, doc, point) in results if outcome == "possibly answered"]
    # Sort possibly answered by category priority then by id/number.
    def sort_key(triple):
        it, doc, point = triple
        cat_pri = CATEGORY_PRIORITY.get(it["_category"], 9)
        ident = it.get("_id") or ""
        # numeric sort for M-numbers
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
    from datetime import date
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
    lines.append(f"| still open | {counts['still open']} |")
    lines.append(f"| **Total** | **{len(results)}** |")
    lines.append("")

    # Possibly answered detail.
    lines.append("## Possibly answered (first 20 by probable relevance)")
    lines.append("")
    if not possibly_sorted:
        lines.append("None.")
        lines.append("")
    else:
        shown = possibly_sorted[:20]
        remaining = len(possibly_sorted) - len(shown)
        lines.append(f"Showing {len(shown)} of {len(possibly_sorted)} possibly-answered gaps.")
        lines.append("")
        lines.append("| # | Gap | Covering document | Evidence |")
        lines.append("| --- | --- | --- | --- |")
        for idx, (it, doc, point) in enumerate(shown, 1):
            gap_text = bg.md_escape(it["missing"])
            doc_text = bg.md_escape(doc or "")
            point_text = bg.md_escape(point or "")
            lines.append(f"| {idx} | {gap_text} | {doc_text} | {point_text} |")
        lines.append("")
        if remaining > 0:
            lines.append(f"{remaining} possibly-answered gaps remain unlisted here.")
            lines.append("")

    # Full table by outcome.
    lines.append("## All gaps by outcome")
    lines.append("")
    for outcome in ("answered", "possibly answered", "still open"):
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


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if gap-audit.md is out of date")
    args = parser.parse_args()

    content = render()
    if args.check:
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
