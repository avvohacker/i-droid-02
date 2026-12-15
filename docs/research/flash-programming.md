---
layout: default
title: Flash Programming
---

# Flash Programming — MC68HC908AP8


Measures on this page: 14 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Source: MC68HC908AP Family Data Sheet, Rev. 3 (Freescale Semiconductor, 2005),
held as `sources/mc68hc908ap64.pdf`. All values carry a page number in that document.

## 1. Flash registers

### FLCR — FLASH Control Register

Address: `$FE08`. Page 43, Figure 2-3.

| Bit | Name | Function |
|-----|------|----------|
| 3 | HVEN | High Voltage Enable. 1 = charge pump on and high voltage to array. 0 = off. Can only be set if PGM = 1 or ERASE = 1 and the proper sequence is followed. |
| 2 | MASS | Mass Erase Control. 1 = mass erase. 0 = page erase. Only meaningful when ERASE = 1. |
| 1 | ERASE | Erase Control. 1 = erase operation selected. Interlocked with PGM: both cannot be 1. |
| 0 | PGM | Program Control. 1 = program operation selected. Interlocked with ERASE: both cannot be 1. |

### FLBPR — FLASH Block Protect Register

Address: `$FE09`. Page 47, Figure 2-5.

BPR[7:1] represent bits [15:9] of a 16-bit start address. Bits [8:0] are 0.
BPR0 is used only when BPR[7:0] = $FF (no protection).

| BPR[7:0] | Protected range |
|----------|-----------------|
| $00–$09 | Entire FLASH protected |
| $0A–$0B | $0A00–$FFFF |
| ... | ... |
| $FC–$FE | $FFCF–$FFFF |
| $FF | No protection (except $FFCF and $FFD0–$FFFF, always protected) |

When protected, HVEN cannot be set in either erase or program operations. (p. 45, section 2.5.6)

### Flash clock divider

Not present. The MC68HC908AP8 has no flash clock divider register. Flash timing
depends on the bus clock frequency. The datasheet specifies timing in microseconds
(tnvs, terase, tpgs, tprog, tnvh, trcv). (pp. 43-45)

## 2. Page erase sequence

Source: p. 43-44, section 2.5.3.

1. Set ERASE bit, clear MASS bit in FLCR.
2. Write any data to any FLASH location within the page address range.
3. Wait tnvs (5 µs [fonte](../measures.json#MC68HC908AP64-021)).
4. Set HVEN bit.
5. Wait terase (20 ms [fonte](../measures.json#MC68HC908AP64-022)).
6. Clear ERASE bit.
7. Wait tnvh (5 µs [fonte](../measures.json#MC68HC908AP64-021)).
8. Clear HVEN bit.
9. Wait trcv (1 µs [fonte](../measures.json#MC68HC908AP64-028)) before accessing memory in read mode again.

A page is 512 consecutive bytes starting from $X000, $X200, $X400, $X600,
$X800, $XA00, $XC00, or $XE00. The 48-byte user interrupt vectors
($FFD0–$FFFF) cannot be erased by page erase; mass erase is required. (p. 43)

## 3. Mass erase sequence

Source: p. 44, section 2.5.4.

1. Set both ERASE and MASS bits in FLCR.
2. Write any data to any FLASH location within the FLASH memory address range.
3. Wait tnvs (5 µs [fonte](../measures.json#MC68HC908AP64-021)).
4. Set HVEN bit.
5. Wait tme (200 ms [fonte](../measures.json#MC68HC908AP64-023)).
6. Clear ERASE bit.
7. Wait tnvh1 (100 µs [fonte](../measures.json#MC68HC908AP64-024)).
8. Clear HVEN bit.
9. Wait trcv (1 µs [fonte](../measures.json#MC68HC908AP64-028)) before accessing memory in read mode again.

NOTE: Due to the relatively long mass erase time, the user should take care to
prevent a COP reset while HVEN is set. (p. 44)

## 4. Program (byte) sequence

Source: p. 44-45, section 2.5.5.

Programming is done on a row basis. A row is 64 consecutive bytes starting
from $XX00, $XX40, $XX80, or $XXC0.

1. Set PGM bit in FLCR. This configures memory for program operation and
   enables latching of address and data.
2. Write any data to any FLASH location within the row address range to be
   programmed.
3. Wait tnvs (5 µs [fonte](../measures.json#MC68HC908AP64-021)).
4. Set HVEN bit.
5. Wait tpgs (10 µs [fonte](../measures.json#MC68HC908AP64-025)).
6. Write data to the FLASH location to be programmed.
7. Wait tprog (20 µs [fonte](../measures.json#MC68HC908AP64-026) to 40 µs [fonte](../measures.json#MC68HC908AP64-027)).
8. Repeat steps 6 and 7 until all bytes in the row are programmed.
9. Clear PGM bit.
10. Wait tnvh (5 µs [fonte](../measures.json#MC68HC908AP64-021)).
11. Clear HVEN bit.
12. Wait trcv (1 µs [fonte](../measures.json#MC68HC908AP64-028)) before accessing memory in read mode again.

Constraint: the time between each FLASH address change (step 6 to step 6), or
between the last FLASH address programmed and clearing PGM (step 6 to step 9),
must not exceed tprog max. (p. 45)

## 5. Timing constraints

Source: pp. 43-45.

| Symbol | Value | Meaning |
|--------|-------|---------|
| tnvs | 5 µs | Setup time before HVEN |
| terase | 20 ms | Page erase time |
| tme | 200 ms | Mass erase time |
| tpgs | 10 µs | Setup time before first program |
| tprog | 20–40 µs | Program time per byte |
| tnvh | 5 µs | Hold time after clearing ERASE/PGM before clearing HVEN |
| tnvh1 | 100 µs | Hold time for mass erase |
| trcv | 1 µs | Recovery time before read access |

If these timings are broken, the operation may fail: the FLASH location may not
be programmed or erased correctly, or the charge pump may be left in an
undefined state. The HVEN bit must be cleared after the operation to disable
high voltage. (pp. 43-45)

## 6. Constraints

- Programming and erasing cannot be performed by code executing from FLASH.
  The code must run from RAM. (pp. 44-45)
- While operations must be performed in the order shown, other unrelated
  operations may occur between steps. (pp. 44-45)
- The mask option register ($FFCF) and the 48-byte user interrupt vectors
  ($FFD0–$FFFF) are always protected. Mass erase is required to erase them. (p. 45)
- If HVEN cannot be set (because the block protect register forbids it), the
  operation is refused. (p. 45)

## 7. Route decision

We use the monitor mode of the flash tool (firmware/tools/flash.py) rather than
an in-chip loader. The monitor mode uses the chip's built-in ROM routines and
requires no code in FLASH; the chip enters monitor mode through a reset with a
blank vector or VTST on IRQ1. An in-chip loader would need a small program in
RAM or FLASH to drive the flash registers directly, which adds complexity and
requires the code to run from RAM. The monitor mode route is simpler: the host
drives the commands over serial, and the chip's monitor ROM handles the timing.
The trade-off is that monitor mode requires hardware access (serial port, external
clock, VTST for programmed chips) and the exact command sequence for flash
programming via monitor is only partially documented in the held text. An in-chip
loader would give full control over the flash registers but would need to be
written, tested, and run from RAM, and would still require the same hardware
access to load it. Given that the flash register sequences are now documented
(pp. 43-45), an in-chip loader is possible but not yet justified: the monitor
mode route reaches the same goal with less firmware.
