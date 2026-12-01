# 2 · Hardware

## At a glance

i-Droid 01 is a wheeled robot with humanoid features: a pan-and-tilt head, two arms, a trunk that rises and lowers, and a base with two driven wheels and a passive rear caster. It does not walk; it moves, and for its time it moves with some elegance.

| Item | Value |
| --- | --- |
| Mass | about 2 kg (RoboTech) / 3 kg (Polish press) |
| Height | about 41 cm (Polish press) |
| Degrees of freedom | 8 actuated + 4 passive |
| Top speed | 30 cm/s without PID, 20 cm/s with PID |
| Autonomy | about 4 hours (typical) |
| Power | 8× AA, 1.5 V cells |
| Rails | 7.5 V motors, 4.5 V electronics, 3 V logic |
| Brain | Freescale ARM9, 150 MHz, 16 MB RAM, 16 MB flash |
| Operating system | Linux 2.4 with an on-board Tiny C compiler |

## Degrees of freedom

| Section | DOF | Movement | Positions |
| --- | --- | --- | --- |
| Base | 2 | Two driven front wheels with encoders | Continuous speed |
| Hip | 1 | Trunk raise/lower | 2 |
| Head | 2 | Pan (left/right) and tilt (up/down) | 13 pan, 5 tilt |
| Arms | 2 | Actuated shoulders, passive elbows | 16 per arm |
| Hand | 1 | Open/close | 2 |

The **4 passive DOF** are the rear wheel, the two elbows and the free rotation of the gripper. The gripper ("claw") was the last component distributed with the partwork: owners who never received it cannot use it, and the 2022 software does not implement it.

## Sensors

| Sensor | Quantity | Detail |
| --- | --- | --- |
| Encoders | 7 | Wheels, head (pan/tilt), arms, hip |
| Microphones | 4 | Voice recognition and sound follower |
| Ultrasonic | 3 receivers + 2 transmitters | ChinaSound CUR10G1A-40 / CUT10G1A-40 |
| Infrared | 2 | Vishay TSAL7600 transmitter, TSOP32238 receiver, 20–60 cm range |
| Touch | 1 | On the head/trunk |
| Temperature | 1 | LM35, housed in the "backpack" |
| Light | 2 | Light sensors cited by the Polish press |
| Camera | 1 | CMOS Sino-Pro SP2030x, 0.3 MP, RGB |

## Vision and voice

- **Camera:** maximum resolution 640×480, standard resolution 160×120, 0.3 megapixels. Video travels over Bluetooth: do not expect a modern frame rate, but on a current smartphone the interpolation makes it more than watchable.
- **Voice recognition:** 84 *speaker-independent* commands and one *speaker-dependent* biometric password.
- **Speech synthesis:** 220 preloaded phrases and sounds; 10 recordable messages of 16 seconds each.
- **Languages:** Italian, Japanese, Polish, Dutch, Spanish and Portuguese, organised into 11 wordsets.

## Lighting, display and interface

- **24 LEDs** in total: 3+3 in the eyes (red, green, yellow), cyan LEDs in the ears, LEDs in the base.
- **LCD display** 2 rows × 16 columns, model Xiamen Ocular GDM1602H.
- **Keyboard** on the motherboard, below the display.
- **Speaker** for voice and sounds.

## Connectivity and I/O

| Interface | Detail |
| --- | --- |
| Bluetooth | National LMX9830 module, Bluetooth 2.0, Serial Port Profile |
| RS-232 | Serial link between modules and to the outside world |
| USB | USB port in *device* mode |
| GPIO | 6 lines: 4 digital I/O + 2 analog |
| Breadboard | Area for the user's custom circuits |
| Remote control | Universal infrared remote (URC), with a dedicated module |
| Analog output | PWM low-pass filtered at 8 kHz from the Brain & Vision module |

## Power

The robot runs on **8 AA batteries** (one RoboTech slide says "AAA": one of the known inconsistencies). The slides specify **4.5 V for electronics** and **7.5 V for motors**, with a typical autonomy of **4 hours**.

The battery compartment is the historical weak point: alkaline cells left inside for years, oxidised contacts, deformed springs. It is also the first recommended intervention for any restoration — see [Restoration](05-restoration.md).

## Mechanics and assembly

The build is divided into progressive phases. Sources disagree on the exact number (8 or 9), but the path is clear: base, trunk, head, arms, electronics, voice, sensors, software. The seven circuit boards arrive with the issues and must be fitted into precise slots; the robot is designed to be assembled with a screwdriver and patience, without a soldering iron.

The mechanics use wheels with optical encoders, gearmotors, plastic gears and joints with limit switches. Over time the plastic can become brittle and the original grease can harden: before forcing a joint, clean it and re-grease it.

## What it is not

- **It is not a biped.** Only the marketing claims it walks; the robot moves on wheels.
- **It is not open source.** The firmware and system are proprietary; the user can load programs, not rewrite the operating system without reverse engineering.
- **It is not a ready-to-use autonomous toy.** It is a kit: without assembly, calibration and software it does nothing.

## Sources

- RoboTech, technical slides 2008/2009 (specifications, components, sensors).
- Robotyka.pl, 2006 (height, mass, sensors, clock).
- Instructables / Palingenesis, 2022 (160×120 camera, gripper, batteries).
- adrirobot.it, Elettronica Open Source (phases and boards).

See [Resources](07-resources.md) for the links.
