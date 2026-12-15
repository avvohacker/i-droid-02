---
layout: default
title: Firmware Roadmap
---

# Firmware Roadmap


Measures on this page: 9 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page turns the smallest path from the firmware architecture page into a
week-by-week plan. It keeps to that path: keep the original Brain & Vision
module, keep the original motor controllers, write new firmware only for the
Motherboard (MC68HC908AP8), and measure the bus protocol before writing
communication code. Every item names the file it will touch. Every gate names
the measurement or document that opens it, taken from the measurement
protocol. Where the held material is silent, the row says `not documented`.

Sources: `docs/research/firmware-architecture.md`,
`docs/research/measurement-protocol.md`, `docs/research/firmware-basis.md`,
`docs/research/hardware-interfaces.md`, `docs/research/rsc4128-protocol.md`.

## 1. Phases

### Phase 0 — What exists today (complete)

- Delivers: firmware skeleton (memory.h, vectors.c, main.c with Timer 1
  heartbeat, i2c, sci, adc, timing), host-side test harness (test_dividers.c),
  CI job (SDCC compile + host tests), and the research documents.
- Must be true before it starts: nothing; this phase is done.
- How we know it worked: `check_all.sh` passes; SDCC compiles the
  firmware; host tests pass.
- Waits on: none.

### Phase 1 — Flash the Motherboard and blink an LED

- Delivers: the MC68HC908AP8 on the Motherboard runs our firmware. A LED
  blinks or a serial port sends text. This proves we can get code onto the
  chip.
- Must be true before it starts: access to IRQ1, TxD, RxD and a clock source;
  a USB-to-serial adapter; VTST supply (8.5 V [fonte](../measures.json#MC68HC908AP64-016) max) or a blank chip; an
  external 9.8304 MHz [fonte](../measures.json#MC68HC908AP64-012) oscillator (firmware-basis.md, section 3).
- How we know it worked: the monitor-mode tool connects at 9600 baud; the
  chip accepts a flash erase and program command; after reset, the heartbeat
  LED blinks or text appears on the serial port.
- Waits on: Decision 5 (flash or leave original).

### Phase 2 — Scan the I2C bus

- Delivers: a list of module addresses that respond on the communication bus.
  This is the first piece of information the firmware needs to speak to any
  module.
- Must be true before it starts: a logic analyser capture of the BUS
  connector during idle and during a voice command (measurement protocol,
  section 5).
- How we know it worked: the capture shows I2C start conditions, address
  bytes, and ACK bits. At least one address is identified.
- Waits on: Decision 3 (measure bus first).

### Phase 3 — Read battery voltage and show it on the display

- Delivers: the Motherboard reads the battery voltage on both rails through
  its ADC and shows the value on the 16x2 LCD. This is the first useful
  firmware behaviour.
- Must be true before it starts: the ADC channel connected to each battery
  rail must be known (from a schematic or from probing); the LCD pinout must
  be known (GDM1602H, HD44780-compatible, but the pin mapping is not
  documented).
- How we know it worked: the LCD shows a voltage that matches a multimeter
  reading on the same rail.
- Waits on: none (but blocked on a schematic).

### Phase 4 — Send one command to one motor controller

- Delivers: one motor moves under our code. This proves the Motherboard can
  command another module over the bus.
- Must be true before it starts: bus addresses known (Phase 2); the
  command format used by the motor controller must be known (from a bus
  capture during a movement command); the motor controller must respond to
  our command.
- How we know it worked: a motor moves when we send a command, and does not
  move when we do not.
- Waits on: Decision 2 (keep or replace motor controller firmware) and
  Decision 1 (keep or replace the Brain & Vision module).

### Phase 5 — Full movement (wheels, head, arms)

- Delivers: the robot drives, turns, moves its head, and moves its arms
  under our code. This is the milestone the user asked for.
- Must be true before it starts: all motor control signals known (motor
  supply voltage, frequency, duty cycle from oscilloscope captures); all
  motor controller addresses known; the command format for each controller
  known.
- How we know it worked: the robot performs a sequence of movements on
  command without the original firmware running.
- Waits on: Decision 2.

### Phase 6 — Voice command integration

- Delivers: a spoken command results in movement. The Voice module recognises
  the command and the Motherboard (or the Brain & Vision module) turns it
  into motion.
- Must be true before it starts: bus protocol known (Phase 2); the Voice
  module's function call format known (from a bus capture during a voice
  command); the Brain & Vision module kept and running its original software
  (Decision 1).
- How we know it worked: speaking "go forward" makes the robot drive
  forward.
- Waits on: Decision 1.

## 2. Work items by phase

Each item is small enough for one working session. The file it will touch is
named.

### Phase 1 — Flash the Motherboard

1. Write the monitor-mode entry procedure in C (clock setup, SCI at 9600
   baud). Touches: `firmware/monitor.c` (new file).
2. Add a serial echo test: receive a byte, send it back. Touches:
   `firmware/sci.c`, `firmware/sci.h`.
3. Add a heartbeat LED blink on a known port pin. Touches: `firmware/main.c`.
4. Write a Makefile target that produces an S-record file for flashing.
   Touches: `firmware/Makefile`.
5. Document the flashing steps in the firmware README. Touches:
   `firmware/README.md`.

### Phase 2 — Scan the I2C bus

1. Build a bus-scan routine that probes addresses 0x00 to 0x7F and reports
   which ones ACK. Touches: `firmware/i2c.c`, `firmware/i2c.h`.
2. Add a serial output of the scan results (address list). Touches:
   `firmware/main.c`, `firmware/sci.c`.
3. Run the scan on the robot and record the results. Touches:
   `docs/research/hardware-interfaces.md` (add a results table).
4. Update the I2C driver with the discovered addresses. Touches:
   `firmware/i2c.h`.

### Phase 3 — Battery voltage on the display

1. Add an LCD driver (HD44780 4-bit mode). Touches: `firmware/lcd.c` (new
   file), `firmware/lcd.h` (new file).
2. Add an ADC reading routine for the battery rail. Touches: `firmware/adc.c`,
   `firmware/adc.h`.
3. Wire the ADC reading to the LCD display. Touches: `firmware/main.c`.
4. Add a host-side test for the voltage calculation. Touches:
   `firmware/test/test_voltage.c` (new file), `firmware/test/Makefile`.

### Phase 4 — One motor command

1. Add a bus command sender (address + data bytes). Touches:
   `firmware/i2c.c`, `firmware/i2c.h`.
2. Add a movement command to the main loop (e.g., "drive forward"). Touches:
   `firmware/main.c`.
3. Add a host-side test for the command encoding. Touches:
   `firmware/test/test_commands.c` (new file), `firmware/test/Makefile`.
4. Document the command format found. Touches:
   `docs/research/rsc4128-protocol.md` or a new bus-protocol-results page.

### Phase 5 — Full movement

1. Add commands for all motors (wheels, head pan/tilt, arms, sit/stand).
   Touches: `firmware/main.c`.
2. Add a command sequence for a full movement (forward, turn, stop). Touches:
   `firmware/main.c`.
3. Add host-side tests for each command. Touches:
   `firmware/test/test_commands.c`.
4. Document the movement test results. Touches:
   `docs/research/firmware-architecture.md` or a new test-results page.

### Phase 6 — Voice command integration

1. Add a bus listener for Voice module messages. Touches:
   `firmware/i2c.c`, `firmware/i2c.h`.
2. Map voice commands to movement commands. Touches: `firmware/main.c`.
3. Test with a spoken command. Touches: no code change; test on hardware.
4. Document the integration. Touches:
   `docs/research/rsc4128-protocol.md`.

## 3. Gates

Each gate is a measurement or document from the measurement protocol. The
phase cannot start until the gate opens. If the gate never opens, the phase
is blocked and the fallback is stated.

| Phase | Gate (measurement or document) | Source | If the gate never opens |
|---|---|---|---|
| Phase 1 (flash) | Monitor mode entry: VTST on IRQ1 or blank vector; 9.8304 MHz external clock; 9600 baud on SCI1 | firmware-basis.md, section 3; measurement protocol, section 4 | Cannot flash the chip. Fallback: replace the MC68HC908AP8 with a new chip programmed on a bench, or use a commercial HC08 programmer. |
| Phase 2 (bus scan) | Logic analyser capture of the BUS connector during idle and during a voice command | measurement protocol, section 5 | Cannot know module addresses. Fallback: probe each module individually by disconnecting others; if that fails, the bus protocol is unknown and the whole path stalls. |
| Phase 3 (battery display) | Schematic or board layout showing which ADC channel reads battery voltage; LCD pinout (GDM1602H) | hardware-interfaces.md, section 1 and 6 | Cannot read battery or drive the LCD. Fallback: use the display as a simple status indicator (on/off) without voltage values. |
| Phase 4 (motor command) | Bus capture during a movement command showing address + data bytes; motor controller command format | measurement protocol, section 1 and 5 | Cannot command motors. Fallback: Phase 4 fails; the robot does not move under our code. Take the replacement plan (section 4). |
| Phase 5 (full movement) | Oscilloscope capture of each motor supply line (voltage, frequency, duty cycle) | measurement protocol, section 1 | Cannot control all motors. Fallback: partial movement only (e.g., wheels only). |
| Phase 6 (voice integration) | Bus capture during a voice command showing the Voice module's message format | measurement protocol, section 3 and 5 | Voice commands do not trigger movement. Fallback: the robot moves only on direct commands from the keypad or over Bluetooth. |

## 4. Risk: the whole path fails

The whole path depends on the original brain (the MC68HC908AP8 on the
Motherboard) being reprogrammable in practice. The datasheet says monitor
mode exists (firmware-basis.md, section 3), but the board-level access is
not documented. The following evidence would tell us the original brain
cannot be reprogrammed:

1. The IRQ1 pin cannot be reached. The fascicoli do not state where IRQ1
   is on the board (hardware-interfaces.md, section 1). If the pin is not
   accessible, VTST cannot be applied and monitor mode cannot be entered on a
   programmed chip.
2. The external clock cannot be injected. The monitor mode needs a 9.8304 MHz [fonte](../measures.json#MC68HC908AP64-012)
   (or 4.9152 MHz [fonte](../measures.json#MC68HC908AP64-015)) external clock (firmware-basis.md, section 3). If the
   clock pin is not accessible, the chip cannot enter monitor mode.
3. The reset vector is read-protected. The fascicoli do not state whether
   the original firmware sets security bits. If security is enabled, the
   flash cannot be erased or reprogrammed.
4. The monitor-mode tool (SPGMR08) cannot communicate. If the SCI pins
   (PTB2/TxD, PTB3/RxD) are not connected to an accessible connector, no
   communication is possible.

If any of these four conditions is found, the original brain cannot be
reprogrammed in practice. We would then take the replacement plan that
Avvohacker already kept as a fallback:

- Replace the MC68HC908AP8 with a modern microcontroller that matches the
  functional substitute criteria from the motherboard module page: 5 V [fonte](../measures.json#MC68HC908AP64-001) I/O,
  8 KB [fonte](../measures.json#F14-001) Flash minimum, 1 KB [fonte](../measures.json#F14-002) RAM minimum, I2C, SCI, ADC, timers, 42-pin or
  smaller package. The replacement must also handle the bus voltage
  discrepancy (7.5 V [fonte](../measures.json#F23-003) on the slides vs. 5 V [fonte](../measures.json#MC68HC908AP64-001) on the MCU, hardware-interfaces.md,
  section 6).
- The replacement loses the original firmware's battery monitoring,
  display and keypad logic, which must be reimplemented.
- The replacement gains a known, documented programming interface, which
  removes the flashing risk entirely.

## 5. Decisions for Avvohacker

These are the five decisions from the firmware architecture page. Each is
stated in plain words.

### Decision 1: Keep or replace the Brain & Vision module

- Choice: keep the original module, or replace it with a new computer.
- Cost: keeping it costs nothing in hardware; replacing it costs a new
  single-board computer and a new camera interface.
- Delay: keeping it lets Phase 6 start as soon as the bus protocol is known;
  replacing it delays Phase 6 until the new computer is chosen and wired.
- Risk: keeping it means trusting a 20-year-old Linux 2.4 system that may
  fail; replacing it means losing the neural network and emotional system,
  which no held document describes how to rebuild.

### Decision 2: Keep or replace the firmware on the motor controllers

- Choice: leave the original firmware on the Base, Arms and Head controllers,
  or replace it with our own.
- Cost: leaving it costs nothing; replacing it needs the pinout and motor
  timing, which are not documented.
- Delay: leaving it lets Phase 4 start after the bus scan; replacing it
  blocks Phase 4 until a schematic is found.
- Risk: leaving it means trusting firmware we did not write; replacing it
  means writing firmware for three modules we cannot fully specify.

### Decision 3: Measure the bus protocol first or write firmware against assumptions

- Choice: capture the bus with a logic analyser before writing communication
  code, or guess the protocol and fix later.
- Cost: measuring costs a logic analyser (15-80 EUR) and one afternoon.
- Delay: measuring adds one phase (Phase 2) before Phase 4; guessing skips
  Phase 2 but may waste sessions debugging wrong guesses.
- Risk: guessing risks a firmware that cannot talk to any module; measuring
  risks spending money on a tool that may not be needed if the path fails
  earlier.

### Decision 4: Use the original Bluetooth programming route or a new one

- Choice: use the original CD-ROM software and Windows environment, or build
  a new programming route over Bluetooth.
- Cost: the original route needs the original CD-ROMs (not in this
  repository) and period Windows; a new route needs an undocumented upload
  protocol.
- Delay: the original route can start as soon as the CD-ROMs are found; a new
  route is blocked on reverse-engineering the protocol.
- Risk: the original route depends on software that may not run on modern
  systems; a new route depends on knowledge we do not have.

### Decision 5: Flash the MC68HC908AP8 controllers or leave them original

- Choice: replace the firmware on the Motherboard (and possibly the motor
  controllers) with our own, or leave the original firmware in place.
- Cost: flashing needs a USB-to-serial adapter, an external oscillator,
  and a VTST supply (about 30-120 EUR total, firmware-basis.md section 0).
- Delay: flashing adds Phase 1 before any other phase; leaving the original
  firmware means no custom code runs on the Motherboard.
- Risk: flashing may fail if the chip is read-protected or the pins are
  unreachable (section 4); leaving the original firmware means the robot
  stays as it was and our work produces no running code.
