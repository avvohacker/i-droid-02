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
- Bill of materials derived from the 72 hosted fascicoli: [bom.md](research/bom.html) (297 component rows; 72 of 72 PDFs yielded text; part numbers not stated in the fascicoli).
- Known issues and fixes collected from Instructables and Reddit: [known-issues.md](research/known-issues.html).

## Verified by us

- URLs in the bibliography were retrieved and read by us on 2026-12-06.
- Hardware/software details are taken only from sources we read directly.
- No code has been run against a real i-Droid 01; we do not own one in this workspace.

## Not yet verified / not done

- No hands-on inspection of an i-Droid 01 unit.
- No electrical measurements, no oscilloscope captures, no firmware dumps.
- No reproduction of the control software or of the reported fixes.
- Full index of all 75 fascicoli compiled from hosted PDFs: 72 retrieved (HTTP 200), 3 dead links (issues 15, 28, 29, HTTP 404) [23]. All 72 hosted PDFs were parsed in full text with `pypdf`: 72 of 72 yielded text (0 image-only). The per-component bill of materials is in [bom.md](research/bom.html): 297 rows across 68 fascicoli; issues 47 and 53 describe one component in prose, issues 54 and 55 list no components.
- GitHub Pages is not enabled on the repository: `GET /repos/avvohacker/i-droid-02/pages` returns HTTP 404 `{"message":"Not Found","status":"404"}` and `POST /repos/avvohacker/i-droid-02/pages` with `{"source":{"branch":"main","path":"/docs"}}` returns HTTP 401 `{"message":"Requires authentication","status":"401"}`. The site files are in the repository but are not served until Pages is enabled by the repository owner.

## Blockers / decisions needed

See [Next steps](next-steps.html).
