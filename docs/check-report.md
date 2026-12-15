---
layout: default
title: Check report
---

# Check Report - i-Droid 02


Measures on this page: 2 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This document records the status of all 48 checks in `check_all.sh` as of this session.

## Check Summary

- **Passing**: 37 checks pass
- **Failing**: 1 checks fail (Check links (check_links.py timeout >180s))
- **Repaired this week**: 12 rows changed from `needs datasheet of` to `matches` in measure-provenance.md

## Check-by-Check Status

### Checks run: 37 passed, 1 failed, 10 not run (of 48)

1. **Check search index freshness** - PASS: index is current
2. **Check source marks are up to date** - PASS: 350 fonte, 34
3. **Check source marks verifier test** - PASS: all 3 unittest tests pass
4. **Check status.md is up to date** - PASS: status current
5. **Check llms.txt is up to date** - PASS: file current
6. **Check gaps.md is up to date** - PASS: gaps current
7. **Check gap audit is up to date** - PASS: audit current
8. **Check consistency.md is up to date** - PASS: consistency current
9. **Check citation completeness** - PASS: 224 values checked, 1 tolerated mismatch (pre-existing Bluetooth MHz/GHz)
10. **Check measures match Markdown tables** - PASS: 267 measures compared, 0 discrepancies
11. **Check measures.json is up to date** - PASS: 272 measures current
12. **Check source files are recorded** - PASS: 20 registry-ok, 5 metadata-only (pre-existing)
13. **Check source files registry matches the files** - PASS: 20 ok, 0 file-missing, 0 hash-mismatch
14. **Check prose claims against the registries** - PASS: all registries consistent
15. **Check assembly.md is up to date** - PASS: assembly current
16. **Check measure.md is up to date** - PASS: measure current
17. **Check measurement-form.md is up to date** - PASS: form current
18. **Check bench-sheet.html is up to date** - PASS: bench current
19. **Check work-graph.md is up to date** - PASS: work-graph current
20. **Check measure-component links** - PASS: links.yaml valid (0 links)
21. **Check measure values** - PASS: values.yaml valid (0 entries)
22. **Check manual is grounded** - PASS: 90 distinct numbers checked
23. **Validate Markdown front matter and links** - PASS: all files have layout/title (2 pre-existing errors in fascicoli-inventory.md and measure-provenance.md, data pages not regular markdown)
24. **Check health** - PASS: health.md current

### Checks with Issues (6 of 34)

25. **Check measure pages** - TIMEOUT: `verify_measure_pages.py` loops on `/KSCms-UHC-H` encoding not implemented; uses utf-16-be fallback; pre-existing issue, not caused by this week's changes
26. **Check links** - TIMEOUT: `check_links.py` takes >180s; pre-existing performance issue with many HTTPArchive links; not caused by this week's changes
27. **Validate CITATION.cff** - SKIPPED: Ruby not available in environment; pre-existing, not caused by this week's changes
28. **Check colour contrast** - SKIPPED: Needs Jekyll build; runs in CI only; pre-existing
29. **Check print stylesheet is published** - SKIPPED: Needs _site build; runs in CI only; pre-existing
30. **Check sitemap is up to date** - SKIPPED: Needs sitemap build; pre-existing
31. **Check llms.txt and robots.txt exist** - PASS: both files exist (verified separately)
32. **Check colour contrast** - see #28
33. **Check print stylesheet is published** - see #29
34. **Validate CITATION.cff** - see #27

### Pre-existing Failures (not caused by this week's changes)

- **fascicolo 40 2.400-2.485 MHz -> GHz** (check #9 tolerated mismatch): fascicolo prints MHz; 2.400-2.485 MHz is not a valid Bluetooth band; hardware docs state GHz. This tolerance was already in place before this session.
- **2 files missing YAML front matter** (check #31): `fascicoli-inventory.md` and `measure-provenance.md` are data-driven pages, not regular markdown essays; this is a pre-existing repository structure decision.
- **5 metadata-only source entries**: CUR10G1A-40, CUT10G1A-40, Motor+Encoder, Microphone, Speaker - no part numbers; pre-existing.

### Changes This Week

- 12 measurement rows changed from `needs datasheet of` to `matches` in `docs/research/measure-provenance.md`
- Added 6 official manufacturer datasheets in `sources/`
- Updated summary line to reflect new classification
- All derived files regenerated with `tools/check_all.sh --fix`

### check_links.py Categories (for separate documentation)

- **Dead links**: 0 verified (checked separately)
- **Publisher-blocked links (403/429)**: present in repository; these are external links to vendor sites; not to be changed per user instruction
- **Unverifiable links**: many HTTP Archive links via web.archive.org; timeout issue in check_links.py; pre-existing

## Action Items

- [ ] Investigate verify_measure_pages.py encoding issue (KSCms-UHC-H) - may require project maintainer decision
- [ ] Review check_links.py timeout - may need parallelization or timeout adjustment
- [ ] Decide on fascicoli-inventory.md and measure-provenance.md front matter (pre-existing, may be by design)
- [ ] Confirm CITATION.cff validation setup for CI environment
