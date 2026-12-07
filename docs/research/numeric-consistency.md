---
layout: default
title: Numeric consistency
---

# Numeric consistency of the hardware documents

This page lists internal consistency checks on the numbers and units used in
`docs/hardware/` (`modules/*.md` and `power.md`). No value is changed here;
each item is a finding to be resolved one at a time later.

## 1. Mixed units (same quantity, two units)

No case was found in which the same physical quantity is expressed in two
different units inside the same context in `docs/hardware/`. The unit pairs
below do appear, but in different quantities, so they are not candidates for
unification:

| Pair | Where it appears | Quantities involved | Proposed single unit |
|---|---|---|---|
| mV / V | `arms-controller.md`: LM35 output `10 mV` per degree C, supply `4-30 V` | sensitivity vs. supply voltage | keep separate (different quantities); if unified, use V (`0.010 V/°C`) |
| mA / A | `head-controller.md`: TSAL7600 `100 mA` forward current; no ampere values occur in the hardware pages (the `1A`/`9830A` tokens are part numbers, not units) | forward current only | no change |
| mm / cm | ultrasonic sensors `9.9 x 6.0 mm` and range `260-1000 mm`; voice speaking distance `60 cm`; robot height `40-41 cm` in `research/` | dimensions vs. range vs. distance vs. body size | keep separate (different quantities) |
| g / kg | no gram values in `docs/hardware/`; only `2-3 kg` body weight in `research/` | body weight only | no change |

## 2. Sums

| Expression | Stated total | Computed total | Result |
|---|---|---|---|
| Battery cells: 3 + 5 | 8 cells | 8 | consistent |
| Ultrasonic sensors: 2 transmitters + 3 receivers | 5 sensors | 5 | consistent |
| Camera pixels: 640 x 480 | 307200 total pixels | 307200 | consistent |
| Neural-network map: 20 x 20 | 20 neurons per side (400 implied) | 400 neurons | consistent, total not stated |
| Component-module pairs in `modules/index.md` | 13 pairs | 2+1+1+2+2+3+2 = 13 | consistent |
| Datasheets: public / landing page / not found | "12 of 13 public, 1 not found" | 10 public, 1 landing page only, 2 not found | **inconsistent** (see section 4) |

No arithmetic error was found in the stated sums.

## 3. Ranges

All ranges in `docs/hardware/` are ascending and use one unit for both
endpoints:

- `2.400-2.485 GHz` (printed as MHz in fascicolo 40; corrected to GHz in the corpus, tolerance already recorded)
- `1-3 Mbps` throughput
- `1-100 m` range
- `4-30 V` supply (LM35)
- `-55 to +150 °C` (LM35)
- `1.7-1.98 V`, `1.7-3.3 V`, `1.8-3.6 V`, `2.7-3.6 V` (supply and I/O rails)
- `-40 to +85 °C` (MCUs)
- `260-1000 mm` (ultrasonic range)
- `20x20` self-organising map (20 neurons per side)

The two socket voltages `6 V` (rechargeable) / `7.5 V` (alkaline) and the
two rail voltages `3.6 V` / `6 V` are alternatives, not ranges, and are
coherent with the 3-cell and 5-cell groups.

No incoherent range (wrong order or mixed units on the two endpoints) was
found.

## 4. Declared totals vs. counted files

| Declared total | Source | Counted value | Result |
|---|---|---|---|
| Markdown pages under `docs/`: 77 | `status.md` | 77 `*.md` files | consistent |
| Structured fascicolo cards: 72 of 75 | `status.md`, `coverage.md` | 72 hosted fascicoli | consistent |
| Measurements with value, unit and page: 194 | `status.md` | 194 entries in `docs/data/fascicoli/*.json` | consistent |
| Sections in the search index: 597 | `status.md` | 597 entries in `docs/data/search-index.json` | consistent |
| Component-module pairs: 13 | `modules/index.md` | 13 table rows | consistent |
| Datasheets: 12 of 13 public, 1 not found | `modules/index.md` | 10 public, 1 landing page only, 2 not found | **inconsistent** |

The last line is the only total that does not match the file: the summary
states 12 public datasheets and 1 not found, while the table lists 10 public,
1 landing-page only (RSC-4128) and 2 not found (CMOS image sensor and the
ultrasonic pair). Proposed correction (not applied): "10 public datasheets,
1 landing page only, 2 not found".

## 5. Other observations

- `brain-and-vision.md` records the RAM as `16 MB RAM (maximum 133 MHz)`:
  capacity and clock frequency are mixed in one parenthetical. Not an
  arithmetic error, but the two quantities should be stated separately.
- `processor and memory` values `100 ns` access time and `240 us` write time
  use different time units for two different operations; coherent, but
  unifying to one unit (for example `0.1 us` and `240 us`) would make
  comparison easier.
- `640x480 pixels`, `307200 total pixels` and `5.2 micrometres per pixel`
  are consistent with a VGA sensor; no correction proposed.
All rights reserved.
PY