---
layout: default
title: Wanted list
---

# Wanted: material we still need

This page lists what is missing from the hosted collection and from the documentation, and what would be needed to close each gap. Source levels follow [methodology.md](../methodology.html).

## Missing fascicoli (level L1)

- Fascicolo 15 - **hosted**; HTTP 200 at https://win.adrirobot.it/id_01/istruzioni/Fascicolo_15-pagine_05-16.pdf. Subject: "SOUND FOLLOWER, 9"; "MONTAGGIO DEL SOUND FOLLOWER"; references fascicoli 6 and 10; component lists (12 pages = magazine pages 5–16). Text extractable with pypdf.
- Fascicolo 28 - **hosted**; HTTP 200 at https://win.adrirobot.it/id_01/istruzioni/Fascicolo_28-pagine_05-16%20.pdf. Subject: "MOTHERBOARD-VOICE, 12"; "MONTAGGIO DELLA MOTHERBOARD"; references fascicoli 25/24/26/27 (12 pages = magazine pages 5–16). Text extractable.
- Fascicolo 29 - **partially hosted**; HTTP 200 at https://win.adrirobot.it/id_01/istruzioni/Fascicolo_29-pagine_14-16%20.pdf (3 pages = magazine pages 14–16, text extractable). Subject: "I PRIMI ELEMENTI DEL BACINO" (pelvis/hip gearbox components: five gear wheels, two shafts, etc.). No full 12-page scan found.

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

## Search log (2026-12-07, second round)

### Missing fascicoli 15, 28, 29
- win.adrirobot.it: HTTP 404 under every filename pattern tried for fascicoli 15, 28 and 29 (Fascicolo_N, Fascicolo_N-pagine_*, fascicolo_N, with and without page ranges).
- Internet Archive: availability API checked for Fascicolo_15/28/29*.pdf variants; no archived PDF for any of the three. No IA item contains scans of these issues. Wayback has no snapshot of the instructions index (http://win.adrirobot.it/id_01/istruzioni/).
- Collector forums and second-hand listings (eBay, Subito and similar): no listing offering a single copy of issues 15, 28 or 29.
- Instructables project "I-Droid 01 Is Not Dead Yet" (2022): does not reproduce or link the three missing issues.
- De Agostini original site i-droid01.com: archived on Wayback (snapshot 2006-01-08), but hosts no fascicolo PDFs.
- Result: not found for all three. No copy, scan or listing located; no file downloadable, so no hash recorded. fascicoli.json rows 15, 28, 29 remain status 'not available'.

### Dead links (second round)
- http://win.adrirobot.it/id_01/istruzioni/ (HTTP 403): no Wayback snapshot of the index. Individual fascicolo PDFs (01, 02, 05, 06, ...) are archived (example: https://web.archive.org/web/20260209115956/https://win.adrirobot.it/id_01/istruzioni/Fascicolo_01-pagine_12-16.pdf). Partial mirror: https://www.adrirobot.it/robot_a-fascicoli/robot-i-droid-01/. Result: mirror only.
- https://ieeexplore.ieee.org/iel5/100/4624568/04624593.pdf (HTTP 418): paper "The Fifth EURON/EUnited Robotics Technology Transfer Award" (M. Haegele, K. Kyriakopoulos, IEEE R&A Magazine, Sep 2008). No Wayback snapshot. Metadata mirrors: Semantic Scholar (https://www.semanticscholar.org/author/M.-Haegele/2065877306) and RoboTech recognitions page (https://www.robotechsrl.com/recognitions-awards). PDF paywalled. Result: mirror only.
- https://www.jameco.com/Jameco/Products/ProdDS/2291039.pdf (HTTP 403, seen dead on 2026-12-07): no verified replacement found (Mouser candidate https://www.mouser.com/datasheet/2/405/lmx9830-444870.pdf not verified in this environment). Result: no replacement found.
- https://www.reddit.com/r/robotics/comments/1luvpm4/does_anyone_remember_idroid_01_iqbot_01/ (HTTP 403): Wayback snapshot at https://web.archive.org/web/20250708220553/https://www.reddit.com/r/robotics/comments/1luvpm4/does_anyone_remember_idroid_01_iqbot_01/ (HTTP 200). Result: found.
- http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf (archived) (HTTP 404, seen dead on 2026-12-07): replacement https://media.digikey.com/pdf/Data%20Sheets/Vishay%20Semiconductors/TSAL7600.pdf (HTTP 200); Wayback snapshots also respond HTTP 200 (2012, 2017). Citation updated. Result: found.

No URL in the corpus was replaced; proposed replacements are recorded in docs/open-gaps.md.

## Search log (2026-12-07, third round)

### Missing fascicoli 15, 28, 29

Third search round, 2026-12-07. No copy, scan or listing located for any of the three; result unchanged from the second round.

- win.adrirobot.it: re-checked the known patterns (Fascicolo_N, Fascicolo_N-pagine_*, fascicolo_N, with and without page ranges) for N = 15, 28, 29; all HTTP 404. The host only carries issues 1-6 (fase 1) and a selection of later issues; the index page (http://win.adrirobot.it/id_01/istruzioni/) still returns HTTP 403 and has no Wayback snapshot.
- Internet Archive: advancedsearch.php query "i-droid 01 fascicolo" returns 0 results; no IA item contains scans of these issues.
- Wayback CDX: no snapshot of the instructions index and no archived PDF for Fascicolo_15/28/29*.pdf variants (checked for all three).
- Community sources (paranormalgroup forum, adrirobot.it): describe the opera (75 + 15 issues, 7 phases) and list components per phase, but do not state which issue number carries which subject, and do not host or link the PDFs of issues 15, 28 or 29.
- Second-hand listings (eBay, Subito, emblerphysicaltherapy.com): only issue 01 found; no listing offering a single copy of issues 15, 28 or 29.
- De Agostini original site i-droid01.com: archived on Wayback (snapshot 2006-01-08) but hosts no fascicolo PDFs.
- Result: not found for all three. No hash recorded because no file was downloadable. fascicoli.json rows 15, 28, 29 remain status 'not available'.
- Excluded from this round and why: re-running the identical win.adrirobot.it pattern set (already two rounds of 404) adds no information; the only new check attempted was the IA advanced search and the community-source subject mapping, both negative. No protected content was downloaded or reproduced.

## How to contribute

If you hold any of the missing fascicoli, a datasheet, or a RoboTech technical sheet, please open an issue or pull request against this repository with the source and its level (L1-L5) stated.
