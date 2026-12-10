#!/usr/bin/env python3
"""Tests for tools/check_footnotes.py, including the negative proofs.

The negative proofs matter most: a note that cites a sheet that is not in
sources/, or a page past the end of the sheet it cites, must be reported
as broken. Both cases are built in memory from the real registry page
counts, so the test does not depend on any particular sheet being long.
"""

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from check_footnotes import check_note, sheet_pages  # noqa: E402


class TestCheckNote(unittest.TestCase):
    def setUp(self):
        self.known = sheet_pages()
        self.assertTrue(self.known, "saved-sheet registry must be readable")

    def test_real_sheet_with_real_page_passes(self):
        # Pick the longest saved sheet from the registry and cite its last page.
        name, limit = max(
            ((k, v) for k, v in self.known.items() if k.endswith(".pdf")),
            key=lambda item: item[1])
        body = f"Datasheet {name} p. {limit} (accessed 2026-12-10)."
        self.assertEqual(check_note("p.md", "x", body, self.known), [])

    def test_missing_sheet_is_broken(self):
        body = "See sources/no-such-sheet-xyz.pdf p. 3 for the value."
        defects = check_note("p.md", "x", body, self.known)
        self.assertEqual(len(defects), 1)
        self.assertIn("missing sheet", defects[0])
        self.assertIn("no-such-sheet-xyz.pdf", defects[0])

    def test_page_past_end_is_broken(self):
        name, limit = next(
            (k, v) for k, v in self.known.items() if k.endswith(".pdf"))
        body = f"See {name} p. {limit + 5} for the value."
        defects = check_note("p.md", "x", body, self.known)
        self.assertEqual(len(defects), 1)
        self.assertIn("but sheet has", defects[0])
        self.assertIn(str(limit), defects[0])

    def test_page_zero_is_broken(self):
        name, _limit = next(
            (k, v) for k, v in self.known.items() if k.endswith(".pdf"))
        body = f"See {name} p. 0 for the value."
        defects = check_note("p.md", "x", body, self.known)
        self.assertEqual(len(defects), 1)

    def test_url_note_without_sheet_passes(self):
        body = ("Some author, page title, "
                "https://example.org/somewhere.htm (accessed 2026-12-10).")
        self.assertEqual(check_note("p.md", "x", body, self.known), [])


if __name__ == "__main__":
    unittest.main()
