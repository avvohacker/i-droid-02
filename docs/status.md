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
- Power page published: [power.md](hardware/power.html).
- Assembly index published: [assembly/index.md](assembly/index.html).
- Assembly tests published: [assembly/tests.md](assembly/tests.html).
- Troubleshooting published: [troubleshooting.md](troubleshooting.html).
- Software published: [software.md](software.html) and [software/compatibility.md](software/compatibility.html).
- Coverage published: [coverage.md](coverage.html) and [data/fascicoli.json](data/fascicoli.json).
- Programming published: [programming.md](programming.html) and [programming/compatibility.md](programming/compatibility.html).
- Replacements published: [repairs/replacements.md](repairs/replacements.html) and [repairs/parts.json](repairs/parts.json).
- Wanted list published: [wanted.md](research/wanted.html).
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
- Battery cell size is stated only at level L2 (8 AAA cells [2][3]); level L1 is silent.
- Microphone count is 4 at both levels, with the functional split (3 + 1) coming from level L1 only.
- No hands-on inspection, electrical measurement or firmware dump of a real unit.

## Blockers / decisions needed

See [Next steps](next-steps.html).
