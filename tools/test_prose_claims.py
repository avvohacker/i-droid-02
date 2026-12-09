#!/usr/bin/env python3
"""Tests for tools/verify_prose_claims.py, including the negative proof.

The negative proof writes a temporary page with one altered digit (the
LM35 supply voltage changed from 4-30 V to 4-99 V), runs the tool against
that temporary docs directory, and checks that the tool exits 1 and names
the altered page and claim.
"""

import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from verify_prose_claims import ROOT, check_pages  # noqa: E402

REGISTRY_PATH = ROOT / "docs" / "measures.json"
SOURCES_PATH = ROOT / "docs" / "data" / "sources-files.json"


def _sentence_and_registry():
    """One true sentence about the LM35, and the registries to check it with."""
    page = (
        "---\nlayout: default\ntitle: Test\n---\n\n"
        "The Texas Instruments LM35 sensor has an operating supply voltage "
        "range of 4-30 V, a linear scale factor of 10 mV per degree, and a "
        "supply current of less than 60 uA.\n\n"
        "This sentence has no number and no unit, so it is prose.\n"
    )
    measures = json.loads(REGISTRY_PATH.read_text(encoding="utf-8"))["measures"]
    sources = json.loads(SOURCES_PATH.read_text(encoding="utf-8"))
    return page, measures, sources


class TestVerifyProseClaims(unittest.TestCase):
    def _check_page(self, page_text):
        with tempfile.TemporaryDirectory() as tmp:
            docs = Path(tmp) / "docs"
            docs.mkdir(parents=True)
            (docs / "test-page.md").write_text(page_text, encoding="utf-8")
            _, measures, sources = _sentence_and_registry()
            return check_pages(docs, measures, sources)

    def test_true_sentence_is_verified(self):
        page, _, _ = _sentence_and_registry()
        report = self._check_page(page)
        verdicts = [r["verdict"] for r in report["results"]]
        self.assertIn("verified", verdicts)
        self.assertEqual(report["counts"].get("contradicted", 0), 0)
        self.assertGreaterEqual(report["prose"], 1)

    def test_altered_digit_is_contradicted(self):
        page, _, _ = _sentence_and_registry()
        altered = page.replace("4-30 V", "4-99 V")
        self.assertNotEqual(altered, page)
        report = self._check_page(altered)
        bad = [r for r in report["results"] if r["verdict"] == "contradicted"]
        self.assertEqual(len(bad), 1, report["results"])
        self.assertIn("docs/test-page.md", bad[0]["page"])
        self.assertIn("4-99", bad[0]["claim"])
        self.assertIn("4-30", bad[0]["detail"])

    def test_altered_digit_exits_1_on_command_line(self):
        # Negative proof (end-to-end): run the tool on a temporary docs
        # directory whose page has one altered digit; exit code must be 1
        # and the output must name the altered claim.
        page, _, _ = _sentence_and_registry()
        altered = page.replace("4-30 V", "4-99 V")
        with tempfile.TemporaryDirectory() as tmp:
            docs = Path(tmp) / "docs"
            docs.mkdir(parents=True)
            (docs / "test-page.md").write_text(altered, encoding="utf-8")
            proc = subprocess.run(
                [sys.executable, str(ROOT / "tools" / "verify_prose_claims.py"),
                 "--check", "--docs-dir", str(docs)],
                capture_output=True, text=True)
        self.assertEqual(proc.returncode, 1, proc.stdout + proc.stderr)
        self.assertIn("contradicted: 1", proc.stdout)
        self.assertIn("docs/test-page.md", proc.stdout)
        self.assertIn("4-99", proc.stdout)

    def test_unregistered_does_not_fail(self):
        # A claim with no registry entry is "unregistered" (work to do) and
        # must not be contradicted and must not make the tool exit 1.
        _, measures, sources = _sentence_and_registry()
        page = (
            "---\nlayout: default\ntitle: Test\n---\n\n"
            "The robot waits 7 light-years before the head test begins.\n"
        )
        with tempfile.TemporaryDirectory() as tmp:
            docs = Path(tmp) / "docs"
            docs.mkdir(parents=True)
            (docs / "test-page.md").write_text(page, encoding="utf-8")
            report = check_pages(docs, measures, sources)
            proc = subprocess.run(
                [sys.executable, str(ROOT / "tools" / "verify_prose_claims.py"),
                 "--check", "--docs-dir", str(docs)],
                capture_output=True, text=True)
        self.assertEqual(report["counts"].get("contradicted", 0), 0)
        self.assertEqual(proc.returncode, 0, proc.stdout + proc.stderr)

    def test_new_measure_without_source_is_no_source(self):
        # Negative proof: a new physical measure with no source in the
        # registry must land in no-source, not pass as a false alarm,
        # duplicate or with-source, and must not fail the check.
        _, measures, sources = _sentence_and_registry()
        page = (
            "---\nlayout: default\ntitle: Test\n---\n\n"
            "The spare wheel of the robot is 77 mm wide.\n"
        )
        with tempfile.TemporaryDirectory() as tmp:
            docs = Path(tmp) / "docs"
            docs.mkdir(parents=True)
            (docs / "test-page.md").write_text(page, encoding="utf-8")
            report = check_pages(docs, measures, sources)
            proc = subprocess.run(
                [sys.executable, str(ROOT / "tools" / "verify_prose_claims.py"),
                 "--check", "--docs-dir", str(docs)],
                capture_output=True, text=True)
        hits = [r for r in report["results"] if r.get("claim") == "77 mm"]
        self.assertEqual(len(hits), 1, report["results"])
        self.assertEqual(hits[0]["verdict"], "unregistered")
        self.assertEqual(hits[0].get("subgroup"), "no-source")
        self.assertEqual(proc.returncode, 0, proc.stdout + proc.stderr)
        self.assertIn("unregistered-no-source: 1", proc.stdout)
        self.assertIn("77 mm [no-source]", proc.stdout)


class TestRangesAndCitations(unittest.TestCase):
    def _check_page(self, page_text):
        with tempfile.TemporaryDirectory() as tmp:
            docs = Path(tmp) / "docs"
            docs.mkdir(parents=True)
            (docs / "test-page.md").write_text(page_text, encoding="utf-8")
            _, measures, sources = _sentence_and_registry()
            return check_pages(docs, measures, sources)

    def test_negative_range_verifies_for_its_part(self):
        page = (
            "---\nlayout: default\ntitle: Test\n---\n\n"
            "The TSAL6400 (scheda TSAL6400, p. 1) operating range is "
            "-40 to 85 C.\n"
        )
        report = self._check_page(page)
        hits = [r for r in report["results"] if r.get("claim") == "-40-85 c"]
        self.assertEqual(len(hits), 1, report["results"])
        self.assertEqual(hits[0]["verdict"], "verified")
        self.assertIn("TSAL6400-007", hits[0]["measure_ids"])
        self.assertEqual(report["counts"].get("contradicted", 0), 0)

    def test_range_sharing_one_end_does_not_verify(self):
        page = (
            "---\nlayout: default\ntitle: Test\n---\n\n"
            "The spare part height is 40-41 cm.\n"
        )
        report = self._check_page(page)
        hits = [r for r in report["results"] if r.get("claim") == "40-41 cm"]
        self.assertEqual(len(hits), 1, report["results"])
        self.assertEqual(hits[0]["verdict"], "unregistered")


if __name__ == "__main__":
    unittest.main()
