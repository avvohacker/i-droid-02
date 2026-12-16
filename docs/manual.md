---
layout: default
title: Manual
---

# Manual for the i-Droid 01


Measures on this page: 35 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Last updated: 2026-12-06.

This manual is for a person who has the robot on the bench and does not have the 75 fascicoli (75-issues reading). It puts the corpus in reading order. It adds no new data: every number, voltage, part name and procedure comes from the corpus, and each technical statement carries its source level.

Source levels used in this manual:

- L1: the De Agostini fascicoli (source [23]).
- L2: RoboTech lecture slides (sources [2][3]).
- M: a measurement recorded in `measurements/values.yaml`.
- G: a gap recorded in `gaps.md`.

Where a fact is not known, the text says so in place and points to the gap. Nothing is guessed.

## 1. What the unit is

The i-Droid 01 is an educational robot published by De Agostini in 75 fascicoli (75-issues reading) (L1). It is a mobile, talking robot with a head, arms, wheels, a camera and a microphone array. The corpus covers 75 of the 75 fascicoli. Fascicoli 15, 28 and 29 were not hosted at the time of the first harvest; they are now held under sources/scans/ (G).

The robot carries 4 microphones [fonte](measures.json#ADRIROBOT-002): 3 for the Sound Follower module in the head and 1 for the Voice module (L1 and L2 agree on the count of 4).

The robot has seven electronic modules: Brain & Vision, Bluetooth, Voice, Arms controller, Base controller, Head controller (Sound Follower), Motherboard (L1, fascicolo 14).

## 2. What you need before starting

Work area and tools:

- A work area of about 1 m [fonte](measures.json#F01-002) x 0.5 m [fonte](measures.json#F01-003), as the original manual recommends (L1, source [10]).
- Screwdrivers and tweezers, listed among the tools in each fascicolo's "COSA TI SERVE" (the 'what you need' section of each fascicolo) (L1, source [23]).
- A multimeter for checking battery and pouch voltages (L1, fascicolo 23).
- The parts bags for the phase, taken from `research/bom.md`, filtering the bill of materials by the phase name as the assembly index states.
- Three 1.5 V [fonte](measures.json#F06-004) AA cells for the temporary battery box used in the head test; these are not supplied with the kit (L1, fascicolo 06).
- A temporary battery box for the head test, used with the three AA cells above (L1, fascicolo 06).

Power, before you open the box:

- The cell size was a declared disagreement between sources: L1 states 8 AA [fonte](measures.json#F11-004) cells (fascicolo 14), L2 states 8 AAA cells (RoboTech slides). Resolved in favour of L1 by direct owner observation (L0, source [24], 2026-12-06); L2's value is retained as RoboTech's data. (G).
- With disposable AA cells the three-cell group reads about 4.5 V [fonte](measures.json#F23-002) and the five-cell group about 7.5 V [fonte](measures.json#F23-003) at the battery compartment plates (L1, fascicolo 23).
- At the three-pin pouch connector, pin 1 is ground, pin 2 about 4.5 V [fonte](measures.json#F23-002), pin 3 about 7.5 V [fonte](measures.json#F23-003) (L1, fascicolo 23).

## 3. Assembly sequence

Work through the 12 phases in the order printed on the fascicoli. The full sequence, with the parts needed for each phase and the check to perform before moving on, is in `assembly.html`. The assembly index groups the 75 fascicoli (75-issues reading) by the phase heading printed on their first page.

Issues 15, 28 and 29 are not hosted, so their position in the sequence is unknown and no step has been invented for them (G).

## 4. Modules, one by one

Each block below states what the module does, where it is, its connections and power, its documented failure modes, and its identified components. Fields that the corpus does not document say "not documented".

### Brain & Vision

- Function: manages the behaviour of I-Droid and its "emotional system" through a software neural network that evolves over time based on sensory inputs; directly connected to the CMOS camera, from which it receives and processes images and can recognise the presence and movement of faces, hands or other coloured objects; necessary for advanced programming (L1, fascicolo 14).
- Microprocessor: Freescale DragonBall i.MXL at 150 MHz [fonte](measures.json#F14-006), with 16 MB [fonte](measures.json#F14-007) Flash and 16 MB [fonte](measures.json#F14-007) RAM; operating system embedded Linux, kernel 2.4 with specific extensions (L1, fascicolo 14).
- Camera: CMOS; the fascicolo does not state the part number (L1); the Sino-Pro SP2030x designation comes from L2 (L2).
- Mounting location: not documented (G).
- Connections and power: directly connected to the CMOS camera; other connections, supply voltage and signal levels not documented by the constructor; level L2 restoration data on the module page: supply and I/O voltages for the i.MXL, plus a functional-substitute criterion for the CMOS sensor (G).
- Documented failure modes: if camera or vision functions do not work, verify the module and the camera are connected and that the software using the module is running (L1, fascicolo 14).
- Identified components (L2): Freescale MC9328MXL (i.MXL), public datasheet (NXP); CMOS image sensor Sino-Pro SP2030x / Pixel Plus P02030NC, no public datasheet found (L2, modules index).
- Fascicoli: 09, 14, 17, 25, 26, 33, 42, 43, 44, 45, 46, 47, 50, 51, 52, 53, 54, 55, 57, 66, 67, 68, 70 (L1).

### Bluetooth

- Function: allows the robot to communicate wirelessly with devices such as mobile phones, PDAs and compatible personal computers; core chip compatible with Bluetooth 1.2 Core Specification; class 2 device, intermediate power class; in practice a link between two class 2 devices in open field can be established at about thirty metres, and the actual range and link quality depend on obstacles, electromagnetic interference and the counterpart device (L1, fascicolo 14).
- Electronics: not stated in the fascicoli beyond compatibility and class information (L1).
- Mounting location: not documented (G).
- Connections and power: not documented by the constructor; level L2 restoration data on the module page: supply voltage, package size and temperature range for the LMX9830 (G).
- Documented failure modes: if a Bluetooth link cannot be established, reduce distance, remove obstacles, reduce interference, try a different counterpart device (L1, fascicolo 14).
- Identified components (L2): National Semiconductor / Texas Instruments LMX9830 Bluetooth serial-port module, public datasheet (TI) (L2, modules index).
- Fascicoli: 09, 14, 24, 25, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 45, 50, 51, 54, 55, 59, 66, 67, 68, 71, 72, 75 (L1).

### Voice

- Function: voice recognition, speech synthesis, and recording and playback of sound messages; voice recognition is speaker-independent; a biometric password can be configured so the robot does not respond to "stranger" users until reactivated by the person who set it (speaker verification); functions available to other modules through the bus (L1, fascicolo 14).
- Electronics: based on a microcontroller specific to voice applications and an external 1 MB [fonte](measures.json#F14-005) Flash memory (L1, fascicolo 14).
- Mounting location: not documented (G).
- Connections and power: connected to other modules through the bus; microphone and speaker connections named (microphone in issue 27, speaker in issue 25) but pinout and signal levels not documented by the constructor; level L2 restoration data on the module page: supply voltage, current draw and clock data for the RSC-4128 (G).
- Documented failure modes: if voice recognition does not work or the robot stays locked, verify no biometric password is active, or reactivate using the voice of the person who set it (L1, fascicolo 14).
- Identified components (L2): Sensory RSC-4128 speech-recognition processor, public datasheet via third-party archive (L2, modules index).
- Fascicoli: 09, 14, 17, 20, 25, 26, 27, 33, 34, 42, 45, 50, 51, 54, 59, 67, 68, 70, 71, 72, 75 (L1).

### Arms controller

- Function: manages arm motors and their optical encoders; controls temperature sensor, position lights, tools connected to the arms, and general-purpose inputs and outputs on the breadboard above the pouch (L1, fascicolo 14).
- Electronics: 8-bit microcontroller, 8 KB [fonte](measures.json#F14-001) Flash, 1 KB [fonte](measures.json#F14-002) RAM (L1, fascicolo 14).
- Mounting location: the breadboard it manages is mounted above the pouch (marsupio); the mounting position of the board itself is not documented (L1, fascicolo 14).
- Connections and power: connected to arm motors and encoders, temperature sensor, position lights, arm tools and breadboard I/O; supply voltage, pinout and signal levels not documented by the constructor; level L2 restoration data on the module page: supply voltage and bypass for the MCU, and supply and output data for the LM35 (G).
- Documented failure modes: if arm tools, position lights or temperature sensor do not work, not documented in the fascicoli (G).
- Identified components (L2): Freescale MC68HC908AP8, public datasheet (NXP); National / Texas Instruments LM35 temperature sensor, public datasheet (TI, active) (L2, modules index).
- Fascicoli: 09, 14, 26, 27, 44, 54, 59, 64, 66, 67, 68, 69, 70, 72, 73, 75 (L1).

### Base controller

- Function: manages the two wheel motors and their optical encoders; manages the motor that allows the robot to "stand up and sit down"; directly supervises five ultrasonic sensors (two transmitters and three receivers) and makes their information available on the bus (L1, fascicolo 14).
- Electronics: 8-bit microcontroller, 16 KB [fonte](measures.json#F14-009) Flash, 1 KB [fonte](measures.json#F14-002) RAM (L1, fascicolo 14).
- Mounting location: not documented (G).
- Connections and power: connected to wheel motors and encoders, sit/stand motor and five ultrasonic sensors; information from sensors available on the bus; supply voltage, pinout and signal levels not documented by the constructor; level L2 restoration data on the module page: supply voltage for the MCU, and size, range, beam and frequency for the ultrasonic pair (G).
- Documented failure modes: if ultrasonic obstacle detection does not work, not documented in the fascicoli (G).
- Identified components (L2): Freescale MC9S08GT16, public datasheet (NXP); ChinaSound CUR10G1A-40 (receiver) and CUT10G1A-40 (transmitter) ultrasonic pair, no public datasheet found (L2, modules index).
- Fascicoli: 09, 14 (L1).

### Head controller (Sound Follower)

- Function: processes signals from three microphones placed inside the "eyes" and in the rear of the head to determine sound direction; manages pan and tilt; uses optical encoders on the two head motors; receives the touch sensor and forwards it over the bus; controls all coloured LEDs of the "eyes" and "ears" (L1, fascicolo 14).
- Electronics: 8-bit microcontroller, 8 KB [fonte](measures.json#F14-001) Flash, 1 KB [fonte](measures.json#F14-002) RAM (L1, fascicolo 14).
- Mounting location: not documented (G).
- Connections and power: connected to other modules through the bus; connected to three microphones, two head motors and their encoders, touch sensor, eye and ear LEDs; supply voltage, pinout and signal levels not documented by the constructor; level L2 restoration data on the module page: supply voltage for the MCU, and wavelength, current and package data for the IR emitter and receiver (G).
- Documented failure modes: if the head does not tilt up and down, check the belt moves freely and is firmly connected, gears are in position, head is straight, white toothed wheel meshes with the motor box wheel, encoder disc is close but not touching the circuit, motor wire is free (L1, fascicoli 03, 16); if the head does not turn left and right, check head alignment, encoder disc, motor wire (L1, fascicolo 16); if touch on the head produces no reaction, wait 10-15 seconds after power before touching, verify connector protrusions align with slots (L1, fascicolo 06); if sound produces no reaction, check microphones and LED circuits are positioned correctly with cables oriented as shown, test with sharp sounds from front, centre-right, right, left and centre-left (L1, fascicoli 05, 16).
- Identified components (L2): Freescale MC68HC908AP8, public datasheet (NXP); Vishay TSAL7600 IR emitter, public datasheet (Vishay), obsolete; Vishay TSOP32238 IR receiver, public datasheet (Vishay) (L2, modules index).
- Fascicoli: 02, 04, 05, 07, 08, 09, 10, 14, 16, 17, 23, 24, 26, 27, 30, 33, 42, 45, 51, 53, 54, 67 (L1).

### Motherboard

- Function: supplies the correct voltage to all other modules; monitors battery voltage of both motor and electronics batteries and makes that information available over the bus; manages the alphanumeric display and the three-button keypad on the front of the body (L1, fascicolo 14).
- Electronics: 8-bit microcontroller, 8 KB [fonte](measures.json#F14-001) Flash, 1 KB [fonte](measures.json#F14-002) RAM (L1, fascicolo 14).
- Mounting location: not documented (G).
- Connections and power: connected to all other modules over the bus; connected to battery packs, display and keypad; supply voltage, pinout and signal levels not documented by the constructor; level L2 restoration data on the module page: supply voltage and bypass for the MCU; none for the LCD module (no public datasheet) (G).
- Documented failure modes: if the robot does not power on, check batteries inserted with correct polarity, switch in ON position, poor contact between battery compartment plates and pouch elements; measure three-cell plate (about 4.5 V [fonte](measures.json#F23-002)), five-cell plate (about 7.5 V [fonte](measures.json#F23-003)), three pouch pins (pin 1 ground, pin 2 about 4.5 V [fonte](measures.json#F23-002), pin 3 about 7.5 V [fonte](measures.json#F23-003)); if a pin reads zero while compartment voltages are correct, check contact and re-measure with switch ON (L1, fascicolo 23).
- Identified components (L2): Freescale MC68HC908AP8, public datasheet (NXP); Xiamen Ocular GDM1602H 16x2 character LCD, no public datasheet found (L2, modules index).
- Fascicoli: 09, 14, 17, 20, 24, 25, 26, 27, 33, 34, 42, 45, 50, 52, 53, 54, 60, 66, 67, 68, 72 (L1).

Across the seven modules, 13 component-module pairs are identified at level L2; 10 have a public datasheet and 3 do not (CMOS image sensor designations, ultrasonic pair, LCD module) (L2, modules index).

## 5. Power and verification

The Motherboard supplies all modules from the 7.5 V [fonte](measures.json#F23-003) and 4.5 V [fonte](measures.json#F23-002) rails (L1, fascicolo 14); the level L2 bus description also shows a 3 V [fonte](measures.json#F06-004) line (L2). No declared value exists for the regulated rails; record the observed value and compare it with the battery group voltages (M2). Bus voltages under load are likewise undocumented (M3).

Touch sensor function is verified with 3 AA [fonte](measures.json#F06-004) cells in the temporary battery box: the eye and ear LEDs flash and the head tilts forward (L1, fascicolo 06).

The Sound Follower initialisation sequence, with 8 AA [fonte](measures.json#F11-004) cells in the pouch, moves the head up and down to the limit and back to a middle position, then turns left to the limit and back to centre, with green eye LEDs on; yellow LEDs flash on an up/down error, red LEDs on a left/right error (L1, fascicolo 16).

## 6. Commissioning

Before applying power, verify continuity on every connection not covered above with the multimeter. The fascicoli do not give resistance or continuity values for those connections.

The measurement plan in `repairs/measurement-plan.html` lists 14 measurements (M1 to M14) that are still open; the protocol is in `measure.html`.

## 7. Troubleshooting

Each node below is a symptom described in the fascicoli. For each: the check to perform, the expected result if it works, and the next step if it does not.

1. Symptom: robot does not power on. Check: batteries inserted with correct polarity; switch in ON position; measure three-cell plate (about 4.5 V [fonte](measures.json#F23-002)) and five-cell plate (about 7.5 V [fonte](measures.json#F23-003)); measure three pouch pins (pin 1 ground, pin 2 about 4.5 V [fonte](measures.json#F23-002), pin 3 about 7.5 V [fonte](measures.json#F23-003)); if a pin reads zero while compartment voltages are correct, check contact between plates and pouch elements and re-measure with switch ON. Expected: voltages as above. Next: if no cause is found, not documented (L1, fascicolo 23).

2. Symptom: head does not tilt up and down. Check: belt moves freely and is firmly connected; gears in the positions shown; head straight and white toothed wheel meshes with motor box wheel; encoder disc close but not touching the circuit; motor wire free. Expected: belt moves freely and connects firmly; gears in position. Next: if no cause is found, not documented (L1, fascicoli 03, 16).

3. Symptom: head does not turn left and right. Check: head straight; white toothed wheel meshes with motor box wheel; encoder disc close but not touching the circuit; motor wire free. Expected: as above. Next: if no cause is found, not documented (L1, fascicolo 16).

4. Symptom: yellow "eye" LEDs flash during initialisation. Check: repeat the checks for head tilt (belt, gears, alignment, encoder disc). Expected: initialisation completes without yellow flash. Next: if no cause is found, not documented (L1, fascicoli 03, 16).

5. Symptom: red "eye" LEDs flash during initialisation. Check: repeat the checks for head pan (alignment, encoder disc, motor wire). Expected: initialisation completes without red flash. Next: if no cause is found, not documented (L1, fascicolo 16).

6. Symptom: touch on the head produces no reaction. Check: power the head through the temporary battery box with 3 AA [fonte](measures.json#F06-004) cells, as in fascicolo 06; wait at least 10-15 seconds without touching it, then touch the top of the head with the palm; verify connector protrusions correspond to the slots. Expected: "eye" and "ear" LEDs flash and the head tilts forward; touching again returns it to the initial position. Next: if no cause is found, not documented (L1, fascicolo 06).

7. Symptom: robot does not react to sound. Check: microphones and LED circuits in the positions shown with cables oriented correctly; test with a sharp sound from front, centre-right, right, left and centre-left. Expected: robot reacts to sound from the front directions. Next: if no cause is found, not documented; sound from behind the robot is not reacted to (L1, fascicoli 05, 16).

8. Symptom: voice recognition does not work or the robot stays locked. Check: verify no biometric password is active, or reactivate using the voice of the person who set it. Expected: robot responds to any person. Next: if no cause is found, not documented (L1, fascicolo 14).

9. Symptom: Bluetooth link cannot be established. Check: reduce distance, remove obstacles, reduce interference, try a different counterpart device. Expected: link established at about thirty metres in open field between two class 2 devices. Next: if no cause is found, not documented (L1, fascicolo 14).

10. Symptom: camera or vision functions do not work. Check: verify the module and the camera are connected; verify the software that uses the module is running. Expected: camera provides images to the module. Next: if no cause is found, not documented (L1, fascicolo 14).

11. Symptom: ultrasonic obstacle detection does not work. Check: not documented. Expected: not documented. Next: not documented (L1, fascicolo 14).

12. Symptom: arm tools, position lights or temperature sensor do not work. Check: not documented. Expected: not documented. Next: not documented (L1, fascicolo 14).

Further fault-finding notes are in `troubleshooting.html`.

## 8. What we do not know

- Fascicoli 15, 28 and 29 are not hosted; their subjects and component lists are unknown (G).
- Issues 54 and 55 are testing and software fascicoli with no component list (G).
- The cell size (AA vs AAA) was a declared disagreement between sources, resolved in favour of AA by direct owner observation (L0, source [24]); L2's AAA value is retained as RoboTech's data (G).
- No fascicolo states a manufacturer part number for any motor, encoder, gear or sensor (G).
- 345 gaps are open in total: 300 part numbers not stated, 5 components without a public datasheet, 24 empty fields in module cards, 14 measurements not yet performed, 3 fascicoli not hosted, 5 dead or blocked links (see `gaps.html`).
- 24 measurements are still open (see `measure.html`).
- The regulated bus rail voltages have no declared value (M2, M3).
- Mounting locations are not documented for six of the seven modules; only the arms controller breadboard is placed, above the pouch (G).
- Power supply voltages, pinouts and signal levels are not documented for every module except where L2 gives restoration data (G).
- We have no failure statistics and no repair manual; we have not verified any reported fix on hardware (L4).

This manual introduces no values, voltages or part numbers that are not already in the corpus.
PY
