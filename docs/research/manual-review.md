---
layout: default
title: Manual review
---

# Manual review

Last updated: 2026-12-06.

This page is a reader review of `docs/manual.md`. It lists the points where a reader without the fascicoli stops, with the section and the minimum proposed correction. The manual itself is not changed in this pass.

Steps re-read: 12 (the assembly phases in `assembly.html`).
Symptoms tested: 3 (robot does not power on; head does not tilt up and down; touch on the head produces no reaction).

Defects found: 5.
All five are applied in commit bcca518; the list is kept as the record of defects found.

- Section 2 (Prerequisites): the temporary battery box needed for the head test is not listed, although the head test in fascicolo 06 requires it; minimum correction: add "temporary battery box" to the tools and materials list. Status: applied in commit bcca518.
- Section 2 (Prerequisites): "COSA TI SERVE" is used without translation; minimum correction: add "(the 'what you need' section of each fascicolo)" on first use. Status: applied in commit bcca518.
- Section 2 (Prerequisites): "parts bags for the phase, taken from research/bom.md" does not say how to select the rows; minimum correction: add "filter the bill of materials by the phase name, as the assembly index states". Status: applied in commit bcca518.
- Section 4 (Modules): each module block says "Connections and power: not documented" even where level L2 restoration data exists (for example 5 V I/O for the MC68HC908AP8); minimum correction: add "see the module page for level L2 restoration data" to those blocks. Status: applied in commit bcca518.
- Section 7 (Troubleshooting), node 6: "power the head" has no procedure; minimum correction: state that the fascicoli use the temporary battery box with 3 AA cells, as in fascicolo 06. Status: applied in commit bcca518.
PY