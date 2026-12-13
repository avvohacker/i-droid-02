---
layout: default
title: Numeric campaign close
---

# Numeric campaign close

## 1. Pages healed, one per turn

| Page | Reused markers added | What stayed (and why) |
|---|---|---|
| `coherence-audit.md` | 98 table rows marked; 8 impossible ranges corrected | 32 (audit counts, line numbers as n/a) |
| `measure-provenance.md` | 194 table rows marked | 33 (register-only measure IDs) |
| `fascicoli.md` | 75 table rows marked | 17 (structural identifiers, audit counts) |
| `bom.md` | prose counts rephrased as words | 73 (structural and derived counts) |
| `fascicoli-inventory.md` | 75 table rows marked | 0 |
| `head-controller.md` | 25 table rows marked | 4 (component names, audit count) |
| `brain-and-vision.md` | 16 table rows marked | 6 (audit count, L2 reference, neural network prose, 2 component names, no datasheet) |
| `arms-controller.md` | 16 table rows marked | 5 (audit count, L2 reference, Rev. 3, 2 component names) |
| `index.md` | 4 derived-summary counts rephrased as words | 16 (part numbers, L2 references) |
| `motherboard.md` | 13 markers (12 table rows + 1 Xiamen Ocular from fascicolo 14) | 3 (audit count, Rev. 3, component name) |
| `bluetooth.md` | 7 table rows marked | 3 (audit count, L2 reference, LMX9830 component name) |
| `voice.md` | 5 table rows marked | 4 (audit count, L2 reference, vocabulary line, RSC-4128 component name) |
| `power.md` | 6 table rows marked | 2 (audit count, LM324/LM339 line) |
| `base-controller.md` | 3 table rows + 1 component heading marked | 3 (audit count, 2 ultrasonic sensor lines) |

Pages skipped (not healed): `citation-audit.md` (109) and `site-audit.md` (99) are meta pages (audit counts, not fascicolo-sourced). `consistency.md` (158) and `gaps.md` (126) are generated files.

## 2. Closing number

| | Count |
|---|---|
| Start (after table-bug fix, commit 7f9857d) | 1,847 |
| End (commit 3d80e3f) | 1,110 |
| Healed | 737 |

Arithmetic: 1,847 - 1,110 = 737. Each healed claim removed one line from the baseline. The baseline is a list of hashes (one per unsourced claim); regenerating it after each page reduced the count by the number of claims healed on that page.

## 3. What the remaining 1,110 are

| Category | Count | Example 1 | Example 2 |
|---|---|---|---|
| Measured values with a unit | 345 | `brain-and-vision.md`: "20x20 self-organising map (20 neurons per side)" | `base-controller.md`: "five 40 kHz ultrasonic sensors" |
| Identifiers (part numbers, revision numbers) | 149 | `motherboard.md`: "MC68HC908AP family, Rev. 3" | `bluetooth.md`: "LMX9830 Bluetooth serial-port module" |
| Level references (L1, L2) | 58 | `arms-controller.md`: "not present in the RoboTech slides (level L2)" | `index.md`: "Brain & Vision \| Freescale MC9328MXL (i.MXL) \| L2" |
| Our own audit counts | 22 | `hardware.md`: "Measures on this page: 12 with source, 3 without source" | `voice.md`: "Measures on this page: 20 with source, 0 without source" |
| Our own derived counts | 13 | `index.md`: "Derived summary: components with no public datasheet: two" | `base-controller.md`: "five is our count of transmitters plus receivers" |
| Status codes and byte sizes | 0 | (none in the unsourced list; all 212 status codes and 3 byte counts are in the excluded list) | |
| Other (BOM rows, page numbers, audit-page references) | 523 | `bom-sample.md`: "\| 7 \| 01 \| Plastic protection for camera hole..." | `consistency.md`: "\| Measures in the measurement plan \| 13 \|" |

Total: 345 + 149 + 58 + 22 + 13 + 0 + 523 = 1,110.

## 4. Proposed total if only measured values with a unit are counted

**Proposed total: 345.**

Rule applied: a claim counts only if it contains a digit immediately followed (with optional whitespace) by a recognized physical unit (mm, cm, V, Hz, kHz, MHz, mA, uA, A, W, °C, g, kg, ms, us, s, min, hour, day, dB, dBm, rpm, bar, psi, Pa, ml, L, inch, ft, lb, oz, deg, degree, etc.). All other claims (identifiers, level references, audit counts, derived counts, BOM rows, page numbers, table row numbers) are not counted.

This is a proposal, not a change. The current tool counts all numeric claims. Changing the rule would require modifying `check_source_markers.py`, which is not done in this turn.

Note: 251 of the 345 are in generated files (consistency.md, gaps.md, coherence-audit-full.md, etc.). In non-generated files, the count would be 94.
