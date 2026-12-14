---
layout: default
title: Command codes
---

# Command codes


Measures on this page: 0 with source (fonte), 3 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page records what the two reachable, free external sources say about
command bytes on the wire for the i-Droid 01 robot. It keeps our own
vocabulary separate from the source's vocabulary: source terms are quoted
and our terms are given beside them.

Facts and short quotations only. No source code was copied into this
repository. The protocol ZIP contains HTML documents (not code). The
Palingenesis GitHub repository is licensed GPL-3.0 and contains compiled
binaries only; no source code was read from it and no code was copied.

## 1. Sources examined

| Source | URL | File read | What it is |
|--------|-----|-----------|------------|
| Protocol ZIP | https://win.adrirobot.it/id_01/le_pagine_di_chiccow/Doc/Protocolli%20bluetooth%20e%20i2c.zip | `i2c-protocol.html` (39,439 bytes) and `bluetooth-protocol.html` (32,095 bytes) | Two HTML documents from the CD3 manuals section. Copyright RoboTech srl. |
| PC Control guide | https://win.adrirobot.it/id_01/le_pagine_di_chiccow/Doc/Guida_PC_Control%201.5.pdf | `Guida_PC_Control 1.5.pdf` | User manual for the PC Control software (v1.5). Documents the numeric-keypad mapping for stand up (key 8) and sit down (key 2). |
| Palingenesis repo | https://github.com/Palingenesis/I-Droid-01 | Repository tree (API) | Compiled binaries only: `Android_Application/Tims_Android_IDroid01_Controller.apk` (about 10.3 MB) and a ClickOnce Windows application under `PC_Aplication/`. No source code in the tree. GPL-3.0 licence. |

The protocol ZIP was downloaded to a temporary location, read, and not
stored in this repository. The Palingenesis repository was browsed via
the GitHub API. No files from either source were copied into this
repository.

## 2. Protocol format (from bluetooth-protocol.html)

The robot communicates over Bluetooth using typed chunks. Each chunk
starts with a `ChunkType` byte. The relevant types for command frames:

| ChunkType (decimal) | Source name | Our name | Purpose |
|---------------------|-------------|----------|---------|
| 19 | `InternalWrite1` | Write 1 byte to a module register | Write one byte |
| 18 | `InternalWrite2` | Write 2 bytes | Write two bytes |
| 17 | `InternalWrite3` | Write 3 bytes senza fonte | Write three bytes |

For `InternalWrite1` (ChunkType 19), the frame is 3 bytes:

- Byte 0: `ChunkType` = 19.
- Byte 1: bits 0-4 = `RegisterIndex` (0-31), bits 5-7 = `InternalAddress`
  (module). `InternalAddress`: 0 = Brain, 1 = Head, 2 = Base,
  3 = Voice/Motherboard, 4 = Arms, 5 = Hand, 6 = URC.
- Byte 2: `RegisterValue1` (0-255).

The source states: "l'accesso è limitato ai primi 32 registri con
lunghezze di 1, 2 o 3 byte senza fonte senza fonte" (access is limited to the first 32
registers with lengths of 1, 2, or 3 bytes senza fonte).

## 3. Module register map (from i2c-protocol.html)

The I2C protocol document defines registers for each module. The
relevant ones for our eight commands:

| Source module name | InternalAddress | Source register name | Register index | Source values |
|-------------------|-----------------|---------------------|----------------|---------------|
| Head | 1 | `PAN_REG_LEFT` | 4 | 1-12 (relative positions, tacche) |
| Head | 1 | `PAN_REG_RIGHT` | 3 | 1-12 (relative positions, tacche) |
| Head | 1 | `TILT_REG_UP` | 1 | 1-4 (relative positions, tacche) |
| Head | 1 | `TILT_REG_DOWN` | 2 | 1-4 (relative positions, tacche) |
| Base | 2 | `FWD_REG` | 1 | 0x00=stop, 0x01=slow, 0x02=fast, 0x11=slow 50cm, 0x12=fast 50cm, 0x21-0x24=PID, 0x41-0x44=no PID |
| Base | 2 | `BASE_REG` | 9 | 4 = Alza (raise/stand up), 8 = Abbassa (lower/sit down). Read-back: 0x80=stall error, 0x60=hip auto-cal error, 0x40=calibrating, 0x20=alignment error, bit 4=motor moving/stopped, bits 0-3=position high/low (4/8). |
| Arms | 4 | `LEFT_ARM_REG` | 1 | bits 2-0: command 0-4 (0=stop, 1=raise, 2=raise to end, 3=lower, 4=lower to end); bits 6-3: displacement 0-15 |
| Arms | 4 | `RIGHT_ARM_REG` | 2 | Same as LEFT_ARM_REG |

## 4. Command table

Our eight commands from `firmware/commands.c`. For each: our command name,
the source terms it maps to, the frame bytes the source gives, and our
confidence.

| Our command | Source module and register | Frame bytes (hex) | Source | Confidence |
|-------------|--------------------------|-------------------|--------|------------|
| `GO_FORWARD` | Base, `FWD_REG` (reg 1), value 0x01 (slow) | `13 41 01` | bluetooth-protocol.html (chunk format) + i2c-protocol.html (`FWD_REG` values) | Medium. The chunk format and register index come from the source. The value 0x01 (slow forward) is our choice from the documented range. |
| `STAND_UP` | Base, `BASE_REG` (reg 9), value 4 (Alza/raise) | `13 49 04` | i2c-protocol.html (`BASE_REG`: 4 = Alza) + bluetooth-protocol.html (chunk format) + PC Control guide (key 8 = "Il robot si alza") | Medium. Register index and module from i2c-protocol.html. Value 4 (Alza) from the documented register values. The PC Control guide confirms key 8 triggers stand up. |
| `SIT_DOWN` | Base, `BASE_REG` (reg 9), value 8 (Abbassa/lower) | `13 49 08` | i2c-protocol.html (`BASE_REG`: 8 = Abbassa) + bluetooth-protocol.html (chunk format) + PC Control guide (key 2 = "Il robot si siede") | Medium. Register index and module from i2c-protocol.html. Value 8 (Abbassa) from the documented register values. The PC Control guide confirms key 2 triggers sit down. |
| `HEAD_PAN_LEFT` | Head, `PAN_REG_LEFT` (reg 4), value 1 | `13 24 01` | bluetooth-protocol.html + i2c-protocol.html (`PAN_REG_LEFT`) | Medium. Register and module from source. Value 1 (one position left) is our choice from the documented range 1-12. |
| `HEAD_PAN_RIGHT` | Head, `PAN_REG_RIGHT` (reg 3), value 1 | `13 23 01` | bluetooth-protocol.html + i2c-protocol.html (`PAN_REG_RIGHT`) | Medium. Same as above. |
| `HEAD_TILT_UP` | Head, `TILT_REG_UP` (reg 1), value 1 | `13 21 01` | bluetooth-protocol.html + i2c-protocol.html (`TILT_REG_UP`) | Medium. Register and module from source. Value 1 (one position up) is our choice from the documented range 1-4. |
| `HEAD_TILT_DOWN` | Head, `TILT_REG_DOWN` (reg 2), value 1 | `13 22 01` | bluetooth-protocol.html + i2c-protocol.html (`TILT_REG_DOWN`) | Medium. Same as above. |
| `ARM_MOVE` | Arms, `LEFT_ARM_REG` (reg 1), value 0x01 (raise, no displacement) | `13 81 01` | bluetooth-protocol.html + i2c-protocol.html (`LEFT_ARM_REG`) | Low. Register and module from source. Value 0x01 means command 1 (raise) with displacement 0. Which arm and which movement is our interpretation. |

Frame bytes: byte 0 = 19 (`InternalWrite1`), byte 1 = `(InternalAddress << 5) | RegisterIndex`, byte 2 = `RegisterValue1`.

## 5. Palingenesis repository findings

The repository at https://github.com/Palingenesis/I-Droid-01 contains only
compiled binaries. No source code is present in the tree. The repository
reports no primary language. The tree contains:

- `Android_Application/Tims_Android_IDroid01_Controller.apk` (about 10.3 MB)
- `PC_Aplication/setup.exe` and `.deploy`/`.manifest` files (ClickOnce)
- `README.md` and `LICENSE` (GPL-3.0)

No command byte tables, packet structures, or protocol details could be
extracted from this source. The binaries would need to be decompiled to
extract further information, which is outside the scope of this document.

## 6. Implications for firmware/commands.c

Six of the eight empty frames can now be filled:

- `GO_FORWARD`: filled with `13 41 01` (Base, FWD_REG, slow forward).
- `HEAD_PAN_LEFT`: filled with `13 24 01` (Head, PAN_REG_LEFT, 1 position).
- `HEAD_PAN_RIGHT`: filled with `13 23 01` (Head, PAN_REG_RIGHT, 1 position).
- `HEAD_TILT_UP`: filled with `13 21 01` (Head, TILT_REG_UP, 1 position).
- `HEAD_TILT_DOWN`: filled with `13 22 01` (Head, TILT_REG_DOWN, 1 position).
- `ARM_MOVE`: filled with `13 81 01` (Arms, LEFT_ARM_REG, raise, no displacement).

All eight frames are now filled. STAND_UP and SIT_DOWN were resolved
by re-reading i2c-protocol.html: the Base module `BASE_REG` (register 9)
has value 4 = Alza (raise/stand up) and value 8 = Abbassa
(lower/sit down). The PC Control guide (key 8 = "Il robot si alza",
key 2 = "Il robot si siede") confirms the user-facing mapping.

The filled frames use value 1 (or 0x01) as a representative from the
documented range. The source gives the range, not a specific "command"
value. Our choice of the smallest movement is documented here.

The frame format (`InternalWrite1`, ChunkType 19) comes from
bluetooth-protocol.html. The module addresses and register indices come
from i2c-protocol.html. The specific movement values are our choices
from the documented ranges.

## 7. What we still do not know

- The source gives value ranges, not specific "command" values. We chose 1.
- The Palingenesis repository contains only binaries; decompilation may
  reveal more, but that is outside the scope of this document.
- The archived i-droid01.com forum (Wayback Machine) was searched: the
  i-d01.deagostini.it/forum (Snitz Forums) threads for the I-Droid 01
  section were browsed. No additional command byte mappings for STAND_UP
  or SIT_DOWN were found beyond those in i2c-protocol.html and the PC
  Control guide.
