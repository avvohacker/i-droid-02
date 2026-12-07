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

### Fascicolo 15 (not hosted)

- Needed: a copy or mirror of fascicolo 15. Its subject, attached parts and component list are unknown (wanted.md: "Their subjects, attached parts and component lists are unknown"; fascicoli.json row 15, status 'not available'). The subject of this fascicolo is not stated in the corpus.
- Closure recognized by: the row for fascicolo 15 in `docs/data/fascicoli.json` becomes status 'read' with its component rows added to `research/bom.md`, and the gap disappears from `gaps.md`.

### Fascicolo 28 (not hosted)

- Needed: a copy or mirror of fascicolo 28. Its subject, attached parts and component list are unknown (wanted.md; fascicoli.json row 28, status 'not available'). The subject of this fascicolo is not stated in the corpus.
- Closure recognized by: the row for fascicolo 28 in `docs/data/fascicoli.json` becomes status 'read' with its component rows added to `research/bom.md`, and the gap disappears from `gaps.md`.

### Fascicolo 29 (not hosted)

- Needed: a copy or mirror of fascicolo 29. Its subject, attached parts and component list are unknown (wanted.md; fascicoli.json row 29, status 'not available'). The subject of this fascicolo is not stated in the corpus.
- Closure recognized by: the row for fascicolo 29 in `docs/data/fascicoli.json` becomes status 'read' with its component rows added to `research/bom.md`, and the gap disappears from `gaps.md`.

### Dead or blocked link: http://win.adrirobot.it/id_01/istruzioni/ (HTTP 403)

- Needed: a working mirror or replacement source for the i-Droid 01 instructions hosted there, or marking the citation as unverifiable (link-audit.md, dead or blocked list).
- Closure recognized by: the URL no longer appears in the dead or blocked list of `research/link-audit.md` (either it responds HTTP 200 or is marked unverifiable) and the citation in the corpus is updated.

### Dead or blocked link: https://ieeexplore.ieee.org/iel5/100/4624568/04624593.pdf (HTTP 418)

- Needed: a working mirror or replacement source for the IEEE paper, or marking the citation as unverifiable (link-audit.md).
- Closure recognized by: the URL no longer appears in the dead or blocked list of `research/link-audit.md` and the citation in the corpus is updated.

### Dead or blocked link: https://www.jameco.com/Jameco/Products/ProdDS/2291039.pdf (HTTP 403)

- Needed: a working mirror or replacement source for the Jameco LMX9830 datasheet PDF, or marking the citation as unverifiable (link-audit.md).
- Closure recognized by: the URL no longer appears in the dead or blocked list of `research/link-audit.md` and the citation in the corpus is updated.

### Dead or blocked link: https://www.reddit.com/r/robotics/comments/1luvpm4/does_anyone_remember_idroid_01_iqbot_01/ (HTTP 403)

- Needed: a working mirror or replacement source for the Reddit thread, or marking the citation as unverifiable (link-audit.md).
- Closure recognized by: the URL no longer appears in the dead or blocked list of `research/link-audit.md` and the citation in the corpus is updated.

### Dead or blocked link: https://www.vishay.com/docs/81015/tsal7600.pdf (HTTP 404)

- Needed: a working mirror or replacement source for the Vishay TSAL7600 datasheet (the part is obsolete), or marking the citation as unverifiable (link-audit.md).
- Closure recognized by: the URL no longer appears in the dead or blocked list of `research/link-audit.md` and the citation in the corpus is updated.

## How to use this page

- Group 1 is owner-controllable: run the measurements in `repairs/measurement-plan.md` and record the values in `measurements/values.yaml`.
- Group 2 depends on third parties: copies of the missing fascicoli, working mirrors of the dead links, or a decision to mark a citation as unverifiable.
- No gap is closed by this page. Closing a gap means changing the corpus (a recorded value, a read fascicolo, a working link), not editing this list.
