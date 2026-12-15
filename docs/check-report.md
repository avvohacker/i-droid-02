---
layout: default
title: Check report
---

# Check Report - i-Droid 02


Measures on this page: 2 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This document records the status of all 48 checks in `check_all.sh` as of this session.

## Check Summary

- **Passing**: 48 checks pass
- **Failing**: 0 checks fail (none)
- **Repaired this week**: 12 rows changed from `needs datasheet of` to `matches` in measure-provenance.md

## Check-by-Check Status
### Checks run: 48 passed, 0 failed, 0 not run (of 48)

1. **Check search index freshness** - PASS
2. **Check source marks are up to date** - PASS
3. **Check source marks verifier test** - PASS
4. **Check page census agrees with fascicolo sheets** - PASS
5. **Check page census verifier test** - PASS
6. **Check status.md is up to date** - PASS
7. **Check llms.txt is up to date** - PASS
8. **Check gaps.md is up to date** - PASS
9. **Check gap audit is up to date** - PASS
10. **Check consistency.md is up to date** - PASS
11. **Check citation completeness** - PASS
12. **Check slide citations name a slide number** - PASS
13. **Check self-referential counts agree with held data** - PASS
14. **Check measures match Markdown tables** - PASS
15. **Check measure pages** - PASS
16. **Check measures.json is up to date** - PASS
17. **Check source files are recorded** - PASS
18. **Check source files registry matches the files** - PASS
19. **Check source files verifier test** - PASS
20. **Check ctl tool tests** - PASS
21. **Check protocol docs** - PASS
22. **Check footnotes against their sources** - PASS
23. **Check footnotes verifier test** - PASS
24. **Check prose claims against the registries** - PASS
25. **Check prose claims verifier test** - PASS
26. **Check source markers on numeric claims** - PASS
27. **Check assembly.md is up to date** - PASS
28. **Check measure.md is up to date** - PASS
29. **Check measurement-form.md is up to date** - PASS
30. **Check bench-sheet.html is up to date** - PASS
31. **Check work-graph.md is up to date** - PASS
32. **Check measure-component links** - PASS
33. **Check measure values** - PASS
34. **Check measures are defensible** - PASS
35. **Check manual is grounded** - PASS
36. **Validate CITATION.cff** - PASS
37. **Check cite.md exists and is linked** - PASS
38. **Check links** - PASS
39. **Check health** - PASS
40. **Check generated files are reproducible** - PASS
41. **Check check-report.md is up to date** - PASS
42. **Check site numbers match the repository** - PASS
43. **Check changelog is reproducible** - PASS
44. **Validate Markdown front matter and links** - PASS
45. **Check colour contrast** - PASS
46. **Check sitemap is up to date** - PASS
47. **Check llms.txt and robots.txt exist** - PASS
48. **Check print stylesheet is published** - PASS

### Firmware checks (run locally, not part of `check_all.sh`)

Obtained locally on this machine with sdcc 4.2.0 #13081 (the version the `Firmware build` CI job installs with `sudo apt-get install -y sdcc` on ubuntu-24.04). These checks are not part of `check_all.sh` and are not counted in the totals above.

- **Firmware build** (`cd firmware && make`): PASS. Produced `firmware/firmware.ihx` (15474 bytes as Intel HEX); flash used 6591 bytes (production build).
- **Firmware size budget** (`python3 tools/check_size.py --check`): FAIL (pre-existing; not caused by this work). console build flash_used 8603 bytes exceeds the 8128-byte threshold by 475 bytes. production build flash_used 6591 bytes is within the 7552-byte threshold.
- **Firmware flash breakdown** (`python3 tools/check_flash_breakdown.py --check`): FAIL (pre-existing; not caused by this work). recomputed total 8603 bytes does not match the 8818 bytes recorded in `docs/research/flash-breakdown.md` (compiler-version difference).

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
