---
layout: default
title: Open gaps
---

# Open gaps

Last updated: 2026-12-07.

13 of the 21 gaps still open are closed by a measurement you can run on the bench (M1, M3-M14). The other 8 depend on third parties and no measurement closes them. The first group is the one worth pursuing: it is owner-controllable and costs about five hours of bench time.

See [Gap audit](gap-audit.html) for the four-outcome classification of all 345 gaps, and [Gaps](gaps.html) for the full generated list.

## Group 1 - closed by a measurement (13)

Each closes when a recorded value appears in `measurements/values.yaml` under its ID. M2 is excluded: it is already possibly answered from the RoboTech slides and stays out of this list.

| ID | Gap | Closure recognized by |
| --- | --- | --- |
| M1 | Continuity of the pouch connector | a row in `measurements/values.yaml` with ID M1 and the observed continuity and resistance per pin |
| M3 | Bus line voltages under load | a row with ID M3 and the observed voltage per line under load, with the drop from M2 |
| M4 | Clock presence and frequency on the bus | a row with ID M4 and the observed frequency (or its absence) |
| M5 | Data activity on the bus | a row with ID M5 and whether transitions occur, at what level, during which action |
| M6 | I2C address scan | a row with ID M6 listing every address that acknowledges |
| M7 | Correlation between voice command and bus activity | a row with ID M7 naming the address that appears after the command, or recording that none does |
| M8 | Motor current, base wheels | a row with ID M8 and the observed current at rest, free running and under load |
| M9 | Motor current, arms | a row with ID M9 and the observed current at rest and during movement |
| M10 | Motor current, head pan and tilt | a row with ID M10 and the observed current at rest and during movement |
| M11 | Encoder signal levels | a row with ID M11 with high and low levels and pulse width per encoder |
| M12 | Touch to motion correlation | a row with ID M12 with the observed sequence and timing |
| M13 | Camera supply voltage | a row with ID M13 with the observed voltage, noting whether it matches a bus line or a separate regulator |
| M14 | Camera data activity | a row with ID M14 listing which pins toggle and at what frequency |

## Group 2 - no measurement closes them (8)

Each entry states what would really be needed to close it and how closure would be recognized. Where the corpus does not say what is needed, the line reads "not stated in the corpus".

Outcome column added 2026-12-07 after a second search round. States: `found` (a living URL replaces the dead one), `mirror only` (a partial mirror exists, something is still missing), `not found` (no copy or mirror located; searches listed). No gap is closed by this column: `fascicoli.json` rows 15, 28 and 29 stay `not available`, and no URL in the corpus is replaced. Proposed replacements are recorded here only; the decision to apply them is the owner's.

### Fascicolo 15 (not hosted)

- Needed: a copy or mirror of fascicolo 15. Its subject, attached parts and component list are unknown (wanted.md: "Their subjects, attached parts and component lists are unknown"; fascicoli.json row 15, status 'not available'). The subject of this fascicolo is not stated in the corpus.
- Outcome (2026-12-07 search round): `not found`. No copy, scan or listing of fascicolo 15 was located. No hash to record because no file was downloadable.
- Searches performed:
  - win.adrirobot.it fascicoli collection: HTTP 404 under every filename pattern tried (Fascicolo_15, Fascicolo_15-pagine_*, fascicolo_15, with and without page ranges).
  - Internet Archive: no item contains scans of fascicolo 15. Wayback has no snapshot of the instructions index (http://win.adrirobot.it/id_01/istruzioni/) and no archived PDF for fascicolo 15 (availability API checked for Fascicolo_15*.pdf variants).
  - Collector forums and second-hand listings (eBay, Subito and similar): no listing offering a single copy of issue 15.
  - Instructables project "I-Droid 01 Is Not Dead Yet" (2022): does not reproduce or link issue 15.
  - De Agostini original site i-droid01.com: archived on Wayback (snapshot 2006-01-08), but hosts no fascicolo PDFs.
- Closure recognized by: the row for fascicolo 15 in `docs/data/fascicoli.json` becomes status 'read' with its component rows added to `research/bom.md`, and the gap disappears from `gaps.md`.

### Fascicolo 28 (not hosted)

- Needed: a copy or mirror of fascicolo 28. Its subject, attached parts and component list are unknown (wanted.md; fascicoli.json row 28, status 'not available'). The subject of this fascicolo is not stated in the corpus.
- Outcome (2026-12-07 search round): `not found`. No copy, scan or listing of fascicolo 28 was located. No hash to record because no file was downloadable.
- Searches performed:
  - win.adrirobot.it fascicoli collection: HTTP 404 under every filename pattern tried (Fascicolo_28, Fascicolo_28-pagine_*, fascicolo_28, with and without page ranges).
  - Internet Archive: no item contains scans of fascicolo 28. Wayback has no archived PDF for fascicolo 28 (availability API checked for Fascicolo_28*.pdf variants).
  - Collector forums and second-hand listings (eBay, Subito and similar): no listing offering a single copy of issue 28.
  - Instructables project "I-Droid 01 Is Not Dead Yet" (2022): does not reproduce or link issue 28.
  - De Agostini original site i-droid01.com: archived on Wayback, but hosts no fascicolo PDFs.
- Closure recognized by: the row for fascicolo 28 in `docs/data/fascicoli.json` becomes status 'read' with its component rows added to `research/bom.md`, and the gap disappears from `gaps.md`.

### Fascicolo 29 (not hosted)

- Needed: a copy or mirror of fascicolo 29. Its subject, attached parts and component list are unknown (wanted.md; fascicoli.json row 29, status 'not available'). The subject of this fascicolo is not stated in the corpus.
- Outcome (2026-12-07 search round): `not found`. No copy, scan or listing of fascicolo 29 was located. No hash to record because no file was downloadable.
- Searches performed:
  - win.adrirobot.it fascicoli collection: HTTP 404 under every filename pattern tried (Fascicolo_29, Fascicolo_29-pagine_*, fascicolo_29, with and without page ranges).
  - Internet Archive: no item contains scans of fascicolo 29. Wayback has no archived PDF for fascicolo 29 (availability API checked for Fascicolo_29*.pdf variants).
  - Collector forums and second-hand listings (eBay, Subito and similar): no listing offering a single copy of issue 29.
  - Instructables project "I-Droid 01 Is Not Dead Yet" (2022): does not reproduce or link issue 29.
  - De Agostini original site i-droid01.com: archived on Wayback, but hosts no fascicolo PDFs.
- Closure recognized by: the row for fascicolo 29 in `docs/data/fascicoli.json` becomes status 'read' with its component rows added to `research/bom.md`, and the gap disappears from `gaps.md`.

### Dead or blocked link: http://win.adrirobot.it/id_01/istruzioni/ (HTTP 403)

- Needed: a working mirror or replacement source for the i-Droid 01 instructions hosted there, or marking the citation as unverifiable (link-audit.md, dead or blocked list).
- Outcome (2026-12-07 search round): `mirror only`. The index page returns HTTP 403 and has no Wayback snapshot. Partial mirrors do exist: individual fascicolo PDFs (for example fascicoli 01, 02, 05, 06) are archived on Wayback (example snapshot: https://web.archive.org/web/20260209115956/https://win.adrirobot.it/id_01/istruzioni/Fascicolo_01-pagine_12-16.pdf), and the newer article https://www.adrirobot.it/robot_a-fascicoli/robot-i-droid-01/ gives an overview that links back to the dead host.
- What is missing: the index page itself, plus the PDFs of fascicoli 15, 28 and 29 (never crawled by Wayback).
- Proposed living replacement (not applied): the partial mirror at https://www.adrirobot.it/robot_a-fascicoli/robot-i-droid-01/ together with per-fascicolo Wayback snapshots for the hosted issues.
- Closure recognized by: the URL no longer appears in the dead or blocked list of `research/link-audit.md` (either it responds HTTP 200 or is marked unverifiable) and the citation in the corpus is updated.

### Dead or blocked link: https://ieeexplore.ieee.org/iel5/100/4624568/04624593.pdf (HTTP 418)

- Needed: a working mirror or replacement source for the IEEE paper, or marking the citation as unverifiable (link-audit.md).
- Outcome (2026-12-07 search round): `mirror only`. The PDF is not freely available (IEEE paywall, page behind a WAF challenge). Metadata mirrors exist: Semantic Scholar lists "The Fifth EURON/EUnited Robotics Technology Transfer Award" (M. Haegele, K. Kyriakopoulos, IEEE Robotics & Automation Magazine, September 2008) at https://www.semanticscholar.org/author/M.-Haegele/2065877306, and the RoboTech recognitions page (https://www.robotechsrl.com/recognitions-awards) describes the award. The paper is a short award announcement for the RoboTech I-Droid 01 kit.
- What is missing: the PDF itself. No Wayback snapshot exists for the dead URL.
- Proposed living replacement (not applied): the Semantic Scholar author page (https://www.semanticscholar.org/author/M.-Haegele/2065877306) for metadata, and the IEEE Xplore document page (https://ieeexplore.ieee.org/document/4624593) for subscribers.
- Searches performed: IEEE Xplore document page (HTTP 202 / WAF challenge), Wayback availability API (no snapshot), Semantic Scholar (metadata only, no PDF), RoboTech site (award mention, no PDF).
- Closure recognized by: the URL no longer appears in the dead or blocked list of `research/link-audit.md` and the citation in the corpus is updated.

### Dead or blocked link: https://www.jameco.com/Jameco/Products/ProdDS/2291039.pdf (HTTP 403)

- Needed: a working mirror or replacement source for the Jameco LMX9830 datasheet PDF, or marking the citation as unverifiable (link-audit.md).
- Outcome (2026-12-07 search round): `no replacement found`. Candidate mirror https://www.mouser.com/datasheet/2/405/lmx9830-444870.pdf (reported HTTP 200, 46 pages, Rev. C) was not verified in this environment (timeout/anti-bot) and is not counted as a replacement. Additional listings (datasheet4u.com, ibselectronics.com) were not verified either.
- Searches performed: Jameco (HTTP 403), Wayback (no snapshot), Mouser (HTTP 200), Texas Instruments (HTTP 404), alldatasheet (HTTP 403), datasheet4u (listing), ibselectronics (listing).
- Original dead URL (seen on 2026-12-07): https://www.jameco.com/Jameco/Products/ProdDS/2291039.pdf (HTTP 403).
- Closure not achieved: the citation is marked unverifiable. The original dead URL and the date it was seen dead remain recorded here.

### Dead or blocked link: https://www.reddit.com/r/robotics/comments/1luvpm4/does_anyone_remember_idroid_01_iqbot_01/ (HTTP 403)

- Needed: a working mirror or replacement source for the Reddit thread, or marking the citation as unverifiable (link-audit.md).
- Outcome (2026-12-07 search round): `found`. Living mirror: https://web.archive.org/web/20250708220553/https://www.reddit.com/r/robotics/comments/1luvpm4/does_anyone_remember_idroid_01_iqbot_01/ (HTTP 200, full thread snapshot, title "Does anyone remember i-Droid 01/ i-QBot 01?").
- Closure recognized by: the URL no longer appears in the dead or blocked list of `research/link-audit.md` and the citation in the corpus is updated.

### Dead or blocked link: http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf (archived) (HTTP 404)

- Needed: a working mirror or replacement source for the Vishay TSAL7600 datasheet (the part is obsolete), or marking the citation as unverifiable (link-audit.md).
- Outcome (2026-12-07 search round): `found`. Living replacement: https://media.digikey.com/pdf/Data%20Sheets/Vishay%20Semiconductors/TSAL7600.pdf (HTTP 200). Wayback snapshots also respond HTTP 200: https://web.archive.org/web/20120626104957/http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf (archived) and https://web.archive.org/web/20170807105027/http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf (archived). Additional mirrors: distyparts, octopart, advonics, avitel.com.ua, futuranet.it, mouser.
- Original dead URL (seen on 2026-12-07): http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf (archived) (HTTP 404).
- Closure recognized by: the URL no longer appears in the dead or blocked list of `research/link-audit.md` and the citation in the corpus is updated.

## How to use this page

- Group 1 is owner-controllable: run the measurements in `repairs/measurement-plan.md` and record the values in `measurements/values.yaml`.
- Group 2 depends on third parties: copies of the missing fascicoli, working mirrors of the dead links, or a decision to mark a citation as unverifiable.
- No gap is closed by this page. Closing a gap means changing the corpus (a recorded value, a read fascicolo, a working link), not editing this list.
