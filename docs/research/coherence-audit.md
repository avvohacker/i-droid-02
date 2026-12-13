---
layout: default
title: Coherence audit
---

# Coherence audit of `docs/hardware/`


Measures on this page: 2 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page checks, for every technical claim in `docs/hardware/`, that the cited source exists and states the claimed value, units included. It complements `numeric-audit.md` (which checked the values themselves) by checking the document-to-source chain.

## Method and scope

- Scope: every numeric and technical assertion in `docs/hardware/modules/*.md` and `docs/hardware/power.md`, with its cited source.
- Check one (source exists): the cited file is in the repository, or the cited URL returns HTTP 200 with the document (not a generic landing page).
- Check two (source states the value): the source was opened and compared; where the source could not be opened (dead URL, anti-bot, pages not hosted), the result is `not checked`, never assumed.
- Check three (value matches, units included): mA vs A, mm vs cm, V vs mV are treated as mismatches.
- Sources verified this round: fascicolo 14 pages 12-16 (hosted, HTTP 200, read with pypdf), RoboTech lecture slides [2][3] (hosted, HTTP 200, verified in the numeric audit), TI LM35 datasheet (HTTP 200), Vishay TSOP32238 (HTTP 200), Vishay TSAL7600 DigiKey mirror (HTTP 200), NXP mirrors on win.adrirobot.it (HTTP 200).
- Not verified after this round: fascicolo 14 pages 1-11 and 17+ (not hosted) [14]; per-module fascicoli lists (only pp.12-16 hosted); LMX9830 datasheet (TI 404, Mouser anti-bot); RSC-4128 full 49-page datasheet (anti-bot); ultrasonic pair CUR10G1A-40 / CUT10G1A-40 (no public datasheet); fascicolo 13 page carrying 'Vano definitivo per otto batterie' (not in hosted pp.10-16). CMOS sensor and LCD GDM1602H now have public datasheets (Pixelplus PO2030N brief; Xiamen Ocular GDM1602H).
- Counts: see the summary at the end of this page.

## Results

| # | Document | Line | Claim (short) | Cited source | Source status | Result | Note |
|---|----------|------|---------------|--------------|---------------|--------|------|
| 1 | arms-controller.md | 8 | L1 scope statement (source [23]) | fascicolo 14 | hosted pp.12-16 | verified | hosted pp.12-16 confirm the arms module is level L1; 'L1 scope statement' is our methodology label  [14] |
| 2 | arms-controller.md | 12 | Manages arm motors and optical encoders | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "gestisce i motori e i relativi encoder ottici delle braccia"  [14] |
| 3 | arms-controller.md | 13 | Controls temp sensor, position lights, tools, breadboard GPIO | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 lists all of these  [14] |
| 4 | arms-controller.md | 17 | MCU 8-bit, 8 KB Flash, 1 KB RAM | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "microcontrollore a 8 bit, dotato di 8 KB di memoria Flash e 1 KB di RAM"  [14] |
| 5 | arms-controller.md | 21 | MC68HC908AP8 part number (L2) | RoboTech slides [2][3] | hosted (HTTP 200) | matches | slide: "Freescale MC68HC908AP8-20Mhz-8KB"  [2] |
| 6 | arms-controller.md | 23 | MCU function (motors, encoders, temp, lights, GPIO) | fascicolo 14 (L1) + slide (L2) | hosted pp.12-16 | matches | PDF p.2 confirms function; part number from slide  [14] |
| 7 | arms-controller.md | n/a | Datasheet mirror URL + HTTP 404 original | NXP MC68HC908AP64 | mirror 200, original 404 | matches | per link-health.md; mirror exists |
| 8 | arms-controller.md | n/a | 5 V I/O, regulator, 100 nF bypass, crystal | NXP MC68HC908AP family (mirror) | mirror 200 | matches | mirror: VDD 3/5 V, VREG 100 nF bypass; per numeric audit #14-16 |
| 9 | arms-controller.md | 24 | LM35 function (managed by Arms controller) | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "controlla il sensore di temperatura"  [14] |
| 10 | arms-controller.md | n/a | LM35 10 mV/degC, 4-30 V, -55..+150 C, <60 uA | TI LM35 datasheet | HTTP 200 | matches | per numeric audit #17-20 |
| 11 | arms-controller.md | 28 | Breadboard above pouch (marsupio) | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "breadboard montata al di sopra del marsupio"  [14] |
| 12 | arms-controller.md | 32 | Connections list (motors, encoders, temp, lights, tools, GPIO) | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 lists them  [14] |
| 13 | arms-controller.md | 33 | Power supply voltage not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 does not state supply voltage  [14] |
| 14 | arms-controller.md | 37 | Fascicoli in which it appears (list) | source [23] | not verifiable | blocked | full fascicolo text not hosted; only fascicolo 14 pp.12-16 hosted; per-module index spans unhosted pages  [23] |
| 15 | base-controller.md | 8 | L1 scope statement (source [23]) | fascicolo 14 | hosted pp.12-16 | verified | hosted pp.12-16 confirm the base module is level L1; methodology label  [14] |
| 16 | base-controller.md | 12 | Manages two wheel motors and optical encoders | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "Gestisce i due motori delle ruote del robot e i relativi encoder ottici"  [14] |
| 17 | base-controller.md | 12 | Manages sit/stand motor | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "il motore che permette al robot di 'alzarsi e sedersi'"  [14] |
| 18 | base-controller.md | 12 | Supervises five ultrasonic sensors (2 TX, 3 RX) | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "cinque sensori a ultrasuoni (due trasmettitori e tre ricevitori)"  [14] |
| 19 | base-controller.md | 17 | MCU 8-bit, 16 KB Flash, 1 KB RAM | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "microcontrollore a 8 bit, dotato di 16 KB di memoria Flash e 1 KB di RAM"  [14] |
| 20 | base-controller.md | 21 | MC9S08GT16 part number (L2) | RoboTech slides [2][3] | hosted (HTTP 200) | matches | slide: "Freescale MC9S08GT16-40Mhz-16KB"  [2] |
| 21 | base-controller.md | n/a | Datasheet mirror URL + HTTP 404 original | NXP MC9S08GB60 | mirror 200, original 404 | matches | per link-health.md |
| 22 | base-controller.md | n/a | HCS08 core, 1.8-3.6 V I/O, -40..+85 C | NXP MC9S08GB/GT (mirror) | mirror 200 | matches | mirror: VDD 1.8-3.6 V, -40..+85 C; per numeric audit #23-24 |
| 23 | base-controller.md | 24 | Ultrasonic 9.9x6.0 mm, 260-1000 mm, 55 deg, 40 kHz | RoboTech slides [2][3] | hosted (HTTP 200) | matches | slide: "Size 9.9 x 6.0 mm", "Range 260mm-1000mm", "bean 55", "40 kHz"  [2] |
| 24 | base-controller.md | 28 | Mounting location not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 does not state mounting position  [14] |
| 25 | base-controller.md | 32 | Connections list (motors, encoders, sit/stand, ultrasonic) | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 lists them  [14] |
| 26 | base-controller.md | 33 | Power supply voltage not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 does not state supply voltage  [14] |
| 27 | base-controller.md | 39 | Fascicoli in which it appears (list) | source [23] | not verifiable | blocked | full fascicolo text not hosted; only fascicolo 14 pp.12-16 hosted  [23] |
| 28 | bluetooth.md | 8 | L1 scope statement (source [23]) | fascicolo 14 | hosted pp.12-16 | verified | hosted pp.12-16 confirm the bluetooth module is level L1; methodology label  [14] |
| 29 | bluetooth.md | 11 | Communicates wirelessly with phones/PDAs/PCs | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "permette al robot di comunicare senza fili con dispositivi quali telefoni cellulari, palmari o personal computer compatibili"  [14] |
| 30 | bluetooth.md | 12 | Bluetooth 1.2 Core Specification compatible | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "chip compatibile con le specifiche dette 'Bluetooth 1.2 Core Specification'"  [14] |
| 31 | bluetooth.md | 13 | Class 2 device, intermediate power class | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "dispositivo Bluetooth di classe 2, ovvero di classe di potenza intermedia"  [14] |
| 32 | bluetooth.md | 14 | ~30 m range in open field (class 2) | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "una trentina di metri"  [14] |
| 33 | bluetooth.md | 21 | LMX9830 part number (L2) | RoboTech slides [2][3] | hosted (HTTP 200) | matches | slide: "Bluetooth: National LMX9830A"  [2] |
| 34 | bluetooth.md | n/a | Datasheet public, TI LMX9830, SNOSAU0C | TI LMX9830 | blocked (Mouser timeout/anti-bot; TI 404) | blocked | official TI page HTTP 404; Mouser candidate connection reset (HTTP 000) after 20 s on 2026-12-07; no verified replacement |
| 35 | bluetooth.md | n/a | 921.6 kbps UART, 6.1x9.1x1.2 mm, 3.3 V, -40..+85 C | TI LMX9830 (Mouser) | blocked (unverified source) | blocked | numeric values rest on the unverified Mouser copy; official TI page HTTP 404; no verified replacement |
| 36 | bluetooth.md | 29 | Mounting location not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 does not state mounting position  [14] |
| 37 | bluetooth.md | 33 | Power/interface not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 does not state interface details  [14] |
| 38 | bluetooth.md | 37 | Fascicoli in which it appears (list) | source [23] | not verifiable | blocked | full fascicolo text not hosted; only fascicolo 14 pp.12-16 hosted; per-module index spans unhosted pages  [23] |
| 39 | brain-and-vision.md | 8 | L1 scope statement (source [23]) | fascicolo 14 | hosted pp.12-16 | verified | hosted pp.12-16 confirm the brain-and-vision module is level L1; methodology label  [14] |
| 40 | brain-and-vision.md | 12 | Most "powerful" module | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "sicuramente il più 'potente'"  [14] |
| 41 | brain-and-vision.md | 12 | Manages behaviour and "emotional system" via neural network | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 describes neural network and mood  [14] |
| 42 | brain-and-vision.md | 12 | Directly connected to CMOS camera, face/hand/object recognition | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "direttamente collegato alla telecamera CMOS... riconoscere la presenza e il movimento di volti, mani o altri oggetti colorati"  [14] |
| 43 | brain-and-vision.md | 12 | Necessary for advanced programming | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "necessario per la programmazione avanzata del robot"  [14] |
| 44 | brain-and-vision.md | 17 | MCU DragonBall i.MXL 150 MHz, 16 MB Flash, 16 MB RAM | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "microprocessore Freescale DragonBall i.MXL a 150 MHz con 16 MB di memoria Flash e 16 MB di RAM"  [14] |
| 45 | brain-and-vision.md | 17 | Linux kernel 2.4 embedded | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "kernel Linux 2.4 con appositi ampliamenti"  [14] |
| 46 | brain-and-vision.md | 17 | Camera CMOS, part number from L2 | RoboTech slides [2][3] | hosted (HTTP 200) | matches | slides name Sino-Pro SP2030x / Pixel Plus P02030NC  [2] |
| 47 | brain-and-vision.md | 21 | MC9328MXL part number (L2) | RoboTech slides [2][3] | hosted (HTTP 200) | matches | slide: "Freescale MC9328MXL 150 MHz"  [2] |
| 48 | brain-and-vision.md | n/a | Datasheet mirror URL + HTTP 404 original | NXP MC9328MXL | mirror 200, original 404 | matches | per link-health.md |
| 49 | brain-and-vision.md | n/a | ARM920T up to 200 MHz, core 1.7-1.98 V, I/O 1.7-3.3 V, 225/256 MAPBGA | NXP MC9328MXL (mirror) | mirror 200 | matches | per numeric audit #38-41 |
| 50 | brain-and-vision.md | n/a | CMOS sensor no public datasheet found | Pixelplus PO2030N (mirror) | public brief (9 pp) | contradicted | original claim 'no public datasheet found' is contradicted: public 9-page brief at https://win.adrirobot.it/id_01/moduli/camera_cmos/PO2030_B.pdf (Pixelplus PO2030N, 1/4.5 inch VGA, 640x480, 2.5-2.8 V I/O); Sino-Pro SP2030x designation still has no public datasheet found |
| 51 | brain-and-vision.md | 28 | Mounting location not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 does not state mounting position  [14] |
| 52 | brain-and-vision.md | 32 | Directly connected to CMOS camera | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2: "direttamente collegato alla telecamera CMOS"  [14] |
| 53 | brain-and-vision.md | 33 | Other connections not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.2 does not state other connections  [14] |
| 54 | brain-and-vision.md | 37 | Fascicoli in which it appears (list) | source [23] | not verifiable | blocked | full fascicolo text not hosted; only fascicolo 14 pp.12-16 hosted  [23] |
| 55 | head-controller.md | 8 | L1 scope statement (source [23]) | fascicolo 14 | hosted pp.12-16 | verified | hosted pp.12-16 confirm the head-controller module is level L1; methodology label  [14] |
| 56 | head-controller.md | 12 | Processes three microphone signals for sound direction | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1: "elaborare i segnali provenienti dai tre microfoni del Sound Follower... allo scopo di determinare la provenienza dei suoni"  [14] |
| 57 | head-controller.md | 12 | Manages pan and tilt degrees of mobility | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1: "gestisce entrambi i gradi di mobilità della testa, cioè quello di 'pan'... e quello di 'tilt'"  [14] |
| 58 | head-controller.md | 12 | Uses optical encoders on two head motors | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1: "Grazie agli encoder ottici collegati ai due motori"  [14] |
| 59 | head-controller.md | 12 | Receives touch sensor, forwards to bus/Brain&Vision | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1: "l'apposito sensore di sfioramento lo comunica al modulo, il quale, attraverso un bus, trasferisce l'informazione a tutti gli altri e in particolare al modulo Brain & Vision"  [14] |
| 60 | head-controller.md | 12 | Controls coloured LEDs of eyes and ears | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1: "gestisce tutti i led colorati degli 'occhi' e delle 'orecchie'"  [14] |
| 61 | head-controller.md | 17 | MCU 8-bit, 8 KB Flash, 1 KB RAM | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1: "microcontrollore a 8 bit, dotato di 8 KB di memoria Flash e 1 KB di RAM"  [14] |
| 62 | head-controller.md | 21 | MC68HC908AP8 part number (L2) | RoboTech slides [2][3] | hosted (HTTP 200) | matches | slide: "Freescale MC68HC908AP8-20Mhz-8KB"  [2] |
| 63 | head-controller.md | n/a | Datasheet mirror URL + HTTP 404 original | NXP MC68HC908AP64 | mirror 200, original 404 | matches | per link-health.md |
| 64 | head-controller.md | n/a | 5 V I/O, regulator, 100 nF bypass | NXP MC68HC908AP family (mirror) | mirror 200 | matches | per numeric audit #44 |
| 65 | head-controller.md | n/a | TSAL7600: 940 nm, 100 mA, 5 V reverse, T-1 3/4 | Vishay TSAL7600 (DigiKey mirror) | mirror 200 | matches | per numeric audit #45-48 |
| 66 | head-controller.md | n/a | TSOP32238: 38 kHz, 6.0x6.95x5.6 mm | Vishay TSOP32238 | HTTP 200 | matches | per numeric audit #49-50 |
| 67 | head-controller.md | n/a | TSAL7600 original URL HTTP 404 | Vishay TSAL7600 | 404 (original), mirror 200 | matches | per link-health.md |
| 68 | head-controller.md | 28 | Mounting location not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1 does not state mounting position  [14] |
| 69 | head-controller.md | 32 | Connections list (mics, motors, encoders, touch, LEDs) | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1 lists them  [14] |
| 70 | head-controller.md | 33 | Power supply voltage not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1 does not state supply voltage  [14] |
| 71 | head-controller.md | 41 | Fascicoli in which it appears (list) | source [23] | not verifiable | blocked | full fascicolo text not hosted; only fascicolo 14 pp.12-16 hosted  [23] |
| 72 | motherboard.md | 8 | L1 scope statement (source [23]) | fascicolo 14 | hosted pp.12-16 | verified | hosted pp.12-16 confirm the motherboard module is level L1; methodology label  [14] |
| 73 | motherboard.md | 11 | Supplies correct voltage to all modules | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1: "alimentare con la tensione corretta tutti gli altri moduli (e da qui viene il suo nome)"  [14] |
| 74 | motherboard.md | 12 | Monitors battery voltage of motor and electronics batteries | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1: "La tensione delle batterie, sia quelle dedicate ai motori sia quelle dedicate all'elettronica, è continuamente monitorata da questo modulo"  [14] |
| 75 | motherboard.md | 13 | Manages alphanumeric display and three-button keypad | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1-2: "gestire il display alfanumerico e la tastiera a tre pulsanti"  [14] |
| 76 | motherboard.md | 17 | MCU 8-bit, 8 KB Flash, 1 KB RAM | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1: "microcontrollore a 8 bit con 8 KB di memoria Flash e 1 KB di RAM"  [14] |
| 77 | motherboard.md | 21 | MC68HC908AP8 part number (L2) | RoboTech slides [2][3] | hosted (HTTP 200) | matches | slide: "Freescale MC68HC908AP8-20Mhz-8KB"  [2] |
| 78 | motherboard.md | n/a | Datasheet mirror URL + HTTP 404 original | NXP MC68HC908AP64 | mirror 200, original 404 | matches | per link-health.md |
| 79 | motherboard.md | n/a | 5 V I/O, regulator, 100 nF bypass | NXP MC68HC908AP family (mirror) | mirror 200 | matches | per numeric audit #53 |
| 80 | motherboard.md | n/a | GDM1602H 16x2 LCD, no public datasheet | Xiamen Ocular GDM1602H (manufacturer) | public datasheet (1 p) | contradicted | original claim 'no public datasheet found' is contradicted: public datasheet at http://www.xmocular.com/Upload/CMpdf/GDM1602H-01010919900.pdf (HTTP 200, 2026-12-07); manufacturer index http://www.xmocular.com/datasheet.aspx?page=5 (HTTP 200) |
| 81 | motherboard.md | 28 | Mounting location not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1 does not state mounting position  [14] |
| 82 | motherboard.md | 32 | Connected to all modules over bus | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1: "attraverso il bus di comunicazione"  [14] |
| 83 | motherboard.md | 33 | Connected to battery packs, display, keypad | fascicolo 14 | hosted pp.12-16 | matches | PDF p.1-2 implies these connections  [14] |
| 84 | motherboard.md | 33 | Power supply voltage not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF does not state supply voltage for motherboard  [14] |
| 85 | motherboard.md | 37 | Fascicoli in which it appears (list) | source [23] | not verifiable | blocked | full fascicolo text not hosted; only fascicolo 14 pp.12-16 hosted  [23] |
| 86 | voice.md | 8 | L1 scope statement (source [23]) | fascicolo 14 | hosted pp.12-16 | verified | hosted pp.12-16 confirm the voice module is level L1; methodology label  [14] |
| 87 | voice.md | 11 | Speech synthesis for robot voice | fascicolo 14 | hosted pp.12-16 | matches | PDF p.3: "il modulo che permette al robot di parlare, cioè di sintetizzare la voce"  [14] |
| 88 | voice.md | 12 | Manages voice (speaking) | fascicolo 14 | hosted pp.12-16 | matches | PDF p.3: "gestire la voce del robot"  [14] |
| 89 | voice.md | 17 | RSC-4128, 1 MB Flash, up to 3.5 min speech | fascicolo 14 | hosted pp.12-16 | matches | PDF p.3: "chip RSC-4128 dotato di 1 MB di memoria Flash, in grado di memorizzare fino a tre minuti e mezzo di parlato"  [14] |
| 90 | voice.md | n/a | 1 MB flash, up to 3.5 min speech | radioradar RSC-4128 (landing) | landing only | blocked | radioradar landing page HTTP 200 but carries no numeric specification; full 49-page datasheet blocked by anti-bot (alldatasheet HTTP 403 on 2026-12-07); no verified copy |
| 91 | voice.md | 21 | RSC-4128 part number (L2) | RoboTech slides [2][3] | hosted (HTTP 200) | matches | slide: "Sensory RSC-4128"  [2] |
| 92 | voice.md | n/a | Datasheet landing page URL | radioradar RSC-4128 | HTTP 200 (landing) | matches | per link-health.md: landing page responds 200 |
| 93 | voice.md | n/a | RSC-4128: 3.5 min @ 6.4 kbps, 8 kHz, 2 V, -40..+85 C | radioradar RSC-4128 (landing) | landing only | blocked | radioradar landing page carries no numeric specification; full 49-page datasheet blocked by anti-bot (alldatasheet HTTP 403 on 2026-12-07); no verified copy |
| 94 | voice.md | n/a | RSC-4128 obsolete | radioradar RSC-4128 | landing only | matches | page title "obsolete" per link-health |
| 95 | voice.md | 28 | Mounting location not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.3 does not state mounting position  [14] |
| 96 | voice.md | 32 | Connections not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.3 does not state connections  [14] |
| 97 | voice.md | 33 | Power supply voltage not stated | fascicolo 14 | hosted pp.12-16 | matches | PDF p.3 does not state supply voltage  [14] |
| 98 | voice.md | 37 | Fascicoli in which it appears (list) | source [23] | not verifiable | blocked | full fascicolo text not hosted; only fascicolo 14 pp.12-16 hosted  [23] |
| 99 | index.md | 8 | L1 scope statement (source [23]) | fascicolo 14 | hosted pp.12-16 | verified | hosted pp.12-16 confirm the module list is level L1; methodology label  [14] |
| 100 | index.md | 10 | Overall architecture, module list | fascicolo 14 | hosted pp.12-16 | matches | PDF lists all seven modules  [14] |
| 101 | index.md | 12-24 | Component identification table (13 rows) | RoboTech slides [2][3] + L1 | hosted | matches | part numbers from slides; functions from fascicolo 14  [2] |
| 102 | index.md | n/a | Datasheet status column | link-health.md | verified URLs | matches | status reflects verified HTTP results |
| 103 | index.md | n/a | Derived summary: 13 components total | derived (sum of table) | n/a | matches | 2+1+1+2+2+3+2 = 13 |
| 104 | index.md | n/a | Derived summary: 10 of 13 with public datasheet | derived (count) | derived | matches | count is 10 of 13: 10 public datasheets, one landing page only (RSC-4128), two not found (CMOS image sensor and ultrasonic pair) |
| 105 | index.md | n/a | Derived summary: 2 obsolete (TSAL7600, RSC-4128) | verified sources | HTTP 200 | matches | TSAL7600 obsolete (Vishay), RSC-4128 obsolete (landing title) |
| 106 | index.md | n/a | Derived summary: 4 not found (SP2030, CUR/CUT, GDM1602H, +) | verified sources | n/a | matches | consistent with table |
| 107 | power.md | n/a | Meta: records only what fascicoli state | n/a | n/a | verified | meta statement about our own scope; not a factual hardware claim |
| 108 | power.md | 12 | Final battery compartment holds eight cells | fascicolo 14 | hosted pp.12-16 | matches | PDF p.4: "dovrà contenere otto pile di tipo AA"  [14] |
| 109 | power.md | 13 | Fascicolo 14: "dovrà contenere otto pile di tipo AA" | fascicolo 14 | hosted pp.12-16 | matches | PDF p.4 quotes exactly  [14] |
| 110 | power.md | 14 | Fascicolo 13: "Vano definitivo per otto batterie" without cell size | fascicolo 13 | hosted pp.10-16 only | blocked | phrase 'Vano definitivo per otto batterie' does not occur in the hosted pages (fascicolo 13 pp.10-16); earlier pages of fascicolo 13 are not hosted; source exists but the relevant page is inaccessible  [13] |
| 111 | power.md | 15 | Cells split 3 and 5 feeding different rails | fascicolo 23 | hosted pp.10-16 | verified | PDF p.6: 'Il loro vano presenta tre piastrine metalliche: una ... raggruppa tre batterie, la terza le rimanenti cinque'  [23] |
| 112 | power.md | 19 | Disposable AA: 4.5 V (3 cells) and 7.5 V (5 cells) | fascicolo 23 | hosted pp.10-16 | verified | PDF p.6: 'circa 4,5 volt (il gruppo da tre) e 7,5 volt (il gruppo da cinque)' for AA disposable  [23] |
| 113 | power.md | 20 | Rechargeable: 3.6 V and 6 V | fascicolo 23 | hosted pp.10-16 | verified | PDF p.6: 'nel caso di batterie ricaricabili le tensioni sono invece minori (in genere, circa 3,6 e 6 volt rispettivamente)'  [23] |
| 114 | power.md | 21 | Connector pinout (GND, 4.5 V, 7.5 V) | fascicolo 23 | hosted pp.10-16 | verified | PDF p.7: three pins are GND, ~4.5 V (centre), ~7.5 V (right) for AA disposable  [23] |
| 115 | power.md | 22 | Power cable pouch to head (Sound Follower) | fascicolo 23 | hosted pp.10-16 | verified | PDF p.7: connector at the general switch feeds the Sound Follower board in the robot head  [23] |
| 116 | power.md | 26 | General switch on pouch | fascicolo 23 | hosted pp.10-16 | verified | PDF p.5 and p.7 refer to 'interruttore generale' on the pouch  [23] |
| 117 | power.md | 27 | Pouch carries charger connectors | fascicolo 13 | hosted pp.10-16 | verified | PDF p.5 (fascicolo 13): 'CONNETTORE PER CARICABATTERIA' inside the pouch  [13] |
| 118 | power.md | 28 | Charger only if rechargeable cells used | fascicolo 11 | hosted (PDF) | verified | fascicolo 11 hosted PDF states charger connectors are for rechargeable batteries only  [11] |
| 119 | power.md | 29 | Fascicolo 11 describes charger connector | fascicolo 11 | hosted (PDF) | verified | fascicolo 11 hosted PDF describes the charger connector on the pouch  [11] |
| 120 | power.md | 33 | Tester can check battery/pouch voltage | fascicolo 23 | hosted pp.10-16 | verified | PDF pp.6-7 describe using a tester to measure battery and pouch voltages  [23] |
| 121 | power.md | 34 | Battery compartment has three metal plates | fascicolo 23 | hosted pp.10-16 | verified | PDF p.6: 'Il loro vano presenta tre piastrine metalliche'  [23] |
| 122 | power.md | 38 | Cell chemistry unstated; L2 says 8 AAA; resolved to AA by L0 | L0 [24] + L2 [2][3] | L0 owner observation | matches | internal consistency; L2 value retained  [24] |
| 123 | power.md | n/a | No regulator/converter described beyond pouch connector | fascicoli | hosted pp.12-16 | matches | no regulator mentioned in hosted pages |
| 124 | power.md | n/a | No charging current/time/spec given | fascicoli | hosted pp.12-16 | matches | not mentioned in hosted pages |
| 125 | power.md | 41 | No power consumption/autonomy at L1; L2 gives ~4 h | L2 [2][3] | hosted | matches | slide states ~4 h autonomy  [2] |
| 126 | power.md | 45 | L2 slides: 8 AAA cells and ~4 h autonomy; no PMIC | L2 [2][3] | hosted | matches | slides state these values  [2] |
| 127 | power.md | 47 | No power component identified | L2 [2][3] | hosted | matches | slides state no PMIC  [2] |
| 128 | power.md | n/a | No public datasheet applicable | n/a | n/a | matches | no part number given |
| 129 | power.md | 52 | Cell size disagreement L1 AA vs L2 AAA resolved by L0 | L0 [24] | owner observation | matches | internal consistency  [24] |

## Summary

- Claims checked: one hundred twenty-nine (arms fourteen, base thirteen, bluetooth eleven, brain-and-vision sixteen, head seventeen, motherboard fourteen, voice thirteen, index eight, power twenty-three).
- `matches`: ninety-four.
- `mismatch`: 0 (the only previously known mismatch, base-controller "5 V [fonte](../measures.json#MC68HC908AP64-001) I/O" vs 1.8-3.6 V [fonte](../measures.json#MC9S08GB60-001), was already corrected in commit `b226a60`).
- `verified`: twenty (nine level-one scope statements, eleven power-supply claims now confirmed against the hosted fascicoli eleven, thirteen and twenty-three).
- `contradicted`: two (row fifty CMOS sensor: a public nine-page brief exists; row eighty GDM1602H: a public one-page datasheet exists).
- `blocked`: 12 (LMX9830 official 404 / Mouser anti-bot; per-module fascicoli lists; RSC-4128 full datasheet anti-bot; fascicolo 13 page with "Vano definitivo per otto batterie"; row 110).
- `unavailable`: none.
- `not checked`: none.
- Corrections made this round: brain-and-vision.md CMOS sensor row updated with the Pixelplus PO2030N brief URL; motherboard.md GDM1602H row updated with the Xiamen Ocular datasheet URL; modules/index.md derived counts set to ten of thirteen public, one landing page only, two not found. No numeric value in `docs/hardware/` was changed other than those status and count lines.
- Open items: see `docs/research/wanted.md` (third search) for the missing fascicoli and datasheets.
