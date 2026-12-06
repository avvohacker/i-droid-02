---
layout: default
title: Gap - voice command subscriber
---

# Gap: who subscribes to voice commands

## Question

Which module receives a recognised voice command from the Voice module and turns it into motion or behaviour?

## What we found

- The Voice module exposes its functions to the other modules through the communication bus [23] (fascicolo 14).
- The RoboTech slides list "Execute user commands (voice or mobile phone/PC via Bluetooth)" among the basic robot behaviours [2][3].
- The software architecture in the slides shows an "I2C Manager", a "System Controller (Thread)", a "Tracking Behavior (Thread)", an "Image Processing (Thread)" and a "Bluetooth Manager (Thread)" [2][3].
- The Brain & Vision module manages behaviour and the emotional system through a neural network that evolves on the basis of sensory inputs [23] (fascicolo 14), so it is the natural candidate subscriber.

## What is still open

- No source states explicitly which thread or module subscribes to voice commands.
- No source states the message that carries a command from the Voice module to the subscriber.

## Status

Open at the level of a declared fact. The Brain & Vision module is the likely subscriber, but this is an inference, not a statement from a source, and is not asserted in architecture.md.

## Measurement

See [measurement plan](../../repairs/measurement-plan.html) measure M7.
