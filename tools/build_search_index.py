#!/usr/bin/env python3
"""Build a client-side search index from the Markdown files in docs/.

Usage:
    python3 tools/build_search_index.py          # writes docs/data/search-index.json
    python3 tools/build_search_index.py --check  # exits non-zero if the index is stale

The index has one record per section (a heading and the text under it, up to
the next heading of the same or higher level). No Markdown is rendered; the
text is cleaned just enough for substring search.
"""

import argparse
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
OUTPUT = DOCS / "data" / "search-index.json"

FRONT_MATTER_RE = re.compile(r"^---\s*\n(.*?)\n---\s*\n", re.DOTALL)
HEADING_RE = re.compile(r"^(#{1,6})\s+(.+?)\s*$")

AREA_MAP = {
    "assembly": "montaggio",
    "hardware": "hardware",
    "repairs": "ricambi",
    "software": "software",
    "programming": "software",
    "research": "ricerca",
    "data": "dati",
}

ROOT_AREA_MAP = {
    "architecture.md": "hardware",
    "coverage.md": "dati",
    "index.md": "ricerca",
    "methodology.md": "ricerca",
    "next-steps.md": "ricerca",
    "path.md": "montaggio",
    "programming.md": "software",
    "software.md": "software",
    "sources.md": "ricerca",
    "status.md": "ricerca",
    "troubleshooting.md": "ricambi",
}


def area_for(relative_path):
    parts = relative_path.split("/")
    if parts[0] in AREA_MAP:
        return AREA_MAP[parts[0]]
    return ROOT_AREA_MAP.get(parts[0], "ricerca")


def slugify(text):
    text = re.sub(r"<[^>]+>", "", text)
    text = text.lower()
    text = re.sub(r"[^\w\s-]", "", text, flags=re.UNICODE)
    text = re.sub(r"\s+", "-", text.strip())
    text = re.sub(r"-+", "-", text)
    return text


def clean_text(text):
    # Remove fenced code markers but keep the code text.
    text = re.sub(r"```[a-zA-Z0-9_-]*\n", " ", text)
    text = text.replace("```", " ")
    # Turn links into their label text.
    text = re.sub(r"\[([^\]]+)\]\([^)]*\)", r"\1", text)
    # Remove images.
    text = re.sub(r"!\[[^\]]*\]\([^)]*\)", " ", text)
    # Remove inline code backticks.
    text = text.replace("`", "")
    # Collapse whitespace.
    text = re.sub(r"\s+", " ", text).strip()
    return text


def parse_front_matter(text):
    match = FRONT_MATTER_RE.match(text)
    if not match:
        return {}, text
    front = {}
    for line in match.group(1).splitlines():
        if ":" in line:
            key, _, value = line.partition(":")
            front[key.strip()] = value.strip().strip('"').strip("'")
    return front, text[match.end():]


def build_records():
    records = []
    for path in sorted(DOCS.rglob("*.md")):
        relative = path.relative_to(DOCS).as_posix()
        page = relative[:-3] + ".html"
        raw = path.read_text(encoding="utf-8")
        front, body = parse_front_matter(raw)
        page_title = front.get("title", path.stem)
        area = area_for(relative)

        # Split the body into sections at headings.
        lines = body.splitlines()
        sections = []  # list of (heading_level, heading_text, content_lines)
        current_level = 0
        current_heading = page_title
        current_lines = []
        for line in lines:
            match = HEADING_RE.match(line)
            if match:
                if current_lines or sections:
                    sections.append((current_level, current_heading, current_lines))
                current_level = len(match.group(1))
                current_heading = match.group(2).strip()
                current_lines = []
            else:
                current_lines.append(line)
        if current_lines or not sections:
            sections.append((current_level, current_heading, current_lines))

        # The first section, when the document starts with text before any
        # heading, gets the page title and an empty anchor.
        first_is_preamble = not HEADING_RE.match(lines[0] if lines else "")
        # Rebuild with proper anchors: preamble has no anchor.
        for index, (level, heading, content_lines) in enumerate(sections):
            text = clean_text("\n".join(content_lines))
            if not text and not heading:
                continue
            if index == 0 and first_is_preamble and level == 0:
                anchor = ""
                title = page_title
            else:
                anchor = slugify(heading)
                title = heading
            if not text:
                text = title
            # Cap very long sections to keep the index small.
            if len(text) > 4000:
                text = text[:4000]
            records.append({
                "page": page,
                "title": title,
                "text": text,
                "anchor": anchor,
                "area": area,
                "page_title": page_title,
            })
    return records


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if the index is stale")
    args = parser.parse_args()

    records = build_records()
    new_content = json.dumps(records, ensure_ascii=False, indent=2) + "\n"

    if args.check:
        if not OUTPUT.exists():
            print(f"missing index: {OUTPUT}", file=sys.stderr)
            sys.exit(1)
        old_content = OUTPUT.read_text(encoding="utf-8")
        if old_content != new_content:
            print("search index is stale; run tools/build_search_index.py", file=sys.stderr)
            sys.exit(1)
        print(f"search index is up to date ({len(records)} sections)")
        return

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(new_content, encoding="utf-8")
    print(f"wrote {OUTPUT} ({len(records)} sections)")


if __name__ == "__main__":
    main()
