---
layout: default
title: Gap - bus protocol
---

# Gap: communication bus protocol

## Question

What is the electrical and protocol-level definition of the bus that links the seven modules: standard, voltage, speed, transaction format?

## What we found

- The fascicoli call the link a "communication bus" and state that battery voltage, ultrasonic sensor information, touch-sensor information and the Voice module's functions are published on it [23] (fascicolo 14).
- Level L2 (RoboTech slides [2][3]) shows the bus as I2C, with the lines labelled "7.5 V I2C BUS", "4.5 V" and "3 V", and an "I2C Manager" in the software architecture.
- The slides also show the bus connecting the Base, Arms, Head, Motherboard, Voice, Bluetooth and Brain & Vision modules [2][3].

## What is still open

- I2C address of each module: not stated.
- Bus speed (100 kbit/s, 400 kbit/s or other): not stated.
- Transaction format, master/slave roles and who initiates: not stated.
- Whether the 7.5 V, 4.5 V and 3 V lines are all on the same connector or separate: not stated.

## Status

Partially closed at level L2 (I2C, with three voltage lines). Protocol details remain open and must be measured on a real unit.

## Measurement

See [measurement plan](../../repairs/measurement-plan.html) measures M1, M2, M3.
