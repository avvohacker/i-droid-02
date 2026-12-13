# Firmware skeleton for MC68HC908AP8

This folder contains a first, compilable skeleton for the MC68HC908AP8 MCU
that controls the i-droid-02 robot. It is **untested on hardware**.

## Files

| File | Purpose |
|------|---------|
| `memory.h` | Memory map: flash 8192 bytes, RAM 1024 bytes, vectors at real addresses (datasheet p. 19, 29, 30, 42). |
| `vectors.c` | Reset and interrupt vectors. |
| `main.c` | Startup: stack setup, RAM clear, heartbeat blink via Timer 1. |
| `i2c.h` / `i2c.c` | I2C master at 100 kHz (MMIIC). Unmeasured items documented. |
| `sci.h` / `sci.c` | SCI1 at 9600 baud (monitor mode). Baud value unknown. |
| `adc.h` / `adc.c` | One ADC read (10-bit, 8 channels). Channel for LM35 unknown. |
| `commands.h` / `commands.c` | Command table and dispatcher. All frames unknown. |

## Build

Requires SDCC (Small Device C Compiler).

```sh
cd firmware
make
```

Or manually:

```sh
sdcc -mhc08 --model-small --code-loc 0x0860 --stack-loc 0x0460 --data-loc 0x0060 -c main.c
sdcc -mhc08 --model-small --code-loc 0x0860 --stack-loc 0x0460 --data-loc 0x0060 -c i2c.c
# ... compile all .c files
sdcc -mhc08 --model-small --code-loc 0x0860 --stack-loc 0x0460 --data-loc 0x0060 main.rel i2c.rel sci.rel adc.rel vectors.rel
```

## Size check

Flash is 8192 bytes ($0860-$285F). Check the `.s19` or `.ihx` file size.

```sh
wc -c firmware.ihx
# Must be < 8192 bytes of code.
```

## Command layer

`commands.h` / `commands.c` define a table of documented robot commands and a
dispatcher. Each entry cites its source fascicolo and page. All frame bytes are
unknown (no held document gives byte-level command frames), so every entry
carries a zero length and the `CMD_FRAME_UNKNOWN` marker. `command_dispatch()`
refuses to send any undocumented frame.

### Sizes from the SDCC map file (`firmware.map`)

Measured from the map file produced by `make` (SDCC V05.50.4, flags
`--code-loc 0x0860 --stack-loc 0x0460 --data-loc 0x0060`):

| Component | Area | Bytes |
|-----------|------|-------|
| Command table (cmd_table + name strings) | CONST | 135 (0x87) |
| Dispatcher (command_dispatch) | CSEG | 205 (0xCD) |
| Supporting code (command_count, str_equal) | CSEG | 75 (0x4B) |
| Total commands module | CSEG + CONST | 415 (0x1A3) |

All frame bytes are undocumented; no command can be sent until the bus protocol
is measured (measurement-protocol.md, section 5).

## Flashing safety

**Warning:** Flashing untested code can leave the robot unable to boot.
The MC68HC908AP8 has no bootloader. If bad code is flashed, the MCU will
not execute. Recovery requires monitor mode.

## Monitor mode recovery

To enter monitor mode (datasheet p. 299):
1. Hold the monitor-mode pin low during reset.
2. Connect via SCI1 at 9600 baud.
3. Use the monitor to erase and reflash.

Always verify the heartbeat LED blinks before trusting new firmware.