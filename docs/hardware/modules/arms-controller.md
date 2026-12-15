---
layout: default
title: Arms Controller
---

# Arms Controller


Measures on this page: 20 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Manages the arm motors and their optical encoders [23] (fascicolo 14, p. 13).
- Controls the temperature sensor, the position lights, any tools connected to the arms, and all general-purpose inputs and outputs available on the breadboard mounted above the pouch (marsupio) of I-Droid01 [23] (fascicolo 14, p. 13).

## Electronics

- Microcontroller: 8-bit, 8 KB [fonte](../../measures.json#F14-001) Flash, 1 KB [fonte](../../measures.json#F14-002) RAM [23] (fascicolo 14, p. 13).

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- Freescale MC68HC908AP8 microcontroller. Function: 8-bit MCU with 8 KB [fonte](../../measures.json#F14-001) flash and 20 MHz [fonte](../../measures.json#MC68HC908AP64-019) clock (slide); manages arm motors and optical encoders, the temperature sensor, position lights, arm tools and breadboard GPIO (function stated in fascicolo 14, p. 13, level L1). Datasheet: public, NXP MC68HC908AP family Rev. 4 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC68HC908AP64.pdf; official product page http://web.archive.org/web/20260717110705/https://www.nxp.com/products/HC08AP (archived), HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20240915180858/https://www.nxp.com/docs/en/data-sheet/MC68HC908AP64.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: 5 V [fonte](../../measures.json#MC68HC908AP64-001) I/O, on-chip voltage regulator with 100 nF [fonte](../../measures.json#MC68HC908AP64-003) bypass, crystal oscillator. Status: legacy 8-bit MCU. Functional substitute criterion: 8-bit (or better) MCU with at least 8 KB [fonte](../../measures.json#F14-001) flash, 1 KB [fonte](../../measures.json#F14-002) RAM, timers for motor and encoder capture, and an ADC for the temperature sensor; verify 5 V [fonte](../../measures.json#MC68HC908AP64-001) I/O and clock.
- National Semiconductor / Texas Instruments LM35 temperature sensor. Function: temperature sensor managed by the Arms controller (fascicolo 14, p. 13, level L1; part number from level L2). Datasheet: public, TI LM35 (https://www.ti.com/lit/ds/symlink/lm35.pdf). Restoration data: analog output 10 mV [fonte](../../measures.json#LM35-001) per degree C, 4-30 V [fonte](../../measures.json#LM35-002) supply, -55 to +150 C [fonte](../../measures.json#LM35-004) range, under 60 uA [fonte](../../measures.json#LM35-003) drain. Status: active (TI lists it as production data). Functional substitute criterion: analog temperature sensor with a documented transfer function and a supply range compatible with the module; verify calibration and self-heating.

## Imported values (fascicolo sources)

These values are stated in the fascicoli and are not present in the RoboTech slides (level L2). Each is cited to its fascicolo and page; values that come from a single fascicolo are marked as single source.

- Interface socket voltages (fascicolo 69, p. 16, single source): socket 1 gives 6 V [fonte](../../measures.json#F23-005) with rechargeable cells or 7.5 V [fonte](../../measures.json#F23-003) with alkaline cells; socket 4 gives 3 V [fonte](../../measures.json#F06-004) for the electronics; 0 V [fonte](../../measures.json#F69-007) reference.

## Imported values (datasheet sources)

- MC68HC908AP8 (scheda MC68HC908AP64, p. 297): 5 V [fonte](../../measures.json#MC68HC908AP64-001) I/O; on-chip regulator 2.5 V [fonte](../../measures.json#MC68HC908AP64-002) (p. 27); 100 nF [fonte](../../measures.json#MC68HC908AP64-003) bypass.

## Electrical characteristics for a substitute (datasheet, level L2)

Values a restorer needs to check a substitute microcontroller (MC68HC908AP family, Rev. 3) and temperature sensor (LM35).

MC68HC908AP8 (scheda MC68HC908AP64):

| Parameter | Value | Register entry | Page in held document |
|---|---|---|---|
| Supply voltage (operating range) | 2.7 to 5.5 V | MC68HC908AP64-005 | p. 298  [fonte] |
| I/O supply voltage (nominal) | 5 V | MC68HC908AP64-001 | p. 299  [fonte] |
| On-chip regulator output (VREG) | 2.5 V | MC68HC908AP64-002 | p. 25  [fonte] |
| Regulator bypass capacitor | 100 nF | MC68HC908AP64-003 | p. 27  [fonte] |
| Supply current, run (8 MHz), typical | 10 mA | MC68HC908AP64-006 | p. 299  [fonte] |
| Supply current, run (8 MHz), max | 20 mA | MC68HC908AP64-007 | p. 299  [fonte] |
| Supply current, wait, typical | 2.5 mA | MC68HC908AP64-008 | p. 299  [fonte] |
| Supply current, wait, max | 10 mA | MC68HC908AP64-009 | p. 299  [fonte] |
| Operating temperature range | -40 to +85 C | MC68HC908AP64-004 | p. 298  [fonte] |
| Package pin count | 42 pins | MC68HC908AP64-010 | p. 24  [fonte] |
| Flash memory | 8 KB Flash | F14-001 | fascicolo 14, p. 13  [fonte] |
| RAM | 1 KB RAM | F14-002 | fascicolo 14, p. 13  [fonte] |

LM35 temperature sensor (scheda LM35, p. 1):

| Parameter | Value | Register entry | Page in held document |
|---|---|---|---|
| Linear scale factor | 10 mV/°C | LM35-001 | p. 1  [fonte] |
| Operating supply voltage range | 4-30 V | LM35-002 | p. 1  [fonte] |
| Supply current (less than) | 60 μA | LM35-003 | p. 1  [fonte] |
| Rated temperature range | -55 to +150 C | LM35-004 | p. 1  [fonte] |

## Mounting location

- The mounting position of the Arms controller board itself is not stated in the fascicoli [23].

## Connections, power and signals

- Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].

## Fascicoli in which it appears

09, 14, 26, 27, 44, 54, 59, 64, 66, 67, 68, 69, 70, 72, 73, 75 (source [23]).
