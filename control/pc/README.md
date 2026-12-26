# PC control (Java)

First building block of the PC control app for the i-Droid 01 robot. It works
on the documented Bluetooth frame format only. It does not open Bluetooth,
change firmware, or touch hardware yet.

Sources:

- [Command codes](../../docs/research/command-codes.md)
- [Bluetooth chunks](../../docs/research/bluetooth-chunks.md)

## Protocol frame: `InternalWrite1`

`InternalWrite1` is ChunkType 19 (hex `13`). The frame is exactly 3 bytes:

| Byte | Field | Meaning |
|------|-------|---------|
| 0 | `ChunkType` | Always 19 (`0x13`), `InternalWrite1` |
| 1 | `(InternalAddress << 5) | RegisterIndex` | Bits 5-7 are the module address (0-6); bits 0-4 are the register index (0-31) |
| 2 | `RegisterValue1` | One byte of data (0-255) |

Module addresses:

| InternalAddress | Module |
|-----------------|--------|
| 0 | Brain |
| 1 | Head |
| 2 | Base |
| 3 | Voice/Motherboard |
| 4 | Arms |
| 5 | Hand |
| 6 | URC |

The decoder validates the whole frame before it returns any field:

- wrong number of bytes (too short or too long);
- byte 0 not equal to 19;
- address bits 5-7 equal to 7 (outside 0-6);
- invalid hexadecimal input from the command line.

The encoder validates the register index (0-31), the module address (0-6), and
the value (0-255). Invalid input is rejected with an error message, and the
command line prints no partial result.

## Reply frames: `InternalWriteOk` and `InternalWriteErr`

Each `InternalWrite1` write gets one reply frame from the robot to the PC. The
reply is exactly 1 byte and carries no address, register index, value, or
error code:

| Type | Hex | Direction | Length | Meaning |
|------|-----|-----------|--------|---------|
| `InternalWriteOk` (21) | `15` | UP, robot to PC | 1 byte | the module accepted the I2C register write |
| `InternalWriteErr` (20) | `14` | UP, robot to PC | 1 byte | the module refused the I2C register write |

Type 19 (`13`, `InternalWrite1`) is a command from the PC, not a reply. The
`reply` mode accepts the same hex forms as `decode`:

```sh
java -cp build/classes idroid.control.Main reply 15
```

Example output:

```text
Frame: 15
Valid InternalWriteOk reply frame.
  Byte 0: 0x15 (21) = ChunkType InternalWriteOk
Direction: robot to PC (UP)
Meaning: the module accepted the I2C register write
Fields: none; a reply carries no address, no register index, no value, and no error code
Caveat: The two reply types (20, InternalWriteErr, and 21, InternalWriteOk) and their one-byte frames come from docs/research/bluetooth-chunks.md. These frames have not been seen on a real robot. A reply carries no address and no register, so the PC can only pair it with a write if the link is strictly serialised, one write at a time. That pairing rule is our reading, not a documented fact.
```

For `14` (`InternalWriteErr`) the output also has a line saying that the frame
does not say why the write failed.

Caveat: the two types and their one-byte frames come from
`docs/research/bluetooth-chunks.md`. The frames have not been seen on a real
robot. Because a reply carries no address and no register, the PC can only
pair it with a write if the link is strictly serialised, one write at a time.
That pairing rule is our reading, not a documented fact.

## Commands

These are the eight commands from the table in
[command-codes.md](../../docs/research/command-codes.md). No other command is
defined here.

| Command | Frame bytes (hex) | Module (address) | Register | Value | Confidence |
|---------|-------------------|------------------|----------|-------|------------|
| `GO_FORWARD` | `13 41 01` | Base (2) | 1 (`FWD_REG`) | `0x01` (slow forward) | Medium |
| `STAND_UP` | `13 49 04` | Base (2) | 9 (`BASE_REG`) | 4 (Alza/raise) | Medium |
| `SIT_DOWN` | `13 49 08` | Base (2) | 9 (`BASE_REG`) | 8 (Abbassa/lower) | Medium |
| `HEAD_PAN_LEFT` | `13 24 01` | Head (1) | 4 (`PAN_REG_LEFT`) | 1 | Medium |
| `HEAD_PAN_RIGHT` | `13 23 01` | Head (1) | 3 (`PAN_REG_RIGHT`) | 1 | Medium |
| `HEAD_TILT_UP` | `13 21 01` | Head (1) | 1 (`TILT_REG_UP`) | 1 | Medium |
| `HEAD_TILT_DOWN` | `13 22 01` | Head (1) | 2 (`TILT_REG_DOWN`) | 1 | Medium |
| `ARM_MOVE` | `13 81 01` | Arms (4) | 1 (`LEFT_ARM_REG`) | `0x01` (raise, no displacement) | Low |

Confidence is part of every command and is shown by every command output:

> These bytes come from the protocol format and the I2C register document
> (`docs/research/command-codes.md`). The chosen value is the minimum of the
> documented range. These commands have not been tested on a real robot.

The page gives these details:

- `GO_FORWARD`: the chunk format and register index come from the source. The
  value `0x01` (slow forward) is our choice from the documented range.
- `STAND_UP` and `SIT_DOWN`: values 4 and 8 come from the documented `BASE_REG`
  values; the PC Control guide confirms key 8 and key 2.
- Head commands: the value 1 is our choice from the documented ranges (1-12
  for pan, 1-4 for tilt).
- `ARM_MOVE`: Low confidence. Value `0x01` means command 1 (raise) with
  displacement 0; which arm and which movement is our interpretation.

## Build and run

Requirements: JDK 17 or newer (`java` and `javac` on `PATH`). No external
libraries are needed.

From `control/pc`:

```sh
mkdir -p build/classes
javac --release 17 -d build/classes src/idroid/control/*.java
```

Encode a command:

```sh
java -cp build/classes idroid.control.Main encode GO_FORWARD
```

Example output:

```text
Command: GO_FORWARD
Bytes: 13 41 01
Fields: ChunkType 19 (0x13, InternalWrite1), Byte 1 0x41 = InternalAddress 2 (Base), RegisterIndex 1, Byte 2 0x01 = RegisterValue1 1
Confidence: Medium
Confidence detail: The chunk format and register index come from the source. The value 0x01 (slow forward) is our choice from the documented range.
Caveat: These bytes come from the protocol format and the I2C register document (docs/research/command-codes.md). The chosen value is the minimum of the documented range. These commands have not been tested on a real robot.
```

Decode a frame:

```sh
java -cp build/classes idroid.control.Main decode 13 41 01
```

`decode` accepts spaced bytes (`13 41 01`), one quoted string (`"13 41 01"`),
comma-separated bytes (`13,41,01`), `0x` prefixes (`0x13 0x41 0x01`), or
contiguous hex digits (`134101`). Hex digits are case-insensitive.

Exit codes:

- `0`: success.
- `1`: invalid frame, invalid hexadecimal input, or unknown command.
- `2`: wrong command-line usage.

Errors go to standard error and name the problem. For example:

```text
Error: frame too short: InternalWrite1 needs exactly 3 bytes, got 2 (13 41)
```

## Tests

From `control/pc`:

```sh
mkdir -p build/test-classes
javac --release 17 -cp build/classes -d build/test-classes test/idroid/control/*.java
java -cp build/classes:build/test-classes idroid.control.ProtocolTest
```

The tests cover the eight commands and their confidence, register limits
(0-31), address limits (0-6), a wrong type byte, frames that are too short or
too long, the encode/decode round-trip, malformed command-line input, and the
`InternalWriteOk` and `InternalWriteErr` reply frames.

## Layout

```text
control/pc/
  README.md
  src/idroid/control/   protocol model, command catalog, hex parser, CLI
  test/idroid/control/  dependency-free test runner
```

## License

All rights reserved.
