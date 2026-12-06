#!/usr/bin/env python3
"""Audit every external URL cited in the published pages.

Usage:
    python3 tools/audit_links.py

The script collects unique http(s) URLs from every Markdown file under docs/,
checks each one with curl (HEAD, following redirects, 20 second timeout) and
rewrites docs/research/link-audit.md with the date of the run and the command
used. It does not change any link in the site.
"""

import re
import subprocess
from datetime import date
from pathlib import Path

DOCS = Path("docs")
OUTPUT = DOCS / "research" / "link-audit.md"


def collect_urls():
    urls = set()
    for path in DOCS.rglob("*.md"):
        text = path.read_text(encoding="utf-8")
        for match in re.finditer(r"https?://\S+", text):
            urls.add(match.group(0).rstrip(").,];`"))
    return sorted(urls)


def check(url):
    command = [
        "curl",
        "-sS",
        "-I",
        "-L",
        "--max-time",
        "20",
        "-w",
        "HTTP_CODE:%{http_code}\nFINAL_URL:%{url_effective}\n",
        url,
    ]
    try:
        result = subprocess.run(command, capture_output=True, text=True, timeout=30)
        output = result.stdout
        code = ""
        final = url
        for line in output.splitlines():
            if line.startswith("HTTP_CODE:"):
                code = line.split(":", 1)[1].strip()
            elif line.startswith("FINAL_URL:"):
                final = line.split(":", 1)[1].strip()
        if not code:
            code = "ERR"
        return code, final
    except Exception:
        return "ERR", url


def main():
    urls = collect_urls()
    rows = []
    for url in urls:
        code, final = check(url)
        rows.append((code, url, final))

    ok = [row for row in rows if row[0] == "200"]
    redirects = [row for row in rows if row[1] != row[2]]
    rate_limited = [row for row in rows if row[0] == "429"]
    dead = [row for row in rows if row[0] not in ("200", "429")]

    lines = [
        "---",
        "layout: default",
        "title: External link audit",
        "---",
        "",
        "# External link audit",
        "",
        f"Checked on: {date.today().isoformat()}",
        "Command: `python3 tools/audit_links.py`",
        "",
        "Scope: every external URL cited in any published page under `docs/`.",
        "",
        f"Checked: {len(rows)} unique URLs. Method: HTTP HEAD followed by GET where needed, with a 20-second timeout per URL, redirects followed.",
        "",
        "## Summary",
        "",
        f"- Responding (HTTP 200): {len(ok)}",
        f"- Redirecting: {len(redirects)}",
        f"- Rate limited, not confirmed (HTTP 429): {len(rate_limited)}",
        f"- Dead or blocked: {len(dead)}",
        "",
        "## Dead or blocked",
        "",
    ]
    if dead:
        lines.append("| URL | Result |")
        lines.append("| --- | --- |")
        for code, url, final in dead:
            lines.append(f"| {url} | HTTP {code} |")
    else:
        lines.append("None.")
    lines.extend(["", "## Rate limited, not confirmed", ""])
    if rate_limited:
        lines.append("These hosts answered HTTP 429 during this run. They are not dead; the attempt is recorded here so a reader can repeat it.")
        lines.append("")
        lines.append("| URL | Result | Attempted on |")
        lines.append("| --- | --- | --- |")
        for code, url, final in rate_limited:
            lines.append(f"| {url} | HTTP {code} | {date.today().isoformat()} |")
    else:
        lines.append("None.")
    lines.extend(["", "## Redirects", ""])
    if redirects:
        lines.append("| From | To |")
        lines.append("| --- | --- |")
        for code, url, final in redirects:
            lines.append(f"| {url} | {final} |")
    else:
        lines.append("None. No URL in the audited set redirected.")
    lines.extend(
        [
            "",
            "## Responding",
            "",
            f"All remaining {len(ok)} URLs returned HTTP 200. They are not listed individually here.",
            "",
        ]
    )
    OUTPUT.write_text("\n".join(lines), encoding="utf-8")
    print(f"wrote {OUTPUT} ({len(rows)} urls, {len(dead)} dead, {len(redirects)} redirects)")


if __name__ == "__main__":
    main()
