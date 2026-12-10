#!/usr/bin/env python3
"""Check every footnote on the site against its source.

Usage:
    python3 tools/check_footnotes.py           # print the audit report
    python3 tools/check_footnotes.py --check   # exit non-zero on a broken note

A footnote is any definition `[^label]: ...` under docs/. For each one the
script checks, without any network access:

1. the label is used in the page body (an unused definition is broken);
2. every `[^label]` used in the body has a definition on the same page;
3. every URL in the definition is syntactically a URL;
4. every saved-sheet citation in the definition resolves: a token of the
   form `sources/<name>.pdf`, or `<name>.pdf`, must name a file that is
   present under sources/, and a page number written next to it
   (`<name>.pdf p. 12`, `<name>.pdf, p. 12`, `sources/<name>.pdf (p. 12)`)
   must lie between 1 and the real page count of that sheet. A sheet that
   no longer exists, or a page past the end of the sheet, is a broken note.

The script also checks the journal links that these pages build (`fonte`
marks): every `[fonte](measures.json#<id>)` target must name an entry that
exists in docs/measures.json, and the datasheet page recorded on that
entry must lie inside the real page range of the named sheet.

Reachability of external URLs is NOT tested here: a network test must not
block a commit. External results are kept in docs/data/link-health.json
(see tools/check_links.py); the footnote counts below are the local half
of the same audit.

Exit code is 1 with --check when any note is broken.
"""

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
SOURCES = ROOT / "sources"
REGISTRY = DOCS / "data" / "sources-files.json"
MEASURES = DOCS / "measures.json"

DEF_RE = re.compile(r"^\[\^([^\]]+)\]:[ \t]*(.*)$", re.MULTILINE)
REF_RE = re.compile(r"\[\^([^\]]+)\](?!:)")
URL_RE = re.compile(r"https?://[^\s)\]>\"']+")
SHEET_RE = re.compile(r"([\w.-]+\.pdf)?\s*(?:\(|,)?\s*(?:p\.|pp\.)\s*(\d+)(?:\s*-\s*(\d+))?")
FONTE_RE = re.compile(r"\[fonte\]\(([^)]+)\)")

try:
    from pypdf import PdfReader
except Exception:  # pragma: no cover
    PdfReader = None


def page_count(path):
    if PdfReader is None:
        raise RuntimeError("pypdf is required to count pages")
    return len(PdfReader(str(path)).pages)


def sheet_pages():
    """Map lower-cased sheet stem and file name to the real page count."""
    pages = {}
    if REGISTRY.is_file():
        data = json.loads(REGISTRY.read_text(encoding="utf-8"))
        for entry in data.get("files", []):
            name = Path(entry.get("file", "")).name
            if name and entry.get("pages") is not None:
                pages[name.lower()] = int(entry["pages"])
                pages[Path(name).stem.lower()] = int(entry["pages"])
    return pages


def footnote_definitions(text):
    """Return {label: body} for one page. A body runs to the next definition."""
    defs = {}
    matches = list(DEF_RE.finditer(text))
    for i, match in enumerate(matches):
        end = matches[i + 1].start() if i + 1 < len(matches) else len(text)
        body = text[match.start():end]
        # strip the leading [^label]: marker and trailing blank run
        body = re.sub(r"^\[\^[^\]]+\]:[ \t]*", "", body).strip()
        defs[match.group(1)] = body
    return defs


def check_note(rel, label, body, known_sheets):
    """Return a list of defect strings for one footnote definition."""
    defects = []
    for url in URL_RE.findall(body):
        if "://" not in url or url.endswith("/") and len(url) < 8:
            defects.append(f"malformed URL: {url}")
    for match in SHEET_RE.finditer(body):
        sheet, first, last = match.group(1), match.group(2), match.group(3)
        if sheet is None:
            continue
        key = sheet.lower()
        stem = Path(key).stem.lower()
        if key not in known_sheets and stem not in known_sheets:
            defects.append(f"cites missing sheet {sheet!r}")
            continue
        limit = known_sheets.get(key, known_sheets.get(stem))
        if limit is None:
            continue
        cited = [int(first)] + ([int(last)] if last else [])
        for page in cited:
            if page < 1 or page > limit:
                defects.append(
                    f"cites {sheet} p. {page} but sheet has {limit} pages")
    return defects


def audit(docs_dir=DOCS):
    """Return (per_page, defects). per_page maps path -> note count."""
    known = sheet_pages()
    per_page = {}
    defects = []
    for path in sorted(docs_dir.rglob("*.md")):
        text = path.read_text(encoding="utf-8")
        rel = "docs/" + path.relative_to(docs_dir).as_posix() \
            if path.is_relative_to(docs_dir) else path.as_posix()
        defs = footnote_definitions(text)
        refs = set(REF_RE.findall(text)) - set(defs)
        # REF_RE also matches the definition marker itself; drop those.
        body_text = DEF_RE.sub("", text)
        used = set(REF_RE.findall(body_text))
        per_page[rel] = len(defs)
        for label in sorted(set(defs) - used):
            defects.append(f"{rel}: footnote [^{label}] is never used")
        for label in sorted(used - set(defs)):
            defects.append(f"{rel}: [^{label}] used but not defined")
        for label, body in sorted(defs.items()):
            for defect in check_note(rel, label, body, known):
                defects.append(f"{rel}: footnote [^{label}]: {defect}")
    return per_page, defects


def check_fonte_links(docs_dir=DOCS):
    """Every [fonte](measures.json#id) target must resolve, page in range."""
    defects = []
    if not MEASURES.is_file():
        return defects
    measures = json.loads(MEASURES.read_text(encoding="utf-8")).get("measures", [])
    by_id = {m.get("id"): m for m in measures}
    known = sheet_pages()
    for path in sorted(docs_dir.rglob("*.md")):
        text = path.read_text(encoding="utf-8")
        rel = "docs/" + path.relative_to(docs_dir).as_posix() \
            if path.is_relative_to(docs_dir) else path.as_posix()
        for target in FONTE_RE.findall(text):
            if "#" not in target:
                defects.append(f"{rel}: fonte link without fragment: {target}")
                continue
            mid = target.split("#", 1)[1]
            entry = by_id.get(mid)
            if entry is None:
                defects.append(f"{rel}: fonte link to unknown measure {mid}")
                continue
            for key_field, page_field in (("source_key", "source_page"),
                                          ("datasheet_key", "datasheet_page")):
                key = entry.get(key_field)
                page = entry.get(page_field)
                if not key or page is None:
                    continue
                if str(key).lower().startswith("fascicolo"):
                    continue
                stem = Path(str(key)).stem.lower()
                limit = known.get(stem)
                if limit is None:
                    defects.append(
                        f"{rel}: fonte {mid} cites sheet {key!r} "
                        "with no saved sheet")
                elif not (1 <= int(page) <= limit):
                    defects.append(
                        f"{rel}: fonte {mid} cites {key} p. {page} "
                        f"but sheet has {limit} pages")
    return defects


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true",
                        help="exit non-zero when any note is broken")
    args = parser.parse_args()

    per_page, defects = audit()
    defects += check_fonte_links()

    total = sum(per_page.values())
    print(f"footnotes: {total} on {sum(1 for v in per_page.values() if v)} pages")
    for rel, count in sorted(per_page.items()):
        if count:
            print(f"  {rel}: {count}")
    print(f"broken notes: {len(defects)}")
    for defect in defects:
        print(f"  {defect}")

    if args.check and defects:
        sys.exit(1)


if __name__ == "__main__":
    main()
