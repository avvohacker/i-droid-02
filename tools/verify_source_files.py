#!/usr/bin/env python3
"""Verify that docs/data/sources-files.json matches the real PDF files.

Usage:
    python3 tools/verify_source_files.py
    python3 tools/verify_source_files.py --check
    python3 tools/verify_source_files.py --registry PATH --check
        verify an alternative registry copy (used by the negative test)

For every registry entry with status "downloaded" the script checks, against
the file in the repository:

    1. the file exists at the path declared in the registry
    2. the SHA-256 computed on the file equals the recorded SHA-256
       (and the recorded byte size equals the file size)
    3. the recorded page count equals the real page count
    4. every measure that cites this datasheet reports a page inside the
       real page range

Verdicts, one per registry entry (the offending entry is always named):

    registry-ok      all four checks pass
    metadata-only    legitimate case, distinct from the defects below: the
                     document is not downloadable, so no file is expected;
                     the entry must carry a reason
    file-missing     the declared path does not exist in the repository
    hash-mismatch    the SHA-256 (or byte size) of the file differs
    pages-wrong      the recorded page count differs from the real count
    page-out-of-range a measure cites a page outside the real range

Exit code is 1 when any entry is file-missing, hash-mismatch, pages-wrong
or page-out-of-range; 0 otherwise. --check is accepted for CI parity with
the other tools; the verdicts are printed either way.
"""

import argparse
import hashlib
import json
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
REGISTRY = ROOT / "docs" / "data" / "sources-files.json"
MEASURES = ROOT / "docs" / "measures.json"

try:
    from pypdf import PdfReader
except Exception:  # pragma: no cover - pypdf is required at runtime
    PdfReader = None

DEFECTS = ("file-missing", "hash-mismatch", "pages-wrong", "page-out-of-range")


def _sha256(path):
    digest = hashlib.sha256()
    with open(path, "rb") as fh:
        for chunk in iter(lambda: fh.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def _page_count(path):
    if str(path).lower().endswith(".pdf"):
        if PdfReader is None:
            raise RuntimeError("pypdf is required to read PDF sources")
        return len(PdfReader(str(path)).pages)
    return None


def _citations(measures):
    """Map a lower-cased datasheet key to the pages measures cite for it.

    A measure cites a datasheet in two ways: directly, through source_key /
    source_page (the measure comes from that datasheet), and indirectly,
    through datasheet_key / datasheet_page (a fascicolo measure whose same
    quantity is also stated in that datasheet).
    """
    cited = {}
    for measure in measures:
        for key_field, page_field in (("source_key", "source_page"),
                                      ("datasheet_key", "datasheet_page")):
            key = measure.get(key_field)
            page = measure.get(page_field)
            if not key or page is None:
                continue
            if str(key).lower().startswith("fascicolo"):
                continue
            try:
                page_number = int(page)
            except (TypeError, ValueError):
                continue
            cited.setdefault(str(key).strip().lower(), []).append(
                (measure.get("id", "?"), page_number))
    return cited


def verify(registry, measures, root=ROOT):
    """Return (results, counts).

    results is a list of dicts with keys entry, verdict, detail.
    counts maps each verdict name to its number of entries.
    """
    cited = _citations(measures)
    counts = {"registry-ok": 0, "metadata-only": 0}
    for verdict in DEFECTS:
        counts[verdict] = 0
    results = []

    def record(entry_name, verdict, detail=""):
        counts[verdict] += 1
        results.append({"entry": entry_name, "verdict": verdict, "detail": detail})

    for entry in registry.get("files", []):
        declared = entry.get("file", "")
        name = declared or entry.get("sha256", "?")[:12]
        path = root / declared if declared else None
        # 1. the file exists at the declared path
        if path is None or not path.is_file():
            record(name, "file-missing", f"no file at {declared}")
            continue
        # 2. the SHA-256 (and byte size) computed on the file matches
        actual_hash = _sha256(path)
        actual_bytes = path.stat().st_size
        if actual_hash != entry.get("sha256") or actual_bytes != entry.get("bytes"):
            record(
                name, "hash-mismatch",
                f"registry sha256={entry.get('sha256')} bytes={entry.get('bytes')}; "
                f"file sha256={actual_hash} bytes={actual_bytes}")
            continue
        # 3. the recorded page count matches the real one
        try:
            actual_pages = _page_count(path)
        except Exception as exc:  # unreadable PDF: page count cannot match
            record(name, "pages-wrong", f"cannot read pages: {exc}")
            continue
        if actual_pages is not None and actual_pages != entry.get("pages"):
            record(
                name, "pages-wrong",
                f"registry pages={entry.get('pages')}; file pages={actual_pages}")
            continue
        # 4. every citing measure reports a page inside the real range
        key = Path(declared).stem.lower()
        bad = [(mid, page) for mid, page in cited.get(key, [])
               if actual_pages is not None and (page < 1 or page > actual_pages)]
        if bad:
            named = ", ".join(f"{mid} p.{page}" for mid, page in bad)
            record(name, "page-out-of-range",
                   f"real range 1-{actual_pages}; cited: {named}")
            continue
        record(name, "registry-ok")

    for entry in registry.get("metadata_only", []):
        name = entry.get("sigla", "?")
        if entry.get("status") == "metadata-only" and entry.get("reason"):
            record(name, "metadata-only", "no file expected; reason recorded")
        else:
            # A metadata-only claim without a reason is not the legitimate
            # case: it hides a missing file, so it is graded as file-missing.
            record(name, "file-missing",
                   "metadata-only entry without a reason")
    return results, counts


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true",
                        help="exit non-zero when any registry entry is defective")
    parser.add_argument("--registry", default=str(REGISTRY),
                        help="registry JSON to verify (default: the committed one)")
    args = parser.parse_args()

    registry_path = Path(args.registry)
    if not registry_path.is_file():
        print(f"ERROR: {registry_path} does not exist", file=sys.stderr)
        sys.exit(1)
    registry = json.loads(registry_path.read_text(encoding="utf-8"))
    measures = []
    if MEASURES.is_file():
        data = json.loads(MEASURES.read_text(encoding="utf-8"))
        measures = data.get("measures", data if isinstance(data, list) else [])

    results, counts = verify(registry, measures)

    for item in results:
        line = f"{item['verdict']}: {item['entry']}"
        if item["detail"]:
            line += f" ({item['detail']})"
        print(line)
    print()
    print(f"entries: {len(results)}")
    print(f"registry-ok: {counts['registry-ok']}")
    print(f"file-missing: {counts['file-missing']}")
    print(f"hash-mismatch: {counts['hash-mismatch']}")
    print(f"pages-wrong: {counts['pages-wrong']}")
    print(f"page-out-of-range: {counts['page-out-of-range']}")
    print(f"metadata-only: {counts['metadata-only']}")

    if any(counts[verdict] for verdict in DEFECTS):
        sys.exit(1)


if __name__ == "__main__":
    main()
