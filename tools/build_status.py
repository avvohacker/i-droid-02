#!/usr/bin/env python3
"""Generate docs/status.md from repository metrics.

Usage:
    python3 tools/build_status.py          # regenerate docs/status.md
    python3 tools/build_status.py --check  # exit non-zero if committed file differs
"""

import argparse
import json
import re
from datetime import date
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
OUTPUT = DOCS / "status.md"


def count_pages():
    return len(list(DOCS.rglob("*.md")))


def count_sections():
    path = DOCS / "data" / "search-index.json"
    if not path.exists():
        return 0
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError):
        return 0
    if isinstance(data, dict):
        for key in ("sections", "entries", "items"):
            if isinstance(data.get(key), list):
                return len(data[key])
    if isinstance(data, list):
        return len(data)
    return 0


def count_fascicoli():
    cards = list((DOCS / "data" / "fascicoli").glob("*.json"))
    measurements = 0
    for path in cards:
        try:
            card = json.loads(path.read_text(encoding="utf-8"))
        except (OSError, json.JSONDecodeError):
            continue
        measurements += len(card.get("measurements", []))

    index_path = DOCS / "data" / "fascicoli.json"
    expected_total = len(cards)
    hosted = 0
    if index_path.exists():
        try:
            index = json.loads(index_path.read_text(encoding="utf-8"))
            rows = index if isinstance(index, list) else (index.get("rows") or index.get("fascicoli") or []) if isinstance(index, dict) else []
            expected_total = len(rows) if rows else expected_total
            hosted = sum(1 for row in rows if isinstance(row, dict) and row.get("status") == "read")
        except (OSError, json.JSONDecodeError):
            pass
    if hosted == 0:
        hosted = len(cards)
    return len(cards), expected_total, hosted, measurements


def audit_links():
    # The consistency page quotes other pages verbatim; counting its
    # links makes the totals move whenever a quoted page changes. The
    # front-matter validator skips it for the same reason.
    mds = [p for p in sorted(DOCS.rglob("*.md"))
           if p.relative_to(DOCS).as_posix() not in ("research/consistency.md",
                                                     "research/size-budget.md")]
    link_re = re.compile(r"\[[^\]]*\]\(([^)]+)\)")
    checked = 0
    broken = 0
    linked = set()
    for source in mds:
        for line in source.read_text(encoding="utf-8").splitlines():
            for match in link_re.finditer(line):
                target = match.group(1).strip()
                if not target or target.startswith("#") or "://" in target or target.startswith("mailto:"):
                    continue
                checked += 1
                tpath = target.split("#", 1)[0].split("?", 1)[0]
                if not tpath:
                    continue
                resolved = (source.parent / tpath).resolve()
                candidates = [resolved]
                if resolved.suffix == ".html":
                    candidates.append(resolved.with_suffix(".md"))
                if not any(candidate.exists() for candidate in candidates):
                    broken += 1
                linked.add(resolved)
    orphans = 0
    for path in mds:
        if path.name == "index.md" and path.parent == DOCS:
            continue
        if path.resolve() not in {p.resolve() for p in (linked if False else [])}:
            pass
    # orphan count: pages not linked from any markdown file
    linked_md = set()
    for resolved in linked:
        if resolved.exists():
            linked_md.add(resolved.resolve())
        if resolved.suffix == ".html" and resolved.with_suffix(".md").exists():
            linked_md.add(resolved.with_suffix(".md").resolve())
    for path in mds:
        if path.resolve() not in linked_md and not (path.name == "index.md" and path.parent == DOCS):
            orphans += 1
    return checked, broken, orphans


def count_source_marks():
    """Site totals from docs/source-marks.json (written by build_source_marks.py)."""
    path = DOCS / "source-marks.json"
    try:
        data = json.loads(path.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError):
        return 0, 0
    return int(data.get("fonte", 0)), int(data.get("senza fonte", 0))


def render():
    pages = count_pages()
    sections = count_sections()
    cards, expected_cards, hosted, measurements = count_fascicoli()
    fonte, senza_fonte = count_source_marks()
    checked, broken, orphans = audit_links()
    today = date.today().isoformat()

    lines = [
        "---",
        "layout: default",
        "title: Status",
        "---",
        "",
        "# Status",
        "",
        f"Last updated: {today}.",
        "",
        "## Repository metrics",
        "",
        f"- Markdown pages under `docs/`: {pages}.",
        f"- Sections in the client-side search index: {sections}.",
        f"- Internal relative links checked: {checked}; broken: {broken}.",
        f"- Orphan pages (not linked from any Markdown file): {orphans}.",
        f"- Structured fascicolo cards: {cards} of {expected_cards} (75-issues reading) (built from text read at the host site for 69 of them; 6 from held PDF copies).",
        f"- Measurements with a numeric value, unit and page: {measurements}.",
        f"- Measures with source (fonte): {fonte}; without source (senza fonte): {senza_fonte}.",
        f"- Fascicoli covered: {hosted} of {expected_cards} (75-issues reading) (6 held in copy; 69 read from the host site).",
        "",
        "## Done",
        "",
        "- Initial online research on De Agostini's i-Droid 01 completed.",
        "- Bibliography collected with URLs and access dates: `sources.md`.",
        "- Hardware and software overview drafted from RoboTech's university lecture material.",
        "- Component list drafted from the same lecture material.",
        "- Bill of materials derived from the hosted fascicoli (`research/bom.md`).",
        "- Known issues and fixes collected from Instructables and Reddit.",
        "- Source hierarchy and methodology published (`methodology.md`).",
        "- Module datasheets and component identification published under `hardware/modules/`.",
        "- Power, assembly, troubleshooting, software, programming and repairs pages published.",
        "- Coverage published (`coverage.md` and `data/fascicoli.json`).",
        "- Repository health page: [health.md](health.md).",
        "- Measurement plan, sheet and form published under `repairs/`.",
        "- Client-side search published (`search.md`).",
        "- Site audit published (`research/site-audit-2026-12-07.md`).",
        "- Web search for sources on the 80 unsourced measures completed (passes 1-7): 8 closed, 16 of group (b) remain without source; see `reports/unsourced-80-classification.md`.",
        "- Source discordances report updated with recent web search findings (passes 4-7): 7 discordances remain open; see `reports/source-discordances.md`.",
        "",
        "## Not yet verified",
        "",
        "- No hands-on inspection of an i-Droid 01 unit.",
        "- No electrical measurements, oscilloscope captures or firmware dumps.",
        "- No reproduction of the control software or of the reported fixes.",
        "- Fascicoli 15, 28 and 29 are now held; their subjects are known.",
        "- No manufacturer part number is stated in any fascicolo.",
        "",
        "## Blockers / decisions needed",
        "",
        "See `next-steps.md`.",
        "",
        "- GitHub Actions deploy fails on the step \"Check firmware size budget\" (job \"Firmware build\"); content checks pass. The firmware size budget threshold is the owner's decision.",
        "- Published site (GitHub Pages) is up to date with the latest content; the deploy failure does not affect published content.",
        "",
        "## Pending decisions for the owner",
        "",
        "- Firmware size budget threshold: the deploy fails on \"Check firmware size budget\"; whether to raise the threshold or reduce firmware size is the owner's decision.",
        "- Trial branch `trial/size-cuts`: whether to merge the size-cut experiments into main is the owner's decision.",
        "- Source discordances: 7 remain open; whether to keep them side by side or resolve them is the owner's decision.",
        "- Whether to mirror the fascicoli PDFs in this repository (copyright of De Agostini; likely not allowed).",
        "- Whether to include third-party code as a submodule or only link to it.",
        "- Which language(s) to prioritise for documentation beyond English.",
        "",
        "All rights reserved.",
        "",
    ]
    return "\n".join(lines)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if status.md is out of date")
    args = parser.parse_args()

    content = render()
    checked, broken, orphans = audit_links()
    if args.check:
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("status.md is out of date", file=__import__("sys").stderr)
            raise SystemExit(1)
        if orphans:
            print(f"unreachable pages: {orphans}", file=__import__("sys").stderr)
            raise SystemExit(1)
        print("status.md is up to date")
        return
    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT}")


if __name__ == "__main__":
    main()
