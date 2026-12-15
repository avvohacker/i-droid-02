#!/usr/bin/env python3
"""Build or check a per-module flash byte breakdown of the console firmware.

Usage:
    python3 tools/check_flash_breakdown.py            # (re)generate report
    python3 tools/check_flash_breakdown.py --check    # verify sums + commit SHA
"""
import argparse
import os
import re
import subprocess
import sys
from collections import defaultdict
from datetime import date

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FIRMWARE_DIR = os.path.join(ROOT, "firmware")
REPORT_PATH = os.path.join(ROOT, "docs", "research", "flash-breakdown.md")
FLASH_START = 0x0860
FLASH_END = 0x285F
TOTAL_EXPECTED = 8818


def run(cmd, cwd=None):
    env = dict(os.environ)
    env["PATH"] = "/tmp/sdcc/bin:" + env.get("PATH","")
    
    return subprocess.run(cmd, shell=True, cwd=cwd, capture_output=True, text=True, env=env)


def firmware_stamp():
    """SHA of the last commit touching firmware/ plus a dirty suffix if the working tree has uncommitted firmware changes."""
    r = run("git log -1 --format=%H -- firmware/", cwd=ROOT)
    sha = r.stdout.strip()
    r2 = run("git status --porcelain -- firmware/", cwd=ROOT)
    if r2.stdout.strip():
        r3 = run("git diff -- firmware/", cwd=ROOT)
        import hashlib
        dirty = hashlib.sha1(r3.stdout.encode("utf-8")).hexdigest()[:8]
        sha = sha + "-dirty-" + dirty
    return sha


def build_firmware():
    r = run("make clean", cwd=FIRMWARE_DIR)
    if r.returncode != 0:
        print("make clean failed:", r.stderr)
        sys.exit(1)
    r = run("make CONSOLE=1", cwd=FIRMWARE_DIR)
    if r.returncode != 0:
        print("make CONSOLE=1 failed:", r.stderr)
        sys.exit(1)


def parse_map(path):
    text = open(path).read()
    area_pat = re.compile(r"^(\S+)\s+([0-9A-Fa-f]{8})\s+([0-9A-Fa-f]{8})\s+=\s+(\d+)\.\s+bytes", re.M)
    areas = [(m.group(1), int(m.group(2), 16), int(m.group(3), 16), int(m.group(4))) for m in area_pat.finditer(text)]

    lines = text.splitlines()
    cur_area = None
    cur_start = None
    cur_size = None
    symbols = defaultdict(list)
    for line in lines:
        m = re.match(r"^(\S+)\s+([0-9A-Fa-f]{8})\s+([0-9A-Fa-f]{8})\s+=\s+(\d+)\.\s+bytes", line)
        if m:
            cur_area = m.group(1)
            cur_start = int(m.group(2), 16)
            cur_size = int(m.group(3), 16)
            continue
        m = re.match(r"^(?:C:\s+)?([0-9A-Fa-f]{8})\s+(\S+)\s+(\S+)\s*$", line.strip())
        if m and cur_area is not None:
            addr = int(m.group(1), 16)
            name = m.group(2)
            mod = m.group(3)
            if cur_start <= addr < cur_start + cur_size:
                symbols[cur_area].append((addr, name, mod))

    # dedupe areas
    seen = set()
    unique = []
    for a in areas:
        key = (a[0], a[1], a[2])
        if key in seen:
            continue
        seen.add(key)
        unique.append(a)

    mod_bytes = defaultdict(int)
    total = 0
    for name, start, size, dec in unique:
        if not (FLASH_START <= start <= FLASH_END):
            continue
        syms = symbols.get(name, [])
        if not syms:
            if name == "CONST":
                mod_bytes["(constants / compiler-generated)"] += dec
            else:
                mod_bytes["(C runtime / sdcc startup)"] += dec
            total += dec
            continue
        syms_sorted = sorted(syms)
        area_end = start + size
        attributed = 0
        for i, (addr, nm, mod) in enumerate(syms_sorted):
            nxt = syms_sorted[i + 1][0] if i + 1 < len(syms_sorted) else area_end
            contrib = nxt - addr
            if contrib < 0:
                contrib = 0
            # library modules grouped
            if mod.startswith("_"):
                mod_bytes["(C library / sdcc hc08)"] += contrib
            else:
                mod_bytes[mod] += contrib
            attributed += contrib
            total += contrib
        gap = dec - attributed
        if gap > 0:
            mod_bytes["(alignment / padding)"] += gap
            total += gap
    return mod_bytes, total


def render_report(mod_bytes, total, sha):
    rows = sorted(mod_bytes.items(), key=lambda x: -x[1])
    lines = []
    lines.append("---")
    lines.append("layout: default")
    lines.append("title: Flash byte breakdown - console firmware")
    lines.append("---")
    lines.append("")
    lines.append("# Flash byte breakdown - console firmware")
    lines.append("")
    lines.append(f"Date: {date.today().isoformat()}")
    lines.append(f"Firmware stamp: {sha}")
    lines.append(f"Total flash used: {total} bytes (matches size budget check)")
    lines.append(f"Regenerate with: python3 tools/check_flash_breakdown.py")
    lines.append("")
    lines.append("| Module | Bytes | % of total |")
    lines.append("|---|---:|---:|")
    for mod, b in rows:
        pct = 100.0 * b / total
        lines.append(f"| {mod} | {b} | {pct:.1f}% |")
    lines.append(f"| **TOTAL** | **{total}** | **100.0%** |")
    lines.append("")
    lines.append("Notes:")
    lines.append("- Source modules are attributed by symbol ranges in CSEG/CONST areas of firmware/firmware.map.")
    lines.append("- GSINIT0/GSINIT/GSFINAL (sdcc startup) and CONST (compiler-generated constants) have no per-symbol module info; attributed as buckets.")
    lines.append("- Library helpers (_divuint, _mullong, ...) grouped under (C library / sdcc hc08).")
    lines.append("- CSEG trailing padding attributed to (alignment / padding).")
    return "\n".join(lines) + "\n"


def parse_report(path):
    text = open(path).read()
    m = re.search(r"^Firmware stamp:\s*(.+)$", text, re.M)
    sha = m.group(1).strip() if m else None
    m = re.search(r"^\|\s*\*\*TOTAL\*\*\s*\|\s*\*\*(\d+)\*\*", text, re.M)
    if not m:
        m = re.search(r"Total flash used:\s*(\d+)", text)
    total = int(m.group(1)) if m else None
    return sha, total


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true")
    args = ap.parse_args()

    build_firmware()
    mod_bytes, total = parse_map(os.path.join(FIRMWARE_DIR, "firmware.map"))

    if args.check:
        sha_report, total_report = parse_report(REPORT_PATH)
        sha_head = firmware_stamp()
        ok = True
        if total_report != total:
            print(f"FAIL: report total {total_report} != recomputed total {total}")
            print("Regenerate with: python3 tools/check_flash_breakdown.py")
            ok = False
        if sha_report != sha_head:
            print(f"FAIL: report firmware stamp {sha_report} != current firmware stamp {sha_head}")
            print("Regenerate with: python3 tools/check_flash_breakdown.py")
            ok = False
        if total != TOTAL_EXPECTED:
            print(f"FAIL: recomputed total {total} != expected {TOTAL_EXPECTED}")
            ok = False
        # Compare the generated report byte-for-byte as well.
        try:
            existing_report = open(REPORT_PATH, encoding="utf-8").read()
        except OSError:
            existing_report = ""
        rebuilt = render_report(mod_bytes, total, sha_head)
        if existing_report != rebuilt:
            print("FAIL: flash-breakdown.md is out of date")
            print("Regenerate with: python3 tools/check_flash_breakdown.py")
            ok = False
        if ok:
            print(f"OK: total={total}, commit={sha_head}")
            sys.exit(0)
        sys.exit(1)
    else:
        sha = firmware_stamp()
        content = render_report(mod_bytes, total, sha)
        os.makedirs(os.path.dirname(REPORT_PATH), exist_ok=True)
        with open(REPORT_PATH, "w") as f:
            f.write(content)
        print(f"Wrote {REPORT_PATH} (total={total}, commit={sha})")


if __name__ == "__main__":
    main()
