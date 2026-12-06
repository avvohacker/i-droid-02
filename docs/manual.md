---
layout: default
title: Manual
---

# Manual for the i-Droid 01

Last updated: 2026-12-06.

This manual is for a person who has the robot on the bench and does not have the 75 fascicoli. It puts the corpus in reading order. It adds no new data: every number, voltage, part name and procedure comes from the corpus, and each technical statement carries its source level.

Source levels used in this manual:

- L1: the De Agostini fascicoli (source [23]).
- L2: RoboTech lecture slides (sources [2][3]).
- M: a measurement recorded in `measurements/values.yaml`.
- G: a gap recorded in `gaps.md`.

Where a fact is not known, the text says so in place and points to the gap. Nothing is guessed.

## 1. What the unit is

The i-Droid 01 is an educational robot published by De Agostini in 75 fascicoli (L1). It is a mobile, talking robot with a head, arms, wheels, a camera and a microphone array. The corpus covers 72 of the 75 fascicoli; fascicoli 15, 28 and 29 are not hosted and their subjects are unknown (G).

The robot carries 4 microphones: 3 for the Sound Follower module in the head and 1 for the Voice module (L1 and L2 agree on the count of 4).

## 2. What you need before starting

- A work area of about 1 m x 0.5 m (L1).
- The tools named in each fascicolo's "COSA TI SERVE" section: screwdrivers and tweezers are listed among them (L1).
- A multimeter for checking battery and pouch voltages (L1, fascicolo 23).
- The parts bags for the phase, taken from `research/bom.md`.
- Three 1.5 V AA cells for the temporary battery box during the head test (L1, fascicolo 06). These are not supplied with the kit.

Power is stated two ways in the corpus and the disagreement is not resolved (G): L1 states 8 AA cells (fascicolo 14), L2 states 8 AAA cells (RoboTech slides). Measure a real cell before assuming either.

## 3. Assembly sequence

Work through the 12 phases in the order printed on the fascicoli. The full sequence, with the parts needed for each phase and the check to perform before moving on, is in `assembly.html`. The assembly index groups the 75 fascicoli by the phase heading printed on their first page.

Issues 15, 28 and 29 are not hosted, so their position in the sequence is unknown and no step has been invented for them (G).

## 4. Modules, one by one

- Head Controller (Sound Follower): neck motor box, microphones, ears, eyes. See `hardware/modules/head-controller.html`.
- Motherboard: power input, bus lines at 7.5 V, 4.5 V and 3 V, motor drivers. See `hardware/modules/motherboard.html`.
- Voice: speaker, microphone, display, keypad. See `hardware/modules/voice.html`.
- Bluetooth Module. See `hardware/modules/bluetooth.html`.
- Brain & Vision: CMOS camera, wheels, base board. See `hardware/modules/brain-and-vision.html`.
- Base Controller: wheels, encoders, ultrasonic sensors. See `hardware/modules/base-controller.html`.
- Arms Controller: arms, hand tools, backpack. See `hardware/modules/arms-controller.html`.

Component-level data, including which parts have no public datasheet, is in `research/components.html` and `gaps.html`.

## 5. Power and verification

The Motherboard supplies all modules from the 7.5 V, 4.5 V and 3 V rails (L1, fascicolo 14). With disposable AA cells the three-cell group reads about 4.5 V and the five-cell group about 7.5 V at the battery compartment plates; at the three-pin pouch connector, pin 1 is ground, pin 2 about 4.5 V, pin 3 about 7.5 V (L1, fascicolo 23).

If a pin reads zero while the compartment voltages are correct, check the contact between the compartment plates and the pouch elements, operate the switch to ON and re-measure (L1, fascicolo 23).

No declared value exists for the regulated rails; record the observed value and compare it with the battery group voltages (M2). The bus voltages under load are likewise undocumented (M3).

Touch sensor function is verified with 3 AA cells in the temporary battery box: the eye and ear LEDs flash and the head tilts forward (L1, fascicolo 06).

## 6. Commissioning

Before applying power, verify continuity on every connection not covered above with the multimeter. The fascicoli do not give resistance or continuity values for those connections.

The Sound Follower initialisation sequence, with 8 AA cells in the pouch, moves the head up and down to the limit and back to a middle position, then turns left to the limit and back to centre, with green eye LEDs on; yellow LEDs flash on an up/down error, red LEDs on a left/right error (L1, fascicolo 16).

The measurement plan in `repairs/measurement-plan.html` lists 14 measurements (M1 to M14) that are still open; the protocol is in `measure.html`.

## 7. Troubleshooting

- If the belt transmission does not move freely, check that the gears on the shafts have not shifted during handling (L1, fascicolo 03).
- If the head is not straight after mounting, remove the screws and repeat the positioning (L1, fascicolo 16).
- If the encoder disc touches the circuit, reposition it so it is close but not in contact (L1, fascicolo 37).
- If a motor box does not mesh, check the three elements of the motor box (L1, fascicolo 21).
- Further fault-finding notes are in `troubleshooting.html`.

## 8. What we do not know

- Fascicoli 15, 28 and 29 are not hosted; their subjects and component lists are unknown (G).
- Issues 54 and 55 are testing and software fascicoli with no component list (G).
- The cell size (AA vs AAA) is a declared disagreement between sources, not resolved (G).
- No fascicolo states a manufacturer part number for any motor, encoder, gear or sensor (G).
- 345 gaps are open in total: 300 part numbers not stated, 5 components without a public datasheet, 24 empty fields in module cards, 14 measurements not yet performed, 3 fascicoli not hosted, 5 dead or blocked links (see `gaps.html`).
- 24 measurements are still open (see `measure.html`).
- The regulated bus rail voltages have no declared value (M2, M3).

This manual introduces no values, voltages or part numbers that are not already in the corpus.
PY