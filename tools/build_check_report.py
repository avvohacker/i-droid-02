#!/usr/bin/env python3
"""Generate docs/check-report.md from docs/check-report.md.in.

Usage:
    python3 tools/build_check_report.py          # generate
    python3 tools/build_check_report.py --check  # verify committed file is up to date

The check count is taken from .github/workflows/pages.yml at generation
time (the same count check_all.sh uses), so the published number can never
drift from the real count. If the count or the placeholder is unavailable,
generation fails instead of printing a stale number.
"""
import argparse
import sys
import yaml
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TEMPLATE = ROOT / "docs" / "check-report.md.in"
OUTPUT = ROOT / "docs" / "check-report.md"
PLACEHOLDER = "{{CHECK_COUNT}}"


def check_count():
    data = yaml.safe_load((ROOT / ".github" / "workflows" / "pages.yml").read_text(encoding="utf-8"))
    idx = 0
    for job_name, job in (data.get("jobs") or {}).items():
        if not isinstance(job, dict):
            continue
        if "firmware" in str(job_name).lower() or "firmware" in str(job.get("name", "")).lower():
            continue
        for step in job.get("steps") or []:
            name = step.get("name", "")
            run = step.get("run")
            if not run or not isinstance(name, str):
                continue
            low = name.lower()
            if any(k in low for k in ("check", "validate", "test")):
                idx += 1
    if idx < 1:
        raise RuntimeError("could not compute check count from pages.yml")
    return idx


def render():
    template_text = TEMPLATE.read_text(encoding="utf-8")
    if PLACEHOLDER not in template_text:
        raise RuntimeError(f"placeholder {PLACEHOLDER} not found in {TEMPLATE}")
    return template_text.replace(PLACEHOLDER, str(check_count()))


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true")
    args = parser.parse_args()

    generated = render()

    if args.check:
        if not OUTPUT.exists():
            print(f"{OUTPUT} is missing", file=sys.stderr)
            sys.exit(1)
        committed = OUTPUT.read_text(encoding="utf-8")
        if generated != committed:
            print(f"{OUTPUT} is out of date", file=sys.stderr)
            print("regenerate with: python3 tools/build_check_report.py", file=sys.stderr)
            sys.exit(1)
        print(f"{OUTPUT}: OK - up to date")
        return

    OUTPUT.write_text(generated, encoding="utf-8")
    print(f"wrote {OUTPUT}")


if __name__ == "__main__":
    main()