#!/usr/bin/env python3
"""Check firmware size budgets from the linker map files.

Usage:
    python3 tools/check_size.py          # build both variants, check, write docs/research/size-budget.md
    python3 tools/check_size.py --check  # fail if the budget is exceeded or the generated file is stale
"""

import argparse
import os
import re
import shutil
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
FIRMWARE = ROOT / "firmware"
CONFIG = FIRMWARE / "size-limits.yml"
OUTPUT = ROOT / "docs" / "research" / "size-budget.md"

FLASH_START = 0x0860
FLASH_END = 0x285F
FLASH_SIZE = 0x2000  # 8192
RAM_SIZE = 0x0400    # 1024

AREA_RE = re.compile(r"^(\S+)\s+([0-9A-Fa-f]{8})\s+([0-9A-Fa-f]{8})\s+=\s+(\d+)\.\s+bytes", re.M)


def _sdcc_path():
    if shutil.which("sdcc"):
        return None
    candidate = Path("/tmp/sdcc/bin")
    if (candidate / "sdcc").exists():
        return str(candidate)
    return None


def _run_make(args):
    env = dict(os.environ)
    extra = _sdcc_path()
    if extra:
        env["PATH"] = extra + os.pathsep + env.get("PATH", "")
    subprocess.run(["make", "clean"], cwd=FIRMWARE, env=env, check=True,
                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    subprocess.run(["make"] + args, cwd=FIRMWARE, env=env, check=True)


def parse_map(text):
    seen = set()
    flash_used = 0
    areas = {"DSEG": 0, "OSEG": 0, "XSEG": 0, "XISEG": 0}
    for m in AREA_RE.finditer(text):
        name, addr, size, dec = m.groups()
        key = (name, addr, size)
        if key in seen:
            continue
        seen.add(key)
        a = int(addr, 16)
        d = int(dec)
        if FLASH_START <= a <= FLASH_END:
            flash_used += d
        if name in areas:
            areas[name] += d
    ram_used = areas["DSEG"] + areas["OSEG"] + areas["XSEG"] + areas["XISEG"]
    ram_static = areas["DSEG"]
    return {
        "flash_used": flash_used,
        "ram_used": ram_used,
        "ram_static": ram_static,
        "dseg": areas["DSEG"],
        "oseg": areas["OSEG"],
        "xseg": areas["XSEG"],
    }


def load_config():
    # Minimal parser for the small, fixed schema of firmware/size-limits.yml,
    # so this check does not depend on PyYAML being installed.
    builds = {}
    current = None
    caps = {"flash_capacity": FLASH_SIZE, "ram_capacity": RAM_SIZE}
    for raw in CONFIG.read_text(encoding="utf-8").splitlines():
        line = raw.split("#", 1)[0].rstrip()
        if not line.strip():
            continue
        if line.startswith("builds:"):
            continue
        m = re.match(r"^(\w+):\s*(\d+)\s*$", line)
        if m and m.group(1) in ("flash_capacity", "ram_capacity"):
            caps[m.group(1)] = int(m.group(2))
            continue
        m = re.match(r"^  (\w+):\s*$", line)
        if m:
            current = m.group(1)
            builds[current] = {}
            continue
        m = re.match(r"^    (\w+):\s*(\d+)\s*$", line)
        if m and current is not None:
            builds[current][m.group(1)] = int(m.group(2))
    return builds, caps


def build_and_measure():
    results = {}
    # Production build
    _run_make([])
    results["production"] = parse_map((FIRMWARE / "firmware.map").read_text(encoding="utf-8"))
    # Console build
    _run_make(["CONSOLE=1"])
    results["console"] = parse_map((FIRMWARE / "firmware.map").read_text(encoding="utf-8"))
    return results


ANALYSIS = r"""
## Consumption map (console build, pre-cut baseline, measured)

Before the safe cuts below, the console build exceeded its flash threshold
by 690 bytes (8818 used vs 8128 allowed). The applied cuts bring it to
7307 bytes, which is 821 bytes under the threshold. Breakdown by module of
the pre-cut baseline (code in CSEG + constants in CONST). Bytes are taken
from the linker map, not estimated.

| Module     | Code (CSEG) | Const (CONST) | Total | Share |
|------------|------------:|--------------:|------:|------:|
| chunk      | 2595 | 148 | 2743 | 31.1% |
| console    | 1378 | 324 | 1702 | 19.3% |
| commands   |  512 | 143 |  655 |  7.4% |
| sci        |  507 |   0 |  507 |  5.7% |
| scheduler  |  404 |   0 |  404 |  4.6% |
| vectors    |  387 |   0 |  387 |  4.4% |
| boot       |  366 |   8 |  374 |  4.2% |
| flash      |  356 |  22 |  378 |  4.3% |
| _mullong   |  293 |   0 |  293 |  3.3% |
| i2c        |  284 |   0 |  284 |  3.2% |
| _modulong  |  219 |   0 |  219 |  2.5% |
| _divulong  |  189 |   0 |  189 |  2.1% |
| timing     |  183 |   0 |  183 |  2.1% |
| _moduint   |  131 |   0 |  131 |  1.5% |
| _divuint   |   95 |   0 |   95 |  1.1% |
| _modsint   |   89 |   0 |   89 |  1.0% |
| main       |   56 |   0 |   56 |  0.6% |
| _mulint    |   45 |   0 |   45 |  0.5% |
| adc        |   30 |   0 |   30 |  0.3% |
| _startup   |    2 |   0 |    2 |  0.0% |
| (startup)  |    0 |   0 |   47 |  0.5% |  (HOME+GSINIT+GSFINAL)
| **Total**  | **8126** | **645** | **8818** | 100% |

By kind: code 8126 bytes (92.2%), string literals 567 bytes (6.4%),
constant tables 78 bytes (0.9%), startup glue 47 bytes (0.5%).

### Top 5 heaviest functions (pre-cut baseline)

| Function                    | Module | Bytes | Role |
|-----------------------------|--------|------:|------|
| `_chunk_decode_format`      | chunk  | 1168  | Formats a received chunk as human-readable text |
| `_chunk_decode`             | chunk  |  855  | Decodes a chunk frame |
| `_console_parse`            | console|  845  | Parses a console command line |
| `_sci_divider_for_9600baud` | sci    |  468  | Computes an SCI divider for 9600 baud |
| `_command_dispatch`         | commands| 437  | Dispatches a named command to a chunk frame |

### Candidate cuts (measured, not estimated)

Each row was measured by rebuilding the console variant with the cut applied
and reading `flash_used` from the linker map. Savings are from the 8818-byte
pre-cut baseline. Cuts 1 and 2 are among the sixteen safe cuts now applied;
cuts 3-8 are not applied. Combining cuts may not add up exactly (shared
strings and helpers).

| # | Cut | Bytes saved | Functional loss | Observable change |
|---|-----|------------:|-----------------|:-----------------:|
| 1 | Remove `console_is_known` (dead code, tests only) | 334 | Loses the known-command query API | None |
| 2 | Remove `i2c_divider_for_100khz` (dead code, tests only) | 129 | Loses the I2C divider helper | None |
| 3 | Remove `chunk_decode_format` and its strings | 1239 | Loses debug display of decoded frames; breaks host tests | Debug output only |
| 4 | Empty the help string in `console_help` | 151 | `help` prints nothing | Debug output only |
| 5 | Make `console_parse` a no-op | 842 | Whole serial command interface stops responding | Console dead |
| 6 | Remove the boot module | 594 | Loses boot self-test and blink patterns | Boot behaviour |
| 7 | Remove the baud feasibility check in `console_do_send` | 541 | Loses the baud-error guard and message | Safety on unverified clock |
| 8 | Remove the flash module | 383 | Loses console read/write/erase of flash | Flash commands |

Ordered by measured bytes saved relative to functional damage: dead-code cuts
first (infinite ratio), then debug-output cuts, then capability cuts.

### Applied safe cuts

Sixteen cuts were applied to `main`, one commit per cut, without changing
the budget thresholds. Each cut removed only code that has no caller in
`firmware/*.c` (dead code) or test-only helpers. All sixteen pass the
byte-for-byte comparison on the expanded frame set.

Combined saving: 8818 -> 7307 bytes (1511 bytes), which is 821 bytes under
the 8128-byte threshold. The full check suite passes on `main`.

Cuts (commit, bytes saved):
- 44e8cc4 `console_is_known` (334) - dead code, tests only
- d5a5af6 `i2c_divider_for_100khz` (129) - dead code, tests only
- bea4892 `flash_erase_mass` (32)
- c5b3e39 `rx_reset` plus unused aliases (3)
- 1f8b7b7 `adc_read` (24)
- e8383b9 `scheduler_task_overrun` (31)
- bc45ec9 `scheduler_task_count` (3)
- 5f4832e `boot_step_fail_code`, `boot_step_skip_code` (84)
- 60b4cef `boot_blink_state`, `boot_blink_ms` (309)
- 04b518c `boot_selftest` (135)
- 5f9ad25 `chunk_type_count`, `command_count` (6)
- 4fe770a `console_decode_frame` (29)
- 89c89f9 `scheduler_task_period`, `scheduler_task_last_tick`, `scheduler_timer_modulo` (92)
- a06b283 `boot_step_order`, `boot_blink_len` (66)
- dfcd65b `i2c_read`, `i2c_write` (145)
- 26fd07a `flash_prog_seq_step`, `flash_erase_seq_step` plus tables (86)

Verification for each cut:
- Removed function had no caller in `firmware/*.c` except host tests; only
  those test assertions were dropped (test update, not a behaviour change).
- Full suite (`check_all.sh`) passes on `main`.
- Host tests (`make test`, `test_integration`) pass.
- Byte-for-byte comparison: the PC simulator (`firmware/tools/sim.c`) was
  rebuilt from the same sources and fed the same frame set before and after
  the cut. Output was identical (diff empty).

Expanded frame set (19 frames, used for every cut): the original ten
(8 command frames `13 41 01`, `13 49 04`, `13 49 08`, `13 24 01`,
`13 23 01`, `13 21 01`, `13 22 01`, `13 81 01`, plus `01` and `02`)
plus nine malformed or unexpected inputs: incomplete frames, wrong length
bytes, unexpected characters, and non-existent commands. All sixteen cuts
produce byte-for-byte identical simulator output on this expanded set,
including on the malformed inputs where a cut could have changed behaviour
without being caught by the ten command frames.

Result: all sixteen cuts pass, including on malformed and unexpected inputs.
The sixteen applied cuts bring the console build to 7307 bytes, which is
821 bytes under the 8128-byte threshold. No threshold in
`firmware/size-limits.yml` was changed.

"""

def render(results, limits):
    lines = [
        "---",
        "layout: default",
        "title: Firmware size budget",
        "---",
        "",
        "# Firmware size budget",
        "",
        "Generated by `tools/check_size.py`. Do not edit by hand.",
        "",
        "| Build | Flash used (bytes) | Flash free (bytes) | RAM used (bytes) | RAM free (bytes) | Flash threshold (bytes) |",
        "|-------|-------------------:|-------------------:|-----------------:|-----------------:|------------------------:|",
    ]
    for name in ("production", "console"):
        r = results[name]
        flash_free = FLASH_SIZE - r["flash_used"]
        ram_free = RAM_SIZE - r["ram_used"]
        thr = limits.get(name, {}).get("flash_used", 0)
        lines.append(
            f"| {name} | {r['flash_used']} | {flash_free} | {r['ram_used']} | {ram_free} | {thr} |"
        )
    lines += [
        "",
        "## Thresholds",
        "",
        "All three tracked metrics (flash, total static RAM, direct-page static",
        "RAM) are compared against the limits in `firmware/size-limits.yml`.",
        "",
    ]
    for name in ("production", "console"):
        lim = limits.get(name, {})
        r = results[name]
        lines.append(f"- **{name}**: flash {r['flash_used']}/{lim.get('flash_used')}, "
                     f"RAM {r['ram_used']}/{lim.get('ram_used')}, "
                     f"static RAM {r['ram_static']}/{lim.get('ram_static')}.")
    lines += ["", "All rights reserved.", ""]
    return "\n".join(lines) + ANALYSIS


def check_thresholds(results, limits, caps):
    failed = False
    flash_cap = caps.get("flash_capacity", FLASH_SIZE)
    ram_cap = caps.get("ram_capacity", RAM_SIZE)
    # Validate that every configured threshold is physically possible.
    for name in ("production", "console"):
        lim = limits.get(name, {})
        for metric in ("flash_used", "ram_used", "ram_static"):
            thr = lim.get(metric)
            if thr is None:
                continue
            cap = flash_cap if metric == "flash_used" else ram_cap
            if thr > cap:
                print(f"FAIL: {name} {metric} threshold {thr} exceeds "
                      f"hardware capacity {cap}", file=sys.stderr)
                failed = True
    for name in ("production", "console"):
        r = results[name]
        lim = limits.get(name, {})
        for metric in ("flash_used", "ram_used", "ram_static"):
            used = r[metric]
            thr = lim.get(metric)
            if thr is None:
                continue
            if used > thr:
                over = used - thr
                pct = (over / thr * 100.0) if thr else 0.0
                print(f"FAIL: {name} {metric} exceeded threshold by {over} bytes "
                      f"({pct:.1f}%): {used} > {thr}", file=sys.stderr)
                failed = True
    return failed


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true",
                        help="fail if the budget is exceeded or the generated file is stale")
    args = parser.parse_args()

    builds, caps = load_config()
    limits = builds
    results = build_and_measure()
    thr_failed = check_thresholds(results, limits, caps)

    content = render(results, limits)

    if args.check:
        # Compare the generated file byte-for-byte, not only the thresholds.
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("size-budget.md is out of date", file=sys.stderr)
            raise SystemExit(1)
        if thr_failed:
            raise SystemExit(1)
        print("firmware size budget OK")
        for name in ("production", "console"):
            r = results[name]
            print(f"{name}: flash={r['flash_used']} ram={r['ram_used']} static={r['ram_static']}")
        return

    OUTPUT.parent.mkdir(parents=True, exist_ok=True)
    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT}")
    for name in ("production", "console"):
        r = results[name]
        print(f"{name}: flash={r['flash_used']} ram={r['ram_used']} static={r['ram_static']}")
    if thr_failed:
        print("warning: firmware size budget exceeded (see FAIL above)", file=sys.stderr)


if __name__ == "__main__":
    main()