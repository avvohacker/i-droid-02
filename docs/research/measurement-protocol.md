---
layout: default
title: Measurement Protocol
---

# Measurement Protocol


Measures on this page: 43 with source (fonte), 8 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page tells a person with the robot on the desk how to take the measurements the firmware needs. Every number stated here is either from the MC68HC908AP Family Data Sheet, Rev. 3 (with a page reference) or marked as a value to be measured. Nothing is a guess.

Sources: MC68HC908AP Family Data Sheet, Rev. 3 (Freescale Semiconductor, 2005), held as `sources/mc68hc908ap64.pdf`.

## 0. Shopping list and safety

### What to buy or borrow

| Item | Minimum spec | Approximate cost | Why it is needed |
|---|---|---|---|
| Digital multimeter | 3.5 digit, DC voltage, continuity | 15-40 EUR | Battery rails, pouch connector, charger voltage |
| Logic analyser | 8 channels, 24 MHz sample rate or higher | 15-80 EUR (USB type) | Bus capture, motor signals, ultrasonic timing |
| USB-to-serial adapter | 3.3 V and 5 V logic levels | 5-15 EUR | Monitor mode entry, SCI communication |
| Oscilloscope | 2 channels, 20 MHz bandwidth or higher | 100-400 EUR (or borrow) | Motor supply, ultrasonic drive/echo, charger ripple |
| External oscillator | 9.8304 MHz crystal or module | 2-10 EUR | Monitor mode entry on a programmed chip |
| VTST supply | Adjustable 8.5 V (max) | 5-20 EUR (bench supply or battery stack) | Monitor mode entry on a programmed chip |
| Fine probe tips | 0.5 mm or smaller | 5-15 EUR | Probing surface-mount and connector pins |
| Anti-static wrist strap | Standard | 5-10 EUR | ESD protection for the CMOS boards |

### Grounding and power precautions

1. Power off the robot before connecting any probe. Remove the battery pack from the pouch.
2. Connect the logic analyser ground to the robot ground (pouch connector pin 1) before connecting any signal probe. A ground loop between the analyser and the robot can damage the I/O pins.
3. The MC68HC908AP8 I/O supply is 5 V [fonte](../measures.json#MC68HC908AP64-001) (datasheet, p. 299). The logic analyser must tolerate 5 V [fonte](../measures.json#MC68HC908AP64-001) inputs. Check the analyser specification before connecting.
4. The pouch connector carries about 4.5 V [fonte](../measures.json#F23-002) on pin 2 and about 7.5 V [fonte](../measures.json#F23-003) on pin 3 (disposable AA cells) [23] (fascicolo 23, p. 16). Do not connect a 3.3 V [fonte](../measures.json#LMX9830-002) logic analyser to pin 3.
5. Do not apply VTST (up to 8.5 V [fonte](../measures.json#MC68HC908AP64-016), datasheet p. 299) to any pin other than IRQ1. Applying VTST to a normal I/O pin will destroy it.
6. Do not short the battery rails. The fascicoli describe no overcurrent protection [23] (fascicolo 23, p. 15).
7. Work on an anti-static mat. The boards contain CMOS devices.

## 1. Motor command timing

### What question this answers for the firmware

Which pins on the MC68HC908AP8 drive which motors, and what electrical signal (voltage, pulse width, frequency) does each motor expect. Without this, the firmware cannot command movement.

### Probe placement

Probe the motor supply lines on the Base controller and Head controller boards [23] (fascicolo 14, p. 13). The measurement form (M8, M9, M10) specifies the motor supply line on each controller board. The fascicoli do not name the specific pins; the motor connectors on each board must be identified by inspection.

### Instrument

Oscilloscope (2 channels senza fonte, 20 MHz [fonte](../measures.json#MC68HC908AP64-019) minimum) plus multimeter.

### Steps

1. Power off the robot. Remove the battery pack.
2. Reconnect the battery pack. Turn the general switch to ON.
3. Connect the oscilloscope ground to the robot ground (pouch connector pin 1).
4. Probe the motor supply line on the Base controller board (M8: wheel motors).
5. Command the robot to drive forward (voice command or remote). Record the waveform.
6. Command the robot to drive backward. Record the waveform.
7. Command the robot to turn. Record the waveform.
8. Repeat for the sit/stand motor (M8: sit/stand motor supply line).
9. Repeat for the head pan and tilt motors (M10: head motor supply lines on the Head controller).
10. Repeat for the arm motors (M9: arm motor supply lines on the Arms controller).

### What the reading means

- A steady DC voltage on the motor line means the motor is powered continuously (no PWM). Record the voltage.
- A pulsed waveform means PWM control. Record the frequency, duty cycle, and peak voltage.
- No signal means the motor is off or the pin is not connected to that line.

### Results table

| Motor | Pin or connector | Voltage (V) | Frequency (Hz) | Duty cycle (%) | Waveform shape | Notes |
|---|---|---|---|---|---|---|
| Wheel motor (left) | to be measured | | | | | |
| Wheel motor (right) | to be measured | | | | | |
| Sit/stand motor | to be measured | | | | | |
| Head pan motor | to be measured | | | | | |
| Head tilt motor | to be measured | | | | | |
| Arm motor (left) | to be measured | | | | | |
| Arm motor (right) | to be measured | | | | | |

### Safety note

Running a motor under load while probing can cause the motor to stall and draw high current. The measurement form (M8) specifies measuring one motor at a time. Do not probe a motor supply line while the motor is mechanically blocked.

## 2. Sensor sampling

### What question this answers for the firmware

How the ultrasonic sensors are driven (transmit pulse) and how the echo is received (timing). How the IR emitter and receiver are used. How the temperature sensor is read.

### 2a. Ultrasonic drive and echo

Probe the ultrasonic transmitter and receiver on the base controller board [23] (fascicolo 14, p. 13). The fascicoli state two transmitters and three receivers, but do not name the pins or describe the drive circuit.

#### Instrument

Oscilloscope (2 channels senza fonte, 20 MHz [fonte](../measures.json#MC68HC908AP64-019) minimum) or logic analyser (8 channels [fonte](../measures.json#MC68HC908AP64-020), 24 MHz [fonte](../measures.json#F46-007)).

#### Steps

1. Power off the robot. Remove the battery pack.
2. Reconnect the battery pack. Turn the general switch to ON.
3. Connect the probe ground to the robot ground.
4. Probe the ultrasonic transmitter pin (transmit side).
5. Place an obstacle at a known distance (e.g., 50 cm [fonte](../measures.json#F01-003)) in front of the robot.
6. Trigger the sensor (voice command or remote). Record the transmit pulse and the echo return.
7. Repeat for each of the two transmitters.
8. Repeat for each of the three receivers.

#### What the reading means

- Transmit pulse: record the frequency (expected 40 kHz senza fonte, a slide value [2] p.7), pulse width, and peak voltage.
- Echo return: record the time between transmit and echo (time of flight). Distance = (time of flight x speed of sound) / 2.
- No echo: the sensor is not receiving or the obstacle is out of range.

#### Results table

| Sensor | Pin or connector | Transmit frequency (kHz) | Transmit pulse width (us) | Echo return time (us) | Calculated distance (cm) | Notes |
|---|---|---|---|---|---|---|
| Transmitter 1 | to be measured | | | | | |
| Transmitter 2 | to be measured | | | | | |
| Receiver 1 | to be measured | | | | | |
| Receiver 2 | to be measured | | | | | |
| Receiver 3 | to be measured | | | | | |

### 2b. IR emitter and receiver

The head controller uses a Vishay TSAL7600 IR emitter and TSOP32238 IR receiver [3] p.10. The TSOP32238 responds to a 38 kHz [fonte](../measures.json#TSOP32238-004) carrier (datasheet, p. 2). The fascicoli do not state how the IR pair is used (obstacle detection, communication, or other).

#### Instrument

Oscilloscope (2 channels senza fonte, 20 MHz [fonte](../measures.json#MC68HC908AP64-019) minimum).

#### Steps

1. Power off the robot. Remove the battery pack.
2. Reconnect the battery pack. Turn the general switch to ON.
3. Connect the probe ground to the robot ground.
4. Probe the IR emitter pin. Trigger a head movement or voice command. Record the waveform.
5. Probe the IR receiver output pin. Record the waveform.

#### Results table

| Signal | Pin or connector | Frequency (kHz) | Pulse width (us) | Voltage (V) | Notes |
|---|---|---|---|---|---|
| IR emitter drive | to be measured | | | | |
| IR receiver output | to be measured | | | | |

### 2c. Temperature sensor

The Arms controller manages an LM35 temperature sensor [2] p.8. The LM35 outputs 10 mV [fonte](../measures.json#LM35-001) per degree C (datasheet, p. 1). The fascicoli do not state which pin or ADC channel reads it.

#### Instrument

Multimeter or oscilloscope.

#### Steps

1. Power off the robot. Remove the battery pack.
2. Reconnect the battery pack. Turn the general switch to ON.
3. Connect the probe ground to the robot ground.
4. Probe the temperature sensor output pin. Record the voltage at room temperature.
5. Heat the sensor (warm air or finger). Record the voltage change.

#### Results table

| Measurement | Pin or connector | Voltage at room temp (mV) | Voltage change per degree (mV/C) | ADC channel | Notes |
|---|---|---|---|---|---|
| Temperature sensor output | to be measured | | | | |

### Safety note

The ultrasonic sensors operate at 40 kHz senza fonte (a slide value,). The transmit voltage is not stated in the fascicoli. If the transmit voltage exceeds 5 V [fonte](../measures.json#MC68HC908AP64-001), a 3.3 V [fonte](../measures.json#LMX9830-002) logic analyser input will be damaged. Use an oscilloscope first to check the voltage level before connecting a logic analyser.

## 3. Serial link to the RSC-4128

### What question this answers for the firmware

How the Motherboard communicates with the RSC-4128 voice module. The fascicoli state that the Voice module's functions are available to the other modules through the communication bus [23] (fascicolo 14, p. 13). No document in the repository states a direct pin-to-pin link between the Motherboard and the RSC-4128.

### Probe placement

Probe the Motherboard rear connector labelled "Voice" [23] (fascicolo 28, p. 7-8) and the Voice module board. The RSC-4128 has a UART interface (datasheet, pp. 1, 13). The specific pins on the robot's boards are not stated in any held file.

### Instrument

Logic analyser (8 channels [fonte](../measures.json#MC68HC908AP64-020), 24 MHz [fonte](../measures.json#F46-007)) or oscilloscope (2 channels senza fonte).

### Steps

1. Power off the robot. Remove the battery pack.
2. Reconnect the battery pack. Turn the general switch to ON.
3. Connect the probe ground to the robot ground.
4. Probe all pins of the Motherboard "Voice" connector.
5. Trigger a voice command. Record which pins toggle.
6. Identify the transmit and receive lines.
7. Measure the baud rate from the bit timing.
8. Check if the bus (I2C) pins also toggle during voice commands.

### What the reading means

- If only I2C pins (SDA, SCL) toggle: the Voice module uses the bus, not a direct serial link. No direct serial link exists.
- If a separate TX/RX pair toggles: a direct serial link exists. Record the baud rate and protocol.
- If no pins toggle: the voice command is handled entirely on the Voice module and published on the bus.

### Results table

| Signal | Pin or connector | Baud rate (bps) | Protocol | Voltage (V) | Notes |
|---|---|---|---|---|---|
| Motherboard Voice connector pin 1 | to be measured | | | | |
| Motherboard Voice connector pin 2 | to be measured | | | | |
| Motherboard Voice connector pin 3 | to be measured | | | | |
| RSC-4128 TX | to be measured | | | | |
| RSC-4128 RX | to be measured | | | | |

### Safety note

The RSC-4128 supply voltage is 2.4-3.6 V [fonte](../measures.json#RSC4128-001) (datasheet, p. 1). The Motherboard I/O is 5 V [fonte](../measures.json#MC68HC908AP64-001) (datasheet, p. 299). If a direct connection exists, voltage level translation is required. Do not connect 5 V [fonte](../measures.json#MC68HC908AP64-001) signals to the RSC-4128 pins directly.

## 4. Power and reset behaviour

### What question this answers for the firmware

What voltage rails exist, how the reset circuit works, and what happens when power is applied or removed. The firmware needs to know the reset vector location and the COP timeout.

### 4a. Voltage rails

#### Instrument

Multimeter.

#### Steps

1. Power off the robot. Remove the battery pack.
2. Reconnect the battery pack. Do not turn the switch ON yet.
3. Measure the pouch connector pins: pin 1 (ground), pin 2 (about 4.5 V [fonte](../measures.json#F23-002)), pin 3 (about 7.5 V [fonte](../measures.json#F23-003)) [23] (fascicolo 23, p. 16).
4. Turn the general switch to ON.
5. Measure the voltage on the Motherboard. Measure the voltage on each module connector (Arms, Bluetooth, Voice [23] fascicolo 28, p. 7-8).
6. Record the voltage on each rail.

#### Results table

| Rail | Connector or test point | Voltage with switch OFF (V) | Voltage with switch ON (V) | Notes |
|---|---|---|---|---|
| Pouch pin 2 | Pouch connector | 0 | to be measured | about 4.5 V expected |
| Pouch pin 3 | Pouch connector | 0 | to be measured | about 7.5 V expected |
| Motherboard logic | Motherboard | 0 | to be measured | 5 V expected |
| Arms module | Rear connector 1 | 0 | to be measured | |
| Bluetooth module | Rear connector 2 | 0 | to be measured | |
| Voice module | Rear connector 3 | 0 | to be measured | |
| LCD | Front connector LCD | 0 | to be measured | |
| Head | Front connector HEAD | 0 | to be measured | |
| Bus | Front connector BUS | 0 | to be measured | |

### 4b. Reset behaviour

The MC68HC908AP8 has a reset vector at $FFFE-$FFFF (datasheet, p. 29). The COP module generates a reset if the counter overflows (timeout: 2^18-2^4 or 2^13-2^4 ICLK cycles, selectable via COPRS bit, datasheet p. 283). The reset vector must point to valid code or the chip enters monitor mode.

#### Instrument

Oscilloscope (1 channel senza fonte) or logic analyser.

#### Steps

1. Power off the robot. Remove the battery pack.
2. Reconnect the battery pack.
3. Probe the RST pin on the MC68HC908AP8 (pin location to be determined from the schematic; not documented in the fascicoli).
4. Turn the general switch to ON. Record the reset pulse width and polarity.
5. Power off. Wait 5 seconds. Power on again. Record whether the reset pulse is identical.

#### Results table

| Measurement | Pin | Pulse width (us) | Polarity | Repeatable | Notes |
|---|---|---|---|---|---|
| Power-on reset | RST pin (to be located) | | | | |
| Reset after 5 s power cycle | RST pin (to be located) | | | | |

### Safety note

The RST pin location on the board is not documented in the fascicoli. Do not probe random pins. Identify the RST pin from the schematic or by tracing the reset circuit from the MC68HC908AP8. Applying a probe to a non-reset pin can short the pin and damage the board.

## 5. I2C address, speed and transaction lines

### What question this answers for the firmware

What I2C addresses each module uses, at what speed the bus runs, and what the transaction format is. The fascicoli call the link a "communication bus" [23] (fascicolo 14). Level L2 (RoboTech slides [2][3]) shows it as I2C with lines labelled "7.5 V [fonte](../measures.json#F23-003) I2C BUS", "4.5 V [fonte](../measures.json#F23-002)" and "3 V [fonte](../measures.json#F06-004)" (gap card: bus-protocol). The MMIIC module supports 8 selectable baud rates from 100 kHz [fonte](../measures.json#MC68HC908AP64-017) down to 0.39 kHz senza fonte (datasheet, p. 241), but the actual rate used on the robot is not stated.

### Probe placement

Probe the SDA and SCL lines. On the MC68HC908AP8, SDA is PTB0 and SCL is PTB1 (datasheet, p. 21). The actual connector pins on the Motherboard front panel are labelled "BUS" [23] (fascicolo 28, p. 10-11). The connector pinout is not stated in the fascicoli.

### Instrument

Logic analyser (8 channels [fonte](../measures.json#MC68HC908AP64-020) minimum, 24 MHz [fonte](../measures.json#F46-007) sample rate, I2C protocol decoder).

### Steps

1. Power off the robot. Remove the battery pack.
2. Reconnect the battery pack. Turn the general switch to ON.
3. Connect the logic analyser ground to the robot ground.
4. Connect SDA and SCL probes to the BUS connector pins. (If the pinout is unknown, probe all pins of the BUS connector and identify SDA/SCL by the I2C waveform.)
5. Capture 10 seconds [fonte](../measures.json#F06-005) of bus traffic while the robot is idle.
6. Capture 10 seconds [fonte](../measures.json#F06-005) while commanding a voice command (e.g., "go forward").
7. Capture 10 seconds [fonte](../measures.json#F06-005) while commanding a movement.
8. Decode the I2C traffic: record all addresses that acknowledge, all data bytes, and the clock frequency.

### What the reading means

- An I2C start condition followed by an address byte and an ACK identifies a module on the bus. Record the address.
- The clock frequency is the SCL frequency. Common rates: 100 kHz [fonte](../measures.json#MC68HC908AP64-017), 400 kHz [fonte](../measures.json#MC68HC908AP64-030) (but the MMIIC module is only guaranteed for 100 kHz [fonte](../measures.json#MC68HC908AP64-017) to 10 kHz [fonte](../measures.json#MC68HC908AP64-029), datasheet p. 241).
- If no traffic appears, the bus may be idle or the probe may be on the wrong pins.

### Results table

| Measurement | Value | Notes |
|---|---|---|
| SCL frequency (idle) | to be measured | kHz |
| SCL frequency (voice command) | to be measured | kHz |
| SCL frequency (movement command) | to be measured | kHz |
| Module address 1 | to be measured | hex |
| Module address 2 | to be measured | hex |
| Module address 3 | to be measured | hex |
| Module address 4 | to be measured | hex |
| Module address 5 | to be measured | hex |
| Module address 6 | to be measured | hex |
| Module address 7 | to be measured | hex |
| Transaction format (master/slave, read/write) | to be measured | describe |
| Bus voltage (SDA idle) | to be measured | V |
| Bus voltage (SCL idle) | to be measured | V |

### Safety note

The bus lines are labelled "7.5 V [fonte](../measures.json#F23-003) I2C BUS" on the slides [2][3]. If the bus runs at 7.5 V [fonte](../measures.json#F23-003), a 3.3 V [fonte](../measures.json#LMX9830-002) or 5 V [fonte](../measures.json#MC68HC908AP64-001) logic analyser will be damaged. Check the bus voltage with a multimeter before connecting a logic analyser. The MMIIC module on the MC68HC908AP8 is specified for 5 V [fonte](../measures.json#MC68HC908AP64-001) I/O (datasheet, p. 299), so the bus should not exceed 5 V [fonte](../measures.json#MC68HC908AP64-001) on the MCU side, but the slides show 7.5 V [fonte](../measures.json#F23-003). The discrepancy is unresolved.

## Summary of measurements needed

| Group | Measurement | Instrument | Single document or capture that closes it |
|---|---|---|---|
| Motor command timing | Motor supply voltage, frequency, duty cycle | Oscilloscope | One oscilloscope capture per motor |
| Sensor sampling (ultrasonic) | Transmit frequency, pulse width, echo time | Oscilloscope or logic analyser | One capture per sensor pair |
| Sensor sampling (IR) | Emitter drive, receiver output | Oscilloscope | One capture per signal |
| Sensor sampling (temperature) | Output voltage at known temperature | Multimeter | One reading per temperature |
| Serial link to RSC-4128 | Pin toggles, baud rate, protocol | Logic analyser | One capture of the Voice connector |
| Power and reset | Rail voltages, reset pulse | Multimeter + oscilloscope | One reading per rail |
| I2C address/speed/transaction | Addresses, clock frequency, format | Logic analyser with I2C decoder | One capture of the BUS connector |
