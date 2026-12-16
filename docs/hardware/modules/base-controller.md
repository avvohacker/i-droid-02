---
layout: default
title: Base Controller
---

# Base Controller


Measures on this page: 17 with source (fonte), 5 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Manages the two wheel motors and their optical encoders [23] (fascicolo 14, p. 13).
- Manages the motor that allows the robot to "stand up and sit down" [23] (fascicolo 14, p. 13).
- Directly supervises the five ultrasonic sensors (two transmitters and three receivers) that let I-Droid01 "see" obstacles around it; the information from the sensors is made available on the communication bus [23] (fascicolo 14, p. 13).

## Electronics

- Microcontroller: 8-bit, 16 KB [fonte](../../measures.json#F14-009) Flash, 1 KB [fonte](../../measures.json#F14-002) RAM [23] (fascicolo 14, p. 13).

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- Freescale MC9S08GT16 microcontroller. Function: 8-bit MCU with 16 KB [fonte](../../measures.json#F14-009) flash and 40 MHz [fonte](../../measures.json#MC9S08GB60-003) clock (slide); manages the two wheel motors and their optical encoders, the sit/stand motor, and the five ultrasonic sensors (function stated in fascicolo 14, p. 13, level L1). Datasheet: public, NXP MC9S08GB/GT Rev. 2.3 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC9S08GB60.pdf; official product page link retired, source not reachable at 2026-12-08, HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20260905083136/https://www.nxp.com/docs/en/data-sheet/MC9S08GB60.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: HCS08 core, 1.8-3.6 V [fonte](../../measures.json#MC9S08GB60-001) I/O (per datasheet VDD range), -40 to +85 C [fonte](../../measures.json#LMX9830-005). Status: legacy HCS08. Functional substitute criterion: 8-bit (or better) MCU with at least 16 KB [fonte](../../measures.json#F14-009) flash, timers and an ADC; verify 1.8-3.6 V [fonte](../../measures.json#MC9S08GB60-001) I/O and clock.
- ChinaSound CUR10G1A-40 (receiver) and CUT10G1A-40 (transmitter) ultrasonic sensors. Function: five 40 kHz senza fonte ultrasonic sensors, two transmitters and three receivers, for obstacle detection (fascicolo 14, p. 13, level L1; part numbers from level L2). No public datasheet found in this search. Status: unknown; treat as obsolete. Restoration data from the slides: 9.9 x 6.0 mm, 260-1000 mm [fonte](../../measures.json#ROBOTECH-2008-002) range, 55 degree beam, 40 kHz senza fonte. Functional substitute criterion: 40 kHz senza fonte ultrasonic transducer pair with a matching range and beam, compatible with the 40 kHz senza fonte drive circuit; verify acoustic and electrical compatibility.

## Imported values (datasheet sources)

- MC9S08GT16 (scheda MC9S08GB60, p. 1): I/O supply 1.8-3.6 V [fonte](../../measures.json#MC9S08GB60-001); operating -40 to 85 C [fonte](../../measures.json#MC9S08GB60-002); HCS08 core up to 40 MHz [fonte](../../measures.json#MC9S08GB60-003).

## Electrical characteristics for a substitute (datasheet, level L2)

MC9S08GT16 (scheda MC9S08GB60): [fonte]

| Parameter | Value | Register entry | Page in held document |
|---|---|---|---|
| I/O supply voltage (VDD range) | 1.8-3.6 V | MC9S08GB60-001 | p. 261  [fonte] |
| Operating temperature range | -40 to +85 C | MC9S08GB60-002 | p. 260  [fonte] |
| HCS08 core clock (max) | 40 MHz | MC9S08GB60-003 | p. 272  [fonte] |

The five ultrasonic sensors (ChinaSound CUR10G1A-40 / CUT10G1A-40) have no public datasheet in this repository; their 40 kHz senza fonte drive frequency, 9.9 x 6.0 mm size, 260-1000 mm [fonte](../../measures.json#ROBOTECH-2008-002) range, and 55 degree beam are slide values without a register entry, so no substitute table is given here.

See [Components without a held document](../../components-without-held-document.html).

## Mounting location

- Not stated in the fascicoli [23].

## Connections, power and signals

- Connected to the wheel motors and their optical encoders, the sit/stand motor, and the 3 ultrasonic sensors (2 transmitters [fonte](../../measures.json#F14-015) and 3 receivers [fonte](../../measures.json#F11-003); five is our count of transmitters plus receivers) (RoboTech slides [2][3], slide 16, held file robotech-2008.pdf).
- Information from the sensors is made available on the I2C bus (RoboTech slides [2][3], slide 16, held file robotech-2008.pdf).
- Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].

## Fascicoli in which it appears

09, 14 (source [23]).

See also: [part-numbers.md](../../reports/part-numbers.html) for the identification report.
