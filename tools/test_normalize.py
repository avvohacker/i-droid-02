#!/usr/bin/env python3
"""Tests for the normalization helper in tools/verify_measures.py."""

import unittest

from verify_measures import normalize_measure


class TestNormalizeMeasure(unittest.TestCase):
    def test_decimal_comma(self):
        self.assertEqual(normalize_measure("4,5 volt"), normalize_measure("4.5 V"))

    def test_unit_words(self):
        self.assertEqual(normalize_measure("10-15 secondi"), normalize_measure("10-15 seconds"))
        self.assertEqual(normalize_measure("10-15 secondi"), normalize_measure("10-15 s"))

    def test_multiplication_sign(self):
        self.assertEqual(normalize_measure("2x6"), normalize_measure("2\u00d76"))

    def test_interval_wording(self):
        self.assertEqual(normalize_measure("10 to 15"), normalize_measure("10-15"))
        self.assertEqual(normalize_measure("10 a 15"), normalize_measure("10-15"))

    def test_case_and_spacing(self):
        self.assertEqual(normalize_measure("  4.5   V "), "4.5 v")


if __name__ == "__main__":
    unittest.main()