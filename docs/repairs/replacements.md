---
layout: default
title: Replacements
---

# Replacements for aged parts


Measures on this page: 2 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

What the fascicoli say about the components that age badly in a robot of this era, what to use today instead, and what changes. Sources are the hosted fascicoli (level L1, source [23]); every factual statement carries its fascicolo number. Short Italian quotations are reproduced verbatim. No brand is presented as necessary: replacements are expressed as selection criteria (capacity, voltage, pitch, current, dimensions).

## 1. Electrolytic capacitors and other passive components

- What the fascicoli say: the only passive value stated is "2 resistori [fonte](../measures.json#F66-002) da 10 k [fonte](../measures.json#F66-002)Ω" on the breadboard (fascicolo 66, L1). No capacitor values, voltages or types are declared anywhere in the fascicoli we have. The BOM lists boards and connectors but not component-level electrical data [23].
- Replacement criterion: read the value and voltage rating printed on the component or on the board silkscreen, then match capacitance, voltage rating, ESR (equivalent series resistance), temperature rating and physical size. If the silkscreen is illegible, treat the part as unknown and measure before ordering.
- What is gained: modern equivalents with better temperature ratings and lower ESR.
- What is lost or changed: a different ESR or ripple current rating can change regulator stability; the fascicoli do not describe the power-supply circuits in enough detail to predict this.
- Verification status: unverified on a live board.

## 2. Rechargeable cells

- What the fascicoli say: the robot uses "otto batterie AA (ricaricabili o non)" (fascicolo 11, L1). Fascicolo 12 adds that rechargeable cells differ in voltage, current capability, capacity in Ah, and chemistry ("nichel e cadmio, oppure nichel e metal idruro") (fascicolo 12, L1), and warns: "prima di usare un caricabatteria verifica sempre che esso sia compatibile con le batterie ricaricabili che vuoi utilizzare" (fascicolo 12, L1) [23].
- Replacement criterion: AA size; voltage and capacity matched to the charger actually present; chemistry compatible with that charger. If a different chemistry is chosen (for example a modern cell type not named in the fascicoli), the final charge voltage and the charge-termination behaviour change, and the fascicoli do not describe a charging circuit suited to it.
- What is gained: higher capacity and lower self-discharge with modern cells.
- What is lost or changed: a charger designed for one chemistry may overcharge or undercharge another; the fascicoli do not state the charger's termination method.
- Verification status: documented as a compatibility warning in the fascicoli.

## 3. Servo motors and reduction gears

- What the fascicoli say: the head movement uses "alberi e ingranaggi di movimento della testa" and a "cinghia per la trasmissione del movimento alla testa" (fascicolo 03, L1). The BOM lists motors and gear trains but no ratios, torque or dimensions [23].
- Replacement criterion: match shaft diameter, gear ratio, torque, mounting holes and backlash; for a servo, match stall torque, speed, voltage range and control signal.
- What is gained: a modern servo with the same form factor is easier to source.
- What is lost or changed: a different gear ratio changes movement speed and the kinematics the control software assumes; the fascicoli do not publish the ratios.
- Verification status: unverified.

## 4. Belts and transmission

- What the fascicoli say: belts ("cinghia di trasmissione") drive the head and the wheels (fascicoli 03, 07, 08, 09, 19, 22, 30, 31, 37, 38, 39, 46, 48, 49, L1). No length, pitch or width is given [23].
- Replacement criterion: match belt length, pitch, width and material, plus pulley tooth count; if the original is unavailable, measure the installed belt and the pulley before ordering.
- What is gained: a fresh belt restores torque transmission.
- What is lost or changed: an incorrect pitch skips or jams; the fascicoli do not give dimensions, so measurement is required.
- Verification status: unverified.

## 5. Microphones

- What the fascicoli say: the robot carries three microphones for sound following and voice recognition (fascicoli 02, 04, 05, 27, L1). The BOM marks them "not stated in the fascicoli" for electrical data [23].
- Replacement criterion: match capsule diameter, sensitivity, impedance, frequency response and connector; an electret capsule of the same physical size is the closest equivalent.
- What is gained: a modern capsule with better noise performance.
- What is lost or changed: a different sensitivity changes the recognition thresholds the software assumes; the fascicoli do not state those thresholds.
- Verification status: unverified.

## 6. Connectors

- What the fascicoli say: the pouch uses connectors for battery charging and for communication with the body and the breadboard (fascicolo 13, L1). The BOM lists "primo/secondo connettore per caricabatteria" and communication connectors without pitch or pin count [23].
- Replacement criterion: match pitch, pin count, locking mechanism, current rating and wire gauge; crimp or solder to the original wire colours where possible.
- What is gained: restored reliable contact.
- What is lost or changed: a different pitch requires rework of the board footprint; the fascicoli do not give dimensions.
- Verification status: unverified.

## 7. Rubber and plastics

- What the fascicoli say: the front wheels use a "pneumatico della ruota, la 'gomma' dal battistrada opportunamente zigrinato", "di materiale plastico flessibile" with internal holes (fascicolo 55, L1). Plastic masks, supports and covers are listed throughout the BOM [23].
- Replacement criterion: match outer diameter, width, hole pattern and hardness for the tyre; match dimensions and mounting holes for plastic parts. If the original plastic is brittle, a 3D-printed or machined equivalent is acceptable provided the dimensions are reproduced.
- What is gained: restored traction and fit.
- What is lost or changed: a different hardness changes grip and wear; the fascicoli do not state hardness or compound.
- Verification status: unverified.

## 8. Method of our own, not proven

Order of work on a robot that has been idle for twenty years, before applying power, and what not to do. This is our method, not a procedure from the fascicoli.

1. Visual inspection: look for leaking or bulging electrolytics, corroded battery contacts, cracked plastic, loose connectors, and perished rubber.
2. Do not apply full battery voltage immediately. Start with current-limited bench supply at a low current limit, or power from a single cell, and watch for heat.
3. Check the battery compartment and charger path first; the fascicoli warn about charger compatibility (fascicolo 12, L1).
4. Verify each module (Base Controller, Voice, B&V) independently where possible before integrating.
5. Do not force plastic parts or gears; aged plastic and rubber can crumble.
6. Do not assume a part number from a photograph; measure first.
7. Keep the original parts until the replacement is verified.

What not to do: do not short the battery compartment to test; do not charge unknown cells with an incompatible charger; do not wash boards with solvents that attack plastic; do not lubricate gears with products not specified by the manufacturer.

## Cross-reference

See [programming/compatibility.md](../programming/compatibility.html) for the concept-by-concept table, and [research/known-issues.md](../research/known-issues.html) for reported faults.
