---
layout: default
title: Sources wanted
---

# Sources wanted

This page lists what is still missing to complete the hardware picture. It records
gaps only; no non-official mirror links are included here. Entries that have no
official, freely available source remain listed with the exact reason.

## Missing fascicoli

- Fascicolo 15: subject and attached parts unknown.
  Searched: http://win.adrirobot.it/id_01/istruzioni/ (direct PDF probes for
  Fascicolo_15-pagine_*.pdf), http://win.adrirobot.it/id_01/fase_1..9/,
  https://www.adrirobot.it/robot_a-fascicoli/robot-i-droid-01,
  https://paranormalgroup.forumfree.it/?t=59915243, web search for
  "i-Droid 01 fascicolo 15". Found: no trace. no trace.

- Fascicolo 28: subject known (Motherboard installation), attached parts
  unknown.
  Searched: http://win.adrirobot.it/id_01/le_pagine_di_chiccow/Doc/Display.pdf
  (mentions "montaggio fino a Motherboard (fascicolo 28)"),
  direct PDF probes for Fascicolo_28-pagine_*.pdf (all HTTP 404),
  web search for "i-Droid 01 fascicolo 28".
  Found: the fascicolo exists and its subject is stated, but no scanned copy
  is hosted. exists but not accessible.

- Fascicolo 29: subject and attached parts unknown.
  Searched: direct PDF probes for Fascicolo_29-pagine_*.pdf,
  http://win.adrirobot.it/id_01/moduli/arms/scheda_arms.htm,
  http://win.adrirobot.it/id_01/principale/id_01.htm,
  web search for "i-Droid 01 fascicolo 29".
  Found: no trace. no trace.

## Datasheets cited but not owned

- CMOS camera: designation unresolved (Sino-Pro SP2030x vs Pixel Plus
  P02030NC). Official source: manufacturer datasheet. Pixelplus Co., Ltd.
  does not host the PO2030N datasheet on its current site and the part is
  obsolete; the Sino-Pro designation has no located datasheet. Blocked: no
  official source (a non-official mirror exists and is not used).
- Microphones, motors, gearboxes, encoders, ultrasonic transducers/receivers,
  temperature and light sensors: no part numbers are given in the fascicoli.
  Official source: the fascicoli themselves or the manufacturer; none located.
  Blocked: no part number, therefore no official datasheet can be identified.

## Components known only from photos or description

- Ultrasonic obstacle-detection board (two transmitters, three receivers) and its
  sensor layout: known from fascicolo photos and text; no part numbers or
  electrical data. Blocked: no official source.
- Light sensors with 10 kohm resistors and the temperature sensor: known from
  fascicolo photos; sensor part numbers not stated. Blocked: no official source.
- Hand-tool connectors (tray, torch): described as cross-shaped / USB-like; no
  dimensional or electrical specification. Blocked: no official source.

## Values measured on one specimen only

- Motor voltages/currents, gear ratios, wheel and shaft dimensions, power
  consumption and autonomy: these would need measurement on a physical robot.
  Official source: the owner's assembled robot; no second specimen available
  for comparison. Blocked: not a published source; measurement still required.

## Sources behind registration or paywall

- RoboTech lecture slides and the third CD-ROM (C-like/Java examples, Visual
  C-like Editor): referenced by the fascicoli. The official RoboTech site
  carries only a promotional presentation; the technical slides and CD-ROM
  content are not publicly available. Blocked: original media only.
- IEEE paper on the RoboTech I-Droid 01 kit (award announcement): behind an
  IEEE paywall; no official free copy located. Blocked: paywalled.

## Measures to reconcile to a page

- Fascicolo 1, page 12: `40` `cm` (key: fascicolo 1, page 12, value 40, unit cm). Reference located in fascicolo 1, page 12 (robot height); 2026-12-07.
- Fascicolo 11, page 14: `5` `fori` (key: fascicolo 11, page 14, value 5, unit fori). Reference located in fascicolo 11, page 14 (ultrasonic sensor housing); 2026-12-07.
- Fascicolo 13, page 10: `12` `viti` (key: fascicolo 13, page 10, value 12, unit viti). Reference located in fascicolo 13, page 10 (fasteners supplied with the fascicolo); 2026-12-07.
- Fascicolo 18, page 14: `5` `elementi con ruote dentate` (key: fascicolo 18, page 14, value 5, unit elementi con ruote dentate). Reference located in fascicolo 18, page 14 (geared wheels, to be recovered from fascicolo 17); 2026-12-07.

- Fascicolo 1, page 12: `1 x 0,5` `m` (key: fascicolo 1, page 12, value 1 x 0,5, unit m). Page 12 of fascicolo 1 is not cited in any hardware card; no reference to add.


## Primary sources search (power and communication, 2026-12-07)

### Power

- Searched for datasheets of the AA cells and of the charging circuit: the
  fascicoli name only generic AA cells and a "circuito di alimentazione e
  connettori caricabatteria" (fascicolo 13, p. 10) with no part number, so no
  component document exists to retrieve. Searched for a wireless-charging
  module for the i-Droid 01: no such module is mentioned in any fascicolo we
  read (0 of 72). Conclusion: no primary source available for power; the AA
  cell is treated as a commodity part and the charging circuit as undocumented.

### Communication

- LMX9830 Bluetooth serial-port module datasheet: found and saved as
  `sources/lmx9830.pdf` (source 25 in docs/sources.md), Rev. B, 55 pages.
- Searched for the robot-to-transmitter communication protocol document: no
  such document is referenced in any fascicolo we read; the Bluetooth link is
  described only at the level of the Bluetooth 1.2 core specification
  (fascicolo 14). Conclusion: no protocol document available.
- Searched for certification (Bluetooth qualification) data sheets: the
  LMX9830 is pre-qualified as a Bluetooth integrated component (datasheet,
  p. 1); no separate certification record with technical data was found.


## Component sigle extracted (2026-12-07)

Extracted 21 component sigles of at least five characters from the fascicoli
and hardware cards: ARM920T, CUR10G1A-40, CUT10G1A-40, GDM1602H,
HD44780-compatible, LMX9830, LMX9830A, MC68HC908AP, MC68HC908AP64,
MC68HC908AP8, MC9328MXL, MC9S08GB, MC9S08GB60, MC9S08GT16, P02030NC,
PO2030N, SP2030x, RSC-4128, TSAL6400, TSAL7600, TSOP32238.

Sigles that already had a saved datasheet: LMX9830 (source 25).

Sigles with no public document found:
- CUR10G1A-40 / CUT10G1A-40 (ChinaSound ultrasonic pair): no public
  datasheet located; only the component name appears in the fascicoli.
- P02030NC / SP2030x / PO2030N (CMOS image sensor): no public datasheet
  located; only designations appear in the fascicoli.
- RSC-4128 (Sensory voice IC): landing page only; no full datasheet
  located.

The remaining sigles (ARM920T, GDM1602H, LMX9830A, MC68HC908AP*,
MC9328MXL, MC9S08*, TSAL*, TSOP32238) have public datasheets cited in the
hardware cards; one of them (MC68HC908AP64) was saved as source 26.
