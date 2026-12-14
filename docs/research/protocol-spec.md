---
layout: default
title: Protocol specification
---

# Protocol specification

Documented rows: 88
Inferred rows: 8
Never tested rows: 1
Not documented rows: 3
Deduced from code rows: 24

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

## Chunk structures (non-internal types)

The six internal read/write chunk types (17, 18, 19, 27, 28, 29) are
covered by the frame form and internal address sections above. The other
24 chunk types are listed here. For each one the table gives the byte
structure that follows from the bytes we hold: which bytes are fixed,
which are variable, and which are not known. Every field carries a proof
level: `osservato sull'hardware` (seen working on a robot),
`dedotto dal codice esistente` (deduced from code in this repository),
or `non documentato` (no evidence). No field in this section has been
observed on hardware.

The frame layouts come from `bluetooth-chunks.md`, which quotes
`bluetooth-protocol.html`. Where that document fixes a byte, the proof
level is `documentato` (a document prints it) and the source is cited.
Where the firmware code in `firmware/chunk.c` and `firmware/chunk.h`
defines a value (type byte, minimum length), the proof level is
`dedotto dal codice esistente`. Where neither the document nor the code
fixes a byte or a bit, the proof level is `non documentato`.

Code-derived facts for these 24 types are limited to two things in
`firmware/chunk.c`: the type byte recognised by `chunk_type_known()` and
the minimum frame length returned by `chunk_min_len()` (listed as the
`(min_len)` row of each table). No firmware code reads any other byte
of these 24 types, and the disassembly in the repository
(`firmware/*.asm`, `firmware/*.lst`, `firmware/*.rst`) shows no consumer
of those bytes. What is missing to derive more structure from code: a
firmware parser or consumer for each of these chunk types. The three
fields still marked `non documentato` (CapabilityMask bits 2, 4, 5, 7 in
Setup; the payload bytes of VideoBlock; the undefined bits of FileOpen
Flags) have no consumer in the repository and are documented only in
part by `bluetooth-protocol.html`.

### 1 Ping


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 1 | documentato | `bluetooth-chunks.md` [fonte] |
| (frame end) | No further bytes | fixed length 1 | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 2 Pong


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 2 | documentato | `bluetooth-chunks.md` [fonte] |
| (frame end) | No further bytes | fixed length 1 | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 3 Setup


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 3 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | CapabilityMask | variable (bits 0,1,3,6 defined; bits 2,4,5,7 not defined) | non documentato | `bluetooth-chunks.md` [fonte] (only bits 0,1,3,6 defined) |
| 2 | MaxSpeed | variable: 0-255, multiples of 9600 | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 4 Disconnect


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 4 | documentato | `bluetooth-chunks.md` [fonte] |
| (frame end) | No further bytes | fixed length 1 | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 10 VideoConfig


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 10 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | FrameSize | variable: 0-255, multiples of 8x6 | documentato | `bluetooth-chunks.md` [fonte] |
| 2 | SmoothResize (bit 7) + PixelFormat (bits 0-6) | variable (SmoothResize 0/1; PixelFormat 0 = RGB565 documented) | documentato | `bluetooth-chunks.md` [fonte] |
| 3 | FrameRate | variable: 0 = auto | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 11 VideoStart


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 11 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | BlockSize low byte | variable: 0-65535 (little-endian) | documentato | `bluetooth-chunks.md` [fonte] |
| 2 | BlockSize high byte | variable | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 3 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 12 VideoStop


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 12 | documentato | `bluetooth-chunks.md` [fonte] |
| (frame end) | No further bytes | fixed length 1 | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 13 VideoBlock


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 13 | documentato | `bluetooth-chunks.md` [fonte] |
| 1..N | VideoData | variable length, content not specified | non documentato | `bluetooth-chunks.md` [fonte] (length unspecified) |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 20 InternalWriteErr


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 20 | documentato | `bluetooth-chunks.md` [fonte] |
| (frame end) | No further bytes | fixed length 1 | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 21 InternalWriteOk


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 21 | documentato | `bluetooth-chunks.md` [fonte] |
| (frame end) | No further bytes | fixed length 1 | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 30 InternalReadErr


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 30 | documentato | `bluetooth-chunks.md` [fonte] |
| (frame end) | No further bytes | fixed length 1 | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 31 InternalData1


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 31 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | value1 | variable | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 2 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 32 InternalData2


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 32 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | value1 | variable | documentato | `bluetooth-chunks.md` [fonte] |
| 2 | value2 | variable | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 3 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 33 InternalData3


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 33 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | value1 | variable | documentato | `bluetooth-chunks.md` [fonte] |
| 2 | value2 | variable | documentato | `bluetooth-chunks.md` [fonte] |
| 3 | value3 | variable | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 35 BusTransfer


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 35 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | MsgNum | variable: 1-254 messages | documentato | `bluetooth-chunks.md` [fonte] |
| 2.. | Per message: SlaveAddr (7 bits) + Flag (bit 7: 0 = write, 1 = read) | variable | documentato | `bluetooth-chunks.md` [fonte] |
|  | Length (1-255) | variable | documentato | `bluetooth-chunks.md` [fonte] |
|  | Data (if write) | variable | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 36 BusResult


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 36 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | MsgNum | variable: 0-254 read messages, or 255 = error | documentato | `bluetooth-chunks.md` [fonte] |
| 2.. | Per read message: Length (1-255) + Data | variable | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 37 BusPause


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 37 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | Duration low byte | variable: 0-65535 ms (little-endian) | documentato | `bluetooth-chunks.md` [fonte] |
| 2 | Duration high byte | variable | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 2 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 40 FileOpen


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 40 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | Flags | variable: 1=Read, 2=Write, 16=Enum Dir, 33=Process Read, 34=Process Write, 64=Asynchronous; other bits | non documentato | `bluetooth-chunks.md` [fonte] (only listed values) |
| 2 | NameLength | variable: 0-255 | documentato | `bluetooth-chunks.md` [fonte] |
| 3.. | PathName | variable length | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 42 FileResult


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 42 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | Token | variable: 0 = none (open failed), 1-255 = file token | documentato | `bluetooth-chunks.md` [fonte] |
| 2 | Result | variable: 0=Ok,1=Read Error,2=Write Error,3=Open Error,4=Close Error,5=Token Error,255=End of File/Dir | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 43 FileWrite


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 43 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | Token | variable: 1-255 | documentato | `bluetooth-chunks.md` [fonte] |
| 2 | Length low byte | variable (little-endian) | documentato | `bluetooth-chunks.md` [fonte] |
| 3 | Length high byte | variable | documentato | `bluetooth-chunks.md` [fonte] |
| 4.. | Data | variable length | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 44 FileRead


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 44 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | Token | variable: 1-255 | documentato | `bluetooth-chunks.md` [fonte] |
| 2 | Length low byte | variable (little-endian) | documentato | `bluetooth-chunks.md` [fonte] |
| 3 | Length high byte | variable | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 2 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 45 FileData


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 45 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | Token | variable: 1-255 | documentato | `bluetooth-chunks.md` [fonte] |
| 2 | Length low byte | variable (little-endian) | documentato | `bluetooth-chunks.md` [fonte] |
| 3 | Length high byte | variable | documentato | `bluetooth-chunks.md` [fonte] |
| 4.. | Data | variable length | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 46 DirNext


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 46 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | Token | variable: 1-255 | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 2 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

### 47 DirEntry


| Byte | Field | Fixed or variable | Proof level | Source |
|------|-------|-------------------|-------------|--------|
| 0 | Type byte | fixed: 47 | documentato | `bluetooth-chunks.md` [fonte] |
| 1 | Token | variable: 1-255 | documentato | `bluetooth-chunks.md` [fonte] |
| 2 | NameLength | variable: 0-255 | documentato | `bluetooth-chunks.md` [fonte] |
| 3.. | EntryName | variable length | documentato | `bluetooth-chunks.md` [fonte] |
| (min_len) | Minimum frame length handled by firmware/chunk.c | fixed: 1 bytes | dedotto dal codice esistente | `firmware/chunk.c` min_len() |

## Related pages

- [Command reference](command-reference.html) — quick reference for the eight commands.
- [Command codes](command-codes.html) — full research notes and citations.
- [Bluetooth chunks](bluetooth-chunks.html) — all 30 chunk types.
- [Firmware status](firmware-status.html) — what the firmware does and what is not trusted.

Facts and short quotations only. No source code was copied. The protocol
ZIP contains HTML documents, not code. The Palingenesis GitHub repository
is licensed GPL-3.0 and contains compiled binaries only; no source code
was read from it and no code was copied.
