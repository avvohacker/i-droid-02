#!/usr/bin/env python3
"""Generate docs/check-report.md from docs/check-report.md.in.

Usage:
    python3 tools/build_check_report.py          # generate
    python3 tools/build_check_report.py --check  # verify committed file is up to date

The check count is taken from .github/workflows/pages.yml at generation
time (the same count check_all.sh uses), so the published number can never
drift from the real count. Outcome counts (passing/failing/not-run) are
taken from docs/data/check-results.json, which records a real run of
check_all.sh. If any placeholder or source is unavailable, generation
fails instead of printing a stale number.
"""
import argparse
import json
import sys
import yaml
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
TEMPLATE = ROOT / "docs" / "check-report.md.in"
OUTPUT = ROOT / "docs" / "check-report.md"
RESULTS = ROOT / "docs" / "data" / "check-results.json"

PLACEHOLDERS = ("{{CHECK_COUNT}}", "{{PASSING}}", "{{FAILING}}", "{{NOT_RUN}}", "{{FIRST_FAILURE}}")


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


def results():
    if not RESULTS.exists():
        raise RuntimeError(f"missing results file {RESULTS}")
    data = json.loads(RESULTS.read_text(encoding="utf-8"))
    for key in ("passed", "failed", "not_run", "first_failure"):
        if key not in data:
            raise RuntimeError(f"results file missing key {key}")
    return data


def render():
    template_text = TEMPLATE.read_text(encoding="utf-8")
    for ph in PLACEHOLDERS:
        if ph not in template_text:
            raise RuntimeError(f"placeholder {ph} not found in {TEMPLATE}")
    cc = check_count()
    r = results()
    out = template_text
    out = out.replace("{{CHECK_COUNT}}", str(cc))
    out = out.replace("{{PASSING}}", str(r["passed"]))
    out = out.replace("{{FAILING}}", str(r["failed"]))
    out = out.replace("{{NOT_RUN}}", str(r["not_run"]))
    out = out.replace("{{FIRST_FAILURE}}", str(r["first_failure"]))
    return out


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
