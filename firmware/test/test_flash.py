#!/usr/bin/env python3
"""Tests for the MC68HC908AP8 flash tool.

No hardware or serial port needed. Runs with standard library only.
"""

import os
import sys
import unittest

# Add tools directory to path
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


# Sample Intel HEX file (hand-written)
SAMPLE_HEX = """:04086000010203048A
:02086400050687
:00000001FF
"""

# Expected records from SAMPLE_HEX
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
        # Address near end of flash with too much data
        with self.assertRaises(ValueError):
            flash.check_records([(0x285E, [0x01, 0x02, 0x03])])


class TestFlashCommands(unittest.TestCase):
    def test_sync_success(self):
        fake = FakeSerial(responses=[flash.SYNC_RESPONSE])
        result = flash.sync(fake)
        self.assertTrue(result)
        self.assertEqual(list(fake.written), [flash.SYNC_BYTE])

    def test_sync_failure_no_response(self):
        fake = FakeSerial(responses=[])
        result = flash.sync(fake)
        self.assertFalse(result)

    def test_sync_failure_wrong_response(self):
        fake = FakeSerial(responses=[0x00])
        result = flash.sync(fake)
        self.assertFalse(result)

    def test_write_memory_success(self):
        fake = FakeSerial(responses=[flash.ACK])
        data = [0x01, 0x02, 0x03]
        result = flash.write_memory(fake, 0x0860, data)
        self.assertTrue(result)
        expected = [flash.CMD_WRITE, 0x08, 0x60, 0x03, 0x01, 0x02, 0x03]
        self.assertEqual(list(fake.written), expected)

    def test_write_memory_nack(self):
        fake = FakeSerial(responses=[flash.NACK])
        result = flash.write_memory(fake, 0x0860, [0x01])
        self.assertFalse(result)

    def test_erase_flash(self):
        fake = FakeSerial(responses=[flash.ACK])
        result = flash.erase_flash(fake, 0x0860, 0x285F)
        self.assertTrue(result)
        expected = [flash.CMD_ERASE, 0x08, 0x60, 0x28, 0x5F]
        self.assertEqual(list(fake.written), expected)

    def test_flash_without_erase(self):
        fake = FakeSerial(responses=[
            flash.SYNC_RESPONSE,  # sync
            flash.ACK,            # write record 1
            flash.ACK,            # write record 2
        ])
        records = [(0x0860, [0x01, 0x02]), (0x0862, [0x03])]
        result = flash.flash(records, fake, erase=False)
        self.assertTrue(result)

    def test_flash_with_erase(self):
        fake = FakeSerial(responses=[
            flash.SYNC_RESPONSE,  # sync
            flash.ACK,            # erase
            flash.ACK,            # write record 1
        ])
        records = [(0x0860, [0x01, 0x02])]
        result = flash.flash(records, fake, erase=True)
        self.assertTrue(result)
        # Verify erase command was sent
        written = list(fake.written)
        self.assertIn(flash.CMD_ERASE, written)

    def test_flash_range_error(self):
        fake = FakeSerial(responses=[flash.SYNC_RESPONSE])
        records = [(0x0000, [0x01])]
        result = flash.flash(records, fake, erase=False)
        self.assertFalse(result)

    def test_flash_sync_failure(self):
        fake = FakeSerial(responses=[])  # no sync response
        records = [(0x0860, [0x01])]
        result = flash.flash(records, fake, erase=False)
        self.assertFalse(result)


class TestFormatHelpers(unittest.TestCase):
    def test_hex_bytes(self):
        result = flash._hex_bytes([0x01, 0x0A, 0xFF])
        self.assertEqual(result, "0x01 0x0A 0xFF")

    def test_hex_bytes_empty(self):
        result = flash._hex_bytes([])
        self.assertEqual(result, "")


if __name__ == "__main__":
    unittest.main()