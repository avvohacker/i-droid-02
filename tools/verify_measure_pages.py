#!/usr/bin/env python3
"""Verify that every measure in docs/measures.json points at the page where its
value is actually printed.

Usage:
    python3 tools/verify_measure_pages.py
    python3 tools/verify_measure_pages.py --check

For each measure the script resolves source_key to a file under sources/ (or to
a fascicolo PDF that is not shipped in the repository), opens the page given by
source_page, and checks that the measure's value appears on that page.

Verdicts:
    ok            value found on the declared page
    page-mismatch value found in the same document, but on a different page
    value-missing  value not found anywhere in the document
    no-page       source_page is missing/invalid, or the source file is absent
"""

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
MEASURES = DOCS / "measures.json"
SOURCES = ROOT / "sources"

try:
    from pypdf import PdfReader
except Exception:  # pragma: no cover - pypdf is required at runtime
    PdfReader = None


def norm(text):
    if text is None:
        return ""
    value = str(text).lower()
    value = value.replace("\u00d7", "x")
    value = value.replace(",", ".")
    # drop all whitespace so "2.4 - 921.6" matches "2.4-921.6"
    value = re.sub(r"\s+", "", value)
    return value


NUMBER_TOKEN_RE = re.compile(r"\d+(?:[.,]\d+)?")


def _canon(token):
    token = token.replace(",", ".")
    if "." in token:
        token = token.rstrip("0").rstrip(".")
    return token


def numbers_in(text):
    """Return the set of numeric tokens found in text, normalised to dots.

    Trailing zeros are dropped, so 1.70 in a datasheet table matches the
    measure value 1.7.
    """
    return {_canon(t) for t in NUMBER_TOKEN_RE.findall(str(text or ""))}


def source_path(source_key):
    if not source_key:
        return None
    key = str(source_key).strip()
    if key.lower().startswith("fascicolo"):
        return None
    candidate = SOURCES / (key.lower() + ".pdf")
    if candidate.is_file():
        return candidate
    # allow a key that already carries an extension
    candidate = SOURCES / key
    if candidate.is_file():
        return candidate
    return None


def page_text(path, page_number):
    if PdfReader is None:
        raise RuntimeError("pypdf is required to read PDF sources")
    reader = PdfReader(str(path))
    if page_number < 1 or page_number > len(reader.pages):
        return None
    try:
        return reader.pages[page_number - 1].extract_text() or ""
    except Exception:
        return ""


def all_pages_text(path):
    if PdfReader is None:
        raise RuntimeError("pypdf is required to read PDF sources")
    reader = PdfReader(str(path))
    out = []
    for page in reader.pages:
        try:
            out.append(page.extract_text() or "")
        except Exception:
            out.append("")
    return out


def classify(measure):
    source_key = measure.get("source_key")
    source_page = measure.get("source_page")
    value = measure.get("valore", measure.get("value", ""))
    path = source_path(source_key)

    # no-page: missing/invalid page or missing source file
    try:
        page_number = int(source_page)
    except (TypeError, ValueError):
        page_number = None
    if page_number is None or path is None:
        return "no-page"

    pages = all_pages_text(path)
    if page_number < 1 or page_number > len(pages):
        return "no-page"

    value_numbers = numbers_in(value)
    if not value_numbers:
        needle = norm(value)
        if needle and needle in norm(pages[page_number - 1]):
            return "ok"
        for idx, text in enumerate(pages, 1):
            if idx == page_number:
                continue
            if needle and needle in norm(text):
                return "page-mismatch"
        return "value-missing"

    page_numbers = numbers_in(pages[page_number - 1])
    if value_numbers.issubset(page_numbers):
        return "ok"

    for idx, text in enumerate(pages, 1):
        if idx == page_number:
            continue
        if value_numbers.issubset(numbers_in(text)):
            return "page-mismatch"

    return "value-missing"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true",
                        help="exit non-zero on page-mismatch or value-missing")
    args = parser.parse_args()

    if not MEASURES.is_file():
        print(f"ERROR: {MEASURES} does not exist", file=sys.stderr)
        sys.exit(1)

    data = json.loads(MEASURES.read_text(encoding="utf-8"))
    measures = data.get("measures", data if isinstance(data, list) else [])

    counts = {"ok": 0, "page-mismatch": 0, "value-missing": 0, "no-page": 0}
    offenders = []
    for m in measures:
        verdict = classify(m)
        counts[verdict] += 1
        if verdict in ("page-mismatch", "value-missing"):
            offenders.append((m.get("id"), m.get("source_key"), m.get("source_page"),
                             m.get("valore", m.get("value")), verdict))

    total = len(measures)
    with_page = sum(1 for m in measures if m.get("source_page") is not None)
    print(f"measures: {total}")
    print(f"with source_page: {with_page}")
    for verdict in ("ok", "page-mismatch", "value-missing", "no-page"):
        print(f"{verdict}: {counts[verdict]}")

    if offenders:
        print("\noffenders:")
        for oid, key, page, value, verdict in offenders:
            print(f"  {oid} ({key}, p.{page}): {value!r} -> {verdict}")

    if args.check and (counts["page-mismatch"] or counts["value-missing"]):
        sys.exit(1)


if __name__ == "__main__":
    main()
