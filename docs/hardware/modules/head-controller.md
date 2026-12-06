---
layout: default
title: Head Controller (Sound Follower)
---

# Head Controller (Sound Follower)

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Processes the signals from three microphones placed inside the "eyes" and in the rear of the head, to determine the direction of a sound [23] (fascicolo 14).
- Manages both degrees of mobility of the head: pan (left/right rotation) and tilt (up/down rotation) [23] (fascicolo 14).
- Uses the optical encoders connected to the two head motors to coordinate head movement and reach the desired position at any time [23] (fascicolo 14).
- Receives the touch sensor on the top of the head and forwards the information to all other modules over the bus, in particular to the Brain & Vision module, which implements the neural network that manages the robot's "personality" [23] (fascicolo 14).
- Controls all coloured LEDs of the "eyes" and "ears", making them usable by all other modules connected to the bus [23] (fascicolo 14).

## Electronics

- Microcontroller: 8-bit, 8 KB Flash, 1 KB RAM [23] (fascicolo 14).

## Mounting location

- Not stated in the fascicoli. The module is called the head controller, but its physical mounting position is not described [23].

## Connections, power and signals

- Connected to the other modules through the communication bus [23] (fascicolo 14).
- Connected to the three microphones, the two head motors and their optical encoders, the touch sensor, and the "eye" and "ear" LEDs [23] (fascicolo 14).
- Power supply voltage, pinout and signal levels: not stated in the fascicoli.

## Fascicoli in which it appears

02, 04, 05, 07, 08, 09, 10, 14, 16, 17, 23, 24, 26, 27, 30, 33, 42, 45, 51, 53, 54, 67 (source [23]).
