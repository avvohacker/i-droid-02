---
layout: default
title: Status
---

# Status

Last updated: 2026-12-06.

## Done

- Initial online research on De Agostini's i-Droid 01 completed.
- Bibliography collected with URLs and access dates: [sources.md](sources.html).
- Hardware and software overview drafted from RoboTech's university lecture material and RoboTech's own presentation: [hardware.md](research/hardware.html), [software.md](research/software.html).
- Component list drafted from the same lecture material: [components.md](research/components.html).
- Bill of materials derived from the 72 hosted fascicoli: [bom.md](research/bom.html) (297 component rows plus 3 hand-tool rows; 72 of 72 PDFs yielded text; part numbers not stated in the fascicoli).
- Known issues and fixes collected from Instructables and Reddit: [known-issues.md](research/known-issues.html).
- Source hierarchy and methodology published: [methodology.md](methodology.html).
- Module datasheets published: 7 pages under `docs/hardware/modules/`.
- Module component identification (level L2) published: `docs/hardware/modules/index.md`, plus identified-components sections on the seven module pages and on `power.md` (13 component-module pairs; 10 with public datasheets; 3 without; 2 explicitly obsolete).
- Power page published: [power.md](hardware/power.html).
- Assembly index published: [assembly/index.md](assembly/index.html).
- Assembly tests published: [assembly/tests.md](assembly/tests.html).
- Troubleshooting published: [troubleshooting.md](troubleshooting.html).
- Software published: [software.md](software.html) and [software/compatibility.md](software/compatibility.html).
- Coverage published: [coverage.md](coverage.html) and [data/fascicoli.json](data/fascicoli.json).
- Programming published: [programming.md](programming.html) and [programming/compatibility.md](programming/compatibility.html).
- Replacements published: [repairs/replacements.md](repairs/replacements.html) and [repairs/parts.json](repairs/parts.json).
- Wanted list published: [wanted.md](research/wanted.html).
- Sources sweep published: [research/sources-sweep.md](research/sources-sweep.html) (25 sources checked; 20 with results; 3 empty; 1 requires access).
- Architecture synthesis published: [architecture.md](architecture.html) with hand-drawn SVG diagram, signal/power table and explicit non-claims.
- Gap cards published: six cards under [research/gaps/](research/gaps/), one per open question, with question, findings, sources and status.
- Measurement plan and sheet published: [repairs/measurement-plan.md](repairs/measurement-plan.html) and [repairs/measurement-sheet.md](repairs/measurement-sheet.html), 14 measures.
- Client-side search published: [search.md](search.html) with generated index [data/search-index.json](data/search-index.json), 295 sections.
- Field card published: [field-card.md](field-card.html), one-page printable summary for bench work.
- Accessibility review published: [accessibility.md](accessibility.html), 45 pages checked, 4 corrections, no formal conformance claim.
- Scheduled workflow added to re-check the three dead fascicoli monthly.

## Verified by us

- URLs in the bibliography were retrieved and read by us on 2026-12-06.
- Hardware/software details are taken only from sources we read directly.
- No code has been run against a real i-Droid 01; we do not own one in this workspace.

## Not yet verified / not done

- No hands-on inspection of an i-Droid 01 unit.
- No electrical measurements, no oscilloscope captures, no firmware dumps.
- No reproduction of the control software or of the reported fixes.
- Full index of all 75 fascicoli compiled from hosted PDFs: 72 retrieved (HTTP 200), 3 dead links (issues 15, 28, 29, HTTP 404) [23]. All 72 hosted PDFs were parsed in full text with `pypdf`: 72 of 72 yielded text (0 image-only). The per-component bill of materials is in [bom.md](research/bom.html): 297 rows across 68 fascicoli plus 3 hand-tool rows; issues 47 and 53 describe one component in prose, issues 54 and 55 list no components. Missing issues are tracked in [wanted.md](research/wanted.html).
- GitHub Pages is enabled with source "GitHub Actions". Workflow `.github/workflows/pages.yml` builds `docs/` with Jekyll and deploys it. Run 47692395494 completed with all three jobs successful; `https://avvohacker.github.io/i-droid-02/` returns HTTP 200 and `research/bom.html` returns HTTP 200.

## Open items

- Fascicoli 15, 28 and 29 are not hosted (HTTP 404); their subjects and component lists are unknown. Tracked in [wanted.md](research/wanted.html); a monthly workflow re-checks their URLs.
- No manufacturer part number is stated in any fascicolo; the bill of materials records "not stated in the fascicoli" for every row.
- Battery cell size resolved by direct owner observation (L0, source [24]): AA cells, in agreement with level L1; level L2 states 8 AAA cells and that value is retained as RoboTech's data.
- Microphone count is 4 at both levels, with the functional split (3 + 1) coming from level L1 only.
- No hands-on inspection, electrical measurement or firmware dump of a real unit.

## Blockers / decisions needed

See [Next steps](next-steps.html).

## Consistency audit (2026-12-06)

### Facts that must agree
- Modules: 7 electronic modules, consistent across fascicolo 14, hardware/modules/*, assembly/index.md and coverage.md.
- Microphones: 4 in total (3 Sound Follower + 1 Voice), consistent between L1 and L2; functional split stated only at L1.
- Battery cells: L1 (fascicolo 14) states 8 AA cells; L2 and community reports state 8 AAA cells. This was a real disagreement: methodology.md, research/hardware.md and research/known-issues.md previously said L1 was silent. Corrected in an earlier cantiere; the disagreement is now resolved in favour of AA by direct owner observation (L0, source [24]); level L2's value is retained as RoboTech's data.
- Cell voltages: 4.5 V (3 cells) and 7.5 V (5 cells), consistent between power.md, troubleshooting.md and assembly/tests.md.
- Phases: 9 build phases, consistent between overview.md and sources.md.
- Corpus counts: 75 fascicoli, 72 hosted (HTTP 200), 3 dead (15, 28, 29); 297 component rows plus 3 hand-tool rows; 72 of 72 PDFs yielded text. Consistent across coverage.md, bom.md, status.md and sources.md.
- Coverage percentage: 96.0% (72 of 75), consistent.

### JSON data audit
- Files: docs/data/fascicoli.json (75 rows, 5 fields) and docs/repairs/parts.json (7 rows, 5 fields).
- Both declare version and fields; row keys match declared fields; no nulls.
- 3 rows in fascicoli.json have an empty sections array (issues 15, 28, 29); expected, because those fascicoli are not hosted and have no derived sections. No other empty fields.
- JSON rows match the HTML tables of the same subject (coverage.md and repairs/replacements.md).

### Navigation audit
- Pages: 31 Markdown files under docs/.
- Broken internal links: 0.
- Orphans (not reachable from index.md): 0.
- Maximum click distance from index.md: 1; every page is linked directly from the index.

### Corrections made in this cantiere
1. methodology.md: L1 is not silent on cell size; fascicolo 14 states 8 AA cells. L2 states 8 AAA cells. Disagreement resolved in favour of AA by direct owner observation (L0, source [24]); level L2's value retained as RoboTech's data.
2. research/hardware.md: same correction.
3. research/known-issues.md: original cells now reported as 8 AA (fascicolo 14) vs 8 AAA (L2/community).
4. Added docs/path.md as a reasoned reading path.
