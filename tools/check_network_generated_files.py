#!/usr/bin/env python3
"""Check that network-generated files are reproducible byte-for-byte.

Usage:
    python3 tools/check_network_generated_files.py

Reads tools/generated-files-manifest.json. For every entry marked "nightly"
(network-dependent generators), it regenerates the file by running the
generator's real command (which fetches remote resources), then compares
the result byte-for-byte with the committed file. It never leaves the
repository changed: every generated file is restored from a backup taken
before the run.

This check needs network access and is meant to run in the nightly network
workflow, not on every push.
"""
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
    entries = json.loads(MANIFEST.read_text(encoding="utf-8"))
    nightly = [e for e in entries if e.get("category") == "nightly"]

    groups = {}
    for e in nightly:
        groups.setdefault(e["command"], []).append(e)

    start = time.monotonic()
    stale = []
    errors = []
    checked_files = 0

    for command, group_entries in groups.items():
        paths = [ROOT / e["path"] for e in group_entries]
        backup = {p: (p.read_bytes() if p.exists() else None) for p in paths}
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
    print(f"checked {checked_files} network-generated files in {elapsed:.2f}s")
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
    print("network generated files: OK - all reproducible byte-for-byte")


if __name__ == "__main__":
    main()
