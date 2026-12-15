---
layout: default
title: Firmware constant census
---

# Firmware constant census

Date: 2026-12-15

Scope: `#define` constants in `firmware/*.c` and `firmware/*.h`. Include guards,
aliases, return/status codes, step identifiers, buffer sizes, and other
convenience constants are excluded from the census. Only constants that carry
domain meaning (hardware registers, memory map, bit masks, protocol codes,
frequencies) are counted.

Categories:
- Cited with page: a source is named with a page or section.
- Cited without page: a source is named, but no page or section.
- Derivable: no source, but the value follows from a formula visible in the code.
- Unverifiable: no source and not derivable. These are the constants nobody can check.

## Counts

| Category | Count |
|---|---:|
| Cited with page | 56 |
| Cited without page | 0 |
| Derivable | 0 |
| Unverifiable | 3 |
| **Total counted** | **59** |

## Per-file table

| File | Cited with page | Cited without page | Derivable | Unverifiable | Total |
|---|---:|---:|---:|---:|---:|
| boot.c | 7 | 0 | 0 | 2 | 9 |
| chunk.h | 32 | 0 | 0 | 0 | 32 |
| flash.c | 6 | 0 | 0 | 0 | 6 |
| flash.h | 2 | 0 | 0 | 0 | 2 |
| memory.h | 9 | 0 | 0 | 0 | 9 |
| sci.h | 0 | 0 | 0 | 1 | 1 |
| **Total** | **56** | **0** | **0** | **3** | **59** |


All 32 constants in `chunk.h` now cite a section of `docs/research/bluetooth-chunks.md`
(§3.1 control, §3.2 internal, §3.3 video, §3.4 bus, §3.5 file transfer,
§5 address and register ranges). No value was changed.

## Unverifiable constants (no source, not derivable)

| File | Line | Constant |
|---|---:|---|
| boot.c | 19 | HEARTBEAT_DDR |
| boot.c | 20 | HEARTBEAT_PORT |
| sci.h | 28 | SCI_BUS_CLOCK_HZ |

No citations were invented and no values were changed. A constant without a
source stays unsourced until a person finds the correct page.

Regenerate the census check with: `python3 tools/check_firmware_constants.py`
Verify with: `python3 tools/check_firmware_constants.py --check`

All rights reserved.
