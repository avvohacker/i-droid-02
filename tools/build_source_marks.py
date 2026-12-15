#!/usr/bin/env python3
"""Add registry-backed source marks to prose pages.

Usage:
    python3 tools/build_source_marks.py            write the marks
    python3 tools/build_source_marks.py --check   exit non-zero if a page is out of date

What this tool does, in plain words:

1. It reads the measures register (`docs/measures.json`) and the page
   claims in each scanned page, with the same classifier that
   `tools/verify_prose_claims.py` uses. A claim is:

   - `fonte` when the register holds a matching measure (verdict
     `verified`, or a `duplicate-unit` restatement of a register measure);
   - `senza fonte` when the claim is a real measure with no register entry
     (subgroup `no-source`).

   Other claim shapes (false readings of the tool, prose, table rows, and
   pages that a generator already owns) get no mark. A mark is never
   written by hand: it is rebuilt from the register at every control run.

2. Next to each marked measure it writes one of the two states only:
   `fonte` (linked to the register entry, for example
   `[fonte](measures.json#LM35-001)`) or `senza fonte` (plain text, no
   link). A measure without a source stays visible and marked; this tool
   never removes a measure from a page.

3. At the top of each page it writes the counts: how many measures have a
   source and how many have none on that page. It also writes the site
   totals to `docs/source-marks.json`, which the status page reads.

4. With `--check` it fails when a page differs from the rebuilt content.
   So if a register entry is removed on a copy, the next control run
   complains: the rebuilt page would show `senza fonte` where the
   committed page shows `fonte`.

The register link uses the measure id as the page fragment
(`measures.json#LM35-001`). Measure ids are not HTML anchors in raw JSON,
so the fragment names the register entry for a reader who opens the file.
"""

import argparse
import json
import re
import sys
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
MEASURES_PATH = DOCS / "measures.json"
SOURCES_PATH = DOCS / "data" / "sources-files.json"
SUMMARY_PATH = DOCS / "source-marks.json"

sys.path.insert(0, str(Path(__file__).resolve().parent))
import verify_prose_claims as vpc  # noqa: E402


def claim_state(verdict, subgroup):
    """Return `fonte`, `senza fonte`, or None (no mark) for one claim."""
    if verdict == "verified":
        return "fonte"
    if verdict == "unregistered" and subgroup == "duplicate-unit":
        return "fonte"
    if verdict == "unregistered" and subgroup == "no-source":
        return "senza fonte"
    return None


def _claim_pattern(number, unit):
    """Regex that finds `number unit` as written on a page.

    The claim number is canonical ("-40-85"), while the page may write
    "-40 to +85" or "40-85". Each end keeps its digits; signs, the word
    "to", and the range dash are flexible.
    """
    parts = vpc._range_parts(number)
    rendered = []
    for part in parts:
        digits = part.lstrip("-+")
        rendered.append(re.escape(digits).replace(r"\.", "[.,]"))
    number_pat = r"\s*(?:to|[-\u2013\u2014])\s*[-+]?\s*".join(rendered)
    # The microsecond unit is written either as "us" or as "µs" on the
    # page; accept both so the mark lands on the claim either way.
    if unit.lower() == "us":
        unit_pat = r"(?:µs|us|microseconds|micros)"
    else:
        unit_pat = re.escape(unit)
    return re.compile(
        r"[-+]?\s*" + number_pat + r"\s*\u00b0?\s*" + unit_pat + r"(?![A-Za-z0-9])",
        re.IGNORECASE)


def analyse_page(text, measures, sources_registry):
    """Return (results, index) for one page text.

    Each result keeps the sentence start line, the sentence, the claim,
    its state (`fonte` / `senza fonte` / None), the register measure ids
    that support it, and the offset just after the claim text in `text`
    (searched in document order, so a repeated measure advances).
    """
    index = vpc.build_registry_index(measures)
    sentences, _rows = vpc.sentences_of(text)
    line_starts = [0]
    for pos, char in enumerate(text):
        if char == "\n":
            line_starts.append(pos + 1)
    results = []
    pointer = 0
    for line_number, sentence in sentences:
        sentence_start = line_starts[line_number - 1] if line_number - 1 < len(line_starts) else 0
        for number, unit, raw_text, canon_unit in vpc.page_claims(sentence):
            verdict, matched, _detail = vpc.classify_claim(
                sentence, number, unit, canon_unit, raw_text, index)
            subgroup = None
            measure_ids = [m.get("id") for m in matched]
            if verdict == "unregistered":
                subgroup, duplicate = vpc.unregistered_subgroup(
                    sentence, number, unit, canon_unit, raw_text, index, "")
                if duplicate is not None:
                    measure_ids = [duplicate.get("id")]
            match = _claim_pattern(number, unit).search(text, max(pointer, sentence_start))
            if match is None:
                match = _claim_pattern(number, unit).search(text, sentence_start)
            insert_offset = None
            if match is not None:
                insert_offset = match.end()
                pointer = match.end()
            results.append({
                "line": line_number,
                "sentence": sentence,
                "number": number,
                "unit": unit,
                "verdict": verdict,
                "subgroup": subgroup,
                "state": claim_state(verdict, subgroup),
                "measure_ids": [m for m in measure_ids if m],
                "insert_offset": insert_offset,
            })
    return results, index


def page_counts(results):
    counts = Counter()
    for result in results:
        if result["state"] == "fonte":
            counts["fonte"] += 1
        elif result["state"] == "senza fonte":
            counts["senza fonte"] += 1
    return counts


def _relative_register_link(page_rel, measure_id):
    """Path from a page to `docs/measures.json`, with the entry id fragment."""
    page_dir = Path(page_rel).parent  # e.g. docs/hardware/modules
    depth = len(page_dir.parts) - 1  # directories below docs/
    prefix = "../" * depth
    return f"{prefix}measures.json#{measure_id}"


COUNT_LINE_RE = re.compile(
    r"^Measures on this page: \d+ with source \(fonte\), \d+ without source \(senza fonte\)\.\s*$")
COUNT_NOTE_RE = re.compile(
    r"^Source marks are generated from the measures register \(`measures\.json`\); .*?\(senza fonte\)\.$")


def _count_block(counts, rel):
    return [
        f"Measures on this page: {counts.get('fonte', 0)} with source (fonte), "
        f"{counts.get('senza fonte', 0)} without source (senza fonte).",
        "",
        "Source marks are generated from the measures register (`measures.json`); "
        "a measure marked fonte links to its register entry, and a measure without "
        "a register entry stays visible and is marked (senza fonte).",
        "",
    ]


COUNT_BLOCK_LINES = 4  # count line, blank, note, blank


def _strip_old_count(lines):
    """Remove the generated count block wherever it appears.

    The block is: a blank separator, the count line, a blank line, the
    note line, and a blank line. The old block can sit at the top of the
    page (after the heading) or, after a hand edit, anywhere. Removing
    the whole block leaves one blank line between the heading and the
    text that followed the block, which matches a fresh insertion.
    """
    out = []
    i = 0
    while i < len(lines):
        if COUNT_LINE_RE.match(lines[i]):
            # Drop one preceding blank separator line, if present.
            if out and out[-1].strip() == "":
                out.pop()
            i += 1
            if i < len(lines) and lines[i].strip() == "":
                i += 1
            if i < len(lines) and COUNT_NOTE_RE.match(lines[i]):
                i += 1
                if i < len(lines) and lines[i].strip() == "":
                    i += 1
            continue
        out.append(lines[i])
        i += 1
    return out


MARK_RE = re.compile(
    r"\s*\[fonte\]\([^)]*\)"
    r"|\s+senza fonte(?=[\s.;,:)]|$)")


def _strip_old_marks(line):
    """Remove marks written by a previous run from a line.

    A mark sits right after its measure, so `16 bits senza fonte` and
    `240 us [fonte](...)` both lose the mark. A repeated senza-fonte mark
    (written twice for the same measure) is removed as a whole run.
    """
    out = MARK_RE.sub("", line)
    # A senza-fonte mark written twice in a row after a duplicate
    # analysis pass: collapse any remaining run to nothing.
    out = re.sub(r"(\s+senza fonte){2,}", "", out)
    return out.rstrip()


def _mark_line(line, marks, page_rel):
    """Append marks for one source line. marks: list of mark strings."""
    if not marks:
        return line
    stripped = line.rstrip()
    # Keep a trailing period outside the mark ("5 V [fonte](...)." reads
    # better than "5 V. [fonte](...)").
    suffix = ""
    if stripped.endswith("."):
        suffix = "."
        stripped = stripped[:-1].rstrip()
    return stripped + " " + " ".join(marks) + suffix


def render_page(path, text, measures, sources_registry):
    """Return (new_text, counts, touched) for one page.

    touched is True when the page carries any marked claim, including a
    page that is already up to date.
    """
    rel = "docs/" + path.relative_to(DOCS).as_posix()
    lines = text.splitlines()
    lines = [_strip_old_marks(line) for line in _strip_old_count(lines)]
    clean_text = "\n".join(lines) + ("\n" if text.endswith("\n") else "")
    results, _index = analyse_page(clean_text, measures, sources_registry)
    counts = page_counts(results)
    marked = [r for r in results if r["state"] is not None]
    if not marked:
        return text, counts, False

    # Each marked claim carries the offset just after its text in the
    # clean text (see analyse_page). Insertions run from the end of the
    # file, so earlier offsets stay valid.
    insertions = []
    for result in marked:
        if result["insert_offset"] is None:
            continue
        if result["state"] == "fonte" and result["measure_ids"]:
            mid = result["measure_ids"][0]
            mark = f"[fonte]({_relative_register_link(rel, mid)})"
        else:
            mark = "senza fonte"
        insertions.append((result["insert_offset"], f" {mark}"))
    insertions.sort(key=lambda item: -item[0])
    body = "\n".join(lines)
    for pos, insertion in insertions:
        body = body[:pos] + insertion + body[pos:]

    # Insert the count block after the first heading line.
    body_lines = body.splitlines()
    heading_idx = None
    for idx, line in enumerate(body_lines):
        if re.match(r"^#\s", line):
            heading_idx = idx
            break
    if heading_idx is None:
        return text, counts, False
    block = _count_block(counts, rel)
    insert_at = heading_idx + 1
    if insert_at < len(body_lines) and body_lines[insert_at].strip() == "":
        insert_at += 1
    body_lines[insert_at:insert_at] = [""] + block
    return "\n".join(body_lines) + "\n", counts, True


def scanned_pages():
    pages = []
    for path in sorted(DOCS.rglob("*.md")):
        rel = "docs/" + path.relative_to(DOCS).as_posix()
        if rel in vpc.GENERATED:
            continue
        if rel == "docs/status.md":
            continue
        # Generated pages that quote other pages verbatim would copy the
        # wrong relative links (../../ from a module page resolves above
        # docs/ from a top-level page), so they never receive marks.
        if rel in ("docs/work-graph.md", "docs/research/consistency.md"):
            continue
        if path.name == "source-marks.md":
            continue
        pages.append(path)
    return pages


def build_all(measures, sources_registry):
    """Return ({page_path: new_text}, summary) without writing files."""
    rendered = {}
    per_page = {}
    totals = Counter()
    touched = 0
    for path in scanned_pages():
        rel = "docs/" + path.relative_to(DOCS).as_posix()
        text = path.read_text(encoding="utf-8")
        new_text, counts, page_touched = render_page(path, text, measures, sources_registry)
        if new_text != text:
            rendered[path] = new_text
        if page_touched:
            touched += 1
        if counts.get("fonte") or counts.get("senza fonte"):
            per_page[rel] = {
                "fonte": counts.get("fonte", 0),
                "senza fonte": counts.get("senza fonte", 0),
            }
            totals.update(counts)
    summary = {
        "fonte": totals.get("fonte", 0),
        "senza fonte": totals.get("senza fonte", 0),
        "pages_touched": touched,
        "pages": per_page,
    }
    return rendered, summary


def load_registries():
    measures = json.loads(MEASURES_PATH.read_text(encoding="utf-8"))["measures"]
    sources = json.loads(SOURCES_PATH.read_text(encoding="utf-8"))
    return measures, sources


def render_summary(summary):
    return json.dumps(summary, indent=2, ensure_ascii=False, sort_keys=True) + "\n"


def site_totals():
    """Read the site totals written by this tool (used by the status page)."""
    try:
        data = json.loads(SUMMARY_PATH.read_text(encoding="utf-8"))
    except (OSError, json.JSONDecodeError):
        return {"fonte": 0, "senza fonte": 0, "pages_touched": 0}
    return data


def main():
    global DOCS, MEASURES_PATH, SOURCES_PATH, SUMMARY_PATH
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if a page is out of date")
    parser.add_argument("--docs-dir", default=str(DOCS), help="docs directory (default: docs/)")
    parser.add_argument("--measures", default=str(MEASURES_PATH), help="measures register JSON")
    args = parser.parse_args()

    DOCS = Path(args.docs_dir)
    MEASURES_PATH = DOCS / "measures.json"
    SOURCES_PATH = DOCS / "data" / "sources-files.json"
    SUMMARY_PATH = DOCS / "source-marks.json"

    measures, sources = load_registries()
    rendered, summary = build_all(measures, sources)
    summary_text = render_summary(summary)

    if args.check:
        problems = []
        for path, new_text in rendered.items():
            if path.read_text(encoding="utf-8") != new_text:
                problems.append(path)
        try:
            existing_summary = SUMMARY_PATH.read_text(encoding="utf-8")
        except OSError:
            existing_summary = ""
        if existing_summary != summary_text:
            problems.append(SUMMARY_PATH)
        if problems:
            for path in problems:
                print(f"source marks are out of date: {path}", file=sys.stderr)
            print("run: python3 tools/build_source_marks.py", file=sys.stderr)
            sys.exit(1)
        print(f"source marks are up to date ({summary['fonte']} fonte, "
              f"{summary['senza fonte']} senza fonte, {summary['pages_touched']} pages touched)")
        return

    for path, new_text in rendered.items():
        path.write_text(new_text, encoding="utf-8")
        print(f"wrote {path}")
    SUMMARY_PATH.write_text(summary_text, encoding="utf-8")
    print(f"wrote {SUMMARY_PATH} ({summary['fonte']} fonte, "
          f"{summary['senza fonte']} senza fonte, {summary['pages_touched']} pages touched)")


if __name__ == "__main__":
    main()
