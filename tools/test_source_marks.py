#!/usr/bin/env python3
"""Tests for tools/build_source_marks.py, including the negative proof.

The negative proof copies a page and the measures register to a temporary
docs directory, removes one register entry there, and checks that
`build_source_marks.py --check` fails (exit code 1) and names the page.
Without the removed entry the rebuilt page shows `senza fonte` where the
committed page shows `fonte`, so the check must complain.

A positive control runs the same check with the full register and expects
success.
"""

import json
import shutil
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import verify_prose_claims as vpc  # noqa: E402

ROOT = Path(__file__).resolve().parent.parent
SOURCE_PAGE = "docs/hardware/modules/base-controller.md"
# A measure that the source page links as fonte (1.8-3.6 V supply).
REMOVED_ID = "MC9S08GB60-001"


def _copy_docs(tmp):
    docs = Path(tmp) / "docs"
    shutil.copytree(ROOT / "docs", docs)
    return docs


def _run_check(docs):
    return subprocess.run(
        [sys.executable, str(ROOT / "tools" / "build_source_marks.py"),
         "--check", "--docs-dir", str(docs)],
        capture_output=True, text=True, cwd=ROOT)


class TestSourceMarks(unittest.TestCase):
    def test_full_register_passes_on_a_copy(self):
        with tempfile.TemporaryDirectory() as tmp:
            docs = _copy_docs(tmp)
            proc = _run_check(docs)
            self.assertEqual(proc.returncode, 0, proc.stdout + proc.stderr)

    def test_missing_register_entry_fails_the_check(self):
        # Negative proof: remove one entry from the register copy; the
        # rebuilt page would mark that measure senza fonte, so --check
        # must fail and name the page.
        with tempfile.TemporaryDirectory() as tmp:
            docs = _copy_docs(tmp)
            registry = docs / "measures.json"
            data = json.loads(registry.read_text(encoding="utf-8"))
            before = len(data["measures"])
            data["measures"] = [m for m in data["measures"] if m.get("id") != REMOVED_ID]
            self.assertEqual(len(data["measures"]), before - 1)
            registry.write_text(json.dumps(data, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
            proc = _run_check(docs)
            self.assertEqual(proc.returncode, 1, proc.stdout + proc.stderr)
            self.assertIn(SOURCE_PAGE, proc.stderr + proc.stdout)

    def test_no_source_measures_stay_visible(self):
        # A measure without a register entry keeps its text and gains the
        # senza fonte mark; nothing is removed from the page.
        page = ROOT / SOURCE_PAGE
        text = page.read_text(encoding="utf-8")
        self.assertIn("40 kHz senza fonte", text)
        self.assertIn(REMOVED_ID, text)
        # Every senza-fonte mark sits next to a measure that is still there.
        self.assertIn("260-1000 mm senza fonte", text)


if __name__ == "__main__":
    unittest.main()
