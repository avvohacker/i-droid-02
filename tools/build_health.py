#!/usr/bin/env python3
"""Build docs/health.md from repository metrics.

Usage:
    python3 tools/build_health.py
    python3 tools/build_health.py --check
"""

import argparse
import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
OUTPUT = DOCS / "health.md"
ALLOWLIST = DOCS / "research" / "link-allowlist.txt"


def read_status_field(label):
    text = (DOCS / "status.md").read_text(encoding="utf-8")
    match = re.search(rf"- {re.escape(label)}:\s*(.+)", text)
    if not match:
        raise RuntimeError(f"status.md field not found: {label}")
    return match.group(1).strip()


def count_md_pages():
    return len(list(DOCS.rglob("*.md")))


def count_sections():
    data = json.loads((DOCS / "data" / "search-index.json").read_text(encoding="utf-8"))
    return len(data)


def count_fascicolo_cards():
    return len(list((DOCS / "data" / "fascicoli").glob("*.json")))


def count_measurements():
    total = 0
    for path in (DOCS / "data" / "fascicoli").glob("*.json"):
        data = json.loads(path.read_text(encoding="utf-8"))
        total += len(data.get("measurements", []))
    return total


def verify_measures_counts():
    result = subprocess.run(
        [sys.executable, str(ROOT / "tools" / "verify_measures.py")],
        cwd=ROOT, capture_output=True, text=True,
    )
    output = result.stdout + result.stderr
    compared = re.search(r"Compared (\d+) measures", output)
    total = re.search(r"Total measures in JSON: (\d+)", output)
    if not compared or not total:
        raise RuntimeError("could not parse verify_measures.py output")
    return int(compared.group(1)), int(total.group(1))


def citation_counts():
    result = subprocess.run(
        [sys.executable, str(ROOT / "tools" / "check_citations.py")],
        cwd=ROOT, capture_output=True, text=True,
    )
    output = result.stdout + result.stderr
    match = re.search(r"Checked (\d+) values .*?; (\d+) unverifiable citations", output)
    if not match:
        raise RuntimeError("could not parse check_citations.py output")
    total = int(match.group(1))
    unverifiable = int(match.group(2))
    return total, total - unverifiable


def link_audit_counts():
    text = (DOCS / "research" / "link-audit.md").read_text(encoding="utf-8")
    checked = re.search(r"Checked (\d+) unique", text)
    if not checked:
        raise RuntimeError("link-audit.md checked count not found")
    checked_count = int(checked.group(1))
    dead_count = sum(1 for line in text.splitlines() if line.startswith("| http"))
    return checked_count, checked_count - dead_count, dead_count


def allowlist_count():
    count = 0
    for line in ALLOWLIST.read_text(encoding="utf-8").splitlines():
        line = line.strip()
        if line and not line.startswith("#"):
            count += 1
    return count


def last_verification_date():
    data = json.loads((DOCS / "data" / "link-health.json").read_text(encoding="utf-8"))
    return data.get("checked", "unknown")


def build():
    pages = count_md_pages()
    sections = count_sections()
    cards = count_fascicolo_cards()
    measures_total = count_measurements()
    measures_compared, _ = verify_measures_counts()
    citations_total, citations_verified = citation_counts()
    internal_links = int(re.search(r"(\d+)", read_status_field("Internal relative links checked")).group(1))
    external_checked, external_alive, external_dead = link_audit_counts()
    allowlisted = allowlist_count()
    last_check = last_verification_date()

    lines = [
        "---",
        "layout: default",
        "title: Health",
        "---",
        "",
        "# Repository health",
        "",
        "These numbers are generated from repository files; they summarize coverage, not correctness.",
        "A link listed in the allowlist is a known dead link that has been accepted, not a verified live link.",
        "Counts grow only when a source is actually checked and recorded; absence from a count is not proof of absence.",
        "",
        "| Metric | Value |",
        "|---|---:|",
        f"| Site pages (Markdown under docs/) | {pages} |",
        f"| Sections in the search index | {sections} |",
        f"| Structured fascicolo cards | {cards} (75-issues reading) |",
        f"| Measurements with value, unit and page | {measures_total} |",
        f"| Measurements compared by the control | {measures_compared} |",
        f"| Citations total | {citations_total} |",
        f"| Citations verified | {citations_verified} |",
        f"| Internal relative links checked | {internal_links} |",
        f"| External links checked | {external_checked} |",
        f"| External links alive | {external_alive} |",
        f"| External links in the allowlist | {allowlisted} |",
        f"| Last link verification | {last_check} |",
        "",
    ]
    return "\n".join(lines)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()

    rendered = build()
    if args.check:
        if not OUTPUT.exists() or OUTPUT.read_text(encoding="utf-8") != rendered:
            print("health.md is out of date")
            sys.exit(1)
        print("health.md is up to date")
        return
    OUTPUT.write_text(rendered, encoding="utf-8")
    print(f"wrote {OUTPUT}")


if __name__ == "__main__":
    main()
