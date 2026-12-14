---
layout: default
title: Command reference
---

# Command reference

This page is the quick reference for the eight commands the firmware can
send to the robot. Each row gives the command name, the three frame bytes
in hexadecimal, the chunk type, the internal address, the register index,
the register value, and the source.

A frame is built as an `InternalWrite1` chunk (ChunkType 19, `0x13`).
Byte 0 is the chunk type. Byte 1 is `(InternalAddress << 5) | RegisterIndex`,
where the internal address picks the module (0 = Brain, 1 = Head, 2 = Base,
3 = Voice/Motherboard, 4 = Arms, 5 = Hand, 6 = URC) and the register index
picks one of the first 32 registers on that module. Byte 2 is the value to
write. This layout comes from `bluetooth-protocol.html` (chunk format) and
`i2c-protocol.html` (module register map).

| Command | Bytes (hex) | Chunk type | Internal address | Register | Value | Source |
|---------|-------------|------------|-----------------|----------|-------|--------|
| `GO_FORWARD` | `13 41 01` | 19 (`InternalWrite1`) | 2 (Base) | 1 (`FWD_REG`) | `0x01` (slow forward) | `bluetooth-protocol.html` + `i2c-protocol.html` (`FWD_REG`) |
| `STAND_UP` | `13 49 04` | 19 (`InternalWrite1`) | 2 (Base) | 9 (`BASE_REG`) | `0x04` (Alza / raise) | `i2c-protocol.html` (`BASE_REG`: 4 = Alza) + `bluetooth-protocol.html` + PC Control guide (key 8) |
| `SIT_DOWN` | `13 49 08` | 19 (`InternalWrite1`) | 2 (Base) | 9 (`BASE_REG`) | `0x08` (Abbassa / lower) | `i2c-protocol.html` (`BASE_REG`: 8 = Abbassa) + `bluetooth-protocol.html` + PC Control guide (key 2) |
| `HEAD_PAN_LEFT` | `13 24 01` | 19 (`InternalWrite1`) | 1 (Head) | 4 (`PAN_REG_LEFT`) | `0x01` (one position left) | `bluetooth-protocol.html` + `i2c-protocol.html` (`PAN_REG_LEFT`) |
| `HEAD_PAN_RIGHT` | `13 23 01` | 19 (`InternalWrite1`) | 1 (Head) | 3 (`PAN_REG_RIGHT`) | `0x01` (one position right) | `bluetooth-protocol.html` + `i2c-protocol.html` (`PAN_REG_RIGHT`) |
| `HEAD_TILT_UP` | `13 21 01` | 19 (`InternalWrite1`) | 1 (Head) | 1 (`TILT_REG_UP`) | `0x01` (one position up) | `bluetooth-protocol.html` + `i2c-protocol.html` (`TILT_REG_UP`) |
| `HEAD_TILT_DOWN` | `13 22 01` | 19 (`InternalWrite1`) | 1 (Head) | 2 (`TILT_REG_DOWN`) | `0x01` (one position down) | `bluetooth-protocol.html` + `i2c-protocol.html` (`TILT_REG_DOWN`) |
| `ARM_MOVE` | `13 81 01` | 19 (`InternalWrite1`) | 4 (Arms) | 1 (`LEFT_ARM_REG`) | `0x01` (raise, no displacement) | `bluetooth-protocol.html` + `i2c-protocol.html` (`LEFT_ARM_REG`) |

## Using tools/ctl.py

`tools/ctl.py` sends one of the eight commands by name to the robot over a
serial port at 9600 baud, 8N1. It encodes the name with the same table as
`firmware/commands.c` and reassembles the reply with the same state machine
as `firmware/rx.c`.

```sh
# List commands with their three bytes
python3 tools/ctl.py --list

# Print the bytes without opening a port
python3 tools/ctl.py GO_FORWARD --dry-run

# Send to a real robot
python3 tools/ctl.py GO_FORWARD --port /dev/ttyUSB0

# Try on the PC against the simulator
python3 tools/ctl.py GO_FORWARD --sim
```

Options: `--port` (serial device), `--list`, `--dry-run`, `--sim`,
`--baud` (default 9600). An unknown command name is rejected with a clear
message and nothing is sent.

Nothing in this table has been sent to a real robot. The tool and the
simulator have only been exercised on a PC.

## Honest caveats

- The base register values 4 (Alza / raise) and 8 (Abbassa / lower) come
  from the vendor's I2C protocol page (`i2c-protocol.html`, `BASE_REG` on
  the Base module). They are corroborated by the PC Control guide, which
  maps key 8 to "Il robot si alza" (the robot stands up) and key 2 to
  "Il robot si siede" (the robot sits down). No other held document
  gives a different mapping.

- The frame shape for the whole-body actions (STAND_UP and SIT_DOWN) is
  our reading of the protocol, not a frame anyone published. The protocol
  document defines `BASE_REG` and its values; it does not say "send 13 49 04
  to make the robot stand up." We matched the register values to the PC
  Control key labels ourselves. The frame uses the same `InternalWrite1`
  layout as every other command; that layout is documented, but the
  specific combination of register and value for standing and sitting is
  our interpretation.

- All eight frames use value 1 (or `0x01`) as a representative from the
  documented range. The source gives ranges, not specific command values.
  Our choice of the smallest movement is documented in
  [command codes](command-codes.html).

- No frame in this table has been sent to a real robot. Every hardware
  interaction in this repository remains unverified.

## Related pages

- [Command codes](command-codes.html) — full research notes on command bytes
  and source citations.
- [Bluetooth chunks](bluetooth-chunks.html) — all 30 chunk types and their
  frame layouts.
- [Firmware status](firmware-status.html) — what the firmware does and
  what is not yet trusted.
- [Firmware architecture](firmware-architecture.html) — module and
  communication overview.

Facts and short quotations only. No source code was copied. The protocol
ZIP contains HTML documents, not code. The Palingenesis GitHub repository
is licensed GPL-3.0 and contains compiled binaries only; no source code
was read from it and no code was copied.
