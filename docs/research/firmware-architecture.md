---
layout: default
title: Firmware Architecture
---

# Firmware Architecture

This page records which module in the robot does what, what runs on each, and
what our firmware rewrite would have to do on each one. It works only from
material held in this repository. Where the held material is silent, the row
says `not documented`. Inference is stated in words, not implied.

Sources: fascicolo 14 (level L1, source [23]), RoboTech lecture slides
(level L2, sources [2][3]), `docs/architecture.md`,
`docs/research/rsc4128-protocol.md`, `docs/research/firmware-basis.md`,
`docs/research/hardware-interfaces.md`, `docs/programming.md`.

## 1. Modules the robot contains

The fascicoli describe seven modules (fascicolo 14, p. 13; architecture
synthesis, `docs/architecture.md`). The RoboTech slides name the
microcontroller used on four of them (slides [2] p.11).

| Module (name as documents give it) | What it does | What runs on it | Fascicolo and page |
|---|---|---|---|
| Motherboard | Power distribution; battery monitoring on both rails; alphanumeric display (16x2 LCD); three-button keypad. Supplies correct voltage to all other modules. | Freescale MC68HC908AP8: 8-bit MCU, 8 KB Flash [fonte](../measures.json#F14-001), 1 KB RAM [fonte](../measures.json#F14-002), 20 MHz [fonte](../measures.json#MC68HC908AP64-019) (slide value) | fascicolo 14, p. 12 |
| Base controller | Two wheel motors and their optical encoders; sit/stand motor; five ultrasonic sensors (two transmitters, three receivers). Sensor information published on the communication bus. | not documented. The slides name the MC68HC908AP8 as used on the Motherboard, Arms controller, Head controller and Hand controller [2] p.11; the Base controller is not in that list. | fascicolo 14, p. 13 |
| Arms controller | Arm motors and their optical encoders; temperature sensor; position lights; arm tools; general-purpose I/O on the breadboard (4 digital I/O, 2 analog inputs [2] p.4, or 3 digital in, 3 digital out, 2 analog in [2] p.12). | Freescale MC68HC908AP8 (slides [2] p.11). What the controller runs beyond motor management is not documented. | fascicolo 14, p. 13 |
| Head controller (Sound Follower) | Three microphones; pan and tilt motors with optical encoders; touch sensor on top of the head; eye and ear LEDs. Receives the touch sensor and forwards it to all other modules over the bus, in particular to the Brain & Vision module. | Freescale MC68HC908AP8 (slides [2] p.11). What the controller runs beyond motor and sensor management is not documented. | fascicolo 14, p. 13 |
| Voice module | Voice recognition (speaker-independent); speech synthesis; recording and playback of sound messages; biometric password (speaker verification). Functions available to other modules through the communication bus. | Sensory RSC-4128 speech-recognition processor with 1 MB [fonte](../measures.json#F14-005) external Flash. Fixed-function speech processor; not described as running user programs. | fascicolo 14, p. 13 |
| Bluetooth module | Wireless communication with mobile phones, PDAs and compatible personal computers. Compatible with Bluetooth 1.2 core specification. Class 2 device, practical open-field range of about thirty metres. | National Semiconductor / Texas Instruments LMX9830A (slides [2][3]). Integrated Bluetooth stack (GAP, SDAP, SPP) with UART interface. Not described as running user programs. | fascicolo 14, p. 13 |
| Brain & Vision module | Manages the behaviour of the robot and its "emotional system" through a software neural network that evolves over time on the basis of sensory inputs. Receives and processes images from the CMOS camera; recognises presence and movement of faces, hands or other coloured objects. Necessary for advanced programming of the robot. | Freescale MC9328MXL (i.MXL): ARM920T core up to 200 MHz [fonte](../measures.json#MC9328MXL-001), 16 MB [fonte](../measures.json#F14-007) Flash, 16 MB [fonte](../measures.json#F14-007) RAM, embedded Linux 2.4 with C compiler (slides [2][3]). Runs user programs (C-like, Java). | fascicolo 14, p. 13 |

Note on the Base controller: the held material does not name the processor on
the Base controller. Whether it uses an MC68HC908AP8 or another device is
not documented.

## 2. What our rewrite would have to do on each module

The held material establishes that user programs (C-like, Java) are compiled
and executed on the Brain & Vision module (fascicolo 71, p. 14; fascicolo
50, p. 1). It does not describe user programs running on any other module.
What our rewrite must do on each module is therefore:

| Module | Action our rewrite must take | Established or inferred |
|---|---|---|
| Motherboard | Replace firmware. This is the module we took on (MC68HC908AP8). Firmware must handle power monitoring, display, keypad, and I2C communication with the other modules. | Established. The motherboard firmware is our target; the chip, its registers, and its monitor-mode flashing procedure are documented (fascicolo 14, p. 12; firmware-basis.md). |
| Base controller | not documented. Whether its firmware must be replaced, left alone, or only spoken to is not stated in any held file. The held material says it manages motors and sensors and publishes information on the bus (fascicolo 14, p. 13), but does not say who controls it or whether it runs its own firmware. | Inferred only. If the original firmware on the Base controller is left in place, our Motherboard firmware must speak to it over the bus. If we replace it, we need its pinout and motor timing, which are not documented. |
| Arms controller | not documented. Same gap as the Base controller. The held material says it manages arm motors, encoders, temperature sensor, position lights, arm tools and general-purpose I/O (fascicolo 14, p. 13). Whether it runs firmware we must replace is not stated. | Inferred only. The Arms controller uses an MC68HC908AP8 (slides [2] p.11), so it could in principle run replacement firmware, but no held document says it must or should. |
| Head controller | not documented. Same gap. The held material says it manages pan/tilt motors, encoders, microphones, touch sensor, LEDs (fascicolo 14, p. 13). Whether its firmware must be replaced is not stated. | Inferred only. Uses an MC68HC908AP8 (slides [2] p.11), so replacement is possible in principle, but not documented as needed. |
| Voice module (RSC-4128) | Leave alone and speak to it. The RSC-4128 is a fixed-function speech processor. It stores speech data in 1 MB Flash and recognises commands. It is not described as running or accepting user programs (rsc4128-protocol.md, section 3). Our firmware must treat it as a peripheral. | Established. The held material says its functions are available to other modules through the communication bus (fascicolo 14, p. 13). It does not say we must or can replace its firmware. |
| Bluetooth module | Leave alone and speak to it. The LMX9830A has an integrated Bluetooth stack. Its interface to the rest of the robot is not described in the fascicoli (fascicolo 14, p. 13; architecture.md). | Established (leave alone). Inferred (speak to it): how we speak to it is not documented. |
| Brain & Vision module | This is the decision point. The original programs (C-like, Java) run here (fascicolo 71, p. 14; fascicolo 50, p. 1). The module also runs the neural network and emotional system (fascicolo 14, p. 13). Whether our rewrite replaces this module, replaces its programs, or leaves it alone is not stated in any held document. | Inferred only. The held material says the module is "necessary for advanced programming" (fascicolo 14, p. 13) and that reprogramming the main operating system is reported as not supported by the original software (forum opinion, unverified, `docs/architecture.md`). |

Summary of what is established vs. inferred:

- Established: the Motherboard firmware is our target; the Voice module and Bluetooth module are peripherals we speak to, not firmware we replace.
- Inferred: the motor controllers (Base, Arms, Head) may or may not need firmware replacement. The held material does not say.
- Inferred: the Brain & Vision module may or may not be replaced. The held material does not say whether a replacement is possible or what it would require.

## 3. Honest consequence

The RSC-4128 protocol research (rsc4128-protocol.md) showed that the original
programs run on the Brain & Vision module, not on the speech module and not
on the Motherboard. The Motherboard (MC68HC908AP8) was never the program
host: it is the power, monitoring, display and keypad board. The decision to
keep the original brain (the MC68HC908AP8, slides [2] p.11) is therefore not
in conflict with this finding. The MC68HC908AP8 was not going to run behaviour
programs in any case.

What the finding does change is the shape of the work. If the original
Brain & Vision module is kept, the Motherboard firmware must talk to it over
the communication bus, and the B&V module will continue to run the neural
network and the original behaviour programs. If the B&V module is replaced,
the replacement must reimplement the neural network, the emotional system,
the camera processing, and the program execution environment, because all of
these live on that module (fascicolo 14, p. 13; fascicolo 71, p. 14). No
held document describes how to do that. The smallest path to a moving robot,
under the decision to keep the original brain, is: keep the original
Brain & Vision module running its original software; keep the original motor
controllers (Base, Arms, Head) running their original firmware; write new
firmware only for the Motherboard (MC68HC908AP8) that handles power
monitoring, battery display, keypad, and I2C communication with the other
modules. The motor controllers already have their own firmware and will
respond to bus commands, provided the bus protocol is known. The bus
protocol (addresses, speed, master/slave) is not documented and must be
measured (hardware-interfaces.md, section 6; measurement protocol, section 5).

## 4. Decisions for Avvohacker

1. Keep or replace the Brain & Vision module. Keeping it means the
   Motherboard only has to speak to it over the bus; replacing it means
   reimplementing the neural network, camera processing and program
   execution environment, none of which is documented.
2. Keep or replace the firmware on the motor controllers (Base, Arms, Head).
   Keeping them means speaking to them over the bus; replacing them needs
   their pinout and motor timing, which are not documented.
3. Measure the bus protocol first or write firmware against assumptions.
   Measuring first costs a logic analyser capture; writing first risks a
   firmware that cannot talk to any module.
4. Use the original Bluetooth programming route or a new one. The original
   route needs the original CD-ROMs and Windows environment (programming.md,
   section 3.3); a new route needs an undocumented upload protocol.
5. Flash the MC68HC908AP8 controllers or leave them original. Flashing
   needs access to IRQ1, TxD, RxD and a clock source (firmware-basis.md,
   section 3); leaving them original means no custom firmware on those
   modules.