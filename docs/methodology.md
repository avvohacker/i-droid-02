---
layout: default
title: Methodology and source hierarchy
---

# Methodology and source hierarchy


Measures on this page: 2 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page states how a fact gets into this repository, which source it came from, and how strongly it is supported. Every factual statement in the repository's own prose is expected to name its level and its source; a statement that cannot be tied to a level and a source is not written.

## Source levels

| Level | Sources | What it is |
|---|---|---|
| L0 | Direct observation on a real i-Droid 01 unit, by us or by an owner who reports what they see (source [24] and future entries in measurements/values.yaml) | First-hand evidence from the hardware itself |
| L1 | De Agostini fascicoli (source [23]), the De Agostini build manual, and the official RoboTech build sheets | The manufacturer's own documentation for the kit as sold |
| L2 | RoboTech lecture slides and Sant'Anna material (sources [2][3][4]) | Designer and teaching material from the people who built the robot |
| L3 | Component manufacturer datasheets (to be added as they are found) | Data for a specific part number |
| L4 | Community projects with a declared method: Palingenesis / Instructables, named GitHub repositories, and videos that describe their steps (sources [15][16][17][19][20]) | Third-party accounts of what someone did |
| L5 | Forums, comments and anecdotes (sources [18] and similar) | Hints only |

## Rule of descent

If the highest level that could answer a question is silent, the next level is consulted. The statement records the level it finally came from and the source. A lower level never overrides a higher one that has spoken: when two levels disagree, both are reported and the disagreement is stated rather than resolved by choice.

## How each level is written

- **L0** is written as an observation: "the owner observed ...", "measured on a real unit ...". It is first-hand evidence from a specific unit and is not by itself a statement about every unit.
- **L1 and L2** are written as fact: "the fascicolo states ...", "RoboTech's slides state ...".
- **L3** is written as data about the component: "the datasheet for part X gives ...".
- **L4** is written as a third-party account: "Palingenesis reports ...", "the Instructables project describes ...".
- **L5** is written as a hint: "a forum post suggests ...", never as a fact.

## Resolved ambiguities

### Battery cell size

- L1 states: fascicolo 14 says the compartment "dovrà contenere otto pile di tipo AA" [23]; fascicolo 13 lists a "Vano definitivo per otto batterie" without stating the cell size.
- L2 states: RoboTech's lecture slides [2][3] say the robot is powered by 8 AAA cells.
- L0 states: direct owner observation (source [24], 2026-12-06): the cells used in the unit were AA size.
- Conclusion: the disagreement is resolved in favour of level L1. Level L1 states 8 AA [fonte](measures.json#F11-004) cells; level L2 states 8 AAA cells; the owner's direct observation (L0, source [24]) matches level L1. Level L2's value is retained as RoboTech's data, not as an error in their slides. The history of the disagreement is kept so a reader can see both sources and the observation that closed it.

### Number of microphones

- L1 states: the fascicoli deliver three microphones for the Sound Follower module in the head (issues 02, 04 and 05) plus one microphone for the Voice module (issue 27): four microphones in total.
- L2 states: RoboTech's lecture slides [2][3] say the robot has 4 microphones [fonte](measures.json#ADRIROBOT-002).
- Conclusion (levels L1 and L2 agree, sources [23] and [2][3]): the count is 4. The fascicoli add a functional split that the slides do not give: 3 Sound Follower microphones plus 1 Voice microphone. There is no disagreement between the two levels on the count; the open question is whether the four units named in the slides are exactly those four, and that is not stated.

## What this repository does not do

- No statement is made without a level and a source.
- No part number is invented. Where a fascicolo does not state one, the bill of materials records "not stated in the fascicoli" (level L1).
- No community modification is presented as the original design; community work is level L4 and is labelled as such.
