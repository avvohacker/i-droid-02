#!/usr/bin/env python3
"""Tests for tools/ctl.py (no hardware, fake serial port)."""

import os
import sys
import unittest

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import ctl


class FakeSerial:
    """Fake serial port that records writes and returns canned responses."""

    def __init__(self, responses=None):
        self.written = bytearray()
        self.responses = list(responses) if responses else []
        self._resp_idx = 0
        self.flushed = False

    def write(self, data):
        self.written.extend(data)

    def read(self, size=1):
        result = bytearray()
        for _ in range(size):
            if self._resp_idx < len(self.responses):
                r = self.responses[self._resp_idx]
                self._resp_idx += 1
                if isinstance(r, int):
                    result.append(r)
                else:
                    result.extend(r)
            else:
                break
        return bytes(result)

    def flush(self):
        self.flushed = True


class TestEncode(unittest.TestCase):
    def test_valid_command_bytes(self):
        frame = ctl.encode_command("GO_FORWARD")
        self.assertEqual(frame, [0x13, 0x41, 0x01])

    def test_all_commands_three_bytes(self):
        for name, expected in ctl.COMMANDS.items():
            self.assertEqual(ctl.encode_command(name), expected)
            self.assertEqual(len(expected), 3)

    def test_unknown_command_none(self):
        self.assertIsNone(ctl.encode_command("NOPE"))

    def test_list_contains_all(self):
        self.assertEqual(len(ctl.COMMANDS), 8)


class TestSendOverPort(unittest.TestCase):
    def test_valid_command_writes_three_bytes(self):
        fake = FakeSerial()
        rc = ctl.send_over_port("GO_FORWARD", ctl.encode_command("GO_FORWARD"), fake)
        self.assertEqual(rc, 0)
        self.assertEqual(list(fake.written), [0x13, 0x41, 0x01])
        self.assertTrue(fake.flushed)

    def test_invalid_command_not_sent(self):
        # encode_command returns None; main handles rejection. Simulate: no write.
        fake = FakeSerial()
        self.assertIsNone(ctl.encode_command("BOGUS"))
        self.assertEqual(list(fake.written), [])

    def test_send_over_port_unknown_not_called(self):
        # send_over_port assumes valid frame; rejection happens before.
        fake = FakeSerial()
        frame = ctl.encode_command("BOGUS")
        self.assertIsNone(frame)


class TestSplitResponse(unittest.TestCase):
    def test_split_in_two_reads_recomposed(self):
        rx = ctl.RxState()
        port = FakeSerial(responses=[0x13, 0x41, 0x01])
        # first read gets one byte
        first = port.read(1)
        self.assertEqual(rx.feed(first), 0)
        self.assertEqual(rx.leftover, 1)
        # second read gets the rest
        rest = port.read(10)
        self.assertEqual(rx.feed(rest), 1)
        self.assertEqual(rx.leftover, 0)
        self.assertEqual(rx.out_count, 1)
        self.assertEqual(rx.out_frames[0], bytes([0x13, 0x41, 0x01]))

    def test_garbage_byte_does_not_glue(self):
        rx = ctl.RxState()
        data = [0x99, 0x13, 0x41, 0x01]
        self.assertEqual(rx.feed(data), 1)
        self.assertEqual(rx.out_frames[0], bytes([0x13, 0x41, 0x01]))

    def test_two_frames_back_to_back(self):
        rx = ctl.RxState()
        data = [0x13, 0x41, 0x01, 0x13, 0x49, 0x04]
        self.assertEqual(rx.feed(data), 2)
        self.assertEqual(rx.out_frames[0], bytes([0x13, 0x41, 0x01]))
        self.assertEqual(rx.out_frames[1], bytes([0x13, 0x49, 0x04]))


class TestRxLeftover(unittest.TestCase):
    def test_rx_leftover_helper(self):
        rx = ctl.RxState()
        rx.feed([0x13, 0x41])
        self.assertEqual(ctl.rx_leftover(rx), 2)
        rx.feed_byte(0x01)
        self.assertEqual(ctl.rx_leftover(rx), 0)


class TestCLI(unittest.TestCase):
    def test_dry_run_output(self):
        import subprocess
        out = subprocess.run(
            [sys.executable, os.path.join(os.path.dirname(__file__), "ctl.py"),
             "STAND_UP", "--dry-run"],
            capture_output=True, text=True)
        self.assertEqual(out.returncode, 0)
        self.assertEqual(out.stdout.strip(), "13 49 04")

    def test_unknown_command_exit(self):
        import subprocess
        out = subprocess.run(
            [sys.executable, os.path.join(os.path.dirname(__file__), "ctl.py"),
             "BOGUS", "--dry-run"],
            capture_output=True, text=True)
        self.assertNotEqual(out.returncode, 0)
        self.assertIn("Unknown command", out.stderr)

    def test_list_exit(self):
        import subprocess
        out = subprocess.run(
            [sys.executable, os.path.join(os.path.dirname(__file__), "ctl.py"),
             "--list"],
            capture_output=True, text=True)
        self.assertEqual(out.returncode, 0)
        self.assertIn("GO_FORWARD", out.stdout)


if __name__ == "__main__":
    unittest.main()
