#!/usr/bin/env python3
"""wait_deploy.py - poll a GitHub Actions run for a pushed commit until it concludes.

Usage:
    python3 tools/wait_deploy.py <commit-sha> [--timeout SECONDS] [--interval SECONDS]

Polls https://api.github.com/repos/avvohacker/i-droid-02/actions/runs?head_sha=<SHA>
every --interval seconds (default 15) until the run has a conclusion or --timeout
seconds (default 600) elapse. Prints the conclusion and, on failure, the names of
the failed jobs and steps (via .../runs/<id>/jobs).

Exit codes: 0 = success, 1 = failure/cancelled, 2 = timeout or no run found.
"""

import argparse
import json
import os
import subprocess
import sys
import time
import urllib.error
import urllib.request

REPO = "avvohacker/i-droid-02"
API = "https://api.github.com"
USER_AGENT = "i-droid-02-wait-deploy"
DEFAULT_TIMEOUT = 600
DEFAULT_INTERVAL = 15


def resolve_sha(raw):
    """Resolve a (possibly short) SHA to a full 40-char SHA via git when possible."""
    script_dir = os.path.dirname(os.path.abspath(__file__))
    root = os.path.dirname(script_dir)
    try:
        out = subprocess.check_output(
            ["git", "-C", root, "rev-parse", raw + "^{commit}"],
            stderr=subprocess.DEVNULL,
            text=True,
        ).strip()
        if len(out) == 40:
            return out
    except (subprocess.CalledProcessError, FileNotFoundError, OSError):
        pass
    return raw.strip()


def api_get(path):
    url = API + path
    req = urllib.request.Request(
        url,
        headers={
            "Accept": "application/vnd.github+json",
            "User-Agent": USER_AGENT,
            "X-GitHub-Api-Version": "2022-11-28",
        },
    )
    with urllib.request.urlopen(req, timeout=30) as resp:
        return json.load(resp)


def find_latest_run(sha):
    """Return the most recent workflow run for sha, or None."""
    data = api_get("/repos/%s/actions/runs?head_sha=%s&per_page=100" % (REPO, sha))
    runs = data.get("workflow_runs") or []
    if not runs:
        return None
    # Highest id = most recently created (re-runs get new ids).
    return max(runs, key=lambda r: r.get("id", 0))


def fetch_jobs(run_id):
    data = api_get("/repos/%s/actions/runs/%d/jobs" % (REPO, run_id))
    return data.get("jobs") or []


def failed_steps(jobs):
    """Return list of (job_name, step_name) for failed steps, plus failed job names."""
    failed_jobs = []
    failed_step_pairs = []
    for job in jobs:
        conclusion = job.get("conclusion")
        if conclusion not in (None, "success", "skipped"):
            failed_jobs.append((job.get("name", "?"), conclusion))
        for step in job.get("steps") or []:
            sc = step.get("conclusion")
            if sc not in (None, "success", "skipped"):
                failed_step_pairs.append((job.get("name", "?"), step.get("name", "?"), sc))
    return failed_jobs, failed_step_pairs


def main():
    parser = argparse.ArgumentParser(description="Wait for a GitHub Actions run to conclude.")
    parser.add_argument("sha", help="Commit SHA (short or full) that was pushed.")
    parser.add_argument("--timeout", type=int, default=DEFAULT_TIMEOUT,
                        help="Maximum seconds to wait (default 600).")
    parser.add_argument("--interval", type=int, default=DEFAULT_INTERVAL,
                        help="Polling interval in seconds (default 15).")
    args = parser.parse_args()

    sha = resolve_sha(args.sha)
    print("wait_deploy: watching %s for commit %s" % (REPO, sha))
    print("timeout=%ds interval=%ds" % (args.timeout, args.interval))

    deadline = time.time() + args.timeout
    run_id = None
    last_status = None

    while time.time() < deadline:
        try:
            run = find_latest_run(sha)
        except urllib.error.HTTPError as exc:
            print("HTTP error %d: %s" % (exc.code, exc.reason), file=sys.stderr)
            time.sleep(args.interval)
            continue
        except Exception as exc:  # network hiccup: retry
            print("network error: %s" % exc, file=sys.stderr)
            time.sleep(args.interval)
            continue

        if run is None:
            print("no run found yet for %s; polling..." % sha)
            time.sleep(args.interval)
            continue

        rid = run.get("id")
        status = run.get("status")
        conclusion = run.get("conclusion")

        if rid != run_id:
            run_id = rid
            last_status = None
            print("run %d: %s (%s)" % (rid, run.get("name", "?"), run.get("html_url", "")))

        if status != last_status or conclusion is not None:
            print("  status=%s conclusion=%s" % (status, conclusion))
            last_status = status

        if status == "completed" or conclusion is not None:
            # done
            print()
            print("Run %d conclusion: %s" % (rid, conclusion))
            if conclusion == "success":
                return 0
            # failure or other non-success conclusion
            try:
                jobs = fetch_jobs(rid)
            except Exception as exc:
                print("could not fetch jobs: %s" % exc, file=sys.stderr)
                jobs = []
            failed_jobs, failed_steps_list = failed_steps(jobs)
            if failed_jobs:
                print("Failed jobs:")
                for name, c in failed_jobs:
                    print("  - %s (%s)" % (name, c))
            if failed_steps_list:
                print("Failed steps:")
                for job_name, step_name, c in failed_steps_list:
                    print("  - [%s] %s (%s)" % (job_name, step_name, c))
            if not failed_jobs and not failed_steps_list:
                print("No failed job/step detail available.")
            return 1

        time.sleep(args.interval)

    print()
    print("TIMEOUT after %d seconds waiting for %s" % (args.timeout, sha), file=sys.stderr)
    if run_id is not None:
        print("last run %d status=%s conclusion=%s" % (run_id, status, conclusion), file=sys.stderr)
    return 2


if __name__ == "__main__":
    sys.exit(main())
