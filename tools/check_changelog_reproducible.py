#!/usr/bin/env python3
"""Verify that docs/changelog.md is reproducible from git history.

Usage:
    python3 tools/check_changelog_reproducible.py

The changelog is generated from `git log`, so regenerating it in the same
repository after a commit always includes that commit and can never match
the committed file. Instead this check clones the repository at the
previous commit with a shallow history deep enough to contain every commit
the committed changelog was built from, regenerates the changelog there,
and compares it byte-for-byte with the committed file.

The clone depth is one less than the total number of commits, i.e. a
shallow clone that is just deep enough.
"""
import argparse
import os
import re
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent


def run(cmd, cwd=None):
    result = subprocess.run(cmd, cwd=cwd, capture_output=True, text=True)
    if result.returncode != 0:
        print(result.stderr.strip() or result.stdout.strip(), file=sys.stderr)
        raise SystemExit(1)
    return result.stdout


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--repo", default=None,
                        help="repository URL to clone (default: local path or GITHUB_REPOSITORY)")
    args = parser.parse_args()

    committed = (ROOT / "docs" / "changelog.md").read_text(encoding="utf-8")
    match = re.search(r"^- Commits: (\d+)\.$", committed, re.MULTILINE)
    if not match:
        print("cannot find commit count in changelog.md", file=sys.stderr)
        raise SystemExit(1)
    target_count = int(match.group(1))
    if target_count < 1:
        print("not enough commits to check")
        return

    total = int(run(["git", "rev-list", "--count", "HEAD"], cwd=ROOT).strip())
    revs = run(["git", "rev-list", "--reverse", "HEAD"], cwd=ROOT).split()
    target_sha = revs[target_count - 1]
    clone_depth = total

    if args.repo:
        source = args.repo
    elif os.environ.get("GITHUB_REPOSITORY"):
        source = f"https://github.com/{os.environ['GITHUB_REPOSITORY']}.git"
    else:
        try:
            source = run(["git", "remote", "get-url", "origin"], cwd=ROOT).strip()
        except SystemExit:
            source = str(ROOT)

    clone_dir = Path(tempfile.mkdtemp()) / "repo"
    run(["git", "clone", "--depth", str(clone_depth), source, str(clone_dir)])
    run(["git", "checkout", target_sha], cwd=clone_dir)

    # Regenerate the changelog in the shallow clone (target commit).
    run([sys.executable, "tools/build_changelog.py"], cwd=clone_dir)

    generated = (clone_dir / "docs" / "changelog.md").read_bytes()
    committed = (ROOT / "docs" / "changelog.md").read_bytes()

    shutil.rmtree(clone_dir, ignore_errors=True)

    if generated != committed:
        print("changelog.md is not reproducible", file=sys.stderr)
        sys.exit(1)
    print(f"changelog.md: OK - reproducible (depth {clone_depth}, target {target_count} commits)")


if __name__ == "__main__":
    main()
