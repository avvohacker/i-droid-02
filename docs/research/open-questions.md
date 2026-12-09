---
layout: default
title: Open questions
---

# Open questions


Measures on this page: 1 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Two contradictions are recorded here and left open. No value is chosen as correct. Each table lists every fascicolo statement that asserts a value, every `docs/hardware/` statement that asserts the other value, and what would be needed to close the question.

## 1. Bluetooth range: 30 m vs 1-100 m

| Source | Location | Statement |
|---|---|---|
| Fascicolo | fascicolo 14, p. 2 | "in pratica un collegamento tra due dispositivi di classe 2 in campo aperto può essere stabilito ad una distanza di una trentina di metri" (a link between two class 2 devices in open field can be established at a distance of about thirty metres) |
| Fascicolo | fascicolo 40, p. 16 | "1-100 m" distance covered by the Bluetooth signal |
| Hardware document | bluetooth.md | "In practice, a link between two class 2 devices in open field can be established at a distance of about thirty metres" |
| Hardware document | bluetooth.md | "It is a class 2 device, that is, an intermediate power class" |

What would close it: a measurement on a real unit (RSSI / link drop distance in open field with a known counterpart device), or an official National Semiconductor / Texas Instruments LMX9830 datasheet stating the class 2 output power and sensitivity. The LMX9830 datasheet is not available (TI page HTTP 404, Mouser anti-bot); until it is, both figures remain on record.

## 2. Battery cell size: AA vs AAA

| Source | Location | Statement |
|---|---|---|
| Fascicolo | fascicolo 11 | "Vano definitivo per otto batterie" (final compartment for eight batteries), cell size not stated |
| Fascicolo | fascicolo 12, p. 14 | "8 batterie AA" in the final battery compartment |
| Fascicolo | fascicolo 13, p. 10 | "Vano definitivo per otto batterie", cell size not stated |
| Fascicolo | fascicolo 14, p. 14 | "dovrà contenere otto pile di tipo AA" (must contain eight AA cells) |
| Fascicolo | fascicolo 16, p. 16 | "8 batterie AA" during the Sound Follower test |
| Level L2 (RoboTech slides) | sources [2][3] | 8 AAA cells |
| Hardware document | power.md | "The final battery compartment holds eight cells" |
| Hardware document | power.md | "Fascicolo 14 states that the compartment must contain eight AA cells" |
| Hardware document | power.md | "Level L2 (RoboTech slides) gives 8 AAA cells, which disagreed with level L1 on the cell size" |
| Hardware document | power.md | "resolved in favour of AA by direct owner observation (L0, source [24])" |
| Level L0 (owner observation) | source [24] | direct observation of an i-Droid 01 unit: AA cells |

What would close it: a photograph of the battery compartment of a real i-Droid 01 unit showing the cell size and the holder, or an official De Agostini document stating the cell type. The L0 observation supports AA, but it is a single observation and is recorded as such; the L2 value is retained as RoboTech's data.


## 3. Bluetooth frequency unit: MHz vs GHz

| Source | Location | Statement |
|---|---|---|
| Fascicolo | fascicolo 40, p. 16 | "appartenenti all'intervallo compreso all'incirca tra i 2.400 e i 2.485 MHz" (frequencies in the interval approximately between 2.400 and 2.485 MHz) |
| Fascicolo (structured data) | docs/data/fascicoli/40.json, measurement on p. 16 | value "2.400-2.485", unit "MHz", context "intervallo di frequenze radio usato dal Bluetooth [sic]" |
| Hardware document | bluetooth.md | "2.400-2.485 GHz (the fascicolo prints MHz)" |
| Hardware document | coherence-audit-full.md | "2.400-2.485 GHz (the fascicolo prints MHz)" |

What would close it: nothing further; 2.400-2.485 MHz is not a valid Bluetooth band, so the printed unit is an error in the fascicolo. The hardware documents therefore state the correct unit (GHz) and record that the fascicolo prints MHz. The fascicolo card keeps the printed value with the [sic] annotation.


All rights reserved.
