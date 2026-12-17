---
layout: default
title: Head Controller (Sound Follower)
---

# Head Controller (Sound Follower)


Measures on this page: 49 with source (fonte), 4 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Processes the signals from three microphones placed inside the "eyes" and in the rear of the head, to determine the direction of a sound [23] (fascicolo 14, p. 12).
- The Sound Follower board carries 15 connectors: 14 used, 1 (marked BUS) left free for a later phase [23] (fascicolo 15, p. 9).
- Manages both degrees of mobility of the head: pan (left/right rotation) and tilt (up/down rotation) [23] (fascicolo 14, p. 12).
- Uses the optical encoders connected to the two head motors to coordinate head movement and reach the desired position at any time [23] (fascicolo 14, p. 12).
- Receives the touch sensor on the top of the head and forwards the information to all other modules over the bus, in particular to the Brain & Vision module, which implements the neural network that manages the robot's "personality" [23] (fascicolo 14, p. 12).
- Controls all coloured LEDs of the "eyes" and "ears", making them usable by all other modules connected to the bus [23] (fascicolo 14, p. 12).

## Electronics

- Microcontroller: 8-bit, 8 KB [fonte](../../measures.json#F14-001) Flash, 1 KB [fonte](../../measures.json#F14-002) RAM [23] (fascicolo 14, p. 12).

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- Freescale MC68HC908AP8 microcontroller. Function: 8-bit MCU with 8 KB [fonte](../../measures.json#F14-001) flash and 20 MHz [fonte](../../measures.json#MC68HC908AP64-019) clock (slide); processes the three microphone signals for sound direction, manages pan and tilt motors and their encoders, the touch sensor, and the eye and ear LEDs (function stated in fascicolo 14, p. 12, level L1). Datasheet: public, NXP MC68HC908AP family Rev. 4 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC68HC908AP64.pdf; official product page http://web.archive.org/web/20260717110705/https://www.nxp.com/products/HC08AP (archived), HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20240915180858/https://www.nxp.com/docs/en/data-sheet/MC68HC908AP64.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: 5 V [fonte](../../measures.json#MC68HC908AP64-001) I/O, on-chip regulator with 100 nF [fonte](../../measures.json#MC68HC908AP64-003) bypass. Status: legacy 8-bit MCU. Functional substitute criterion: as for the Arms controller.
- Vishay TSAL7600 infrared emitter and TSOP32238 infrared receiver. Function: not stated in the slides (listed among the sensors without a module assignment). Datasheet: TSAL7600 public but obsolete (Vishay, Rev. 1.9, mirror: https://media.digikey.com/pdf/Data%20Sheets/Vishay%20Semiconductors/TSAL7600.pdf; original URL http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf (archived) returned HTTP 404 on 2026-12-07); TSOP32238 public (Vishay, https://www.vishay.com/docs/82489/tsop322.pdf). Restoration data: TSAL7600 is a 940 nm [fonte](../../measures.json#TSAL7600-001) GaAlAs IR LED, 100 mA [fonte](../../measures.json#TSAL7600-003) forward current, 5 V [fonte](../../measures.json#TSAL7600-002) reverse, T-1 3/4 package; TSOP32238 is a 38 kHz [fonte](../../measures.json#TSOP32238-004) IR receiver module, 6.0 x 6.95 x 5.6 mm [fonte](../../measures.json#TSOP32238-003). Status: TSAL7600 obsolete, available substitutes such as TSAL6400; TSOP32238 current. Functional substitute criterion: 940 nm [fonte](../../measures.json#TSAL6400-001) IR emitter with similar radiant intensity and forward current, and a 38 kHz [fonte](../../measures.json#TSOP32238-004) IR receiver module with matching pinout and supply voltage.

## Imported values (datasheet sources)

- MC68HC908AP8 (scheda MC68HC908AP64, p. 297): 5 V [fonte](../../measures.json#MC68HC908AP64-001) I/O; on-chip regulator 2.5 V [fonte](../../measures.json#MC68HC908AP64-002) (p. 27); 100 nF [fonte](../../measures.json#MC68HC908AP64-003) bypass.
- TSAL7600 (scheda TSAL7600, p. 1): 940 nm [fonte](../../measures.json#TSAL7600-001); reverse voltage 5 V [fonte](../../measures.json#TSAL7600-002) (max); forward current 100 mA [fonte](../../measures.json#TSAL7600-003) (max); peak forward 200 mA [fonte](../../measures.json#TSAL7600-004); surge 1.5 A; power dissipation 160 mW [fonte](../../measures.json#TSAL7600-006); operating -40 to 85 C [fonte](../../measures.json#TSAL7600-007); storage -40 to 100 C [fonte](../../measures.json#TSAL7600-008); soldering 260 C [fonte](../../measures.json#TSAL7600-009); thermal resistance 230 K/W [fonte](../../measures.json#TSAL7600-010); radiant intensity 25 mW/sr [fonte](../../measures.json#TSAL7600-011) (typical); angle 30 deg [fonte](../../measures.json#TSAL7600-012).
- TSOP32238 (scheda TSOP32238, p. 2): supply 2.0-5.5 V; supply current 0.35 mA [fonte](../../measures.json#TSOP32238-002) (typical); dimensions 6.0 x 6.95 x 5.6 mm [fonte](../../measures.json#TSOP32238-003); carrier 38 kHz [fonte](../../measures.json#TSOP32238-004); operating -25 to 85 C [fonte](../../measures.json#TSOP32238-005).
- TSAL6400 (scheda TSAL6400, p. 1): 940 nm [fonte](../../measures.json#TSAL6400-001); reverse voltage 5 V [fonte](../../measures.json#TSAL6400-002) (max); forward current 100 mA [fonte](../../measures.json#TSAL6400-003) (max); peak forward 200 mA [fonte](../../measures.json#TSAL6400-004); surge 1.5 A; power dissipation 160 mW [fonte](../../measures.json#TSAL6400-006); operating -40 to 85 C [fonte](../../measures.json#TSAL6400-007); storage -40 to 100 C [fonte](../../measures.json#TSAL6400-008); soldering 260 C [fonte](../../measures.json#TSAL6400-009); thermal resistance 230 K/W [fonte](../../measures.json#TSAL6400-010); radiant intensity 50 mW/sr [fonte](../../measures.json#TSAL6400-011) (typical); angle 25 deg [fonte](../../measures.json#TSAL6400-012).

## Electrical characteristics for a substitute (datasheet, level L2)

MC68HC908AP8 (scheda MC68HC908AP64):

| Parameter | Value | Register entry | Page in held document |
|---|---|---|---|
| Supply voltage (operating range) | 2.7 to 5.5 V | MC68HC908AP64-005 | p. 298  [fonte] |
| I/O supply voltage (nominal) | 5 V | MC68HC908AP64-001 | p. 299  [fonte] |
| On-chip regulator output (VREG) | 2.5 V | MC68HC908AP64-002 | p. 25  [fonte] |
| Regulator bypass capacitor | 100 nF | MC68HC908AP64-003 | p. 27  [fonte] |
| Supply current, run (8 MHz), typical | 10 mA | MC68HC908AP64-006 | p. 299  [fonte] |
| Supply current, run (8 MHz), max | 20 mA | MC68HC908AP64-007 | p. 299  [fonte] |
| Supply current, wait, typical | 2.5 mA | MC68HC908AP64-008 | p. 299  [fonte] |
| Supply current, wait, max | 10 mA | MC68HC908AP64-009 | p. 299  [fonte] |
| Operating temperature range | -40 to +85 C | MC68HC908AP64-004 | p. 298  [fonte] |
| Package pin count | 42 pins | MC68HC908AP64-010 | p. 24  [fonte] |
| Flash memory | 8 KB Flash | F14-001 | fascicolo 14, p. 12  [fonte] |
| RAM | 1 KB RAM | F14-002 | fascicolo 14, p. 12  [fonte] |

TSAL7600 infrared emitter (scheda TSAL7600, p. 1):

| Parameter | Value | Register entry | Page in held document |
|---|---|---|---|
| Peak wavelength | 940 nm | TSAL7600-001 | p. 1  [fonte] |
| Reverse voltage (max) | 5 V | TSAL7600-002 | p. 1  [fonte] |
| Forward current (max) | 100 mA | TSAL7600-003 | p. 1  [fonte] |
| Peak forward current (max) | 200 mA | TSAL7600-004 | p. 1  [fonte] |
| Power dissipation (max) | 160 mW | TSAL7600-006 | p. 1  [fonte] |
| Operating temperature range | -40 to 85 C | TSAL7600-007 | p. 1  [fonte] |
| Radiant intensity (typical) | 25 mW/sr | TSAL7600-011 | p. 1  [fonte] |
| Angle of half intensity | 30 deg | TSAL7600-012 | p. 1  [fonte] |

TSOP32238 infrared receiver (scheda TSOP32238, p. 2):

| Parameter | Value | Register entry | Page in held document |
|---|---|---|---|
| Supply voltage range | 2.0-5.5 V | TSOP32238-001 | p. 1  [fonte] |
| Supply current (typical) | 0.35 mA | TSOP32238-002 | p. 3  [fonte] |
| Package dimensions (W x H x D) | 6.0 x 6.95 x 5.6 mm | TSOP32238-003 | p. 2  [fonte] |
| Carrier frequency | 38 kHz | TSOP32238-004 | p. 2  [fonte] |
| Operating temperature range | -25 to 85 C | TSOP32238-005 | p. 2  [fonte] |

Surge current, storage temperature, soldering temperature and thermal resistance for the TSAL devices are manufacturing/transient limits and are not listed here; they stay in the register.

## Imported values (noritan.org technical review, level L3)

Source: https://room.noritan.org/myrobot/015-technical.html (noritan.org, copyright 2006, [37]). Reverse-engineering analysis of the head controller board. Level L3 (community observation, not a manual scan).

- Microcontroller: Freescale MC68HC908AP8 (confirmed by noritan.org [37]).
- Analog ICs: LM324 (quad op-amp), LM358 (dual op-amp), LM339 (quad comparator) — all from ON Semiconductor [37].
- Transistors/diodes: BCV26 (PNP Darlington), BCV27 (NPN Darlington), BC846B (NPN general-purpose), BAS16 (high-speed diode) — all from Philips [37].
- Motor drive circuit: 2 motors (Tilt and Pan), each driven by 2 digital signals. Supply: 4.5 V [fonte](../../measures.json#F23-002) VDD (3 batteries [fonte](../../measures.json#F06-004)), 7.5 V [fonte](../../measures.json#F23-003) VPWR (5 batteries senza fonte). Control pins: PTD4/PTD5 (or PTD6/PTD7) per motor. Truth table: LOW/LOW = stop, HIGH/LOW = forward, LOW/HIGH = reverse, HIGH/HIGH = forbidden [37].
- LED drive: 20 LEDs total (from fascicolo 06). Head controller board has 6 transistors for eye LEDs (not 4 as senza fonte in the test controller of fascicolo 06). Ear LEDs driven directly by MCU pins [37].
- Oscillator: 32.768 kHz [fonte](../../measures.json#MC68HC908AP64-014) crystal; internal PLL generates up to 32 MHz senza fonte clock for the MCU [37].
- Encoder input: Tilt and Pan encoders. 470 ohm senza fonte resistor for LED (always on), 10 kohm pull-up for phototransistor, RC filter [37].
- Microphone input: 3 microphones [fonte](../../measures.json#F02-003) (left, right, rear). 2-stage amplifier (60 dB gain). Peak detection with comparator. Component mapping table on the noritan.org page [37].
- Monitor terminal: 8-pin connector for flash programming. Only works on an erased chip (no OSC1 signal) [37].

Note: the noritan.org page states 3 microphones [fonte](../../measures.json#F02-003) for the Sound Follower module, consistent with our documentation (3 for Sound Follower + 1 for Voice = 4 total). No conflict.

## Mounting location

- Not stated in the fascicoli. The module is called the head controller, but its physical mounting position is not described [23].

## Connections, power and signals

- Connected to the other modules through the I2C bus (RoboTech slides [2][3], slide 16, held file robotech-2008.pdf).
- Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].

## Fascicoli in which it appears

02, 04, 05, 07, 08, 09, 10, 14, 16, 17, 23, 24, 26, 27, 30, 33, 42, 45, 51, 53, 54, 67 (source [23]).
