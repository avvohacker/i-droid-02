# 3 · Electronics

## Distributed control

The most interesting design choice in i-Droid 01 is its **distributed architecture**: no single processor does everything. Nine microcontrollers share the robot's sections and communicate over an I2C bus, while the ARM9 brain coordinates behaviours, vision and voice.

This makes the robot modular and relatively easy to diagnose: if the head does not move, the problem is in its controller, not necessarily in the brain.

```mermaid
flowchart LR
  PC["PC / smartphone<br/>Java GUI · Bluetooth SPP"]
  BT["µc6 · Bluetooth<br/>National LMX9830"]
  BV["µc5 · Brain &amp; Vision<br/>ARM9 150 MHz · Linux 2.4"]
  MB["µc4 · Motherboard<br/>LCD 2×16 · keyboard"]
  VO["µc7 · Voice<br/>Sensory RSC-4128"]
  I2C{{"I2C bus"}}
  HEAD["µc3 · Head<br/>pan/tilt · sound follower"]
  BASE["µc1 · Base<br/>wheels · sensors"]
  ARMS["µc2 · Arms<br/>shoulders · gripper"]
  URC["URC · IR<br/>MC9S08QG8"]
  HAND["Hand<br/>MC9S08QG4"]

  PC <-->|Bluetooth| BT
  BT <--> BV
  BV <--> I2C
  MB <--> I2C
  VO <--> I2C
  I2C <--> HEAD
  I2C <--> BASE
  I2C <--> ARMS
  I2C <--> URC
  ARMS <--> HAND
  BV --- MB
  BV --- VO
```

## The nine microcontrollers

| Module | Processor | Clock | Memory | Task |
| --- | --- | --- | --- | --- |
| µc1 · Base Controller | Freescale MC9S08GT16 (one slide says MC68HCS909GT16) | 40 MHz | 16 KB | Wheels, encoders, base sensors |
| µc2 · Arms Controller | Freescale MC68HC908AP8 | 20 MHz | 8 KB | Shoulders, arms, gripper |
| µc3 · Head Controller | Freescale MC68HC908AP8 | 20 MHz | 8 KB | Pan/tilt, sound follower, LEDs |
| µc4 · Motherboard | Freescale MC68HC908AP8 | 20 MHz | 8 KB | LCD display, keyboard, signal distribution |
| µc5 · Brain & Vision | Freescale MC9328MXLVF15, ARM9 | 150 MHz | 16 MB RAM + 16 MB flash | Linux 2.4, vision, behaviours |
| µc6 · Bluetooth | National LMX9830 | — | — | Bluetooth 2.0 radio, SPP |
| µc7 · Voice | Sensory RSC-4128 | — | 1 MB flash | Voice recognition and synthesis |
| URC | Freescale MC9S08QG8 | — | — | Infrared remote control |
| Hand | Freescale MC9S08QG4 | — | — | Gripper open/close |

> **Note on numbering:** the RoboTech slides use "µc7" for both the Voice module and the URC. The table above separates the two modules for clarity; the chip names are those declared in the slides.

## The seven boards

1. **Motherboard** — 2×16 LCD display, keyboard, signal distribution.
2. **Head Controller** — two encoded axes, eye and ear LEDs, sound follower.
3. **Base Controller** — two driven wheels with encoders, ultrasonic and infrared sensors, motor power.
4. **Arms Controller** — shoulders, arms, gripper, extra GPIO and breadboard.
5. **Brain & Vision** — ARM9 running Linux, CMOS camera, image processing, supervision.
6. **Voice** — voice recognition and synthesis, with 1 MB of flash memory.
7. **Bluetooth** — radio module and antenna.

Smaller modules complete the set: the **URC** for the infrared remote and the **Hand** module for the gripper.

## BOM: identified components

| Component | Model | Manufacturer |
| --- | --- | --- |
| CMOS camera | SP2030x | Sino-Pro Ltd |
| Ultrasonic sensors | CUR10G1A-40 (RX), CUT10G1A-40 (TX) | ChinaSound |
| IR transmitter | TSAL7600 | Vishay |
| IR receiver | TSOP32238 | Vishay |
| Temperature sensor | LM35 | National Semiconductor |
| LCD display | GDM1602H, 2×16 | Xiamen Ocular |
| Bluetooth | LMX9830 | National Semiconductor |
| Microcontrollers | MC68HC908AP8, MC9S08GT16, MC9328MXL, MC9S08QG8/QG4 | Freescale |
| Voice | RSC-4128 | Sensory |

The motors and encoders are not publicly identified by part number in the slides. Anyone who disassembles the robot can contribute photos and markings: this is one of the documentation gaps to close.

## Buses, power rails and signals

- **I2C** links the peripheral modules to the brain. It is the robot's service bus.
- **RS-232** links some modules together and allows dialogue with the outside world.
- **USB device** is used for a direct connection to a PC.
- **Bluetooth SPP** is the main channel for the Java GUI on PC and phone.
- **Power:** 7.5 V for motors, 4.5 V for electronics, 3 V for logic. These are the rails declared in the slides and must be verified on your own unit before connecting anything.

## Useful measurement points

Before powering the robot after a restoration, check:

1. **Continuity and short circuits** on the main rails, with the robot off.
2. **4.5 V** at the logic input with a current-limited supply, without motors connected.
3. **7.5 V** on the motor rail, separately.
4. **5 V** on the battery-compartment logic pin if you performed the LiPo modification: 5 V with the switch on, zero with the switch off.
5. **Idle current** of the motors, to find seized gearboxes.

## Why it is still interesting

Nine microcontrollers, an I2C bus, an ARM9 running Linux and an on-board C compiler: in 2005 this was a laboratory architecture dressed as a toy. Today it is an excellent case study for anyone who wants to understand distributed control in a small robot with cost and space constraints.

## Sources

- RoboTech, *I-DROID 01 HARDWARE ARCHITECTURE* slides (2008/2009).
- RoboTech, *I-Droid 01 sensors, motors and components* slides.
- adrirobot.it / Elettronica Open Source (list of the seven boards).

See [Resources](07-resources.md).
