---
layout: default
title: Measurement plan
---

# Measurement plan for the open gaps


Measures on this page: 8 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page turns the five open gaps into short, repeatable measurements. It is our own method. No value is invented: where a source does not state an expected value, the card says "record the observed value" and asks for a comparison, not a target.

## Before you touch anything

- Work with the battery pack removed from the robot and the general switch off until a measurement explicitly requires power.
- Remove the battery pouch from the robot before probing its connector, so a slip cannot short the pouch against the chassis.
- Use insulated probe tips and clip leads; never hold a bare probe on a pin with one hand while the other hand is on the chassis.
- Never short the 7.5 V [fonte](../measures.json#F23-003), 4.5 V [fonte](../measures.json#F23-002) or 3 V [fonte](../measures.json#F06-004) bus lines together or to ground; the Motherboard supplies all modules from those rails [23] (fascicolo 14).
- Do not measure current by putting a meter in series with a motor while the motor is driving a load unless the motor is mechanically free to stop; a stalled motor can draw more than the wiring is sized for.
- Do not apply an external voltage to any pin; measure only.
- Photograph each probe point before and after, with the meter reading visible.
- Record the battery type (AA or AAA, disposable or rechargeable) and the charge state for every powered measurement, because the rails differ [23] (fascicolo 23).

## Lacuna: bus protocol

### M1 - Continuity of the pouch connector
- What to measure: continuity and resistance between each of the three pouch pins and the corresponding point on the Motherboard.
- Where to touch: the three pins documented for the pouch connector (ground, about 4.5 V [fonte](../measures.json#F23-002), about 7.5 V [fonte](../measures.json#F23-003)) [23] (fascicolo 23), and the Motherboard power input.
- Instrument: multimeter in continuity and resistance mode.
- Expected or interval: all three pins must show continuity to the Motherboard input; an open circuit on any pin is a fault.
- Risk: low.
- Time: 10 minutes.
- If the value is different: check the pouch cable, the connector and the Motherboard power input before powering the robot.

### M2 - Bus line voltages at rest
- What to measure: DC voltage of the three bus lines with the robot powered and idle.
- Where to touch: the bus connector or test points on the Motherboard, using the 7.5 V [fonte](../measures.json#F23-003), 4.5 V [fonte](../measures.json#F23-002) and 3 V [fonte](../measures.json#F06-004) labels from the level L2 slides [2][3].
- Instrument: multimeter in DC voltage mode, or oscilloscope DC-coupled.
- Expected or interval: record the observed value; compare it with the battery group voltages [23] (fascicolo 23). No declared value exists for the regulated rails.
- Risk: low if probes are insulated.
- Time: 10 minutes.
- If the value is different: note whether the deviation follows the battery voltage (unregulated) or stays fixed (regulated); this distinction is itself a result.

### M3 - Bus line voltages under load
- What to measure: the same three voltages while one motor at a time runs.
- Where to touch: same points as M2.
- Instrument: multimeter or oscilloscope.
- Expected or interval: record the observed value and the drop from M2. No declared value exists.
- Risk: medium.
- Time: 20 minutes.
- If the value is different: a large drop indicates an overloaded or failing regulator or a weak battery; record which motor caused it.

## Lacuna: bus addresses and timing

### M4 - Clock presence and frequency on the bus
- What to measure: presence of a clock signal on the I2C clock line and its frequency.
- Where to touch: the clock pin of the bus connector or the I2C bus test point on the Motherboard [2][3].
- Instrument: oscilloscope.
- Expected or interval: record the observed frequency. No declared value exists.
- Risk: medium (probe only, no injection).
- Time: 15 minutes.
- If the value is different: absence of a clock means the bus master is not running; record the module that is powered and the state of the general switch.

### M5 - Data activity on the bus
- What to measure: presence, level and timing of transitions on the I2C data line during a known action (for example a voice command or a touch on the head).
- Where to touch: the data pin of the bus connector or the I2C bus test point [2][3].
- Instrument: oscilloscope, or logic analyser if available.
- Expected or interval: record whether transitions occur and at what level. No declared value exists.
- Risk: medium.
- Time: 20 minutes.
- If the value is different: note which action produced activity and which did not; this identifies the subscriber indirectly.

### M6 - I2C address scan
- What to measure: the addresses that answer on the bus.
- Where to touch: the bus connector, through an I2C adapter connected to the bus lines only, with the robot powered and the adapter not driving the lines.
- Instrument: microcontroller or PC I2C scanner, logic analyser.
- Expected or interval: record every address that acknowledges. No declared value exists.
- Risk: medium (passive scan only; do not let the adapter become the bus master).
- Time: 30 minutes.
- If the value is different: repeat with only one module powered at a time to attribute addresses, if the hardware allows it.

## Lacuna: voice command subscriber

### M7 - Correlation between voice command and bus activity
- What to measure: whether a recognised voice command produces bus traffic, and which address is involved.
- Where to touch: bus clock and data lines [2][3], plus the Voice module and the Brain & Vision module.
- Instrument: oscilloscope or logic analyser.
- Expected or interval: record which address appears after the command. No declared value exists.
- Risk: medium.
- Time: 30 minutes.
- If the value is different: if no traffic appears, the command may be handled locally by the Voice module; record that as a result.

## Lacuna: motor electrical data

### M8 - Motor current, base wheels
- What to measure: current drawn by each wheel motor at rest, at free running and under a defined load.
- Where to touch: the motor supply line on the Base controller, or the motor connector [23] (fascicolo 14).
- Instrument: multimeter in current mode, or a current clamp.
- Expected or interval: record the observed value for each condition. No declared value exists.
- Risk: medium-high (motor under load).
- Time: 30 minutes.
- If the value is different: a current far above the free-running value indicates a stalled or binding motor; record the mechanical condition.

### M9 - Motor current, arms
- What to measure: current drawn by each arm motor at rest and during a movement.
- Where to touch: the motor supply line on the Arms controller [23] (fascicolo 14).
- Instrument: multimeter in current mode, or a current clamp.
- Expected or interval: record the observed value. No declared value exists.
- Risk: medium.
- Time: 20 minutes.
- If the value is different: record whether the movement completed or stalled.

### M10 - Motor current, head pan and tilt
- What to measure: current drawn by each head motor at rest and during a movement.
- Where to touch: the motor supply line on the Head controller [23] (fascicolo 14).
- Instrument: multimeter in current mode, or a current clamp.
- Expected or interval: record the observed value. No declared value exists.
- Risk: medium.
- Time: 20 minutes.
- If the value is different: record whether the encoder reached the target position.

### M11 - Encoder signal levels
- What to measure: voltage levels and pulse shape of the optical encoder outputs.
- Where to touch: the encoder pins on the Base, Arms and Head controllers [23] (fascicolo 14).
- Instrument: oscilloscope.
- Expected or interval: record high and low levels and pulse width. No declared value exists.
- Risk: medium.
- Time: 30 minutes.
- If the value is different: note whether the levels match a bus line or a dedicated supply; this helps identify the encoder type.

## Lacuna: neural network to motor mapping

### M12 - Touch to motion correlation
- What to measure: whether touching the head sensor produces bus traffic and a subsequent motion, and in what order.
- Where to touch: the touch sensor on the top of the head, the bus lines and the motor supply lines [23] (fascicolo 14).
- Instrument: multimeter or oscilloscope for the sensor, plus observation of the robot.
- Expected or interval: record the sequence and timing. No declared value exists.
- Risk: low.
- Time: 20 minutes.
- If the value is different: absence of motion after bus traffic is itself a result; record the module states.

## Lacuna: camera interface

### M13 - Camera supply voltage
- What to measure: the voltage supplied to the camera module.
- Where to touch: the camera connector on the Brain & Vision module [23] (fascicolo 14).
- Instrument: multimeter in DC voltage mode.
- Expected or interval: record the observed value. No declared value exists.
- Risk: medium.
- Time: 15 minutes.
- If the value is different: note whether it matches one of the bus lines or a separate regulator.

### M14 - Camera data activity
- What to measure: presence of a clock or data signal between the camera and the Brain & Vision module during image capture.
- Where to touch: the camera connector pins [23] (fascicolo 14).
- Instrument: oscilloscope or logic analyser.
- Expected or interval: record which pins toggle and at what frequency. No declared value exists.
- Risk: medium (probe only).
- Time: 30 minutes.
- If the value is different: absence of activity may mean the camera is not initialised by the software; record the software state.

## Summary table

| Lacuna | Measure | Instrument | Risk | Estimated time |
| --- | --- | --- | --- | --- |
| Bus protocol | M1 pouch continuity | Multimeter | Low | 10 min |
| Bus protocol | M2 bus voltages at rest | Multimeter or oscilloscope | Low | 10 min |
| Bus protocol | M3 bus voltages under load | Multimeter or oscilloscope | Medium | 20 min |
| Bus addresses and timing | M4 clock presence and frequency | Oscilloscope | Medium | 15 min |
| Bus addresses and timing | M5 data activity | Oscilloscope or logic analyser | Medium | 20 min |
| Bus addresses and timing | M6 I2C address scan | I2C scanner | Medium | 30 min |
| Voice command subscriber | M7 voice to bus correlation | Oscilloscope or logic analyser | Medium | 30 min |
| Motor electrical data | M8 base wheel motor current | Multimeter or current clamp | Medium-high | 30 min |
| Motor electrical data | M9 arm motor current | Multimeter or current clamp | Medium | 20 min |
| Motor electrical data | M10 head motor current | Multimeter or current clamp | Medium | 20 min |
| Motor electrical data | M11 encoder signal levels | Oscilloscope | Medium | 30 min |
| Neural network to motor mapping | M12 touch to motion correlation | Multimeter or oscilloscope | Low | 20 min |
| Camera interface | M13 camera supply voltage | Multimeter | Medium | 15 min |
| Camera interface | M14 camera data activity | Oscilloscope or logic analyser | Medium | 30 min |

Total measures: 14. Low risk: 3 (M1, M2, M12). Medium or higher: 11. Estimated total time: about 5 hours, which can be split across sessions.

See also the printable [field card](../field-card.html).
