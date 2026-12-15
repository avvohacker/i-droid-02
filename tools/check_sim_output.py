#!/usr/bin/env python3
"""Re-run the PC simulator on the saved frame set and compare its output
byte-for-byte to the saved expected output.

The 19 frames and their expected output live in firmware/test/data/. If any
byte of the output changes, the check fails and reports which frame, which
byte position, what was there before and what is there now.
"""
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
FRAMES = ROOT / "firmware" / "test" / "data" / "sim_frames.txt"
EXPECTED = ROOT / "firmware" / "test" / "data" / "sim_expected.out"
SIM_SRC = [ROOT / "firmware" / "tools" / "sim.c",
           ROOT / "firmware" / "rx.c",
           ROOT / "firmware" / "commands.c"]

def main():
    if not FRAMES.exists() or not EXPECTED.exists():
        print("FAIL: missing frame or expected output file")
        raise SystemExit(1)
    expected = EXPECTED.read_bytes()
    with tempfile.TemporaryDirectory() as td:
        binary = Path(td) / "sim"
        cmd = ["gcc", "-DTEST_BUILD", "-I", str(ROOT / "firmware")] + \
              [str(p) for p in SIM_SRC] + ["-o", str(binary)]
        r = subprocess.run(cmd, capture_output=True, text=True)
        if r.returncode != 0:
            print("FAIL: simulator did not compile")
            print(r.stderr)
            raise SystemExit(1)
        with FRAMES.open("rb") as fh:
            inp = fh.read()
        run = subprocess.run([str(binary)], input=inp, capture_output=True)
        if run.returncode != 0:
            print("FAIL: simulator exited non-zero")
            print(run.stderr.decode("utf-8", "replace"))
            raise SystemExit(1)
        actual = run.stdout

    if actual == expected:
        print(f"Simulator output matches reference: {len(expected)} bytes, "
              f"{expected.count(bytes([10]))} lines.")
        return

    exp_lines = expected.splitlines(keepends=True)
    act_lines = actual.splitlines(keepends=True)
    print("FAIL: simulator output differs from reference.")
    # Line-level report
    max_lines = max(len(exp_lines), len(act_lines))
    frame_no = 0
    for i in range(max_lines):
        el = exp_lines[i] if i < len(exp_lines) else None
        al = act_lines[i] if i < len(act_lines) else None
        is_frame = (al is not None and al.startswith(b"addr=")) or \
                   (el is not None and el.startswith(b"addr=")) or \
                   (el is not None and b"addr=" in el) or \
                   (al is not None and b"addr=" in al)
        if el == al:
            if is_frame:
                frame_no += 1
            continue
        if is_frame:
            frame_no += 1
        # find first differing byte
        if el is None:
            print(f"  line {i+1}: expected end of output, got {al!r}")
            continue
        if al is None:
            print(f"  line {i+1}: expected {el!r}, got end of output")
            continue
        pos = 0
        while pos < len(el) and pos < len(al) and el[pos] == al[pos]:
            pos += 1
        exp_byte = el[pos:pos+1]
        act_byte = al[pos:pos+1]
        frame_label = f"frame {frame_no}" if is_frame else "trailing line"
        print(f"  {frame_label}, line {i+1}, byte {pos+1}: "
              f"was {exp_byte!r}, now {act_byte!r}")
        print(f"    before: {el.rstrip(bytes([10]))!r}")
        print(f"    after:  {al.rstrip(bytes([10]))!r}")

    raise SystemExit(1)

if __name__ == "__main__":
    main()
