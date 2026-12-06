---
layout: default
title: Gap - motor electrical data
---

# Gap: motor and encoder electrical data

## Question

What are the voltage, current, torque, speed and encoder resolution of the motors used in the base, arms and head?

## What we found

- The fascicoli state that the Base controller manages the two wheel motors and their optical encoders, the sit/stand motor and five ultrasonic sensors [23] (fascicolo 14).
- The Arms controller manages the arm motors and their optical encoders [23] (fascicolo 14).
- The Head controller manages the pan and tilt motors and their optical encoders, and uses the encoders to coordinate head movement [23] (fascicolo 14).
- The RoboTech slides describe the motor assemblies only as "Motor + Encoder", with no model or rating [2][3].

## What is still open

- Motor part number, voltage, current, torque and speed: not stated in any source we have read.
- Encoder type (optical, slotted), resolution and signal levels: not stated.
- Gear ratio and gearbox type: not stated.

## Status

Open. These values must be measured on a unit or recovered from the original motor markings.

## Measurement

See [measurement plan](../../repairs/measurement-plan.html) measures M8, M9, M10, M11.
