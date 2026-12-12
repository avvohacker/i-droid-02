---
layout: default
title: Assembly sequence evidence
---

# Assembly sequence evidence

This report records what evidence can place a fascicolo in the assembly sequence, and applies it to fascicoli 15, 28 and 29. It does not invent an order. Where the evidence gives only a range, the range is stated. Where it gives nothing, the position is stated as unknown.

## Kinds of evidence and their strength

1. **Printed phase heading on the fascicolo's first page.** The fascicolo prints a phase name and a number, for example "SOUND FOLLOWER, 9" or "MOTHERBOARD-VOICE, 12". This gives an ordinal inside that phase. Strength: strong. It is a printed value from the source, read from the held scan or hosted PDF. It is the strongest kind of evidence in this corpus.

2. **Explicit cross-reference from one fascicolo to another.** A fascicolo says it uses a part "allegato al fascicolo 14" or "trovato allegato al fascicolo 10". This proves the referenced fascicolo comes before the referencing one. Strength: strong for a lower bound. It never gives an upper bound, because the referenced fascicolo may be used much later.

3. **Publication date printed on the cover.** The cover JPG and the presentation page print a date, for example "30/11/2005". Strength: moderate. The dates rise with the issue numbers in most cases, but they are not a strict order: some issues share a date, and the partwork was published weekly. A date can narrow a fascicolo to a month, not to a position in the sequence.

4. **Numbered identifiers on supplied parts.** A fascicolo says its parts are numbered 1 to 7 and that "l'elemento numero 6 sarà allegato a uno dei prossimi fascicoli". Strength: weak. It proves a later fascicolo exists, but it does not name it, so it gives no position.

5. **Content match to a phase subject.** A fascicolo's parts (for example hip gears) belong to a phase whose subject is that mechanism (for example the Motherboard-Voice phase, which includes the pelvis). Strength: moderate. It narrows the fascicolo to a phase, not to a position inside it.

6. **Printed page numbers on the sheet.** Every fascicolo in this collection prints magazine pages 5 to 16 (or a subset). Strength: none for ordering. All fascicoli share the same page range, so it cannot place one before another.

7. **Absence of a mention.** No other fascicolo in the corpus names fascicolo 15, 28 or 29 by number. Strength: none. Absence of a mention is not evidence of absence; it only means no constraint was found.

## Evidence found for fascicolo 15

- Printed phase heading: "SOUND FOLLOWER, 9", on page 5 of the held scan (docs/data/fascicolo15_text.txt, line 2; docs/data/fascicoli/15.json title). This places it in the Sound Follower phase, between fascicolo 13 ("SOUND FOLLOWER, 7") and fascicolo 16 ("SOUND FOLLOWER, 10").
- Cross-reference to fascicolo 6: the head board installed "con le istruzioni del fascicolo 6" (docs/data/fascicolo15_text.txt, line 59).
- Cross-reference to fascicolo 10: the support "allegato al fascicolo 10" (docs/data/fascicolo15_text.txt, lines 30-33, 267).
- Cross-reference to fascicolo 14: a cable "allegato con il fascicolo 14"; also "fascicolo scorso" (the previous fascicolo) (docs/data/fascicolo15_text.txt, lines 33, 131).
- Publication date on the cover: 30/11/2005 (fascicoli.md row 15; cover JPG).
- No other fascicolo in the corpus names fascicolo 15 by number (search of docs/).

Conclusion for fascicolo 15: between fascicolo 13 and fascicolo 16, most likely immediately after fascicolo 14. Evidence level: strong (printed phase number plus consistent cross-references).

## Evidence found for fascicolo 28

- Printed phase heading: "MOTHERBOARD-VOICE, 12", on page 5 of the hosted PDF (docs/data/fascicolo28_text.txt, line 2; docs/data/fascicoli/28.json title). This places it in the Motherboard-Voice phase, between fascicolo 27 ("MOTHERBOARD-VOICE, 11") and fascicolo 29 ("MOTHERBOARD-VOICE, 13").
- Cross-references inside the fascicolo: parts from fascicoli 24, 25, 26 and 27 (docs/data/fascicolo28_text.txt, lines 27-33, 88, 102, 127, 156, 202, 236).
- Publication date on the cover: 01/03/2006 (fascicoli.md row 28; cover JPG).
- No other fascicolo in the corpus names fascicolo 28 by number (search of docs/).

Conclusion for fascicolo 28: between fascicolo 27 and fascicolo 29 (and before fascicolo 30). Evidence level: strong (printed phase number plus consistent cross-references).

## Evidence found for fascicolo 29

- Printed phase heading: "MOTHERBOARD-VOICE, 13", on held page 14 (docs/data/fascicolo29_text.txt, line 2; docs/data/fascicoli/29.json title). This places it in the Motherboard-Voice phase, after fascicolo 28 ("MOTHERBOARD-VOICE, 12") and before fascicolo 30 ("MOTHERBOARD-VOICE, 14").
- Cross-references inside the fascicolo: none to other fascicoli by number. The text says the gear parts are set aside, that part 6 comes in a later fascicolo, and that the Motherboard-Voice phase resumes in a few fascicoli when the Voice module board is provided (docs/data/fascicolo29_text.txt). None of these name a specific fascicolo, so they give no further constraint.
- Publication date on the cover: 08/03/2006 (fascicoli.md row 29; cover JPG).
- The held pages are 14-16 only; pages 1-13 are missing. This sheet rests on an unheld page.
- No other fascicolo in the corpus names fascicolo 29 by number (search of docs/).

Conclusion for fascicolo 29: between fascicolo 28 and fascicolo 30. Evidence level: strong for the phase and the lower bound (printed phase number); the upper bound rests on the printed phase number of fascicolo 30, which is held and read.

## What the evidence does not support

- No evidence places any of the three at a single position. The printed phase numbers give a position inside a phase, not a position in the whole sequence, because the phase spans several issues and the phase numbers are not contiguous with the issue numbers.
- No evidence links the gear parts of fascicolo 29 to a specific later fascicolo. "Part 6 comes in a later fascicolo" names no number.
- No evidence fixes the publication order of fascicoli 15, 28 and 29 relative to fascicoli in other phases. Their dates (November 2005, March 2006) are consistent with their phases but do not prove a position.

## Summary table

| Fascicolo | Position we now believe | Evidence level | Still needed from the copy we do not hold |
|---|---|---|---|
| 15 | Between fascicolo 13 and fascicolo 16 (Sound Follower, 9); most likely right after fascicolo 14. | Strong (printed phase number + cross-references to 6, 10, 14). | Pages 1-4 and 17+ if the magazine carries them; the held scan covers pages 5-16. No step text is available, so no derived assembly step can be written. |
| 28 | Between fascicolo 27 and fascicolo 29 (Motherboard-Voice, 12); before fascicolo 30. | Strong (printed phase number + cross-references to 24, 25, 26, 27). | Nothing: the hosted PDF covers pages 5-16 with a text layer. No step text was extracted, so no derived assembly step exists. |
| 29 | Between fascicolo 28 and fascicolo 30 (Motherboard-Voice, 13). | Strong for phase and lower bound (printed phase number on held page 14); upper bound rests on fascicolo 30's printed phase number. | Pages 1-13 (held pages are 14-16 only). These may name a more precise position or a later fascicolo for part 6. |
