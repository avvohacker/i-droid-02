---
layout: default
title: Commissioning procedure
---

# Commissioning procedure: first power-on of the board


Measures on this page: 7 with source (fonte), 6 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page is for the person who has the board on the bench. The firmware in
this repository has never run on hardware: every frequency, baud rate and
timing value in it is assumed, not measured (see
`docs/research/firmware-status.md`, section 4.2). Run these measurements in
order before you trust any number the firmware prints.

Each measurement below states: the instrument, the points to probe, the
expected value with tolerance, what you learn if the value is right and what
you learn if it is wrong, which statement in the repository becomes verified
or falsified, and which number assumed today would change. Where a
measurement needs equipment not everyone owns, that is stated and a cheaper
alternative that still gives useful information is proposed.

No firmware, threshold, protocol or cut-branch file is changed by this
document. The measurements only read the board.

## M-C1 - Crystal or resonator present on OSC1/OSC2

- Instrument: visual inspection of the board; oscilloscope (10 MHz senza fonte bandwidth
  or better) for confirmation.
- Points: the two pins of the MC68HC908AP8 marked OSC1 and OSC2, and the
  component between them.
- Expected value: either a crystal or ceramic resonator is fitted between
  OSC1 and OSC2, or it is not. (No expected frequency is declared in the
  repository; the datasheet allows several.)
- If present: the clock is crystal-derived, so fBUS is stable and the MOR
  selection (CGM vs. external) can be read later. The 9 assumed timing
  numbers in firmware-status.md section 4.2 may still be wrong, but at least
  they are wrong by a fixed, reproducible amount.
- If absent: the clock comes from the internal CGM/RC oscillator or from an
  external clock fed on OSC1. fBUS then drifts with temperature and
  voltage, and every timing value in the firmware becomes unreliable. The
  heartbeat, the scheduler tick and the SCI baud all need rework.
- Repository statement affected: `docs/research/firmware-status.md` section
  4.1 ("the bus clock is not set by this firmware") and the "Assumed" row
  for 8,000,000 Hz in section 4.2.
- Assumed number that would change: `SCI_BUS_CLOCK_HZ` in `firmware/sci.h`
  (8,000,000) and every value computed from it.
- Equipment note: visual inspection needs no instrument. The oscilloscope
  confirms the crystal is oscillating; without it, a dead crystal looks the
  same as a working one. Cheaper alternative: power the board and measure
  the heartbeat period on PTA0 with a multimeter in frequency mode or a
  phone oscilloscope app; a stable ~1 Hz senza fonte blink suggests a running crystal
  clock, an absent or erratic blink suggests the clock is not running.

## M-C2 - Processor bus clock (fBUS)

- Instrument: frequency counter (or oscilloscope with frequency measurement)
  with at least 1 MHz [fonte](measures.json#LMX9830-008) resolution. A logic analyser with frequency readout
  also works.
- Points: if the board exposes fBUS on a pin, measure that pin. Otherwise
  measure the crystal on OSC1/OSC2 and divide by 4 (the MC68HC908AP8 divides
  the oscillator by 4 to obtain fBUS, per datasheet p. 19). If no crystal
  is fitted, measure OSC1 directly while an external clock is applied.
- Expected value: not documented. The repository assumes 8,000,000 Hz. The
  datasheet maximum for fBUS is 8 MHz [fonte](measures.json#MC68HC908AP64-011), so any value above 8,000,000 Hz is
  impossible and means the measurement or the divisor is wrong.
- Tolerance: record the value to the nearest 1 kHz senza fonte. Repeat the measurement
  three times and take the median.
- If it equals 8,000,000 Hz (within 1%): all 9 assumed timing numbers in
  section 4.2 hold as written, and the firmware can be flashed as-is.
- If it differs: recompute SCBR, MMFDR, ADCLK, the timer 1 modulo and the
  scheduler modulo from the measured fBUS. Update `SCI_BUS_CLOCK_HZ` in
  `firmware/sci.h` and re-run `tools/check_size.py` and `make test`.
- Repository statement affected: `docs/research/firmware-status.md` section
  4.2, all 9 "Assumed" rows, and `firmware/sci.h` (`SCI_BUS_CLOCK_HZ`).
- Assumed numbers that would change: every row in the section 4.2 table
  (9600 baud target, 100 kHz [fonte](measures.json#MC68HC908AP64-017) I2C target, ADC clock, 1 Hz senza fonte heartbeat, 1 ms senza fonte
  scheduler tick, and the three test_dividers expected values).
- Equipment note: a frequency counter is not common. Cheaper alternative:
  measure the SCI baud rate on the TX pin (M-C3) and work backwards:
  fBUS = measured_baud x 1024. This gives fBUS to about 1% without a
  counter, using only an oscilloscope or a logic analyser.

## M-C3 - Serial baud rate on SCI1

- Instrument: oscilloscope or logic analyser. A PC serial port or USB-serial
  adapter with a terminal program is enough to confirm readability.
- Points: the SCI TX pin of the MC68HC908AP8 (SCDR output), referenced to
  ground.
- Expected value: with SCBR = 0x8C, the actual baud is fBUS / 1024. If
  fBUS = 8,000,000 Hz, that is 7,812.5 baud, not 9,600 baud. The
  repository's "9600 baud target" is not achieved by the firmware as
  written; this measurement tells you the real number.
- Tolerance: measure the bit time of a 0x55 byte (alternating bits) and
  invert it. Record to the nearest 10 baud.
- If the measured baud matches fBUS / 1024: the SCI configuration is
  consistent with the assumed clock, and the host PC must be set to the
  measured baud, not 9600.
- If it does not match: either fBUS is not what was assumed, or SCBR was
  not written as 0x8C (check the flash image), or the SCI clock source in
  MOR is different. Re-check M-C1 and M-C2 before changing SCBR.
- Repository statement affected: `docs/research/firmware-status.md` section
  4.2 row "9600 baud target for SCI1", and `firmware/sci.c` comment block
  in `sci_init`.
- Assumed number that would change: the host-side baud rate setting and,
  if you recompute, `SCBR` in `firmware/sci.c`.
- Equipment note: an oscilloscope is not strictly required. Cheaper
  alternative: connect a USB-serial adapter to the TX pin, try 9600 baud,
  7812 baud (if the terminal allows custom rates) and 19200 baud, and see
  which one decodes the ping reply (M-C5) as readable bytes. A Bluetooth
  serial terminal app on a phone can do the same over the radio link.

## M-C4 - Supply voltage under load

- Instrument: multimeter in DC voltage mode (or oscilloscope DC-coupled).
- Points: VDD and VSS of the MC68HC908AP8, or the three pouch pins
  documented in fascicolo 23 (ground, about 4.5 V [fonte](measures.json#F23-002), about 7.5 V [fonte](measures.json#F23-003)).
- Expected value: not documented for the logic supply. The battery group
  delivers about 4.5 V [fonte](measures.json#F23-002) (three cells) or about 7.5 V [fonte](measures.json#F23-003) (five cells). The
  regulator output, if any, is not stated in the repository.
- Procedure: measure at rest (robot idle), then with one motor commanded to
  move (M-C5). Record both values and the difference.
- Tolerance: record to 0.01 V senza fonte.
- If the loaded voltage stays within 5% of the rest value: the supply is
  stiff enough and brownout resets during motor moves are unlikely.
- If it drops more than 5%: the regulator or battery is undersized for
  motor load, and the firmware's lack of brownout handling becomes a real
  risk. Add a low-voltage check before trusting unattended operation.
- Repository statement affected: `docs/research/firmware-status.md` and
  `docs/troubleshooting.md` (battery and pouch pin voltages).
- Assumed number that would change: none is assumed today; this measurement
  creates the first documented value for the logic rail under load.
- Equipment note: a multimeter is cheap and sufficient. Cheaper alternative:
  if no multimeter is available, a panel voltmeter or a phone with a
  voltage-measuring adapter works; the important result is the drop, not the
  absolute value.

## M-C5 - First response to a ping command

- Instrument: a host that can send one byte over the serial or Bluetooth
  link (PC with a terminal, a phone app, or the simulator as a reference).
- Points: the robot's receive path (SCI RX / Bluetooth module input) and
  transmit path (SCI TX / Bluetooth module output).
- Expected value: send the single byte 0x01 (PING, type 1). The robot must
  reply with the single byte 0x02 (PONG, type 2). No other bytes are
  expected for this type. The protocol defines both types as fixed length 1
  (`docs/research/bluetooth-chunks.md`, section 3).
- Tolerance: the reply should arrive within a few seconds. No timeout value
  is documented in the repository; record the observed latency.
- If the reply is 0x02: the firmware boots, the SCI/Bluetooth path works in
  both directions, and the protocol state machine decodes and re-encodes a
  frame. This is the first end-to-end proof on hardware.
- If there is no reply: check M-C3 (baud mismatch), M-C1 (clock not
  running), M-C4 (brownout during boot), and the wiring (TX/RX crossed).
  If the reply is a different byte, the firmware version on the board does
  not match the repository.
- Repository statement affected: `firmware/test/test_protocol_e2e.c` (the
  24-type proof) and `docs/research/protocol-spec.md` (chunk types 1 and 2).
- Assumed number that would change: none; this measurement verifies
  behavior, not a number. It is the gate for every later measurement.
- Equipment note: a PC is enough. Cheaper alternative: any Bluetooth
  terminal app on a phone can send 0x01 and display the reply; no
  oscilloscope or counter is needed for this step.

## M-C6 - MOR value at address $FFCF (optional, needs a programmer)

- Instrument: a programmer or monitor-mode interface that can read the
  MC68HC908AP8 configuration register at $FFCF (BDM or monitor mode).
- Points: not physical probe points; this is a memory read through the
  programming interface.
- Expected value: not documented. The MOR selects the clock source and the
  SCI clock divisor. The repository does not state which value is programmed.
- If you can read it: you know whether the clock is internal or external and
  which divisor applies, which removes the last ambiguity in M-C2.
- If you cannot read it: treat the clock as unknown and rely on M-C2 and
  M-C3.
- Repository statement affected: `docs/research/firmware-status.md` section
  4.1.
- Assumed number that would change: none directly; it selects which formula
  applies to fBUS.
- Equipment note: this needs a programmer, which most people do not own.
  Cheaper alternative: skip it. M-C2 plus M-C3 already give fBUS and the
  baud; M-C6 only confirms which source produced them. Do not block the
  commissioning on this step.

## Summary of what becomes verifiable

After M-C1 to M-C5 you will know: whether the clock is crystal or RC, the
real fBUS, the real SCI baud, the supply behaviour under motor load, and
whether the firmware runs end to end. That converts 9 assumed numbers
(section 4.2 of firmware-status.md) into measured ones, and turns the
protocol proof from simulator-only to hardware-verified. M-C6 adds
confirmation but is not required. None of these measurements changes a file
in the repository; record the results in `measurements/values.yaml` as
described in `docs/measure.md`.
