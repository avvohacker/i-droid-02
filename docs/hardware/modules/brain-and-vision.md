---
layout: default
title: Brain & Vision
---

# Brain & Vision

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Described as the most "powerful" module in the robot [23] (fascicolo 14).
- Manages the behaviour of I-Droid and its "emotional system", through a software neural network that evolves over time based on the sensory inputs received; changes in the neural network change the robot's mood and therefore its behaviour [23] (fascicolo 14).
- Directly connected to the CMOS camera, from which it receives and processes images "seen" by the robot, and can recognise the presence and movement of faces, hands or other coloured objects [23] (fascicolo 14).
- Necessary for advanced programming of the robot [23] (fascicolo 14).

## Electronics

- Microprocessor: Freescale DragonBall i.MXL at 150 MHz, with 16 MB Flash and 16 MB RAM [23] (fascicolo 14).
- Operating system: embedded Linux, in particular Linux kernel 2.4 with specific extensions and some ad-hoc modifications [23] (fascicolo 14).
- Camera: CMOS (the fascicolo does not state the part number; the Sino-Pro SP2030x part number comes from level L2 [2][3]).

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- Freescale MC9328MXL (i.MXL) applications processor. Function: main processor of the Brain & Vision module (slide: "Freescale MC9328MXL 150 MHz, 16 MB Flash, 16 MB SDRAM"; fascicolo 14 describes the module's behaviour but not the part number). Datasheet: public, NXP/Freescale MC9328MXL data sheet Rev. 8 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC9328MXL.pdf; official product page link retired, source not reachable at 2026-12-08, HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20250210100659/https://www.nxp.com/docs/en/data-sheet/MC9328MXL.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: ARM920T core up to 200 MHz, core voltage 1.7-1.98 V, I/O voltage 1.7-3.3 V, 225/256 MAPBGA. Status: obsolete. No direct replacement stated in the slides; functional substitute criterion is an ARM-class applications processor with SDRAM and flash, an LCD controller and a camera interface, plus a Linux 2.4 board support package.
- CMOS image sensor: the slides name two designations, Sino-Pro SP2030x (2008 lecture) and Pixel Plus P02030NC (2009 lecture). Function: camera for the Brain & Vision module; function not stated in the slides beyond "CMOS camera". Public brief datasheet found for the Pixel Plus P02030NC designation: Pixelplus PO2030N, 1/4.5 inch VGA single-chip CMOS image sensor, 640x480, 9-page brief (mirror: https://win.adrirobot.it/id_01/moduli/camera_cmos/PO2030_B.pdf; original Pixelplus product pages not located). For the Sino-Pro SP2030x designation no public datasheet was found in this search. Status: unknown; treat as obsolete VGA CMOS sensor. Functional substitute criterion: VGA CMOS sensor with parallel digital output compatible with the i.MXL video port and 2.5-3.3 V I/O; verify pinout and clock before use.

## Imported values (fascicolo sources)

These values are stated in the fascicoli and are not present in the RoboTech slides (level L2). Each is cited to its fascicolo and page; values that come from a single fascicolo are marked as single source.

- Camera (fascicolo 46, p. 14, single source): 640x480 pixels, 307200 total pixels, 5.2 micrometres per pixel, 30 fps maximum, 26.7 fps used by I-Droid01, 27 MHz maximum processing, 24 MHz used by I-Droid01, 9-bit ADC, 5:6:5 RGB output.
- Processor and memory (fascicolo 47, pp. 14-15, single source): 32-bit processor, 150 MHz clock, 16 MB RAM (maximum 133 MHz), 16 MB Flash (20 years data retention, 100 ns access time, 240 us write time per 16 bits), USB transceiver at 12 Mb/s.
- Neural network (fascicolo 70, p. 14, single source): 20x20 self-organising map (20 neurons per side), 28 emotional stimuli, 8 emotional states.

## Imported values (datasheet sources)

- MC9328MXL (scheda MC9328MXL, p. 1): ARM920T core up to 200 MHz; core voltage 1.7-1.98 V; I/O voltage 1.7-3.3 V; 225/256 MAPBGA package.
- Conflict note (explained): the fascicolo states 150 MHz for the i.MXL (fascicolo 14, p. 13) while the datasheet lists a maximum core clock of 200 MHz (scheda MC9328MXL, p. 1); the two figures are the operating clock used on the robot and the device maximum, not the same quantity.
- PO2030N (scheda PO2030N, p. 2): 1/4.5 inch, 640 x 480 pixels; core 2.5 V; I/O 2.5-2.8 V (max 3.1 V); 27 MHz master clock; 30 fps; 32 mA active, 30 uW standby; operating -30 to 40 C; image area 3.37 x 2.54 mm; pixel 5.2 um.

## Mounting location

- Not stated in the fascicoli [23].

## Connections, power and signals

- Directly connected to the CMOS camera [23] (fascicolo 14).
- Other connections, power supply voltage and signal levels: not stated in the fascicoli [23].

## Fascicoli in which it appears

09, 14, 17, 25, 26, 33, 42, 43, 44, 45, 46, 47, 50, 51, 52, 53, 54, 55, 57, 66, 67, 68, 70 (source [23]).
