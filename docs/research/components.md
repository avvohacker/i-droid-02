---
layout: default
title: Components
---

# Components


Measures on this page: 0 with source (fonte), 5 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page lists components we could identify from RoboTech's lecture material [2][3]. It is not a complete bill of materials; the fascicoli themselves are the authoritative source for parts [6][10][11][12][13].

## Electronics modules

- Brain and Vision module (ARM9, Linux) [2][3].
- Base controller module [2][3].
- Arms controller module [2][3].
- Head controller module [2][3].
- Motherboard and display controller [3].
- Bluetooth module [3].
- Voice recognition module (Sensory RSC-4128) [2][3].
- Universal Remote Controller module [2][3].
- Hand module [3].

## Sensors

- CMOS camera SP2030x (Sino-Pro) [3] p.10.
- Ultrasonic sensors CUR10G1A-40 / CUT10G1A-40 (ChinaSound) [2] p.7.
- IR transmitter TSAL7600 (Vishay) [3] p.10.
- IR receiver TSOP32238 (Vishay) [3] p.10.
- Touch sensor [2][3].
- Temperature sensor LM35 (National) [2] p.8.
- 4 microphones senza fonte [2] p.2.
- LCD GDM1602H (Xiamen Ocular) [3] p.10.

## Actuators

- 2 front wheels with motors and encoders [2][3].
- 1 hip motor [2][3].
- 2 arm shoulder motors with encoders [2][3].
- Head pan and tilt motors with encoders [2][3].
- 1 hand motor [2][3].
- 1 passive rear wheel [2][3].

## Other

- 24 LEDs (eyes, ears, and others) [2] p.2.
- 6 additional GPIO (4 digital, 2 analog) [2] p.4 (2007 p.4 / 2008 p.8 / 2009 p.8: "6 ADDITIONAL GPIO (GENERAL PURPOSE IO 4 DIO, 2 AI)"). Conflicting reading on the hardware-architecture page: 2007 p.12 / 2008 p.16 / 2009 p.16: "GPIO (3DI,3DO,2AI)" (3 digital in, 3 digital out, 2 analog in). The slides do not agree; both readings are printed above.
- Breadboard area for user circuits [2][3].

## Mechanical

- Weight: 2 kg senza fonte [2] p.6. Height: not stated in the slides we hold. (Commit 7408341 printed "Height about 40-41 cm senza fonte, weight about 2-3 kg senza fonte senza fonte"; the slides give only "Weight: 2 Kg senza fonte senza fonte" and no height.)
- Head pan: 13 positions; head tilt: 5 positions [2] p.6.
- Arms: 16 positions [2] p.6.
- Hand: 2 positions [2] p.5 (2007 p.5 / 2008 p.9 / 2009 p.9: "HAND: 2 positions"). Conflicting reading on the Technical Specifications page: 2007 p.6 / 2008 p.11 / 2009 p.11: "1 dof hand". Hip: 2 positions [2] p.5 (2007 p.5 / 2008 p.9 / 2009 p.9: "HIP: 2 positions"). Conflicting reading on the Technical Specifications page: 2007 p.6 / 2008 p.11 / 2009 p.11: "1 actuated hip joint". The slides do not agree; both readings are printed above.

## What we do not know

- Exact part numbers for motors and encoders [2][3].
- Full mechanical drawings or CAD models.
- Complete bill of materials per fascicolo.
