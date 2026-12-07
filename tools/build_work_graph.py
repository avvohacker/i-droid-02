#!/usr/bin/env python3
"""Generate docs/work-graph.md.

Usage:
    python3 tools/build_work_graph.py
    python3 tools/build_work_graph.py --check

For every protocol measure in docs/measure.md, list the gaps it closes and the
purchasable components it makes available, reading only from crossings that
already exist in the repository data. No link is invented: if a gap or a
component is not connected to a measure in the data, the measure does not
declare it.
"""

import argparse
import re
import sys
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUTPUT = ROOT / "docs" / "work-graph.md"

sys.path.insert(0, str(Path(__file__).resolve().parent))
import build_gaps as bg
import build_measurement_form as bmf
import build_procurement as bp


def risk_band(risk):
    low = risk.lower()
    if "high" in low:
        return "medium-high" if "medium" in low else "high"
    if "medium" in low:
        return "medium"
    if "low" in low:
        return "low"
    return "not stated"


def own_gap(mid):
    for item in bg.measurement_gaps() + bg.empty_field_gaps():
        if item.get("_id") == mid and item.get("status") == bg.NEEDS_MEASUREMENT:
            return item
    return None


def research_gaps_for(mid):
    out = []
    gaps_dir = ROOT / "docs" / "research" / "gaps"
    if gaps_dir.exists():
        for path in sorted(gaps_dir.glob("*.md")):
            text = path.read_text(encoding="utf-8")
            # extract the Measurement section
            m = re.search(r"## Measurement\s*\n(.*?)(?=\n## |\Z)", text, re.S)
            section = m.group(1) if m else ""
            if re.search(r"\b" + re.escape(mid) + r"\b", section):
                # title from front matter
                tm = re.search(r"^title:\s*(.+)$", text, re.M)
                title = tm.group(1).strip() if tm else path.stem
                out.append({"title": title, "location": path.relative_to(ROOT / "docs").as_posix()})
    # manual.md also names measures in a gap context
    manual = ROOT / "docs" / "manual.md"
    if manual.exists():
        text = manual.read_text(encoding="utf-8")
        if re.search(r"\b" + re.escape(mid) + r"\b", text):
            # only count if the surrounding line looks like a gap note
            for line in text.splitlines():
                if re.search(r"\b" + re.escape(mid) + r"\b", line) and ("not documented" in line.lower() or "no declared" in line.lower() or "undocumented" in line.lower()):
                    out.append({"title": "Manual gap note", "location": "manual.md"})
                    break
    # deduplicate by location
    seen = set()
    uniq = []
    for g in out:
        if g["location"] in seen:
            continue
        seen.add(g["location"])
        uniq.append(g)
    return uniq


def components_for(mid):
    # No explicit measure->component crossing exists in the current data.
    # Scan component-related files defensively; return only explicit matches.
    out = []
    candidates = [ROOT / "docs" / "research" / "bom.md",
                  ROOT / "docs" / "research" / "components.md",
                  ROOT / "docs" / "procurement.md"]
    cdir = ROOT / "docs" / "hardware" / "modules"
    if cdir.exists():
        candidates += sorted(cdir.glob("*.md"))
    for path in candidates:
        if not path.exists():
            continue
        for line in path.read_text(encoding="utf-8").splitlines():
            if re.search(r"\b" + re.escape(mid) + r"\b", line):
                # extract a component-like token is not attempted; record the line location only if a bom component name is present
                pass
    return out


def linked_components(mid):
    """Component names linked to a measure in measures/links.yaml (if present)."""
    path = ROOT / "measures" / "links.yaml"
    if not path.exists():
        return []
    try:
        import yaml
        data = yaml.safe_load(path.read_text(encoding="utf-8"))
    except Exception:
        return []
    if isinstance(data, dict):
        links = data.get("links", [])
    elif isinstance(data, list):
        links = data
    else:
        links = []
    if not isinstance(links, list):
        return []
    out = []
    seen = set()
    for entry in links:
        if not isinstance(entry, dict):
            continue
        if entry.get("measure") != mid:
            continue
        comp = entry.get("component")
        if not isinstance(comp, str) or not comp.strip():
            continue
        if comp in seen:
            continue
        seen.add(comp)
        out.append(comp)
    return out


def collect():
    items = bmf.collect()
    out = []
    for it in items:
        mid = it["id"]
        gaps = []
        og = own_gap(mid)
        if og is not None:
            gaps.append({"title": og["missing"], "location": og["location"], "kind": "own"})
        for g in research_gaps_for(mid):
            gaps.append({"title": g["title"], "location": g["location"], "kind": "research"})
        comps = components_for(mid) + linked_components(mid)
        # deduplicate, preserving order
        seen_c = set()
        uniq_c = []
        for c in comps:
            if c in seen_c:
                continue
            seen_c.add(c)
            uniq_c.append(c)
        comps = uniq_c
        out.append({
            "id": mid,
            "title": it["title"],
            "risk": it["risk"],
            "band": risk_band(it["risk"]),
            "gaps": gaps,
            "components": comps,
        })
    return out


def render():
    items = collect()
    # risk band summary
    bands = {}
    for it in items:
        b = it["band"]
        bands.setdefault(b, {"measures": 0, "components": 0})
        bands[b]["measures"] += 1
        bands[b]["components"] += len(it["components"])

    # measures with no component unlocked
    no_effect = [it for it in items if not it["components"]]

    # gaps nothing closes: gaps in gaps.md not closed by any measure
    closed_ids = set(it["id"] for it in items)
    # measurement gaps (own) are closed by their measure; collect all gap items not in closed_ids and not research gaps
    all_gap_items = bg.bom_gaps() + bg.datasheet_gaps() + bg.empty_field_gaps() + bg.measurement_gaps() + bg.unread_fascicoli_gaps() + bg.dead_link_gaps()
    nothing_closes = [g for g in all_gap_items if not (g.get("_id") and g["_id"] in closed_ids)]

    lines = []
    lines.append("---")
    lines.append("layout: default")
    lines.append("title: Work graph")
    lines.append("---")
    lines.append("")
    lines.append("# Work graph: which measurement unlocks what")
    lines.append("")
    lines.append(f"Last updated: {date.today().isoformat()}.")
    lines.append("")
    lines.append(
        "This page is generated by `tools/build_work_graph.py`. For every protocol "
        "measure it lists the gaps it closes and the purchasable components it "
        "makes available, reading only from crossings that already exist in the "
        "repository data. No link is invented: if a gap or a component is not "
        "connected to a measure in the data, the measure does not declare it."
    )
    lines.append("")
    lines.append(f"Protocol measures: {len(items)}.")
    lines.append(f"Measures that unlock at least one purchasable component: {sum(1 for it in items if it['components'])}.")
    lines.append(f"Measures that close at least one gap: {sum(1 for it in items if it['gaps'])}.")
    lines.append("")

    # measurement outcomes from measurements/values.yaml
    try:
        import yaml
        vpath = ROOT / "measurements" / "values.yaml"
        vdata = yaml.safe_load(vpath.read_text(encoding="utf-8")) if vpath.exists() else []
    except Exception:
        vdata = []
    if not vdata:
        vdata = []
    outcome_counts = {"measured": 0, "not doable": 0, "not needed": 0}
    recorded_ids = set()
    for entry in vdata:
        if not isinstance(entry, dict) or not entry.get("id"):
            continue
        recorded_ids.add(str(entry["id"]))
        has_value = bool(str(entry.get("value", "")).strip())
        has_reason = bool(str(entry.get("reason", "")).strip())
        has_replaced = bool(str(entry.get("replaced_by", "")).strip())
        outcome = entry.get("outcome")
        if isinstance(outcome, str) and outcome in outcome_counts:
            outcome_counts[outcome] += 1
        elif has_value and not has_reason and not has_replaced:
            outcome_counts["measured"] += 1
        elif has_reason and not has_value and not has_replaced:
            outcome_counts["not doable"] += 1
        elif has_replaced and not has_value and not has_reason:
            outcome_counts["not needed"] += 1
    not_yet = len(items) - len(recorded_ids & {it["id"] for it in items})
    lines.append("## Measurement outcomes")
    lines.append("")
    lines.append("Counts of the three possible outcomes recorded in `measurements/values.yaml` against the 24 protocol measures. A measure with no entry yet is not yet assessed.")
    lines.append("")
    lines.append("| Outcome | Count |")
    lines.append("| --- | --- |")
    lines.append(f"| measured | {outcome_counts['measured']} |")
    lines.append(f"| not doable | {outcome_counts['not doable']} |")
    lines.append(f"| not needed | {outcome_counts['not needed']} |")
    lines.append(f"| not yet assessed | {not_yet} |")
    lines.append(f"| total | {len(items)} |")
    lines.append("")

    lines.append("## Cost in bench work to unlock the shopping list")
    lines.append("")
    lines.append("Components that become purchasable if all measures of a given risk band are performed. A component is counted only where the data already links it to a measure.")
    lines.append("")
    not_stated = bands.get("not stated", {}).get("measures", 0)
    lines.append(f"Measures with no declared risk band: {not_stated} (the FIELD-* entries; the band is a decision for the maintainer, not a value this tool invents).")
    lines.append("")
    lines.append("| Risk band | Measures | Purchasable components unlocked |")
    lines.append("| --- | --- | --- |")
    for band in ("low", "medium", "medium-high", "high", "not stated"):
        if band in bands:
            lines.append(f"| {band} | {bands[band]['measures']} | {bands[band]['components']} |")
    lines.append("")
    lines.append(f"Total purchasable components unlocked by all measures: {sum(len(it['components']) for it in items)}.")
    lines.append("")

    lines.append("## Measures")
    lines.append("")
    for it in items:
        lines.append(f"### {it['id']} - {it['title']}")
        lines.append("")
        lines.append(f"- Risk: {it['risk']}")
        lines.append(f"- Risk band: {it['band']}")
        lines.append("- Gaps closed:")
        if it["gaps"]:
            for g in it["gaps"]:
                lines.append(f"  - {g['title']} ({g['location']})")
        else:
            lines.append("  - (none declared in the data)")
        lines.append("- Purchasable components unlocked:")
        if it["components"]:
            for c in it["components"]:
                lines.append(f"  - {c}")
        else:
            lines.append("  - (none declared in the data)")
        lines.append("")

    lines.append("## Misura done, sblocco non ancora misurabile")
    lines.append("")
    lines.append(f"Count: {len(no_effect)}.")
    lines.append("")
    lines.append("These measures unlock no purchasable component in the current data: the limit is the missing data, not the measure.")
    lines.append("")
    if no_effect:
        lines.append("| Measure | Risk band | Gaps it still closes |")
        lines.append("| --- | --- | --- |")
        for it in no_effect:
            gap_names = ", ".join(g["title"] for g in it["gaps"]) if it["gaps"] else "(none)"
            lines.append(f"| {it['id']} | {it['band']} | {gap_names} |")
        lines.append("")

    lines.append("## Gaps nothing closes")
    lines.append("")
    lines.append(f"Count: {len(nothing_closes)}.")
    lines.append("")
    lines.append("These gaps are not closed by any measure: they need a document, a fascicolo or a source, not a bench test. This is the list of things to search for, not to measure.")
    lines.append("")
    if nothing_closes:
        lines.append("| # | Gap | Where in the corpus | Status |")
        lines.append("| --- | --- | --- | --- |")
        for idx, g in enumerate(nothing_closes, 1):
            lines.append(f"| {idx} | {g['missing']} | {g['location']} | {g['status']} |")
        lines.append("")

    lines.append("## Text graph")
    lines.append("")
    lines.append("One line per link `measure -> gap -> component`, for copying and filtering with grep.")
    lines.append("")
    lines.append("```")
    for it in items:
        if it["gaps"]:
            for g in it["gaps"]:
                comp = it["components"][0] if it["components"] else "(none)"
                lines.append(f"{it['id']} -> {g['title']} -> {comp}")
        else:
            comp = it["components"][0] if it["components"] else "(none)"
            lines.append(f"{it['id']} -> (none) -> {comp}")
    lines.append("```")
    lines.append("")
    lines.append("All rights reserved.")
    lines.append("")
    return "\n".join(lines)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if work-graph.md is out of date")
    args = parser.parse_args()

    content = render()
    if args.check:
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("work-graph.md is out of date", file=sys.stderr)
            sys.exit(1)
        print("work-graph.md is up to date")
        return

    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT} ({content.count(chr(10))} lines)")


if __name__ == "__main__":
    main()
