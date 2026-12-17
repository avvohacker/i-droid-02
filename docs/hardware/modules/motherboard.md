---
layout: default
title: Motherboard
---

# Motherboard


Measures on this page: 32 with source (fonte), 9 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Supplies the correct voltage to all other modules; this is the origin of its name [23] (fascicolo 14, p. 12).
- Monitors the battery voltage of both the motor batteries and the electronics batteries, and makes that information available over the communication bus [23] (fascicolo 14, p. 12).
- Manages the alphanumeric display and the three-button keypad on the front of the robot's body [23] (fascicolo 14, p. 12).
- Rear connectors: 3 (Arms, Bluetooth, Voice) [23] (fascicolo 28, p. 7-8).
- Front connectors: 5 (BATTERY, KEY, LCD, BUS, HEAD) [23] (fascicolo 28, p. 10-11).

## Electronics

- Microcontroller: 8-bit, 8 KB [fonte](../../measures.json#F14-001) Flash, 1 KB [fonte](../../measures.json#F14-002) RAM [23] (fascicolo 14, p. 12).

## Electrical characteristics for a substitute (datasheet, level L2)

Values printed in the held datasheet `sources/mc68hc908ap64.pdf` (MC68HC908AP family, Rev. 3) that a restorer needs to check a substitute microcontroller. The 20 MHz [fonte](../../measures.json#MC68HC908AP64-019) clock is a slide value.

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
| Flash memory | 8 KB Flash | F14-001 | fascicolo 14, p. 12  [fonte] |
| RAM | 1 KB RAM | F14-002 | fascicolo 14, p. 12  [fonte] |

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- Freescale MC68HC908AP8 microcontroller. Function: 8-bit MCU with 8 KB [fonte](../../measures.json#F14-001) flash and 20 MHz [fonte](../../measures.json#MC68HC908AP64-019) clock (slide; datasheet, p. 86); monitors battery voltage on both rails, drives the alphanumeric display and the three-button keypad (function stated in fascicolo 14, p. 12, level L1). Datasheet: public, NXP MC68HC908AP family Rev. 4 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC68HC908AP64.pdf; official product page http://web.archive.org/web/20260717110705/https://www.nxp.com/products/HC08AP (archived), HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20240915180858/https://www.nxp.com/docs/en/data-sheet/MC68HC908AP64.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: 5 V [fonte](../../measures.json#MC68HC908AP64-001) I/O, on-chip regulator with 100 nF [fonte](../../measures.json#MC68HC908AP64-003) bypass. Status: legacy 8-bit MCU. Functional substitute criterion: as for the Arms controller.
- Xiamen Ocular GDM1602H 16x2 character LCD module. Function: alphanumeric display on the robot body (fascicolo 14, p. 12, level L1; part number from level L2). Public datasheet found: Xiamen Ocular GDM1602H, 16x2 character LCD module, 1 page (mirror: http://www.xmocular.com/Upload/CMpdf/GDM1602H-01010919900.pdf; manufacturer index http://www.xmocular.com/datasheet.aspx?page=5, HTTP 200 on 2026-12-07). Status: unknown; treat as a generic 16x2 module. Functional substitute criterion: 16x2 character LCD with an HD44780-compatible interface and matching pinout and supply voltage; verify before replacement.

## Imported values (datasheet sources)

- MC68HC908AP8 (scheda MC68HC908AP64, p. 297): 5 V [fonte](../../measures.json#MC68HC908AP64-001) I/O; on-chip regulator 2.5 V [fonte](../../measures.json#MC68HC908AP64-002) (p. 27); 100 nF [fonte](../../measures.json#MC68HC908AP64-003) bypass.
- MC68HC908AP64 datasheet (Rev. 3): operating voltage 2.7 to 5.5 V [fonte](../../measures.json#MC68HC908AP64-005); run current 10 mA [fonte](../../measures.json#MC68HC908AP64-006) typical and 20 mA [fonte](../../measures.json#MC68HC908AP64-007) max at 8 MHz [fonte](../../measures.json#MC68HC908AP64-011); wait current 2.5 mA [fonte](../../measures.json#MC68HC908AP64-008) typical and 10 mA [fonte](../../measures.json#MC68HC908AP64-006) max; operating temperature -40 to +85 C [fonte](../../measures.json#LMX9830-005); 42-pin SDIP package.
- GDM1602H (scheda GDM1602H, p. 1): supply 4.7-5.5 V [fonte](../../measures.json#GDM1602H-001) (5 V [fonte](../../measures.json#MC68HC908AP64-001) version) or 2.7-5.3 V [fonte](../../measures.json#GDM1602H-006) (3.3 V [fonte](../../measures.json#LMX9830-002) version); supply current 1.5-4 mA [fonte](../../measures.json#GDM1602H-002); module 65.5 x 36.7 mm [fonte](../../measures.json#GDM1602H-003); viewing area 54.0 x 14.4 mm [fonte](../../measures.json#GDM1602H-004); character 2.55 x 4.99 mm [fonte](../../measures.json#GDM1602H-005).

## Imported values (noritan.org technical review, level L3)

Source: https://room.noritan.org/myrobot/028-technical.html (noritan.org, copyright 2007, [38]). Reverse-engineering analysis of the motherboard. Level L3 (community observation, not a manual scan).

- Microcontroller: Freescale MC68HC908AP8 (confirmed by noritan.org [38]).
- Op-amp: National LMV358 (dual op-amp, 2.7-5.5 V [fonte](../../measures.json#MC68HC908AP64-005) supply range) [38].
- DC/DC converter: National LM2734Y (6-pin TSOT, marking "SFEB") [38].
- Diode: Vishay SS1P3L (Schottky barrier) [38].
- Power supply: 4.5 V [fonte](../../measures.json#F23-002) and 7.5 V [fonte](../../measures.json#F23-003) from the battery box. DC/DC converter produces 3.05 V senza fonte VDD. LM2734Y max duty 90%, ON resistance 600 mohm. Minimum V4P5 ~4.0 V [38].
- Voltage detection: LMV358 as voltage follower. V4P5 halved to ADC input. VPWR x0.22 to ADC input. Max V4P5 = 4.10 V, max VPWR = 9.3 V [fonte](../../measures.json#F06-004) senza fonte [38].
- LM358 vs LMV358: LM358 range 3-32 V senza fonte, LMV358 range 2.7-5.5 V [fonte](../../measures.json#MC68HC908AP64-005). The motherboard uses LMV358 (low-voltage version) [38].
- Connectors: J2 (base power + I2C), J3 (arm power + I2C), J4 (monitor, not populated, for MCU programming), J5 (voice, SCI + hardware interrupt, open-drain Tx with pull-up), J6 (LCD, GDM1602H, 3.05 V senza fonte senza fonte, no backlight), J7 (Bluetooth, SCI + hardware interrupt, pull-ups on SCTxD/SCRxD), J8 (keyboard, external pull-ups needed), J9/J10 (head, I2C, 4.7 kohm pull-up), J11 (brain, I2C, SPI, SCI, hardware interrupt) [38].
- LCD: GDM1602H, no backlight. Contrast: V0 = VDD - 4.6 V senza fonte (standard formula) but actual measured 0.058 V senza fonte (3.0 V difference) [38].
- The LCD is powered at 3.05 V from the DC/DC converter output [38].
- Crystal: 32.768 kHz [fonte](../../measures.json#MC68HC908AP64-014) with PLL to 32 MHz senza fonte (same as head controller) [38].

## Mounting location

- Not stated in the fascicoli. The module is described as the central power and monitoring board, but its physical mounting position is not given [23].

## Connections, power and signals

- Connected to all other modules over the I2C bus (RoboTech slides [2][3], slide 16, held file robotech-2008.pdf).
- Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].

## Fascicoli in which it appears

09, 14, 17, 20, 24, 25, 26, 27, 33, 34, 42, 45, 50, 52, 53, 54, 60, 66, 67, 68, 72 (source [23]).
