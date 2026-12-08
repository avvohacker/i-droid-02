---
layout: default
title: Base Controller
---

# Base Controller

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Manages the two wheel motors and their optical encoders [23] (fascicolo 14).
- Manages the motor that allows the robot to "stand up and sit down" [23] (fascicolo 14).
- Directly supervises the five ultrasonic sensors (two transmitters and three receivers) that let I-Droid01 "see" obstacles around it; the information from the sensors is made available on the communication bus [23] (fascicolo 14).

## Electronics

- Microcontroller: 8-bit, 16 KB Flash, 1 KB RAM [23] (fascicolo 14).

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- Freescale MC9S08GT16 microcontroller. Function: 8-bit MCU with 16 KB flash and 40 MHz clock (slide); manages the two wheel motors and their optical encoders, the sit/stand motor, and the five ultrasonic sensors (function stated in fascicolo 14, level L1). Datasheet: public, NXP MC9S08GB/GT Rev. 2.3 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC9S08GB60.pdf; official product page link retired, source not reachable at 2026-12-08, HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20260905083136/https://www.nxp.com/docs/en/data-sheet/MC9S08GB60.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: HCS08 core, 1.8-3.6 V I/O (per datasheet VDD range), -40 to +85 C. Status: legacy HCS08. Functional substitute criterion: 8-bit (or better) MCU with at least 16 KB flash, timers and an ADC; verify 5 V I/O and clock.
- ChinaSound CUR10G1A-40 (receiver) and CUT10G1A-40 (transmitter) ultrasonic sensors. Function: five 40 kHz ultrasonic sensors, two transmitters and three receivers, for obstacle detection (fascicolo 14, level L1; part numbers from level L2). No public datasheet found in this search. Status: unknown; treat as obsolete. Restoration data from the slides: 9.9 x 6.0 mm, 260-1000 mm range, 55 degree beam, 40 kHz. Functional substitute criterion: 40 kHz ultrasonic transducer pair with a matching range and beam, compatible with the 40 kHz drive circuit; verify acoustic and electrical compatibility.

## Imported values (datasheet sources)

- MC9S08GT16 (scheda MC9S08GB60, p. 1): I/O supply 1.8-3.6 V; operating -40 to 85 C; HCS08 core up to 40 MHz.

## Mounting location

- Not stated in the fascicoli [23].

## Connections, power and signals

- Connected to the wheel motors and their optical encoders, the sit/stand motor, and the five ultrasonic sensors [23] (fascicolo 14).
- Information from the sensors is made available on the communication bus [23] (fascicolo 14).
- Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].

## Fascicoli in which it appears

09, 14 (source [23]).
