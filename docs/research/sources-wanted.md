---
layout: default
title: Sources wanted
---

# Sources wanted

Measures on this page: 5 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page lists what is still missing to complete the hardware picture. It records gaps only; no non-official mirror links are included here. Entries that have no official, freely available source remain listed with the exact reason.

## Missing fascicoli

- Fascicolo 15: subject and attached parts known (Sound Follower module assembly). **Hosted at win.adrirobot.it**: PDF at https://win.adrirobot.it/id_01/istruzioni/Fascicolo_15-pagine_05-16.pdf (12 pages = magazine pages 5–16, text layer extractable). Italian assembly instructions, references fascicoli 6 and 10, component lists. No numeric measurements with units (cm, mm, m, kg, g, fori, viti) found. **Closed: fascicolo presente, testo letto, senza misure numeriche.**

- Fascicolo 28: subject known (Motherboard installation), attached parts now known. **Hosted at win.adrirobot.it**: PDF at https://win.adrirobot.it/id_01/istruzioni/Fascicolo_28-pagine_05-16%20.pdf (12 pages = magazine pages 5–16, text layer extractable). "MOTHERBOARD-VOICE, 12"; "MONTAGGIO DELLA MOTHERBOARD"; references fascicoli 25/24/26/27. **Exists and accessible: full scanned copy hosted.**

- Fascicolo 29: subject now known to be "I PRIMI ELEMENTI DEL BACINO" (pelvis/hip gearbox components). **Partially hosted at win.adrirobot.it**: only magazine pages 14–16 available as https://win.adrirobot.it/id_01/istruzioni/Fascicolo_29-pagine_14-16%20.pdf (3 pages, text extractable). The cover JPG is at https://win.adrirobot.it/id_01/fascicoli/fascicolo-29_g.jpg listing "29 … 1. Ruota con numero 1 … 7. Ruota con numero 7 | 08/03/2006". No full 12-page scan found. Subject: five gear wheels, two shafts (one with worm gear, one with pulley), elements numbered 1–7 (6 attached to a future fascicolo). **Closed with caveat: partial content found, not full scan.**

## Datasheets cited but not owned

- CMOS camera: designation unresolved (Sino-Pro SP2030x vs Pixel Plus P02030NC). Official source: manufacturer datasheet. Pixelplus Co., Ltd. does not host the PO2030N datasheet on its current site and the part is obsolete; the Sino-Pro designation has no located datasheet. Blocked: no official source (a non-official mirror exists and is not used).
- Microphones, motors, gearboxes, encoders, ultrasonic transducers/receivers, temperature and light sensors: no part numbers are given in the fascicoli. Official source: the fascicoli themselves or the manufacturer; none located. Blocked: no part number, therefore no official datasheet can be identified.

## Components known only from photos or description

- Ultrasonic obstacle-detection board (two transmitters, three receivers) and its sensor layout: known from fascicolo photos and text; no part numbers or electrical data. Blocked: no official source.
- Light sensors with 10 kohm resistors and the temperature sensor: known from fascicolo photos; sensor part numbers not stated. Blocked: no official source.
- Hand-tool connectors (tray, torch): described as cross-shaped / USB-like; no dimensional or electrical specification. Blocked: no official source.

## Values measured on one specimen only

- Motor voltages/currents, gear ratios, wheel and shaft dimensions, power consumption and autonomy: these would need measurement on a physical robot. Official source: the owner's assembled robot; no second specimen available for comparison. Blocked: not a published source; measurement still required.

## Sources behind registration or paywall

- RoboTech lecture slides and the third CD-ROM (C-like/Java examples, Visual C-like Editor): referenced by the fascicoli. The official RoboTech site carries only a promotional presentation; the technical slides and CD-ROM content are not publicly available. Blocked: original media only.
- IEEE paper on the RoboTech I-Droid 01 kit (award announcement): behind an IEEE paywall; no official free copy located. Blocked: paywalled.

## Measures to reconcile to a page

- Fascicolo 1, page 12: `40` `cm` (key: fascicolo 1, page 12, value 40, unit cm). Reference located in fascicolo 1, page 12 (robot height); 2026-12-07.
- Fascicolo 11, page 14: `5` `fori` (key: fascicolo 11, page 14, value 5, unit fori). Reference located in fascicolo 11, page 14 (ultrasonic sensor housing); 2026-12-07.
- Fascicolo 13, page 10: `12` `viti` (key: fascicolo 13, page 10, value 12, unit viti). Reference located in fascicolo 13, page 10 (fasteners supplied with the fascicolo); 2026-12-07.
- Fascicolo 18, page 14: `5` `elementi con ruote dentate` (key: fascicolo 18, page 14, value 5, unit elementi con ruote dentate). Reference located in fascicolo 18, page 14 (geared wheels, to be recovered from fascicolo 17); 2026-12-07.

- Fascicolo 1, page 12: `1 x 0,5` `m` (key: fascicolo 1, page 12, value 1 x 0,5, unit m). Page 12 of fascicolo 1 is not cited in any hardware card; no reference to add.

## Primary sources search (power and communication, 2026-12-07)

### Power

- Searched for datasheets of the AA cells and of the charging circuit: the fascicoli name only generic AA cells and a "circuito di alimentazione e connettori caricabatteria" (fascicolo 13, p. 10) with no part number, so no component document exists to retrieve. Searched for a wireless-charging module for the i-Droid 01: no such module is mentioned in any fascicolo we read (0 of 72). Conclusion: no primary source available for power; the AA cell is treated as a commodity part and the charging circuit as undocumented.

### Communication

- LMX9830 Bluetooth serial-port module datasheet: found and saved as `sources/lmx9830.pdf` (source 25 in docs/sources.md), Rev. B, 55 pages.
- Searched for the robot-to-transmitter communication protocol document: no such document is referenced in any fascicolo we read; the Bluetooth link is described only at the level of the Bluetooth 1.2 core specification (fascicolo 14). Conclusion: no protocol document available.
- Searched for certification (Bluetooth qualification) data sheets: the LMX9830 is pre-qualified as a Bluetooth integrated component (datasheet, p. 1); no separate certification record with technical data was found.

## Component sigle extracted (2026-12-07)

Extracted 21 component sigles of at least five characters from the fascicoli and hardware cards: ARM920T, CUR10G1A-40, CUT10G1A-40, GDM1602H, HD44780-compatible, LMX9830, LMX9830A, MC68HC908AP, MC68HC908AP64, MC68HC908AP8, MC9328MXL, MC9S08GB, MC9S08GB60, MC9S08GT16, P02030NC, PO2030N, SP2030x, RSC-4128, TSAL6400, TSAL7600, TSOP32238.

Sigles status after the 2026-12-08 datasheet pass is in the table below.

## Component sigle datasheet status (2026-12-08)

| Sigle | Area | Fascicolo / page | Status |
|---|---|---|---|
| ARM920T | Brain & Vision (core of MC9328MXL) | fascicolo 14 (pp. 12-16 hosted); part number from RoboTech slides [2][3] | datasheet saved (source 27, mirror radioaktiv.ru, 350 pp.) |
| CUR10G1A-40 | Base controller (ultrasonic receiver) | fascicolo 14 (pp. 12-16 hosted); part number from RoboTech slides [2][3] | not found (no public datasheet; only the designation appears in the fascicoli) |
| CUT10G1A-40 | Base controller (ultrasonic transmitter) | fascicolo 14 (pp. 12-16 hosted); part number from RoboTech slides [2][3] | not found (no public datasheet; only the designation appears in the fascicoli) |
| GDM1602H | Motherboard (16x2 LCD) | fascicolo 14, p. 14 (display); part number from RoboTech slides [2][3] | datasheet saved (source 28, manufacturer PDF, 1 p.) |
| HD44780-compatible | Motherboard (LCD interface class) | functional substitute criterion in docs/hardware/modules/motherboard.md | not found (interface class, no single part number cited) |
| LMX9830 | Bluetooth module | fascicolo 14 (pp. 12-16 hosted); part number from RoboTech slides [2][3] | datasheet saved (source 25, mirror radioaktiv.ru, 55 pp.) |
| LMX9830A | Bluetooth module (variant named in the slides) | fascicolo 14 (pp. 12-16 hosted); part number from RoboTech slides [2][3] | datasheet saved (source 25; no separate LMX9830A datasheet found, LMX9830 Rev. C is the closest public document and does not list the A suffix) |
| MC68HC908AP | Arms / Head / Motherboard / Bluetooth MCUs | fascicolo 14 (pp. 12-16 hosted); part number from RoboTech slides [2][3] | datasheet saved (source 26, MC68HC908AP family, 322 pp.) |
| MC68HC908AP64 | Arms / Head / Motherboard / Bluetooth MCUs | fascicolo 14, p. 12 (motherboard); datasheet p. 86 for the 20 MHz clock | datasheet saved (source 26, 322 pp.) |
| MC68HC908AP8 | Arms / Head / Motherboard / Bluetooth MCUs | fascicolo 14 (pp. 12-16 hosted); part number from RoboTech slides [2][3] | datasheet saved (source 26, MC68HC908AP family, 322 pp.) |
| MC9328MXL | Brain & Vision (i.MXL) | fascicolo 14, pp. 12-16 (module behaviour); part number from RoboTech slides [2][3] | datasheet saved (source 29, mirror win.adrirobot.it, 86 pp.) |
| MC9S08GB | Base controller MCU family | fascicolo 14, pp. 12-16 (module behaviour); part number from RoboTech slides [2][3] | datasheet saved (source 30, MC9S08GB/GT family, 290 pp.) |
| MC9S08GB60 | Base controller MCU | fascicolo 14, pp. 12-16 (module behaviour); part number from RoboTech slides [2][3] | datasheet saved (source 30, MC9S08GB/GT family, 290 pp.) |
| MC9S08GT16 | Base controller MCU | fascicolo 14, p. 16 (base controller); part number from RoboTech slides [2][3] | datasheet saved (source 30, MC9S08GB/GT family, 290 pp.) |
| P02030NC | Brain & Vision (CMOS camera) | fascicolo 53 (CMOS camera, prose); designation from RoboTech slides [2][3] | datasheet saved (source 31, Pixelplus PO2030N brief, 9 pp., mirror win.adrirobot.it) |
| PO2030N | Brain & Vision (CMOS camera) | fascicolo 53 (CMOS camera, prose); designation from RoboTech slides [2][3] | datasheet saved (source 31, Pixelplus PO2030N brief, 9 pp., mirror win.adrirobot.it) |
| SP2030x | Brain & Vision (CMOS camera) | fascicolo 53 (CMOS camera, prose); designation from RoboTech slides [2][3] | not found (no public datasheet for the Sino-Pro designation) |
| RSC-4128 | Voice (speech recognition) | fascicolo 14, p. 13 (voice); part number from RoboTech slides [2][3] | datasheet saved (source 32, third-party mirror maxim4u.com, 49 pp.; manufacturer page not located) |
| TSAL6400 | Head controller (IR emitter substitute) | not stated in the fascicoli; listed among sensors in RoboTech slides [2][3] | datasheet saved (source 33, Vishay, 5 pp.) |
| TSAL7600 | Head controller (IR emitter) | not stated in the fascicoli; listed among sensors in RoboTech slides [2][3] | datasheet saved (source 34, Vishay, 5 pp., mirror Digi-Key) |
| TSOP32238 | Head controller (IR receiver) | not stated in the fascicoli; listed among sensors in RoboTech slides [2][3] | datasheet saved (source 35, Vishay, 8 pp.) |

Cross-source conflicts between fascicolo and datasheet measures: see measure-conflicts.md
