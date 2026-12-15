#!/usr/bin/env python3
"""Verify that numbers printed on published site pages match the repository.

Usage:
    python3 tools/check_site_numbers.py          # check
    python3 tools/check_site_numbers.py --check  # CI parity

Each entry names a page, a regular expression that extracts the printed
number, and a callable that returns the true value from the repository.
The check fails on every mismatch and prints which number, where, the
printed value and the true value.
"""
import argparse
import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"


def md_page_count():
    return len(list(DOCS.rglob("*.md")))


def search_section_count():
    return len(json.loads((DOCS / "data" / "search-index.json").read_text(encoding="utf-8")))


def fascicolo_card_count():
    return len(list((DOCS / "data" / "fascicoli").glob("*.json")))


def link_verification_date():
    return json.loads((DOCS / "data" / "link-health.json").read_text(encoding="utf-8"))["generated"]


def git_latest_date():
    return subprocess.check_output(
        ["git", "-C", str(ROOT), "log", "-1", "--format=%cs"], text=True
    ).strip()


def source_marks_counts():
    out = subprocess.check_output(
        [sys.executable, str(ROOT / "tools" / "build_source_marks.py"), "--check"],
        text=True, stderr=subprocess.STDOUT, cwd=str(ROOT),
    )
    m = re.search(r"(\d+)\s+fonte,\s*(\d+)\s+senza fonte", out)
    if not m:
        raise RuntimeError("could not parse source marks counts")
    return int(m.group(1)), int(m.group(2))


def ci_check_count():
    import yaml

    data = yaml.safe_load((ROOT / ".github" / "workflows" / "pages.yml").read_text(encoding="utf-8"))
    idx = 0
    for job_name, job in (data.get("jobs") or {}).items():
        # check_all.sh skips the firmware job entirely.
        if "firmware" in str(job_name).lower() or "firmware" in str(job.get("name", "")).lower():
            continue
        for step in (job.get("steps") or []):
            name = step.get("name", "")
            run = step.get("run")
            if not run or not isinstance(name, str):
                continue
            low = name.lower()
            if any(k in low for k in ("check", "validate", "test")):
                idx += 1
    return idx


# (page relative to docs, label, regex, true value or callable)
CHECKS = [
    ("health.md", "site pages (Markdown under docs/)", r"Site pages \(Markdown under docs/\)\s*\|\s*(\d+)", md_page_count),
    ("health.md", "sections in the search index", r"Sections in the search index\s*\|\s*(\d+)", search_section_count),
    ("health.md", "structured fascicolo cards", r"Structured fascicolo cards\s*\|\s*(\d+)", fascicolo_card_count),
    ("health.md", "last link verification", r"Last link verification\s*\|\s*(\d{4}-\d{2}-\d{2})", link_verification_date),
    ("status.md", "last updated", r"Last updated:\s*(\d{4}-\d{2}-\d{2})", git_latest_date),
    ("status.md", "markdown pages under docs/", r"Markdown pages under `docs/`:\s*(\d+)", md_page_count),
    ("status.md", "sections in the client-side search index", r"Sections in the client-side search index:\s*(\d+)", search_section_count),
    ("status.md", "structured fascicolo cards", r"Structured fascicolo cards:\s*(\d+)\s+of\s+(\d+)", lambda: (fascicolo_card_count(), fascicolo_card_count())),
    ("status.md", "source marks fonte", r"Measures with source \(fonte\):\s*(\d+)", lambda: source_marks_counts()[0]),
    ("status.md", "source marks senza fonte", r"without source \(senza fonte\):\s*(\d+)", lambda: source_marks_counts()[1]),
    ("check-report.md", "passing checks", r"\*\*Passing\*\*:\s*(\d+)\s+checks pass", lambda: json.loads((DOCS / "data" / "check-results.json").read_text(encoding="utf-8"))["passed"]),
]


def extract_printed(text, regex):
    m = re.search(regex, text)
    if not m:
        return None
    if len(m.groups()) == 1:
        return m.group(1)
    return m.group(1)  # first captured group


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()

    total = 0
    matches = 0
    mismatches = []
    unverified = []

    for page_rel, label, regex, true_fn in CHECKS:
        path = DOCS / page_rel
        text = path.read_text(encoding="utf-8")
        printed = extract_printed(text, regex)
        true_val = true_fn() if callable(true_fn) else true_fn
        # true_val may be a tuple for "x of y" style; compare first group
        if isinstance(true_val, tuple):
            true_cmp = true_val[0]
        else:
            true_cmp = true_val
        total += 1
        if printed is None:
            unverified.append((page_rel, label, "number not found on page"))
            continue
        if str(printed) == str(true_cmp):
            matches += 1
        else:
            mismatches.append((page_rel, label, printed, true_cmp))

    print(f"checked {total} numbers: {matches} match, {len(mismatches)} mismatch, {len(unverified)} not found")

    if mismatches:
        for page, label, printed, true in mismatches:
            print(f"MISMATCH: {page} - {label}: printed={printed}, true={true}")
    if unverified:
        for page, label, msg in unverified:
            print(f"NOT FOUND: {page} - {label}: {msg}")

    if mismatches or unverified:
        sys.exit(1)
    print("site numbers: OK - all match")


if __name__ == "__main__":
    main()