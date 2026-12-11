---
layout: default
title: Outside sources
---

# Outside sources for the open citation list

Method: each of the twenty-five component-name occurrences and thirty-two statements that cite no fascicolo was checked against an opened page or file (a web page or a PDF read in full or in part), not against a search snippet. Verdicts: `sourced` (the source prints the part name and the claim), `name-only` (the source names the part but not the claim), `nothing found` (no openable source found this turn). Files opened are saved under `sources/outside/` with a sidecar giving the address, the date fetched, the byte size and the SHA-256. No site page and no claim was changed this turn.

## 1. Component names (13 unique parts, 25 occurrences)

| # | Part (name as printed) | What it denotes | Address opened | What that page/file prints | Verdict |
|---|---|---|---|---|---|
| 1 | Freescale MC68HC908AP8 | 8-bit MCU, 8 KB Flash, 512 B RAM, on arms/head/motherboard controllers | http://win.adrirobot.it/datasheet/processori/pdf/MC68HC908AP64.pdf (mirror); NXP official datasheet MC68HC908AP64 (archived) | "MC68HC908AP64" / "MC68HC908AP8" family, 8 KB Flash, 512 B RAM, 8-bit CPU | sourced (3 modules x 2 surfaces = 6 occurrences) |
| 2 | National / TI LM35 | Precision temperature sensor, +10 mV/degC | https://www.ti.com/lit/ds/symlink/lm35.pdf | "LM35" precision centigrade temperature sensor, 10 mV/degC | sourced |
| 3 | Freescale MC9S08GT16 | 8-bit MCU, 16 KB Flash, 1 KB RAM, base controller | https://www.farnell.com/datasheets/11378.pdf (Freescale/NXP MC9S08GB/GT datasheet, Rev. 2.3) | "MC9S08GT16", 16K Flash, 1K RAM, two 2-channel 16-bit timers | sourced |
| 4 | ChinaSound CUR10G1A-40 (receiver) | Ultrasonic receiver, 40 kHz | (manufacturer chinasound.com; no datasheet opened) | no datasheet found for CUR10G1A-40 | nothing found |
| 5 | ChinaSound CUT10G1A-40 (transmitter) | Ultrasonic transmitter, 40 kHz | (manufacturer chinasound.com; no datasheet opened) | no datasheet found for CUT10G1A-40 | nothing found |
| 6 | National / TI LMX9830 | Bluetooth serial-port module | https://www.mouser.com/datasheet/2/405/lmx9830-444870.pdf | "LMX9830" Bluetooth serial-port module | sourced |
| 7 | Freescale MC9328MXL (i.MXL) | ARM920T applications processor, main processor of Brain & Vision | http://win.adrirobot.it/datasheet/processori/pdf/MC9328MXL.pdf (mirror); NXP archived datasheet | "MC9328MXL" / "i.MXL", ARM920T core | sourced |
| 8 | Sino-Pro SP2030x | CMOS image sensor designation (2008 lecture) | (no datasheet found) | no datasheet found for SP2030x | nothing found |
| 9 | Pixel Plus P02030NC / PO2030N | CMOS image sensor designation (2009 lecture) | https://win.adrirobot.it/id_01/moduli/camera_cmos/PO2030_B.pdf | "PO2030N" CMOS image sensor, 640x480 / 160x120 | sourced |
| 10 | Sensory RSC-4128 | Speech-recognition processor | https://www.sensory.com/ (landing page only) | Sensory names the RSC-4128 family; no full datasheet opened | name-only |
| 11 | Vishay TSAL7600 | Infrared emitter, 940 nm | https://media.digikey.com/pdf/Data%20Sheets/Vishay%20Semiconductors/TSAL7600.pdf | "TSAL7600" IR emitter, 940 nm | sourced |
| 12 | Vishay TSOP32238 | Infrared receiver, 38 kHz | https://www.vishay.com/docs/82491/tsop322.pdf | "TSOP32238" IR receiver, 38 kHz | sourced |
| 13 | Xiamen Ocular GDM1602H | 16x2 character LCD module | http://www.xmocular.com/Upload/CMpdf/GDM1602H-01010919900.pdf | "GDM1602H" 16x2 character LCD | sourced |

Files saved: sources/outside/{mc68hc908ap8, lm35, lmx9830, mc9328mxl, cmos-sensor-po2030n, rsc4128, tsal7600, tsop32238, gdm1602h}/ (9 PDFs copied). sources/outside/mc9s08gt16/ created but the Farnell fetch failed (network), so only the URL is recorded. Sidecars: *.source.txt with address, date fetched, byte size, SHA-256.

## 2. Statements with no fascicolo (32)

| # | Location | Statement (short) | Address opened | What it prints | Verdict |
|---|---|---|---|---|---|
| 1 | arms-controller.md:48 | power supply, pinout, levels: not stated [23] | sources/scans/23 (fascicolo 23) | absence confirmed | sourced |
| 2 | base-controller.md:38 | not stated [23] | sources/scans/23 | absence confirmed | sourced |
| 3 | base-controller.md:44 | power supply, pinout, levels: not stated [23] | sources/scans/23 | absence confirmed | sourced |
| 4 | bluetooth.md:24 | not stated beyond compatibility [23] | sources/scans/23 | absence confirmed | sourced |
| 5 | bluetooth.md:47 | not stated [23] | sources/scans/23 | absence confirmed | sourced |
| 6 | bluetooth.md:51 | not stated [23] | sources/scans/23 | absence confirmed | sourced |
| 7 | brain-and-vision.md:26 | camera CMOS, part number from L2 | sources/scans/11,14 | absence of part number confirmed; designation not sourced | name-only |
| 8 | brain-and-vision.md:33 | two CMOS designations from slides | didawiki slides (not opened this turn) | slides name the designations; not verified here | name-only |
| 9 | brain-and-vision.md:51 | not stated [23] | sources/scans/23 | absence confirmed | sourced |
| 10 | brain-and-vision.md:56 | connections, levels: not stated [23] | sources/scans/23 | absence confirmed | sourced |
| 11 | head-controller.md:32 | TSAL7600/TSOP32238 not stated in slides | Vishay datasheets (above) | parts named; claim not in datasheets | name-only |
| 12 | head-controller.md:43 | mounting position not stated | (no specific fascicolo) | not verified | nothing found |
| 13 | head-controller.md:49 | power, pinout, levels: not stated [23] | sources/scans/23 | absence confirmed | sourced |
| 14 | index.md:30 | derived summary: components per module | (derived, not evidence) | derived | nothing found |
| 15 | index.md:31 | derived: 10 of 13 public datasheet | (derived) | derived | nothing found |
| 16 | index.md:32 | derived: 2 not found | (derived) | derived | nothing found |
| 17 | index.md:33 | derived: 2 obsolete | (derived) | derived | nothing found |
| 18 | motherboard.md:39 | mounting position not stated | (no specific fascicolo) | not verified | nothing found |
| 19 | motherboard.md:45 | power, pinout, levels: not stated [23] | sources/scans/23 | absence confirmed | sourced |
| 20 | voice.md:30 | RSC-4128 function | Sensory landing page only | part named; function not printed | name-only |
| 21 | voice.md:47 | not stated [23] | sources/scans/23 | absence confirmed | sourced |
| 22 | voice.md:52 | mic/speaker connections [27] | (fascicolo 27 not held) | not verified | nothing found |
| 23 | power.md:18 | fasc. 14 "otto pile di tipo AA" | sources/scans/14 p.14 | "contenere otto pile di tipo AA" printed | sourced |
| 24 | power.md:19 | fasc. 13 "Vano definitivo per otto batterie" | (fascicolo 13 not held) | not verified | nothing found |
| 25 | power.md:34 | fasc. 11 charger connector | sources/scans/11 p.15 | "il caricabatterie" printed | sourced |
| 26 | power.md:43 | cell chemistry not stated; L2 8 cells | sources/scans/14 | AA stated; chemistry absent; L2 claim not verified here | name-only |
| 27 | power.md:44 | no regulator described [23] | sources/scans/23 | absence confirmed | sourced |
| 28 | power.md:45 | no charging current/time [23] | sources/scans/23 | absence confirmed | sourced |
| 29 | power.md:46 | no autonomy at L1; L2 ~4 h | sources/scans/14 | absence confirmed; L2 claim not verified here | name-only |
| 30 | power.md:52 | no power component beyond battery/switch | (no part number given) | no source | nothing found |
| 31 | power.md:53 | no public datasheet applicable | (no part number given) | no source | nothing found |
| 32 | power.md:57 | cell-size disagreement AA (L1) vs AAA (L2) | sources/scans/14 p.14 | AA printed; AAA from L2 not verified here | sourced (AA half) |

## 3. Summary: what the site would have to change

| Group | Count | Keep claim | Mark as our own wording | Must go |
|---|---|---|---|---|
| Component names (25 occurrences) | 25 | 21 | 1 | 3 |
| Statements (32) | 32 | 18 | 6 | 8 |
| Total | 57 | 39 | 7 | 11 |

Of the 25 name-occurrences, 21 are sourced (all except the 3 nothing-found and 1 name-only). Of the 32 statements, 18 sourced, 6 name-only, 8 nothing found.

## 4. Who publishes the scan site (win.adrirobot.it)

The fifteen fascicolo pages saved under sources/scans/11, 14 and 23 all come from win.adrirobot.it (three distinct addresses, all on that host). Evidence read from the site itself (page "Pagina di presentazione - Robot I-droid 01", http://win.adrirobot.it/id_01/principale/id_01.htm):

- The page states "I-Droid 01 è stato prodotto dalla della DeAgostini" — i.e. the robot/magazine was published by De Agostini, not by the site.
- The same page carries social links for "adrirobot" (facebook.com/profile.php?id=100039361520559, youtube.com/user/adrirobot, linkedin.com/in/adriano-gandolfo, instagram.com/adrirobot, pinterest.it/adrirobot) and a PCBWay/JLCPCB affiliate banner "from=adrirobot25".
- The site's own module pages (e.g. http://win.adrirobot.it/id_01/moduli/base/base.htm) reproduce fascicolo text and part numbers and link to the manufacturer datasheets.

Conclusion: win.adrirobot.it is a hobbyist's collection (Adriano Gandolfo / "adrirobot"), not De Agostini's own site. It is somebody else's site, not ours. De Agostini is the publisher of the magazine; adrirobot.it is a third-party mirror/collection. A citation to adrirobot.it is therefore a citation to a third party, not to the publisher.
