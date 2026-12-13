#!/usr/bin/env python3
"""Tests for the MC68HC908AP8 flash tool.

No hardware or serial port needed. Runs with standard library only.
"""

import os
import sys
import unittest

sys.path.insert(0, os.path.join(os.path.dirname(__file__), "..", "tools"))
import flash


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


SAMPLE_HEX = """:04086000010203048A
:02086400050687
:00000001FF
"""

EXPECTED_RECORDS = [
    (0x0860, [0x01, 0x02, 0x03, 0x04]),
    (0x0864, [0x05, 0x06]),
]


class TestParseHex(unittest.TestCase):
    def test_parse_sample(self):
        records = flash.parse_hex(SAMPLE_HEX)
        self.assertEqual(records, EXPECTED_RECORDS)

    def test_empty_file(self):
        records = flash.parse_hex(":00000001FF\n")
        self.assertEqual(records, [])

    def test_checksum_error(self):
        bad_hex = ":0408600001020304FF\n:00000001FF\n"
        with self.assertRaises(ValueError):
            flash.parse_hex(bad_hex)

    def test_malformed_record(self):
        bad_hex = ":ZZ086000010203048A\n:00000001FF\n"
        with self.assertRaises(ValueError):
            flash.parse_hex(bad_hex)

    def test_extended_linear_address(self):
        hex_content = """:020000040800F2
:0400000001020304F2
:00000001FF
"""
        records = flash.parse_hex(hex_content)
        self.assertEqual(records, [(0x08000000, [0x01, 0x02, 0x03, 0x04])])


class TestRangeCheck(unittest.TestCase):
    def test_valid_address(self):
        flash.check_range(0x0860)
        flash.check_range(0x285F)

    def test_address_below_flash(self):
        with self.assertRaises(ValueError):
            flash.check_range(0x0000)

    def test_address_above_flash(self):
        with self.assertRaises(ValueError):
            flash.check_range(0x3000)

    def test_records_in_range(self):
        flash.check_records([(0x0860, [0x01, 0x02])])

    def test_records_out_of_range(self):
        with self.assertRaises(ValueError):
            flash.check_records([(0x0000, [0x01])])

    def test_data_extends_past_flash(self):
        with self.assertRaises(ValueError):
            flash.check_records([(0x285E, [0x01, 0x02, 0x03])])


class TestVerifiedCommandBytes(unittest.TestCase):
    """Verify command bytes match datasheet pp. 122-124."""

    def test_cmd_write(self):
        self.assertEqual(flash.CMD_WRITE, 0x49)

    def test_cmd_read(self):
        self.assertEqual(flash.CMD_READ, 0x4A)

    def test_cmd_iread(self):
        self.assertEqual(flash.CMD_IREAD, 0x1A)

    def test_cmd_iwrite(self):
        self.assertEqual(flash.CMD_IWRITE, 0x19)

    def test_cmd_readsp(self):
        self.assertEqual(flash.CMD_READSP, 0x0C)

    def test_cmd_run(self):
        self.assertEqual(flash.CMD_RUN, 0x28)


class TestWriteMemory(unittest.TestCase):
    def test_write_memory_success(self):
        # Echo of each byte: CMD_WRITE, addr_hi, addr_lo, data
        fake = FakeSerial(responses=[
            0x49, 0x08, 0x60, 0x01,  # echo for byte 0
        ])
        data = [0x01]
        result = flash.write_memory(fake, 0x0860, data)
        self.assertTrue(result)
        expected = [0x49, 0x08, 0x60, 0x01]
        self.assertEqual(list(fake.written), expected)

    def test_write_memory_multi_byte(self):
        fake = FakeSerial(responses=[
            0x49, 0x08, 0x60, 0x01,  # echo for byte 0
            0x49, 0x08, 0x61, 0x02,  # echo for byte 1
        ])
        data = [0x01, 0x02]
        result = flash.write_memory(fake, 0x0860, data)
        self.assertTrue(result)

    def test_write_memory_echo_mismatch(self):
        fake = FakeSerial(responses=[
            0x00, 0x08, 0x60, 0x01,  # wrong echo
        ])
        data = [0x01]
        result = flash.write_memory(fake, 0x0860, data)
        self.assertFalse(result)

    def test_write_memory_short_echo(self):
        fake = FakeSerial(responses=[
            0x49, 0x08,  # short echo
        ])
        data = [0x01]
        result = flash.write_memory(fake, 0x0860, data)
        self.assertFalse(result)


class TestReadMemory(unittest.TestCase):
    def test_read_memory_success(self):
        fake = FakeSerial(responses=[
            0x4A, 0x08, 0x60, 0xAB,  # echoes + data
        ])
        result = flash.read_memory(fake, 0x0860)
        self.assertEqual(result, 0xAB)

    def test_read_memory_echo_mismatch(self):
        fake = FakeSerial(responses=[
            0x00, 0x08, 0x60, 0xAB,  # wrong echo
        ])
        result = flash.read_memory(fake, 0x0860)
        self.assertIsNone(result)


class TestEraseRefused(unittest.TestCase):
    def test_erase_returns_false(self):
        fake = FakeSerial(responses=[])
        result = flash.erase_flash(fake)
        self.assertFalse(result)


class TestFlashProcedure(unittest.TestCase):
    def test_flash_success(self):
        # Entry: security bytes (8 x FF), no response expected (break)
        # Program: write 0x01 at 0x0860
        fake = FakeSerial(responses=[
            # security bytes: no data response (break condition, timeout)
            # write echo
            0x49, 0x08, 0x60, 0x01,
        ])
        records = [(0x0860, [0x01])]
        result = flash.flash(records, fake, erase=False)
        self.assertTrue(result)

    def test_flash_range_error(self):
        fake = FakeSerial(responses=[])
        records = [(0x0000, [0x01])]
        result = flash.flash(records, fake, erase=False)
        self.assertFalse(result)

    def test_flash_erase_refused(self):
        fake = FakeSerial(responses=[])
        records = [(0x0860, [0x01])]
        result = flash.flash(records, fake, erase=True)
        self.assertFalse(result)


class TestNoPlaceholderMarkers(unittest.TestCase):
    """Fail if any placeholder marker returns to flash.py."""

    def test_no_placeholder_in_source(self):
        source_path = os.path.join(os.path.dirname(__file__), "..", "tools", "flash.py")
        with open(source_path, "r") as f:
            source = f.read()
        forbidden = ["PLACEHOLDER", "UNVERIFIED", "TODO", "XXX", "0x55", "0xAA"]
        for marker in forbidden:
            self.assertNotIn(marker, source, "Placeholder marker '%s' found in flash.py" % marker)


class TestFormatHelpers(unittest.TestCase):
    def test_hex_bytes(self):
        result = flash._hex_bytes([0x01, 0x0A, 0xFF])
        self.assertEqual(result, "0x01 0x0A 0xFF")

    def test_hex_bytes_empty(self):
        result = flash._hex_bytes([])
        self.assertEqual(result, "")


if __name__ == "__main__":
    unittest.main()