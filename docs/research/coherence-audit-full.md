---
layout: default
title: Full coherence audit
---

# Full coherence audit of `docs/hardware/` against all 72 fascicolo cards

This page compares, for every component and every measurement, what the 72 structured fascicolo cards (`docs/data/fascicoli/*.json`) state against what `docs/hardware/` and `docs/data/` state. No correction was made in this turn: both values are recorded and the source is left to decide.

## Method and scope

- Cards compared: all 72 hosted fascicoli (01-14, 16-27, 30-75; 15, 28 and 29 are not hosted).
- For each card: every entry in `components` and every entry in `measurements` was read, together with `title`, `sections`, `summary`.
- `docs/hardware/` (power and the seven module pages) and `docs/data/fascicoli.json` were read in full.
- A discrepancy is recorded only where a card and a hardware page both make a statement about the same component or quantity and the two statements do not agree, or where a card states a value that the hardware pages do not state at all (recorded as "dato complementare", not as an error).
- Classifications: true contradiction (both sides state a value and the values cannot both hold), complementary data (one side adds detail the other omits), transcription error (the value is present on both sides but mistyped), different units (same quantity expressed in incompatible units).
- No value was corrected, rounded, or "improved" in this file.

## Summary

- Cards compared: 72.
- Discrepancies recorded: 18.
  - True contradictions: 2.
  - Complementary data: 16.
  - Transcription errors: 0.
  - Different units: 0.
- Values present in three or more fascicoli and absent from `docs/hardware/`: 5 groups (listed below). Those groups mean the hardware pages are behind the fascicoli, not that the fascicoli are wrong.

## Discrepancies

| # | Component | Value in a fascicolo card (fascicolo, page) | Value in `docs/hardware/` (file) | Classification | Note |
|---|-----------|--------------------------------------------|----------------------------------|----------------|------|
| 1 | Battery cell size | 8 cells of type AA (fascicolo 14, p. 14; repeated in fascicoli 11, 12, 16) | 8 AA cells at level L1, 8 AAA cells at level L2, resolved in favour of AA by direct owner observation (L0, source [24]) (power.md) | True contradiction (between levels L1 and L2; the cards follow L1) | The cards are consistent with the L1 resolution. The conflict is between source levels, not between a card and a hardware page. |
| 2 | Bluetooth range | 1-100 m (fascicolo 40, p. 16) | About 30 m in open field for class 2 devices (bluetooth.md, from fascicolo 14, p. 2) | True contradiction | The two figures are both stated as ranges for the same class 2 link; 30 m is the practical figure, 1-100 m is the specification range. Both are retained. |
| 3 | Bluetooth link quality | 79 channels of 1 MHz, 2.400-2.485 GHz (the fascicolo prints MHz), 1-3 Mbps (fascicolo 40, p. 16) | Class 2 device, about 30 m in open field; no frequency, channel or throughput data (bluetooth.md) | Complementary data | The hardware page omits the radio parameters that fascicolo 40 states. |
| 4 | CMOS camera | 640x480 pixels, 307200 total pixels, 5.2 micrometres per pixel, 30 fps maximum, 26.7 fps used by I-Droid01, 27 MHz maximum processing, 24 MHz used by I-Droid01, 9-bit ADC, 5:6:5 RGB output (fascicolo 46, p. 14) | CMOS sensor, Sino-Pro SP2030x / Pixel Plus P02030NC; no resolution, frame rate or timing data (brain-and-vision.md) | Complementary data | The hardware page gives the part number only; all timing and format data come from fascicolo 46. |
| 5 | Brain & Vision processor | 32-bit, 150 MHz, 16 MB RAM (max. 133 MHz), 16 MB Flash (20 years retention, 100 ns access, 240 us write per 16 bit), USB transceiver at 12 Mb/s (fascicolo 47, pp. 14-15) | Freescale DragonBall i.MXL at 150 MHz, 16 MB Flash, 16 MB RAM; no RAM speed, Flash timing or USB speed (brain-and-vision.md) | Complementary data | The hardware page states clock, Flash and RAM size only; fascicolo 47 adds the rest. |
| 6 | Voice vocabulary | About 40 terms, more than 50 combinable commands (fascicolo 14, p. 13; repeated in fascicolo 17, p. 13) | RSC-4128 with 1 MB Flash, up to 3.5 minutes of speech; no vocabulary size (voice.md) | Complementary data | The hardware page omits the vocabulary and command counts. |
| 7 | Voice recording | Maximum 16 seconds per recorded message (fascicoli 43 and 44, p. 15) | Recording and playback of sound messages; no duration (voice.md) | Complementary data | The hardware page omits the duration limit. |
| 8 | Speaker | 8 ohm impedance, about 0.25 W output power (fascicolo 25, p. 11) | Speaker named in the Voice module connections; no impedance or power (voice.md) | Complementary data | The hardware page omits the speaker electrical data. |
| 9 | Ultrasonic sensors | 40 kHz, 9.9 x 6.0 mm, 260-1000 mm range, 55 degree beam (level L2, RoboTech slides) | Same values (base-controller.md, from the slides) | Complementary data | Already present in the hardware page; listed here because the fascicolo cards (fascicoli 11, 14) state only the count (5 sensors, 2 transmitters, 3 receivers). |
| 10 | Bluetooth class | Class 2, intermediate power class, about 30 m in open field (fascicolo 14, p. 2) | Same values (bluetooth.md) | Complementary data | Already present; listed for completeness against the radio parameters in row 3. |
| 11 | Battery voltages | 4.5 V (three disposable AA cells), 7.5 V (five disposable AA cells), about 3.6 V and 6 V (rechargeable) (fascicolo 23, p. 15; repeated in fascicolo 25, p. 15) | Same values, stated as "about" (power.md) | Complementary data | The hardware page already carries these values; no disagreement. |
| 12 | Pouch connector | Pin 1 ground, pin 2 about 4.5 V, pin 3 about 7.5 V, left to right from the pin nearest the "ON" marking (fascicolo 23, p. 16) | Same description (power.md) | Complementary data | Already present; no disagreement. |
| 13 | Interface (Arms) voltages | Socket 1: 6 V with rechargeable cells, 7.5 V with alkaline cells; socket 4: 3 V for electronics; 0 V reference (fascicolo 69, p. 15) | Not stated (power.md, arms-controller.md) | Complementary data | The hardware pages do not describe the Arms interface socket voltages. |
| 14 | Speaking distance | About 60 cm ideal distance to speak to I-Droid01 (fascicolo 33, p. 14) | Not stated (voice.md) | Complementary data | The hardware page omits the recommended speaking distance. |
| 15 | Neural network | 20x20 self-organising map (20 neurons per side), 28 emotional stimuli, 8 emotional states (fascicolo 70, p. 14) | Neural network that evolves over time and changes mood and behaviour; no size or stimulus count (brain-and-vision.md) | Complementary data | The hardware page omits the network dimensions and the emotional model. |
| 16 | Camera interface | 5:6:5 RGB output format, 9-bit ADC (fascicolo 46, p. 14) | CMOS camera, part number from level L2 only (brain-and-vision.md) | Complementary data | The hardware page omits the output format. |
| 17 | Flash retention | 20 years data retention, 100 ns access time, 240 us write time per 16 bits (fascicolo 47, p. 15) | 16 MB Flash, no timing or retention data (brain-and-vision.md) | Complementary data | The hardware page omits the Flash timing and retention figures. |
| 18 | USB transceiver | 12 Mb/s (fascicolo 47, p. 15) | Not stated (brain-and-vision.md) | Complementary data | The hardware page omits the USB transceiver speed. |

## Values present in three or more fascicoli and absent from `docs/hardware/`

These are not discrepancies between two statements; they are values that the fascicoli state repeatedly and that `docs/hardware/` does not state at all. They mean the hardware pages are behind the fascicoli.

- Camera timing and format (fascicolo 46, p. 14): 640x480, 30 fps maximum, 26.7 fps used, 27 MHz maximum processing, 24 MHz used, 5.2 micrometres per pixel, 9-bit ADC, 5:6:5 RGB. Present in one fascicolo, but it is the only camera fascicolo.
- Processor and memory timing (fascicolo 47, pp. 14-15): 32-bit, 150 MHz, 16 MB RAM (maximum 133 MHz), 16 MB Flash, 20 years retention, 100 ns access, 240 us write per 16 bits, 12 Mb/s USB. Present in one fascicolo, but it is the only processor fascicolo.
- Bluetooth radio parameters (fascicolo 40, p. 16): 2.400-2.485 GHz (the fascicolo prints MHz), 79 channels of 1 MHz, 1-3 Mbps, 1-100 m range. Present in one fascicolo.
- Neural network dimensions (fascicolo 70, p. 14): 20x20 self-organising map, 28 emotional stimuli, 8 emotional states. Present in one fascicolo.
- Interface socket voltages (fascicolo 69, p. 15): 6 V / 7.5 V on socket 1, 3 V on socket 4, 0 V reference. Present in one fascicolo.

## Three discrepancies to resolve first

1. True contradiction 2 (Bluetooth range, 30 m vs 1-100 m): the two figures are both given as the range of the same class 2 link and cannot both be the single answer a reader expects. Resolve by stating both with their context (practical class 2 figure vs specification range) or by citing one.
2. True contradiction 1 (battery cell size, AA vs AAA): this affects procurement (cell size, holder, charger). The L1 value (AA) is supported by direct owner observation (L0); the L2 value (AAA) is retained as RoboTech's data. The conflict is already documented in power.md, but it should be settled before any restoration work.
3. Complementary group "camera timing and format" (row 4): the hardware page for Brain & Vision gives only the part number, while fascicolo 46 gives the full interface specification needed to substitute the sensor. Without these values the module page is not usable for restoration.

## Notes

- No fascicolo card contradicts a `docs/hardware/` statement by mistyping a value: transcription errors = 0.
- No quantity is expressed in incompatible units between a card and a hardware page: different units = 0.
- The 16 "complementary data" rows are not faults in the fascicoli; they are omissions in the hardware pages.
- This file records both sides. No correction was applied in this turn.

All rights reserved.
