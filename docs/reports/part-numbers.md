---
layout: default
title: Part numbers without a datasheet
---

# Part numbers without a datasheet


Measures on this page: 18 with source (fonte), 4 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Three part numbers in the repository have no datasheet and no identified maker entry beyond a name and a role: `CUR10G1A-40` and `CUT10G1A-40` (ChinaSound) and `SP2030x` (Sino-Pro). This report tries to close each gap from evidence. A part is `identified` only when a document names the exact part number and states what the part is; a shopping-list entry that shows the number with no specification is not an identification. Two numbers that differ by one character are different parts until a datasheet says otherwise.

---

## CUR10G1A-40 (ChinaSound, ultrasonic receiver)

### What our fascicoli say

- Fascicolo 14, p. 13 (held scan): "cinque sensori a ultrasuoni (due trasmettitori e tre ricevitori)" — Base Controller module; obstacle detection. The fascicolo names the function, not the part number.
- Fascicolo 11, pp. 14-16: describes the five ultrasonic sensor holes (2 emitters [fonte](../measures.json#F11-002), 3 receivers [fonte](../measures.json#F11-003)) in the marsupio upper half.
- Fascicolo 63, pp. 14-16: "Ricevitore a ultrasuoni" — completes the ultrasonic obstacle-detection system (three receivers, two transmitters).
- The part number `CUR10G1A-40` does not appear in any fascicolo. It comes from level L2 (RoboTech lecture slides, [2][3]).
- Slide values (level L2, not read from a datasheet): 40 kHz senza fonte drive frequency; 9.9 x 6.0 mm size; 260-1000 mm [fonte](../measures.json#ROBOTECH-2008-002) range; 55 degree beam.

### What was found and where

1. Maker's own catalogue: ChinaSound (Changzhou China Sound Electronics, chinasound.com). The product list at chinasound.com shows part numbers of the form `CLS50R...`, `CPT...`, `CLS40S...`. No entry for `CUR10G1A-40` or `CUT10G1A-40` was found. Address: 96 Changjiang Middle Road, Changzhou, Jiangsu 213022, China; tel +86-519-86182518; market@chinasound.com.
2. Archived distributor pages: procureinc.com lists Chinasound Electronics as a manufacturer and links to datasheets.com for part-number search. No listing for `CUR10G1A-40` was found there.
3. Part-number search engines: no result for the exact string `CUR10G1A-40` on findchips.com, octopart.com, or datasheetarchive.com. The only hits were unrelated parts (FIDIA CUR10 PLC module, Comchip CURA107-G diode, etc.).

### Verdict: not identified

No document names the exact part number `CUR10G1A-40` and states what the part is. The Chinasound catalogue does not list it. The part number appears only in the RoboTech slides (level L2) and in this repository's own notes. The slide values (40 kHz senza fonte, 9.9 x 6.0 mm, 260-1000 mm [fonte](../measures.json#ROBOTECH-2008-002), 55 degree beam) are not read from a datasheet and remain outside the register.

Additional checks (this turn): the part number does not appear in any of the 75 fascicoli (text layer or part list); no near variant was found in any fascicolo; the source site (win.adrirobot.it) does not mention it; no archived Chinasound page was found mentioning it.

---

## CUT10G1A-40 (ChinaSound, ultrasonic transmitter)

### What our fascicoli say

- Same fascicoli as CUR10G1A-40 above: fascicolo 14, p. 13 (five ultrasonic sensors, two transmitters and three receivers); fascicolo 11, pp. 14-16 (sensor holes); fascicolo 63, pp. 14-16 (completes the system).
- The part number `CUT10G1A-40` does not appear in any fascicolo. It comes from level L2 (RoboTech lecture slides, [2][3]).
- Slide values (level L2, not read from a datasheet): same as CUR10G1A-40 — 40 kHz senza fonte, 9.9 x 6.0 mm, 260-1000 mm [fonte](../measures.json#ROBOTECH-2008-002) range, 55 degree beam.

### What was found and where

1. Maker's own catalogue: same as CUR10G1A-40 — Chinasound (chinasound.com) does not list `CUT10G1A-40`.
2. Archived distributor pages: same as CUR10G1A-40 — no listing found.
3. Part-number search engines: no result for the exact string `CUT10G1A-40` on findchips.com, octopart.com, or datasheetarchive.com.

### Verdict: not identified

Same as CUR10G1A-40. No document names the exact part number `CUT10G1A-40`. The two numbers differ by one character (`R` vs `T` in the third position) and are treated as different parts until a datasheet says otherwise. No datasheet was found for either.

Additional checks (this turn): the part number does not appear in any of the 75 fascicoli (text layer or part list); no near variant was found in any fascicolo; the source site (win.adrirobot.it) does not mention it; no archived Chinasound page was found mentioning it.

---

## SP2030x (Sino-Pro, CMOS image sensor)

Status: the number appears in no document we hold and that its origin is under review.

### What our fascicoli say

- Fascicolo 45, pp. 14-16: "BRAIN & VISION E CMOS CAMERA - DESCRIZIONE TECNICA" — describes the Brain & Vision module and the CMOS camera; adds the left-wheel encoder circuit, position LEDs, connection element, screws and grease.
- Fascicolo 46, pp. 14-16: "L'OCCHIO DIGITALE DI I-DROID01" — 640 x 480 resolution, 5.2 um [fonte](../measures.json#PO2030N-011) pixel, 30 fps [fonte](../measures.json#F46-004), 9-bit, RGB 5:6:5. Components listed: "Obiettivo della CMOS camera", "Sensore CMOS", "Circuito della telecamera".
- Fascicolo 51, pp. 13-16: "I CAVI PER LA CMOS CAMERA" — adds CMOS camera cables, support, hollow cylinder and interface board; documents the Visual C-like Editor programming environment.
- The part number `SP2030x` does not appear in any fascicolo. It comes from level L2 (RoboTech lecture slides, [2][3]): Sino-Pro SP2030x (2008 lecture) and Pixel Plus P02030NC (2009 lecture).
- The fascicolo values (640 x 480, 5.2 um [fonte](../measures.json#PO2030N-011) pixel, 30 fps [fonte](../measures.json#PO2030N-006), 9-bit, RGB 5:6:5) are printed on held pages and are recorded in the register for the Pixel Plus PO2030N part, not for the Sino-Pro part.

### What was found and where

1. Maker's own catalogue: Sino-Pro Limited (sinoproltd.com) is a camera module supplier (established 2005, Hong Kong). The site lists camera modules, not CMOS sensor chips. No product page for `SP2030x` was found. Address: 14B Gold Shine Tower, 346 Queen's Road Central, Hong Kong; tel +852 2840-1012; info@sinoproltd.com.
2. Archived distributor pages: no distributor listing for `SP2030x` was found.
3. Part-number search engines: no result for the exact string `SP2030x` on findchips.com, octopart.com, or datasheetarchive.com. The only datasheet hits were for unrelated parts: SamHop SP2030 (MOSFET), Sandvik SP2030 (feeder), Dunlop SP2030 (tyre), Stiroplus SP2030 (steam iron).
4. Related but different part: Pixel Plus PO2030N brief (9 pages, mirror at win.adrirobot.it/id_01/moduli/camera_cmos/PO2030_B.pdf). This brief establishes 640 x 480 pixels [fonte](../measures.json#PO2030N-002), 2.5-2.8 V [fonte](../measures.json#PO2030N-004) I/O, 27 MHz [fonte](../measures.json#PO2030N-005) master clock, 30 fps [fonte](../measures.json#PO2030N-006), 32 mA [fonte](../measures.json#PO2030N-007) active — for the PO2030N designation, not for SP2030x. The two designations differ by more than one character and are treated as different parts. The Pixel Plus brief does not identify the Sino-Pro part.

### Verdict: not identified

No document names the exact part number `SP2030x` and states what the part is. The Sino-Pro website does not list it. The Pixel Plus PO2030N brief is for a different designation and does not establish electrical, optical or timing values for the Sino-Pro part. No Sino-Pro SP2030x datasheet is known to exist in public.

Additional checks (this turn): the part number does not appear in any of the 75 fascicoli (text layer or part list); no near variant was found in any fascicolo; the source site (win.adrirobot.it) does not mention it; no archived Sino-Pro page was found mentioning it.

---

## Across-fascicolo comparison (from part-number-index.md)

The index of part numbers printed in the 75 fascicoli holds 13 distinct part numbers (7 screw [fonte](../measures.json#F35-001) sizes, 1 encoder disc, 6 LCD display part numbers L55473-L55478). Electronic component designations do not appear in any fascicolo text layer or part list.

- CUR10G1A-40: 0 fascicoli print this number. 0 near variants found. The neighbouring issues in the ultrasonic sensor sequence (fascicoli 11, 13, 14, 26, 39, 45, 51, 54, 55, 57, 59, 60, 61, 62, 63, 66, 67, 68) print no part number in the ultrasonic sensor slot.
- CUT10G1A-40: 0 fascicoli print this number. 0 near variants found. Same neighbouring issues as CUR10G1A-40; no part number printed in the slot.
- SP2030x: 0 fascicoli print this number. 0 near variants found. The neighbouring issues in the camera sequence (fascicoli 1, 2, 7, 14, 25, 43, 45, 46, 47, 50, 51, 52, 53, 54, 55, 66, 67, 68, 72) print no part number in the CMOS camera slot.

## Source site check (win.adrirobot.it)

The source site (win.adrirobot.it/id_01) was checked for all three parts. Checked pages: principale/id_01.htm, principale/processori.htm, moduli/base/base.htm, moduli/brain_&_vision/brain_&_vision.htm, moduli/head_sound_follower/sound_follower.htm, moduli/motherboard/motherboard.htm, moduli/voice/modulo_voice.htm, moduli/bluetooth/bluetooth.htm, moduli/arms/scheda_arms.htm.

- CUR10G1A-40: not mentioned on any page.
- CUT10G1A-40: not mentioned on any page.
- SP2030x: not mentioned on any page.
- The site has no search function for part numbers.

## Archived pages (Wayback Machine)

The Wayback Machine CDX API was temporarily offline during this search. Previous searches (turn 1) found no archived Chinasound or Sino-Pro pages mentioning CUR10G1A-40, CUT10G1A-40, or SP2030x. The Chinasound product catalogue (about111.html?productId=xxx) lists part numbers of the form CPT..., CLS... but no CUR10G1A-40 or CUT10G1A-40 was found.

## Summary

| Part | Maker | Verdict |
|---|---|---|
| CUR10G1A-40 | ChinaSound | not identified |
| CUT10G1A-40 | ChinaSound | not identified |
| SP2030x | Sino-Pro | not identified |

No part was identified. No register exists in the repository for part identification (the repairs/parts.json register holds replacement criteria for component classes, not part numbers). The metadata-only entries in docs/data/sources-files.json already record CUR10G1A-40 and CUT10G1A-40 as senza fonte metadata-only; SP2030x is tracked through the brain-and-vision module sheet. No values were filled in by plausibility.

---

## Related reports

- [part-number-index.md](part-number-index.md) — index of every part number printed in the 75 fascicoli.
- [part-number-provenance.md](part-number-provenance.md) — provenance of the three unidentified part numbers (sourced / derived / unsourced).
- [facts-7408341.md](facts-7408341.md) — audit of every numeric claim introduced in commit 7408341 against the Teti slides.
- [facts-a0b8464.md](facts-a0b8464.md) — audit of every numeric claim introduced in commit a0b8464 (module datasheets, power page) against fascicolo 14 and 23.

## Links from sheets

- `docs/hardware/modules/base-controller.md` (mentions CUR10G1A-40 and CUT10G1A-40) — see [part-numbers.md](../reports/part-numbers.html).
- `docs/hardware/modules/brain-and-vision.md` (mentions SP2030x) — see [part-numbers.md](../reports/part-numbers.html).
- `docs/components-without-held-document.md` (lists all three) — see [part-numbers.md](../reports/part-numbers.html).
