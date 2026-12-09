#!/usr/bin/env python3
"""Generate docs/llms.txt.

Usage:
    python3 tools/build_llms_txt.py
    python3 tools/build_llms_txt.py --check

The body is fixed; only the "Last updated" line is generated from the
repository's latest commit date, so it is never written by hand.
"""

import argparse
import subprocess
import sys
from datetime import date
from pathlib import Path

OUTPUT = Path("docs/llms.txt")


def last_updated():
    result = subprocess.run(
        ["git", "log", "-1", "--format=%cs", "--", "docs/llms.txt"],
        capture_output=True,
        text=True,
    )
    value = result.stdout.strip()
    if value:
        return value
    return date.today().isoformat()


def render():
    updated = last_updated()
    return f"""# i-Droid 02

> Documentation corpus for the i-Droid 01 robot by De Agostini, built from the 75 fascicoli and from independent sources. The site exists so that a human or a machine can find, read and cite every fact about the robot in one place.

Last updated: {updated}

This site is a documentation corpus for the i-Droid 01 educational robot: hardware, software, assembly, measurements, gaps, and restoration notes. It is written for restorers, researchers and tools that need citable facts about the robot rather than marketing copy.

## Main pages

- [Home](https://avvohacker.github.io/i-droid-02/): entry point and site index.
- [Start here](https://avvohacker.github.io/i-droid-02/start-here.html): entry point for a reader who has the robot on the bench and does not know where to begin.
- [Methodology and source hierarchy](https://avvohacker.github.io/i-droid-02/methodology.html): how sources are ranked and cited.
- [Manual](https://avvohacker.github.io/i-droid-02/manual.html): technical manual for the i-Droid 01.
- [Manual review](https://avvohacker.github.io/i-droid-02/research/manual-review.html): reader review of the manual.
- [i-Droid 01 overview](https://avvohacker.github.io/i-droid-02/research/overview.html): what the robot is and how it is organised.
- [Hardware](https://avvohacker.github.io/i-droid-02/research/hardware.html): hardware summary.
- [Software](https://avvohacker.github.io/i-droid-02/research/software.html): software summary.
- [Architecture of i-Droid 01](https://avvohacker.github.io/i-droid-02/architecture.html): synthesis of the system architecture.
- [Components](https://avvohacker.github.io/i-droid-02/research/components.html): component cards with identifiers and datasheets.
- [Index of the 75 De Agostini fascicoli](https://avvohacker.github.io/i-droid-02/research/fascicoli.html): per-fascicolo index.
- [Bill of materials](https://avvohacker.github.io/i-droid-02/research/bom.html): bill of materials derived from the fascicoli.
- [Procurement](https://avvohacker.github.io/i-droid-02/procurement.html): sourcing classes and documented constraints for the bill of materials.
- [Sourcing checklist](https://avvohacker.github.io/i-droid-02/sourcing-checklist.html): missing fields grouped by field, with routes.
- [Link health](https://avvohacker.github.io/i-droid-02/link-health.html): status of every URL cited in the corpus.
- [Source drift](https://avvohacker.github.io/i-droid-02/source-drift.html): content fingerprints of the cited sources.
- [Changelog](https://avvohacker.github.io/i-droid-02/changelog.html): commit history of the corpus.
- [Evidence map](https://avvohacker.github.io/i-droid-02/evidence-map.html): source level and independence of each statement.
- [Known issues](https://avvohacker.github.io/i-droid-02/research/known-issues.html): recorded faults and open questions.
- [Wanted](https://avvohacker.github.io/i-droid-02/research/wanted.html): material still needed.
- [Sources sweep](https://avvohacker.github.io/i-droid-02/research/sources-sweep.html): sweep of external sources.
- [Coverage of the 75 fascicoli](https://avvohacker.github.io/i-droid-02/coverage.html): coverage status.
- [Reading path for a restoration](https://avvohacker.github.io/i-droid-02/path.html): suggested reading order.
- [Troubleshooting](https://avvohacker.github.io/i-droid-02/troubleshooting.html): fault-finding notes.
- [Replacements for aged parts](https://avvohacker.github.io/i-droid-02/repairs/replacements.html): replacement parts and equivalents.
- [Measurement plan for the open gaps](https://avvohacker.github.io/i-droid-02/repairs/measurement-plan.html): measurement plan.
- [Power](https://avvohacker.github.io/i-droid-02/hardware/power.html): power supply and battery notes.
- [Modules index](https://avvohacker.github.io/i-droid-02/hardware/modules/index.html): electronic modules.
- [Programming I-Droid 01](https://avvohacker.github.io/i-droid-02/programming.html): programming notes.
- [Assembly index](https://avvohacker.github.io/i-droid-02/assembly/index.html): assembly index.
- [Assembly sequence](https://avvohacker.github.io/i-droid-02/assembly.html): assembly sequence generated from the fascicoli.
- [Consistency](https://avvohacker.github.io/i-droid-02/research/consistency.html): consistency check across the corpus.
- [Status](https://avvohacker.github.io/i-droid-02/status.html): current project status.
- [Accessibility and mobile review](https://avvohacker.github.io/i-droid-02/accessibility.html): accessibility notes.
- [Search](https://avvohacker.github.io/i-droid-02/search.html): client-side search.
- [Field card](https://avvohacker.github.io/i-droid-02/field-card.html): printable field card.
- [Gaps](https://avvohacker.github.io/i-droid-02/gaps.html): every open gap in the corpus, generated from the data.
- [Gap audit](https://avvohacker.github.io/i-droid-02/gap-audit.html): audit of every gap against the corpus, with three outcomes.
- [Open gaps](https://avvohacker.github.io/i-droid-02/open-gaps.html): the 21 gaps still open, split into those a measurement closes and those that depend on third parties.
- [Measurement protocol](https://avvohacker.github.io/i-droid-02/measure.html): bench protocol for every open measurement.
- [Measurement form](https://avvohacker.github.io/i-droid-02/measurement-form.html): printable measurement form with YAML blocks.
- [Bench sheet](https://avvohacker.github.io/i-droid-02/bench-sheet.html): printable bench sheet for the open measurements.
- [Bench plan](https://avvohacker.github.io/i-droid-02/bench-plan.html): order of work for the open measurements, grouped by preparation.
- [Work graph](https://avvohacker.github.io/i-droid-02/work-graph.html): which measurement closes which gap and unlocks which component.
- [How to cite this corpus](https://avvohacker.github.io/i-droid-02/cite.html): citation rules and examples.

## Machine-readable data

- [Fascicoli data](https://avvohacker.github.io/i-droid-02/data/fascicoli.json): structured index of the 75 fascicoli.
- [Search index](https://avvohacker.github.io/i-droid-02/data/search-index.json): search index with 356 sections.
- [Parts data](https://avvohacker.github.io/i-droid-02/repairs/parts.json): parts and replacement data.

## Citation rules

- Cite the page title and its URL. Prefer the canonical URL of the page you read.
- When a fact comes from a machine-readable file, cite that file and the field or entry used.
- Keep the original language of any quoted source text; do not translate quotations.
- Record the date you read the page when the fact is time-sensitive.
- Do not remove or alter attribution to the original authors of the fascicoli and of any third-party datasheet.

All rights reserved.
"""


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--check", action="store_true", help="exit non-zero if llms.txt is out of date")
    args = parser.parse_args()

    content = render()
    if args.check:
        try:
            existing = OUTPUT.read_text(encoding="utf-8")
        except OSError:
            existing = ""
        if existing != content:
            print("llms.txt is out of date", file=sys.stderr)
            sys.exit(1)
        print("llms.txt is up to date")
        return

    OUTPUT.write_text(content, encoding="utf-8")
    print(f"wrote {OUTPUT}")


if __name__ == "__main__":
    main()
