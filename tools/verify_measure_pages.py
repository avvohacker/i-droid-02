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
    ok-datasheet  fascicolo measure whose datasheet counterpart value is
                  found on the declared datasheet page (verdict "matches")
    conflict      fascicolo and datasheet values differ; both sources and
                  pages are recorded, no source is chosen over the other
    page-mismatch value found in the same document, but on a different page
    value-missing  value not found anywhere in the document
    no-page       source file is absent from the repository (for fascicolo
                  measures: the fascicolo PDF is not shipped). Every no-page
                  measure must carry a no_page_reason in its JSON card.
"""

import argparse
import json
import re
import subprocess
import sys
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
MEASURES = DOCS / "measures.json"
SOURCES = ROOT / "sources"
CACHE_DIR = SOURCES / ".text_cache"

try:
    from pypdf import PdfReader
except Exception:  # pragma: no cover - pypdf is required at runtime
    PdfReader = None

EXTRACT_TIMEOUT_SECONDS = 60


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


def _cache_key(path):
    st = path.stat()
    return f"{path.name}_{st.st_size}_{int(st.st_mtime)}"


def _cache_file(path):
    CACHE_DIR.mkdir(parents=True, exist_ok=True)
    return CACHE_DIR / (_cache_key(path) + ".json")


def _extract_subprocess(path):
    """Extract text from every page of path using a subprocess with timeout.

    Returns a list of strings (one per page), or [] on timeout/failure.
    """
    script = (
        "import json,sys\n"
        "from pypdf import PdfReader\n"
        "r=PdfReader(sys.argv[1])\n"
        "out=[]\n"
        "for p in r.pages:\n"
        "    try: out.append(p.extract_text() or '')\n"
        "    except: out.append('')\n"
        "print(json.dumps(out))\n"
    )
    try:
        result = subprocess.run(
            [sys.executable, "-c", script, str(path)],
            capture_output=True, text=True, timeout=EXTRACT_TIMEOUT_SECONDS,
        )
        if result.returncode == 0:
            return json.loads(result.stdout)
    except subprocess.TimeoutExpired:
        pass
    except Exception:
        pass
    return []


def all_pages_text(path):
    """Return list of page texts for path, using disk cache when available."""
    if PdfReader is None:
        raise RuntimeError("pypdf is required to read PDF sources")
    path = Path(path)
    cf = _cache_file(path)
    if cf.is_file():
        try:
            cached = json.loads(cf.read_text(encoding="utf-8"))
            if isinstance(cached, list) and len(cached) > 0:
                return cached
        except Exception:
            pass
    # Extract with timeout
    pages = _extract_subprocess(path)
    # Save to cache (only if non-empty)
    if pages:
        try:
            cf.write_text(json.dumps(pages, ensure_ascii=False), encoding="utf-8")
        except Exception:
            pass
    return pages


def page_text(path, page_number):
    pages = all_pages_text(path)
    if page_number < 1 or page_number > len(pages):
        return None
    return pages[page_number - 1]


def _value_on_page(value, text):
    value_numbers = numbers_in(value)
    if not value_numbers:
        needle = norm(value)
        return bool(needle) and needle in norm(text)
    return value_numbers.issubset(numbers_in(text))


def classify(measure):
    source_key = measure.get("source_key")
    source_page = measure.get("source_page")
    value = measure.get("valore", measure.get("value", ""))
    path = source_path(source_key)

    # Fascicolo measures: the fascicolo PDF is not in the repository, so the
    # only verifiable page is the datasheet page recorded on the measure.
    if str(source_key or "").lower().startswith("fascicolo"):
        return _classify_fascicolo(measure, value)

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


def _classify_fascicolo(measure, value):
    """Verdict for a fascicolo measure (its own PDF is not in the repo)."""
    datasheet_key = measure.get("datasheet_key")
    datasheet_page = measure.get("datasheet_page")
    path = source_path(datasheet_key) if datasheet_key else None
    try:
        page_number = int(datasheet_page)
    except (TypeError, ValueError):
        page_number = None
    if path is None or page_number is None:
        return "no-page"

    pages = all_pages_text(path)
    if page_number < 1 or page_number > len(pages):
        return "no-page"

    recorded = measure.get("datasheet_verdict") or ""
    if recorded == "conflict":
        # Both values are recorded with their sources; the datasheet value
        # must still be present on its page.
        target = measure.get("datasheet_value") or value
        if _value_on_page(target, pages[page_number - 1]):
            return "conflict"
        return "value-missing"
    if recorded in ("different-quantity",):
        # The datasheet covers a related but different quantity (for
        # example class 2 operation instead of a range in metres). The
        # recorded datasheet value must be present on its page.
        target = measure.get("datasheet_value") or value
        if _value_on_page(target, pages[page_number - 1]):
            return "ok-datasheet"
        return "value-missing"

    # Default: the datasheet counterpart must carry the same numeric value
    # as the fascicolo measure and be present on the declared page.
    target = measure.get("datasheet_value")
    if target is None:
        target = value
    if _value_on_page(target, pages[page_number - 1]):
        if numbers_in(target) == numbers_in(value):
            return "ok-datasheet"
        return "conflict"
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

    counts = {"ok": 0, "ok-datasheet": 0, "conflict": 0,
              "page-mismatch": 0, "value-missing": 0, "no-page": 0}
    offenders = []
    for m in measures:
        verdict = classify(m)
        counts[verdict] += 1
        if verdict in ("page-mismatch", "value-missing"):
            offenders.append((m.get("id"), m.get("source_key"), m.get("source_page"),
                             m.get("valore", m.get("value")), verdict))
        if verdict == "no-page" and not m.get("no_page_reason"):
            offenders.append((m.get("id"), m.get("source_key"), m.get("source_page"),
                             m.get("valore", m.get("value")), "no-page without no_page_reason"))

    total = len(measures)
    with_page = sum(1 for m in measures if m.get("source_page") is not None)
    print(f"measures: {total}")
    print(f"with source_page: {with_page}")
    for verdict in ("ok", "ok-datasheet", "conflict", "page-mismatch", "value-missing", "no-page"):
        print(f"{verdict}: {counts[verdict]}")

    if offenders:
        print("\noffenders:")
        for oid, key, page, value, verdict in offenders:
            print(f"  {oid} ({key}, p.{page}): {value!r} -> {verdict}")

    missing_reason = any(o[4] == "no-page without no_page_reason" for o in offenders)
    if args.check and (counts["page-mismatch"] or counts["value-missing"] or missing_reason):
        sys.exit(1)


if __name__ == "__main__":
    main()
