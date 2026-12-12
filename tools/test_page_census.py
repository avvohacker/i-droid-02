#!/usr/bin/env python3
"""Tests for tools/check_page_census.py, including the negative proof.

The negative proof copies the census file to a temporary location, changes
one fascicolo's page range in the copy, and checks that the checker exits 1
and names that fascicolo. A positive control runs the checker against the
committed files and expects success.
"""
import json
import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from check_page_census import ROOT, check, parse_census  # noqa: E402

CENSUS_PATH = ROOT / "docs" / "reports" / "page-census.md"
DOCS_DIR = ROOT / "docs"


class TestPageCensus(unittest.TestCase):
    def test_real_tree_agrees(self):
        errors, census = check(CENSUS_PATH, DOCS_DIR)
        self.assertEqual(errors, [], errors)
        self.assertEqual(len(census), 75)

    def test_altered_census_fails(self):
        # Negative proof (end-to-end): copy the census, change one range,
        # and run the checker against the copy. It must exit 1 and name
        # the fascicolo whose range disagrees.
        with tempfile.TemporaryDirectory() as tmp:
            bad_census = Path(tmp) / "page-census.md"
            text = CENSUS_PATH.read_text(encoding="utf-8")
            # Change fascicolo 15's range from 5-16 to 99-16.
            altered = text.replace("| 15 | 5-16 | 12 |", "| 15 | 99-16 | 12 |")
            self.assertNotEqual(altered, text)
            bad_census.write_text(altered, encoding="utf-8")
            proc = subprocess.run(
                [sys.executable, str(ROOT / "tools" / "check_page_census.py"),
                 "--check", "--census", str(bad_census),
                 "--docs-dir", str(DOCS_DIR)],
                capture_output=True, text=True)
        self.assertEqual(proc.returncode, 1, proc.stdout + proc.stderr)
        self.assertIn("15", proc.stderr)

    def test_missing_sheet_fails(self):
        # Negative proof: remove a JSON card from a temp copy of docs and
        # check the checker fails naming that fascicolo.
        with tempfile.TemporaryDirectory() as tmp:
            tmp_docs = Path(tmp) / "docs"
            shutil.copytree(DOCS_DIR, tmp_docs)
            # Remove fascicolo 15's card.
            card = tmp_docs / "data" / "fascicoli" / "15.json"
            card.unlink()
            proc = subprocess.run(
                [sys.executable, str(ROOT / "tools" / "check_page_census.py"),
                 "--check", "--census", str(CENSUS_PATH),
                 "--docs-dir", str(tmp_docs)],
                capture_output=True, text=True)
        self.assertEqual(proc.returncode, 1, proc.stdout + proc.stderr)
        self.assertIn("15", proc.stderr)


if __name__ == "__main__":
    unittest.main()
