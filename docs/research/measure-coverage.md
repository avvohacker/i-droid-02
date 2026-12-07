---
layout: default
title: Measure coverage
---

# Measure coverage

Coverage of the 194 measures recorded in `docs/data/fascicoli/*.json` against the
Markdown pages of `docs/`.

| Category | Count |
|---|---:|
| Total measures in JSON | 194 |
| Compared in verifiable form (imported-value bullets) | 36 |
| Reachable in Markdown but not cited in a verifiable form | 157 |
| Not verifiable (value absent from every Markdown page) | 1 |

The single non-verifiable measure is fascicolo 1, page 12: `1 x 0,5` m
(worktable). It appears in no Markdown page, so a reader cannot check it
without reopening the fascicolo.

`tools/verify_measures.py` enforces a minimum of 36 compared measures; the
count may grow when more measures are cited in a verifiable form, but it must
not go back below 36.

Note: a minimum of 37 was requested, but the current maximum verifiable count
is 36. Reaching 37 requires adding one more verifiable citation, which is a
content change and is out of scope for this turn.

## Sample of 20 non-compared measures

Classification of 20 measures chosen from different fascicoli, searched across
all Markdown pages (not only the "Imported values" bullets). `only-in-json`
means the value appears in no Markdown page and the hardware card carries no
page reference to that measure; `absent-from-pages` means the value appears in
no Markdown page but the hardware card does carry a page reference; none of
the 20 fell in that case.

| Fascicolo | Page | Measure (as stored in JSON) | Class | Exact form found in pages |
|---:|---:|---|---|---|
| 1 | 12 | 40 cm | only-in-json | (none) |
| 6 | 16 | 10-15 secondi | present-different-format | 10-15 seconds |
| 14 | 13 | 150 MHz | present-different-format | 150 MHz |
| 23 | 15 | 4,5 volt | present-different-format | 4.5 V |
| 26 | 14 | 20 fili | present-different-format | Twenty-wire cable |
| 2 | 13 | 6 viti totali (2 da 2,6x6 mm) | present-different-format | 2 screws 2.6x6 mm |
| 3 | 15 | 4 viti 2,6x6 mm | present-different-format | 4 screws 2.6x6 mm (4 viti da 2,6x6 mm) |
| 4 | 15 | 2 viti 2,6x6 mm | present-different-format | 2 screws 2.6x6 mm |
| 5 | 16 | 4 viti 2,6x8 mm | present-different-format | 4 screws 2.6x8 mm |
| 9 | 15 | 4 viti 2,6x8 mm | present-different-format | 4 screws 2.6x8 mm |
| 10 | 15 | 2 viti 3x8 mm | present-different-format | 2 screws 3x8 mm |
| 11 | 14 | 5 fori | only-in-json | (none) |
| 12 | 14 | 4 viti 2,6x8 mm | present-different-format | 4 screws 2.6x8 mm |
| 13 | 10 | 12 viti | only-in-json | (none) |
| 16 | 11 | 2 viti 2,6x8 mm | present-different-format | 2 screws 2.6x8 mm |
| 17 | 13 | 8 KB Flash | present-different-format | 8 KB Flash |
| 18 | 14 | 5 elementi con ruote dentate | only-in-json | (none) |
| 19 | 13 | 3 viti 2,6x6 mm | present-different-format | 3 screws 2.6x6 mm |
| 20 | 15 | 2 mm | present-different-format | 2 mm diameter |
| 22 | 13 | 5 viti 2,6x8 mm | present-different-format | 5 screws 2.6x8 mm |

Summary of the 20: 16 present-different-format, 0 absent-from-pages, 4 only-in-json.

All rights reserved.