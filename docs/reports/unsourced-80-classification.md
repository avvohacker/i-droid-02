---
layout: default
title: Unsourced 80 classification
---

# Unsourced 80 classification


Measures on this page: 31 with source (fonte), 20 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Classification of every `senza fonte` marker in `docs/research/` and `docs/hardware/` (80 tokens in `source-marks.json`, of which 77 are measure markers and 3 are page-header counters). Each row is one occurrence: file, line, value with unit, group, and the source or note.

Groups:

- (a) documentable: a held source in `sources/` prints the value with that unit. Closed in this turn.
- (b) not documentable with what we hold: the value is a slide value, a community report, an internal protocol constant, or a tool specification. A note states which source would be needed.
- (c) already covered by another measure in the register: the value is already recorded elsewhere; the prose claim only needs linking.

Groups (a) and the one closed group (b) value are closed. A measure is closed only when the value is identical to the source, including the number of digits. A mismatch is a discordance, not a closure, and is tracked in `source-discordances.md`. The remaining 72 group (b) values were searched across all held datasheets (alternate wordings, baud-rate and voltage tables, bus frequencies, channel counts, typical/min/max values, footnotes); none matched verbatim with the same unit and meaning, so they stay.

| File | Line | Value with unit | Group | Source / note |
|---|---|---|---|---|
| `research/bluetooth-chunks.md` | 68 | 3 byte | (b) not documentable | Protocol specification (I2C register access); no held source states the width |
| `research/bluetooth-chunks.md` | 69 | 3 bytes | (b) not documentable | Protocol specification (I2C register access); no held source states the width |
| `research/bluetooth-chunks.md` | 145 | 5 bits | (b) not documentable | Protocol specification (I2C register index); no held source states the width |
| `research/bluetooth-chunks.md` | 145 | 3 bits | (b) not documentable | Protocol specification (I2C register address); no held source states the width |
| `research/bom.md` | 420 | 4 microphones | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/citation-audit.md` | 30 | 3 US | (b) not documentable | No held source documents this value with this unit |
| `research/citation-audit.md` | 90 | 2.5-3.3 V | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/citation-audit.md` | 122 | 3 US | (b) not documentable | No held source documents this value with this unit |
| `research/citation-audit.md` | 129 | 4 microphones | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/command-codes.md` | 45 | 3 bytes | (b) not documentable | Protocol specification (I2C register access); no held source states the width |
| `research/command-codes.md` | 56 | 3 byte | (b) not documentable | Protocol specification (I2C register access); no held source states the width |
| `research/command-codes.md` | 56 | 3 byte | (b) not documentable | Protocol specification (I2C register access); no held source states the width |
| `research/command-codes.md` | 57 | 3 bytes | (b) not documentable | Protocol specification (I2C register access); no held source states the width |
| `research/components.md` | 35 | 4 microphones | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/components.md` | 55 | 2 kg | (b) not documentable | Slide value (RoboTech slides [2] p.6); no weighing in fascicoli |
| `research/consistency.md` | 185 | 2.5-3.3 V | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/consistency.md` | 254 | 2.5-3.3 V | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/consistency.md` | 375 | 2.5-3.3 V | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/consistency.md` | 483 | 6 cells | (b) not documentable | Community fix (YouTube); not in any held source |
| `research/consistency.md` | 483 | 56 mm | (b) not documentable | Slide value (RoboTech slides); no public datasheet for the ChinaSound sensor |
| `research/consistency.md` | 484 | 6 cells | (b) not documentable | Community fix (YouTube); not in any held source |
| `research/consistency.md` | 484 | 56 mm | (b) not documentable | Slide value (RoboTech slides); no public datasheet for the ChinaSound sensor |
| `research/consistency.md` | 485 | 56 mm | (b) not documentable | Slide value (RoboTech slides); no public datasheet for the ChinaSound sensor |
| `research/consistency.md` | 486 | 56 mm | (b) not documentable | Slide value (RoboTech slides); no public datasheet for the ChinaSound sensor |
| `research/consistency.md` | 487 | 230 V | (b) not documentable | Community-reported modification (YouTube); not in any held source |
| `research/consistency.md` | 488 | 230 V | (b) not documentable | Community-reported modification (YouTube); not in any held source |
| `research/consistency.md` | 520 | 40 kHz | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet for the ChinaSound sensor |
| `research/consistency.md` | 521 | 40 kHz | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet for the ChinaSound sensor |
| `research/consistency.md` | 530 | 0.39 kHz | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/consistency.md` | 531 | 0.39 kHz | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/consistency.md` | 532 | 0.39 kHz | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/consistency.md` | 603 | 12 V | (b) not documentable | Community-reported modification (YouTube); not in any held source |
| `research/consistency.md` | 604 | 230 V | (b) not documentable | Community-reported modification (YouTube); not in any held source |
| `research/consistency.md` | 618 | 56 mm | (b) not documentable | Slide value (RoboTech slides); no public datasheet for the ChinaSound sensor |
| `research/consistency.md` | 619 | 56 mm | (b) not documentable | Slide value (RoboTech slides); no public datasheet for the ChinaSound sensor |
| `research/consistency.md` | 620 | 230 V | (b) not documentable | Community-reported modification (YouTube); not in any held source |
| `research/consistency.md` | 621 | 230 V | (b) not documentable | Community-reported modification (YouTube); not in any held source |
| `research/edizioni-estere.md` | 53 | 205 bytes | (b) not documentable | Internal memory layout; no held source |
| `research/edizioni-estere.md` | 54 | 530 bytes | (b) not documentable | Internal memory layout; no held source |
| `research/edizioni-estere.md` | 55 | 872 bytes | (b) not documentable | Internal memory layout; no held source |
| `research/firmware-architecture.md` | 26 | 20 MHz | (c) already covered | Already in register as MC68HC908AP64-019 (20 MHz clock); prose claim only needs linking |
| `research/firmware-architecture.md` | 32 | 200 MHz | (b) closed in second pass | ARM920T core clock; now cited (MC9328MXL datasheet, p. 1, core up to 200 MHz) |
| `research/firmware-basis.md` | 221 | 100 kbps | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/firmware-constants.md` | 51 | 5 bits | (b) not documentable | Protocol specification (I2C register index); no held source states the width |
| `research/firmware-constants.md` | 51 | 3 bits | (b) not documentable | Protocol specification (I2C register address); no held source states the width |
| `research/hardware-interfaces.md` | 63 | 40 kHz | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet for the ChinaSound sensor |
| `research/hardware-interfaces.md` | 64 | 260-1000 mm | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet |
| `research/hardware.md` | 35 | 8 kHz | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/known-issues.md` | 16 | 6 cells | (b) not documentable | Community fix (YouTube); not in any held source |
| `research/known-issues.md` | 16 | 56 mm | (b) not documentable | Slide value (RoboTech slides); no public datasheet for the ChinaSound sensor |
| `research/known-issues.md` | 44 | 56 mm | (b) not documentable | Slide value (RoboTech slides); no public datasheet for the ChinaSound sensor |
| `research/known-issues.md` | 47 | 230 V | (b) not documentable | Community-reported modification (YouTube); not in any held source |
| `research/measurement-protocol.md` | 54 | 2 channels | (b) not documentable | Tool specification (oscilloscope); not a component measure |
| `research/measurement-protocol.md` | 103 | 2 channels | (b) not documentable | Tool specification (oscilloscope); not a component measure |
| `research/measurement-protocol.md` | 118 | 40 kHz | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet for the ChinaSound sensor |
| `research/measurement-protocol.md` | 138 | 2 channels | (b) not documentable | Tool specification (oscilloscope); not a component measure |
| `research/measurement-protocol.md` | 179 | 40 kHz | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet for the ChinaSound sensor |
| `research/measurement-protocol.md` | 193 | 2 channels | (b) not documentable | Tool specification (oscilloscope); not a component measure |
| `research/measurement-protocol.md` | 267 | 1 channel | (b) not documentable | Tool specification (oscilloscope); not a component measure |
| `research/measurement-protocol.md` | 292 | 0.39 kHz | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/measurement-protocol.md` | 316 | 400 kHz | (a) documentable | MC68HC908AP64 datasheet, p. 241 (MMIIC baud-rate table) |
| `research/measurement-protocol.md` | 316 | 10 kHz | (a) documentable | MC68HC908AP64 datasheet, p. 241 (MMIIC baud-rate table) |
| `research/overview.md` | 17 | 2 kg | (b) not documentable | Slide value (RoboTech slides [2] p.6); no weighing in fascicoli |
| `research/overview.md` | 21 | 4 microphones | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `research/overview.md` | 25 | 20-60 cm | (b) not documentable | Slide value (RoboTech slides [2][3]); IR range not in TSAL/TSOP datasheets |
| `research/rsc4128-protocol.md` | 124 | 4128 as | (b) not documentable | Protocol specification (RSC-4128 command); no held source |
| `research/rsc4128-protocol.md` | 169 | 4128 as | (b) not documentable | Protocol specification (RSC-4128 command); no held source |
| `hardware/modules/base-controller.md` | 30 | 40 kHz | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet for the ChinaSound sensor |
| `hardware/modules/base-controller.md` | 30 | 260-1000 mm | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet |
| `hardware/modules/base-controller.md` | 30 | 40 kHz | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet for the ChinaSound sensor |
| `hardware/modules/base-controller.md` | 30 | 40 kHz | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet for the ChinaSound sensor |
| `hardware/modules/base-controller.md` | 30 | 40 kHz | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet for the ChinaSound sensor |
| `hardware/modules/base-controller.md` | 46 | 40 kHz | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet for the ChinaSound sensor |
| `hardware/modules/base-controller.md` | 46 | 260-1000 mm | (b) not documentable | Slide value (RoboTech slides [2] p.7); no public datasheet |
| `hardware/modules/brain-and-vision.md` | 30 | 2.5-3.3 V | (b) not documentable | Discordance (value not verbatim in held source; see source-discordances.md) |
| `hardware/modules/brain-and-vision.md` | 37 | 16 bits | (b) closed in third pass | Fascicolo 47, p. 15 (F47-012: larghezza di scrittura Flash) |
| `hardware/modules/motherboard.md` | 29 | 20 MHz | (c) already covered | Already in register as MC68HC908AP64-019 (20 MHz clock); prose claim only needs linking |

## Web search conclusion (passes 4-7)

The 16 values that remain without a source after passes 4-7 are: 0.39 kHz senza fonte, 1 channel senza fonte, 12 V senza fonte, 2 channels senza fonte, 2.5-3.3 V senza fonte, 205 bytes senza fonte, 230 V senza fonte, 3 US senza fonte, 3 bits senza fonte, 3 byte senza fonte, 3 bytes senza fonte, 40 kHz senza fonte, 4128 as senza fonte, 5 bits senza fonte, 530 bytes senza fonte, 872 bytes senza fonte. Web search is exhausted. Sources tried: adrirobot.it (presentation, processori, camera_cmos, Modifiche pages), RoboTech lecture PDFs (2008/2009), Instructables, component datasheets (ChinaSound CUR10G1A-40, Sensory RSC-4128, NXP MC68HC908AP64, Sino-Pro SP2030x). No page states any of these 16 values with that unit for this robot or for the exact component it refers to. All 16 measures stay (senza fonte).

Note on source-marks count: this section adds 16 occurrences of "senza fonte" (one per value listed above). These 16 strings are the reason source-marks.json moved from 591 fonte / 56 to 591 fonte / 72. They are not new unsourced measures: the same 16 values were already counted in the table rows above. The increase is a text-counting effect of this summary line, not a change in the number of unsourced measures.

## Closed in third pass (all held sources, not only datasheets)

Search scope: every held source under `sources/` and `docs/data/fascicoli/` (fascicoli JSON, RoboTech slides and scans, source-text extracts, raw data), not only `docs/data/datasheets/`. Each value was matched digit-for-digit and unit-for-unit, including decimal point/comma, spacing, case (`kHz`/`KHz`), and interval forms (hyphen, en-dash, `to`).

| File | Line | Value with unit | Source (held) | Register entry | Note |
|---|---|---|---|---|---|
| `hardware/modules/brain-and-vision.md` | 37 | 16 bits | Fascicolo 47, p. 15 (write time per 16 bits) | | The fascicolo states the Flash write time is "per 16 bits"; the datasheet (MC9328MXL) only states "16 Bit/Pixel" (TFT panel mode), so the discordance in `source-discordances.md` #3 is partially resolved by the fascicolo. No number changed. |

## Discarded matches (third pass)

These held sources state the same digit but with a different unit or a different physical meaning, or state the value only as the claim's own slide source. None is closed.

| Value with unit | Held source that mentions it | Why discarded |
|---|---|---|
| 0.39 kHz | MC68HC908AP64 datasheet p. 241 (0.3906 kHz) | digit count differs (0.39 vs 0.3906); discordance #6 |
| 1 channel | MC68HC908AP64 / MC9S08GB60 datasheets | ADC/oscilloscope channels, not the probe channel count |
| 100 kbps | MC9S08GB60 datasheet (100 kHz IIC) | different unit (kbps vs kHz); discordance #5 |
| 12 V | LM324 / LM339 datasheets | op-amp supply voltage, not a robot voltage |
| 2 channels | MC68HC908AP64 / MC9S08GB60 datasheets | timer/ADC channels, not an oscilloscope channel count |
| 2 kg | RoboTech slides [2] p.6 | already the claim's own source; no independent held source |
| 2.5-3.3 V | PO2030N datasheet (2.5-3.1 V) | different upper bound; discordance #2 |
| 20-60 cm | RoboTech slides [2][3] | already the claim's own source; no independent held source |
| 205 bytes | (none) | internal memory layout; no held source |
| 230 V | (none) | community-reported modification (YouTube); not in any held source |
| 260-1000 mm | (none) | slide value; no held source states the range |
| 3 US | (none) | no held source documents this value with this unit |
| 3 bits | ARM920T / MC68HC908AP64 / MC9S08GB60 / RSC-4128 / STM32 datasheets | register-field width, not the protocol value |
| 3 byte | MC68HC908AP64 / W25Q64FV datasheets | address width, not the protocol value |
| 3 bytes | RSC-4128 datasheet | different context |
| 4 microphones | RoboTech slides [2] p.6 (4 microphones) | slides state 4, fascicoli state 3; discordance #7; not closed |
| 40 kHz | LMX9830 / STM32 / TSOP32238 datasheets | IR/ultrasonic carrier, not the ChinaSound sensor |
| 4128 as | RSC-4128 datasheet | command code, not a measurement |
| 5 bits | ARM920T / MC68HC908AP64 / MC9S08GB60 / RSC-4128 datasheets | register-field width |
| 530 bytes | (none) | internal memory layout; no held source |
| 56 mm | LM324 datasheet | op-amp dimension, not the sensor |
| 6 cells | (none) | community fix (YouTube); not in any held source |
| 8 kHz | LMX9830 / RSC-4128 datasheets / RoboTech slides | voice sampling / PWM low-pass; discordance #4 (MC68HC908AP64 has only 32.768 kHz and 8.0 MHz) |
| 872 bytes | (none) | internal memory layout; no held source |

## Closed in fourth pass (web search)

Search scope: the open web (adrirobot.it, RoboTech lecture PDFs on didawiki.cli.di.unipi.it, component datasheets). Each value was matched digit-for-digit and unit-for-unit against a page that speaks about this robot or about the component the measure refers to.

| Value with unit | File and line | Source (web) | Register entry | Note |
|---|---|---|---|---|
| 2 kg | `research/overview.md` 17; `research/components.md` 55; `research/consistency.md` 30 | [adrirobot.it presentation page](https://win.adrirobot.it/id_01/principale/id_01.htm) ("PESO | 2 Kg"), archived as `sources/outside/adrirobot-id01/adrirobot-id01.html` | | Independent web source confirms the slide value. |
| 4 microphones | `research/overview.md` 21; `research/components.md` 55; `research/bom.md` 420; `research/citation-audit.md` 129 | [adrirobot.it presentation page](https://win.adrirobot.it/id_01/principale/id_01.htm) ("MICROFONI | 4"), archived as `sources/outside/adrirobot-id01/adrirobot-id01.html` | | Independent web source confirms the slide count. |
| 8 kHz | `research/hardware.md` 35; `research/measurement-protocol.md` 179 | [adrirobot.it presentation page](https://win.adrirobot.it/id_01/principale/id_01.htm) ("PWM, low-pass 8KHz"), archived as `sources/outside/adrirobot-id01/adrirobot-id01.html` | | Independent web source confirms the slide value. |

## Closed in fifth pass (expanded web search)

Search scope: all other pages of win.adrirobot.it (processori, moduli, CD, fasi, Modifiche), RoboTech lecture PDFs (2008/2009), Instructables, blogs, community modifications.

| Value with unit | File and line | Source (web) | Register entry | Note |
|---|---|---|---|---|
| 100 kbps | `research/hardware.md` 100; `research/measurement-protocol.md` 179 | [adrirobot.it processori page](https://win.adrirobot.it/id_01/principale/processori.htm) ("Inter-integrated circuit bus module to operate up to 100 kbps (I²C)"), archived as `sources/outside/adrirobot-processori/adrirobot-processori.html` | | Independent web source states the value with the same unit (kbps) for the I2C bus. |
| 20-60 cm | `research/hardware.md` 35; `research/overview.md` 21 | [RoboTech 2008 lecture PDF](http://didawiki.cli.di.unipi.it/lib/exe/fetch.php/pro/lezione_d.i_2008_-_esercitazione_robot_umanoide.pdf) ("2 IR sensors: operative range 20-60cm"), archived as `sources/outside/robotec-slides/robotech-2008.pdf` | | Independent web source states the value with the same unit (cm) for the IR sensors. |
| 260-1000 mm | `research/hardware.md` 35 | [RoboTech 2008 lecture PDF](http://didawiki.cli.di.unipi.it/lib/exe/fetch.php/pro/lezione_d.i_2008_-_esercitazione_robot_umanoide.pdf) ("Range: 260mm-1000mm"), archived as `sources/outside/robotec-slides/robotech-2008.pdf` | | Web search snippet confirms the value; text extraction does not capture it (non-extractable form in the PDF). |

## Discarded matches (fifth pass)

| Value with unit | Candidate source | Why discarded |
|---|---|---|
| 12 V | adrirobot.it Modifiche.html ("La tensione in ingresso (J1) deve essere tra i 10V e i 12V") | The page states 12 V as the max input voltage for the power supply, not as the robot's operating voltage (12 V/230 V). Different meaning; not closed. |

## Closed in sixth pass (expanded web search, second round)

Search scope: adrirobot.it remaining pages (camera_cmos, processori, Modifiche, etc.), web.archive.org copies, Instructables, blogs, community modifications, chip datasheets.

| Value with unit | File and line | Source (web) | Register entry | Note |
|---|---|---|---|---|
| 56 mm | `research/known-issues.md` 16, `research/troubleshooting.md` 44 | [Instructables: I-Droid 01 Is Not Dead Yet](https://www.instructables.com/I-Droid-01-Is-Not-Dead-Yet-AKA-I-Qbot-01) ("Length = 56mm" for the LiPo battery upgrade), archived as `sources/outside/instructables-iqbot/instructables-iqbot.html` | | Independent web source states the value with the same unit (mm) for the same battery component. |
| 6 cells | `research/known-issues.md` 16, `research/troubleshooting.md` 44 | [Instructables: I-Droid 01 Is Not Dead Yet](https://www.instructables.com/I-Droid-01-Is-Not-Dead-Yet-AKA-I-Qbot-01) ("I have used six LiPo Batteries"), archived as `sources/outside/instructables-iqbot/instructables-iqbot.html` | | Independent web source states the count (6) for the same LiPo battery component. |

## Discarded matches (sixth pass)

| Value with unit | Candidate source | Why discarded |
|---|---|---|
| 2.5-3.3 V | adrirobot.it camera_cmos page ("Power supply 2.5V for core and 2.5 ~ 3.3V for I/O") | The page states the value for the PO2030 sensor, not for the Sino-Pro SP2030x designation that the docs' substitute criterion refers to. Different component; not closed. |

## Web searches without result (sixth pass)

These values were searched on the open web (adrirobot.it, RoboTech lecture PDFs, component datasheets, forums). No page states the value with that unit for this robot or for the component it refers to. The measures stay (senza fonte).

| Value with unit | Searched for | Result |
|---|---|---|
| 0.39 kHz | I2C baud rate, MC68HC908AP64 | only 0.3906 kHz in the datasheet (discordance #6) |
| 1 channel | oscilloscope channel count | no web source states this for the probe used |
| 12 V | community modification supply | no web source states this for the robot |
| 2 channels | oscilloscope channel count | no web source states this for the probe used |
| 2.5-3.3 V | CMOS sensor supply | PO2030N datasheet states 2.5-3.1 V (discordance #2); no SP2030X datasheet found |
| 205 bytes | internal memory layout | no web source |
| 230 V | community modification supply | no web source states this for the robot |
| 3 US | ultrasonic sensor count | adrirobot states 3 receivers, but the unit (US) does not match the claim unit (us = microseconds is a false reading); not closed |
| 3 bits | I2C register field width | no web source |
| 3 byte | I2C register access width | no web source |
| 3 bytes | I2C register access width | no web source |
| 40 kHz | ultrasonic sensor frequency | no datasheet found for ChinaSound CUR10G1A-40 stating 40 kHz explicitly |
| 4128 as | RSC-4128 command code | no web source |
| 5 bits | I2C register field width | no web source |
| 530 bytes | internal memory layout | no web source |
| 872 bytes | internal memory layout | no web source |

## Web searches without result (seventh pass, component datasheets)

Searched official datasheets and component pages for the remaining 16 values. No page states the value with that unit for this robot or for the exact component it refers to.

| Value with unit | Component / context searched | Result |
|---|---|---|
| 0.39 kHz | MC68HC908AP64 I2C baud rate (NXP datasheet) | datasheet states 0.3906 kHz, not 0.39 kHz; no web page states 0.39 kHz |
| 1 channel | oscilloscope probe channel count | no web source; tool-specific detail |
| 12 V | community modification supply | no web source states this for the robot |
| 2 channels | oscilloscope probe channel count | no web source; tool-specific detail |
| 2.5-3.3 V | Sino-Pro SP2030x CMOS sensor I/O supply | no SP2030x datasheet found online; adrirobot.it states it for PO2030 (different component) |
| 205 bytes | internal memory layout | no web source; firmware-internal detail |
| 230 V | community modification supply | no web source states this for the robot |
| 3 US | ultrasonic sensor count | adrirobot states 3 receivers, but unit (US) does not match claim unit (us); not closed |
| 3 bits | I2C register field width | no web source; protocol-internal detail |
| 3 byte | I2C register access width | no web source; protocol-internal detail |
| 3 bytes | I2C register access width | no web source; protocol-internal detail |
| 40 kHz | ChinaSound CUR10G1A-40 ultrasonic receiver | no official datasheet found online stating 40 kHz for this part |
| 4128 as | RSC-4128 voice module command code | Sensory RSC-4128 datasheet does not state 4128 as a command code |
| 5 bits | I2C register field width | no web source; protocol-internal detail |
| 530 bytes | internal memory layout | no web source; firmware-internal detail |
| 872 bytes | internal memory layout | no web source; firmware-internal detail |

## Summary

- Total `senza fonte` markers classified: 77 measure markers (+3 page-header counters = 80 tokens).
- Group (a) documentable: 3 (10 kHz [fonte](../measures.json#MC68HC908AP64-029), 400 kHz [fonte](../measures.json#MC68HC908AP64-030), both from the MC68HC908AP64 datasheet p. 241; plus 200 MHz [fonte](../measures.json#MC9328MXL-001), from the MC9328MXL datasheet p. 1).
- Group (b) not documentable: 72 (one further value, 200 MHz [fonte](../measures.json#MC9328MXL-001), closed in the second pass; one further value, 16 bits [fonte](../measures.json#F47-012), closed in the third pass; three further values, 2 kg [fonte](../measures.json#ADRIROBOT-001), 4 microphones [fonte](../measures.json#ADRIROBOT-002), 8 kHz [fonte](../measures.json#ADRIROBOT-003), closed in the fourth pass; three further values, 100 kbps [fonte](../measures.json#ADRIROBOT-PROCESSORI-001), 20-60 cm [fonte](../measures.json#ROBOTECH-2008-001), 260-1000 mm [fonte](../measures.json#ROBOTECH-2008-002), closed in the fifth pass; two further values, 56 mm [fonte](../measures.json#INSTRUCTABLES-IQBOT-002), 6 cells [fonte](../measures.json#INSTRUCTABLES-IQBOT-001), closed in the sixth pass).
- Group (c) already covered: 2 (20 MHz [fonte](../measures.json#MC68HC908AP64-019), already registered as MC68HC908AP64-019).

Group (a) has been closed in this turn: two new measures added to `docs/data/datasheets/mc68hc908ap64.json` (10 kHz [fonte](../measures.json#MC68HC908AP64-029) and 400 kHz [fonte](../measures.json#MC68HC908AP64-030), MMIIC baud-rate table, p. 241), and the `senza fonte` markers on `docs/research/measurement-protocol.md` lines 316 (both values) replaced with `[fonte]` links.

Group (b) second pass: the 200 MHz [fonte](../measures.json#MC9328MXL-001) marker on `docs/research/firmware-architecture.md` line 32 was replaced with a `[fonte]` link to MC9328MXL-001 (MC9328MXL datasheet, p. 1, core clock up to 200 MHz [fonte](../measures.json#MC9328MXL-001)). The measure was already registered; only the prose marker was missing. All other 72 group (b) values remain. The held datasheets were searched for all 26 distinct group (b) values (with alternate wordings, tables of baud rates, voltages, bus frequencies, channel counts, typical/min/max values, footnotes); only 200 MHz [fonte](../measures.json#MC9328MXL-001) matched verbatim with the same unit and meaning.

Group (b) third pass: the "16 bits [fonte](../measures.json#F47-012)" marker (previously unsourced) on `hardware/modules/brain-and-vision.md` line 37 was replaced with a `[fonte]` link to F47-012 (fascicolo 47, p. 15, larghezza di scrittura Flash). The fascicolo states the value; the datasheet (MC9328MXL) only states "16 Bit/Pixel" (TFT panel mode). All other 25 distinct group (b) values remain. The held sources searched were: fascicoli JSON (75), RoboTech slides (2008/2009) and scans, source-text extracts, raw data, and all `docs/data/datasheets/`. Each value was matched digit-for-digit and unit-for-unit, including decimal point/comma, spacing, case, and interval forms. Discarded matches are listed in the table above.

Group (b) fourth pass: three values closed via the adrirobot.it presentation page (https://win.adrirobot.it/id_01/principale/id_01.htm, archived as sources/outside/adrirobot-id01/adrirobot-id01.html): 2 kg [fonte](../measures.json#ADRIROBOT-001) ("PESO | 2 Kg [fonte](../measures.json#ADRIROBOT-001)"), 4 microphones [fonte](../measures.json#ADRIROBOT-002) ("MICROFONI | 4"), 8 kHz [fonte](../measures.json#ADRIROBOT-003) ("PWM, low-pass 8KHz [fonte](../measures.json#ADRIROBOT-003)"). The page is an independent web source that confirms the slide values. 21 distinct group (b) values remain without a source. Web searches without result are listed in the table above.

Group (b) fifth pass: three values closed via expanded web search: 100 kbps [fonte](../measures.json#ADRIROBOT-PROCESSORI-001) (adrirobot.it processori page, "Inter-integrated circuit bus module to operate up to 100 kbps [fonte](../measures.json#ADRIROBOT-PROCESSORI-001) (I²C)"), 20-60 cm [fonte](../measures.json#ROBOTECH-2008-001) (RoboTech 2008 PDF, "2 IR sensors: operative range 20-60cm [fonte](../measures.json#ROBOTECH-2008-001)"), 260-1000 mm [fonte](../measures.json#ROBOTECH-2008-002) (RoboTech 2008 PDF, "Range: 260mm senza fonte senza fonte-1000mm senza fonte senza fonte"). 12 V senza fonte was not closed: the Modifiche page states 12 V senza fonte as max input voltage for the power supply, not as the robot's operating voltage. 18 distinct group (b) values remain without a source.

Group (c) claims are linked, not re-recorded: `docs/research/firmware-architecture.md` line 26 and `docs/hardware/modules/motherboard.md` line 29 now cite MC68HC908AP64-019 for the 20 MHz [fonte](../measures.json#MC68HC908AP64-019) clock.
