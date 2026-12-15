#!/usr/bin/env bash
# check_all.sh - run every check from .github/workflows/pages.yml, in order.
#
# Usage:
#   tools/check_all.sh            run all checks, stop at the first failure
#   tools/check_all.sh --fix      regenerate every derived file, then run all checks
#   tools/check_all.sh --deploy   after the checks, wait for the GitHub Actions run
#                                 of the current HEAD commit and report its result
#   flags may be combined, e.g. tools/check_all.sh --fix --deploy
#
# The list of checks is parsed from .github/workflows/pages.yml at runtime,
# so this script never carries a hand-written copy of the CI list.

set -u

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

# Prefer a local virtual environment Python when available (local dev)
if [[ -x "$ROOT/.venv/bin/python3" ]]; then
    export PATH="$ROOT/.venv/bin:$PATH"
elif [[ -x /tmp/v/bin/python3 ]]; then
    export PATH="/tmp/v/bin:$PATH"
fi

WORKFLOW=".github/workflows/pages.yml"
FIX=0
DEPLOY=0
for arg in "$@"; do
  case "$arg" in
    --fix) FIX=1 ;;
    --deploy) DEPLOY=1 ;;
    *)
      echo "usage: $0 [--fix] [--deploy]" >&2
      exit 2
      ;;
  esac
done

TMPDIR="$(mktemp -d)"
trap 'rm -rf "$TMPDIR"' EXIT

# ---- parse the workflow into CHECK_NAME_i / CHECK_RUN_i variables ----
python3 - "$WORKFLOW" "$TMPDIR/checks.sh" <<'PY'
import shlex
import sys
import yaml

workflow_path, out_path = sys.argv[1], sys.argv[2]
with open(workflow_path, encoding="utf-8") as fh:
    data = yaml.safe_load(fh) or {}

jobs = data.get("jobs", {}) or {}
lines = []
idx = 0
for job_name, job in jobs.items():
    if not isinstance(job, dict):
        continue
    # Firmware checks need sdcc and a separate toolchain; they run in their
    # own CI job. Skip them here so content checks stay runnable anywhere.
    if "firmware" in str(job_name).lower() or "firmware" in str(job.get("name", "")).lower():
        continue
    for step in job.get("steps", []) or []:
        if not isinstance(step, dict):
            continue
        run = step.get("run")
        name = step.get("name", "")
        if not run or not isinstance(name, str):
            continue
        low = name.lower()
        if not any(k in low for k in ("check", "validate", "test")):
            continue
        run_text = run if isinstance(run, str) else str(run)
        lines.append("CHECK_NAME_%d=%s" % (idx, shlex.quote(name)))
        lines.append("CHECK_RUN_%d=%s" % (idx, shlex.quote(run_text)))
        idx += 1
lines.append("CHECK_COUNT=%d" % idx)
with open(out_path, "w", encoding="utf-8") as fh:
    fh.write("\n".join(lines) + "\n")
PY

# shellcheck disable=SC1090
source "$TMPDIR/checks.sh"

echo "Parsed $CHECK_COUNT checks from $WORKFLOW"
echo

# ---- --fix: regenerate derived files in CI order ----
if [[ $FIX -eq 1 ]]; then
  echo "=== FIX: regenerating derived files ==="
  # Aggregators (search index, sitemap, llms) must run LAST, because they
  # scan every other generated file. Run all other generators in CI order first.
  AGGREGATORS="build_search_index.py build_sitemap.py build_llms_txt.py"
  for i in $(seq 0 $((CHECK_COUNT - 1))); do
    name_var="CHECK_NAME_$i"
    run_var="CHECK_RUN_$i"
    run="${!run_var}"
    gen="${run% --check}"
    if [[ "$gen" != "python3 tools/"*".py" || "$gen" == "$run" ]]; then
      continue
    fi
    base="$(basename "$gen" .py).py"
    # skip aggregators in the first pass
    if echo " $AGGREGATORS " | grep -q " $base "; then
      continue
    fi
    echo ">> $gen"
    if ! (cd "$ROOT" && bash -c "$gen"); then
      echo "FIX generator failed: $gen" >&2
      exit 1
    fi
  done
  for agg in $AGGREGATORS; do
    tool="tools/${agg}"
    if [[ -f "$tool" ]]; then
      echo ">> python3 $tool"
      if ! (cd "$ROOT" && python3 "$tool"); then
        echo "FIX generator failed: $tool" >&2
        exit 1
      fi
    fi
  done
  echo
fi

# ---- run every check in order ----
START_NS=$(date +%s%N)
FAIL=0
SKIPPED=0
RAN=0
for i in $(seq 0 $((CHECK_COUNT - 1))); do
  name_var="CHECK_NAME_$i"
  run_var="CHECK_RUN_$i"
  name="${!name_var}"
  run="${!run_var}"

  # ruby fallback: validate CITATION.cff with python yaml if ruby is missing
  if [[ "$run" == *"ruby -e"* ]] && ! command -v ruby >/dev/null 2>&1; then
    run="python3 -c \"import yaml; yaml.safe_load(open('CITATION.cff')); print('CITATION.cff is valid YAML')\""
  fi

  # skip checks that need a Jekyll build we cannot produce locally
  # (match the _site directory as a path, not the "_site" substring inside "sitemap")
  if [[ "$run" == *"_site/"* || "$run" == *" _site"* || "$run" == "_site" ]] && [[ ! -d "_site" ]]; then
    printf "[%2d/%d] %-46s SKIP (needs _site from Jekyll build)\n" "$((i+1))" "$CHECK_COUNT" "$name"
    SKIPPED=$((SKIPPED + 1))
    continue
  fi

  printf "[%2d/%d] %-46s " "$((i+1))" "$CHECK_COUNT" "$name"
  RAN=$((RAN + 1))
  if bash -c "$run" >"$TMPDIR/out_$i.txt" 2>&1; then
    echo "PASS"
  else
    echo "FAIL"
    cat "$TMPDIR/out_$i.txt"
    FAIL=1
    break
  fi
done

END_NS=$(date +%s%N)
ELAPSED_MS=$(( (END_NS - START_NS) / 1000000 ))

echo
echo "Enumerated: $CHECK_COUNT checks. Ran: $RAN. Skipped: $SKIPPED. Failed: $((FAIL))"
echo "Elapsed: ${ELAPSED_MS} ms"

if [[ $FAIL -eq 1 ]]; then
  exit 1
fi

# ---- SIM: exercise every command through the PC simulator ----
echo
echo "=== SIM: testing commands through the simulator ==="
SIM_FAIL=0
for cmd in GO_FORWARD STAND_UP SIT_DOWN HEAD_PAN_LEFT HEAD_PAN_RIGHT HEAD_TILT_UP HEAD_TILT_DOWN ARM_MOVE; do
  printf "%-16s " "$cmd"
  if python3 tools/ctl.py "$cmd" --sim >"$TMPDIR/sim_$cmd.out" 2>&1; then
    echo "PASS"
  else
    echo "FAIL"
    cat "$TMPDIR/sim_$cmd.out"
    SIM_FAIL=1
    break
  fi
done
if [[ $SIM_FAIL -eq 1 ]]; then
  exit 1
fi

# ---- optional: wait for the GitHub Actions run of the current HEAD commit ----
if [[ $DEPLOY -eq 1 ]]; then
  echo
  echo "=== DEPLOY: waiting for GitHub Actions run of HEAD ==="
  HEAD_SHA="$(git rev-parse HEAD)"
  python3 tools/wait_deploy.py "$HEAD_SHA"
  DEPLOY_RC=$?
  if [[ $DEPLOY_RC -ne 0 ]]; then
    exit $DEPLOY_RC
  fi
fi

exit 0
