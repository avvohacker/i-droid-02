---
layout: default
title: Coverage by robot area
---

# Coverage by robot area


Measures on this page: 2 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Coverage: 72 of the 75 fascicoli (75-issues reading) hosted and read (96.0%). Three are not hosted and have no verified subject, parts or measurements: 15, 28, 29. They are excluded from every count below; their gaps are tracked in `docs/research/wanted.md`.

Counts are derived from `docs/data/fascicoli/*.json` by `tools/check_area_coverage.py`. A fascicolo can belong to more than one area, so the card counts do not add up to 72. "Measurements" counts entries that carry a numeric value, a unit and a printed page.

| Area | Fascicoli treating it | Cards | Measurements with unit and page |
|---|---|---:|---:|
| Testa e sensori | 01-11, 14, 23, 27, 45-47, 51, 53, 59, 61-64, 66 | 25 | 88 |
| Locomozione | 16-22, 31, 32, 34-41, 43, 44, 48-50, 56-60 | 27 | 52 |
| Braccia e mani | 18-22, 27, 34, 68-75 | 15 | 51 |
| Alimentazione | 06, 11-14, 23, 26 | 7 | 48 |
| Comunicazione | 14, 24, 26, 30, 33, 40, 42, 50, 52, 55, 71 | 11 | 36 |
| Struttura meccanica | 16-22, 31, 32, 34-41, 43, 44, 48-50, 56-60, 72, 73, 75 | 30 | 70 |

## What remains without a source

- Testa e sensori: component part numbers are mostly unstated (motors, gearboxes, encoders, microphones, ultrasonic transducers/receivers, temperature and light sensors, CMOS camera designation ambiguous between Sino-Pro SP2030x and Pixel Plus P02030NC). Missing fascicoli 15, 28, 29 may cover parts of this area.
- Locomozione: motor electrical data (voltage, current, torque), gear ratios, wheel dimensions and shaft diameters are not stated in the fascicoli; only screw sizes and counts are given.
- Braccia e mani: screw sizes are stated but head type, thread pitch, material, plating and strength class are not; motor and encoder part numbers are not stated; the mapping from the neural network (fascicolo 70) to motors is undocumented (`docs/research/gaps/neural-network-to-motor-mapping.md`).
- Alimentazione: cell chemistry, regulator/converter/protection circuit, charging current and time, charger specification, power consumption and autonomy are not stated at level L1; cell size (AA vs AAA) was resolved by direct observation (L0), not by the fascicoli.
- Comunicazione: bus protocol, voice-command subscriber and timing details are not fully stated (`docs/research/gaps/bus-protocol.md`, `bus-addresses-timing.md`, `voice-command-subscriber.md`); software compatibility is documented separately.
- Struttura meccanica: overall dimensions, masses, materials and surface finish are not stated; only work-area guidance (about 1 x 1 m [fonte](../measures.json#F01-002)) and screw sizes are given.

## Screws and standards

Screw and connector sizes in the fascicoli are given in millimetres (for example 2,6x6 mm, 2,6x8 mm, 3x10 mm). The repository records them verbatim in `docs/research/bom.md` and classifies them as metric screws by diameter and length in `docs/procurement.md`; no inch equivalents are used or implied. The only inch figure in the repository is the CMOS sensor optical format (1/4.5 inch [fonte](../measures.json#PO2030N-001)), which is a sensor specification, not a screw or connector size, and is not converted.
