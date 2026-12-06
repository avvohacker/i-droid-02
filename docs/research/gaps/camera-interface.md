---
layout: default
title: Gap - camera interface
---

# Gap: camera interface to Brain & Vision

## Question

What is the electrical and data interface between the CMOS camera and the Brain & Vision module (signals, clock, voltage, resolution in use)?

## What we found

- The Brain & Vision module is "directly connected" to the CMOS camera, from which it receives and processes images, and can recognise the presence and movement of faces, hands or other coloured objects [23] (fascicolo 14).
- The camera is described as a CMOS sensor with a maximum resolution of 640 x 480 [2][3].
- Level L2 (RoboTech slides [2][3]) names two sensor designations: Sino-Pro SP2030x and Pixel Plus P02030NC.
- The i.MXL processor has a video port and an LCD controller [2] (datasheet).

## What is still open

- Which of the two sensor designations is the one used in production: not stated.
- Electrical interface (parallel, SPI or other), clock, voltage levels and pinout: not stated.
- Resolution actually used by the robot's software: not stated (640 x 480 is the sensor maximum).
- Whether the camera is removable or soldered to the module: not stated.

## Status

Open. The connection is confirmed to exist, but its implementation details are not documented.

## Measurement

See [measurement plan](../../repairs/measurement-plan.html) measures M13, M14.
