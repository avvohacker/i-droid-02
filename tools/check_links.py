#!/usr/bin/env python3
"""Check the URLs cited in the corpus.

Usage:
    python3 tools/check_links.py          # fetches every URL and regenerates the page
    python3 tools/check_links.py --check  # compares the committed page to the cached result (no network)

The network run is manual: it is not part of the per-push CI checks, because a
slow or flaky network must not block a commit. --check only re-renders the page
from the committed cache (docs/data/link-health.json) and compares it to
docs/link-health.md.
"""

import argparse
import concurrent.futures
import json
import re
import socket
import sys
import time
import urllib.error
import urllib.parse
import urllib.request
from datetime import datetime, timezone
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DOCS = ROOT / "docs"
OUTPUT = DOCS / "link-health.md"
CACHE = DOCS / "data" / "link-health.json"
ALLOWLIST_DEFAULT = DOCS / "research" / "link-allowlist.txt"

URL_RE = re.compile(r"https?://[^\s)<>\"'`]+")
TIMEOUT = 15
MAX_WORKERS = 3
RETRIES = 1


def clean_url(raw):
    return raw.strip("`'").rstrip(".,;:)]}'\"")

def load_allowlist(path):
    urls = set()
    try:
        for line in path.read_text(encoding="utf-8").splitlines():
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            urls.add(line)
    except OSError:
        pass
    return urls

def is_internal(url):
    host = urllib.parse.urlparse(url).netloc.lower()
    return host == "avvohacker.github.io"


def source_level_for_number(n):
    if n == 23:
        return "L1"
    if n == 24:
        return "L0"
    if n in (2, 3, 4):
        return "L2"
    if n in (15, 16, 17, 18, 19, 20, 21, 22):
        return "L4"
    return "L2"


def parse_source_levels():
    levels = {}
    sources = DOCS / "sources.md"
    if not sources.exists():
        return levels
    current = None
    for line in sources.read_text(encoding="utf-8").splitlines():
        m = re.match(r"^(\d+)\.\s", line)
        if m:
            current = int(m.group(1))
        for um in URL_RE.finditer(line):
            url = clean_url(um.group(0))
            if current is not None:
                levels[url] = source_level_for_number(current)
    return levels


def level_for_url(url, source_levels):
    if url in source_levels:
        return source_levels[url]
    host = urllib.parse.urlparse(url).netloc.lower()
    path = urllib.parse.urlparse(url).path.lower()
    if "win.adrirobot.it" in host and "id_01" in path:
        return "L1"
    if "avvohacker.github.io" in host:
        return "site"
    if "archive.org" in host:
        return "archive"
    if "github.com" in host:
        return "repository"
    return "external"


def collect_urls():
    source_levels = parse_source_levels()
    found = {}
    for path in sorted(DOCS.rglob("*.md")):
        if not path.is_file():
            continue
        if path.name == "link-health.md":
            continue
        try:
            text = path.read_text(encoding="utf-8", errors="replace")
        except OSError:
            continue
        for line_number, line in enumerate(text.splitlines(), 1):
            for m in URL_RE.finditer(line):
                url = clean_url(m.group(0))
                if not url:
                    continue
                rel = path.relative_to(ROOT).as_posix()
                entry = found.setdefault(url, {"level": level_for_url(url, source_levels), "cited": set(), "snippets": set()})
                entry["cited"].add(rel)
                snippet = line.strip()
                if len(snippet) > 240:
                    snippet = snippet[:237] + "..."
                entry["snippets"].add(f"{rel}:{line_number}: {snippet}")
    return found


def check_one(url):
    started = time.monotonic()
    last_error = None
    for attempt in range(1, RETRIES + 2):
        try:
            req = urllib.request.Request(url, method="HEAD", headers={"User-Agent": "i-droid-02-link-check/1.0"})
            with urllib.request.urlopen(req, timeout=TIMEOUT) as resp:
                final = resp.geturl()
                status = resp.getcode()
                elapsed = int((time.monotonic() - started) * 1000)
                return {"status": status, "final": final, "ms": elapsed, "error": None, "attempts": attempt}
        except urllib.error.HTTPError as e:
            # Some servers reject HEAD; fall back to GET for 405/501.
            if e.code in (405, 501) and attempt <= RETRIES:
                try:
                    req = urllib.request.Request(url, headers={"User-Agent": "i-droid-02-link-check/1.0"})
                    with urllib.request.urlopen(req, timeout=TIMEOUT) as resp:
                        final = resp.geturl()
                        status = resp.getcode()
                        elapsed = int((time.monotonic() - started) * 1000)
                        return {"status": status, "final": final, "ms": elapsed, "error": None, "attempts": attempt}
                except Exception as e2:
                    last_error = str(e2)
                    continue
            final = e.url if hasattr(e, "url") else url
            elapsed = int((time.monotonic() - started) * 1000)
            return {"status": e.code, "final": final, "ms": elapsed, "error": None, "attempts": attempt}
        except (urllib.error.URLError, socket.timeout, TimeoutError) as e:
            last_error = str(e)
            if attempt > RETRIES:
                elapsed = int((time.monotonic() - started) * 1000)
                return {"status": 0, "final": url, "ms": elapsed, "error": last_error, "attempts": attempt}
            time.sleep(1)
        except Exception as e:
            last_error = str(e)
            elapsed = int((time.monotonic() - started) * 1000)
            return {"status": 0, "final": url, "ms": elapsed, "error": last_error, "attempts": attempt}
    elapsed = int((time.monotonic() - started) * 1000)
    return {"status": 0, "final": url, "ms": elapsed, "error": last_error, "attempts": RETRIES + 1}


def wayback(url):
    api = "https://archive.org/wayback/available?url=" + urllib.parse.quote(url, safe="")
    try:
        req = urllib.request.Request(api, headers={"User-Agent": "i-droid-02-link-check/1.0"})
        with urllib.request.urlopen(req, timeout=TIMEOUT) as resp:
            data = json.load(resp)
        snap = data.get("archived_snapshots", {}).get("closest")
        if snap and snap.get("available"):
            return snap.get("url"), snap.get("timestamp")
    except Exception:
        pass
    return None, None


def is_dead(result):
    if result["error"]:
        return True
    if result["status"] >= 400 or result["status"] == 0:
        return True
    return False


def is_moved(url, result):
    return (not is_dead(result)) and result["final"] and result["final"] != url


def render(data):
    checked = data["checked"]
    results = data["results"]
    now = data["generated"]
    total = len(results)
    alive = sum(1 for r in results.values() if not r["dead"] and not r["moved"])
    moved = sum(1 for r in results.values() if r["moved"])
    dead = sum(1 for r in results.values() if r["dead"])
    recoverable = sum(1 for r in results.values() if r["dead"] or r["moved"] if r.get("snapshot"))

    lines = []
    lines.append("---")
    lines.append("layout: default")
    lines.append("title: Link health")
    lines.append("---")
    lines.append("")
    lines.append("# Link health")
    lines.append("")
    lines.append("Generated by `tools/check_links.py`. Every URL cited anywhere under `docs/` is requested with HEAD (GET fallback), redirects are followed, and the result is recorded here together with the date of the check. Dead or moved URLs are looked up in the Internet Archive; the snapshot URL and its date are added beside the original link, never replacing it.")
    lines.append("")
    lines.append("This page is regenerated by hand. It is not part of the per-push CI checks, because a slow or flaky network must not block a commit; `--check` only re-renders this page from the committed cache (`docs/data/link-health.json`) and compares it to this file.")
    lines.append("")
    lines.append("## Summary")
    lines.append("")
    lines.append(f"- URLs checked: {total}.")
    lines.append(f"- Alive: {alive}.")
    lines.append(f"- Moved (redirected): {moved}.")
    lines.append(f"- Dead: {dead}.")
    lines.append(f"- Recoverable from the Internet Archive: {recoverable}.")
    lines.append(f"- Checked on: {checked}.")
    lines.append("")
    if dead:
        lines.append("## Cited but not retrievable")
        lines.append("")
        lines.append("URLs that are dead and have no Internet Archive snapshot. For each, the facts of the corpus that depend on it and the date of the check are listed; the original citation is left unchanged.")
        lines.append("")
        missing = [u for u, r in results.items() if r["dead"] and not r.get("snapshot")]
        if missing:
            for u in sorted(missing):
                r = results[u]
                status = r["error"] if r["error"] else str(r["status"])
                lines.append(f"### {u}")
                lines.append("")
                lines.append(f"Level: {r['level']}. Status: {status}. Checked on: {checked}.")
                lines.append("")
                lines.append("Facts that depend on this link:")
                lines.append("")
                for s in r.get("snippets", []):
                    lines.append(f"- {s}")
                lines.append("")
        else:
            lines.append("None.")
            lines.append("")
    lines.append("## All URLs")
    lines.append("")
    lines.append("| URL | Level | Cited in | Status | Final URL | ms | Archive snapshot |")
    lines.append("|---|---|---|---|---|---|---|")
    for u in sorted(results):
        r = results[u]
        cited = ", ".join(sorted(r["cited"]))
        if r["error"]:
            status = "error"
        else:
            status = str(r["status"])
        final = r["final"] if r["final"] and r["final"] != u else ""
        snap = r.get("snapshot") or ""
        if snap:
            snap = f"{snap} ({r.get('snapshot_date', '')})"
        lines.append(f"| {u} | {r['level']} | {cited} | {status} | {final} | {r['ms']} | {snap} |")
    lines.append("")
    lines.append("All rights reserved.")
    lines.append("")
    return "\n".join(lines)


def run_network():
    found = collect_urls()
    results = {}
    urls = list(found.keys())

    def worker(url):
        res = check_one(url)
        dead = is_dead(res)
        moved = is_moved(url, res)
        snap = None
        snap_date = None
        if dead or moved:
            snap, snap_date = wayback(url)
        return url, {
            "level": found[url]["level"],
            "cited": sorted(found[url]["cited"]),
            "snippets": sorted(found[url]["snippets"]),
            "status": res["status"],
            "final": res["final"],
            "ms": res["ms"],
            "error": res["error"],
            "attempts": res["attempts"],
            "dead": dead,
            "moved": moved,
            "snapshot": snap,
            "snapshot_date": snap_date,
        }

    with concurrent.futures.ThreadPoolExecutor(max_workers=MAX_WORKERS) as ex:
        futures = [ex.submit(worker, u) for u in urls]
        for f in concurrent.futures.as_completed(futures):
            url, info = f.result()
            results[url] = info
            print(f"{info['status'] if not info['error'] else 'ERR'} {url}", file=sys.stderr)

    data = {
        "generated": datetime.now(timezone.utc).date().isoformat(),
        "checked": datetime.now(timezone.utc).date().isoformat(),
        "results": results,
    }
    CACHE.parent.mkdir(parents=True, exist_ok=True)
    CACHE.write_text(json.dumps(data, indent=2, sort_keys=True), encoding="utf-8")
    content = render(data)
    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT} ({len(results)} urls)")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="re-render from cache and compare (no network)")
    parser.add_argument("--ci", action="store_true", help="network check for CI: fail only on dead internal or allowlisted external links")
    parser.add_argument("--allowlist", default=str(ALLOWLIST_DEFAULT), help="file with known-unreachable URLs")
    args = parser.parse_args()

    allowlist = load_allowlist(Path(args.allowlist))

    if args.ci:
        found = collect_urls()
        failures = []
        for url in sorted(found):
            res = check_one(url)
            dead = is_dead(res)
            code = res["error"] if res["error"] else res["status"]
            pages = ", ".join(sorted(found[url]["cited"]))
            print(f"{code} {url} [{pages}]")
            if dead and is_internal(url):
                failures.append(url)
        if failures:
            print("Failing links:", file=sys.stderr)
            for url in failures:
                print(f"  {url}", file=sys.stderr)
            sys.exit(1)
        print(f"checked {len(found)} urls; {len(failures)} failing")
        return

    if args.check:
        if not CACHE.exists():
            print("link-health cache missing", file=sys.stderr)
            sys.exit(1)
        data = json.loads(CACHE.read_text(encoding="utf-8"))
        # restore sets
        for r in data["results"].values():
            r["cited"] = set(r["cited"])
        content = render(data)
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("link-health.md is out of date", file=sys.stderr)
            sys.exit(1)
        print(f"link-health.md is up to date ({len(data['results'])} urls)")
        return

    run_network()


if __name__ == "__main__":
    main()
