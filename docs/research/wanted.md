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

## How to contribute

If you hold any of the missing fascicoli, a datasheet, or a RoboTech technical sheet, please open an issue or pull request against this repository with the source and its level (L1-L5) stated.
