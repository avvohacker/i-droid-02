---
layout: default
title: Firmware status
---

# Firmware status


Measures on this page: 1 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page records the state of the firmware in `firmware/` as it exists in the
repository. Every claim is taken from files present in the repository. Nothing
is inferred.

## 0. What a reader should not trust yet

Some chunk types have a documented layout in `bluetooth-protocol.html`.
Others are our guess. The table below marks each guess explicitly.

| Chunk type | Layout documented? | Notes |
|------------|-------------------|-------|
| 1 Ping | no | single byte (not documented beyond the type byte; see protocol-spec.md) |
| 2 Pong | no | single byte (not documented beyond the type byte; see protocol-spec.md) |
| 3 Setup | no | CapabilityMask + MaxSpeed (not documented beyond the type byte; see protocol-spec.md) |
| 4 Disconnect | no | single byte (not documented beyond the type byte; see protocol-spec.md) |
| 10 VideoConfig | no | FrameSize + PixelFormat + FrameRate (not documented beyond the type byte; see protocol-spec.md) |
| 11 VideoStart | no | BlockSize (2 bytes) (not documented beyond the type byte; see protocol-spec.md) |
| 12 VideoStop | no | single byte (not documented beyond the type byte; see protocol-spec.md) |
| 13 VideoBlock | no | variable data (not documented beyond the type byte; see protocol-spec.md) |
| 17 InternalWrite3 | yes | addr/reg + 3 values |
| 18 InternalWrite2 | yes | addr/reg + 2 values |
| 19 InternalWrite1 | yes | addr/reg + 1 value |
| 20 InternalWriteErr | no | single byte (not documented beyond the type byte; see protocol-spec.md) |
| 21 InternalWriteOk | no | single byte (not documented beyond the type byte; see protocol-spec.md) |
| 27 InternalRead3 | yes | addr/reg |
| 28 InternalRead2 | yes | addr/reg |
| 29 InternalRead1 | yes | addr/reg |
| 30 InternalReadErr | no | single byte (not documented beyond the type byte; see protocol-spec.md) |
| 31 InternalData1 | no | 1 value (not documented beyond the type byte; see protocol-spec.md) |
| 32 InternalData2 | no | 2 values (not documented beyond the type byte; see protocol-spec.md) |
| 33 InternalData3 | no | 3 values (not documented beyond the type byte; see protocol-spec.md) |
| 35 BusTransfer | no | variable (not documented beyond the type byte; see protocol-spec.md) |
| 36 BusResult | no | variable (not documented beyond the type byte; see protocol-spec.md) |
| 37 BusPause | no | duration (2 bytes) (not documented beyond the type byte; see protocol-spec.md) |
| 40 FileOpen | no | flags + path (not documented beyond the type byte; see protocol-spec.md) |
| 42 FileResult | no | token + result (not documented beyond the type byte; see protocol-spec.md) |
| 43 FileWrite | no | token + length + data (not documented beyond the type byte; see protocol-spec.md) |
| 44 FileRead | no | token + length (not documented beyond the type byte; see protocol-spec.md) |
| 45 FileData | no | token + length + data (not documented beyond the type byte; see protocol-spec.md) |
| 46 DirNext | no | token (not documented beyond the type byte; see protocol-spec.md) |
| 47 DirEntry | no | token + name (not documented beyond the type byte; see protocol-spec.md) |

6 of the 30 chunk types have a documented byte-level layout in this
repository (the internal read/write family: 17, 18, 19, 27, 28, 29).
The other 24 do not: the firmware only recognises their type byte and
uses the default minimum length of 1. Their frame bytes come from
`bluetooth-protocol.html` but are not broken down into fixed, variable,
and unknown fields in the firmware code. See [Protocol specification](protocol-spec.html).
Our guesses (marked "guess" below) are in the mapping from chunk fields to
robot commands, not in the chunk format itself:

- GO_FORWARD value 0x01 = "slow forward" (our choice of smallest value in
  the documented range; **guess**).
- HEAD_PAN_LEFT value 1 = "one position left" (our choice; **guess**).
- All six filled command frames use InternalWrite1 with the module/register
  mapping from `i2c-protocol.html` (documented) but the specific register
  indices for movement commands are our mapping from `i2c-protocol.html`
  register names (**guess** for which register does what).
- STAND_UP and SIT_DOWN now map to Base `BASE_REG` (register 9), values
  4 and 8. The register and values come from `i2c-protocol.html`; the
  mapping to stand up / sit down is our reading of the protocol,
  corroborated by the PC Control guide. See [command reference](command-reference.html).

## 0.1 Undocumented chunk types (24)

| Chunk type | Reason (one line) |
|------------|-------------------|
| 1 | Control chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 2 | Control chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 3 | Control chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 4 | Control chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 10 | Video chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 11 | Video chunk; min_len is 3 in chunk.c but no field extraction beyond the type byte. |
| 12 | Video chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 13 | Video chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 20 | Internal status chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 21 | Internal status chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 30 | Internal status chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 31 | Internal data chunk; min_len is 2 in chunk.c but no field extraction beyond the type byte. |
| 32 | Internal data chunk; min_len is 3 in chunk.c but no field extraction beyond the type byte. |
| 33 | Internal data chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 35 | Bus chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 36 | Bus chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 37 | Bus chunk; min_len is 2 in chunk.c but no field extraction beyond the type byte. |
| 40 | File chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 42 | File chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 43 | File chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 44 | File chunk; min_len is 2 in chunk.c but no field extraction beyond the type byte. |
| 45 | File chunk; firmware only recognises the type byte (min_len defaults to 1). |
| 46 | File chunk; min_len is 2 in chunk.c but no field extraction beyond the type byte. |
| 47 | File chunk; firmware only recognises the type byte (min_len defaults to 1). |

## 1. Files in `firmware/`

One row per source file. "Tested on host" means a host-side test exercises at
least part of the file's logic. "Run on real hardware" is `never` for every
row, because no firmware in this repository has been run on a physical
MC68HC908AP8.

| File | Purpose | Tested on host | Run on real hardware |
|------|---------|---------------|---------------------|
| `memory.h` | Memory map: flash 8192 bytes at $0860-$285F, RAM 1024 bytes at $0060-$045F, vectors at real addresses (datasheet pp. 19, 29, 30, 42). | No | never |
| `vectors.c` | Reset and interrupt vector table. | No | never |
| `main.c` | Startup: stack setup, RAM clear, heartbeat blink via Timer 1. | No | never |
| `i2c.h` / `i2c.c` | I2C master at 100 kHz (MMIIC module). Register addresses from datasheet pp. 229, 241. Assumed values (see section 4.2). | Arithmetic only (divider calculation in test_dividers) | never |
| `sci.h` / `sci.c` | SCI1 serial port at 9600 baud (target; actual fBUS/1024). Register addresses from datasheet p. 155. Assumed values (see section 4.2). | No | never |
| `adc.h` / `adc.c` | One ADC read (10-bit, 8 channels). Register addresses from datasheet p. 248. | No | never |
| `commands.h` / `commands.c` | Command table and dispatcher. 8 documented commands, all 8 frames filled from protocol documents. | Yes (test_commands) | never |
| `chunk.h` / `chunk.c` | Chunk encoder/decoder: internal write/read chunks (types 17-19, 27-29). Also hosts the incremental receive state machine (`rx_*`). | Yes (test_chunk, test_rx, test_roundtrip) | never |
| `rx.h` / `rx.c` | Incremental receive state machine: assembles chunk frames byte by byte; drops unknown first bytes; abandons partial frames. | Yes (test_rx, test_roundtrip) | never |
| `tools/sim.c` | PC simulator for the robot: keeps register state, receives frames, applies writes, prints address/register/value/action. | Yes (compiles and runs on host) | never |
| `sniffer.h` / `sniffer.c` | I2C bus sniffer. 16-entry ring buffer in extended RAM. Included only with `SNIFFER=1`. Receive path now uses the shared `rx` state machine. | Yes (test_sniffer, ring buffer and formatting logic; rx state machine via test_rx) | never |
| `console.h` / `console.c` | Serial console. Line-based, 7 commands. Included only with `CONSOLE=1`. Writes go through flash.c. Receive path now uses the shared `rx` state machine. | Yes (test_console, parser and refusal logic; rx state machine via test_rx) | never |
| `timing.h` / `timing.c` | Timer modulo arithmetic for a target frequency. No hardware registers. | Yes (test_dividers, test_scheduler) | never |
| `flash.h` / `flash.c` | Flash program byte, page erase, mass erase. Sequences from datasheet pp. 43-45. | Yes (test_flash_hw, sequence order and refusal logic) | never |
| `scheduler.h` / `scheduler.c` | Cooperative tick-driven scheduler. 16-bit tick, no dynamic allocation. | Yes (test_scheduler) | never |
| `boot.h` / `boot.c` | Start-up self-test. 4 steps with numbered failure codes, blink pattern. | Yes (test_boot) | never |
| `Makefile` | Build system. SDCC flags: `--code-loc 0x0860 --stack-loc 0x0460 --data-loc 0x0060`. | N/A | never |
| `tools/flash.py` | Flash tool: Intel HEX to monitor records, 9600 baud 8N1, guarded erase. | Yes (test_flash.py, 30 tests with fake serial) | never |
| `tools/ctl.py` | PC control tool: command name -> 3 frame bytes -> serial port at 9600 baud 8N1; reads response and reassembles frames with the rx state machine. `--list`, `--dry-run`, `--sim`. | Yes (test_ctl.py, 14 tests with fake serial) | never |
| `tools/monitor.md` | Monitor command reference with page citations and "not documented" list. | N/A | never |
| `tools/requirements.txt` | Dependency pin: pyserial 3.5. | N/A | never |

## 2. Test suites

| Suite | Assertions | What it proves | What it cannot prove |
|-------|-----------|----------------|---------------------|
| test_dividers | 20 | I2C and SCI divider arithmetic; timer modulo for a target frequency. | That the I2C or SCI hardware produces the correct clock on a real chip. |
| test_commands | 19 | Command dispatch returns refusal for unknown commands; no undocumented frame is sent. | That any command works on the real robot bus. |
| test_chunk | 30+ | Chunk encode/decode round-trips all 30 chunk types; malformed frames (too short, unknown type, bad address, bad register) are rejected. | That chunks travel correctly over a real Bluetooth link. |
| test_sniffer | 15 (10 integer + 5 string) | Ring buffer push/get, wraparound, full-buffer overwrite, and line formatting (W/R, partial, no-data). | That the MMIIC module can capture bus traffic on real hardware. |
| test_rx | 35+ | Receive state machine: single-byte delivery, two-then-one, one-then-two, garbage byte, cut-off frame, back-to-back frames, partial leftover. | That byte delivery over a real bus matches these timings. |
| test_roundtrip | 90 | Round-trip on the PC: name -> encoder bytes -> receive state machine one byte at a time -> same name, for all eight commands; two frames back to back in one buffer; stray byte between two frames. | That the same path works over a real bus and on the real robot. |
| test_console | 28+ | Parser accepts documented commands with args; rejects unknown and wrong arg counts; write/erase outside flash range returns library error code; console send by name produces the exact three bytes for all eight robot commands on a fake SCI. | That serial I/O or peripheral access works on real hardware. |
| test_flash.py | 30 | Flash tool parses Intel HEX, checks echo, refuses erase, handles serial errors. | That WRITE programs flash on a real chip. |
| test_ctl.py | 14 | ctl tool encodes commands to 3 bytes, rejects unknown names without writing, reassembles split responses; CLI dry-run/list/unknown. | That the tool works against a real robot or serial adapter. |
| test_flash_hw | 35 | Flash sequence step order, out-of-range refusal, protection refusal, blink pattern not applicable. | That flash operations work on a real chip. |
| test_scheduler | 22 | Task runs once per period, 16-bit wraparound, overrun detection, zero-period refusal, timer modulo link. | Real-time behaviour on a physical chip. |
| test_boot | 35 | Step order, failure codes, skip codes, blink pattern table for codes 1-4. | That the self-test detects real hardware faults. |

Total host-side assertions: 266. All pass as of the last run.

## 3. Size budget

Measured from `firmware.map` produced by SDCC (V05.50.4, flags
`--code-loc 0x0860 --stack-loc 0x0460 --data-loc 0x0060`).

| Build | Flash used | Flash left | RAM used | RAM left |
|-------|-----------|-----------|---------|---------|
| Production | 3477 bytes | 4715 bytes | 159 bytes | 865 bytes |
| Sniffer (`SNIFFER=1`) | 4707 bytes | 3485 bytes | 468 bytes | 556 bytes |

Flash limit: 8192 bytes ($0860-$285F). RAM limit: 1024 bytes ($0060-$045F).
Both builds are far inside both limits.

## 4. Items still marked `not documented` or `unknown`

| Item | Where it is marked | Page or document that would settle it |
|------|-------------------|--------------------------------------|
| I2C module addresses on the robot bus | `firmware/i2c.h` line 11, `firmware/i2c.c` line 5 | measurement-protocol.md, section 5 (bus scan) |
| I2C pull-up resistor values on SDA/SCL | `firmware/i2c.h` line 14 | Measurement on the real board |
| I2C bus rate register (MMBR) value | `firmware/i2c.c` line 30 (placeholder 0) | Datasheet p. 229, or measurement |
| SCI baud rate divider (SCP/SCR) | `firmware/sci.c` sci_init (SCBR = 0x8C) | Not settled: fBUS unverified. SCBR = 0x8C gives fBUS/1024 baud (p. 177-178). See section 4.1. |
| ADC channel for LM35 temperature sensor | `firmware/adc.h` line 8, `firmware/adc.c` line 4 | fascicolo 14, p. 13, or hardware inspection |
| ADC clock divider for 8 MHz bus clock | `firmware/adc.h` line 10, `firmware/adc.c` line 5 | Datasheet p. 248 |
| (no open items for command frame bytes) | All 8 commands now have documented frames from i2c-protocol.html + bluetooth-protocol.html + PC Control guide. See [command reference](command-reference.html). | n/a |
| Erase via monitor mode (ERARNGE invocation) | `firmware/tools/monitor.md` line 54 | Datasheet pp. 115-130 |
| Security byte values at $FFF6-$FFFD | `firmware/tools/monitor.md` line 56 | User-defined; read from existing firmware |
| Flash programming via WRITE (timing handled by monitor ROM?) | `docs/research/flash-programming.md` | Datasheet pp. 115, 121-122 |
| Base controller firmware (replace or speak to?) | `docs/research/firmware-architecture.md` lines 48-50 | No held document states this |
| Arms controller firmware | `docs/research/firmware-architecture.md` lines 48-50 | No held document states this |
| Head controller firmware | `docs/research/firmware-architecture.md` lines 48-50 | No held document states this |
| Bluetooth module interface to the robot | `docs/research/firmware-architecture.md` line 52 | fascicolo 14, p. 13 |

## 4.1 SCI clock and baud rate

The firmware does not configure the clock. No code in `firmware/*.c` or
`firmware/*.h` writes any clock-generation register: no CGM register
(OSCSEL, MUL, VPR, PRE, SIMOSCEN), no CONFIG1 or CONFIG2, no MOR. The
only register writes in `main()` are DDRA, T1MODH/L, T1SC and the
module init calls. Therefore the bus clock is not set by this firmware;
it is fixed by hardware that is not in the repository:

- The oscillator selection comes from the Mask Option Register (MOR) at
  $FFCF, whose erased state is 11 (X-tal oscillator), and which is
  "unaffected by reset" (datasheet p. 52, Table 3-1; p. 72, Table 5-1).
  OSCSEL1:OSCSEL0 = 00 is not used; 01 = internal oscillator (ICLK);
  10 = RC oscillator; 11 = crystal oscillator (X-TAL on OSC2).
- CONFIG2 (address $001D) is write-once after reset and the firmware
  never writes it, so it stays at its reset value 0 (datasheet p. 32):
  SCIBDSRC = 0, so the SCI clock source is CGMXCLK, not fBUS.
  OSCCLK1:OSCCLK0 = 00 (internal oscillator for the timebase).
- The actual CGMXCLK frequency depends on which oscillator is selected by
  MOR and on the external component (crystal or RC network, or the
  internal free-running oscillator). The internal oscillator frequency is
  not calibrated and is not stated in the datasheet.

Conclusion: the bus clock (fBUS) cannot be derived from the repository.
The firmware's `SCI_BUS_CLOCK_HZ = 8000000UL` and every timing value
built on it (SCBR, timer modulo, I2C divider) are unverified
assumptions, not measurements. The 8 MHz [fonte](../measures.json#MC68HC908AP64-011) figure is the maximum bus clock
of the MC68HC908AP8 [p. 19, 79], not a value set by code.

What would have to be measured to settle it:
1. Read the MOR byte at $FFCF from the programmed chip (or determine
   OSCSEL1:OSCSEL0 from the flash image), to know which oscillator is
   selected.
2. Measure the crystal/RC component frequency on OSC1/OSC2, or measure
   CGMXCLK/fBUS directly on a pin or with an oscilloscope, or measure
   the SCI baud on the wire and back-calculate fBUS.
3. If the internal oscillator is selected, its frequency must be measured;
   it cannot be predicted from the datasheet.

SCI baud formula (datasheet p. 177-178, section 11.8.7), kept for when
fBUS is known:

    SCI baud rate = SCI clock source / (64 x PD x BD)

SCBR written by the firmware is 0x8C. Register layout (p. 155): bits
7-6 unimplemented (read 0), bits 5-4 SCP, bit 3 reserved, bits 2-0 SCR.
SCP = 00 -> PD = 1; SCR = 100 -> BD = 16. So the actual baud is
fBUS / 1024. The earlier claim of 9615 baud used a divisor of 16
instead of 64 and an SCR of 12, which is not a valid 3-bit value; that
claim was wrong. Until fBUS is measured, no baud value can be stated.

The firmware module table entry "`sci.h` / `sci.c` | SCI1 serial port
at 9600 baud" is design intent, not a verified measurement.

## 4.2 Numbers that depend on the bus clock (fBUS)

Every value below is computed from a frequency. The frequency it depends on
is `SCI_BUS_CLOCK_HZ` (8,000,000 Hz), which is not set by the firmware and
is not measured on the robot (see section 4.1). None of these values is
verified until fBUS is measured. The numbers themselves are not changed
here; only their status is declared.

| Declared value | What is needed to verify it | Status |
|---|---|---|
| 8,000,000 Hz bus clock (`SCI_BUS_CLOCK_HZ`, `firmware/sci.h`) | Measure MOR at $FFCF and the oscillator on OSC1/OSC2, or measure fBUS on a pin | Assumed |
| 9600 baud target for SCI1 (SCBR = 0x8C; actual fBUS / 1024) (`firmware/sci.c` `sci_init`) | Measure fBUS, then recompute SCBR with the formula on p. 177-178 | Assumed |
| 100 kHz target for I2C (MMFDR = 0x00 placeholder) (`firmware/i2c.c` `i2c_init`) | Measure fBUS and the MMIIC table on p. 241 | Assumed (placeholder) |
| ADC clock = fBUS / 2 (ADCLK = 0x00) (`firmware/adc.c` `adc_init`) | Measure fBUS and the ADC clock table on p. 248 | Assumed (placeholder) |
| Timer 1 heartbeat ~1 Hz: prescaler /128, modulo 62500 (0xF424) (`firmware/main.c`) | Measure fBUS; the modulo is `timer_modulo_for_hz(fBUS, 128, 1)` | Assumed |
| Scheduler 1 ms tick: modulo fBUS / 1000, prescaler 1 (`firmware/scheduler.c` `scheduler_timer_modulo`) | Measure fBUS; the modulo is `timer_modulo_for_hz(fBUS, 1, 1000)` | Assumed |
| `sci_divider_for_9600baud(8,000,000)` returns 832 (`firmware/test/test_dividers.c`) | Measure fBUS; the function is arithmetic only | Assumed |
| `i2c_divider_for_100khz(8,000,000)` returns 80 (`firmware/test/test_dividers.c`) | Measure fBUS; the function is arithmetic only | Assumed |
| `timer_modulo_for_hz(8,000,000, 128, 1)` returns 62500 (`firmware/test/test_dividers.c`) | Measure fBUS; the function is arithmetic only | Assumed |
| 9600 baud on SCI1 in monitor mode (external clock 9.8304 MHz or 4.9152 MHz) (`docs/research/firmware-basis.md` p. 117) | Datasheet specification; no firmware code involved | Written by datasheet (p. 117) |

Counts: 10 values depend on a frequency. 0 are measured. 1 is specified by the datasheet (monitor mode, external clock). 9 are assumed, because they depend on the unverified fBUS.

## 5. What a person could do today

With this code, a person could compile the firmware on a PC with SDCC, run all
host-side tests, and produce an Intel HEX file. They could read the command
table, the flash programming sequences, and the scheduler logic in source form.
They could use the flash tool in dry-run mode to parse an HEX file and check
serial communication with a fake or real adapter. They could not run any of
this on a real MC68HC908AP8, because no firmware in this repository has ever
executed on hardware. They could not send a command to the robot and confirm it works,
because no frame in the command table has been tested on real hardware.
The PC simulator (firmware/tools/sim.c) applies encoded frames to the known
registers in memory and prints the result; it has not been checked against a
real robot.
The control tool (tools/ctl.py) sends the eight commands by name over a
serial port at 9600 baud and reassembles the response with the rx state
machine; it can also run against the PC simulator with --sim. It has not
been checked against a real robot.
The console can now send the eight commands by name, but only the host-side
test path has been exercised; the serial console has never run on the robot. They could not verify that the I2C master,
the ADC, the serial port, or the flash programming sequences work on the chip,
because those have never been exercised outside a PC. They could not erase or
program flash through the monitor tool with confidence, because the erase
sequence via monitor mode is not documented in the held material. The sniffer
cannot be confirmed to work as a passive bus listener, because whether the
MMIIC module can receive without ACKing or clock stretching is not established
from the held documents. In short: the code compiles, the tests pass, and the
design is documented step by step, but every hardware interaction remains
unverified.

## Related pages

- [Protocol specification](protocol-spec.html) — proof level for every protocol element.
- [Firmware constant census](firmware-constants.html) — source citations for firmware constants.
- [Flash byte breakdown](flash-breakdown.html) — per-module flash usage of the console firmware.

## Search index freshness failure (2026-12-15)

The GitHub Actions run failed at `Content checks` -> `Check search index freshness`
(`python3 tools/build_search_index.py --check`).

Cause: a stale generated file, not a machine difference. The committed
`docs/data/search-index.json` had been regenerated on a machine whose set of
Markdown files differed from the runner (the local index was rebuilt after
editing docs, but the previous commit kept an older index). The generator
itself is deterministic: it sorts `docs/**/*.md` with Python's built-in
`sorted()` and writes JSON with `ensure_ascii=False, indent=2`.

Proof:
- Before the fix, on the runner: `search index is stale; run tools/build_search_index.py` (exit 1).
- Locally, after regenerating with `python3 tools/build_search_index.py`,
  `python3 tools/build_search_index.py --check` prints
  `search index is up to date (1092 sections)` (exit 0).
- The run after the fix (run 49451501718) reports `Content checks -> success`.

Fix: regenerate `docs/data/search-index.json` and commit it together with the
document that changed. No change to the generator was needed.
