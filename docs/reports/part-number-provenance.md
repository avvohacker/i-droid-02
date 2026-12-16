---
layout: default
title: Part number provenance
---

# Part number provenance


Measures on this page: 6 with source (fonte), 3 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This report traces three unidentified part numbers to the commit that first introduced each into the repository and gives one verdict per number: `sourced`, `derived`, or `unsourced`. Verdicts come from git history and from the documents the introducing commit cites; no value is filled in by plausibility.

A `sourced` number is one that a commit points at a document that names it. A `derived` number is one that a commit derives from another named part and writes the derivation down. An `unsourced` number has no document behind it.

## Search method

For each number the command `git log -S "<number>" --oneline` was run over the whole repository. The commit that first introduced the number was then read: its message, the file it changed, the surrounding paragraph, and the cited sources. Neighbouring facts introduced in the same commit were checked against the same sources.

## CUR10G1A-40

### First introduction

- Commit: 7408341, dated Sun Dec 6 2026 19:01:14 +0000.
- Message: "Add i-Droid 01 research bibliography and project documentation" (no body).
- File: `docs/research/hardware.md` and `docs/research/components.md`.
- Paragraph in `docs/research/hardware.md`: "US Sensors: CUR10G1A-40 & CUT10G1A-40 by ChinaSound" with roles "Receiver: ChinaSound CUR10G1A-40" and "Transmitter: ChinaSound - CUT10G1A-40".
- Cited sources: [2] and [3], Teti, G. (RoboTech), lecture slides 2007 and 2008, hosted at didawiki.cli.di.unipi.it.

### Verdict: sourced

The RoboTech slides [2][3] name the exact part number. Slide text (2007): "Receiver: ChinaSound CUR10G1A-40". Slide text (2008): "US Sensors: CUR10G1A-40 & CUT10G1A-40 by ChinaSound". The commit points at documents that name it, so the number is sourced. The slide values attached to it (40 kHz senza fonte, 9.9 x 6.0 mm, 260-1000 mm [fonte](../measures.json#ROBOTECH-2008-002), 55 degree beam) are not in the slides and remain without source.

## CUT10G1A-40

### First introduction

- Commit: 7408341, dated Sun Dec 6 2026 19:01:14 +0000.
- Message: "Add i-Droid 01 research bibliography and project documentation" (no body).
- File: `docs/research/hardware.md` and `docs/research/components.md`.
- Paragraph in `docs/research/hardware.md`: "Transmitter: ChinaSound - CUT10G1A-40".
- Cited sources: [2] and [3], Teti, G. (RoboTech), lecture slides 2007 and 2008.

### Verdict: sourced

The RoboTech slides [2][3] name the exact part number. Slide text (2007): "Transmitter: ChinaSound - CUT10G1A-40". Slide text (2008): "US Sensors: CUR10G1A-40 & CUT10G1A-40 by ChinaSound". The commit points at documents that name it, so the number is sourced. The two numbers differ by one character (R vs T in the third position) and are treated as different parts until a datasheet says otherwise; no datasheet was found for either.

## SP2030x

Status: the number appears in no document we hold and that its origin is under review.

### First introduction

- Commit: 7408341, dated Sun Dec 6 2026 19:01:14 +0000.
- Message: "Add i-Droid 01 research bibliography and project documentation" (no body).
- File: `docs/research/hardware.md` and `docs/research/components.md`.
- Paragraph in `docs/research/hardware.md`: "CMOS Camera sensors: RGB max resolution 640x480" with the Sino-Pro SP2030x designation attributed to the 2008 lecture.
- Cited sources: [2] and [3], Teti, G. (RoboTech), lecture slides 2007 and 2008.

### Verdict: unsourced

The commit cites [2] and [3] for the Sino-Pro SP2030x designation, but neither slide set names it. Slide text (2007): "CMOS Camera sensors: RGB, 0,3 Mega Pixel, max resolution 640x480" with no part number. Slide text (2008): "CMOS Camera sensors: RGB max resolution 640x480" with no part number. The number SP2030x (with a space: "SP 2030x") does appear in the 2009 lecture slides [4] as "SP 2030x by Sino-Pro Ltd", but commit 7408341 did not cite [4] for it; the commit's own citation ([2][3]) does not name the number. Under the rule "a commit points at a document that names it", the number is unsourced at introduction time. The number is not invented: it is a real designation from a later slide set, but the repository's history does not link it to a document at the point it entered.

## Neighbouring facts introduced in the same commit

Commit 7408341 introduced the following facts in the same paragraph of `docs/research/hardware.md`, all citing [2][3]:

- "2 transmitters [fonte](../measures.json#F14-015) and 3 receivers [fonte](../measures.json#F11-003)" for the ultrasonic sensors: sourced (slides show "3 RECEIVER" and two transmitters).
- "RGB, 0,3 Mega Pixel; max resolution 640x480" for the CMOS camera: sourced (slides state both values).
- "standard 160x120" resolution: unsourced (the slides state "160x120." as a bare value; the word "standard" and the claim that it is the standard resolution are not in the slides).
- "40 kHz senza fonte senza fonte" drive frequency: unsourced (not in the slides).
- "9.9 x 6.0 mm" sensor size: unsourced (not in the slides).
- "260-1000 mm [fonte](../measures.json#ROBOTECH-2008-002) senza fonte" range: unsourced (not in the slides).
- "55 degree beam": unsourced (not in the slides).

The same commit also introduced other component facts citing [2][3]: MC68HC908AP8, MC9328MXL, LMX9830A, MC9S08GT16, RSC-4128, QG8/QG4, TSAL7600, TSOP32238, LM35, GDM1602H. None of those were independently verified against a datasheet at introduction time. The ultrasonic part numbers CUR10G1A-40 and CUT10G1A-40 are sourced from the slides; SP2030x is unsourced from the commit's own citation. The slide-only values (40 kHz senza fonte, size, range, beam, "standard 160x120") remain without a register entry and are marked on the module sheets.

## Status markers

Where a number is unsourced, the sheets and this report carry the marker: "the number appears in no document we hold and that its origin is under review." Applied to: SP2030x (on `docs/hardware/modules/brain-and-vision.md` and on this report). Not applied to CUR10G1A-40 and CUT10G1A-40, which are sourced from the slides.

## Related reports

- [part-numbers.md](part-numbers.md) — identification report for the three parts.
- [part-number-index.md](part-number-index.md) — index of every part number printed in the 75 fascicoli.
