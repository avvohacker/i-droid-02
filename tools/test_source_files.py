#!/usr/bin/env python3
"""Tests for tools/verify_source_files.py, including the negative proof.

The negative proof alters one hash in a temporary copy of the registry and
checks that the verifier reports hash-mismatch for that entry and that the
command-line tool exits 1 on the altered copy.
"""

import copy
import hashlib
import json
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from verify_source_files import ROOT, verify  # noqa: E402

REGISTRY_PATH = ROOT / "docs" / "data" / "sources-files.json"
MEASURES_PATH = ROOT / "docs" / "measures.json"


def _load(path):
    return json.loads(path.read_text(encoding="utf-8"))


class TestVerifySourceFiles(unittest.TestCase):
    def setUp(self):
        self.registry = _load(REGISTRY_PATH)
        data = _load(MEASURES_PATH)
        self.measures = data.get("measures", [])

    def test_real_registry_is_clean(self):
        # The committed registry must verify against the committed files.
        _, counts = verify(self.registry, self.measures)
        for verdict in ("file-missing", "hash-mismatch", "pages-wrong",
                        "page-out-of-range"):
            self.assertEqual(counts[verdict], 0, verdict)
        self.assertGreater(counts["registry-ok"], 0)
        # metadata-only entries are legitimate and distinct from defects.
        self.assertEqual(counts["metadata-only"],
                         len(self.registry.get("metadata_only", [])))

    def test_altered_hash_is_hash_mismatch(self):
        # Negative proof (in-process): flip one hex digit of the first
        # recorded hash in a copy; the verifier must name that entry.
        altered = copy.deepcopy(self.registry)
        entry = altered["files"][0]
        good = entry["sha256"]
        entry["sha256"] = ("0" if good[0] != "0" else "1") + good[1:]
        self.assertNotEqual(entry["sha256"], hashlib.sha256(
            (ROOT / entry["file"]).read_bytes()).hexdigest())
        results, counts = verify(altered, self.measures)
        self.assertEqual(counts["hash-mismatch"], 1)
        named = [r for r in results if r["verdict"] == "hash-mismatch"]
        self.assertEqual(named[0]["entry"], entry["file"])

    def test_altered_hash_exits_1_on_command_line(self):
        # Negative proof (end-to-end): run the tool against a temporary
        # copy of the registry with one altered hash; exit code must be 1.
        altered = copy.deepcopy(self.registry)
        entry = altered["files"][0]
        good = entry["sha256"]
        entry["sha256"] = ("0" if good[0] != "0" else "1") + good[1:]
        with tempfile.TemporaryDirectory() as tmp:
            bad_registry = Path(tmp) / "sources-files.json"
            bad_registry.write_text(json.dumps(altered), encoding="utf-8")
            proc = subprocess.run(
                [sys.executable, str(ROOT / "tools" / "verify_source_files.py"),
                 "--check", "--registry", str(bad_registry)],
                capture_output=True, text=True)
        self.assertEqual(proc.returncode, 1, proc.stdout + proc.stderr)
        self.assertIn("hash-mismatch", proc.stdout)
        self.assertIn(entry["file"], proc.stdout)

    def test_missing_file_is_file_missing(self):
        altered = copy.deepcopy(self.registry)
        altered["files"] = altered["files"][:1]
        altered["files"][0] = dict(altered["files"][0],
                                   file="sources/no-such-file.pdf")
        results, counts = verify(altered, self.measures)
        self.assertEqual(counts["file-missing"], 1)
        self.assertEqual(results[0]["entry"], "sources/no-such-file.pdf")

    def test_wrong_pages_is_pages_wrong(self):
        altered = copy.deepcopy(self.registry)
        altered["files"] = altered["files"][:1]
        altered["files"][0] = dict(altered["files"][0],
                                   pages=altered["files"][0]["pages"] + 1)
        _, counts = verify(altered, self.measures)
        self.assertEqual(counts["pages-wrong"], 1)

    def test_page_out_of_range_is_named(self):
        altered = copy.deepcopy(self.registry)
        altered["files"] = altered["files"][:1]
        dict_entry = altered["files"][0]
        measures = [{"id": "TEST-001", "source_key": dict_entry["file"],
                     "source_page": dict_entry["pages"] + 5}]
        # cite by key stem, as real measures do
        measures[0]["source_key"] = Path(dict_entry["file"]).stem.upper()
        _, counts = verify(altered, measures)
        self.assertEqual(counts["page-out-of-range"], 1)


if __name__ == "__main__":
    unittest.main()
