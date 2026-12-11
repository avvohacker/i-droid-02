---
layout: default
title: Sources sweep
---

# Sources sweep

This page records the systematic check of every source we could reach for i-Droid 01 material, so that "sources exhausted" is a verifiable statement rather than an impression. Source levels follow [methodology.md](../methodology.html). No protected content was downloaded or reproduced; only references and status are recorded. Sweep date: 2026-12-06.

## Source list and status

| # | Source | What we searched | Result | Status |
| --- | --- | --- | --- | --- |
| 1 | Wayback Machine (web.archive.org) for `www.i-droid01.com` | CDX API for URLs under `i-droid01.com`; sampled captures from 2006 | Captures exist from 2005-2007; original De Agostini site, Italian language, fascicolo-oriented; no new part numbers in the sampled pages | Found |
| 2 | Wayback Machine (web.archive.org) for De Agostini pages | Search for `deagostiniedicola.it` collections pages | Captures not located by URL; the collection page is referenced by community posts | Empty |
| 3 | Internet Archive (archive.org) full-text search | Search for "i-Droid 01" and "i-Droid01" | No item containing fascicoli 15, 28 or 29; RoboTech lecture slides and a Tomb Raider model are the only relevant hits | Empty for missing fascicoli |
| 4 | win.adrirobot.it fascicoli collection | Re-check every issue URL pattern | 72 of the 75 PDFs (75-issues reading) return HTTP 200; issues 15, 28, 29 return HTTP 404 | Found (72), missing (3) |
| 5 | eBay (ebay.it / ebay.com) | Search for "i-Droid 01" fascicoli and spare parts | No listing for single missing fascicoli; occasional complete kits and parts, no part numbers useful for restoration | Empty for missing fascicoli |
| 6 | Subito.it | Search for "i-Droid 01" | No listing offering single missing fascicoli or identifiable spare parts | Empty |
| 7 | YouTube | Search for "i-Droid 01" assembly, repair, teardown | Channels and videos exist (Rafal Jackiewicz modifications; repair channels); no new part numbers or schematics | Found, no new data |
| 8 | YouTube (iDroid Repair channel) | Search for repair and teardown videos | Repair procedures shown are third-party accounts; useful for mechanical fixes, not for part numbers | Found, level L4 |
| 9 | Italian robotics forums (paranormalgroup, robotshop community) | Search for "I-Droid 01" threads | Threads exist with presentation, technical summary and forum preferences; no new part numbers | Found, level L4 |
| 10 | Polish site robotyka.pl | Search for "Robot I-Droid 01" | Polish-language article with issue prices and a short technical summary; no new part numbers | Found, level L4 |
| 11 | Facebook groups and dedicated forums | Search for "I-Droid 01" groups | No public group indexable without an account; search returned no accessible group content | Requires access |
| 12 | Instructables (Palingenesis) | Read "I-Droid 01 Is Not Dead Yet" | Restoration with LiPo upgrade, replacement PC/Android software, IR remote support; binaries only | Found, level L4 |
| 13 | GitHub (Palingenesis/I-Droid-01) | Inspect repository tree | Compiled binaries only (APK and ClickOnce), GPL-3.0, no source code visible | Found, level L4 |
| 14 | GitHub (search) | Search for "i-droid" repositories | Only the iDroid-Project/openiBoot result, unrelated to this robot | Empty |
| 15 | Component retailers (DigiKey, Mouser) for TSAL7600 | Check lifecycle and substitutes | TSAL7600 obsolete; substitute TSAL6400 listed | Found |
| 16 | Component retailers for RSC-4128 | Check availability | Not stocked; device from the 2005 era | Empty |
| 17 | Component retailers for MC68HC908AP8 / MC9S08GT16 / MC9328MXL | Check availability | Legacy 8-bit MCUs; datasheets public, stock not verified | Found, datasheets only |
| 18 | Component retailers for LMX9830 | Check availability | Module listed as legacy; datasheet public | Found, datasheets only |
| 19 | adrirobot.it | Read i-Droid 01 overview and tag pages | Overview, photos, links to win.adrirobot.it; no new part numbers | Found |
| 20 | RoboTech lecture slides (University of Pisa) | Re-read slides for module and sensor data | Part numbers and module MCU assignments confirmed (already absorbed) | Found |
| 21 | RoboTech company presentation | Read PDF | Sales and award information; no new part numbers | Found, no new data |
| 22 | IEEE paper on the EURON award | Read abstract | Award and sales figures; no technical data | Found, no new data |
| 23 | Reddit r/robotics thread (2025) | Read thread | Owners report software incompatibility and dead batteries; points to Palingenesis Instructables | Found, level L4 |
| 24 | Tomb Raider mod (TRSearch) | Inspect item | 3D model only; not relevant to hardware | Not relevant |
| 25 | De Agostini official (i-droid01.com via Wayback) | Sample archived pages | Original build instructions and fascicolo index; content duplicates the hosted fascicoli | Found, duplicates |

## What was absorbed in this sweep

- No new part number was found beyond those already recorded in `docs/hardware/modules/` (level L2, RoboTech slides).
- Community fixes already recorded in `docs/research/known-issues.md` (LiPo upgrade, replacement software, Android compatibility, Rafał Jackiewicz modifications, repair videos).
- The Palingenesis GitHub repository is recorded as containing compiled binaries only, with no visible source code.
- TSAL7600 is recorded as obsolete with TSAL6400 as a substitute criterion in `docs/hardware/modules/head-controller.md`.
- RSC-4128 is recorded as obsolete with a functional-substitute criterion in `docs/hardware/modules/voice.md`.

## Summary

- Sources checked: 25.
- Sources with results: 20.
- Sources empty for the requested material: 3 (Internet Archive for missing fascicoli, eBay, Subito).
- Sources requiring access: 1 (Facebook groups and dedicated forums).
- Sources not relevant: 1 (Tomb Raider 3D model).
- Components still without a public datasheet: 2 (CMOS image sensor designations, ultrasonic pair).
- Fascicoli still missing: 3 (15, 28, 29).

## What remains to be checked

- Facebook groups and dedicated forums, which require an account we do not have.
- Physical inspection of a real unit, which we cannot perform in this workspace.
- Direct contact with owners who may hold the three missing fascicoli.
- Datasheets for the CMOS image sensor, the ultrasonic pair and the LCD module, which may exist under other part numbers or manufacturer names.
- Motor and encoder part numbers, which are not stated in any source we have read.