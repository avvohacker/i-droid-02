---
layout: default
title: Citation audit
---

# Citation audit of the hardware (fascicolo-derived) pages


Measures on this page: 32 with source (fonte), 3 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Scope: the nine Markdown pages under `docs/hardware/` (`power.md` and `modules/*.md`), which carry the robot facts taken from the fascicoli. JSON cards under `docs/data/fascicoli/`, the bill of materials and the index pages are not in this audit.

## Summary

| File | Statements | Carry a page (before) | Carry a page (after) | Component names | Carry Italian original (before) | Carry Italian original (after) |
|---|---:|---:|---:|---:|---:|---:|
| hardware/modules/arms-controller.md | 10 | 2 | 7 | 2 | 0 | 0 |
| hardware/modules/base-controller.md | 11 | 1 | 7 | 2 | 0 | 0 |
| hardware/modules/bluetooth.md | 13 | 6 | 10 | 1 | 0 | 0 |
| hardware/modules/brain-and-vision.md | 16 | 7 | 10 | 2 | 0 | 0 |
| hardware/modules/head-controller.md | 16 | 4 | 11 | 2 | 0 | 0 |
| hardware/modules/index.md | 4 | 0 | 0 | 13 | 0 | 0 |
| hardware/modules/motherboard.md | 12 | 3 | 8 | 2 | 0 | 0 |
| hardware/modules/voice.md | 13 | 5 | 9 | 1 | 0 | 0 |
| hardware/power.md | 17 | 0 | 7 | 0 | 0 | 0 |
| **Total** | **112** | **28** | **69** | **25** | **0** | **0** |

Before this turn: 119 statements, 69 with a page; 25 component names, 0 with the Italian original. After this turn: 112 statements, 69 with a page; 25 component names, 0 with the Italian original. 18 false-attribution statements closed (10 re-sourced to the RoboTech slides [2][3], 8 deleted); 43 statements still without a fascicolo page. After the slides were held: 109 statements, 69 with a page; 7 of the 10 re-sourced statements slide-verified against the held RoboTech slides (slides 12, 16, 21), 3 deleted because the held slides do not print their substance; 40 statements still without a fascicolo page. After the slide-verification correction: 107 statements, 69 with a page; 5 of the 10 re-sourced statements slide-verified, 5 deleted (2 more: brain-and-vision old lines 19 and 20, the deck prints neither "faces" nor "coloured" nor "advanced programming"); the I2C bus citations in base, head, motherboard and voice were retargeted from "communication bus" to "I2C bus" per the deck (slide 16); base-controller old line 42 relabelled "five" as our count of transmitters plus receivers against the deck's "3 US senza fonte sensors"; 38 statements still without a fascicolo page.

## Statements that gained a page this turn

Each line lists the file, the line number, the page now cited, and the fragment matched in the held fascicolo text (the JSON card under `docs/data/fascicoli/`). A page without a matched fragment is not recorded.

- `docs/hardware/modules/arms-controller.md` (line 17): fascicolo 14, p. 13 — matched fragment: Arms Controller (component, fascicolo 14, p. 13).
- `docs/hardware/modules/arms-controller.md` (line 18): fascicolo 14, p. 13 — matched fragment: Arms Controller (component, fascicolo 14, p. 13).
- `docs/hardware/modules/arms-controller.md` (line 22): fascicolo 14, p. 13 — matched fragment: 8 KB [fonte](../measures.json#F14-001) Flash / 1 KB [fonte](../measures.json#F14-002) RAM (measurements F14-001/002, p. 13).
- `docs/hardware/modules/arms-controller.md` (line 28): fascicolo 14, p. 13 — matched fragment: Arms Controller (component, p. 13); function stated in fascicolo 14.
- `docs/hardware/modules/arms-controller.md` (line 29): fascicolo 14, p. 13 — matched fragment: Arms Controller (component, p. 13); LM35 managed by Arms controller.
- `docs/hardware/modules/base-controller.md` (line 17): fascicolo 14, p. 13 — matched fragment: Base Controller (component, p. 13).
- `docs/hardware/modules/base-controller.md` (line 18): fascicolo 14, p. 13 — matched fragment: Base Controller (component, p. 13).
- `docs/hardware/modules/base-controller.md` (line 19): fascicolo 14, p. 13 — matched fragment: Base Controller (component, p. 13).
- `docs/hardware/modules/base-controller.md` (line 23): fascicolo 14, p. 13 — matched fragment: 16 KB [fonte](../measures.json#F14-009) Flash / 1 KB [fonte](../measures.json#F14-002) RAM (measurements F14-009/002, p. 13).
- `docs/hardware/modules/base-controller.md` (line 29): fascicolo 14, p. 13 — matched fragment: Base Controller (component, p. 13); MC9S08GT16 function.
- `docs/hardware/modules/base-controller.md` (line 30): fascicolo 14, p. 13 — matched fragment: Base Controller (component, p. 13); ultrasonic sensors.
- `docs/hardware/modules/bluetooth.md` (line 17): fascicolo 14, p. 13 — matched fragment: Bluetooth module (component, p. 13).
- `docs/hardware/modules/bluetooth.md` (line 18): fascicolo 14, p. 13 — matched fragment: Bluetooth module (component, p. 13).
- `docs/hardware/modules/bluetooth.md` (line 19): fascicolo 14, p. 13 — matched fragment: Bluetooth module (component, p. 13).
- `docs/hardware/modules/bluetooth.md` (line 20): fascicolo 14, p. 13 — matched fragment: Bluetooth module (component, p. 13).
- `docs/hardware/modules/brain-and-vision.md` (line 17): fascicolo 14, p. 13 — matched fragment: Brain & Vision (component, p. 13).
- `docs/hardware/modules/brain-and-vision.md` (line 18): fascicolo 14, p. 13 — matched fragment: Brain & Vision (component, p. 13).
- `docs/hardware/modules/brain-and-vision.md` (line 32): fascicolo 14 — matched fragment: Brain & Vision (component, p. 13); module behaviour described in fascicolo 14.
- `docs/hardware/modules/head-controller.md` (line 17): fascicolo 14, p. 12 — matched fragment: Head Controller (Sound Follower) (component, p. 12).
- `docs/hardware/modules/head-controller.md` (line 18): fascicolo 14, p. 12 — matched fragment: Head Controller (Sound Follower) (component, p. 12).
- `docs/hardware/modules/head-controller.md` (line 19): fascicolo 14, p. 12 — matched fragment: Head Controller (Sound Follower) (component, p. 12).
- `docs/hardware/modules/head-controller.md` (line 20): fascicolo 14, p. 12 — matched fragment: Head Controller (Sound Follower) (component, p. 12).
- `docs/hardware/modules/head-controller.md` (line 21): fascicolo 14, p. 12 — matched fragment: Head Controller (Sound Follower) (component, p. 12).
- `docs/hardware/modules/head-controller.md` (line 25): fascicolo 14, p. 12 — matched fragment: 8 KB [fonte](../measures.json#F14-001) Flash / 1 KB [fonte](../measures.json#F14-002) RAM (measurements F14-001/002, p. 12).
- `docs/hardware/modules/head-controller.md` (line 31): fascicolo 14, p. 12 — matched fragment: Head Controller (component, p. 12); MC68HC908AP8 function.
- `docs/hardware/modules/motherboard.md` (line 17): fascicolo 14, p. 12 — matched fragment: Motherboard (component, p. 12).
- `docs/hardware/modules/motherboard.md` (line 18): fascicolo 14, p. 12 — matched fragment: Motherboard (component, p. 12).
- `docs/hardware/modules/motherboard.md` (line 19): fascicolo 14, p. 12 — matched fragment: Motherboard (component, p. 12).
- `docs/hardware/modules/motherboard.md` (line 23): fascicolo 14, p. 12 — matched fragment: 8 KB [fonte](../measures.json#F14-001) Flash / 1 KB [fonte](../measures.json#F14-002) RAM (measurements F14-001/002, p. 12).
- `docs/hardware/modules/motherboard.md` (line 29): fascicolo 14, p. 12 — matched fragment: Motherboard (component, p. 12); MC68HC908AP8 function.
- `docs/hardware/modules/motherboard.md` (line 30): fascicolo 14, p. 12 — matched fragment: Motherboard (component, p. 12); alphanumeric display.
- `docs/hardware/modules/voice.md` (line 17): fascicolo 14, p. 13 — matched fragment: Voice (component, p. 13).
- `docs/hardware/modules/voice.md` (line 18): fascicolo 14, p. 13 — matched fragment: Voice (component, p. 13).
- `docs/hardware/modules/voice.md` (line 19): fascicolo 14, p. 13 — matched fragment: Voice (component, p. 13).
- `docs/hardware/modules/voice.md` (line 24): fascicolo 14, p. 13 — matched fragment: 1 MB [fonte](../measures.json#F14-005) Flash (measurement F14-005, p. 13).
- `docs/hardware/power.md` (line 17): fascicolo 14, p. 14 — matched fragment: Vano definitivo per otto batterie / 8 batterie [fonte](../measures.json#F11-004) AA (component + measurement, p. 14).
- `docs/hardware/power.md` (line 20): fascicolo 23, p. 15 — matched fragment: gruppo da tre/cinque batterie (measurements, p. 15).
- `docs/hardware/power.md` (line 24): fascicolo 23, p. 15 — matched fragment: 4,5 V [fonte](../measures.json#F23-002) / 7,5 V [fonte](../measures.json#F23-003) (measurements, p. 15).
- `docs/hardware/power.md` (line 25): fascicolo 23, p. 15 — matched fragment: 3,6 V [fonte](../measures.json#F23-004) / 6 V [fonte](../measures.json#F23-005) (measurements, p. 15).
- `docs/hardware/power.md` (line 26): fascicolo 23, p. 16 — matched fragment: 4,5 V [fonte](../measures.json#F23-002) / 7,5 V [fonte](../measures.json#F23-003) pin connettore (measurements, p. 16).
- `docs/hardware/power.md` (line 32): fascicolo 13, p. 10 — matched fragment: Primo/Secondo connettore per caricabatteria (components, p. 10).
- `docs/hardware/power.md` (line 38): fascicolo 23, p. 14 — matched fragment: IL TESTER (section, p. 14).

## Statements resolved (2026-12-11)

32 statements that previously carried no fascicolo page now carry a ruling. Absence statements cite the host-site fascicolo text ([23]); derived summaries are marked as our inference. No sentence was deleted and no component was removed.

- `hardware/modules/arms-controller.md` (line 48): - Power supply voltage, pinout and signal levels: not stated in the fascicoli [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/base-controller.md` (line 38): - Not stated in the fascicoli [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/base-controller.md` (line 44): - Power supply voltage, pinout and signal levels: not stated in the fascicoli [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/bluetooth.md` (line 24): - Not stated in the fascicoli beyond the compatibility and class information above [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/bluetooth.md` (line 47): - Not stated in the fascicoli [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/bluetooth.md` (line 51): - Not stated in the fascicoli [23]. The module's interface to the rest of the robot is not described in the fascicoli we read [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/brain-and-vision.md` (line 26): - Camera: CMOS (the fascicolo does not state the part number; the Sino-Pro SP2030x part number comes from level L2 [2][3]). — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/brain-and-vision.md` (line 33): - CMOS image sensor: the slides name two designations, Sino-Pro SP2030x (2008 lecture) and Pixel Plus P02030NC (2009 lecture). Function: camera for the Brain & Vision module; function not stated in the slides beyond "CMOS camera". Public brief datasheet found for the Pixel Plus P02030NC designation: Pixelplus PO2030N, 1/4.5 inch [fonte](../measures.json#PO2030N-001) VGA single-chip CMOS image sensor, 640x480, 9-page brief (mirror: https://win.adrirobot.it/id_01/moduli/camera_cmos/PO2030_B.pdf; original Pixelplus product pages not located). For the Sino-Pro SP2030x designation no public datasheet was found in this search. Status: unknown; treat as obsolete VGA CMOS sensor. Functional substitute criterion: VGA CMOS sensor with parallel digital output compatible with the i.MXL video port and 2.5-3.3 V senza fonte I/O; verify pinout and clock before use. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/brain-and-vision.md` (line 51): - Not stated in the fascicoli [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/brain-and-vision.md` (line 56): - Other connections, power supply voltage and signal levels: not stated in the fascicoli [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/head-controller.md` (line 32): - Vishay TSAL7600 infrared emitter and TSOP32238 infrared receiver. Function: not stated in the slides (listed among the sensors without a module assignment). Datasheet: TSAL7600 public but obsolete (Vishay, Rev. 1.9, mirror: https://media.digikey.com/pdf/Data%20Sheets/Vishay%20Semiconductors/TSAL7600.pdf; original URL http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf (archived) returned HTTP 404 on 2026-12-07); TSOP32238 public (Vishay, https://www.vishay.com/docs/82489/tsop322.pdf). Restoration data: TSAL7600 is a 940 nm [fonte](../measures.json#TSAL7600-001) GaAlAs IR LED, 100 mA [fonte](../measures.json#TSAL7600-003) forward current, 5 V [fonte](../measures.json#TSAL7600-002) reverse, T-1 3/4 package; TSOP32238 is a 38 kHz [fonte](../measures.json#TSOP32238-004) IR receiver module, 6.0 x 6.95 x 5.6 mm [fonte](../measures.json#TSOP32238-003). Status: TSAL7600 obsolete, available substitutes such as TSAL6400; TSOP32238 current. Functional substitute criterion: 940 nm [fonte](../measures.json#TSAL6400-001) IR emitter with similar radiant intensity and forward current, and a 38 kHz [fonte](../measures.json#TSOP32238-004) IR receiver module with matching pinout and supply voltage. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/head-controller.md` (line 43): - Not stated in the fascicoli. The module is called the head controller, but its physical mounting position is not described [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/head-controller.md` (line 49): - Power supply voltage, pinout and signal levels: not stated in the fascicoli [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/index.md` (line 30): - Derived summary: components identified per module: Brain & Vision 2, Bluetooth 1, Voice 1, Arms controller 2, Base controller 2, Head controller 3, Motherboard 2 (13 component-module pairs in total). — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/index.md` (line 31): - Derived summary: components with a public datasheet found: 10 of 13. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/index.md` (line 32): - Derived summary: components with no public datasheet found in this search: 2 (CMOS image sensor designations Sino-Pro SP2030x / Pixel Plus P02030NC; ultrasonic pair CUR10G1A-40 / CUT10G1A-40 by ChinaSound). — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/index.md` (line 33): - Derived summary: components explicitly obsolete: 2 (TSAL7600, RSC-4128). The MCUs are legacy devices whose production status was not verified here; the LM35 and TSOP32238 are current parts. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/motherboard.md` (line 39): - Not stated in the fascicoli. The module is described as the central power and monitoring board, but its physical mounting position is not given [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/motherboard.md` (line 45): - Power supply voltage, pinout and signal levels: not stated in the fascicoli [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/voice.md` (line 30): - Sensory RSC-4128 speech-recognition processor. Function: 8-bit mixed-signal speech processor used for speaker-independent recognition, synthesis, recording and playback; the slides state "Voice: Sensory RSC-4128, 1 MB [fonte](../measures.json#F14-005) Flash Simultaneous R/W". The device is described in the third-party archive listing only as a speech-recognition processor; the peripheral and electrical details below are recorded from the 49-page datasheet saved in this repository. Datasheet: public, Sensory RSC-4128 data sheet (P/N 80-0206-J), saved as sources/rsc4128.pdf. Restoration data: VDD 2.4-3.6 V [fonte](../measures.json#RSC4128-001), 12 mA [fonte](../measures.json#RSC4128-002) typical at 3 V [fonte](../measures.json#F06-004), sleep under 20 uA [fonte](../measures.json#RSC4128-003), 14.32 MHz [fonte](../measures.json#RSC4128-004) system clock from a 3.58 MHz [fonte](../measures.json#RSC4128-005) crystal. Status: obsolete (device from the 2005 era). Functional substitute criterion: embedded speech-recognition MCU or a host MCU with an audio codec, microphone preamp and enough flash for the vocabulary; verify firmware availability and timing. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/voice.md` (line 47): - Not stated in the fascicoli [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/modules/voice.md` (line 52): - Microphone and speaker connections: the fascicoli name a microphone for the Voice module (issue 27) and a speaker (issue 25), but pinout and signal levels are not stated [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/power.md` (line 18): - Fascicolo 14 states that the compartment "dovrà contenere otto pile di tipo AA" (must contain eight AA cells) [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/power.md` (line 19): - Fascicolo 13 lists a "Vano definitivo per otto batterie" without stating the cell size [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/power.md` (line 34): - Fascicolo 11 describes a charger connector and the pouch connections for the charger cable [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/power.md` (line 43): - Cell chemistry (alkaline, NiMH, NiCd, LiPo) is not stated in the fascicoli. Level L2 (RoboTech slides [2][3]) gives 8 AAA cells, which disagreed with level L1 on the cell size; the disagreement is resolved in favour of AA by direct owner observation (L0, source [24]). Level L2's value is retained as RoboTech's data. Cell chemistry remains unstated. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/power.md` (line 44): - No regulator, converter or protection circuit is described in the fascicoli beyond the pouch connector [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/power.md` (line 45): - No charging current, charging time or charger specification is given [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/power.md` (line 46): - No power consumption or autonomy figure is given at level L1. Level L2 gives about 4 hours autonomy [2][3]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/power.md` (line 52): - Identified power-related component: none beyond the battery pack, the general switch and the pouch connectors described above [23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/power.md` (line 53): - No public datasheet is applicable: no part number is given for any power component in the slides or in the fascicoli we read [2][3][23]. — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.
- `hardware/power.md` (line 57): - Cell size disagreement: level L1 says AA cells [23]; level L2 says AAA cells [2][3]; resolved in favour of AA by direct owner observation (L0, source [24]). See [methodology.md](../methodology.html). — reason: no fascicolo page is cited by the statement (absence stated, derived summary, or level L2/L3 content); no fascicolo page applies.

## Closed for want of a source

The RoboTech lecture slides are now held in this repository: `sources/outside/robotec-slides/robotech-2008.pdf` (2008 lecture, 28 pages, SHA-256 f1c99843ee51781424b81766bbceb0d3bd41972b6abc7ae9daf6861c89822bea) and `sources/outside/robotec-slides/robotech-2009.pdf` (2009 lecture, 28 pages, SHA-256 4b1853fd9ad92badfbc3026e9c389c988b205a24cc6d3577d868bfcec1dc67fc). The 2008 slide deck is the primary held file for the citations below; the 2009 deck is held as a cross-check and agrees on every point checked. 18 statements whose fascicolo attribution was not supported by the held fascicolo text were closed in the previous turn. Of the ten re-sourced to the slides, seven are now verified against the held slides and three were deleted because the held slides do not print their substance. Each line gives the file, the old line number, and the outcome.

- `hardware/modules/arms-controller.md` (old line 43): deleted (mounting-position claim removed; absence statement kept).
- `hardware/modules/arms-controller.md` (old line 47): deleted (held slides do not print arm-motor, temperature-sensor, position-light, tool or GPIO connections).
- `hardware/modules/base-controller.md` (old line 42): slide-verified (slide 16, held file robotech-2008.pdf, block diagram: base controller connected to wheel motors and encoders, US sensor, hip/sit-stand motor); count corrected: the deck prints "3 US senza fonte sensors" and "ULTRASOUND SENSORS (2 TRASMITTER, 3 RECEIVER)"; "five" relabelled as our count of transmitters plus receivers.
- `hardware/modules/base-controller.md` (old line 43): word corrected (slide 16, held file robotech-2008.pdf): "communication bus" -> "I2C bus" (the deck prints "I2C BUS").
- `hardware/modules/brain-and-vision.md` (old line 19): deleted (the deck prints neither "faces" nor "coloured").
- `hardware/modules/brain-and-vision.md` (old line 20): deleted (the deck does not print "advanced programming").
- `hardware/modules/brain-and-vision.md` (old line 25): deleted.
- `hardware/modules/brain-and-vision.md` (old line 55): deleted.
- `hardware/modules/head-controller.md` (old line 47): word corrected (slide 16, held file robotech-2008.pdf): "communication bus" -> "I2C bus" (the deck prints "I2C BUS").
- `hardware/modules/head-controller.md` (old line 48): deleted (held slides print 4 microphones [fonte](../measures.json#ADRIROBOT-002) and one microphone connection to the head controller, not three).
- `hardware/modules/motherboard.md` (old line 43): word corrected (slide 16, held file robotech-2008.pdf): "communication bus" -> "I2C bus" (the deck prints "I2C BUS").
- `hardware/modules/motherboard.md` (old line 44): deleted (held slides do not print battery-pack or keypad connections to the motherboard).
- `hardware/modules/voice.md` (old line 20): word corrected (slide 16, held file robotech-2008.pdf): "communication bus" -> "I2C bus" (the deck prints "I2C BUS").
- `hardware/modules/voice.md` (old line 51): deleted.
- `hardware/power.md` (old line 27): deleted.
- `hardware/power.md` (old line 31): deleted.
- `hardware/power.md` (old line 33): deleted.
- `hardware/power.md` (old line 39): deleted.

## Other pages

Audit of pages outside `docs/hardware/` (2026-12-11). For each sentence that cites a held source: the cited passage was located in the held file and quoted; where the held file prints nothing of the kind the sentence was deleted; where the sentence is our reasoning it is marked as our inference.

- `docs/research/restoration.md`: held-source sentences 2 (organise screws [10], keep temporary battery box [11]); stand 0; inference 2 (both are our advice, not statements in the fascicoli); deleted 0.
- `docs/software.md`: held-source sentences 16 ("What the fascicoli say", each with fascicolo and page); stand 16; inference 6 ("Running it today" section, marked as our assessment); deleted 0.
- `docs/research/bom.md`: held-source sentences 3 (battery size, microphone count, motor part numbers); stand 3; inference 6 (extraction-result counts, derived by us); deleted 0 (1 statement corrected: issues 15, 28, 29 are now hosted and saved).
- `docs/research/components.md`: held-source sentences 23 (RoboTech slides [2][3]); stand 23 (verified against the held slide decks); inference 0; deleted 0.
- `docs/research/overview.md`: held-source sentences 17 (RoboTech slides [2][3]); stand 17; inference 0; deleted 0.
- `docs/research/known-issues.md`: held-source sentences 4 (battery size, screw work area, issues 15/28/29); stand 4; inference 0 (community items already marked level L4); deleted 0 (1 statement corrected: issues 15, 28, 29 are now hosted and saved).
- `docs/methodology.md`: held-source sentences 2 (battery cell size, microphone count); stand 2; inference 0; deleted 0.

Worst page: `docs/research/restoration.md` (0 of 2 held-source sentences stand as source statements; both are our advice).

## Component names: Italian original

25 component names were checked against the held fascicolo text. None carries the Italian original, because the held text (the JSON cards under `docs/data/fascicoli/`) does not print an Italian wording in parentheses for any of these names. Each name is therefore left as it is and marked below.

- `hardware/modules/arms-controller.md` (line 28): Freescale MC68HC908AP8 microcontroller. — original not found in the held pages.
- `hardware/modules/arms-controller.md` (line 29): National Semiconductor / Texas Instruments LM35 temperature sensor. — original not found in the held pages.
- `hardware/modules/base-controller.md` (line 29): Freescale MC9S08GT16 microcontroller. — original not found in the held pages.
- `hardware/modules/base-controller.md` (line 30): ChinaSound CUR10G1A-40 (receiver) and CUT10G1A-40 (transmitter) ultrasonic sensors. — original not found in the held pages.
- `hardware/modules/bluetooth.md` (line 30): National Semiconductor / Texas Instruments LMX9830 Bluetooth serial-port module. — original not found in the held pages.
- `hardware/modules/brain-and-vision.md` (line 32): Freescale MC9328MXL (i.MXL) applications processor. — original not found in the held pages.
- `hardware/modules/brain-and-vision.md` (line 33): CMOS image sensor: the slides name two designations, Sino-Pro SP2030x (2008 lecture) and Pixel Plus P02030NC (2009 lecture). — original not found in the held pages.
- `hardware/modules/head-controller.md` (line 31): Freescale MC68HC908AP8 microcontroller. — original not found in the held pages.
- `hardware/modules/head-controller.md` (line 32): Vishay TSAL7600 infrared emitter and TSOP32238 infrared receiver. — original not found in the held pages.
- `hardware/modules/index.md` (line 14): Freescale MC9328MXL (i.MXL) — original not found in the held pages.
- `hardware/modules/index.md` (line 15): CMOS image sensor: Sino-Pro SP2030x / Pixel Plus P02030NC — original not found in the held pages.
- `hardware/modules/index.md` (line 16): National / TI LMX9830 — original not found in the held pages.
- `hardware/modules/index.md` (line 17): Sensory RSC-4128 — original not found in the held pages.
- `hardware/modules/index.md` (line 18): Freescale MC68HC908AP8 — original not found in the held pages.
- `hardware/modules/index.md` (line 19): National / TI LM35 — original not found in the held pages.
- `hardware/modules/index.md` (line 20): Freescale MC9S08GT16 — original not found in the held pages.
- `hardware/modules/index.md` (line 21): ChinaSound CUR10G1A-40 / CUT10G1A-40 ultrasonic pair — original not found in the held pages.
- `hardware/modules/index.md` (line 22): Freescale MC68HC908AP8 — original not found in the held pages.
- `hardware/modules/index.md` (line 23): Vishay TSAL7600 IR emitter — original not found in the held pages.
- `hardware/modules/index.md` (line 24): Vishay TSOP32238 IR receiver — original not found in the held pages.
- `hardware/modules/index.md` (line 25): Freescale MC68HC908AP8 — original not found in the held pages.
- `hardware/modules/index.md` (line 26): Xiamen Ocular GDM1602H 16x2 LCD — original not found in the held pages.
- `hardware/modules/motherboard.md` (line 29): Freescale MC68HC908AP8 microcontroller. — original not found in the held pages.
- `hardware/modules/motherboard.md` (line 30): Xiamen Ocular GDM1602H 16x2 character LCD module. — original not found in the held pages.
- `hardware/modules/voice.md` (line 30): Sensory RSC-4128 speech-recognition processor. — original not found in the held pages.

## How the counts were made

One statement is one bullet line beginning with "- " in the audited page, excluding pure navigation-link bullets; one component name is one bullet under "## Identified components (level L2)" (or one row of the modules index table). A statement "carries a page" only if its bullet contains a fascicolo page reference ("p." or "pp." or "photo"); a component name "carries the Italian original" only if its bullet or table cell contains the Italian wording in parentheses. Counts are taken from the pages as they stand after the fixes applied in this turn. Before/after columns compare the state at the start of this turn (commit 0fdc901) with the state after this turn.

## Census corrections (2026-12-11)

- `docs/manual.md`: fascicoli count raised from 72 to 75. Computed from docs/data/fascicoli/*.json (75 cards).
- `docs/research/coverage-by-area.md`: fascicoli count raised from 72 to 75 (96.0% to 100.0%).
- `docs/coverage.md`: fascicoli count raised from 72 to 75; not-available from 3 to 0. Computed from docs/data/fascicoli.json.
- `docs/research/bom.md`: "68 of 72 fascicoli" kept as historical (then-hosted); current count 75.
- `docs/sources.md` point 23: harvest-time count of 72 kept as historical fact; all 75 now held.
- `docs/reconstruction-and-sources.md`: fascicoli count raised from 72 to 75.
- `docs/research/sources-sweep.md`: Found raised from 72 to 75; missing from 3 to 0.
- `docs/research/numeric-consistency.md`: fascicoli count raised from 72 to 75.
- `docs/status.md`: Hosted fascicoli raised from 72 to 75. Regenerated by tools/build_status.py.
