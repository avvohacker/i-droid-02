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
import re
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
    candidates = []
    for suffix in ("*.md", "*.html"):
        candidates.extend(DOCS.rglob(suffix))
    for path in sorted(candidates):
        if any(part.startswith("_") for part in path.relative_to(DOCS).parts):
            continue
        if path.suffix == ".md":
            relative = path.relative_to(DOCS).with_suffix(".html")
        else:
            relative = path.relative_to(DOCS)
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


def page_url_to_relative(url):
    if url.startswith(BASE_URL + "/"):
        return url[len(BASE_URL) + 1:]
    return url


def collect_linked_pages():
    """Relative page paths reached by links in published pages."""
    linked = set()
    md_link_re = re.compile(r"\[[^\]]*\]\(([^)]+)\)")
    html_href_re = re.compile(r"href\s*=\s*[\"']([^\"']+)[\"']", re.IGNORECASE)
    for path in list(DOCS.rglob("*.md")) + list(DOCS.rglob("*.html")):
        if any(part.startswith("_") for part in path.relative_to(DOCS).parts):
            continue
        try:
            text = path.read_text(encoding="utf-8")
        except (OSError, UnicodeDecodeError):
            continue
        if path.suffix == ".md":
            patterns = [md_link_re]
        else:
            patterns = [html_href_re]
        for pattern in patterns:
            for match in pattern.finditer(text):
                target = match.group(1).strip().split("#", 1)[0].split("?", 1)[0]
                if not target or "://" in target or target.startswith("mailto:"):
                    continue
                try:
                    resolved = (path.parent / target).resolve()
                    relative = resolved.relative_to(DOCS.resolve())
                except (ValueError, OSError):
                    continue
                if relative.suffix == ".md":
                    relative = relative.with_suffix(".html")
                linked.add(relative.as_posix())
    return linked


def collect_sitemap_pages(text):
    pages = set()
    for match in re.finditer(r"<loc>([^<]+)</loc>", text):
        pages.add(page_url_to_relative(match.group(1).strip()))
    return pages


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if sitemap.xml is out of date")
    args = parser.parse_args()

    pages = collect_pages()
    content = render(pages)

    if args.check:
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("sitemap.xml is out of date", file=sys.stderr)
            sys.exit(1)

        # Reachability check: every generated page must be reachable through
        # a link in some published page or through an entry in sitemap.xml.
        generated = {page_url_to_relative(url) for url, _ in pages}
        linked = collect_linked_pages()
        sitemap_pages = collect_sitemap_pages(existing)
        reachable = linked | sitemap_pages
        unreachable = sorted(generated - reachable)
        if unreachable:
            print("unreachable generated pages:", file=sys.stderr)
            for page in unreachable:
                print(f"  {page}", file=sys.stderr)
            sys.exit(1)
        print(
            f"sitemap is up to date ({len(pages)} urls); "
            f"all generated pages reachable"
        )
        return

    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT} ({len(collect_pages())} urls)")


if __name__ == "__main__":
    main()
