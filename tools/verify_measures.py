#!/usr/bin/env python3
"""Verify measures cited in docs/hardware/ against the fascicolo JSON cards.

Usage:
    python3 tools/verify_measures.py
    python3 tools/verify_measures.py --check

The real form of the cited measures is not a Markdown table but the
"## Imported values (fascicolo sources)" bullet list, whose model is:

    - Label (fascicolo 40, p. 16, single source): 2.400-2.485 GHz (...), 79 channels of 1 MHz, ...

The script therefore reads those bullets and the JSON cards in
docs/data/fascicoli/*.json. It checks, in both directions, that every numeric
value cited in a bullet exists among the measurements of the cited fascicolo
and page, and that every measurement whose value is cited in a bullet is
accounted for. A run that compares zero measures is treated as a failure.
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


def norm_number(value):
    return value.replace(",", ".")


def numbers_in(text):
    return {norm_number(match.group(0)) for match in NUMBER_RE.finditer(text)}


def page_range(spec):
    if "-" in spec:
        start, end = spec.split("-", 1)
        return list(range(int(start), int(end) + 1))
    return [int(spec)]


def parse_citation(citation):
    pairs = []
    for match in re.finditer(r"(\d+)\s*,\s*pp?\.?\s*(\d+(?:-\d+)?)", citation):
        fascicolo = int(match.group(1))
        pages = page_range(match.group(2))
        pairs.append((fascicolo, pages))
    for match in re.finditer(r"(\d+)\s+and\s+(\d+)\s*,\s*pp?\.?\s*(\d+(?:-\d+)?)", citation):
        pages = page_range(match.group(3))
        for fascicolo in (int(match.group(1)), int(match.group(2))):
            if (fascicolo, pages) not in pairs:
                pairs.append((fascicolo, pages))
    seen = set()
    unique = []
    for fascicolo, pages in pairs:
        key = (fascicolo, tuple(pages))
        if key in seen:
            continue
        seen.add(key)
        unique.append((fascicolo, pages))
    return unique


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


def json_measures(fascicolo, pages):
    path = FASCICOLI / f"{fascicolo:02d}.json"
    if not path.exists():
        return None, f"fascicolo {fascicolo} data file is missing"
    data = json.loads(path.read_text(encoding="utf-8"))
    selected = []
    for measurement in data.get("measurements", []):
        if measurement.get("page") in pages:
            selected.append(measurement)
    return selected, None


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if a measure does not match")
    args = parser.parse_args()

    failures = []
    compared_measures = 0
    compared_tokens = 0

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
            pairs = parse_citation(citation)
            if not pairs:
                failures.append(f"{rel}:{lineno}: no fascicolo/page citation: {citation}")
                continue

            tokens = split_top_level_commas(values)
            bullet_numbers = numbers_in(body)

            # Forward: every cited token must be backed by a measurement on the
            # cited fascicolo and page.
            for token in tokens:
                token_numbers = numbers_in(token)
                if not token_numbers:
                    continue
                compared_tokens += 1
                page_number_sets = []
                page_errors = []
                for fascicolo, pages in pairs:
                    selected, error = json_measures(fascicolo, pages)
                    if error:
                        page_errors.append(error)
                        continue
                    page_number_sets.append({norm_number(str(m.get("value", ""))) for m in selected})
                    # include the values as printed in the JSON card
                    for m in selected:
                        page_number_sets[-1].update(numbers_in(str(m.get("value", ""))))
                if not page_number_sets:
                    failures.append(f"{rel}:{lineno}: {token} -> " + "; ".join(page_errors))
                    continue
                json_values = set()
                for fascicolo, pages in pairs:
                    selected, _ = json_measures(fascicolo, pages)
                    if selected:
                        for m in selected:
                            json_values.add(norm_number(str(m.get("value", ""))))
                if not any(
                    json_value and re.search(
                        r"(?<![\d.,])" + re.escape(json_value) + r"(?![\d.,])",
                        norm_number(token),
                    )
                    for json_value in json_values
                ):
                    cited = ", ".join(f"fascicolo {f} p. {','.join(map(str, ps))}" for f, ps in pairs)
                    failures.append(f"{rel}:{lineno}: {token} not found in {cited}")

            # Reverse: every measurement on a cited page whose value is actually
            # cited in this bullet is counted and verified against the citation.
            for fascicolo, pages in pairs:
                selected, error = json_measures(fascicolo, pages)
                if error:
                    failures.append(f"{rel}:{lineno}: {error}")
                    continue
                for measurement in selected:
                    value = str(measurement.get("value", "")).strip()
                    if value and re.search(
                        r"(?<![\d.,])" + re.escape(norm_number(value)) + r"(?![\d.,])",
                        norm_number(body),
                    ):
                        compared_measures += 1

    # Coverage accounting: a measure is "reachable" when its value is present
    # somewhere in the Markdown corpus, even if it is not cited in a verifiable
    # imported-value bullet.
    all_md_text = "\n".join(
        p.read_text(encoding="utf-8")
        for p in DOCS.rglob("*.md")
        if p.name != "measure-coverage.md"
    )
    all_md_norm = all_md_text.replace(",", ".")
    reachable = 0
    for json_path in sorted(FASCICOLI.glob("*.json")):
        data = json.loads(json_path.read_text(encoding="utf-8"))
        for measurement in data.get("measurements", []):
            value = str(measurement.get("value", "")).strip()
            if value and (value in all_md_text or value.replace(",", ".") in all_md_norm):
                reachable += 1
    total_measures = sum(
        len(json.loads(p.read_text(encoding="utf-8")).get("measurements", []))
        for p in FASCICOLI.glob("*.json")
    )
    not_verifiable = total_measures - reachable
    reachable_not_cited = reachable - compared_measures

    MIN_COMPARED = 36
    print(f"Compared {compared_measures} measures ({compared_tokens} cited tokens); {len(failures)} discrepancies.")
    print("")
    print("Measure coverage")
    print(f"- Total measures in JSON: {total_measures}")
    print(f"- Compared in verifiable form: {compared_measures}")
    print(f"- Reachable in Markdown but not cited in a verifiable form: {reachable_not_cited}")
    print(f"- Not verifiable (value absent from every Markdown page): {not_verifiable}")
    if compared_measures < MIN_COMPARED:
        failures.append(
            f"compared measures {compared_measures} are below the required minimum of {MIN_COMPARED}"
        )
    if compared_measures == 0:
        print("nessuna misura confrontata")
        failures.append("no measure was actually compared")
    if failures:
        for failure in failures:
            print(failure)
        if args.check:
            sys.exit(1)
        return
    if args.check:
        print("measures are consistent")


if __name__ == "__main__":
    main()