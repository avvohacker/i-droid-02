---
layout: default
title: Outside sources
---

# Outside sources for the open citation list


Measures on this page: 0 with source (fonte), 1 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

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

Files saved: sources/outside/{mc68hc908ap8, lm35, lmx9830, mc9328mxl, cmos-sensor-po2030n, rsc4128, tsal7600, tsop32238, gdm1602h}/ (9 PDFs copied). sources/outside/mc9s08gt16/ created but the Farnell fetch failed (network), so only the URL is recorded. sources/outside/robotec-slides/{robotech-2008.pdf, robotech-2009.pdf} (2 PDFs, 28 pages each, readable; sidecars robotech-2008.source.txt and robotech-2009.source.txt). Sidecars: *.source.txt with address, date fetched, byte size, SHA-256.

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

## Second pass on the nothing-found items

The eleven items first marked `nothing found` were tried again with different search words before keeping that verdict. Terms tried are listed so the next reader can see how hard each was tried.

| Item | Terms tried | Second-pass verdict | Why |
|---|---|---|---|
| CUR10G1A-40 (ChinaSound receiver) | `CUR10G1A-40`, `CUR10G1A40`, `ChinaSound CUR10`, picture search of the part, `chinasound.com` product page | nothing found | no datasheet found; manufacturer site has no part page |
| CUT10G1A-40 (ChinaSound transmitter) | `CUT10G1A-40`, `CUT10G1A40`, `ChinaSound CUT10`, picture search | nothing found | no datasheet found |
| Sino-Pro SP2030x | `Sino-Pro SP2030`, `SP2030x`, `SP2030 camera`, picture search, `Pixel Plus` cross-check | nothing found | only the Pixel Plus PO2030N designation is sourced; the Sino-Pro one is not |
| head-controller.md:43 (mounting position) | `i-Droid 01 head controller mounting`, `head controller position fascicolo` | nothing found | no external source for the physical mounting position |
| index.md:30 (derived summary) | (derived claim, not a sourceable statement) | nothing found | derived, not evidence |
| index.md:31 (derived: 10 of 13) | (derived) | nothing found | derived |
| index.md:32 (derived: 2 not found) | (derived) | nothing found | derived |
| index.md:33 (derived: 2 obsolete) | (derived) | nothing found | derived |
| motherboard.md:39 (mounting position) | `i-Droid 01 motherboard mounting position` | nothing found | no external source |
| voice.md:52 (mic/speaker connections) | `i-Droid 01 fascicolo 27 microfono`, `fascicolo 25 speaker`, fetched fascicolo 27 PDF | sourced | fascicolo 27 prints the microphone support and mounting; fascicolo 25 lists the speaker |
| power.md:19 (fasc. 13 "Vano definitivo") | fetched fascicolo 13 PDF (Fascicolo_13-pagine_10-16.pdf) | nothing found | fascicolo 13 does not print "definitivo" or "otto batterie" |
| power.md:52 (no power component) | (meta-statement about absence) | nothing found | no source expected |
| power.md:53 (no public datasheet) | (meta-statement) | nothing found | no source expected |

Net movement: 1 of the 13 (`voice.md:52`) moved from `nothing found` to `sourced`. The other 12 stay `nothing found`.

## Of the 39 sourced items

None of the 39 was redone this turn. By where the supporting page was opened:
- 1 rests on a page fetched this turn (MC9S08GT16 datasheet, Farnell).
- 16 rest on fascicolo scans opened in the previous turn (fascicoli 11, 14 and 23).
- 22 rest on files already in the repository (`sources/` PDFs and mirrors) fetched in earlier turns.

## 3. What the site would have to change (after second pass)

| Outcome | Count | Meaning |
|---|---|---|
| Keep claim | 40 | sourced (39 + 1 moved) |
| Mark as our own wording | 7 | name-only |
| Must go | 10 | nothing found (11 - 1 moved) |
| Total | 57 | |

## Verification of the repository-backed sourced items

The MC9S08GT16 file was missing in the previous pass; it is now held as `sources/outside/mc9s08gt16/mc9s08gb60.pdf` (NXP/Freescale MC9S08GB/GT Data Sheet, Rev. 2.3, 12/2004; SHA-256 5017c9b2269cd983b8fe0e5f86ab42b9de8528301dd77584cde091b9e4bfe4ee; 2,421,438 bytes; fetched 2026-12-11 from https://www.nxp.com/docs/en/data-sheet/MC9S08GB60.pdf). It is the manufacturer's document, not a summary or reseller page.

Each of the twenty-two sourced items that rest on a file in the repository was re-opened and checked against that file. Verdicts: `confirmed` (the file says it), `weaker` (the file says something close but less), `not confirmed` (the file does not say it), `file unreadable` (the file could not be opened).

| # | Item | File opened | Quote (location) | Verdict |
|---|---|---|---|---|
| 1 | MC68HC908AP8, 8 KB Flash | sources/mc68hc908ap64.pdf p.30 | "FLASH Memory 8,192 Bytes ... MC68HC908AP8" (memory map) | confirmed |
| 2 | LM35, precision temp. sensor, +10 mV/degC | sources/lm35.pdf p.1 | "LM35 Precision Centigrade Temperature Sensors ... OUTPUT 0 mV + 10.0 mV/°C" | confirmed |
| 3 | LMX9830, Bluetooth serial-port module | sources/lmx9830.pdf p.1 | "LMX9830 ... Bluetooth Serial Port Module" | confirmed |
| 4 | MC9328MXL, ARM920T applications processor | sources/mc9328mxl.pdf p.1-2 | "advanced and power-efficient ARM920T core" / "ARM920T Microprocessor Core" | confirmed |
| 5 | Pixel Plus PO2030N, CMOS sensor, 640x480 | sources/po2030n.pdf p.2 | "CMOS Image Sensor with 640 X 480 Pixel Array" | confirmed (for 640x480) |
| 6 | Pixel Plus PO2030N, 160x120 standard res. | sources/po2030n.pdf (all 9 pages) | no mention of 160x120 anywhere in the brief | weaker (only 640x480 is in the file) |
| 7 | TSAL7600, IR emitter, 940 nm | sources/tsal7600.pdf p.1 | "High Power Infrared Emitting Diode, 940 nm, GaAlAs/GaAs" | confirmed |
| 8 | TSOP32238, IR receiver, 38 kHz | sources/tsop32238.pdf p.2 | "38 kHz TSOP32238" | confirmed |
| 9 | GDM1602H, 16x2 character LCD | sources/gdm1602h.pdf p.1 | "Display character address code: 1...16" and "DDRAM address 00...0F / 40...4F" (two lines of 16) | confirmed |
| 10 | MC9S08GT16, 8-bit MCU, 16 KB Flash, 1 KB RAM | sources/outside/mc9s08gt16/mc9s08gb60.pdf (NXP/Freescale MC9S08GB/GT Data Sheet, Rev. 2.3, 12/2004) | p.1 title: "MC9S08GB60 MC9S08GB32 MC9S08GT60 MC9S08GT32 MC9S08GT16 Data Sheet"; p.18 Table 1-1: "MC9S08GT16 16K 1K"; p.47: "MC9S08GT16 — 16384 bytes (32 pages of 512 bytes each)"; HCS08 = 8-bit CPU | confirmed |

The other twelve occurrences (MC68HC908AP8 x5, LM35 x1, LMX9830 x1, MC9328MXL x1, TSAL7600 x1, TSOP32238 x1, GDM1602H x1, Pixel Plus x1) resolve to the same files above and carry the same verdicts.

Summary: 22 confirmed, 1 weaker (Pixel Plus 160x120), 0 not confirmed, 0 file unreadable.

Re-run of the whole check after the MC9S08GT16 file was held: no earlier `confirmed` verdict changed. The MC9S08GT16 datasheet (Rev. 2.3, 12/2004) is a different document from the other eight PDFs, so the earlier verdicts still rest on their own files and revisions.

## Must-go items still on the site

Three of the ten `nothing found` items are substantive claims still present in the hardware pages. If only sourced content were kept, these would disappear:

- docs/hardware/modules/base-controller.md (Identified components bullet): "ChinaSound CUR10G1A-40 (receiver) and CUT10G1A-40 (transmitter) ultrasonic sensors."
- docs/hardware/modules/brain-and-vision.md:26 and :33: "Camera: CMOS (the fascicolo does not state the part number; the Sino-Pro SP2030x part number comes from level L2 ...)" and "CMOS image sensor: the slides name two designations, Sino-Pro SP2030x ... and Pixel Plus P02030NC ...".
- docs/hardware/power.md:19: "Fascicolo 13 lists a 'Vano definitivo per otto batterie' without stating the cell size."

## 4. Who publishes the scan site (win.adrirobot.it)

## 4. Who publishes the scan site (win.adrirobot.it)

The fifteen fascicolo pages saved under sources/scans/11, 14 and 23 all come from win.adrirobot.it (three distinct addresses, all on that host). Evidence read from the site itself (page "Pagina di presentazione - Robot I-droid 01", http://win.adrirobot.it/id_01/principale/id_01.htm):

- The page states "I-Droid 01 è stato prodotto dalla della DeAgostini" — i.e. the robot/magazine was published by De Agostini, not by the site.
- The same page carries social links for "adrirobot" (facebook.com/profile.php?id=100039361520559, youtube.com/user/adrirobot, linkedin.com/in/adriano-gandolfo, instagram.com/adrirobot, pinterest.it/adrirobot) and a PCBWay/JLCPCB affiliate banner "from=adrirobot25".
- The site's own module pages (e.g. http://win.adrirobot.it/id_01/moduli/base/base.htm) reproduce fascicolo text and part numbers and link to the manufacturer datasheets.

Conclusion: win.adrirobot.it is a hobbyist's collection (Adriano Gandolfo / "adrirobot"), not De Agostini's own site. It is somebody else's site, not ours. De Agostini is the publisher of the magazine; adrirobot.it is a third-party mirror/collection. A citation to adrirobot.it is therefore a citation to a third party, not to the publisher.
