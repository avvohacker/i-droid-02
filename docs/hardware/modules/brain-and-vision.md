---
layout: default
title: Brain & Vision
---

# Brain & Vision


Measures on this page: 42 with source (fonte), 1 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Described as the most "powerful" module in the robot [23] (fascicolo 14, p. 13).
- Manages the behaviour of I-Droid and its "emotional system", through a software neural network that evolves over time based on the sensory inputs received; changes in the neural network change the robot's mood and therefore its behaviour [23] (fascicolo 14, p. 13).

## Electronics

- Microprocessor: Freescale DragonBall i.MXL at 150 MHz [fonte](../../measures.json#F14-006), with 16 MB [fonte](../../measures.json#F14-007) Flash and 16 MB [fonte](../../measures.json#F14-007) RAM [23] (fascicolo 14, p. 13).
- Camera: CMOS (the fascicolo does not state the part number; the Sino-Pro SP2030x part number comes from level L2 [2][3]). Status: the number appears in no document we hold and that its origin is under review.

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- Freescale MC9328MXL (i.MXL) applications processor. Function: main processor of the Brain & Vision module (slide: "Freescale MC9328MXL 150 MHz [fonte](../../measures.json#F14-006), 16 MB [fonte](../../measures.json#F14-007) Flash, 16 MB [fonte](../../measures.json#F14-007) SDRAM"; fascicolo 14 (p. 13) describes the module's behaviour but not the part number). Datasheet: public, NXP/Freescale MC9328MXL data sheet Rev. 8 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC9328MXL.pdf; official product page link retired, source not reachable at 2026-12-08, HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20250210100659/https://www.nxp.com/docs/en/data-sheet/MC9328MXL.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: ARM920T core up to 200 MHz [fonte](../../measures.json#MC9328MXL-001), core voltage 1.7-1.9 V [fonte](../../measures.json#MC9328MXL-002), I/O voltage 1.7-3.3 V [fonte](../../measures.json#MC9328MXL-003), 225/256 MAPBGA. Status: obsolete. No direct replacement stated in the slides; functional substitute criterion is an ARM-class applications processor with SDRAM and flash, an LCD controller and a camera interface, plus a Linux 2.4 board support package.
- CMOS image sensor: the slides name two designations, Sino-Pro SP2030x (2008 lecture) and Pixel Plus P02030NC (2009 lecture). Function: camera for the Brain & Vision module; function not stated in the slides beyond "CMOS camera". Public brief datasheet found for the Pixel Plus P02030NC designation: Pixelplus PO2030N, 1/4.5 inch [fonte](../../measures.json#PO2030N-001) VGA single-chip CMOS image sensor, 640x480, 9-page brief (mirror: https://win.adrirobot.it/id_01/moduli/camera_cmos/PO2030_B.pdf; original Pixelplus product pages not located). For the Sino-Pro SP2030x designation no public datasheet was found in this search. Status: unknown; treat as obsolete VGA CMOS sensor. Functional substitute criterion: VGA CMOS sensor with parallel digital output compatible with the i.MXL video port and 2.5-3.3 V senza fonte I/O; verify pinout and clock before use.

## Imported values (fascicolo sources)

These values are stated in the fascicoli and are not present in the RoboTech slides (level L2). Each is cited to its fascicolo and page; values that come from a single fascicolo are marked as single source.

- Camera (fascicolo 46, p. 14, single source): 640x480 pixels, 307200 total pixels, 5.2 micrometres [fonte](../../measures.json#PO2030N-011) per pixel, 30 fps [fonte](../../measures.json#F46-004) maximum, 26.7 fps [fonte](../../measures.json#F46-006) used by I-Droid01, 27 MHz [fonte](../../measures.json#F46-005) maximum processing, 24 MHz [fonte](../../measures.json#F46-007) used by I-Droid01, 9-bit ADC, 5:6:5 RGB [fonte](../../measures.json#F46-009) output.
- Processor and memory (fascicolo 47, pp. 14-15, single source): 32-bit processor, 150 MHz [fonte](../../measures.json#F14-006) clock, 16 MB [fonte](../../measures.json#F14-007) RAM (maximum 133 MHz [fonte](../../measures.json#F47-004)), 16 MB [fonte](../../measures.json#F14-007) Flash (20 years data retention, 100 ns [fonte](../../measures.json#F47-007) access time, 240 us [fonte](../../measures.json#F47-008) write time per 16 bits [fonte](../../measures.json#F47-012)), USB transceiver at 12 Mb/s [fonte](../../measures.json#F47-009).
- Neural network (fascicolo 70, p. 14, single source): 20x20 self-organising map (20 neurons per side), 28 emotional stimuli, 8 emotional states.

## Imported values (datasheet sources)

- MC9328MXL (scheda MC9328MXL, p. 3): ARM920T core up to 200 MHz [fonte](../../measures.json#MC9328MXL-001); core voltage 1.7-1.9 V [fonte](../../measures.json#MC9328MXL-002); I/O voltage 1.7-3.3 V [fonte](../../measures.json#MC9328MXL-003); 225/256 MAPBGA [fonte](../../measures.json#MC9328MXL-004) package.
- Conflict note (explained): the fascicolo states 150 MHz [fonte](../../measures.json#F14-006) for the i.MXL (fascicolo 14, p. 13) while the datasheet lists a maximum core clock of 200 MHz [fonte](../../measures.json#MC9328MXL-001) (scheda MC9328MXL, p. 3); the two figures are the operating clock used on the robot and the device maximum, not the same quantity.
- PO2030N (scheda PO2030N, p. 2): 1/4.5 inch [fonte](../../measures.json#PO2030N-001), 640 x 480 pixels [fonte](../../measures.json#PO2030N-002); core 2.5 V [fonte](../../measures.json#PO2030N-003); I/O 2.5-2.8 V [fonte](../../measures.json#PO2030N-004) (max 3.1 V [fonte](../../measures.json#PO2030N-012)); 27 MHz [fonte](../../measures.json#PO2030N-005) master clock; 30 fps [fonte](../../measures.json#PO2030N-006); 32 mA [fonte](../../measures.json#PO2030N-007) active, 30 uW [fonte](../../measures.json#PO2030N-008) standby; operating -30 to 40 C [fonte](../../measures.json#PO2030N-009); image area 3.37 x 2.54 mm [fonte](../../measures.json#PO2030N-010); pixel 5.2 um [fonte](../../measures.json#PO2030N-011).

## Electrical characteristics for a substitute (datasheet, level L2)

MC9328MXL applications processor (scheda MC9328MXL, p. 3):

| Parameter | Value | Register entry | Page in held document |
|---|---|---|---|
| ARM920T core clock (max) | 200 MHz | MC9328MXL-001 | p. 1  [fonte] |
| Core supply voltage | 1.7-1.9 V | MC9328MXL-002 | p. 3  [fonte] |
| I/O supply voltage | 1.7-3.3 V | MC9328MXL-003 | p. 3  [fonte] |
| Package | 225/256 MAPBGA | MC9328MXL-004 | p. 1  [fonte] |

PO2030N CMOS image sensor (scheda PO2030N, p. 2):

| Parameter | Value | Register entry | Page in held document |
|---|---|---|---|
| Image sensor optical format | 1/4.5 inch | PO2030N-001 | p. 2 | [fonte]
| Active pixel array | 640 x 480 pixels | PO2030N-002 | p. 2  [fonte] |
| Core supply voltage | 2.5 V | PO2030N-003 | p. 2  [fonte] |
| I/O supply voltage | 2.5-2.8 V | PO2030N-004 | p. 2  [fonte] |
| Master clock (max) | 27 MHz | PO2030N-005 | p. 2  [fonte] |
| Frame rate (max) | 30 fps | PO2030N-006 | p. 2  [fonte] |
| Power consumption (active) | 32 mA | PO2030N-007 | p. 2  [fonte] |
| Power consumption (standby) | 30 uW | PO2030N-008 | p. 2  [fonte] |
| Operating temperature range | -30 to 40 C | PO2030N-009 | p. 2  [fonte] |
| Image area | 3.37 x 2.54 mm | PO2030N-010 | p. 2  [fonte] |
| Pixel size | 5.2 um | PO2030N-011 | p. 2  [fonte] |
| I/O supply voltage (max) | 3.1 V | PO2030N-012 | p. 2  [fonte] |

The Sino-Pro SP2030x designation has no public datasheet in this repository; no substitute table is given for it.

See [Components without a held document](../../components-without-held-document.html).

## Mounting location

- Not stated in the fascicoli [23].

## Connections, power and signals

- Other connections, power supply voltage and signal levels: not stated in the fascicoli [23].

## Fascicoli in which it appears

09, 14, 17, 25, 26, 33, 42, 43, 44, 45, 46, 47, 50, 51, 52, 53, 54, 55, 57, 66, 67, 68, 70 (source [23]).

See also: [part-numbers.md](../../reports/part-numbers.html) for the identification report.
