import re
import sys
import tempfile
import unittest
from pathlib import Path

import yaml

ROOT = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "tools"))

import build_gaps


def _count_needs_measurement(markdown):
    match = re.search(r"\| needs measurement \| (\d+) \|", markdown)
    assert match is not None
    return int(match.group(1))


class MeasurementClosureTest(unittest.TestCase):
    def test_registered_measurement_closes_gap(self):
        fixture = Path(tempfile.mkdtemp()) / "values.yaml"
        fixture.write_text(
            yaml.safe_dump(
                [
                    {
                        "id": "M1",
                        "value": "0.3",
                        "unit": "ohm",
                        "date": "2026-12-06",
                        "instrument": "multimeter, continuity mode",
                        "conditions": "fixture, battery removed",
                    }
                ]
            ),
            encoding="utf-8",
        )

        before = _count_needs_measurement(build_gaps.render())
        after = _count_needs_measurement(build_gaps.render(values_path=fixture))

        self.assertEqual(after, before - 1)


if __name__ == "__main__":
    unittest.main()
PY