---
layout: default
title: Numeric audit
---

# Numeric audit of `docs/hardware/`

This page records the verification of every numeric claim in `docs/hardware/`
(module pages and `power.md`) that attributes a value to an external,
downloadable document (fascicolo PDF, RoboTech lecture slide, manufacturer
datasheet). It implements the audit requested for the repository.

## Scope and method

- Scope: numeric statements in `docs/hardware/modules/*.md` and
  `docs/hardware/power.md` that cite an external document as their source.
- Method: for each cited URL, record the HTTP status code returned on
  fetch; extract the relevant value from the document (or a public copy when
  the cited URL is dead) and compare it with the value printed in the corpus.
- Classification of each claim:
  - `confirmed` — the cited (or equivalent public) document states the same
    value.
  - `wrong value` — the document states a different value; the corpus is
    corrected.
  - `source gone` — the cited URL no longer responds (HTTP gone) and no
    equivalent public copy was found; the value is left in place and the gap
    is recorded.
  - `not verifiable` — the document was retrieved but does not contain the
    value (for example, it appears only on a page not included in the file we
    hold).
- Counts: numeric claims audited, all under the claim limit, so no
  sampling or truncation was applied.
- Public copies used where the cited URL is dead: win.adrirobot.it mirrors
  for the NXP datasheets; Mouser/Octopart/DigiKey and the VR Stamp datasheet
  for TSAL7600 and RSC-4128. [34]

## Results

| # | File | Claimed value | Cited source | Cited URL HTTP | Result | Evidence |
|---|------|---------------|--------------|----------------|--------|----------|
| 1 | power.md | 8 AA cells | fascicolo 14 | 200 | confirmed | fasc. 14: "dovrà contenere otto pile di tipo AA"  [23] |
| 2 | power.md | "Vano definitivo per otto batterie" (fasc. 13) | fascicolo 13 pp. 10-16 | 200 | not verifiable | phrase not present in the retrieved pages 10-16  [23] |
| 3 | power.md | 3 cells + 5 cells split | fascicolo 23 | 200 | confirmed | fasc. 23: "gruppo di tre batterie" / "rimanenti cinque"  [23] |
| 4 | power.md | 4.5 V (3 cells, disposable) | fascicolo 23 | 200 | confirmed | fasc. 23: "circa 4,5 volt (il gruppo da tre)"  [23] |
| 5 | power.md | 7.5 V (5 cells, disposable) | fascicolo 23 | 200 | confirmed | fasc. 23: "circa 7,5 volt (il gruppo da cinque)"  [23] |
| 6 | power.md | 3.6 V / 6 V (rechargeable) | fascicolo 23 | 200 | confirmed | fasc. 23: "circa 3,6 e 6 volt rispettivamente"  [23] |
| 7 | power.md | pin 1 GND, pin 2 ~4.5 V, pin 3 ~7.5 V | fascicolo 23 | 200 | confirmed | fasc. 23: "tre pin hanno la scritta... secondo... circa 4,5 volt... a destra... 7,5 volt"  [23] |
| 8 | power.md | three metal plates (GND, 3-cell, 5-cell) | fascicolo 23 | 200 | confirmed | fasc. 23: "presenta tre piastrine metalliche"  [23] |
| 9 | power.md | 8 AAA cells (RoboTech slide set A) | slides [2][3] | 200 | confirmed | slide: "8 AAA, 1.5V each" |
| 10 | power.md | 8 AA cells (RoboTech slide set B) | slides [2][3] | 200 | confirmed | slide: "Batteries: 8 AA, 4 hours autonomy" |
| 11 | power.md | ~4 h autonomy | slides [2][3] | 200 | confirmed | slide: "4 hours autonomy" |
| 12 | arms-controller.md | 8-bit MCU, 8 KB Flash, 1 KB RAM | fascicolo 14 | 200 | confirmed | fasc. 14; matches MC68HC908AP8 datasheet (8,192 B flash, 1,024 B RAM)  [23] |
| 13 | arms-controller.md | MC68HC908AP8, 8 KB flash, 20 MHz | slides [2][3] | 200 | confirmed | slide: "Freescale MC68HC908AP8-20Mhz-8KB" |
| 14 | arms-controller.md | 5 V I/O (MC68HC908AP8) | NXP MC68HC908AP family | 404 (cited); 200 (mirror) | confirmed | mirror: VDD 3 V or 5 V operation; on-chip regulator  [26] |
| 15 | arms-controller.md | on-chip regulator, 100 nF bypass | NXP MC68HC908AP family | 404 (cited); 200 (mirror) | confirmed | mirror: "VREG requires an external ceramic bypass capacitor of 100 nF"  [26] |
| 16 | arms-controller.md | crystal oscillator | NXP MC68HC908AP family | 404 (cited); 200 (mirror) | confirmed | mirror: "32-kHz crystal-oscillator with 32 MHz internal PLL"  [26] |
| 17 | arms-controller.md | LM35: 10 mV/°C | TI LM35 | 200 | confirmed | TI: "Temperature Slope 10 mV/°C" | [36]
| 18 | arms-controller.md | LM35: 4-30 V supply | TI LM35 | 200 | confirmed | TI: "Supply Voltage (+VS) 4 30 V" | [36]
| 19 | arms-controller.md | LM35: -55 to +150 °C | TI LM35 | 200 | confirmed | TI: "−55° to +150°C" | [36]
| 20 | arms-controller.md | LM35: under 60 uA drain | TI LM35 | 200 | confirmed | TI: "LM35 device draws only 60 μA" | [36]
| 21 | base-controller.md | 8-bit MCU, 16 KB Flash, 1 KB RAM | fascicolo 14 | 200 | confirmed | fasc. 14; matches MC9S08GT16 datasheet (16,384 B flash, 1,024 B RAM)  [23] |
| 22 | base-controller.md | MC9S08GT16, 16 KB flash, 40 MHz | slides [2][3] | 200 | confirmed | slide: "Freescale MC9S08GT16-40Mhz-16KB" |
| 23 | base-controller.md | MC9S08GT16: HCS08 core, -40 to +85 °C | NXP MC9S08GB/GT | 404 (cited); 200 (mirror) | confirmed | mirror: "Temperature Range = –40 to 85°C"  [30] |
| 24 | base-controller.md | MC9S08GT16: 5 V I/O | NXP MC9S08GB/GT | 404 (cited); 200 (mirror) | wrong value | mirror: VDD = 1.8 - 3.6 V. Corrected to "1.8-3.6 V I/O"  [30] |
| 25 | base-controller.md | 5 ultrasonic sensors, 40 kHz | fascicolo 14 / slides | 200 | confirmed | slide: "40 kHz" (CUR10G1A-40 / CUT10G1A-40)  [23] |
| 26 | base-controller.md | ultrasonic: 9.9 x 6.0 mm | slides [2][3] (set A) | 200 | confirmed | slide: "Size: 9.9 x 6.0 mm" |
| 27 | base-controller.md | ultrasonic: 260-1000 mm range | slides [2][3] (set A) | 200 | confirmed | slide: "Range: 260mm-1000mm" |
| 28 | base-controller.md | ultrasonic: 55° beam | slides [2][3] (set A) | 200 | confirmed | slide: "bean: 55°" |
| 29 | bluetooth.md | Bluetooth 1.2 Core Specification | fascicolo 14 | 200 | confirmed | fasc. 14  [23] |
| 30 | bluetooth.md | class 2, ~30 m range | fascicolo 14 | 200 | confirmed | fasc. 14  [23] |
| 31 | bluetooth.md | LMX9830: up to 921.6 kbps | TI LMX9830 | 403 (Jameco); 200 (Mouser) | confirmed | Mouser/TI: "Configurable UART speed up to 921.6 kbps"  [25] |
| 32 | bluetooth.md | LMX9830: 6.1 x 9.1 x 1.2 mm | TI LMX9830 | 403 (Jameco); 200 (Mouser) | confirmed | Mouser/TI: "small form factor (6.1 mm x 9.1 mm x 1.2 mm)"  [25] |
| 33 | bluetooth.md | LMX9830: 3.3 V | TI LMX9830 | 403 (Jameco); 200 (Mouser) | confirmed | Mouser/TI: "VCC = 3.3 V"  [25] |
| 34 | bluetooth.md | LMX9830: -40 to +85 °C | TI LMX9830 | 403 (Jameco); 200 (Mouser) | confirmed | Mouser/TI: "TA = -40°C to +85°C"  [25] |
| 35 | brain-and-vision.md | DragonBall i.MXL at 150 MHz | fascicolo 14 | 200 | confirmed | fasc. 14; slide: "Freescale MC9328MXL 150MHz"  [23] |
| 36 | brain-and-vision.md | 16 MB Flash, 16 MB RAM | fascicolo 14 / slides | 200 | confirmed | slide: "16 MB Flash, 16 MB SDRAM"  [23] |
| 37 | brain-and-vision.md | Linux kernel 2.4 | fascicolo 14 | 200 | confirmed | fasc. 14  [23] |
| 38 | brain-and-vision.md | MC9328MXL: ARM920T, up to 200 MHz | NXP MC9328MXL | 404 (cited); 200 (public copy) | confirmed | public copy: "ARM920T microprocessor core"; "200 MHz: 1.8 to 2.0V"  [29] |
| 39 | brain-and-vision.md | MC9328MXL: core 1.7-1.98 V | NXP MC9328MXL | 404 (cited); 200 (public copy) | confirmed | public copy: "Operating Voltage Range: 1.7 V to 1.98 V core"  [29] |
| 40 | brain-and-vision.md | MC9328MXL: I/O 1.7-3.3 V | NXP MC9328MXL | 404 (cited); 200 (public copy) | confirmed | public copy: "1.7 V to 3.3 V I/O"  [29] |
| 41 | brain-and-vision.md | MC9328MXL: 225/256 MAPBGA | NXP MC9328MXL | 404 (cited); 200 (public copy) | confirmed | public copy: "256-pin MAPBGA / 225-contact MAPBGA"  [29] |
| 42 | head-controller.md | 8-bit MCU, 8 KB Flash, 1 KB RAM | fascicolo 14 | 200 | confirmed | fasc. 14; matches MC68HC908AP8 datasheet  [23] |
| 43 | head-controller.md | MC68HC908AP8, 8 KB flash, 20 MHz | slides [2][3] | 200 | confirmed | slide: "Freescale MC68HC908AP8-20Mhz-8KB" |
| 44 | head-controller.md | MC68HC908AP8: 5 V I/O, regulator, 100 nF bypass | NXP MC68HC908AP family | 404 (cited); 200 (mirror) | confirmed | mirror: "VREG requires an external ceramic bypass capacitor of 100 nF"  [26] |
| 45 | head-controller.md | TSAL7600: 940 nm | Vishay TSAL7600 | 404 (cited); 200 (public copy) | confirmed | public copy: "Peak wavelength: λp = 940 nm"  [34] |
| 46 | head-controller.md | TSAL7600: 100 mA forward current | Vishay TSAL7600 | 404 (cited); 200 (public copy) | confirmed | public copy: "Forward current IF 100 mA"  [34] |
| 47 | head-controller.md | TSAL7600: 5 V reverse | Vishay TSAL7600 | 404 (cited); 200 (public copy) | confirmed | public copy: "Reverse Voltage VR 5 V"  [34] |
| 48 | head-controller.md | TSAL7600: T-1 3/4 package | Vishay TSAL7600 | 404 (cited); 200 (public copy) | confirmed | public copy: "T-1¾"  [34] |
| 49 | head-controller.md | TSOP32238: 38 kHz | Vishay TSOP32238 | 200 | confirmed | Vishay: "38 kHz TSOP32238"  [35] |
| 50 | head-controller.md | TSOP32238: 6.0 x 6.95 x 5.6 mm | Vishay TSOP32238 | 200 | confirmed | Vishay: "Dimensions (mm) 6.0 W x 6.95 H x 5.6 D"  [35] |
| 51 | motherboard.md | 8-bit MCU, 8 KB Flash, 1 KB RAM | fascicolo 14 | 200 | confirmed | fasc. 14; matches MC68HC908AP8 datasheet  [23] |
| 52 | motherboard.md | MC68HC908AP8, 8 KB flash, 20 MHz | slides [2][3] | 200 | confirmed | slide: "Freescale MC68HC908AP8-20Mhz-8KB" |
| 53 | motherboard.md | MC68HC908AP8: 5 V I/O, regulator, 100 nF bypass | NXP MC68HC908AP family | 404 (cited); 200 (mirror) | confirmed | mirror: "VREG requires an external ceramic bypass capacitor of 100 nF"  [26] |
| 54 | voice.md | 1 MB external Flash | fascicolo 14 | 200 | confirmed | fasc. 14  [23] |
| 55 | voice.md | "Voice: Sensory RSC-4128, 1 MB Flash Simultaneous R/W" | slides [2][3] | 200 | confirmed | slide: "Sensory RSC4128-Flash 1MB" |
| 56 | voice.md | RSC-4128: 8-bit mixed-signal, 16-bit ADC, 10-bit DAC, 24 GPIO, 4 timers, 1 MB flash | datasheet (via radioradar) | 200 (landing page only) | confirmed | secondary: EDN/CMU/emcelettronica confirm 16-bit ADC, 10-bit DAC, 24 GPIO, 4 timers, 1 MB flash  [32] |
| 57 | voice.md | RSC-4128: VDD 2.7-3.6 V | datasheet (via radioradar) | 200 (landing page only) | confirmed | VR Stamp datasheet: "VDD = 2.70V - 3.6V"  [32] |
| 58 | voice.md | RSC-4128: 26 mA typical at 3 V | datasheet (via radioradar) | 200 (landing page only) | confirmed | VR Stamp datasheet: "IACT = 26mA @ 3V (typ. for complete module)"  [32] |
| 59 | voice.md | RSC-4128: sleep under 20 uA | datasheet (via radioradar) | 200 (landing page only) | confirmed | VR Stamp datasheet: "ISLEEP = <20uA @ 3V"  [32] |
| 60 | voice.md | RSC-4128: 14 MHz from 3.57 MHz crystal | datasheet (via radioradar) | 200 (landing page only) | confirmed | VR Stamp: "14MHz (main)"; Electronic Design: 14.32 MHz from 3.579 MHz crystal  [32] |
| 61 | power.md | charger only with rechargeable cells | fascicolo 11 | 200 | confirmed | fasc. 11  [23] |
| 62 | head-controller.md | "5 V reverse" (TSAL7600) | Vishay TSAL7600 | 404 (cited); 200 (public copy) | confirmed | public copy: "Reverse Voltage VR 5 V"  [34] |

## Summary

- Numeric claims audited; no truncation applied.
- One claim corrected: `base-controller.md` "5 V I/O" for the MC9S08GT16, changed to [30]
  "1.8-3.6 V I/O" (the MC9S08GB/GT datasheet states VDD = 1.8 - 3.6 V) [30].
- Three cited NXP datasheet URLs are gone (HTTP gone) (MC68HC908AP64, MC9S08GB60, [30],
  MC9328MXL); the values were re-verified against public mirrors and confirmed. [30]
- One cited Vishay TSAL7600 URL is gone (HTTP gone); values re-verified via a public [34].
  distributor copy and confirmed.
- One cited Jameco LMX9830 URL is gone (HTTP gone); values re-verified via TI/Mouser [25].
  and confirmed.
- One claim not verifiable: the "Vano definitivo per otto batterie" phrase cited to
  fascicolo 13 was not found in the retrieved pages ten to sixteen of that fascicolo. [23]
- No value was invented; values not covered by any source are recorded in
  `docs/research/gaps.md`.
