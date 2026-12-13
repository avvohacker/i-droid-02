---
layout: default
title: Voice
---

# Voice


Measures on this page: 20 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Responsible for voice recognition, speech synthesis, and recording and playback of sound messages [23] (fascicolo 14, p. 13).
- Voice recognition is speaker-independent: the robot can be commanded by any person [23] (fascicolo 14, p. 13).
- A biometric password can be configured and activated so that the robot no longer responds to "stranger" users until it is reactivated by the person who configured the password; this process is called speaker verification [23] (fascicolo 14, p. 13).
- Its functions are available to the other modules through the I2C bus (RoboTech slides [2][3], slide 16, held file robotech-2008.pdf).

## Electronics

- Based on a microcontroller specific to voice applications and an external 1 MB [fonte](../../measures.json#F14-005) Flash memory [23] (fascicolo 14, p. 13).

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- Sensory RSC-4128 speech-recognition processor. Function: 8-bit mixed-signal speech processor used for speaker-independent recognition, synthesis, recording and playback; the slides state "Voice: Sensory RSC-4128, 1 MB [fonte](../../measures.json#F14-005) Flash Simultaneous R/W". The device is described in the third-party archive listing only as a speech-recognition processor; the peripheral and electrical details below are recorded from the 49-page datasheet saved in this repository. Datasheet: public, Sensory RSC-4128 data sheet (P/N 80-0206-J), saved as sources/rsc4128.pdf. Restoration data: VDD 2.4-3.6 V [fonte](../../measures.json#RSC4128-001), 12 mA [fonte](../../measures.json#RSC4128-002) typical at 3 V [fonte](../../measures.json#F06-004), sleep under 20 uA [fonte](../../measures.json#RSC4128-003), 14.32 MHz [fonte](../../measures.json#RSC4128-004) system clock from a 3.58 MHz [fonte](../../measures.json#RSC4128-005) crystal. Status: obsolete (device from the 2005 era). Functional substitute criterion: embedded speech-recognition MCU or a host MCU with an audio codec, microphone preamp and enough flash for the vocabulary; verify firmware availability and timing.

## Imported values (fascicolo sources)

These values are stated in the fascicoli and are not present in the RoboTech slides (level L2). Each is cited to its fascicolo and page; values that come from a single fascicolo are marked as single source.

- Vocabulary (fascicolo 17, p. 13, single source): about 40 terms, more than 50 combinable commands.
- Recording (fascicoli 43 and 44, p. 15, single source per fascicolo): maximum 16 seconds [fonte](../../measures.json#F43-001) per recorded message.
- Speaker (fascicolo 25, p. 11, single source): 8 ohm [fonte](../../measures.json#F25-001) impedance, about 0.25 W [fonte](../../measures.json#F25-002) output power.
- Speaking distance (fascicolo 33, p. 14, single source): about 60 cm [fonte](../../measures.json#F33-001) ideal distance to speak to I-Droid01.

## Imported values (datasheet sources)

- RSC-4128 (scheda RSC4128, p. 1): VDD 2.4-3.6 V [fonte](../../measures.json#RSC4128-001); typical current 12 mA [fonte](../../measures.json#RSC4128-002) at 3 V [fonte](../../measures.json#F06-004); sleep under 20 uA [fonte](../../measures.json#RSC4128-003); system clock 14.32 MHz [fonte](../../measures.json#RSC4128-004) from 3.58 MHz [fonte](../../measures.json#RSC4128-005) crystal.

## Electrical characteristics for a substitute (datasheet, level L2)

RSC-4128 speech-recognition processor (scheda RSC4128, p. 1):

| Parameter | Value | Register entry | Page in held document |
|---|---|---|---|
| VDD supply range | 2.4-3.6 V | RSC4128-001 | p. 1  [fonte] |
| Typical current at 3 V | 12 mA | RSC4128-002 | p. 1  [fonte] |
| Sleep current (max) | 20 uA | RSC4128-003 | p. 1  [fonte] |
| System clock (from 3.58 MHz crystal) | 14.32 MHz | RSC4128-004 | p. 38  [fonte] |
| Crystal frequency | 3.58 MHz | RSC4128-005 | p. 1  [fonte] |

The 8 ohm [fonte](../../measures.json#F25-001) speaker and 0.25 W [fonte](../../measures.json#F25-002) output power are stated in fascicolo 25 (p. 11) and are not in the held document; they stay cited to the fascicolo.

## Mounting location

- Not stated in the fascicoli [23].

## Connections, power and signals

- Microphone and speaker connections: the fascicoli name a microphone for the Voice module (issue 27) and a speaker (issue 25), but pinout and signal levels are not stated [23]. (Rests on held pages 12-16 of fascicolo 27 only; pages 1-11 are not held, so the absence claim is unverified there.)

See [Fascicle pages we do not hold](../../fascicle-pages-not-held.html).

## Fascicoli in which it appears

09, 14, 17, 20, 25, 26, 27, 33, 34, 42, 45, 50, 51, 54, 59, 67, 68, 70, 71, 72, 75 (source [23]).
