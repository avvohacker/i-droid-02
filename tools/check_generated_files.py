#!/usr/bin/env python3
"""Check that every generated file is reproducible byte-for-byte.

Usage:
    python3 tools/check_generated_files.py                 # check all fast generators
    python3 tools/check_generated_files.py --check         # CI parity flag
    python3 tools/check_generated_files.py --match TEXT    # only entries whose path or command contains TEXT
    python3 tools/check_generated_files.py --from A --to B # alphabetical range on file path
    python3 tools/check_generated_files.py --list          # list generator groups
    python3 tools/check_generated_files.py --partial      # allow partial coverage (exit 0 if all checked pass)
    python3 tools/check_generated_files.py --timeout 120  # per-generator timeout in seconds

Reads tools/generated-files-manifest.json. For every entry marked "fast",
it regenerates the file (grouped by command) into a temporary location by
running the generator's real command, then compares the result byte-for-byte
with the committed file. It never leaves the repository changed: every
generated file is restored from a backup taken before the run.

Entries marked "slow" are listed in the manifest with a reason and are not
run here (network, firmware builds). They keep their own dedicated checks.

A run that does not cover every fast file prints "coverage: X of Y" and does
not declare success unless --partial is given.
"""
import argparse
import json
import shutil
import subprocess
import sys
import tempfile
import time
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
MANIFEST = ROOT / "tools" / "generated-files-manifest.json"


def load_fast():
    entries = json.loads(MANIFEST.read_text(encoding="utf-8"))
    return [e for e in entries if e.get("category") == "fast"], entries


def select(entries, match, frm, to):
    out = []
    for e in entries:
        if match and (match not in e["path"] and match not in e.get("command", "") and match not in e.get("tool", "")):
            continue
        if frm and e["path"] < frm:
            continue
        if to and e["path"] > to:
            continue
        out.append(e)
    return out


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="CI parity flag; the tool always checks.")
    parser.add_argument("--match", default="", help="Only entries whose path/command/tool contains this text.")
    parser.add_argument("--from", dest="frm", default="", help="Lower bound (inclusive) on file path.")
    parser.add_argument("--to", dest="to", default="", help="Upper bound (inclusive) on file path.")
    parser.add_argument("--list", action="store_true", help="List generator groups and exit.")
    parser.add_argument("--partial", action="store_true", help="Allow partial coverage.")
    parser.add_argument("--timeout", type=int, default=180, help="Per-generator timeout in seconds.")
    args = parser.parse_args()

    fast_all, all_entries = load_fast()
    total_fast = len(fast_all)

    if args.list:
        groups = {}
        for e in fast_all:
            groups.setdefault(e["command"], []).append(e["path"])
        print(f"fast files: {total_fast}  (manifest total: {len(all_entries)})")
        print(f"generator groups: {len(groups)}")
        for c, ps in groups.items():
            print(f"  {len(ps):2d}  {c}")
            for p in ps:
                print(f"      {p}")
        return

    selected = select(fast_all, args.match, args.frm, args.to)
    if not selected:
        print("no entries matched the filter", file=sys.stderr)
        sys.exit(2)

    # Group by command so a generator that writes several files runs once.
    groups = {}
    for e in selected:
        groups.setdefault(e["command"], []).append(e)

    start = time.monotonic()
    stale = []
    errors = []
    checked_files = 0

    for command, group_entries in groups.items():
        paths = [ROOT / e["path"] for e in group_entries]
        tool = group_entries[0]["tool"]

        backup = {}
        for p in paths:
            backup[p] = p.read_bytes() if p.exists() else None

        backup_docs = None
        if "build_source_marks.py" in command:
            backup_docs = Path(tempfile.mkdtemp()) / "docs"
            shutil.copytree(ROOT / "docs", backup_docs)

        try:
            try:
                proc = subprocess.run(
                    command, shell=True, cwd=str(ROOT),
                    capture_output=True, text=True, timeout=args.timeout,
                )
            except subprocess.TimeoutExpired:
                errors.append((command, f"TIMEOUT after {args.timeout}s"))
                continue
            if proc.returncode != 0:
                errors.append((command, proc.stderr.strip() or proc.stdout.strip()))
                continue
            for p, e in zip(paths, group_entries):
                generated = p.read_bytes() if p.exists() else None
                if generated != backup[p]:
                    stale.append((e["path"], command))
                checked_files += 1
        finally:
            for p in paths:
                if backup[p] is None:
                    try:
                        p.unlink()
                    except FileNotFoundError:
                        pass
                else:
                    p.write_bytes(backup[p])
            if backup_docs is not None:
                docs = ROOT / "docs"
                shutil.rmtree(docs)
                shutil.copytree(backup_docs, docs)

    elapsed = time.monotonic() - start

    print(f"checked {checked_files} generated files in {elapsed:.2f}s")
    print(f"coverage: {checked_files} of {total_fast}")

    if errors:
        for command, detail in errors:
            print(f"GENERATOR FAILED: {command}", file=sys.stderr)
            if detail:
                print(detail, file=sys.stderr)
    if stale:
        for path, command in stale:
            print(f"STALE: {path}", file=sys.stderr)
            print(f"  regenerate with: {command}", file=sys.stderr)

    full = (checked_files == total_fast and not args.match and not args.frm and not args.to)
    if errors or stale:
        sys.exit(1)
    if checked_files < total_fast and not args.partial:
        print("PARTIAL COVERAGE: not all generated files were checked; not declaring success.", file=sys.stderr)
        sys.exit(1)
    if full:
        print("generated files: OK - all reproducible byte-for-byte")
    else:
        print("checked subset: OK - all checked files reproducible byte-for-byte")


if __name__ == "__main__":
    main()
