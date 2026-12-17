---
layout: default
title: noritan.org import
---

# noritan.org import


Measures on this page: 11 with source (fonte), 9 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Report on importing documented facts from the two noritan.org technical reviews of the Japanese "Weekly My Robot" edition (issues 15 and 28) into the corpus. Source pages read in full on 2026-12-17.

## Sources imported

| Source | URL | Copyright | Content |
|---|---|---|---|
| noritan.org issue 15 | https://room.noritan.org/myrobot/015-technical.html | 2006 | Reverse-engineering of the head controller board (Sound Follower) |
| noritan.org issue 28 | https://room.noritan.org/myrobot/028-technical.html | 2007 | Reverse-engineering of the motherboard |

Both are level L3 (community reverse engineering, not manual scans). They are partial references, not scans of the Italian fascicolo pages.

## What was imported

### Issue 15 (head controller board)

Components newly identified: LM324 (quad op-amp), LM358 (dual op-amp), LM339 (quad comparator), BCV26 (PNP Darlington), BCV27 (NPN Darlington), BC846B (NPN general-purpose), BAS16 (high-speed diode).

Circuit details: motor drive (4.5 V [fonte](../measures.json#F23-002) VDD, 7.5 V [fonte](../measures.json#F23-003) VPWR, PTD4/PTD5 control, truth table); LED drive (20 LEDs, 6 transistors for eyes); oscillator (32.768 kHz [fonte](../measures.json#MC68HC908AP64-014) crystal, PLL to 32 MHz senza fonte); encoder input (470 ohm senza fonte resistor, 10 kohm pull-up, RC filter); microphone input (3 microphones [fonte](../measures.json#F02-003), 2-stage amp, 60 dB gain, peak detection); monitor terminal (8-pin, flash programming, erased chip only).

### Issue 28 (motherboard)

Components newly identified: LMV358 (dual op-amp, 2.7-5.5 V [fonte](../measures.json#MC68HC908AP64-005)), LM2734Y (DC/DC converter, 6-pin TSOT), SS1P3L (Schottky diode).

Circuit details: power supply (4.5 V [fonte](../measures.json#F23-002) and 7.5 V [fonte](../measures.json#F23-003) to the DC/DC converter output, min V4P5 about 4.0 V); voltage detection (V4P5 halved, VPWR x0.22, max V4P5 4.10 V, max VPWR 9.3 V senza fonte); LM358 vs LMV358 comparison; connectors (J2-J11 with functions); crystal (32.768 kHz [fonte](../measures.json#MC68HC908AP64-014), PLL output up to 32 MHz senza fonte).

The LCD is a GDM1602H module with no backlight.

The LCD is powered at 3.05 V senza fonte from the DC/DC converter. Contrast voltage 0.058 V senza fonte (standard formula VDD-4.6 V senza fonte gives a different value).

## What was not new

- MC68HC908AP8 microcontroller: already identified from RoboTech slides [2][3]. Confirmed by noritan.org.
- GDM1602H LCD: already identified from RoboTech slides [2][3]. Confirmed by noritan.org (no backlight).
- 3 microphones [fonte](../measures.json#F02-003) for Sound Follower: already documented (3 for SF + 1 for Voice = 4 total). noritan.org confirms 3 for the SF module. No conflict.
- 20 MHz [fonte](../measures.json#MC68HC908AP64-019) MCU clock: already documented from RoboTech slides. noritan.org gives a different value (32 MHz senza fonte PLL output). See conflict below.

## Conflicts found

| # | Our value | noritan.org value | Status |
|---|---|---|---|
| 1 | 20 MHz (MC68HC908AP8 clock, slide value, measures.json#MC68HC908AP64-019) | 32.768 kHz crystal with PLL to 32 MHz | Open. Recorded in source-discordances.md row 13. Both values retained. |

## Source card

Added as section K in docs/sources.md (entries 37 and 38).

## Files updated

- docs/sources.md (section K added)
- docs/hardware/modules/head-controller.md (noritan.org section added)
- docs/hardware/modules/motherboard.md (noritan.org section added)
- docs/reports/source-discordances.md (row 13 added)
- docs/reports/noritan-import.md (this file)
- docs/reports/INDEX.md (entry added)
