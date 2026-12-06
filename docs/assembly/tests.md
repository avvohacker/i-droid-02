---
layout: default
title: Assembly tests
---

# Assembly tests

This page collects the verification steps that the fascicoli place after each phase of assembly. Only steps stated in the fascicoli are recorded; where a phase has no verification step, it is written as "no test in the fascicoli" instead of being invented. Source level is L1 (source [23]) unless noted.

## (introduction) - issue 01

- **What is verified:** that all components listed in the fascicolo have been received before starting [23] (fascicolo 01).
- **Tool:** visual check of the parts list.
- **Expected result:** all components listed in the fascicolo are present.
- **If it fails:** not stated in the fascicoli.
- **Reference:** fascicolo 01 [23].

## ASSEMBLAGGIO DELLA TESTA, 2-6 - issues 02-06

- **What is verified:** the belt transmission can move freely and connects firmly; the gears on the shafts have not shifted during handling [23] (fascicolo 03).
- **Tool:** manual movement of the belt and visual inspection.
- **Expected result:** belt moves freely and connects firmly; gears in the positions shown.
- **If it fails:** not stated in the fascicoli.
- **Reference:** fascicolo 03 [23].

- **What is verified:** the microphones and the LED circuits are positioned correctly, with their cables oriented as shown [23] (fascicolo 05).
- **Tool:** visual inspection.
- **Expected result:** microphones and LED circuits in the positions shown, cables oriented correctly.
- **If it fails:** not stated in the fascicoli.
- **Reference:** fascicolo 05 [23].

- **What is verified:** the connector's protrusions correspond to the slots before pressing it onto the board [23] (fascicolo 06).
- **Tool:** visual inspection.
- **Expected result:** protrusions aligned with the slots.
- **If it fails:** not stated in the fascicoli.
- **Reference:** fascicolo 06 [23].

- **What is verified:** touch sensor function [23] (fascicolo 06). Insert three 1.5 V AA cells (not supplied) into the temporary battery box, respecting polarity, wait 10-15 seconds without touching the head, then touch the top of the head with the palm.
- **Tool:** temporary battery box, three AA cells.
- **Expected result:** the "eye" and "ear" LEDs flash and the head tilts forward; touching again returns it to the initial position.
- **If it fails:** not stated in the fascicoli.
- **Reference:** fascicolo 06 [23].

## SOUND FOLLOWER, 1-7 - issues 07-13

- No test in the fascicoli for issues 07-13 as a group. Issue 13 describes the pouch electronics and the module overview without a verification step.

## (no phase heading printed) - issues 14, 20, 31, 35, 43, 44, 45, 46, 47

- No test in the fascicoli for these issues as a group.

## SOUND FOLLOWER, 10-11 - issues 16-17

- **What is verified:** Sound Follower module test with the temporary support [23] (fascicolo 16). The head is fixed to the front torso, the torso is held upright by hand, and the eight AA cells are placed in the pouch. The robot runs an initialisation sequence: head moves up and down to the limit and back to a middle position, then turns left to the limit and back to centre, green "eye" LEDs turn on. Yellow "eye" LEDs flash if an error is detected in the up/down movement; red "eye" LEDs flash if an error is detected in the left/right movement.
- **Tool:** eight AA cells, temporary support, hand-held torso.
- **Expected result:** initialisation sequence completes and the robot waits for a touch on the head or a sharp sound; yellow LEDs flash on up/down error, red LEDs flash on left/right error.
- **If it fails:** the fascicolo describes the LED error signals but does not state a repair procedure.
- **Reference:** fascicolo 16 [23].

- **What is verified:** the head is well fixed to the torso, the white toothed wheel at the base of the neck meshes with the motor box wheel, the head is straight (if not, remove the screws and repeat the positioning), the encoder circuit disc is close to but not touching the circuit, and the motor wire is free [23] (fascicolo 16).
- **Tool:** visual inspection.
- **Expected result:** all items above satisfied.
- **If it fails:** remove the screws and repeat the positioning (for the head alignment).
- **Reference:** fascicolo 16 [23].

- **What is verified:** marsupio power, head pan/tilt, and the three microphones [23] (fascicolo 17). The robot is powered from the pouch and the head is free to move.
- **Tool:** power from the pouch (eight AA cells).
- **Expected result:** the head moves up/down on touch and left/right in response to a sharp sound, with the "eye" LEDs indicating the sound direction.
- **If it fails:** not stated in the fascicoli.
- **Reference:** fascicolo 17 [23].

## MOTHERBOARD-VOICE, 2-17 - issues 18-33 (excluding 28, 29)

- **What is verified:** the three elements of the motor box mesh correctly [23] (fascicolo 21).
- **Tool:** manual check of gear meshing.
- **Expected result:** the three elements mesh.
- **If it fails:** not stated in the fascicoli.
- **Reference:** fascicolo 21 [23].

- **What is verified:** the box is closed properly and the motor wires are routed [23] (fascicolo 22).
- **Tool:** visual inspection.
- **Expected result:** box closed, wires clear.
- **If it fails:** not stated in the fascicoli.
- **Reference:** fascicolo 22 [23].

- **What is verified:** battery and pouch voltages [23] (fascicolo 23). With disposable AA cells, the three-cell group should read about 4.5 V and the five-cell group about 7.5 V at the battery compartment plates; at the three-pin pouch connector, pin 1 ground, pin 2 about 4.5 V, pin 3 about 7.5 V.
- **Tool:** tester (multimeter) set to DC voltage in the 10 V range.
- **Expected result:** voltages as above.
- **If it fails:** check the contact between the battery compartment plates and the pouch elements; with the switch in the ON position, measure again. If still zero, suspect a contact problem.
- **Reference:** fascicolo 23 [23].

## LOCOMOZIONE-BLUETOOTH, 1-9 - issues 34, 36-42

- **What is verified:** the three elements of the wheel motor box mesh correctly [23] (fascicolo 21, same check reused).
- **Tool:** manual check of gear meshing.
- **Expected result:** the three elements mesh.
- **If it fails:** not stated in the fascicoli.
- **Reference:** fascicoli 21, 38 [23].

- **What is verified:** the encoder disc is near but not touching the circuit [23] (fascicolo 37).
- **Tool:** visual inspection.
- **Expected result:** disc close to but not in contact with the circuit.
- **If it fails:** not stated in the fascicoli.
- **Reference:** fascicolo 37 [23].

- No further test in the fascicoli for the remaining issues of this phase.

## LOCOMOZIONE-BRAIN & VISION, 6-11 - issues 48-53

- No test in the fascicoli for this phase.

## COLLAUDO DEL MODULO B&V, 1-2 - issues 54-55

- No component assembly; this phase is the testing of the Brain & Vision module. The fascicoli describe word sets and voice recognition testing [23] (fascicolo 55), but do not give a pass/fail criterion.

## LOCOMOZIONE-NAVIGAZIONE, 3-10 - issues 56-63

- No test in the fascicoli for this phase.

## BREADBOARD, 1-4 - issues 64-67

- No test in the fascicoli for this phase.

## BRACCIA E HAND TOOL, 1-8 - issues 68-75

- No test in the fascicoli for this phase.

## Continuity and power checks with the robot off

These checks can be made before applying power. Where the fascicolo gives a value, it is reported; where it does not, only the continuity check with the tester is stated.

- Battery compartment: three metal plates, one ground, one grouping three cells, one grouping the remaining five. With disposable AA cells, the three-cell plate should read about 4.5 V and the five-cell plate about 7.5 V; with rechargeable cells, about 3.6 V and 6 V [23] (fascicolo 23).
- Pouch connector (three pins, left to right from the pin nearest the "ON" marking): pin 1 ground, pin 2 about 4.5 V, pin 3 about 7.5 V (disposable AA cells) [23] (fascicolo 23).
- If a pin reads zero while the battery compartment voltages are correct, check the contact between the compartment plates and the pouch elements; operate the switch to ON and re-measure [23] (fascicolo 23).
- For every other connection not covered above, verify continuity with the tester before applying power. The fascicoli do not give resistance or continuity values for those connections.
