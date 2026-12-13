---
layout: default
title: Hardware Interfaces
---

# Hardware Interfaces

This page bridges the documentation and the firmware. It lists every interface the held files name. It states only what those files say. Where a file does not state a thing, the row says `not documented` and names the document that would have to be found.

Sources: fascicoli (level L1, source [23]), RoboTech lecture slides (level L2, sources [2][3]), component datasheets (level L2, sources named per component).

## 1. Microcontroller pins and ports (MC68HC908AP8)

The site names one microcontroller as the original brain: the Freescale MC68HC908AP8, used on the Motherboard, Arms controller, Head controller and Hand controller [2] p.11. The held datasheet is the MC68HC908AP family, Rev. 3 (file `sources/mc68hc908ap64.pdf`), 42-pin SDIP package.

| Pin or port | Connected to | Stated by | Status |
|---|---|---|---|
| I/O supply voltage | 5 V [fonte](../measures.json#MC68HC908AP64-001) | datasheet, p. 299 [fonte] | documented |
| On-chip regulator output (VREG) | 2.5 V [fonte](../measures.json#MC68HC908AP64-002) | datasheet, p. 25 [fonte] | documented |
| Regulator bypass capacitor | 100 nF [fonte](../measures.json#MC68HC908AP64-003) | datasheet, p. 27 [fonte] | documented |
| Operating supply range | 2.7 to 5.5 V [fonte](../measures.json#MC68HC908AP64-005) | datasheet, p. 298 [fonte] | documented |
| Pinout (which pin goes where on the board) | not documented | a wiring diagram or schematic of the i-Droid zero one motherboard | not documented |
| Crystal oscillator pin | not documented (the datasheet lists a crystal oscillator; the board layout is not in the files) | a schematic or board layout | not documented |
| I2C pins (SDA, SCL) | not documented | a schematic or board layout | not documented |
| Motor drive pins | not documented | a schematic or board layout | not documented |
| Encoder input pins | not documented | a schematic or board layout | not documented |
| ADC pins (temperature sensor) | not documented | a schematic or board layout | not documented |
| UART pins | not documented | a schematic or board layout | not documented |

## 2. Servomotors

The fascicoli name motor control but do not give pin assignments or pulse widths.

| Item | Value | Stated by | Status |
|---|---|---|---|
| Number of motor drives | 2 wheel motors, 1 sit/stand motor, 2 head motors (pan, tilt), arm motors [23] (fascicolo 14, p. 13) | fascicolo 14 | documented (count only) |
| Motor part numbers | not stated | a service manual or parts list | not documented |
| Pulse width or control signal | not stated | a service manual, schematic or oscilloscope measurement | not documented |
| Supply voltage for motors | about 7.5 V [fonte](../measures.json#F23-003) (disposable AA cells) or 6 V [fonte](../measures.json#F23-005) (rechargeable) [23] (fascicolo 23, p. 15) | fascicolo 23 | documented |
| Encoder type and resolution | not stated | a service manual or measurement | not documented |
| Drive circuit (H-bridge, transistor) | not stated | a schematic | not documented |

## 3. Head: IR emitter and receiver pair

| Item | Value | Stated by | Status |
|---|---|---|---|
| IR emitter part number | Vishay TSAL7600 [3] p.10 | RoboTech slides, level L2 | documented |
| IR receiver part number | Vishay TSOP32238 [3] p.10 | RoboTech slides, level L2 | documented |
| Emitter wavelength | 940 nm [fonte](../measures.json#TSAL7600-001) | datasheet, p. 1 [fonte] | documented |
| Receiver carrier frequency | 38 kHz [fonte](../measures.json#TSOP32238-004) | datasheet, p. 2 [fonte] | documented |
| Emitter forward current (max) | 100 mA [fonte](../measures.json#TSAL7600-003) | datasheet, p. 1 [fonte] | documented |
| Receiver supply voltage | 2.0-5.5 V [fonte](../measures.json#TSOP32238-001) | datasheet, p. 1 [fonte] | documented |
| Signal carried (what data, to which module) | not stated | a wiring diagram or service manual | not documented |
| Pinout on the head board | not stated | a schematic or board layout | not documented |

## 4. Ultrasonic pair

| Item | Value | Stated by | Status |
|---|---|---|---|
| Transmitter part number | ChinaSound CUT10G1A-40 [2] p.7 | RoboTech slides, level L2 | documented |
| Receiver part number | ChinaSound CUR10G1A-40 [2] p.7 | RoboTech slides, level L2 | documented |
| Number of sensors | 2 transmitters and 3 receivers [fonte](../measures.json#F14-015), [fonte](../measures.json#F11-003) [23] (fascicolo 14, p. 13) | fascicolo 14 | documented |
| Drive frequency | 40 kHz (senza fonte, slide value) [2] p.7 | RoboTech slides, level L2 | documented (unsourced) |
| Range | 260-1000 mm (senza fonte, slide value) [2] p.7 | RoboTech slides, level L2 | documented (unsourced) |
| Drive circuit (how the transmitter is driven) | not stated | a schematic or service manual | not documented |
| Echo timing (pulse width, return time) | not stated | a schematic, service manual or measurement | not documented |
| Pinout on the base controller board | not stated | a schematic or board layout | not documented |

## 5. Link between the main board and the voice module RSC-4128

The Voice module is built around a Sensory RSC-4128 speech-recognition processor [2] p.11. The fascicoli state that its functions are available to the other modules through the communication bus [23] (fascicolo 14, p. 13). No document in the repository states a direct pin-to-pin link between the Motherboard and the RSC-4128.

| Item | Value | Stated by | Status |
|---|---|---|---|
| Direct pin connection (Motherboard to RSC-four one two eight) | not stated | a wiring diagram or schematic | not documented |
| Baud rate of any direct link | not stated | a wiring diagram, schematic or datasheet | not documented |
| Protocol of any direct link | not stated (the RSC-four one two eight datasheet describes a UART interface, but the board-level connection is not in the files) | a wiring diagram or schematic | not documented |
| RSC-4128 VDD supply range | 2.4-3.6 V [fonte](../measures.json#RSC4128-001) | datasheet, p. 1 [fonte] | documented |
| RSC-4128 system clock | 14.32 MHz [fonte](../measures.json#RSC4128-004) from a 3.58 MHz [fonte](../measures.json#RSC4128-005) crystal | datasheet, p. 38 [fonte] | documented |
| RSC-4128 typical current | 12 mA [fonte](../measures.json#RSC4128-002) at 3 V [fonte](../measures.json#F06-004) | datasheet, p. 1 [fonte] | documented |
| RSC-4128 sleep current | under 20 uA [fonte](../measures.json#RSC4128-003) | datasheet, p. 1 [fonte] | documented |
| Microphone and speaker pinout | not stated | fascicolo twenty-seven pages one to eleven (not held) or a schematic | not documented |
| Speaker impedance | 8 ohm [fonte](../measures.json#F25-001) | fascicolo 25, p. 11 [fonte] | documented |
| Speaker output power | about 0.25 W [fonte](../measures.json#F25-002) | fascicolo 25, p. 11 [fonte] | documented |

## 6. Every other port or connector the site mentions

| Connector or port | Where it leads | Stated by | Status |
|---|---|---|---|
| Pouch (marsupio) three-pin connector | pin 1 ground, pin 2 about 4.5 V [fonte](../measures.json#F23-002), pin 3 about 7.5 V [fonte](../measures.json#F23-003) (disposable AA cells) [23] (fascicolo 23, p. 16) | fascicolo 23 | documented |
| Motherboard rear connectors (3) | Arms, Bluetooth, Voice [23] (fascicolo 28, p. 7-8) | fascicolo 28 | documented (names only) |
| Motherboard front connectors (5) | BATTERY, KEY, LCD, BUS, HEAD [23] (fascicolo 28, p. 10-11) | fascicolo 28 | documented (names only) |
| Communication bus (I2C, level L2) | connects all seven modules; lines labelled 7.5 V [fonte](../measures.json#F23-003) I2C BUS, 4.5 V [fonte](../measures.json#F23-002), 3 V [fonte](../measures.json#F06-004) [2][3] | RoboTech slides | documented (voltage lines only) |
| I2C addresses of each module | not stated | a bus scan (measurement M six) or service manual | not documented |
| Bus speed (common I2C speeds or other) | not stated | a measurement or service manual | not documented |
| Transaction format, master/slave roles | not stated | a service manual or measurement | not documented |
| Charger connector on the pouch | present; no specification given [23] (fascicolo 13, p. 10) | fascicolo 13 | not documented (no current, time or connector type) |
| LCD connector (GDM one six zero two H) | pinout not stated | a schematic or the LCD datasheet | not documented |
| Keypad connector | 3-button keypad on the front of the body [23] (fascicolo 14, p. 12); pinout not stated | a schematic | not documented |
| Touch sensor connector (top of head) | signal type not stated [23] (fascicolo 14, p. 12) | a schematic | not documented |
| Microphone connectors (three in head, one in voice) | not stated | a schematic | not documented |
| Encoder connectors | not stated | a schematic | not documented |
| Bluetooth module interface to the robot | not stated [23] (fascicolo 14, p. 13) | a schematic or service manual | not documented |
| Brain & Vision camera interface | not stated [23] (fascicolo 14, p. 13) | a schematic or the i.MXL datasheet | not documented |
| USB (device) port | present [2][3] p.11; no pinout or speed stated for the board | a schematic or measurement | not documented |
| RS-232 port | present [2] p.6; no pinout or baud rate stated for the board | a schematic or measurement | not documented |
| Breadboard GPIO (Arms module) | 4 digital I/O, 2 analog inputs [2] p.4 (or 3 digital in, 3 digital out, 2 analog in [2] p.12); pinout not stated | a schematic | not documented |
| Universal Remote Controller | Freescale QG8 [3] p.17 (or QG4 [3]); no interface stated | a schematic | not documented |

## Missing documents

The following documents would have to be found before the firmware can be written:

1. **Wiring diagram or schematic of the motherboard and module boards** — needed for every pinout entry marked not documented above.
2. **Service manual for i-Droid 01** — needed for motor control signals, encoder resolution, and charger specification.
3. **Fascicolo twenty-seven, pages one to eleven** (not held) — needed for microphone and speaker pinout on the Voice module.
4. **Fascicolo twenty-eight and twenty-nine** (not held) — needed for connector details and the BUS connector.
5. **Board layout or Gerber files** — needed to confirm pin-to-connector mapping on each module.
6. **Oscilloscope or logic analyser capture of the bus** — needed to confirm I2C addresses, speed and transaction format.
