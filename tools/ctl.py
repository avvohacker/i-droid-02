#!/usr/bin/env python3
"""ctl.py - talk to the i-Droid 01 robot (or its PC simulator) over serial.

Takes a command name, turns it into the three frame bytes using the same
table as firmware/commands.c, sends them at 9600 baud 8N1, and reads back
the response, reassembling complete frames with the same state machine as
firmware/rx.c (chunk.c).

Usage:
    tools/ctl.py GO_FORWARD --port /dev/ttyUSB0
    tools/ctl.py --list
    tools/ctl.py GO_FORWARD --dry-run
    tools/ctl.py GO_FORWARD --sim
"""

import argparse
import os
import subprocess
import sys
import time

# ---------------------------------------------------------------------------
# Command table: must match firmware/commands.c exactly.
# Each entry: name -> [byte0, byte1, byte2] (InternalWrite1 chunk, type 0x13).
# ---------------------------------------------------------------------------
COMMANDS = {
    "GO_FORWARD":     [0x13, 0x41, 0x01],
    "STAND_UP":       [0x13, 0x49, 0x04],
    "SIT_DOWN":       [0x13, 0x49, 0x08],
    "HEAD_PAN_LEFT":  [0x13, 0x24, 0x01],
    "HEAD_PAN_RIGHT": [0x13, 0x23, 0x01],
    "HEAD_TILT_UP":   [0x13, 0x21, 0x01],
    "HEAD_TILT_DOWN": [0x13, 0x22, 0x01],
    "ARM_MOVE":       [0x13, 0x81, 0x01],
}

# ---------------------------------------------------------------------------
# Chunk type knowledge: must match firmware/chunk.c (type_known + min_len).
# ---------------------------------------------------------------------------
CHUNK_KNOWN = {
    1, 2, 3, 4, 10, 11, 12, 13,
    17, 18, 19, 20, 21,
    27, 28, 29, 30, 31, 32, 33,
    35, 36, 37,
    40, 42, 43, 44, 45, 46, 47,
}

CHUNK_MIN_LEN = {
    17: 5, 18: 4, 19: 3, 32: 3,
    27: 2, 28: 2, 29: 2, 31: 2, 37: 2, 44: 2, 46: 2,
    11: 3,
}


def chunk_type_known(t):
    return t in CHUNK_KNOWN


def chunk_min_len(t):
    return CHUNK_MIN_LEN.get(t, 1)


RX_MAX_FRAME = 8
RX_MAX_FRAMES = 4


class RxState:
    """Python mirror of rx_state_t / chunk_rx_core in firmware/chunk.c."""

    def __init__(self):
        self.state = 0          # 0 idle, 1 collecting
        self.type = 0
        self.buf = bytearray(RX_MAX_FRAME)
        self.len = 0
        self.expected = 0
        self.out_frames = [None] * RX_MAX_FRAMES
        self.out_lens = [0] * RX_MAX_FRAMES
        self.out_count = 0
        self.leftover = 0

    def _emit(self):
        self.out_frames[self.out_count] = bytes(self.buf[:self.len])
        self.out_lens[self.out_count] = self.len
        self.out_count += 1

    def _start_frame(self, byte):
        self.type = byte
        self.buf[0] = byte
        self.len = 1
        self.expected = chunk_min_len(byte)
        if self.expected < 1:
            self.expected = 1
        if self.len >= self.expected:
            if self.out_count < RX_MAX_FRAMES:
                self._emit()
            self.state = 0
            self.len = 0
            return 1
        self.state = 1
        return 0

    def _core(self, byte):
        if self.state == 0:
            if not chunk_type_known(byte):
                return 0
            return self._start_frame(byte)
        # collecting
        if (chunk_type_known(byte)
                and (self.expected - self.len >= 2)
                and (chunk_min_len(byte) >= 2)):
            return self._start_frame(byte)
        if self.len < RX_MAX_FRAME:
            self.buf[self.len] = byte
            self.len += 1
        if self.len >= self.expected:
            if self.out_count < RX_MAX_FRAMES:
                self._emit()
            self.state = 0
            self.len = 0
            return 1
        return 0

    def feed_byte(self, byte):
        self.out_count = 0
        rc = self._core(byte & 0xFF)
        self.leftover = self.len if self.state == 1 else 0
        return rc

    def feed(self, data):
        self.out_count = 0
        for b in data:
            self._core(b & 0xFF)
        self.leftover = self.len if self.state == 1 else 0
        return self.out_count


def rx_leftover(rx):
    if rx is None:
        return 0
    return rx.len if rx.state == 1 else 0


def encode_command(name):
    """Return the frame bytes for a command name, or None if unknown."""
    if name not in COMMANDS:
        return None
    return list(COMMANDS[name])


def read_response(port, rx, chunk_size=64):
    """Read until the port returns no more data; reassemble with rx.

    Returns a list of completed frame byte-strings.
    """
    completed = []
    while True:
        try:
            data = port.read(chunk_size)
        except Exception:
            break
        if not data:
            break
        n = rx.feed(data)
        for i in range(n):
            completed.append(bytes(rx.out_frames[i]))
    return completed


def send_over_port(name, frame, port):
    """Send frame, read response, print it. Returns 0 on success."""
    try:
        port.write(bytes(frame))
        port.flush()
    except Exception as e:
        print("Error writing to port: %s" % e, file=sys.stderr)
        return 1

    rx = RxState()
    completed = read_response(port, rx)

    print("Sent %s: %s" % (name, " ".join("%02X" % b for b in frame)))
    if completed:
        for f in completed:
            print("Received frame: %s" % " ".join("%02X" % b for b in f))
    else:
        print("No complete frame received.")
    return 0


# ---------------------------------------------------------------------------
# --sim support
# ---------------------------------------------------------------------------

def _repo_root():
    return os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def _sim_binary():
    env = os.environ.get("SIM_BIN")
    if env and os.path.isfile(env) and os.access(env, os.X_OK):
        return env
    for cand in (os.path.join(_repo_root(), "firmware", "tools", "sim"),
                 "/tmp/sim"):
        if os.path.isfile(cand) and os.access(cand, os.X_OK):
            return cand
    # try to build it
    root = _repo_root()
    srcs = [
        os.path.join(root, "firmware", "tools", "sim.c"),
        os.path.join(root, "firmware", "rx.c"),
        os.path.join(root, "firmware", "commands.c"),
    ]
    out = "/tmp/sim"
    cmd = ["gcc", "-DTEST_BUILD",
           "-I" + os.path.join(root, "firmware")] + srcs + ["-o", out]
    try:
        subprocess.run(cmd, check=True, capture_output=True, text=True)
    except Exception:
        return None
    if os.path.isfile(out) and os.access(out, os.X_OK):
        return out
    return None


def run_sim(name, frame):
    binpath = _sim_binary()
    if not binpath:
        print("Error: cannot find or build the simulator binary.", file=sys.stderr)
        return 1
    inp = " ".join("%02X" % b for b in frame) + "\n"
    try:
        proc = subprocess.run([binpath], input=inp, capture_output=True,
                              text=True, timeout=10)
    except Exception as e:
        print("Error running simulator: %s" % e, file=sys.stderr)
        return 1
    sys.stdout.write(proc.stdout)
    if proc.stderr:
        sys.stderr.write(proc.stderr)
    if proc.returncode != 0:
        return 1
    if "frames processed: 1" not in proc.stdout:
        return 1
    return 0


def main():
    parser = argparse.ArgumentParser(description="Talk to the i-Droid 01 robot.")
    parser.add_argument("command", nargs="?", help="Command name")
    parser.add_argument("--port", help="Serial port (e.g. /dev/ttyUSB0)")
    parser.add_argument("--baud", type=int, default=9600, help="Baud rate")
    parser.add_argument("--list", action="store_true", dest="list_cmds",
                        help="List commands with their bytes")
    parser.add_argument("--dry-run", action="store_true",
                        help="Print the bytes without opening the port")
    parser.add_argument("--sim", action="store_true",
                        help="Run against the PC simulator instead of the robot")
    args = parser.parse_args()

    if args.list_cmds:
        for name in sorted(COMMANDS):
            print("%-16s %s" % (name,
                                 " ".join("%02X" % b for b in COMMANDS[name])))
        return 0

    if not args.command:
        parser.error("a command name is required (or use --list)")

    name = args.command
    frame = encode_command(name)
    if frame is None:
        print("Unknown command: %s" % name, file=sys.stderr)
        print("Use --list to see the available commands.", file=sys.stderr)
        return 1

    if args.dry_run:
        print(" ".join("%02X" % b for b in frame))
        return 0

    if args.sim:
        return run_sim(name, frame)

    if not args.port:
        print("Error: --port is required (or use --sim / --dry-run)",
              file=sys.stderr)
        return 1

    try:
        import serial
    except ImportError:
        print("Error: pyserial is not installed. "
              "Install with: pip install -r firmware/tools/requirements.txt",
              file=sys.stderr)
        return 1

    try:
        port = serial.Serial(args.port, args.baud, bytesize=8, parity="N",
                             stopbits=1, timeout=1)
    except Exception as e:
        print("Error: cannot open port %s: %s" % (args.port, e),
              file=sys.stderr)
        return 1

    try:
        return send_over_port(name, frame, port)
    finally:
        try:
            port.close()
        except Exception:
            pass


if __name__ == "__main__":
    sys.exit(main())
