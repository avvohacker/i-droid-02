---
layout: default
title: Reconstruction and sources
---

# Reconstruction and sources


Measures on this page: 0 with source (fonte), 1 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page is the source map for the academic edition (home, technical sheet, assembly phases, fascicoli index and site revision log). Rule for the edition: imported statements carry their source in a footnote; sentences written here, where the source is silent, say so. Component names are given in English with the Italian original in parentheses.

See also the [reproducibility check](research/reproducibility.html).

## What this edition claims, and where it comes from

| Claim on this site | Source (footnote) | Type |
|---|---|---|
| First issues on sale 20 August 2005; 75 issues planned, then 15 more added; issue 1 with a presentation DVD; 4 CD-ROMs added during the run; 3 ring binders planned | Presentation page[^s1] | Imported |
| Seven modules on a distributed architecture, with processors as in the technical sheet | Presentation page module table[^s1] | Imported |
| Embedded Linux 2.4 on Brain & Vision (sistema operativo) | Presentation page[^s1] | Imported |
| SOM neural network for emotional evolution (rete neurale) | Presentation page[^s1] | Imported |
| Voice recognition: 50 speaker-independent commands, vocabulary of more than 40 terms, one biometric password | Presentation page[^s1] | Imported |
| Voice synthesis: more than 60 pre-loaded phrases | Presentation page[^s1] | Imported |
| Nine assembly phases with the descriptions in the phases table | History page step list[^s2]; phase-9 page for issues 76–90[^s3] | Imported |
| Parts per issue and release dates for issues 1–75 as tabulated | Presentation page parts tables[^s1]; gaps at 23, 24, 30, 31 marked, not calculated | Imported, with marked gaps |
| 75 issues at 8.90 euros; editions in Poland, Japan and Spain; second edition August 2006 | History page[^s2] | Imported |
| Designed and built by RoboTech, founded by two members of the Advanced Robotics Technology and Systems Laboratory (ARTS Lab), Scuola Superiore Sant'Anna, Pisa | History page[^s2] | Imported |
| 4 CD-ROMs with control and programming software, manuals and technical documentation; last phase a three-finger robotic hand | Solarbotics mirror of the De Agostini presentation[^s4] | Imported |
| Module electrical data (voltages, currents, dimensions) | Corpus module pages and saved datasheets in `sources/`; see [hardware modules index](hardware/modules/index.html) | Imported from corpus |
| Why the robot matters today (see home page) | This edition's own argument, written where the sources are silent; flagged as such on the home page | Original text |

## The unresolved count

The sources disagree on how many issues there were, and this site does not settle it:

| Reading | Source next to it |
|---|---|
| 75 issues planned, then 15 more added during the run | Gandolfo, presentation page, opening paragraph[^s1] |
| 75 issues at 8.90 euros | Gandolfo, history page[^s2]; Solarbotics mirror presents the work without settling the added-issue count[^s4] |
| A revision log entry records inserting descriptions of issues 83 to 89 (15 May 2007), and a phase-9 page covering issues 76 to 90 | Gandolfo, presentation page revision list[^s1]; phase-9 page[^s3] |

This corpus holds 75 of the 75 numbered fascicoli 1–75 (75-issues reading) (issues 15, 28 and 29 were not hosted at harvest time but are now held) and describes no issue above 75 as senza fonte a fascicolo in its register.[^s5] Issues 76–90 are therefore shown only as a reading, with their source, on the [assembly phases](assembly-phases.html) page.

## Sources not verified for this edition

- The PinoRobot page (https://digilander.libero.it/PinoRobot/main_i-droid01.htm) returned HTTP 410 (gone) on every check, most recently 2026-12-10, so nothing is imported from it here. An Internet Archive copy exists, snapshot 20260602083642 (http://web.archive.org/web/20260602083642/https://digilander.libero.it/PinoRobot/main_i-droid01.htm), checked reachable (HTTP 200) on 2026-12-10; it is recorded here only, not used as a source for any claim on this site. The editorial facts it is cited for elsewhere (75 issues, price, CD-ROMs, editions) are carried above by the history page and the Solarbotics mirror instead.
- Phase pages 3 and 4 of the Gandolfo site were not read line by line; the phases page marks those ranges as described, not quoted.
- Release dates for issues 23, 24, 30 and 31 were not in the presentation-page tables as read; they were found afterwards on the phase-3 page of the same site and are cited inline in the fascicoli index. None was calculated from the weekly rhythm.

[^s1]: Adriano Gandolfo, I-Droid 01 presentation and technical page, https://win.adrirobot.it/id_01/principale/id_01.htm (accessed 2026-12-10).

[^s2]: Adriano Gandolfo, “Storia della robotica a fascicoli”, I-Droid 01 section, https://win.adrirobot.it/storia_robot/storia_robotica_a_fascicoli.htm (accessed 2026-12-10).

[^s3]: Adriano Gandolfo, “Fase 9” page, issues 76–90, https://win.adrirobot.it/id_01/fase_9/fase_9.htm (accessed 2026-12-10).

[^s4]: Solarbotics MiniRobot mirror, “I-Droid 01” (De Agostini presentation text), http://minirobot.solarbotics.net/deagostini.htm (accessed 2026-12-10).

[^s5]: This corpus, fascicoli register (`docs/data/fascicoli.json`, 75 rows, issues 15, 28 and 29 now held and read) and assembly index, https://avvohacker.github.io/i-droid-02/ (accessed 2026-12-10).

All 15 footnotes of the edition (home 3, technical sheet 2, assembly phases 4, fascicoli index 1, this page 5) were re-checked on 2026-12-10 against the saved sheets and the live URLs: every URL in them returned HTTP 200, and `python3 tools/check_footnotes.py --check` now guards the same property on every commit.
