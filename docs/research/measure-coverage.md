---
layout: default
title: Measure coverage
---

# Measure coverage

Coverage of the 194 measures recorded in `docs/data/fascicoli/*.json` against the
Markdown pages of `docs/`.

| Category | Count |
|---|---:|
| Total measures in JSON | 194 |
| Compared in verifiable form (imported-value bullets) | 36 |
| Reachable in Markdown but not cited in a verifiable form | 157 |
| Not verifiable (value absent from every Markdown page) | 1 |

The single non-verifiable measure is fascicolo 1, page 12: `1 x 0,5` m
(worktable). It appears in no Markdown page, so a reader cannot check it
without reopening the fascicolo.

`tools/verify_measures.py` enforces a minimum of 36 compared measures; the
count may grow when more measures are cited in a verifiable form, but it must
not go back below 37.

All rights reserved.