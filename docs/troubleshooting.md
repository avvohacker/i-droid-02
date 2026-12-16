---
layout: default
title: Troubleshooting
---

# Troubleshooting


Measures on this page: 7 with source (fonte), 1 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page collects symptoms reported or implied by the fascicoli, with the phase in which they manifest, the plausible causes stated in the fascicoli, and the checks to perform in order. Where the fascicoli do not state a cause or a check, the line reads "not stated in the fascicoli". Source level is L1 (source [23]) unless marked otherwise. Community fixes are in a separate section marked level L4 and are not reproduced by us.

## Symptom: robot does not power on

- **Phase in which it manifests:** from the SOUND FOLLOWER phase onward, once the pouch is in use.
- **Plausible causes according to the fascicoli:** batteries not inserted, wrong polarity, switch not in the ON position, or poor contact between the battery compartment plates and the pouch elements [23] (fascicolo 23).
- **Checks in order:** verify the batteries are inserted with the correct polarity; verify the switch is in the ON position; measure the three-cell plate (about 4.5 V [fonte](measures.json#F23-002)) and the five-cell plate (about 7.5 V [fonte](measures.json#F23-003)) with a tester; measure the three pouch pins (pin 1 ground, pin 2 about 4.5 V [fonte](measures.json#F23-002), pin 3 about 7.5 V [fonte](measures.json#F23-003)); if a pin reads zero while the compartment voltages are correct, check the contact between the compartment plates and the pouch elements and re-measure with the switch ON [23] (fascicolo 23).
- **If no cause is found:** not stated in the fascicoli.

## Symptom: head does not tilt up and down

- **Phase in which it manifests:** ASSEMBLAGGIO DELLA TESTA and SOUND FOLLOWER.
- **Plausible causes according to the fascicoli:** belt transmission not moving freely or not connected firmly; gears shifted on the shafts; head not straight so the positioning must be repeated; encoder disc touching the circuit [23] (fascicoli 03, 16).
- **Checks in order:** check the belt moves freely and is firmly connected; check the gears are in the positions shown; check the head is straight and the white toothed wheel meshes with the motor box wheel; check the encoder disc is close to but not touching the circuit; check the motor wire is free [23] (fascicoli 03, 16).
- **If no cause is found:** not stated in the fascicoli.

## Symptom: head does not turn left and right

- **Phase in which it manifests:** SOUND FOLLOWER.
- **Plausible causes according to the fascicoli:** the head is not straight (remove the screws and repeat the positioning); the encoder disc is touching the circuit; the motor wire is not free [23] (fascicolo 16).
- **Checks in order:** check the head is straight; check the white toothed wheel meshes with the motor box wheel; check the encoder disc is close to but not touching the circuit; check the motor wire is free [23] (fascicolo 16).
- **If no cause is found:** not stated in the fascicoli.

## Symptom: yellow "eye" LEDs flash during initialisation

- **Phase in which it manifests:** SOUND FOLLOWER.
- **Plausible causes according to the fascicoli:** an error in the up/down movement was detected [23] (fascicolo 16).
- **Checks in order:** repeat the checks for head tilt (belt, gears, alignment, encoder disc) [23] (fascicoli 03, 16).
- **If no cause is found:** not stated in the fascicoli.

## Symptom: red "eye" LEDs flash during initialisation

- **Phase in which it manifests:** SOUND FOLLOWER.
- **Plausible causes according to the fascicoli:** an error in the left/right movement was detected [23] (fascicolo 16).
- **Checks in order:** repeat the checks for head pan (alignment, encoder disc, motor wire) [23] (fascicolo 16).
- **If no cause is found:** not stated in the fascicoli.

## Symptom: touch on the head produces no reaction

- **Phase in which it manifests:** ASSEMBLAGGIO DELLA TESTA.
- **Plausible causes according to the fascicoli:** the sensor needs 10-15 seconds to calibrate after power is applied; if it is touched during that period it will not work; the connector protrusions may not have been aligned with the slots before pressing [23] (fascicolo 06).
- **Checks in order:** power the head, wait at least 10-15 seconds without touching it, then touch the top of the head with the palm; verify the connector protrusions correspond to the slots [23] (fascicolo 06).
- **Expected result if working:** the "eye" and "ear" LEDs flash and the head tilts forward; touching again returns it to the initial position [23] (fascicolo 06).
- **If no cause is found:** not stated in the fascicoli.

## Symptom: robot does not react to sound

- **Phase in which it manifests:** SOUND FOLLOWER.
- **Plausible causes according to the fascicoli:** the microphones or LED circuits may be mispositioned or their cables misoriented; sound coming from behind the robot is not reacted to [23] (fascicoli 05, 16).
- **Checks in order:** check the microphones and LED circuits are in the positions shown with cables oriented correctly; test with a sharp sound from the front, centre-right, right, left and centre-left directions [23] (fascicoli 05, 16).
- **If no cause is found:** not stated in the fascicoli.

## Symptom: voice recognition does not work or the robot stays locked

- **Phase in which it manifests:** MOTHERBOARD-VOICE.
- **Plausible causes according to the fascicoli:** recognition is speaker-independent, so any person should be able to command the robot; if a biometric password has been set, the robot will not respond to "stranger" users until it is reactivated by the person who set the password [23] (fascicolo 14).
- **Checks in order:** verify no biometric password is active, or reactivate using the voice of the person who set it [23] (fascicolo 14).
- **If no cause is found:** not stated in the fascicoli.

## Symptom: Bluetooth link cannot be established

- **Phase in which it manifests:** LOCOMOZIONE-BLUETOOTH.
- **Plausible causes according to the fascicoli:** the module is class 2; in open field a link between two class 2 devices can be established at about thirty metres, and the actual range and link quality depend on obstacles, electromagnetic interference and the counterpart device [23] (fascicolo 14).
- **Checks in order:** reduce the distance, remove obstacles, reduce interference, try a different counterpart device [23] (fascicolo 14).
- **If no cause is found:** not stated in the fascicoli.

## Symptom: camera or vision functions do not work

- **Phase in which it manifests:** LOCOMOZIONE-BRAIN & VISION.
- **Plausible causes according to the fascicoli:** the Brain & Vision module is directly connected to the CMOS camera and processes the images; the module is necessary for advanced programming [23] (fascicolo 14).
- **Checks in order:** verify the module and the camera are connected; verify the software that uses the module is running [23] (fascicolo 14).
- **If no cause is found:** not stated in the fascicoli.

## Symptom: ultrasonic obstacle detection does not work

- **Phase in which it manifests:** LOCOMOZIONE-NAVIGAZIONE.
- **Plausible causes according to the fascicoli:** the base controller directly supervises the five ultrasonic sensors (two transmitters and three receivers) and makes their information available on the communication bus [23] (fascicolo 14).
- **Checks in order:** not stated in the fascicoli.
- **If no cause is found:** not stated in the fascicoli.

## Symptom: arm tools, position lights or temperature sensor do not work

- **Phase in which it manifests:** BRACCIA E HAND TOOL.
- **Plausible causes according to the fascicoli:** the arms controller manages the arm motors and their encoders, the temperature sensor, the position lights, any tools connected to the arms, and the general-purpose inputs and outputs on the breadboard mounted above the pouch [23] (fascicolo 14).
- **Checks in order:** not stated in the fascicoli.
- **If no cause is found:** not stated in the fascicoli.

## Community fixes and modifications (level L4)

All entries below are third-party reports. They are not reproduced or verified by us.

- **LiPo battery upgrade** (level L4, source [15]): replacement of the original cells with 6 LiPo cells of about 27 x 9 x 56 mm [fonte](measures.json#INSTRUCTABLES-IQBOT-002), a MH MINI 360 step-down converter set to 5 V [fonte](measures.json#MC68HC908AP64-001) for logic voltage, and two 1N4001 protection diodes. The buck output must be set to 5 V [fonte](measures.json#MC68HC908AP64-001) and the logic pin checked before connecting the robot's power cable. Reported by one owner; not verified by us.
- **Replacement control software** (level L4, sources [15][16]): Palingenesis published Windows PC and Android control software, plus IR remote control support, under GPL-3.0. The repository contains compiled binaries only.
- **Android compatibility** (level L4, source [15]): Sony phones were reported to have problems with the Android app.
- **Hardware modifications by Rafał Jackiewicz** (level L4, source [19]): Li-ion battery conversion, digital compass, 12 V/230 V senza fonte operation, solar panels, and an autonomous control attempt.
- **Repair videos** (level L4, source [20]): the iDroid Repair channel documents repair work on i-Droid units.

## LED test (Macro Leds)

Procedure from fascicolo 29 (p. 16), source [23]:

1. Power on the robot and wait for initialization to finish; if no error is detected, the green eye LEDs light up.
2. Press the left button; when the display shows "Macro Leds", press the right button. The procedure starts.
3. Green eye LEDs turn off, then quickly turn on again, then off.
4. Red LEDs turn on and quickly off; yellow LEDs blink in the same way.
5. Blue ear LEDs run a quick on/off sequence.
6. All LEDs stay off. The Sound Follower function (steady green eye LEDs) stays disabled until the robot is powered off and on again, or until the Sound Follower module is reset (right button while the display shows "Module Head").

Notes: LEDs are used for diagnostics and for expression/communication; the test disables Sound Follower until reset.


## Display menu (motherboard)

From fascicolo 28 (p. 15-16), source [23]:

- Three menus, navigated with the left button; the centre button moves inside a menu; the right button selects and confirms.
- Menu 1: battery state - battery logic (V), battery motors (V), temperature (Celsius).
- Low-battery alerts: "Alert - Logic Low" (electronics rail) and "Alert - Motors Low" (motor rail).
- Menu 2: LED macro test, ultrasound values (right, centre, left in cm).
- Menu 3: module list (Head, Voice, B&V, Base, Arms with firmware version where present) and module reset.
- NA is shown when a value is not available.


## Hip motor box (pelvis)

From fascicolo 29 (p. 14-15), source [23]:

- The hip motor box is one of the most complex mechanical parts of the robot and one of the most delicate points: it sits at the base of the torso where most of the robot's weight concentrates.
- The gear train has 10 elements (gears, shafts and other transmission elements, including a belt), driven by a motor that raises and lowers the lower part of the trunk.
- The parts supplied in fascicolo 29 are 5 gears and 2 shafts, numbered 1, 2, 3, 4, 5 and 7 (part 6 comes in a later fascicolo); they are set aside until the remaining elements arrive.
- Precision of the movement depends on correct initial alignment of the gears; an optical encoder verifies the movement.
