---
layout: default
title: Known issues
---

# Known issues


Measures on this page: 10 with source (fonte), 1 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

## Battery

- Original cells: fascicolo 14 states 8 AA [fonte](../measures.json#F11-004) cells [23]; level L2 and community reports state 8 AAA cells [2][3][15]. The disagreement is resolved in favour of AA by direct owner observation (L0, source [24]); level L2's value is retained as RoboTech's data. After 16+ years, original NiMH/alkaline cells are usually dead [15].
- Community fix: upgrade to LiPo cells, 6 cells [fonte](../measures.json#INSTRUCTABLES-IQBOT-001), about 27 x 9 x 56 mm [fonte](../measures.json#INSTRUCTABLES-IQBOT-002) (quadcopter size), with a MH MINI 360 step-down converter set to 5 V [fonte](../measures.json#MC68HC908AP64-001) output for logic voltage and two 1N4001 protection diodes [15]. The buck output must be set to 5 V [fonte](../measures.json#MC68HC908AP64-001) and the logic pin checked before connecting the robot's power cable [15]. (Reported by one owner; not verified by us [15].)

## Control software

- Original PC software is reported as incompatible with current operating systems [15].
- Replacement control software for Windows PC and Android, plus IR remote control support, was published by Palingenesis under GPL-3.0 [15][16]. Sony phones were reported to have problems with the Android app [15].
- Palingenesis's GitHub repository [16] contains compiled binaries only: `Android_Application/Tims_Android_IDroid01_Controller.apk` (about 10.3 MB) and a ClickOnce Windows application under `PC_Aplication/` (`setup.exe` plus `.deploy`/`.manifest` files), plus a `README.md` and a `LICENSE` (GPL-3.0). No source code is visible in the tree we retrieved; the repository reports no primary language. Reuse therefore means running those binaries, not modifying them, unless the source is obtained separately [16].

## Mechanical

- Small screws and plastic parts are easy to lose during assembly; the original manual recommends a 1 m [fonte](../measures.json#F01-002) x 0.5 m [fonte](../measures.json#F01-003) work area [10].

## Programming

- User programs can be stored on the robot, but reprogramming the main OS is reported as not supported by the original software [18]. (Forum opinion, unverified [18].)

## What we do not know

- We have no failure statistics and no repair manual.
- We have not verified any of the reported fixes on hardware.
- We do not know which fascicoli contain spare parts or replacements.
- Replacement criteria for aged parts are documented in [repairs/replacements.md](../repairs/replacements.html) and [repairs/parts.json](../repairs/parts.json). Component-level electrical values are not stated in the fascicoli.
- Issues 15, 28 and 29 of the 75 fascicoli (75-issues reading) were not hosted at win.adrirobot.it under any filename pattern we tried at the time of the first harvest (HTTP 404); they are now hosted and saved under `sources/scans/` with extractable text [23].

## Community fixes and modifications (level L4)

All entries below are third-party reports. They are not reproduced or verified by us.

- **LiPo battery upgrade** (level L4, source [15]): replacement of the original cells with 6 LiPo cells of about 27 x 9 x 56 mm [fonte](../measures.json#INSTRUCTABLES-IQBOT-002) (quadcopter size), a MH MINI 360 step-down converter set to 5 V [fonte](../measures.json#MC68HC908AP64-001) for logic voltage, and two 1N4001 protection diodes. The buck output must be set to 5 V [fonte](../measures.json#MC68HC908AP64-001) and the logic pin checked before connecting the robot's power cable. Reported by one owner; not verified by us [15].
- **Replacement control software** (level L4, sources [15][16]): Palingenesis published Windows PC and Android control software, plus IR remote control support, under GPL-3.0. The repository contains compiled binaries only; no source code is visible in the tree we retrieved [16].
- **Android compatibility** (level L4, source [15]): Sony phones were reported to have problems with the Android app [15].
- **Hardware modifications by Rafał Jackiewicz** (level L4, source [19]): Li-ion battery conversion, digital compass, 12 V/230 V senza fonte operation, solar panels, and an autonomous control attempt. Described on the author's YouTube channel; not reproduced by us [19].
- **Repair videos** (level L4, source [20]): the iDroid Repair channel documents repair work on i-Droid units; the procedures shown are third-party accounts [20].
