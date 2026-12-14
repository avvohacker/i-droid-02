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
| `sniffer.h` / `sniffer.c` | I2C bus sniffer. Included only with `SNIFFER=1`. |
| `console.h` / `console.c` | Serial console. Included only with `CONSOLE=1`. |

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

`commands.h` / `commands.c` define a table of eight documented robot commands
and a dispatcher. Each entry cites its source. All eight frames are now
filled: `GO_FORWARD`, `STAND_UP`, `SIT_DOWN`, `HEAD_PAN_LEFT`,
`HEAD_PAN_RIGHT`, `HEAD_TILT_UP`, `HEAD_TILT_DOWN`, and `ARM_MOVE`.
`command_dispatch()` builds each frame through the chunk encoder.

### Sizes from the SDCC map file (`firmware.map`)

Measured from the map file produced by `make` (SDCC V05.50.4, flags
`--code-loc 0x0860 --stack-loc 0x0460 --data-loc 0x0060`):

| Component | Area | Bytes |
|-----------|------|-------|
| Command table (cmd_table + name strings) | CONST | 135 (0x87) |
| Dispatcher (command_dispatch) | CSEG | 205 (0xCD) |
| Supporting code (command_count, str_equal) | CSEG | 75 (0x4B) |
| Total commands module | CSEG + CONST | 415 (0x1A3) |

All eight command frames are now documented. See docs/research/command-codes.md
and docs/research/command-reference.md.

## Sniffer (measurement tool)

The sniffer captures I2C bus traffic into a 16-entry ring buffer in RAM and
formats each transaction as a readable line (e.g. `W 0x50: 01 02 03`).
It is **not** part of the normal firmware. Build with `make SNIFFER=1` to
include it.

### What it can and cannot see

A listener sees bus traffic only if it can follow the bus without disturbing
it. Whether the MC68HC908AP8 can act as a passive I2C listener (receiving
without ACKing, without clock stretching) is **not established** from the
held documents. The MMIIC module is a master/slave controller, but using it
as a pure sniffer may interfere with the bus. If passive listening is not
possible on this chip and wiring, the sniffer cannot be used as described.
This must be verified on the real board.

### How to use it

1. Build the firmware with `make SNIFFER=1`.
2. Flash the firmware to the MC68HC908AP8.
3. Connect the serial port (SCI1, 9600 baud) to a PC.
4. Power on the robot and let it run its normal bus traffic.
5. Call `sniffer_dump()` (or trigger it via a debug hook) to print the
   captured transactions over the serial port.
6. Read the output lines to identify command frames and addresses.

### Sizes from the SDCC map file (SNIFFER build)

Measured from `firmware.map` (SDCC V05.50.4, flags
`--code-loc 0x0860 --stack-loc 0x0460 --data-loc 0x0060`):

| Component | Area | Bytes (sniffer only) |
|-----------|------|----------------------|
| Ring buffer (16 entries x 12 bytes) | XSEG | 194 (0xC2) |
| Sniffer code | CSEG | 1085 (0x43D) |
| Sniffer constants | CONST | 17 (0x11) |
| Direct-page data | DSEG | 90 (0x5A) |

Total sniffer cost vs. baseline build: +1450 bytes flash, +301 bytes RAM.

RAM budget: the MC68HC908AP8 has 1024 bytes of RAM ($0060-$045F).
The ring buffer uses extended RAM (XSEG) via `__xdata` to avoid
consuming the limited direct page.

## Console (measurement tool)

A line-based serial console for hand-testing peripherals on the bench.
Build with `make CONSOLE=1` to include it. It is **not** part of the
production image.

### Commands

| Command | Example | Result |
|---------|---------|--------|
| `read <addr>` | `read 0x0860` | Prints the byte at the address |
| `write <addr> <data>` | `write 0x0860 0x01` | Programs a byte; refuses out-of-range or protected addresses |
| `erase <addr>` | `erase 0x0860` | Erases the 512-byte page; refuses if not documented |
| `heartbeat` | `heartbeat` | Toggles the heartbeat pin |
| `adc <channel>` | `adc 3` | Reads one ADC channel |
| `sched` | `sched` | Prints the scheduler table (period, last tick, overrun) |
| `help` | `help` | Prints the command list |
| `GO_FORWARD` | `GO_FORWARD` | Sends the slow-forward frame (3 bytes) |
| `STAND_UP` | `STAND_UP` | Sends the stand-up frame (3 bytes) |
| `SIT_DOWN` | `SIT_DOWN` | Sends the sit-down frame (3 bytes) |
| `HEAD_PAN_LEFT` | `HEAD_PAN_LEFT` | Sends the head-pan-left frame (3 bytes) |
| `HEAD_PAN_RIGHT` | `HEAD_PAN_RIGHT` | Sends the head-pan-right frame (3 bytes) |
| `HEAD_TILT_UP` | `HEAD_TILT_UP` | Sends the head-tilt-up frame (3 bytes) |
| `HEAD_TILT_DOWN` | `HEAD_TILT_DOWN` | Sends the head-tilt-down frame (3 bytes) |
| `ARM_MOVE` | `ARM_MOVE` | Sends the arm-move frame (3 bytes) |

Robot command names are case-sensitive. Unknown names print a refusal.
Unknown commands and wrong argument counts print the command list.
Every write and erase goes through the guarded functions in `flash.c`.

### Sizes from the SDCC map file (CONSOLE build)

Measured from `firmware.map` (SDCC V05.50.4, flags
`--code-loc 0x0860 --stack-loc 0x0460 --data-loc 0x0060`):

| Resource | Used | Total | Remaining |
|----------|------|-------|-----------|
| Flash | 5039 bytes | 8192 bytes | 3153 bytes |
| RAM | 278 bytes | 1024 bytes | 746 bytes |

Console cost vs. production build: +1562 bytes flash, +119 bytes RAM.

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

## Flashing tool

`firmware/tools/flash.py` drives the monitor mode over a serial line.
It reads the Intel HEX file SDCC writes, converts it to monitor records,
and programs the chip.

### Requirements

- Python 3 (standard library only, plus pyserial)
- Install: `pip install -r firmware/tools/requirements.txt`
- A USB-to-serial adapter connected to PTB2/TxD and PTB3/RxD
- 9600 baud, 8N1 (from firmware-basis.md, p. 117)

### How to run

Dry run (no erase, requires pre-erased flash):

```
python3 firmware/tools/flash.py --port /dev/ttyUSB0 --file firmware/firmware.ihx
```

Full erase and program (destructive, requires --erase flag):

```
python3 firmware/tools/flash.py --port /dev/ttyUSB0 --file firmware/firmware.ihx --erase
```

### What you should see at each stage

1. **Parse**: "Parsed N record(s)" with address and byte count per record.
2. **Serial open**: "Opened /dev/ttyUSB0 at 9600 baud, 8N1"
3. **Sync**: "Sending sync byte 0x55..." then "Sync OK"
4. **Erase** (only with --erase): "ERASE 0x0860-0x285F" then "Erase OK"
5. **Program**: "WRITE 0x0860, N byte(s)" then "Write OK" for each record
6. **Done**: "SUCCESS: flash complete"

### State of flashing (honest)

Verified: the monitor command bytes (READ $4A, WRITE $49, and four others)
are quoted from the datasheet, pp. 122-124. The entry sequence (eight security
bytes then break signal) is documented on p. 119 and p. 125. The baud rate
(9600) and data format (NRZ, 8N1) are documented on pp. 117 and 120.

Not verified: erasing flash. ERARNGE ($FCE4) exists (p. 129) but the held
text does not state how to invoke it through monitor mode. The tool refuses
to erase. Programming via WRITE ($49) is documented as writing a byte to
memory; whether the monitor ROM handles flash programming timing for flash
addresses is implied but not explicit (pp. 115, 121-122). Do not flash a
real chip until this is confirmed.

What a person must not do: do not run the tool with --erase on a real chip.
Do not assume WRITE programs flash without verifying the monitor ROM handles
the programming sequence. Do not use the security bytes default ($FF x8)
on a programmed chip; the correct values are at $FFF6-$FFFD in the existing
firmware.

### If the chip does not answer

- Check the serial cable (TxD/RxD may be swapped).
- Check the baud rate (must be 9600, from firmware-basis.md p. 117).
- Check monitor mode entry: VDD on IRQ1, external clock applied.
- Check VTST (8.5 V max) if reprogramming a programmed chip.
- The monitor command bytes are UNVERIFIED placeholders. Verify them
  against the datasheet, pages 121-125, before use on real hardware.

### Boot failure codes

The self-test runs before the scheduler. If a step fails, the code stops and
blinks the failure number on the heartbeat pin (200 ms on, 200 ms off, N
blinks, then 1000 ms pause, repeat).

| Code | Step | What to check first |
|------|------|---------------------|
| 1 | RAM write/read-back | Power supply, RAM addressing, chip damage |
| 2 | Flash protection register | FLBPR at $FE09 readable; chip may be locked |
| 3 | Serial port | Skipped (cannot verify without loopback). SCI registers checked. |
| 4 | Heartbeat pin | Skipped (cannot verify without measurement). GPIO configured. |
| 5 | Serial skip | Step 3 was not verifiable; continued anyway |
| 6 | Heartbeat skip | Step 4 was not verifiable; continued anyway |

Steps 3 and 4 are skipped rather than failed because verifying them requires
external measurement (serial loopback or voltmeter). A skip does not stop
execution.

### Firmware size (from SDCC map file)

| Resource | Used | Total | Remaining |
|----------|------|-------|-----------|
| Flash (code+const) | 3477 bytes | 8192 bytes | 4715 bytes |
| RAM (data+stack) | 159 bytes | 1024 bytes | 865 bytes |

### Flash range

The tool never writes outside $0860-$285F (8192 bytes of user flash).
Any address outside this range is refused before any serial communication.