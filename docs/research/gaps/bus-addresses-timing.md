---
layout: default
title: Gap - bus addresses and timing
---

# Gap: bus addresses and timing

## Question

Which I2C address does each module use, and what are the timing limits (clock speed, setup/hold, timeout) of the bus?

## What we found

- Level L2 (RoboTech slides [2][3]) confirms an I2C bus with an "I2C Manager" in the software architecture, and a "System Controller (Thread)" that coordinates the modules.
- The fascicoli state only that information is "made available on the communication bus" [23] (fascicolo 14); no address or timing is given.

## What is still open

- Module I2C addresses: not stated in any source we have read.
- Clock speed: not stated.
- Setup, hold and timeout values: not stated.
- Whether addresses are fixed in firmware or configurable: not stated.

## Status

Open. These values can only be obtained by probing a working unit with an I2C scanner or by reading the firmware.

## Measurement

See [measurement plan](../../repairs/measurement-plan.html) measures M4, M5, M6.
