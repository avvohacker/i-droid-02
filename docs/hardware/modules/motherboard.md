---
layout: default
title: Motherboard
---

# Motherboard

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Supplies the correct voltage to all other modules; this is the origin of its name [23] (fascicolo 14).
- Monitors the battery voltage of both the motor batteries and the electronics batteries, and makes that information available over the communication bus [23] (fascicolo 14).
- Manages the alphanumeric display and the three-button keypad on the front of the robot's body [23] (fascicolo 14).

## Electronics

- Microcontroller: 8-bit, 8 KB Flash, 1 KB RAM [23] (fascicolo 14).

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- Freescale MC68HC908AP8 microcontroller. Function: 8-bit MCU with 8 KB flash and 20 MHz clock (slide; datasheet, p. 86); monitors battery voltage on both rails, drives the alphanumeric display and the three-button keypad (function stated in fascicolo 14, level L1). Datasheet: public, NXP MC68HC908AP family Rev. 4 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC68HC908AP64.pdf; official product page http://web.archive.org/web/20260717110705/https://www.nxp.com/products/HC08AP (archived), HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20240915180858/https://www.nxp.com/docs/en/data-sheet/MC68HC908AP64.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: 5 V I/O, on-chip regulator with 100 nF bypass. Status: legacy 8-bit MCU. Functional substitute criterion: as for the Arms controller.
- Xiamen Ocular GDM1602H 16x2 character LCD module. Function: alphanumeric display on the robot body (fascicolo 14, level L1; part number from level L2). Public datasheet found: Xiamen Ocular GDM1602H, 16x2 character LCD module, 1 page (mirror: http://www.xmocular.com/Upload/CMpdf/GDM1602H-01010919900.pdf; manufacturer index http://www.xmocular.com/datasheet.aspx?page=5, HTTP 200 on 2026-12-07). Status: unknown; treat as a generic 16x2 module. Functional substitute criterion: 16x2 character LCD with an HD44780-compatible interface and matching pinout and supply voltage; verify before replacement.

## Imported values (datasheet sources)

- MC68HC908AP8 (scheda MC68HC908AP64, p. 297): 5 V I/O; on-chip regulator 2.5 V (p. 27); 100 nF bypass.
- GDM1602H (scheda GDM1602H, p. 1): supply 4.7-5.5 V (5 V version) or 2.7-5.3 V (3.3 V version); supply current 1.5-4 mA; module 65.5 x 36.7 mm; viewing area 54.0 x 14.4 mm; character 2.55 x 4.99 mm.

## Mounting location

- Not stated in the fascicoli. The module is described as the central power and monitoring board, but its physical mounting position is not given [23].

## Connections, power and signals

- Connected to all other modules over the communication bus [23] (fascicolo 14).
- Connected to the battery packs, the display and the keypad [23] (fascicolo 14).
- Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].

## Fascicoli in which it appears

09, 14, 17, 20, 24, 25, 26, 27, 33, 34, 42, 45, 50, 52, 53, 54, 60, 66, 67, 68, 72 (source [23]).
