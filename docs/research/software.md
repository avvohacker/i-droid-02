---
layout: default
title: Software
---

# Software


Measures on this page: 2 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Sources: RoboTech lecture slides [2][3][4] and community sources [15][16][18].

## Operating system and runtime

- Embedded Linux 2.4 for ARM processors, with a C compiler (Tiny C) on board [2][3].
- Two main processes: System Controller (runs robot behaviours) and User Program [2][3].
- Software architecture is thread-based: Image Acquisition, Image Processing, System Controller, Bluetooth Manager, Voice Manager, Mood Manager, I2C Manager, Tracking Behaviour, with buffers and pipes [3].

## Voice

- Voice recognition: Sensory RSC-4128, 1 MB [fonte](../measures.json#F14-005) Flash, simultaneous read/write [2][3].
- 84 speaker-independent commands, 1 speaker-dependent biometric password [2][3].
- 220 preloaded phrases and sounds [2][3].
- Up to 10 recordable messages of 16 seconds [fonte](../measures.json#F43-001) each [2][3].
- 11 wordsets, 6 languages reported: Italian, Japanese, Polish, Dutch, Spanish, Portuguese [3].

## User interfaces

- PC GUI and mobile phone GUI, both based on Java technology [3].
- Bluetooth and RS-232 communication paths [2][3].
- Remote control by mobile phone and PC via Bluetooth [2][3].
- "Reprogrammable": user programs can be stored on the robot [2][3].

## Programming limits (community report)

- One Reddit commenter states that De Agostini used the word "programmable" as marketing: a user could make a program, save it, and store it as a selectable user program, but could not reprogram the main OS without serious skill [18]. This is an opinion from a forum post, not verified documentation [18].
- The original PC software is reported as incompatible with modern operating systems [15].
- A community member (Palingenesis) published replacement control software for Windows PC and Android, plus IR remote control support [15][16].

## What we do not know

- We have not read the original firmware or the original PC application source code.
- We have not confirmed the exact user-programming language or API.
- We have not tested the replacement control software [15][16].
