---
layout: default
title: Architecture
---

# Architecture of i-Droid 01 (synthesis)


Measures on this page: 10 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page is our own synthesis of how the robot works. Every statement below is either a fact already recorded in this repository, with its level and source, or it is marked as a gap. Nothing here is measured on a real unit.

## Power path

- The final battery compartment holds eight cells [23] (fascicolo 14). Level L1 says AA cells; level L2 says AAA cells; the disagreement is resolved in favour of AA by direct owner observation (L0, source [24]); level L2's value is retained as RoboTech's data [23][2][3][24].
- The cells are split into two groups, of three and five cells, feeding different rails [23] (fascicolo 23): about 4.5 V [fonte](measures.json#F23-002) from the group of three and about 7.5 V [fonte](measures.json#F23-003) from the group of five with disposable cells, or about 3.6 V [fonte](measures.json#F23-004) and 6 V [fonte](measures.json#F23-005) with rechargeable cells [23] (fascicolo 23).
- The pouch (marsupio) connector carries three pins: ground, about 4.5 V [fonte](measures.json#F23-002) and about 7.5 V [fonte](measures.json#F23-003) [23] (fascicolo 23). A general switch is on the pouch [23] (fascicolo 23).
- The Motherboard "supplies the correct voltage to all other modules" and is the origin of its name [23] (fascicolo 14). It monitors the voltage of both battery groups and makes that information available over the communication bus [23] (fascicolo 14).

## The seven modules

- **Motherboard** [23] (fascicolo 14): power distribution, battery monitoring, alphanumeric display and three-button keypad.
- **Base controller** [23] (fascicolo 14): two wheel motors and their optical encoders, the sit/stand motor, five ultrasonic sensors (two transmitters, three receivers); sensor information is made available on the communication bus.
- **Arms controller** [23] (fascicolo 14): arm motors and their optical encoders, temperature sensor, position lights, arm tools and general-purpose I/O on the breadboard.
- **Head controller (Sound Follower)** [23] (fascicolo 14): three microphones, pan and tilt motors and their optical encoders, touch sensor on the top of the head, eye and ear LEDs. It receives the touch sensor and forwards the information to all other modules over the bus, in particular to the Brain & Vision module.
- **Voice module** [23] (fascicolo 14): voice recognition (speaker-independent), speech synthesis, recording and playback; a biometric password can be configured. Its functions are available to the other modules through the communication bus. It is built around a voice-specific microcontroller with 1 MB [fonte](measures.json#F14-005) of external flash [23] (fascicolo 14).
- **Bluetooth module** [23] (fascicolo 14): wireless communication with mobile phones, PDAs and compatible personal computers; compatible with the Bluetooth 1.2 core specification; class 2 device, with a practical open-field range of about thirty metres. Its interface to the rest of the robot is not described in the fascicoli we read.
- **Brain & Vision module** [23] (fascicolo 14): the most "powerful" module. It manages the behaviour of I-Droid and its "emotional system" through a software neural network that evolves over time on the basis of the sensory inputs received. It is directly connected to the CMOS camera, from which it receives and processes images, and can recognise the presence and movement of faces, hands or other coloured objects. It is necessary for advanced programming of the robot.

## How the modules talk to each other

- The fascicoli call the shared link a "communication bus" [23] (fascicolo 14). Level L2 (RoboTech slides [2][3]) shows it as an I2C bus between the modules.
- The following are explicitly published on the bus by the fascicoli: battery voltage (Motherboard), ultrasonic sensor information (Base controller), touch-sensor information (Head controller, in particular to Brain & Vision), and the Voice module's functions.
- The Head controller forwards the touch sensor to all other modules over the bus, "in particular to the Brain & Vision module, which implements the neural network that manages the robot's 'personality'" [23] (fascicolo 14).
- No fascicolo states the message format, addressing, clock speed, or which module initiates a transaction. These are gaps, not presumptions.

## From a voice command to a movement

1. The Voice module recognises a spoken command (speaker-independent) [23] (fascicolo 14).
2. The Voice module makes its functions available to the other modules through the communication bus [23] (fascicolo 14).
3. The fascicoli do not state which module receives that command and turns it into motion. The Brain & Vision module manages behaviour and the emotional system through its neural network, which evolves on the basis of sensory inputs [23] (fascicolo 14), so it is the natural candidate, but this step is a gap, not a declared fact.
4. Movement is executed by the motor controllers: the Base controller manages the wheel and sit/stand motors, the Arms controller manages the arm motors, and the Head controller manages the pan and tilt motors [23] (fascicolo 14). Each of those modules also manages the optical encoders of its motors [23] (fascicolo 14).
5. The Head controller uses the optical encoders of the two head motors to coordinate head movement and reach the desired position at any time [23] (fascicolo 14).

## Bluetooth

- The Bluetooth module allows the robot to communicate wirelessly with devices such as mobile phones, PDAs and compatible personal computers [23] (fascicolo 14).
- It is compatible with the Bluetooth 1.2 core specification and is a class 2 device, with a practical open-field range of about thirty metres, depending on obstacles, interference and the counterpart device [23] (fascicolo 14).
- Its interface to the rest of the robot, its power supply and its signal levels are not described in the fascicoli we read [23] (fascicolo 14). The level L2 slides identify the module as a National LMX9830A [2][3].

## Brain & Vision and programming

- The Brain & Vision module is necessary for advanced programming of the robot [23] (fascicolo 14).
- It manages behaviour and the "emotional system" through a software neural network that evolves over time on the basis of sensory inputs; changes in the neural network change the robot's mood and therefore its behaviour [23] (fascicolo 14).
- It receives and processes images from the CMOS camera and can recognise the presence and movement of faces, hands or other coloured objects [23] (fascicolo 14).
- The level L2 slides identify its processor as a Freescale MC9328MXL (i.MXL) at 150 MHz [fonte](measures.json#F14-006) with 16 MB [fonte](measures.json#F14-007) of flash and 16 MB [fonte](measures.json#F14-007) of RAM, running embedded Linux 2.4 with a C compiler [2][3].
- A user program can be stored on the robot, but reprogramming the main operating system is reported as not supported by the original software [18] (forum opinion, unverified).

## Diagram

![Architecture diagram: power pouch feeds the Motherboard, which supplies seven modules over a communication bus; the Brain and Vision module connects to the CMOS camera; Bluetooth connects wirelessly; solid arrows are declared connections and dashed arrows are undeclared possible paths](assets/architecture.svg)

Solid arrows show connections stated in the fascicoli or in the RoboTech slides. Dashed arrows show connections or handshakes that are not declared and are shown only as possible paths.

## Signal and power table

| Connection | Declared by the fascicoli (L1) | Reported by the community (L4) | Not declared |
| --- | --- | --- | --- |
| Power to Motherboard | Pouch connector: ground, about 4.5 V, about 7.5 V [23] | LiPo upgrade with 5 V logic rail via step-down converter [15] | Current draw, protection, charging current and time |
| Motherboard to modules | "Supplies the correct voltage to all other modules" [23] | None | Regulator type, per-module voltage, current limits |
| Battery monitoring | Motherboard monitors both battery groups and publishes on the bus [23] | None | Thresholds, sampling rate |
| Communication bus | "Communication bus"; touch, battery and ultrasonic information published [23]; level L2 shows I2C with 7.5 V, 4.5 V and 3 V lines and an I2C Manager [2][3] | None | Message format, addresses, clock speed, who initiates |
| Base controller sensors | Five ultrasonic sensors, two transmitters and three receivers [23] | None | Drive voltage, timing, range equation |
| Head controller sensors | Three microphones, touch sensor, pan/tilt encoders [23] | None | Microphone type, pinout, signal levels |
| Voice module | Recognition, synthesis, recording, playback; functions on the bus [23] | Replacement PC/Android software [15][16] | Electrical interface to the bus |
| Bluetooth module | Class 2, about thirty metres, Bluetooth 1.2 core [23] | None | Power supply, interface to the robot, pairing procedure |
| Brain & Vision | Neural network, mood, camera, face/hand/colour recognition [23] | None | How outputs become motor commands; camera interface details |
| Motors and encoders | Managed by Base, Arms and Head controllers [23] | None | Motor voltage, current, torque, encoder resolution |

## What this synthesis does not claim

- It does not claim that the Voice module's command reaches the motors through the Brain & Vision module; that path is a gap.
- It does not claim the bus is I2C at the fascicolo level; I2C is level L2 only.
- It does not claim any voltage, current, torque, speed or timing value beyond those stated in the fascicoli or in the RoboTech slides.
- It does not claim that the original software, the community replacements, or any fix has been verified on hardware by us.
- It does not claim that the three missing fascicoli (15, 28, 29) have been read; their subjects are unknown.
- It does not claim that the CMOS sensor, the ultrasonic pair or the LCD module have public datasheets; they do not, in our search.
- It does not claim that the motors or encoders have part numbers; none is stated in any source we have read.
- It claims the battery cell size is resolved by direct owner observation (L0, source [24]): AA cells, in agreement with level L1; level L2 says AAA and that value is retained as RoboTech's data.

## Gap cards

Each of the six gaps listed in the counts below has a short card with the precise question, what was found, the source and whether it remains open:

- [Bus protocol](research/gaps/bus-protocol.html)
- [Voice command subscriber](research/gaps/voice-command-subscriber.html)
- [Motor electrical data](research/gaps/motor-electrical-data.html)
- [Bus addresses and timing](research/gaps/bus-addresses-timing.html)
- [Neural network to motor mapping](research/gaps/neural-network-to-motor-mapping.html)
- [Camera interface](research/gaps/camera-interface.html)

## Counts

- Declared high-level steps in the power-and-behaviour path: 11.
- Presumed steps: 0. Where a step is not declared it is listed above as a gap, not as a presumption.
- Gaps recorded: 6, each with its own card under [research/gaps/](research/gaps/):
  - [Bus protocol](research/gaps/bus-protocol.html)
  - [Voice command subscriber](research/gaps/voice-command-subscriber.html)
  - [Motor electrical data](research/gaps/motor-electrical-data.html)
  - [Bus addresses and timing](research/gaps/bus-addresses-timing.html)
  - [Neural network to motor mapping](research/gaps/neural-network-to-motor-mapping.html)
  - [Camera interface](research/gaps/camera-interface.html)
