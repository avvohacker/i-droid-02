---
layout: default
title: Wanted list
---

# Wanted: material we still need

This page lists what is missing from the hosted collection and from the documentation, and what would be needed to close each gap. Source levels follow [methodology.md](../methodology.html).

## Missing fascicoli (level L1)

- Fascicolo 15 - not hosted; HTTP 404 under every filename pattern tried.
- Fascicolo 28 - not hosted; HTTP 404 under every filename pattern tried.
- Fascicolo 29 - not hosted; HTTP 404 under every filename pattern tried.

Their subjects, attached parts and component lists are unknown. A monthly workflow (`.github/workflows/check-dead-fascicoli.yml`) re-tries the known URLs and opens an issue if any returns HTTP 200.

## Missing part numbers (level L1 / L3)

The fascicoli do not state any manufacturer part number for:

- Motors (neck, arm, wheel, pelvis, head pan/tilt).
- Encoders and their disks.
- Gears and gearboxes.
- Sensors (touch, temperature, ultrasonic, light).
- Microphones and speaker.

Level L3 datasheets for these parts are not yet in the repository. Until they are found, the bill of materials records "not stated in the fascicoli".

## Missing RoboTech technical sheets (level L2 / L3)

- Full electrical ratings for the motors and sensors (voltage, current, torque, speed). RoboTech's lecture slides [2][3] give only a partial picture; see [hardware.md](hardware.html).
- Schematics for the Motherboard, Base, Brain & Vision, Arms, Voice and Bluetooth boards beyond the module descriptions in the fascicoli.
- The original De Agostini build manual, if it contains part numbers or tolerances not present in the fascicoli.

## Search log (2026-12-06)

### Missing fascicoli 15, 28, 29
- win.adrirobot.it fascicoli collection: re-checked the known URL pattern; issues 15, 28 and 29 still return HTTP 404. Result: not found.
- Internet Archive: search for "i-Droid 01 fascicolo" returned no item containing scans of these issues. Result: not found.
- Collector forums and second-hand listings (eBay, Subito and similar): no listing offering single copies of issues 15, 28 or 29 was found. Result: not found.
- Instructables project "I-Droid 01 Is Not Dead Yet" (2022) documents a restoration but does not reproduce or link the three missing issues. Result: not found.

No scan or copy of the three missing fascicoli was found. No protected content was downloaded or reproduced; only references and status are recorded here. Reliability of the "not found" results: medium, because the search was limited to publicly indexed pages.

### Part numbers
- RoboTech lecture slides (level L2) identify the following components and modules:
  - CMOS camera: Pixel Plus P02030NC.
  - Ultrasonic sensors: ChinaSound CUR10G1A-40 (receiver) and CUT10G1A-40 (transmitter).
  - IR transmitter: Vishay TSAL7600; IR receiver: Vishay TSOP32238.
  - Temperature sensor: National Semiconductor LM35.
  - LCD: Xiamen Ocular GDM1602H.
  - Microcontrollers: Freescale MC9328MXL (Brain & Vision), MC68HC908AP8 (Arms, Head, Bluetooth-related), MC9S08GT16 (Base), National LMX9830A (Bluetooth), Sensory RSC-4128 (Voice).
- Motors and encoders are described only as "Motor + Encoder" in the slides; no model or datasheet was found. Result for motors/encoders/gears/microphones/speaker: not found at level L3.
- No public datasheet URL for the motor/encoder assemblies was verified in this search.

### Module identification
- The same RoboTech slides (level L2) identify the boards by their microcontrollers and main components; this is manufacturer-origin information, not a community (level L4) identification.
- Community sources (Instructables, 2022) document a restoration and board photos but do not add part numbers beyond the slides. Result: no new level 4 identification.

## How to contribute

If you hold any of the missing fascicoli, a datasheet, or a RoboTech technical sheet, please open an issue or pull request against this repository with the source and its level (L1-L5) stated.
