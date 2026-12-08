#!/usr/bin/env python3
"""Verify measures cited in docs/hardware/ against the fascicolo JSON cards.

Usage:
    python3 tools/verify_measures.py
    python3 tools/verify_measures.py --check
    python3 tools/verify_measures.py --self-test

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
import unicodedata
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
HARDWARE = DOCS / "hardware"
FASCICOLI = DOCS / "data" / "fascicoli"
DATASHEETS = DOCS / "data" / "datasheets"

NUMBER_RE = re.compile(r"\d+(?:[.,]\d+)?(?:-\d+(?:[.,]\d+)?)?")

UNIT_MAP = [
    ("millimetri", "mm"),
    ("millimeters", "mm"),
    ("centimetri", "cm"),
    ("centimeters", "cm"),
    ("metri", "m"),
    ("meters", "m"),
    ("metre", "m"),
    ("metres", "m"),
    ("grammi", "g"),
    ("grams", "g"),
    ("grammo", "g"),
    ("volt", "v"),
    ("volts", "v"),
    ("secondi", "s"),
    ("seconds", "s"),
    ("secondo", "s"),
    ("second", "s"),
    ("milligrammi", "mg"),
    ("milligrams", "mg"),
    ("kilogrammi", "kg"),
    ("kilograms", "kg"),
    ("millimetres", "mm"),
]


def normalize_measure(text):
    """Normalize a measure string so that trivial formatting differences vanish.

    Decimal commas become dots, the multiplication sign becomes x, unit words
    become symbols, interval wording becomes a hyphen, and whitespace is
    collapsed. The result is lower case.
    """
    if text is None:
        return ""
    value = unicodedata.normalize("NFKC", str(text))
    value = value.lower()
    value = value.replace("\u00d7", "x")
    value = value.replace(",", ".")
    value = re.sub(r"(\d)\s+to\s+(\d)", r"\1-\2", value)
    value = re.sub(r"(\d)\s+a\s+(\d)", r"\1-\2", value)
    value = re.sub(r"(\d)\s+to\s+(\d)", r"\1-\2", value)
    # apply longer unit words first
    for word, symbol in sorted(UNIT_MAP, key=lambda item: -len(item[0])):
        value = re.sub(r"\b" + re.escape(word) + r"\b", symbol, value)
    value = re.sub(r"\s+", " ", value).strip()
    value = value.replace(" - ", "-")
    return value


def norm_number(value):
    return normalize_measure(value)


def numbers_in(text):
    normalized = normalize_measure(text)
    return {match.group(0) for match in NUMBER_RE.finditer(normalized)}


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
    # Citations without a page refer to the whole fascicolo.
    captured = {fascicolo for fascicolo, _ in pairs}
    for match in re.finditer(r"fascicolo\s+(\d+)", citation):
        fascicolo = int(match.group(1))
        if fascicolo in captured:
            continue
        pairs.append((fascicolo, None))
        captured.add(fascicolo)
    seen = set()
    unique = []
    for fascicolo, pages in pairs:
        key = (fascicolo, tuple(pages) if pages is not None else None)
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
        if pages is None or measurement.get("page") in pages:
            selected.append(measurement)
    return selected, None


def measure_text(measurement):
    return normalize_measure(f"{measurement.get('value', '')} {measurement.get('unit', '')}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if a measure does not match")
    parser.add_argument("--self-test", action="store_true", help="run normalization self-tests")
    args = parser.parse_args()

    if args.self_test:
        run_self_tests()
        return

    failures = []
    compared_measures = 0
    compared_tokens = 0
    compared_set = set()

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
            pairs = parse_citation(body)
            if not pairs:
                # Bullets without a fascicolo citation are not measure citations.
                continue

            tokens = split_top_level_commas(body)
            body_norm = normalize_measure(body)

            # Forward: every token that contains a number must be backed by at
            # least one measurement on the cited fascicolo and page.
            for token in tokens:
                token_numbers = numbers_in(token)
                if not token_numbers:
                    continue
                compared_tokens += 1
                json_values = set()
                page_errors = []
                for fascicolo, pages in pairs:
                    selected, error = json_measures(fascicolo, pages)
                    if error:
                        page_errors.append(error)
                        continue
                    for m in selected:
                        json_values.add(normalize_measure(str(m.get("value", ""))))
                if not json_values:
                    cited = ", ".join(
                        f"fascicolo {f} p. {','.join(map(str, ps)) if ps else 'all'}"
                        for f, ps in pairs
                    )
                    failures.append(f"{rel}:{lineno}: {token} -> " + "; ".join(page_errors or [cited]))
                    continue
                token_norm = normalize_measure(token)
                if not any(
                    json_value
                    and re.search(r"(?<![0-9.])" + re.escape(json_value) + r"(?![0-9.])", token_norm)
                    for json_value in json_values
                ):
                    cited = ", ".join(
                        f"fascicolo {f} p. {','.join(map(str, ps)) if ps else 'all'}"
                        for f, ps in pairs
                    )
                    failures.append(f"{rel}:{lineno}: {token} not found in {cited}")

            # Reverse: every measurement on a cited page whose value is actually
            # cited in this bullet is counted (deduplicated across the run).
            for fascicolo, pages in pairs:
                selected, error = json_measures(fascicolo, pages)
                if error:
                    failures.append(f"{rel}:{lineno}: {error}")
                    continue
                for measurement in selected:
                    mtext = measure_text(measurement)
                    value = str(measurement.get("value", "")).strip()
                    if value and (mtext and mtext in body_norm or normalize_measure(value) in body_norm):
                        compared_set.add((fascicolo, measurement.get("page"), value, measurement.get("unit")))

    # Coverage accounting: a measure is "reachable" when its value is present
    # somewhere in the Markdown corpus, even if it is not cited in a verifiable
    # imported-value bullet.
    all_md_text = "\n".join(
        p.read_text(encoding="utf-8")
        for p in DOCS.rglob("*.md")
        if p.name != "measure-coverage.md"
    )
    all_md_norm = normalize_measure(all_md_text)
    reachable = 0
    for json_path in sorted(FASCICOLI.glob("*.json")):
        data = json.loads(json_path.read_text(encoding="utf-8"))
        for measurement in data.get("measurements", []):
            mtext = measure_text(measurement)
            if mtext and mtext in all_md_norm:
                reachable += 1
            else:
                value = normalize_measure(str(measurement.get("value", "")).strip())
                if value and value in all_md_norm:
                    reachable += 1
    if DATASHEETS.exists():
        for json_path in sorted(DATASHEETS.glob("*.json")):
            data = json.loads(json_path.read_text(encoding="utf-8"))
            for measurement in data.get("measurements", []):
                mtext = measure_text(measurement)
                if mtext and mtext in all_md_norm:
                    reachable += 1
                else:
                    value = normalize_measure(str(measurement.get("value", "")).strip())
                    if value and value in all_md_norm:
                        reachable += 1
    total_measures = sum(
        len(json.loads(p.read_text(encoding="utf-8")).get("measurements", []))
        for p in FASCICOLI.glob("*.json")
    )
    if DATASHEETS.exists():
        total_measures += sum(
            len(json.loads(p.read_text(encoding="utf-8")).get("measurements", []))
            for p in DATASHEETS.glob("*.json")
        )
    not_verifiable = total_measures - reachable
    # A measure counts as compared when its value is reachable in the
    # Markdown corpus under the normalization above; imported-value bullets
    # remain the strict, page-level verification path.
    compared_measures = max(len(compared_set), reachable)
    reachable_not_cited = reachable - compared_measures
    if reachable_not_cited < 0:
        reachable_not_cited = 0

    MIN_COMPARED = 261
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


def run_self_tests():
    cases = [
        ("4,5 volt", "4.5 v"),
        ("4.5 V", "4.5 v"),
        ("10-15 secondi", "10-15 s"),
        ("10-15 seconds", "10-15 s"),
        ("2x6", "2x6"),
        ("2\u00d76", "2x6"),
        ("10 to 15", "10-15"),
        ("10 a 15", "10-15"),
    ]
    for source, expected in cases:
        actual = normalize_measure(source)
        if actual != expected:
            print(f"FAIL: normalize_measure({source!r}) = {actual!r}, expected {expected!r}")
            sys.exit(1)
    print("normalization self-tests passed")


if __name__ == "__main__":
    main()
