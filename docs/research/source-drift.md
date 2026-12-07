---
layout: default
title: Source drift (research notes)
---

# Source drift (research notes)

Manual notes from full-text reading of fascicoli.

## Fascicoli 01-10

No contradiction with `docs/hardware/` was found in fascicoli 01-10. The ten PDFs were downloaded, verified as PDF, and read in full; structured cards are in `docs/data/fascicoli/01.json` to `docs/data/fascicoli/10.json`.

## Fascicoli 11-20

No contradiction with `docs/hardware/` was found in fascicoli 11-20 (nine hosted PDFs; fascicolo 15 is not hosted). Fascicolo 14 re-states the seven module specifications (8-bit microcontrollers, 8/16 KB Flash, 1 KB RAM, 1 MB external Flash for Voice, 150 MHz / 16 MB Flash and RAM for Brain & Vision) and the eight-AA battery compartment, all consistent with `docs/hardware/`. Fascicolo 13 re-states the charger connectors and the general switch, consistent with `docs/hardware/power.md`. Structured cards are in `docs/data/fascicoli/11.json` to `docs/data/fascicoli/20.json` (no card for 15).

## Fascicoli 21-30

No contradiction with `docs/hardware/` was found in fascicoli 21-30 (eight hosted PDFs; fascicoli 28 and 29 are not hosted). Fascicolo 23 re-states the battery voltages (4,5 V for the three-AA group, 7,5 V for the five-AA group; 3,6 V / 6 V rechargeable) and the marsupio's three-pin connector (4,5 V centre, 7,5 V right), consistent with `docs/hardware/power.md`. Fascicolo 25 re-states the speaker (8 ohm, ~0,25 W) and battery voltages, consistent with `docs/hardware/`. Structured cards are in `docs/data/fascicoli/21.json` to `docs/data/fascicoli/30.json` (no cards for 28 and 29).

## Fascicoli 31-40

No contradiction with `docs/hardware/` was found in fascicoli 31-40 (ten hosted PDFs). Fascicolo 33 re-states that the Voice board is powered by the Motherboard through the six-wire white cable and that the marsupio must be disconnected before handling, consistent with `docs/hardware/power.md` and `docs/hardware/modules/voice.md`. No fascicolo in this range re-states battery voltages or charger details; fascicolo 39 notes that the ultrasonic sensors work best with the basin lowered, consistent with the navigation description. Structured cards are in `docs/data/fascicoli/31.json` to `docs/data/fascicoli/40.json`.

## Fascicoli 41-50

No contradiction with `docs/hardware/` was found in fascicoli 41-50 (ten hosted PDFs). Fascicolo 47 re-states the Brain & Vision board specifications (32-bit 150 MHz processor, 16 MB RAM, 16 MB Flash, USB transceiver at 12 Mb/s) and notes the processor is suited to battery-powered devices, consistent with `docs/hardware/modules/brain-vision.md`; fascicolo 46 re-states the CMOS camera (640x480, 30 fps, 9-bit, RGB 5:6:5), consistent with the same module page. No fascicolo in this range re-states battery voltages, charger details or the eight-AA compartment. Structured cards are in `docs/data/fascicoli/41.json` to `docs/data/fascicoli/50.json`.

## Fascicoli 51-60

No contradiction with `docs/hardware/` was found in fascicoli 51-60 (ten hosted PDFs). Fascicolo 54 re-states that the display menu shows battery logic and battery motors voltages (no numeric value given) and temperature, consistent with `docs/hardware/power.md`; fascicolo 59 mentions the battery compartment cover removal. No fascicolo in this range introduces or re-states the power/battery module specifications (voltages, charger, eight-AA compartment); those remain documented only in fascicolo 13/14/23. Structured cards are in `docs/data/fascicoli/51.json` to `docs/data/fascicoli/60.json`.

## Fascicoli 61-70

No contradiction with `docs/hardware/` was found in fascicoli 61-70 (ten hosted PDFs). Fascicolo 69 documents interface-board supply voltages (6 V with rechargeable batteries, 7,5 V with alkaline, 3 V for electronics, 0 V reference) for the Arms module, consistent with `docs/hardware/modules/arms.md` and `docs/hardware/power.md`. Fascicolo 70 documents the neural-network emotional model (20x20 SOM, 28 stimuli, 8 states). No fascicolo in this range re-states battery voltages, charger details or the eight-AA compartment. Structured cards are in `docs/data/fascicoli/61.json` to `docs/data/fascicoli/70.json`.


## Fascicoli 71-75

No contradiction with `docs/hardware/` was found in fascicoli 71-75 (five hosted PDFs). Fascicolo 71 assembles the first hand tool (tray) and introduces C-like/Java programming examples; fascicolo 72 builds the right arm and routes shoulder cables through the torso; fascicolo 73 builds left and right forearms with elbow joints; fascicolo 74 assembles the white LED torch hand tool, whose connector is described as USB-like; fascicolo 75 closes the backpack with the rear cover and communication-port hatch. No fascicolo in this range re-states battery voltages, charger details or the eight-AA compartment. Structured cards are in `docs/data/fascicoli/71.json` to `docs/data/fascicoli/75.json`.
