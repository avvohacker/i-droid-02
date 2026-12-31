---
layout: default
title: Start here
---

# Start here


Measures on this page: 3 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page is for a person who has the robot on the bench and does not know where to begin.
It lists the six working documents in the order to open them.
It adds no new data: every warning is quoted from the corpus with its source.
Citation rules are in [cite.html](cite.html); this page does not repeat them.

## Documents, in order

1. [Measurement protocol](measure.html) — what each open measurement asks for, where to touch, and what to expect. Open it to know what a measurement is.
2. [Commissioning procedure](commissioning.html) — first power-on measurements for the board: clock, serial baud, supply under load, crystal, first ping reply. Open it before the first power-on.
3. [Bench sheet](bench-sheet.html) — printable sheet for recording values at the bench. Open it when you are ready to write results down.
4. [Bench plan](bench-plan.html) — order of work, grouped by preparation, so two measurements sharing a disassembly are done in one sitting. Open it before you pick up a tool.
5. [Measurement form](measurement-form.html) — printable form with the YAML blocks to paste into `measurements/values.yaml`. Open it to copy results back into the corpus.
6. [Work graph](work-graph.html) — which measurement closes which gap. Open it to see what a result unlocks.
7. [Manual](manual.html) — technical manual for the i-Droid 01. Open it for module details, power, and troubleshooting.

## Typical path

1. Read the plan — document: [Bench plan](bench-plan.html). Command: `open docs/bench-plan.html` (or read `docs/bench-plan.md`).
2. Print the sheet — document: [Bench sheet](bench-sheet.html). Command: `python3 tools/build_bench_sheet.py`, then print `docs/bench-sheet.html`.
3. Execute the measurements — document: [Measurement protocol](measure.html) (and [Field card](field-card.html)). Command: none; bench work.
4. Reload the values — document: `measurements/values.yaml`. Command: `python3 tools/build_measurements.py && python3 tools/build_measurement_form.py && python3 tools/build_gaps.py`.

## What not to do

The following points are taken from the corpus; no advice beyond them is added.

- Work with the battery pack removed from the robot and the general switch off until a measurement explicitly requires power (repairs/measurement-plan.md, "Before you touch anything").
- Remove the battery pouch from the robot before probing its connector (repairs/measurement-plan.md, "Before you touch anything").
- Use insulated probe tips and clip leads; never hold a bare probe on a pin with one hand while the other hand is on the chassis (repairs/measurement-plan.md, "Before you touch anything").
- Never short the 7.5 V [fonte](measures.json#F23-003), 4.5 V [fonte](measures.json#F23-002) or 3 V [fonte](measures.json#F06-004) bus lines together or to ground (repairs/measurement-plan.md, "Before you touch anything").
- Do not measure current by putting a meter in series with a motor while the motor is driving a load unless the motor is mechanically free to stop (repairs/measurement-plan.md, "Before you touch anything").
- Do not apply an external voltage to any pin; measure only (repairs/measurement-plan.md, "Before you touch anything").
- Do not apply full battery voltage immediately; start with a current-limited bench supply at a low current limit (repairs/replacements.md, section 8).
- Do not force plastic parts or gears (repairs/replacements.md, section 8).
- Do not assume a part number from a photograph; measure first (repairs/replacements.md, section 8).
- Do not short the battery compartment to test; do not charge unknown cells with an incompatible charger; do not wash boards with solvents that attack plastic; do not lubricate gears with products not specified by the manufacturer (repairs/replacements.md, section 8).
- Do not let the I2C adapter become the bus master during the address scan (repairs/measurement-plan.md, M6).
- Wait 10-15 seconds after power before touching the head (manual.md, section 7, item 6).

## Building the site from a clean clone

All toolchains are declared in tracked files at the repository root: Python
libraries in `requirements.txt` (exact versions), and Ruby, Jekyll and the
`minima` theme in `.ruby-version`, `Gemfile` and `Gemfile.lock`
(`github-pages` 232 fixes Jekyll 3.10.0). The workflow in
`.github/workflows/pages.yml` installs from those files; nothing is listed
by hand there.

```bash
python3 -m venv .venv
.venv/bin/python -m pip install -r requirements.txt   # macOS/Linux
# Windows PowerShell: .venv\Scripts\python -m pip install -r requirements.txt
bundle install                                          # needs Ruby 3.3.4 (.ruby-version)
bundle exec jekyll build --source docs --destination _site --baseurl /i-droid-02
python3 tools/check_all.sh                              # all 51 checks from the workflow locally
```

Activate the environment (`source .venv/bin/activate`, or `.venv\Scripts\Activate.ps1`
on Windows) so that `python3` resolves to `.venv/bin/python`, or call
`.venv/bin/python` explicitly in place of `python3`. The two checks that read `_site` (`Check colour contrast` and
`Check print stylesheet is published`) pass once the Jekyll build above has
written `_site`; before the build they are reported as SKIP locally.

## Pre-push checks

Before every push, run the full check sequence and make sure both pass:

1. `python3 tools/check_all.sh --fix` - regenerates every derived file (search index, sitemap, consistency, llms, gaps, assembly, measurements, measurement form, bench sheet, work graph) in dependency order.
2. `python3 tools/check_all.sh` - runs every check listed in `.github/workflows/pages.yml`, in the same order, stopping at the first failure.

No cantiere (work item) closes without both commands green. The check list is parsed from the workflow at runtime, so the script never carries a hand-written copy.

## Post-push verification

After every push, wait for the GitHub Actions run of the commit you just pushed and report its result:

- `python3 tools/check_all.sh --deploy` - runs all checks, then waits for the run.
- `python3 tools/wait_deploy.py <commit-sha>` - waits directly for a given SHA.

`tools/wait_deploy.py` polls the GitHub Actions API every 15 seconds for up to 10 minutes, then prints the run conclusion and, on failure, the names of the failed jobs and steps. Exit codes: 0 = success, 1 = failure, 2 = timeout.

No cantiere closes until the run for the pushed commit is green.

All rights reserved.
"
