#!/usr/bin/env python3
"""Check that every generated file is reproducible byte-for-byte.

Usage:
    python3 tools/check_generated_files.py          # check fast generators
    python3 tools/check_generated_files.py --check  # same, for CI parity

Reads tools/generated-files-manifest.json. For every entry marked "fast",
it regenerates the file (grouped by command) into a temporary location by
running the generator's real command, then compares the result byte-for-byte
with the committed file. It never leaves the repository changed: every
generated file is restored from a backup taken before the run.

Entries marked "slow" are listed in the manifest with a reason and are not
run here (network, firmware builds). They keep their own dedicated checks.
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


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true",
                        help="CI parity flag; the tool always checks.")
    args = parser.parse_args()

    entries = json.loads(MANIFEST.read_text(encoding="utf-8"))
    fast = [e for e in entries if e.get("category") == "fast"]

    # Group by command so a generator that writes several files runs once.
    groups = {}
    for e in fast:
        groups.setdefault(e["command"], []).append(e)

    start = time.monotonic()
    stale = []
    errors = []
    checked_files = 0

    for command, group_entries in groups.items():
        paths = [ROOT / e["path"] for e in group_entries]
        tool = group_entries[0]["tool"]

        # Back up the files this command owns.
        backup = {}
        for p in paths:
            backup[p] = p.read_bytes() if p.exists() else None

        # build_source_marks.py also rewrites scanned pages, so back up docs/.
        backup_docs = None
        if "build_source_marks.py" in command:
            backup_docs = Path(tempfile.mkdtemp()) / "docs"
            shutil.copytree(ROOT / "docs", backup_docs)

        try:
            proc = subprocess.run(
                command, shell=True, cwd=str(ROOT),
                capture_output=True, text=True,
            )
            if proc.returncode != 0:
                errors.append((command, proc.stderr.strip() or proc.stdout.strip()))
                continue
            for p, e in zip(paths, group_entries):
                generated = p.read_bytes() if p.exists() else None
                if generated != backup[p]:
                    stale.append((e["path"], command))
                checked_files += 1
        finally:
            # Restore every file this command owns.
            for p in paths:
                if backup[p] is None:
                    try:
                        p.unlink()
                    except FileNotFoundError:
                        pass
                else:
                    p.write_bytes(backup[p])
            if backup_docs is not None:
                # Restore the whole docs tree.
                docs = ROOT / "docs"
                shutil.rmtree(docs)
                shutil.copytree(backup_docs, docs)

    elapsed = time.monotonic() - start

    print(f"checked {checked_files} generated files in {elapsed:.2f}s")
    if errors:
        for command, detail in errors:
            print(f"GENERATOR FAILED: {command}", file=sys.stderr)
            if detail:
                print(detail, file=sys.stderr)
    if stale:
        for path, command in stale:
            print(f"STALE: {path}", file=sys.stderr)
            print(f"  regenerate with: {command}", file=sys.stderr)
        sys.exit(1)
    if errors:
        sys.exit(1)
    print("generated files: OK - all reproducible byte-for-byte")


if __name__ == "__main__":
    main()
