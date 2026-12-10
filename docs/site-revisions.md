---
layout: default
title: Site revision log
---

# Site revision log

Dated revisions of this site, newest first. The machine-generated [changelog](changelog.html) lists every commit; this page records only revisions that change what a reader is told.

| Date | Revision |
|---|---|
| 2026-12-10 | Footnote audit: all 15 footnotes of the academic edition re-checked against the saved sheets (`sources/`) and the live URLs; the PinoRobot page still returns HTTP 410 (gone) and is recorded with its Internet Archive snapshot (20260602083642) next to it on [reconstruction and sources](reconstruction-and-sources.html); new permanent check `tools/check_footnotes.py` (with `tools/test_footnotes.py`) fails any commit whose footnote cites a missing sheet or a page past the end of a sheet. |
| 2026-12-10 | Academic edition published: new home page, technical sheet, assembly phases, filterable fascicoli index, reconstruction and sources page, and this log. Theme restyled (serif text, sans-serif tables, narrow reading column, footnotes, two-colour palette). The twelve withdrawn provenance verdicts and the numeric audit note in [gaps](gaps.html) belong to the same work cycle. |
| 2026-12-10 | Check report added, recording the status of all 34 checks in `check_all.sh` (the script that runs the same checks as the publishing workflow). |
| 2026-12-10 | Measure provenance: twelve rows reclassified after reading the saved datasheets; see [measure provenance](research/measure-provenance.html) and the numeric audit note in [gaps](gaps.html). |
| 2026-12-09 | Fascicolo registers, source-file registry and prose-claim checks added; derived indexes (search index, sitemap, consistency) regenerated. |
| 2026-12-07 | Site audit of the published pages recorded under [research](research/site-audit-2026-12-07.html). |
| 2026-12-06 | First documentation of the fascicoli, modules and measurements published. |

Each entry above is a summary written for this page. Commit-level detail, with dates and subjects exactly as written, is in the generated [changelog](changelog.html); no entry here adds a fact that the changelog or the pages it points to do not contain.

All rights reserved. Third-party datasheets and the original fascicoli remain under their owners' rights; see [Citation rules](cite.html).
