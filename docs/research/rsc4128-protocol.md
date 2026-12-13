---
layout: default
title: RSC-4128 protocol
---

# RSC-4128 protocol


Measures on this page: 13 with source (fonte), 2 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page records what the held documents say about the Sensory RSC-4128
speech-recognition processor on the Voice module of i-Droid 01, and about
the protocol our firmware must use to talk to it. Every statement below is
taken from material already in this repository: the fascicoli, the RoboTech
slides, the other research pages, and the quotations they in turn carry.
Where the held material is silent, the row says `not documented`. No value
is guessed.

Sources: fascicolo 14 (level L1, source [23]), fascicolo 17 (level L1,
source [23]), fascicolo 25 (level L1, source [23]), fascicolo 43 and 44
(level L1, source [23]), fascicolo 50 (level L1, source [23]), fascicolo
71 (level L1, source [23]), RoboTech lecture slides (level L2, sources
[2][3]), the RSC-4128 datasheet P/N 80-0206-J (level L2, held as
`sources/rsc4128.pdf`), and the research pages that quote these sources.

## 1. What the RSC-4128 is

The RSC-4128 is a Sensory 8-bit mixed-signal speech-recognition processor.
It is the core of the Voice module (fascicolo 14, p. 13; RoboTech slides
[2][3], slide 11). Its functions are voice recognition, speech synthesis,
and recording and playback of sound messages (fascicolo 14, p. 13). Voice
recognition is speaker-independent: the robot can be commanded by any person
(fascicolo 14, p. 13). A biometric password can be configured so that the
robot stops responding to other users until it is reactivated by the person
who set it; this is called speaker verification (fascicolo 14, p. 13).

The Voice module is built around this processor and an external 1 MB [fonte](../measures.json#F14-005) Flash
memory (fascicolo 14, p. 13; RoboTech slides [2][3]). The Flash stores up
to 3.5 minutes of speech (fascicolo 14, p. 13). The processor has a 14.32
MHz [fonte](../measures.json#RSC4128-004) system clock derived from a 3.58 MHz [fonte](../measures.json#RSC4128-005) crystal (RSC-4128 datasheet,
p. 1 and p. 38, as quoted in `docs/hardware/modules/voice.md`). Its supply
voltage is 2.4 to 3.6 V [fonte](../measures.json#RSC4128-001), typical current 12 mA [fonte](../measures.json#RSC4128-002) at 3 V [fonte](../measures.json#F06-004), sleep current under
20 uA [fonte](../measures.json#RSC4128-003) (RSC-4128 datasheet, p. 1, as quoted in `docs/hardware/modules/voice.md`).

The module holds about 40 terms and more than 50 combinable commands
(fascicolo 17, p. 13; repeated in fascicolo 14, p. 13). It stores up to
10 recordable messages of 16 seconds [fonte](../measures.json#F43-001) each (fascicoli 43 and 44, p. 15).
It supports 11 wordsets in 6 languages: Italian, Japanese, Polish, Dutch,
Spanish, Portuguese (RoboTech slides [2][3]). It drives an 8 ohm [fonte](../measures.json#F25-001) speaker
at about 0.25 W [fonte](../measures.json#F25-002) (fascicolo 25, p. 11).

### Relation to the main board

The Voice module is one of the seven modules of the robot (architecture
synthesis, `docs/architecture.md`). The Motherboard (MC68HC908AP8) is the
central power and monitoring board (fascicolo 14, p. 12). The Voice module
is connected to the Motherboard by a six-wire cable (fascicolo 28, p. 7-8,
quoted in `docs/research/bom.md`). The fascicoli state that the Voice
module's functions are available to the other modules through the
communication bus (fascicolo 14, p. 13). No document in the repository
states a direct pin-to-pin link between the Motherboard and the RSC-4128
(`docs/research/hardware-interfaces.md`, section 5).

## 2. Command set

The held documents do not publish a byte-level command table for the
RSC-4128. What they provide is a count of recognised commands and the
structure of the program examples.

- The robot answers to about 40 terms and more than 50 combinable commands
  (fascicolo 14, p. 13; fascicolo 17, p. 13).
- The RoboTech slides report 84 speaker-independent commands and 1
  speaker-dependent biometric password (`docs/research/software.md`,
  citing slides [2][3]).
- The slides also report 220 preloaded phrases and sounds
  (`docs/research/software.md`, citing slides [2][3]).

Fascicolo 71 (p. 15-16) contains a section titled "ESEMPI DI
PROGRAMMAZIONE: COMANDI VOCALI" (examples of programming: voice commands)
and a continuation on page 16. The fascicolo PDF is not shipped in this
repository, so the content of those pages is not held. The section title
alone tells us that voice commands are used as examples in the C-like and
Java programming tutorials; it does not give the command list.

What the held material does NOT tell us about the bytes on the wire:

- The exact command strings, key codes, or remote-control codes the robot
  answers to: not documented.
- Whether commands are single words, phrases, or numeric codes: not
  documented.
- The mapping between a spoken command and a bus message: not documented
  (`docs/research/gaps/voice-command-subscriber.md`).
- Whether the Voice module initiates a bus transaction on recognition or
  waits to be polled: not documented.

## 3. Program format

The held documents describe programs at the level of the Brain & Vision
module, not the RSC-4128. The RSC-4128 stores speech data (Flash) and
recognises commands; it is not described as storing or running user
programs.

- The Visual C-like Editor translates graphic block programs into C-like
  code that the Brain & Vision module understands and executes (fascicolo
  50, p. 1). Programs can only be downloaded to the robot when the
  Brain & Vision module is installed and running its operating system
  (fascicolo 50, p. 1).
- C-like programs are compiled and executed on board the robot by the
  Brain & Vision module (fascicolo 71, p. 14).
- Java programs are compiled and executed on the PC, which then
  communicates with the robot over Bluetooth (fascicolo 71, p. 14).
- The Brain & Vision module receives programs over Bluetooth and manages
  programming of the robot (fascicolo 45, p. 1).
- Programs can be stored on the robot as selectable user programs
  (`docs/research/software.md`, citing slides [2][3]).
- The fascicoli do not describe the file format of a program, the on-disk
  layout, or the boot process (`docs/programming.md`, section 2).

What this means for the RSC-4128: new behaviour does not mean writing a
program file for the RSC-4128. The RSC-4128 holds speech data and
recognises commands; behaviour logic lives on the Brain & Vision module.
Our firmware must treat the RSC-4128 as senza fonte a speech-recognition and synthesis
peripheral, not as a programmable controller. Whether we can stream
commands to it or must rely on its built-in vocabulary is not documented.

## 4. Transport

The held documents state that the Voice module's functions are available to
the other modules through the communication bus (fascicolo 14, p. 13). Level
L2 (RoboTech slides [2][3]) shows this bus as I2C, with lines labelled
"7.5 V [fonte](../measures.json#F23-003) I2C BUS", "4.5 V [fonte](../measures.json#F23-002)" and "3 V [fonte](../measures.json#F06-004)" (`docs/research/gaps/bus-protocol.md`).
The slides also show an "I2C Manager" in the software architecture
(`docs/research/gaps/bus-protocol.md`).

What is documented:

- The link is called a "communication bus" by the fascicoli (fascicolo 14,
  p. 13).
- Level L2 shows it as I2C (RoboTech slides [2][3]).
- The Voice module is connected to the Motherboard by a six-wire cable
  (fascicolo 28, p. 7-8, quoted in `docs/research/bom.md`).
- The RSC-4128 datasheet describes a UART interface, but the board-level
  connection between the Motherboard and the RSC-4128 is not stated in any
  held file (`docs/research/hardware-interfaces.md`, section 5).

What is NOT documented:

- Serial speed (baud rate) of any link to the RSC-4128: not documented.
- Framing (start/stop bits, parity, byte order): not documented.
- Direction (who sends, who receives): not documented.
- Whether the Motherboard (MC68HC908AP8) is master or slave relative to
  the RSC-4128: not documented.
- I2C address of the Voice module: not documented
  (`docs/research/gaps/bus-protocol.md`).
- Whether the RSC-4128 is on the I2C bus at all, or reached through a
  separate serial line: not documented. The fascicoli say only that the
  Voice module's functions are on the communication bus (fascicolo 14,
  p. 13); they do not say whether the RSC-4128 chip itself is the bus
  endpoint.

## 5. What this means for our firmware

Our firmware on the MC68HC908AP8 must speak to the Voice module through
the communication bus, which level L2 identifies as I2C. It must publish
and subscribe to bus messages without assuming any specific command byte,
address, or speed, because none of these is documented. It must treat the
RSC-4128 as senza fonte a speech-recognition and synthesis peripheral whose vocabulary
is fixed in Flash, not as a programmable controller. It must not assume
that streaming a command string to the module will work, because no such
protocol is documented. The single measurement that would settle the open
questions is M7 from the measurement protocol: a logic analyser capture of
the BUS connector during a recognised voice command, recording which address
appears, at what clock frequency, and in which direction the transaction
runs (fascicolo 14, p. 13; measurement protocol, section 5).
