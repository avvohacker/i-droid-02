---
layout: default
title: Hardware
---

# Hardware


Measures on this page: 11 with source (fonte), 3 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Sources: RoboTech lecture slides [2][3][4] and RoboTech presentation [1].

## Distributed control

I-Droid 01 uses distributed control across 9 microcontrollers [2][3]:

- Head / Sound Follower: Freescale MC68HC908AP8 (20 MHz senza fonte, 8 KB [fonte](../measures.json#F14-001)) [2][3].
- Motherboard: Freescale MC68HC908AP8 (20 MHz senza fonte, 8 KB [fonte](../measures.json#F14-001)) [2][3].
- Voice: Sensory RSC-4128, 1 MB [fonte](../measures.json#F14-005) Flash, simultaneous read/write [2][3].
- Bluetooth: National LMX9830A [2][3].
- Brain and Vision: Freescale MC9328MXL, ARM9, 150 MHz [fonte](../measures.json#F14-006), 16 MB [fonte](../measures.json#F14-007) Flash, 16 MB [fonte](../measures.json#F14-007) SDRAM; operating system Embedded Linux 2.4 with C compiler (Tiny C) on board [2][3].
- Base: Freescale MC9S08GT16 [2][3].
- Arms: Freescale MC68HC908AP8 [2][3].
- Hand: Freescale MC68HC908AP8 [2][3].
- Universal Remote Controller: Freescale QG8 [2][3] (also listed as QG4 for the hand in one slide set [3]).

## Buses and interfaces

- I2C bus between modules [2][3].
- RS-232 [2][3].
- Bluetooth 2.0 module [3].
- USB (device) [3].
- 1 analog output (Brain and Vision module): PWM, 8 kHz senza fonte low-pass [3].
- 2 analog inputs (Arms module) [3].
- 4 digital input/output (Arms module) [3].
- 6 additional GPIO: 4 digital I/O, 2 analog inputs [2][3].
- "Breadboard" area for user custom circuits [2][3].

## Sensors and actuators (component-level)

- CMOS camera: Sino-Pro SP2030x, RGB, 0.3 MP, max 640x480, standard 160x120 [2][3].
- Ultrasonic sensors: ChinaSound CUR10G1A-40 (transmitter) and CUT10G1A-40 (receiver), 2 transmitters [fonte](../measures.json#F14-015) and 3 receivers [fonte](../measures.json#F11-003) [2][3].
- IR transmitter: Vishay TSAL7600 [2][3].
- IR receiver: Vishay TSOP32238 [2][3].
- Temperature sensor: National LM35 [2][3].
- Microphones: 4 in total, 3 for the Sound Follower module in the head and 1 for the Voice module [23][2][3]. The fascicoli give the functional split; the slide count of 4 agrees.
- LCD: Xiamen Ocular GDM1602H [2][3].
- Motors and encoders: not specified by part number in the sources read [2][3].

## Power

- Cells: fascicolo 14 states 'otto pile di tipo AA' [23]; RoboTech's lecture slides [2][3] state 8 AAA cells, 1.5 V [fonte](../measures.json#F06-004) each, giving 4.5 V [fonte](../measures.json#F23-002) for electronics, 7.5 V [fonte](../measures.json#F23-003) for motors and about 4 hours autonomy. The two levels disagreed on the cell size; the disagreement is resolved in favour of AA by direct owner observation (L0, source [24]). Level L2's value is retained as RoboTech's data.
- Community upgrade to LiPo cells has been reported (see [known-issues.md](known-issues.html)) [15].

## What we do not know

- No full schematic or board layout has been found in the sources read.
- Component part numbers for motors and encoders are not given in the lecture slides [2][3].
- We have not measured any voltage rail or signal on a real unit.
