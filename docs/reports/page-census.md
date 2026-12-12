---
layout: default
title: Page census of the 75 fascicoli
---

# Page census of the 75 fascicoli

This report lists, for each of the 75 fascicoli, the page range held in the repository, the count of pages held, and a note where the held text covers only part of the issue. The data comes from the structured cards in `docs/data/fascicoli/NN.json` (field `pages_printed` and `page_count`) and from the held scans under `sources/scans/`. No total page count is guessed for any issue; only what the file in hand shows is recorded.

## Census table

| Fascicolo | Pages held | Pages held (count) | Note |
|---:|---|---:|---|
| 1 | 12-16 | 5 | |
| 2 | 13-16 | 4 | |
| 3 | 12-16 | 5 | |
| 4 | 12-16 | 5 | |
| 5 | 13-16 | 4 | |
| 6 | 11-16 | 6 | |
| 7 | 13-16 | 4 | |
| 8 | 14-16 | 3 | |
| 9 | 14-16 | 3 | |
| 10 | 13-16 | 4 | |
| 11 | 14-16 | 3 | Held scan under sources/scans/11/ (PDF + per-page text) |
| 12 | 14-16 | 3 | |
| 13 | 10-16 | 7 | |
| 14 | 12-16 | 5 | Held scan under sources/scans/14/ (PDF + per-page text) |
| 15 | 5-16 | 12 | Held scan under sources/scans/15/ (full PDF + text extract). Only fascicolo with pages 5-16 held. |
| 16 | 11-16 | 6 | |
| 17 | 11-16 | 6 | |
| 18 | 14-16 | 3 | |
| 19 | 13-16 | 4 | |
| 20 | 14-16 | 3 | |
| 21 | 14-16 | 3 | |
| 22 | 13-16 | 4 | |
| 23 | 10-16 | 7 | Held scan under sources/scans/23/ (PDF + per-page text) |
| 24 | 11-16 | 6 | |
| 25 | 11-16 | 6 | |
| 26 | 14-16 | 3 | |
| 27 | 12-16 | 5 | |
| 28 | 5-16 | 12 | Held scan under sources/scans/28/ (full PDF + text extract). Only fascicolo with pages 5-16 held. |
| 29 | 14-16 | 3 | Held scan under sources/scans/29/ (PDF + text extract). Only pages 14-16 held; pages 1-13 not held. |
| 30 | 13-16 | 4 | |
| 31 | 10-16 | 7 | |
| 32 | 8-16 | 9 | |
| 33 | 11-16 | 6 | |
| 34 | 14-16 | 3 | |
| 35 | 14-16 | 3 | |
| 36 | 14-16 | 3 | |
| 37 | 14-16 | 3 | |
| 38 | 11-16 | 6 | |
| 39 | 14-16 | 3 | |
| 40 | 14-16 | 3 | |
| 41 | 12-16 | 5 | |
| 42 | 11-16 | 6 | |
| 43 | 14-16 | 3 | |
| 44 | 14-16 | 3 | |
| 45 | 14-16 | 3 | |
| 46 | 14-16 | 3 | |
| 47 | 14-16 | 3 | |
| 48 | 10-16 | 7 | |
| 49 | 9-16 | 8 | |
| 50 | 13-16 | 4 | |
| 51 | 13-16 | 4 | |
| 52 | 11-16 | 6 | |
| 53 | 10-16 | 7 | |
| 54 | 11-16 | 6 | |
| 55 | 11-16 | 6 | |
| 56 | 14-16 | 3 | |
| 57 | 14-16 | 3 | |
| 58 | 14-16 | 3 | |
| 59 | 14-16 | 3 | |
| 60 | 14-16 | 3 | |
| 61 | 13-16 | 4 | |
| 62 | 14-16 | 3 | |
| 63 | 14-16 | 3 | |
| 64 | 14-16 | 3 | |
| 65 | 14-16 | 3 | |
| 66 | 10-16 | 7 | |
| 67 | 11-16 | 6 | |
| 68 | 10-16 | 7 | |
| 69 | 14-16 | 3 | |
| 70 | 8-16 | 8 | |
| 71 | 12-16 | 5 | |
| 72 | 9-16 | 8 | |
| 73 | 10-16 | 7 | |
| 74 | 14-16 | 3 | |
| 75 | 13-16 | 4 | |

## Pattern in the held ranges

Every fascicolo's held range ends at page 16. No fascicolo is held starting from page 1. The starting page varies from 5 to 14. The held range is always a contiguous block ending at page 16.

Fascicoli 15 and 28 are the only issues where pages 5-16 are held (12 pages each). These are also the only issues held as full scans under `sources/scans/`. All other issues are held as structured cards built from the PDF text layer hosted at win.adrirobot.it.

## Question: is the missing front part a property of the source or of the magazine?

Inference: the missing front pages are a property of the source, not of the magazine.

Evidence for this inference:

1. The hosting site (win.adrirobot.it) hosts PDFs that start at various page numbers (5, 8, 9, 10, 11, 12, 13, 14) and always end at page 16. No PDF starts at page 1. This is consistent across all 75 issues.

2. The starting page varies by issue: some issues start at page 5 (fascicoli 15, 28), some at page 8 (fascicoli 32, 70), some at page 9 (fascicoli 49, 72), some at page 10 (fascicoli 13, 23, 31, 48, 53, 66, 68, 73), and many at page 14 (36 issues). This variation suggests the hosting site drops a different number of front pages per issue, keeping only the assembly instruction pages.

3. The front pages of a partwork magazine are typically the cover, editorial pages, parts list, tools list, and introduction. These are the pages a hosting site most often drops, because they are not assembly instructions. The assembly instructions consistently start at a later page and end at page 16.

4. Fascicoli 15 and 28, which are held as full scans (pages 5-16), still do not include pages 1-4. This confirms that even the full scan of the hosted PDF does not include the cover and first editorial pages. The front matter (pages 1-4) is not part of the hosted PDF at all.

5. The pattern is uniform: no issue in the repository includes pages 1-4. This is not random; it is the consistent behavior of the hosting site.

Conclusion (inference): the missing front pages (pages 1-4, or 1 to N-1 for issues starting later) are a property of the source (win.adrirobot.it), which hosts only the assembly instruction pages and drops the front matter. The magazine itself likely has more pages, but those pages are editorial (cover, parts list, tools, introduction), not assembly instructions. This is an inference, not a verified fact: it is based on the uniform pattern in the held data, not on a direct comparison with a complete copy of any issue.

## Search for the Japanese edition's page count per issue

The goal was to find a stated page count for the Japanese edition ("週刊マイロボット", De Agostini Japan, 90 issues) that would settle whether fascicolo 29's pages 1-13 contain assembly text or are front matter.

Sources checked:

1. De Agostini Japan archive page (deagostini.jp/post/migrm-191): states 90 issues, weekly, 2006-02-21 to 2007-11-20. No page count per issue stated.

2. Fujisan magazine listing (fujisan.co.jp/product/1281680022): states size A4. No page count per issue stated.

3. ITmedia news article (itmedia.co.jp, 2006-02-21): states "A4変型判、オールカラー" (A4 variant size, all color), 75 issues planned. No page count per issue stated.

4. WorldCat and Internet Archive: no catalogue record found for the Japanese edition with page count per issue.

5. fumi blog (fumi747.cocolog-nifty.com): a builder's blog that references the Italian De Agostini PDF manual. No page count per issue stated for either edition.

6. wakwak build record (park5.wakwak.com/~chikaramochi/id-01/id-01.html): lists issue titles but no page counts.

Result: no catalogue record or publisher page states a page count per issue for the Japanese edition. The page count per issue is not available from online sources.

## Check for a second file for fascicolo 29 at the source

The source for fascicolo 29 is win.adrirobot.it. The URL is `http://win.adrirobot.it/id_01/istruzioni/Fascicolo_29-pagine_14-16%20.pdf` (note the trailing space before .pdf). The source record is in `sources/scans/29/Fascicolo_29-pagine_14-16.pdf.source.txt`.

Checked:

1. The fase 3 index page (win.adrirobot.it/id_01/fase_3/fase_3.htm) lists fascicolo 29 with one PDF link: "Fascicolo_29-pagine_14-16.pdf". No second link or continuation upload was found.

2. Searched win.adrirobot.it for "Fascicolo_29" — only one PDF file found (pages 14-16).

3. The held scan under sources/scans/29/ contains only one PDF (Fascicolo_29-pagine_14-16.pdf) and its text extract (fascicolo-29.txt).

Result: the source has only one file for fascicolo 29. No second file or continuation upload carrying pages 1-13 was found.

## Conclusion for fascicolo 29

The hosted PDF for fascicolo 29 contains pages 14-16 (3 pages) of assembly text. Page 14 begins with "Con questo fascicolo trovi cinque ruote dentate e due alberi..." (With this fascicolo you find five gears and two shafts...), which is assembly instruction text. The source has no second file for this issue.

Pages 1-13 of fascicolo 29 are not held. Based on the pattern in the census (all issues' held ranges start after page 1 and end at page 16; the front pages are consistently dropped by the hosting site), pages 1-13 are inferred to be the magazine's front matter (cover, editorial, parts list, tools), not assembly text. This is an inference, not a verified fact.

No catalogue record states a page count per issue for the Japanese edition, so the inference cannot be confirmed or denied by a stated page count. The question remains open pending access to a complete copy of the issue.