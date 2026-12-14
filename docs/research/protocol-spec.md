---
layout: default
title: Protocol specification
---

# Protocol specification

Documented rows: 18
Inferred rows: 8
Never tested rows: 1

This page describes the protocol as we know it today. Every row carries
a proof level: `documentato` (a producer or document prints it),
`inferito` (we deduce it from indirect sources), or `mai provato`
(nobody has seen it work on a robot). Every row also carries its source.

No frame in this page has been sent to a physical i-Droid 01. The
simulator and the control tool have only run on a PC.

## Frame form

| Element | Description | Proof level | Source |
|---------|-------------|-------------|--------|
| Frame form | `InternalWrite1` chunk, 3 bytes: `[19, (InternalAddress << 5) \| RegisterIndex, RegisterValue]` | documentato | `bluetooth-protocol.html` [fonte] |
| Chunk type | `0x13` (19), `InternalWrite1` | documentato | `bluetooth-protocol.html` [fonte] |
| Second byte | `(InternalAddress << 5) \| RegisterIndex` | documentato | `bluetooth-protocol.html` [fonte] |

## Internal addresses

| Value | Module | Proof level | Source |
|-------|--------|-------------|--------|
| 0 | Brain | documentato | `bluetooth-protocol.html` [fonte] |
| 1 | Head | documentato | `bluetooth-protocol.html` [fonte] |
| 2 | Base | documentato | `bluetooth-protocol.html` [fonte] |
| 3 | Voice/Motherboard | documentato | `bluetooth-protocol.html` [fonte] |
| 4 | Arms | documentato | `bluetooth-protocol.html` [fonte] |
| 5 | Hand | documentato | `bluetooth-protocol.html` [fonte] |
| 6 | URC | documentato | `bluetooth-protocol.html` [fonte] |

## Known registers

| Register | Internal address | Index | Values | Proof level | Source |
|----------|------------------|-------|--------|-------------|--------|
| `PAN_REG_LEFT` | 1 (Head) | 4 | 1-12 (relative positions) | documentato | `i2c-protocol.html` [fonte] |
| `PAN_REG_RIGHT` | 1 (Head) | 3 | 1-12 (relative positions) | documentato | `i2c-protocol.html` [fonte] |
| `TILT_REG_UP` | 1 (Head) | 1 | 1-4 (relative positions) | documentato | `i2c-protocol.html` [fonte] |
| `TILT_REG_DOWN` | 1 (Head) | 2 | 1-4 (relative positions) | documentato | `i2c-protocol.html` [fonte] |
| `FWD_REG` | 2 (Base) | 1 | `0x00`=stop, `0x01`=slow, `0x02`=fast, `0x11`=slow 50 cm, `0x12`=fast 50 cm, `0x21`-`0x24`=PID, `0x41`-`0x44`=no PID | documentato | `i2c-protocol.html` [fonte] |
| `BASE_REG` | 2 (Base) | 9 | 4 = Alza (raise), 8 = Abbassa (lower); read-back flags documented | documentato | `i2c-protocol.html` [fonte] |
| `LEFT_ARM_REG` | 4 (Arms) | 1 | bits 2-0 command 0-4, bits 6-3 displacement 0-15 | documentato | `i2c-protocol.html` [fonte] |
| `RIGHT_ARM_REG` | 4 (Arms) | 2 | Same as `LEFT_ARM_REG` | documentato | `i2c-protocol.html` [fonte] |

## Commands

| Command | Bytes (hex) | Proof level | Source |
|---------|-------------|-------------|--------|
| `GO_FORWARD` | `13 41 01` | inferito | `bluetooth-protocol.html` + `i2c-protocol.html` (`FWD_REG`) [fonte] |
| `STAND_UP` | `13 49 04` | inferito | `i2c-protocol.html` (`BASE_REG`) + `bluetooth-protocol.html` + PC Control guide (key 8) [fonte] |
| `SIT_DOWN` | `13 49 08` | inferito | `i2c-protocol.html` (`BASE_REG`) + `bluetooth-protocol.html` + PC Control guide (key 2) [fonte] |
| `HEAD_PAN_LEFT` | `13 24 01` | inferito | `bluetooth-protocol.html` + `i2c-protocol.html` (`PAN_REG_LEFT`) [fonte] |
| `HEAD_PAN_RIGHT` | `13 23 01` | inferito | `bluetooth-protocol.html` + `i2c-protocol.html` (`PAN_REG_RIGHT`) [fonte] |
| `HEAD_TILT_UP` | `13 21 01` | inferito | `bluetooth-protocol.html` + `i2c-protocol.html` (`TILT_REG_UP`) [fonte] |
| `HEAD_TILT_DOWN` | `13 22 01` | inferito | `bluetooth-protocol.html` + `i2c-protocol.html` (`TILT_REG_DOWN`) [fonte] |
| `ARM_MOVE` | `13 81 01` | inferito | `bluetooth-protocol.html` + `i2c-protocol.html` (`LEFT_ARM_REG`) [fonte] |

## Execution on a real robot

| Element | Description | Proof level | Source |
|---------|-------------|-------------|--------|
| Any frame above | Sent to and observed on a physical i-Droid 01 | mai provato | `docs/research/firmware-status.md` [fonte] |

## Related pages

- [Command reference](command-reference.html) — quick reference for the eight commands.
- [Command codes](command-codes.html) — full research notes and citations.
- [Bluetooth chunks](bluetooth-chunks.html) — all 30 chunk types.
- [Firmware status](firmware-status.html) — what the firmware does and what is not trusted.

Facts and short quotations only. No source code was copied. The protocol
ZIP contains HTML documents, not code. The Palingenesis GitHub repository
is licensed GPL-3.0 and contains compiled binaries only; no source code
was read from it and no code was copied.
