#!/usr/bin/env python3
"""Defensibility check for docs/measures.json.

Usage:
    python3 tools/check_measure_defensibility.py
    python3 tools/check_measure_defensibility.py --check

Exits non-zero (and lists the offending entries) when any measure cannot be
defended on the held sources:

    1. no source file, or a source file not held in the repository;
    2. no page/slide locator, or a locator outside the held file's range;
    3. no unit, or a unit whose significant word does not appear in the held
       source text;
    4. orphan: the measure id is not cited by any page under docs/;
    5. two entries state the same quantity for the same component (same sigla,
       grandezza and unit) with different values and no note marking one as ours.

A measure is "ours" (a converted/summed/rounded value) when its entry carries
a truthy "ours"/"derived" field or a "note" beginning with "ours".
"""
import argparse
import glob
import json
import os
import re
import sys
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
MEASURES = DOCS / "measures.json"
SOURCES_FILES = DOCS / "data" / "sources-files.json"
FASCICOLI = DOCS / "data" / "fascicoli"
SCANS = ROOT / "sources" / "scans"
OUTSIDE = ROOT / "sources" / "outside"

HELD_FASCICOLI = {11, 14, 15, 23, 28, 29}


def load_measures():
    data = json.loads(MEASURES.read_text(encoding="utf-8"))
    return data.get("measures", data if isinstance(data, list) else [])


def parse_printed_range(s):
    m = re.match(r"(\d+)\s*-\s*(\d+)", str(s))
    if m:
        return set(range(int(m.group(1)), int(m.group(2)) + 1))
    try:
        return {int(s)}
    except (TypeError, ValueError):
        return None


def source_file_and_text(m):
    """Return (path_or_None, text, page_range_set_or_None, is_held)."""
    sk = str(m.get("source_key", "")).strip()
    if sk.lower().startswith("fascicolo"):
        try:
            n = int(sk.split()[-1])
        except (ValueError, IndexError):
            return None, "", None, False
        card = FASCICOLI / f"{n:02d}.json"
        if not card.is_file():
            return None, "", None, False
        data = json.loads(card.read_text(encoding="utf-8"))
        rng = parse_printed_range(data.get("pages_printed"))
        # held only if a scan copy exists
        held = n in HELD_FASCICOLI and (SCANS / str(n)).is_dir()
        text = ""
        if held:
            parts = []
            for txt in sorted(glob.glob(str(SCANS / str(n) / "page-*.txt"))):
                parts.append(Path(txt).read_text(encoding="utf-8", errors="ignore"))
            extra = DOCS / "data" / f"fascicolo{n}_text.txt"
            if extra.is_file():
                parts.append(extra.read_text(encoding="utf-8", errors="ignore"))
            text = "\n".join(parts).lower()
        return card, text, rng, held
    # datasheet sigla
    reg = json.loads(SOURCES_FILES.read_text(encoding="utf-8"))
    entry = None
    for f in reg.get("files", []):
        if Path(f.get("file", "")).stem.upper() == sk.upper():
            entry = f
            break
    if entry is None:
        return None, "", None, False
    path = ROOT / entry.get("file", "")
    held = path.is_file()
    text = ""
    if held:
        try:
            from pypdf import PdfReader
            import contextlib, io
            with contextlib.redirect_stderr(io.StringIO()):
                r = PdfReader(str(path))
                text = "\n".join((pg.extract_text() or "") for pg in r.pages).lower()
        except Exception:
            text = ""
    rng = set(range(1, int(entry.get("pages", 0)) + 1)) if entry.get("pages") else None
    return path if held else None, text, rng, held


def sig_words(unit):
    toks = set(re.findall(r"[a-zA-Z]{2,}", unit))
    toks |= set(re.findall(r"[a-zA-Z]{2,}", re.sub(r"([a-z])([A-Z])", r"\1 \2", unit)))
    return [w for w in toks]


def is_ours(m):
    if m.get("ours") or m.get("derived"):
        return True
    note = m.get("note")
    if isinstance(note, str) and note.strip().lower().startswith("ours"):
        return True
    return False


def main():
    measures = load_measures()
    # orphan check: id must appear in at least one docs file (excluding measures.json)
    corpus = ""
    for path in DOCS.rglob("*"):
        if not path.is_file():
            continue
        if path.name == "measures.json":
            continue
        if path.suffix not in (".md", ".html", ".json", ".txt", ".yml", ".yaml"):
            continue
        try:
            corpus += path.read_text(encoding="utf-8", errors="ignore") + "\n"
        except Exception:
            pass

    flagged = []  # list of (id, reason)
    register_only = []

    for m in measures:
        mid = m.get("id", "?")
        reasons = []

        # 1. source file held
        path, text, rng, held = source_file_and_text(m)
        if path is None or not (path.is_file() if hasattr(path, "is_file") else os.path.isfile(path)):
            reasons.append("no held source file")

        # 2. page/slide locator
        sp = m.get("source_page")
        if sp is None and not m.get("no_page_reason"):
            reasons.append("no page/slide locator")
        elif sp is not None:
            # range string?
            if isinstance(sp, str):
                # "12-14" style
                r = parse_printed_range(sp)
                if r is None or (rng is not None and not (r & rng)):
                    reasons.append(f"locator {sp!r} matches no held page")
            else:
                try:
                    pnum = int(sp)
                except (TypeError, ValueError):
                    reasons.append(f"locator {sp!r} is not an integer")
                    pnum = None
                if pnum is not None and rng is not None and pnum not in rng:
                    reasons.append(f"page {pnum} outside held range")

        # 3. unit
        unit = (m.get("unità") or "").strip()
        if not unit:
            reasons.append("no unit")
        elif held and text:
            words = sig_words(unit)
            if words:
                low = text
                # special-case degree units (font encoding)
                if "deg" in unit.lower():
                    if not any(tok in low for tok in ("deg", "°", "degree", "celsius")):
                        reasons.append(f"unit {unit!r} not in held text")
                elif not any(w.lower() in low for w in words):
                    reasons.append(f"unit {unit!r} not in held text")

        # 4a. orphan: not cited by any page under docs/ at all
        if mid not in corpus:
            reasons.append("orphan: not cited by any page under docs/")

        # 4b. register-only: not cited by any content page.
        #     Computed the same way as build_measures_json.py (scan docs/*.md,
        #     excluding measure-provenance.md), so the check and the register
        #     cannot drift. The stored cited_by_page field must agree.
        content_corpus_local = ""
        for path in DOCS.rglob("*.md"):
            if not path.is_file():
                continue
            if path.name == "measure-provenance.md":
                continue
            if "reports" in path.parts:
                continue
            try:
                content_corpus_local += path.read_text(encoding="utf-8", errors="ignore") + "\n"
            except Exception:
                pass
        computed_cited = mid in content_corpus_local
        stored_cited = m.get("cited_by_page")
        if stored_cited is not None and bool(stored_cited) != computed_cited:
            reasons.append("drift: cited_by_page field disagrees with docs/")
        if not computed_cited:
            register_only.append(mid)

        if reasons:
            flagged.append((mid, reasons))

    # 5. contradictions: same (sigla, grandezza, unit), different values, no ours
    groups = defaultdict(list)
    for m in measures:
        key = (m.get("sigla"), m.get("grandezza"), m.get("unità"))
        groups[key].append(m)
    for key, members in groups.items():
        vals = set(str(m.get("valore")) for m in members)
        if len(members) > 1 and len(vals) > 1:
            if not any(is_ours(m) for m in members):
                for m in members:
                    flagged.append((m.get("id", "?"),
                                    [f"contradiction: same quantity {key!r} with differing values "
                                     f"{sorted(vals)} and no 'ours' note"]))

    # de-dup preserving order
    seen = set()
    unique = []
    for mid, reasons in flagged:
        for r in reasons:
            k = (mid, r)
            if k in seen:
                continue
            seen.add(k)
            unique.append((mid, r))

    for mid, reason in unique:
        print(f"FLAGGED: {mid}: {reason}")

    print()
    if register_only:
        print("register-only (exist in the register, not used by a content page):")
        for mid in register_only:
            print(f"  {mid}")
        print()
    print(f"checked: {len(measures)} entries; flagged: {len(unique)}; register-only: {len(register_only)}")

    if unique:
        sys.exit(1)
    print("all entries defensible")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if any entry is flagged")
    args = parser.parse_args()
    main()
