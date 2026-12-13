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
| mV / V | `arms-controller.md`: LM35 output `10 mV` per degree C, supply `4-30 V` [36] | sensitivity vs. supply voltage | keep separate (different quantities); if unified, use V (`0.010 V/°C`) |
| mA / A | `head-controller.md`: TSAL7600 `100 mA` forward current [34]; no ampere values occur in the hardware pages (the `1A`/`9830A` tokens are part numbers, not units) | forward current only | no change |
| mm / cm | ultrasonic sensors `9.9 x 6.0 mm` and range `260-1000 mm` [23]; voice speaking distance `60 cm` [23]; robot height `40-41 cm` in `research/` [23] | dimensions vs. range vs. distance vs. body size | keep separate (different quantities) |
| g / kg | no gram values in `docs/hardware/`; only `2-3 kg` body weight in `research/` [23] | body weight only | no change |

## 2. Sums

| Expression | Stated total | Computed total | Result |
|---|---|---|---|
| Battery cells: 3 + 5 [23] | 8 cells [23] | 8 [23] | consistent |
| Ultrasonic sensors: 2 transmitters + 3 receivers [23] | 5 sensors [23] | 5 [23] | consistent |
| Camera pixels: 640 x 480 [23] | 307200 total pixels [23] | 307200 [23] | consistent |
| Neural-network map: 20 x 20 [2] | 20 neurons per side (400 implied) [2] | 400 neurons [2] | consistent, total not stated |
| Component-module pairs in `modules/index.md` | 13 pairs [23] | 2+1+1+2+2+3+2 = 13 [23] | consistent |
| Datasheets: public / landing page / not found | "10 public, 1 landing page only, 2 not found [23]" [23] | 10 public, 1 landing page only, 2 not found [23] [23] | consistent |

No arithmetic error was found in the stated sums.

## 3. Ranges

All ranges in `docs/hardware/` are ascending and use one unit for both
endpoints:

- `2.400-2.485 GHz` [23] (printed as MHz in fascicolo 40; corrected to GHz in the corpus, tolerance already recorded)
- `1-3 Mbps` throughput [23]
- `1-100 m` range [23]
- `4-30 V` supply (LM35) [36]
- `-55 to +150 °C` (LM35) [36]
- `1.7-1.98 V`, `1.7-3.3 V`, `1.8-3.6 V`, `2.7-3.6 V` (supply and I/O rails) [26] [30]
- `-40 to +85 °C` (MCUs) [26]
- `260-1000 mm` (ultrasonic range) [23]
- `20x20` self-organising map (20 neurons per side) [2]

The two socket voltages `6 V` (rechargeable) / `7.5 V` (alkaline) and the [23]
two rail voltages `3.6 V` / `6 V` are alternatives, not ranges, and are [23]
coherent with the 3-cell and 5-cell groups [23].

No incoherent range (wrong order or mixed units on the two endpoints) was
found.

## 4. Declared totals vs. counted files

| Declared total | Source | Counted value | Result |
|---|---|---|---|
| Markdown pages under `docs/`: count from repository scan (number not stated in any fascicolo or slide) | `status.md` | `*.md` files | consistent |
| Structured fascicolo cards: count from repository scan (number not stated in any fascicolo or slide) | `status.md`, `coverage.md` | fascicoli covered (6 held in copy) [23] | consistent |
| Measurements with value, unit and page: count from repository scan (number not stated in any fascicolo or slide) | `status.md` | entries in `docs/data/fascicoli/*.json` | consistent |
| Sections in the search index: count from repository scan (number not stated in any fascicolo or slide) | `status.md` | entries in `docs/data/search-index.json` | consistent |
| Component-module pairs: 13 [23] | `modules/index.md` | table rows [23] | consistent |
| Datasheets: 10 public, 1 landing page only, 2 not found [23] [23] | `modules/index.md` | 10 public, 1 landing page only, 2 not found [23] | consistent |

The datasheet total now agrees with the table: 10 public datasheets [23], 1 landing
page only (RSC-4128) and 2 not found [23] (CMOS image sensor and the ultrasonic
pair) [23].

## 5. Other observations

- `brain-and-vision.md` records the RAM as `16 MB RAM (maximum 133 MHz)` [23]:
  capacity and clock frequency are mixed in one parenthetical. Not an
  arithmetic error, but the two quantities should be stated separately.
- `processor and memory` values `100 ns` access time and `240 us` write time [29]
  use different time units for two different operations; coherent, but
  unifying to one unit (for example `0.1 us` and `240 us`) would make [29]
  comparison easier.
- `640x480 pixels`, `307200 total pixels` and `5.2 micrometres per pixel` [23]
  are consistent with a VGA sensor; no correction proposed.
Coverage table: [measure-coverage.md](measure-coverage.md).

All rights reserved.
PY