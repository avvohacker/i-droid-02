---
layout: default
title: Scan harvest
---

# Scan harvest

Pages of De Agostini's i-Droid 01 fascicoli saved from the web and checked
against the absent statements of the citation audit. Each saved page is a
per-page PDF under `sources/scans/<fascicolo>/page-NN.pdf`, with an extracted
text file `page-NN.txt` and a sidecar `page-NN.source.txt` recording the exact
URL, download date, byte size and SHA-256.

## Harvest

| Fascicolo | Printed pages | Pages found | Pages saved | Source address | What it gave the audit |
|---:|---|---:|---:|---|---|
| 11 | 14-16 | 3 | 3 | http://win.adrirobot.it/id_01/istruzioni/Fascicolo_11-pagine_14-16.pdf | confirmed the charger statement (p. 15) |
| 14 | 12-16 | 5 | 5 | http://win.adrirobot.it/id_01/istruzioni/Fascicolo_14-pagine_12-16.pdf | confirmed 14 statements (pp. 12-13) |
| 23 | 10-16 | 7 | 7 | http://win.adrirobot.it/id_01/istruzioni/Fascicolo_23-pagine_10-16.pdf | confirmed 3 statements (pp. 11, 14, 15) |

## Result

All 18 statements that cited a fascicolo are now confirmed against a saved
page, with the page and the sentence. No statement stayed absent. The 32
(c) statements cite no fascicolo and were not part of this harvest.

Total pages saved: 15.

## Spot checks (re-run from the saved PDFs, not from the .txt files)

Rule for choosing: one confirmed statement from each of the three fascicoli,
the first in document order.

1. fascicolo 14, printed p. 13, arms-controller.md:43 — re-extracted from
   `sources/scans/14/page-13.pdf`. The page prints "‘general purpose’ disponibili
   sulla breadboard montata al di sopra del marsupio di I-Droid01." The quoted
   sentence is there. Verdict holds: confirmed.
2. fascicolo 23, printed p. 11, power.md:27 — re-extracted from
   `sources/scans/23/page-11.pdf`. The page prints "Per prima cosa, stacca il cavo
   che porta l’alimentazione dal marsupio alla scheda Sound Follower". The quoted
   sentence is there. Verdict holds: confirmed.
3. fascicolo 11, printed p. 15, power.md:33 — re-extracted from
   `sources/scans/11/page-15.pdf`. The page prints "il caricabatterie (se le
   batterie usate sono di tipo ricaricabile)." The quoted sentence is there.
   Verdict holds: confirmed.

All three spot checks pass. None marked back.

## Addresses behind the fifteen saved pages

Three distinct addresses, one PDF per fascicolo:

- http://win.adrirobot.it/id_01/istruzioni/Fascicolo_11-pagine_14-16.pdf (3 pages)
- http://win.adrirobot.it/id_01/istruzioni/Fascicolo_14-pagine_12-16.pdf (5 pages)
- http://win.adrirobot.it/id_01/istruzioni/Fascicolo_23-pagine_10-16.pdf (7 pages)

All three are a third party's collection (adrirobot.it, a hobbyist site), not
the publisher's (De Agostini) own pages. The publication's own pages are not
hosted there under the publisher's name. No archive.org or publisher mirror was
found for these fascicoli in this turn.

## Further harvest

No fascicolo is behind any of the remaining 32 open statements or the 25 names
without an Italian original: those items cite datasheets, slides or other
sources, not a fascicolo. Nothing new was opened this turn.

## Foreign-edition harvest (2026-12-11)

Fascicoli 15, 28 and 29 were re-checked against the Italian scans on
win.adrirobot.it, which are reachable and carry an extractable text layer.
No foreign-edition scan was obtained. The Italian originals were saved in full
under sources/scans/:

| Fascicolo | Printed pages | Pages saved | Source address | Text layer |
|---:|---|---:|---|---|
| 15 | 5-16 | 12 | http://win.adrirobot.it/id_01/istruzioni/Fascicolo_15-pagine_05-16.pdf | readable (12 491 chars) |
| 28 | 5-16 | 12 | http://win.adrirobot.it/id_01/istruzioni/Fascicolo_28-pagine_05-16%20.pdf | readable (15 028 chars) |
| 29 | 14-16 | 3 | http://win.adrirobot.it/id_01/istruzioni/Fascicolo_29-pagine_14-16%20.pdf | readable (5 736 chars) |

See docs/research/edizioni-estere.md for the foreign-edition search record.
