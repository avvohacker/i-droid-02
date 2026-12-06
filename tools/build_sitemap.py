#!/usr/bin/env python3
"""Generate docs/sitemap.xml from the published Markdown pages.

Usage:
    python3 tools/build_sitemap.py
    python3 tools/build_sitemap.py --check

Every Markdown file under docs/ that Jekyll publishes (files outside directories
whose name starts with an underscore) becomes one <url> entry. The path is the
same path with a .html extension. The last modification date comes from git.
"""

import argparse
import subprocess
import sys
from pathlib import Path

BASE_URL = "https://avvohacker.github.io/i-droid-02"
DOCS = Path("docs")
OUTPUT = DOCS / "sitemap.xml"


def git_lastmod(path):
    result = subprocess.run(
        ["git", "log", "-1", "--format=%cs", "--", str(path)],
        capture_output=True,
        text=True,
    )
    value = result.stdout.strip()
    return value or None


def collect_pages():
    pages = []
    for path in sorted(DOCS.rglob("*.md")):
        if any(part.startswith("_") for part in path.relative_to(DOCS).parts):
            continue
        relative = path.relative_to(DOCS).with_suffix(".html")
        url = BASE_URL + "/" + relative.as_posix()
        lastmod = git_lastmod(path)
        pages.append((url, lastmod))
    return pages


def render(pages):
    lines = [
        '<?xml version="1.0" encoding="UTF-8"?>',
        '<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">',
    ]
    for url, lastmod in pages:
        lines.append("  <url>")
        lines.append(f"    <loc>{url}</loc>")
        if lastmod:
            lines.append(f"    <lastmod>{lastmod}</lastmod>")
        lines.append("  </url>")
    lines.append("</urlset>")
    return "\n".join(lines) + "\n"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if sitemap.xml is out of date")
    args = parser.parse_args()

    content = render(collect_pages())

    if args.check:
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("sitemap.xml is out of date", file=sys.stderr)
            sys.exit(1)
        print(f"sitemap is up to date ({len(collect_pages())} urls)")
        return

    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT} ({len(collect_pages())} urls)")


if __name__ == "__main__":
    main()
