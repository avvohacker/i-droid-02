---
layout: default
title: Sources
---

# Sources

All URLs below were retrieved and read by us on **2026-12-06** unless a different date is stated. Summaries are ours; protected text is not reproduced. Third-party material keeps its own licence.

## A. Designer and manufacturer (RoboTech srl)

1. RoboTech srl, *SERVICE ROBOTICS* presentation (PDF), 2015. URL: https://www.robotechsrl.com/robotech/wp-content/uploads/2015/04/ROBOTECH_presentation_ENG.pdf. Notes: confirms i-Droid 01 was sold 2005-2011 in Italy, Poland, Japan, Spain, Netherlands, Portugal, Belgium, Brazil; about 100,000 units; De Agostini partnership; 2008 EURON/EUnited Robotics Technology Transfer Award.
2. Teti, G. (RoboTech), *I-Droid01 Humanoid Robot* lecture slides, Corso di Percezione Robotica, Universita di Pisa, 2007. URL: https://didawiki.cli.di.unipi.it/lib/exe/fetch.php/pro/lezione_d.i_-_esercitazione_umanoide.pdf.
3. Teti, G. (RoboTech), *I-Droid 01 Humanoid Robot* lecture slides, 2008. URL: https://didawiki.cli.di.unipi.it/lib/exe/fetch.php/pro/pro2008/lezione_d.i_2008_-_esercitazione_robot_umanoide.pdf.
4. Teti, G. (RoboTech), *I-Droid 01 Humanoid Robot* lecture slides, 2009. URL: https://didawiki.cli.di.unipi.it/lib/exe/fetch.php/pro/pro2009-d1-robotumanoide.pdf.
5. IEEE, *The Fifth EURON/EUnited Robotics Technology Transfer Award* (PDF). URL: https://ieeexplore.ieee.org/iel5/100/4624568/04624593.pdf.

## B. De Agostini publication and fascicoli (magazine issues)

6. Adriano (adrirobot.it), *Robot I Droid 01*, 2020-05-04. URL: https://www.adrirobot.it/robot_a-fascicoli/robot-i-droid-01. Notes: 75 fascicoli, 8.90 EUR, 9 build phases, RoboTech design.
7. Adriano (adrirobot.it), *Robot DeAgostini con componenti allegati a fascicoli*. URL: https://www.adrirobot.it/robot-deagostini-con-componenti-allegati-a-fascicoli.
8. Adriano (adrirobot.it), *Robot di tipo commerciale - Presentazione*. URL: https://www.adrirobot.it/robot-commerciali/.
9. Adriano (adrirobot.it), tag *i-droid 01*. URL: https://www.adrirobot.it/tag/i-droid-01.
10. win.adrirobot.it, *Fascicolo 1 - pagine 12-16* (PDF). URL: http://win.adrirobot.it/id_01/istruzioni/Fascicolo_01-pagine_12-16.pdf.
11. win.adrirobot.it, *Fascicolo 2 - pagine 13-16* (PDF). URL: http://win.adrirobot.it/id_01/istruzioni/Fascicolo_02-pagine_13-16.pdf.
12. win.adrirobot.it, *Fascicolo 5 - pagine 13-16* (PDF). URL: http://win.adrirobot.it/id_01/istruzioni/Fascicolo_05-pagine_13-16.pdf.
13. win.adrirobot.it, *Fascicolo 6 - pagine 11-16* (PDF). URL: http://win.adrirobot.it/id_01/istruzioni/Fascicolo_06-pagine_11-16.pdf.
14. robotyka.pl, *Robot I-Droid 01 w twoim domu*, 2006-03-04. URL: https://robotyka.pl/robot-i-droid-01-w-twoim-domu. Notes: Polish edition, 75 issues, price schedule, i-droid.pl referenced.

## C. Community projects and fixes

15. Palingenesis, *I-Droid 01 Is Not Dead Yet. [AKA I-Qbot 01]*, Instructables, 2022-11-01, licence CC BY-NC-SA 4.0. URL: https://www.instructables.com/I-Droid-01-Is-Not-Dead-Yet-AKA-I-Qbot-01. Notes: LiPo battery upgrade, MH MINI 360 step-down, 1N4001 diodes, Windows PC and Android control software, IR remote control.
16. Palingenesis, *I-Droid-01* repository, GitHub, licence GPL-3.0. URL: https://github.com/Palingenesis/I-Droid-01. Notes: PC and Android applications.
17. Palingenesis blog post on i-Droid 01. URL: https://timsblogplace.blogspot.com/2020/12/i-droid-01.html.
18. Reddit r/robotics, *Does anyone remember i-Droid 01 / i-QBot 01?*, 2025-07-08. URL: https://www.reddit.com/r/robotics/comments/1luvpm4/does_anyone_remember_idroid_01_iqbot_01/. Notes: owner reports on programming limits and PC connectivity.

## D. Video

19. Rafał Jackiewicz, YouTube channel (i-Droid modifications: Li-ion, digital compass, 12V/230V, solar panels; autonomous control attempt 02). URL: https://www.youtube.com/channel/UCXPRcTc_Rz2vGOBBgnc669w.
20. iDroid Repair, YouTube channel (@idroidrepair382). URL: https://www.youtube.com/@idroidrepair382/about.

## E. Not relevant / false positives

21. iDroid-Project on GitHub (openiBoot etc.) is about porting iOS concepts to other devices, not the De Agostini robot. URL: https://github.com/iDroid-Project/openiBoot. Listed only to avoid confusion.
22. GeoSn0w/iDroid-Resurrected is also unrelated. URL: https://github.com/GeoSn0w/iDroid-Resurrected.

## F. win.adrirobot.it fascicoli collection

23. win.adrirobot.it, collection of i-Droid 01 instruction PDFs (fascicoli), base URL http://win.adrirobot.it/id_01/istruzioni/. Individual files and their HTTP status codes are listed in docs/research/fascicoli.md. Retrieved and read by us on 2026-12-06; 72 of 75 files returned HTTP 200, issues 15, 28, and 29 returned HTTP 404 under every filename pattern we tried.

Text extraction follow-up (2026-12-06): all 72 hosted PDFs were parsed with `pypdf`; every one yielded extractable text (0 image-only). The resulting component list is in [docs/research/bom.md](research/bom.md): 297 component rows across 68 of the 72 fascicoli, with phase, fascicolo number and source [23] for each row. No part number is stated in any fascicolo we read.

## H. Communication module (LMX9830)

25. Texas Instruments, *LMX9830 Bluetooth Serial Port Module* datasheet, Rev. B
    (SNOSAU0B, May 2008, revised April 2013), saved as
    `sources/lmx9830.pdf` (2,303,707 bytes,
    sha256 1a3882339829de60947cb29fe9db3d4ef9362b8bd3c93225dd58f38d962b47d4,
    55 pages, captured 2026-12-07). Mirror URL used:
    http://radioaktiv.ru/ds/ti/snosau0b.pdf. Notes: class 2 Bluetooth 2.0
    module; UART 2.4 to 921.6 kbps (pp. 1, 13); input sensitivity better
    than -80 dBm (pp. 1-2); 6.1 x 9.1 x 1.2 mm (p. 3); 3.3 V radio supply
    (p. 6); -40 to +85 C (p. 23). The official TI and Mouser URLs returned
    HTTP 404 / connection errors on 2026-12-07.

## I. Microcontroller (MC68HC908AP64)

26. Freescale/NXP, *MC68HC908AP Family Data Sheet* (Rev. 4), saved as
    `sources/mc68hc908ap64.pdf` (1,992,435 bytes,
    sha256 278172911a13e0f577314a50f9a5c698060bcd21bbb7beea39fdc212684d55b2,
    322 pages, captured 2026-12-07). Mirror URL used:
    http://win.adrirobot.it/datasheet/processori/pdf/MC68HC908AP64.pdf.
    Notes: 8-bit MCU, 8 KB flash, 20 MHz clock (p. 86), 5 V I/O with on-chip
    regulator and 100 nF bypass. Used on the Motherboard and Arms/Head
    controllers; monitors battery voltage on both rails.

## G. Owner observation

24. Owner of an i-Droid 01 unit, direct observation, 2026-12-06. Notes: the cells used in the unit were AA size. Source level: L0 (direct observation on a real unit), distinct from L1 and L2. Cited as [24].

## Access note

Some sources are in Italian or Polish; quotations are kept in the original language. We did not reproduce protected text; only short factual summaries and links are given.
