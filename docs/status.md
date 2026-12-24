---
layout: default
title: Status
---

# Status

## Repository metrics

- Markdown pages under `docs/`: 134.
- Sections in the client-side search index: 1141.
- Internal relative links checked: 1260; broken: 0.
- Orphan pages (not linked from any Markdown file): 0.
- Structured fascicolo cards: 75 of 75 (75-issues reading) (built from text read at the host site for 69 of them; 6 from held PDF copies).
- Measurements with a numeric value, unit and page: 204.
- Measures with source (fonte): 632; without source (senza fonte): 109.
- Fascicoli covered: 75 of 75 (75-issues reading) (6 held in copy; 69 read from the host site).

## Done

- Initial online research on De Agostini's i-Droid 01 completed.
- Bibliography collected with URLs and access dates: `sources.md`.
- Hardware and software overview drafted from RoboTech's university lecture material.
- Component list drafted from the same lecture material.
- Bill of materials derived from the hosted fascicoli (`research/bom.md`).
- Known issues and fixes collected from Instructables and Reddit.
- Source hierarchy and methodology published (`methodology.md`).
- Module datasheets and component identification published under `hardware/modules/`.
- Power, assembly, troubleshooting, software, programming and repairs pages published.
- Coverage published (`coverage.md` and `data/fascicoli.json`).
- Repository health page: [health.md](health.md).
- Measurement plan, sheet and form published under `repairs/`.
- Client-side search published (`search.md`).
- Site audit published (`research/site-audit-2026-12-07.md`).
- Web search for sources on the 80 unsourced measures completed (passes 1-7): 8 closed, 16 of group (b) remain without source; see `reports/unsourced-80-classification.md`.
- Source discordances report: rows 1-7 are closed; row 13 (MCU clock, 20 MHz vs 32 MHz) remains open and needs a physical measurement; see `reports/source-discordances.md`.
- Firmware size budget: sixteen safe cuts applied; the console build is 7307 bytes, 821 bytes under the 8128-byte threshold (`research/size-budget.md`).

## Not yet verified

- No hands-on inspection of an i-Droid 01 unit.
- No electrical measurements, oscilloscope captures or firmware dumps.
- No reproduction of the control software or of the reported fixes.
- Fascicoli 15, 28 and 29 are now held; their subjects are known.
- No manufacturer part number is stated in any fascicolo.

## Blockers / decisions needed

See `next-steps.md`.

- Open source discordance row 13 (MCU clock: 20 MHz slide value vs 32 MHz crystal and PLL per noritan.org). It needs a physical measurement of the crystal and PLL configuration on a real board; it is not a decision for the owner.
- No firmware size blocker: the sixteen safe cuts bring the console build from 8818 to 7307 bytes, 821 bytes under the 8128-byte threshold, with the threshold unchanged.

## Pending decisions for the owner

- Whether to mirror the fascicoli PDFs in this repository (copyright of De Agostini; likely not allowed).
- Whether to include third-party code as a submodule or only link to it.
- Which language(s) to prioritise for documentation beyond English.

All rights reserved.
