---
layout: default
title: Power
---

# Power


Measures on this page: 6 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page records only what the fascicoli (level L1, source [23]) state about the power system. Gaps are stated explicitly.

## Battery pack

- The final battery compartment holds eight cells [23] (fascicolo 14, p. 14).
- Fascicolo 14 states that the compartment "dovrà contenere otto pile di tipo AA" (must contain eight AA cells) [23].
- Fascicolo 13 lists a "Vano definitivo per otto batterie" without stating the cell size [23].
- The cells are split into two groups: three cells and five cells, feeding different voltage rails [23] (fascicolo 23, p. 15).

## Voltages stated by the fascicoli

- For disposable AA cells, the group of three cells should provide about 4.5 V [fonte](../measures.json#F23-002) and the group of five cells about 7.5 V [fonte](../measures.json#F23-003) [23] (fascicolo 23, p. 15).
- For rechargeable cells the voltages are lower: about 3.6 V [fonte](../measures.json#F23-004) and 6 V [fonte](../measures.json#F23-005) respectively [23] (fascicolo 23, p. 15).
- The three-pin connector on the pouch (marsupio), viewed left to right starting from the pin nearest the "ON" marking of the general switch, has: pin 1 ground, pin 2 about 4.5 V [fonte](../measures.json#F23-002), pin 3 about 7.5 V [fonte](../measures.json#F23-003) (disposable AA cells) [23] (fascicolo 23, p. 16).
- The power cable from the pouch to the head carries power to the Sound Follower board [23] (fascicolo 23).

## Switches and charging

- A general switch (interruttore generale) is located on the pouch [23] (fascicolo 23).
- The pouch carries connectors for the battery charger [23] (fascicolo 13, p. 10).
- The charger is to be used only if rechargeable batteries are used [23] (fascicolo 11).
- Fascicolo 11 describes a charger connector and the pouch connections for the charger cable [23].

## Testing

- A tester (multimeter) can be used to check the voltage of the battery compartment and of the pouch connector [23] (fascicolo 23, p. 14).
- The battery compartment has three metal plates: one ground, one grouping three cells, one grouping the remaining five [23] (fascicolo 23).

## What the fascicoli do not state

- Cell chemistry (alkaline, NiMH, NiCd, LiPo) is not stated in the fascicoli. Level L2 (RoboTech slides [2][3]) gives 8 AAA cells, which disagreed with level L1 on the cell size; the disagreement is resolved in favour of AA by direct owner observation (L0, source [24]). Level L2's value is retained as RoboTech's data. Cell chemistry remains unstated.
- No regulator, converter or protection circuit is described in the fascicoli beyond the pouch connector [23].
- No charging current, charging time or charger specification is given [23].
- No power consumption or autonomy figure is given at level L1. Level L2 gives about 4 hours autonomy [2][3].

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. No power-management integrated circuit or regulator is identified in the slides; the slides only state the cell count (8 AAA cells) and an autonomy of about 4 hours. The level L1 disagreement on cell size (AA vs AAA) is resolved in favour of AA by direct owner observation (L0, source [24]); level L2's value is retained as RoboTech's data.

- Identified power-related component: none beyond the battery pack, the general switch and the pouch connectors described above [23].
- No public datasheet is applicable: no part number is given for any power component in the slides or in the fascicoli we read [2][3][23].

## Source levels

- Cell size disagreement: level L1 says AA cells [23]; level L2 says AAA cells [2][3]; resolved in favour of AA by direct owner observation (L0, source [24]). See [methodology.md](../methodology.html).
