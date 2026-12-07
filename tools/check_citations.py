#!/usr/bin/env python3
"""Verify citations in docs/hardware/ imported-value sections.

Usage:
    python3 tools/check_citations.py
    python3 tools/check_citations.py --check

Each bullet under a "## Imported values (fascicolo sources)" heading must cite
one or more fascicoli with a printed page. The script reads the extracted
fascicolo data in docs/data/fascicoli/<n>.json and checks that every numeric
value in the bullet appears on the cited page.

A value that comes from a photograph rather than from text can be marked with
"photo" in its citation (for example "(fascicolo 46, p. 14, photo)"); such
values are counted but not verified against the text layer.
"""

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
HARDWARE = DOCS / "hardware"
FASCICOLI = DOCS / "data" / "fascicoli"

NUMBER_RE = re.compile(r"\d+(?:[.,]\d+)?(?:-\d+(?:[.,]\d+)?)?")


def split_top_level_commas(text):
    parts = []
    depth = 0
    current = []
    for ch in text:
        if ch == "(":
            depth += 1
            current.append(ch)
        elif ch == ")":
            depth = max(0, depth - 1)
            current.append(ch)
        elif ch in (",", ";") and depth == 0:
            parts.append("".join(current).strip())
            current = []
        else:
            current.append(ch)
    if "".join(current).strip():
        parts.append("".join(current).strip())
    return parts


def parse_citation(citation):
    """Return (is_photo, list of (fascicolo_number, [pages]))."""
    is_photo = bool(re.search(r"\bphoto\b", citation, re.IGNORECASE))
    pairs = []

    # fascicoli 14, p. 13 and 17, p. 13  -> two pairs
    for m in re.finditer(r"(\d+)\s*,\s*pp?\.\s*(\d+(?:-\d+)?)", citation):
        fascicolo = int(m.group(1))
        page_spec = m.group(2)
        pages = page_range(page_spec)
        pairs.append((fascicolo, pages))

    # fascicoli 43 and 44, p. 15  -> shared page
    for m in re.finditer(r"(\d+)\s+and\s+(\d+)\s*,\s*pp?\.\s*(\d+(?:-\d+)?)", citation):
        page_spec = m.group(3)
        pages = page_range(page_spec)
        for fascicolo in (int(m.group(1)), int(m.group(2))):
            # avoid duplicating pairs already captured above
            if (fascicolo, pages) not in pairs:
                pairs.append((fascicolo, pages))

    # de-duplicate while preserving order
    seen = set()
    unique = []
    for fascicolo, pages in pairs:
        key = (fascicolo, tuple(pages))
        if key in seen:
            continue
        seen.add(key)
        unique.append((fascicolo, pages))
    return is_photo, unique


def page_range(spec):
    if "-" in spec:
        start, end = spec.split("-", 1)
        return list(range(int(start), int(end) + 1))
    return [int(spec)]


def extracted_page(fascicolo, page):
    path = FASCICOLI / f"{fascicolo:02d}.json"
    if not path.exists():
        return None, f"fascicolo {fascicolo} data file is missing"
    data = json.loads(path.read_text(encoding="utf-8"))
    text_parts = []
    page_known = False
    for section in data.get("sections", []):
        if section.get("page") == page:
            page_known = True
            text_parts.append(section.get("title", ""))
    for component in data.get("components", []):
        if component.get("page") == page:
            page_known = True
            text_parts.append(component.get("name", ""))
    for measurement in data.get("measurements", []):
        if measurement.get("page") == page:
            page_known = True
            text_parts.append(str(measurement.get("value", "")))
            text_parts.append(str(measurement.get("unit", "")))
            text_parts.append(str(measurement.get("context", "")))
    if not page_known:
        return None, f"page {page} is not recorded for fascicolo {fascicolo}"
    return " ".join(text_parts), None


def numbers_in(text):
    found = set()
    for match in NUMBER_RE.finditer(text):
        found.add(match.group(0).replace(",", "."))
    return found


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if a citation cannot be verified")
    args = parser.parse_args()

    checked = 0
    photos = 0
    failures = []

    for path in sorted(HARDWARE.rglob("*.md")):
        rel = path.relative_to(DOCS).as_posix()
        lines = path.read_text(encoding="utf-8").splitlines()
        in_imported = False
        for lineno, line in enumerate(lines, 1):
            if line.strip().startswith("## "):
                in_imported = line.strip() == "## Imported values (fascicolo sources)"
                continue
            if not in_imported:
                continue
            stripped = line.strip()
            if not stripped.startswith("- "):
                continue
            body = stripped[2:]
            match = re.match(r"^(.*?)\s*\(([^)]+)\)\s*:\s*(.*)$", body)
            if not match:
                failures.append(f"{rel}:{lineno}: missing or malformed citation: {body}")
                continue
            _label, citation, values = match.groups()
            is_photo, pairs = parse_citation(citation)
            if not pairs and not is_photo:
                failures.append(f"{rel}:{lineno}: no fascicolo/page citation: {citation}")
                continue
            if is_photo:
                photos += 1
                for token in split_top_level_commas(values):
                    checked += 1
                continue

            tokens = split_top_level_commas(values)
            for token in tokens:
                checked += 1
                token_numbers = numbers_in(token)
                if not token_numbers:
                    failures.append(f"{rel}:{lineno}: no numeric value to verify: {token}")
                    continue
                page_number_sets = []
                page_errors = []
                for fascicolo, pages in pairs:
                    for page in pages:
                        text, error = extracted_page(fascicolo, page)
                        if error:
                            page_errors.append(error)
                            continue
                        page_number_sets.append(numbers_in(text))
                if not page_number_sets:
                    failures.append(f"{rel}:{lineno}: {token} -> " + "; ".join(page_errors))
                    continue
                if not any(token_numbers.issubset(page_numbers) for page_numbers in page_number_sets):
                    cited = ", ".join(f"fascicolo {f} p. {','.join(map(str, ps))}" for f, ps in pairs)
                    failures.append(f"{rel}:{lineno}: {token} not found in {cited}")

    print(f"Checked {checked} values; {len(failures)} unverifiable citations; {photos} from photos.")
    if failures:
        for failure in failures:
            print(failure)
        if args.check:
            sys.exit(1)
        return
    if args.check:
        print("citations are verifiable")


if __name__ == "__main__":
    main()
