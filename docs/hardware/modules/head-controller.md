---
layout: default
title: Head Controller (Sound Follower)
---

# Head Controller (Sound Follower)


Measures on this page: 42 with source (fonte), 1 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Processes the signals from three microphones placed inside the "eyes" and in the rear of the head, to determine the direction of a sound [23] (fascicolo 14, p. 12).
- Manages both degrees of mobility of the head: pan (left/right rotation) and tilt (up/down rotation) [23] (fascicolo 14, p. 12).
- Uses the optical encoders connected to the two head motors to coordinate head movement and reach the desired position at any time [23] (fascicolo 14, p. 12).
- Receives the touch sensor on the top of the head and forwards the information to all other modules over the bus, in particular to the Brain & Vision module, which implements the neural network that manages the robot's "personality" [23] (fascicolo 14, p. 12).
- Controls all coloured LEDs of the "eyes" and "ears", making them usable by all other modules connected to the bus [23] (fascicolo 14, p. 12).

## Electronics

- Microcontroller: 8-bit, 8 KB [fonte](../../measures.json#F14-001) Flash, 1 KB [fonte](../../measures.json#F14-002) RAM [23] (fascicolo 14, p. 12).

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- Freescale MC68HC908AP8 microcontroller. Function: 8-bit MCU with 8 KB [fonte](../../measures.json#F14-001) flash and 20 MHz senza fonte clock (slide); processes the three microphone signals for sound direction, manages pan and tilt motors and their encoders, the touch sensor, and the eye and ear LEDs (function stated in fascicolo 14, p. 12, level L1). Datasheet: public, NXP MC68HC908AP family Rev. 4 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC68HC908AP64.pdf; official product page http://web.archive.org/web/20260717110705/https://www.nxp.com/products/HC08AP (archived), HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20240915180858/https://www.nxp.com/docs/en/data-sheet/MC68HC908AP64.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: 5 V [fonte](../../measures.json#MC68HC908AP64-001) I/O, on-chip regulator with 100 nF [fonte](../../measures.json#MC68HC908AP64-003) bypass. Status: legacy 8-bit MCU. Functional substitute criterion: as for the Arms controller.
- Vishay TSAL7600 infrared emitter and TSOP32238 infrared receiver. Function: not stated in the slides (listed among the sensors without a module assignment). Datasheet: TSAL7600 public but obsolete (Vishay, Rev. 1.9, mirror: https://media.digikey.com/pdf/Data%20Sheets/Vishay%20Semiconductors/TSAL7600.pdf; original URL http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf (archived) returned HTTP 404 on 2026-12-07); TSOP32238 public (Vishay, https://www.vishay.com/docs/82489/tsop322.pdf). Restoration data: TSAL7600 is a 940 nm [fonte](../../measures.json#TSAL6400-001) GaAlAs IR LED, 100 mA [fonte](../../measures.json#TSAL6400-003) forward current, 5 V [fonte](../../measures.json#MC68HC908AP64-001) reverse, T-1 3/4 package; TSOP32238 is a 38 kHz [fonte](../../measures.json#TSOP32238-004) IR receiver module, 6.0 x 6.95 x 5.6 mm [fonte](../../measures.json#TSOP32238-003). Status: TSAL7600 obsolete, available substitutes such as TSAL6400; TSOP32238 current. Functional substitute criterion: 940 nm [fonte](../../measures.json#TSAL6400-001) IR emitter with similar radiant intensity and forward current, and a 38 kHz [fonte](../../measures.json#TSOP32238-004) IR receiver module with matching pinout and supply voltage.

## Imported values (datasheet sources)

- MC68HC908AP8 (scheda MC68HC908AP64, p. 297): 5 V [fonte](../../measures.json#MC68HC908AP64-001) I/O; on-chip regulator 2.5 V [fonte](../../measures.json#MC68HC908AP64-002) (p. 27); 100 nF [fonte](../../measures.json#MC68HC908AP64-003) bypass.
- TSAL7600 (scheda TSAL7600, p. 1): 940 nm [fonte](../../measures.json#TSAL6400-001); reverse voltage 5 V [fonte](../../measures.json#MC68HC908AP64-001) (max); forward current 100 mA [fonte](../../measures.json#TSAL6400-003) (max); peak forward 200 mA [fonte](../../measures.json#TSAL6400-004); surge 1.5 A; power dissipation 160 mW [fonte](../../measures.json#TSAL6400-006); operating -40 to 85 C [fonte](../../measures.json#LMX9830-005); storage -40 to 100 C [fonte](../../measures.json#TSAL6400-008); soldering 260 C [fonte](../../measures.json#TSAL6400-009); thermal resistance 230 K/W [fonte](../../measures.json#TSAL6400-010); radiant intensity 25 mW/sr [fonte](../../measures.json#TSAL7600-011) (typical); angle 30 deg [fonte](../../measures.json#TSAL7600-012).
- TSOP32238 (scheda TSOP32238, p. 2): supply 2.0-5.5 V; supply current 0.35 mA [fonte](../../measures.json#TSOP32238-002) (typical); dimensions 6.0 x 6.95 x 5.6 mm [fonte](../../measures.json#TSOP32238-003); carrier 38 kHz [fonte](../../measures.json#TSOP32238-004); operating -25 to 85 C [fonte](../../measures.json#TSOP32238-005).
- TSAL6400 (scheda TSAL6400, p. 1): 940 nm [fonte](../../measures.json#TSAL6400-001); reverse voltage 5 V [fonte](../../measures.json#MC68HC908AP64-001) (max); forward current 100 mA [fonte](../../measures.json#TSAL6400-003) (max); peak forward 200 mA [fonte](../../measures.json#TSAL6400-004); surge 1.5 A; power dissipation 160 mW [fonte](../../measures.json#TSAL6400-006); operating -40 to 85 C [fonte](../../measures.json#LMX9830-005); storage -40 to 100 C [fonte](../../measures.json#TSAL6400-008); soldering 260 C [fonte](../../measures.json#TSAL6400-009); thermal resistance 230 K/W [fonte](../../measures.json#TSAL6400-010); radiant intensity 50 mW/sr [fonte](../../measures.json#TSAL6400-011) (typical); angle 25 deg [fonte](../../measures.json#TSAL6400-012).

## Mounting location

- Not stated in the fascicoli. The module is called the head controller, but its physical mounting position is not described [23].

## Connections, power and signals

- Connected to the other modules through the communication bus (RoboTech slides [2][3]).
- Connected to the three microphones, the two head motors and their optical encoders, the touch sensor, and the "eye" and "ear" LEDs (RoboTech slides [2][3]).
- Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].

## Fascicoli in which it appears

02, 04, 05, 07, 08, 09, 10, 14, 16, 17, 23, 24, 26, 27, 30, 33, 42, 45, 51, 53, 54, 67 (source [23]).
