#!/usr/bin/env python3
"""Build main and trial/size-cuts firmware, run both on the simulator, compare.

This check does NOT modify main or the trial branch. It creates a temporary
git worktree for trial/size-cuts, builds there, and removes the worktree
when done. It is intentionally not part of the push-time checks: it is slow
and depends on a second branch.
"""
import os
import subprocess
import sys
import tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
sys.path.insert(0, str(ROOT / "tools"))
import check_size  # noqa: E402

FRAMES = ROOT / "firmware" / "test" / "data" / "sim_frames.txt"
THRESHOLD = 8128

def env():
    e = dict(os.environ)
    extra = check_size._sdcc_path()
    if extra:
        e["PATH"] = extra + os.pathsep + e.get("PATH", "")
    return e

def run(cmd, cwd=None, env=None, capture=True, input=None):
    kwargs = dict(cwd=cwd, env=env, capture_output=capture, text=True)
    if input is not None:
        kwargs["input"] = input.decode() if isinstance(input, (bytes, bytearray)) else input
    return subprocess.run(cmd, **kwargs)

def main():
    # 1. Does the trial branch exist?
    r = run(["git", "rev-parse", "--verify", "trial/size-cuts"], cwd=ROOT)
    if r.returncode != 0:
        print("trial/size-cuts branch does not exist; nothing to compare.")
        print("This check needs the trial/size-cuts branch. Exiting cleanly.")
        return 0

    tmp = Path(tempfile.mkdtemp(prefix="trial-cuts-"))
    worktree = tmp / "trial"
    try:
        # 2. Create worktree (does not touch main)
        r = run(["git", "worktree", "add", str(worktree), "trial/size-cuts"],
                cwd=ROOT)
        if r.returncode != 0:
            print("Could not create worktree:")
            print(r.stderr)
            return 1

        # 3. Build main console firmware + sim
        e = env()
        print("== main ==")
        run(["make", "clean"], cwd=ROOT / "firmware", env=e, capture=True)
        r = run(["make", "CONSOLE=1"], cwd=ROOT / "firmware", env=e)
        if r.returncode != 0:
            print("main firmware build failed:")
            print(r.stderr or r.stdout)
            return 1
        main_map = (ROOT / "firmware" / "firmware.map").read_text(encoding="utf-8")
        main_flash = check_size.parse_map(main_map)["flash_used"]

        main_sim = tmp / "sim_main"
        r = run(["gcc", "-DTEST_BUILD", "-I", str(ROOT / "firmware"),
                 str(ROOT / "firmware" / "tools" / "sim.c"),
                 str(ROOT / "firmware" / "rx.c"),
                 str(ROOT / "firmware" / "commands.c"),
                 "-o", str(main_sim)], env=e)
        if r.returncode != 0:
            print("main sim build failed:")
            print(r.stderr)
            return 1
        main_out = run([str(main_sim)], env=e, capture=True,
                       input=FRAMES.read_bytes())
        if main_out.returncode != 0:
            print("main sim run failed:")
            print(main_out.stderr)
            return 1
        main_bytes = main_out.stdout.encode()

        # 4. Build trial console firmware + sim
        print("== trial/size-cuts ==")
        run(["make", "clean"], cwd=worktree / "firmware", env=e, capture=True)
        r = run(["make", "CONSOLE=1"], cwd=worktree / "firmware", env=e)
        if r.returncode != 0:
            print("trial firmware build failed:")
            print(r.stderr or r.stdout)
            return 1
        trial_map = (worktree / "firmware" / "firmware.map").read_text(encoding="utf-8")
        trial_flash = check_size.parse_map(trial_map)["flash_used"]

        trial_sim = tmp / "sim_trial"
        r = run(["gcc", "-DTEST_BUILD", "-I", str(worktree / "firmware"),
                 str(worktree / "firmware" / "tools" / "sim.c"),
                 str(worktree / "firmware" / "rx.c"),
                 str(worktree / "firmware" / "commands.c"),
                 "-o", str(trial_sim)], env=e)
        if r.returncode != 0:
            print("trial sim build failed:")
            print(r.stderr)
            return 1
        trial_out = run([str(trial_sim)], env=e, capture=True,
                        input=FRAMES.read_bytes())
        if trial_out.returncode != 0:
            print("trial sim run failed:")
            print(trial_out.stderr)
            return 1
        trial_bytes = trial_out.stdout.encode()

        # 5. Report
        print()
        print(f"main flash_used:  {main_flash} bytes (margin vs {THRESHOLD}: {THRESHOLD - main_flash})")
        print(f"trial flash_used: {trial_flash} bytes (margin vs {THRESHOLD}: {THRESHOLD - trial_flash})")
        print(f"main output:  {len(main_bytes)} bytes")
        print(f"trial output: {len(trial_bytes)} bytes")

        if main_bytes == trial_bytes:
            print("Simulator output: IDENTICAL (byte-for-byte).")
            result = 0
        else:
            print("Simulator output: DIFFERS.")
            # line-by-line
            ml = main_bytes.splitlines(keepends=True)
            tl = trial_bytes.splitlines(keepends=True)
            maxn = max(len(ml), len(tl))
            for i in range(maxn):
                a = ml[i] if i < len(ml) else None
                b = tl[i] if i < len(tl) else None
                if a == b:
                    continue
                if a is None:
                    print(f"  line {i+1}: main ended, trial has {b!r}")
                    break
                if b is None:
                    print(f"  line {i+1}: trial ended, main has {a!r}")
                    break
                pos = 0
                while pos < len(a) and pos < len(b) and a[pos] == b[pos]:
                    pos += 1
                print(f"  first difference at line {i+1}, byte {pos+1}:")
                print(f"    main:  {a.rstrip(bytes([10]))!r}")
                print(f"    trial: {b.rstrip(bytes([10]))!r}")
                print(f"    main byte:  {a[pos:pos+1]!r}")
                print(f"    trial byte: {b[pos:pos+1]!r}")
                break
            result = 1

        return result
    finally:
        # 6. Remove worktree, do not touch main
        run(["git", "worktree", "remove", "--force", str(worktree)], cwd=ROOT, capture=True)
        run(["git", "worktree", "prune"], cwd=ROOT, capture=True)
        # clean up temp dir
        try:
            worktree.rmdir()
        except OSError:
            pass

if __name__ == "__main__":
    sys.exit(main())
