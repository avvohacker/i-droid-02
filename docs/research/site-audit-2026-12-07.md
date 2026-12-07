---
layout: default
title: Site audit 2026-12-07
---

# Site audit, 2026-12-07

Audit of the published site after the 72 hosted fascicoli were added. Methods are
listed per check. No content was corrected in this pass except broken internal
links.

## 1. Orphan pages

Method: parse every Markdown link in `docs/` and compare the set of linked
targets with the set of Markdown files under `docs/`.

Result: no per-fascicolo page exists, so there are no orphan fascicolo cards.
All 72 fascicoli are represented inside `research/fascicoli.md` and
`research/bom.md`. Seven generated research pages are not linked from
`index.md`: `research/bom-sample.md`, `research/coherence-audit.md`,
`research/coverage-by-area.md`, `research/gaps.md`,
`research/link-health.md`, `research/source-drift.md`,
`research/sources-wanted.md`.

## 2. Broken internal links

Method: same link parse as above, resolving `.html` targets to their `.md`
sources, including `#anchor` fragments.

Result: 23 broken links were found, all in files skipped by the CI link check
(`assembly.md` and `research/consistency.md`). They were corrected in this pass.
After correction: 0 broken file links. Anchor check: 0 missing anchors among
the links that carry a fragment.

## 3. Heading structure

Method: count `#` headings per page and detect level jumps larger than one.

Result: all 74 pages have exactly one `h1`. One page has a level jump:
`measure.md` goes from `h1` to `h3`.

## 4. Colour contrast

Method: `python3 tools/check_contrast.py --css /tmp/main.css` on the compiled
minima stylesheet (Jekyll is not installed in this environment, so the CSS was
taken from the cached compiled file; CI runs the same check on `_site`).

Result: 11 of 11 pairs pass, including visited links, blockquotes, table text,
footer text, post meta and the button border.

## 5. Per-area / per-fascicolo navigation

Method: manual review of `index.md` and the linked pages.

Result: no navigable per-area summary exists. Today a specific fascicolo is
reached through the single long table in `research/fascicoli.md` or through
client-side search (`search.html`). `research/coverage-by-area.md` groups counts
by area but is not linked from the index.

## 6. Unsupported statements

Method: compare the wording of `index.md`, `status.md`, `research/overview.md`
and `research/architecture.md` with the repository contents.

Findings:

- `status.md` states "Pages: 31 Markdown files under docs/", "Broken internal
  links: 0" and "Orphans: 0"; the repository now has 74 Markdown files, 23
  broken links existed in skipped files (now fixed) and 7 generated pages are
  not linked from the index.
- `status.md` states "Client-side search published ... 295 sections"; the index
  now has 580 sections.
- `status.md` states "Accessibility review ... 45 pages checked"; the site now
  has 74 Markdown pages.
- `research/overview.md` states "Batteries: 8 AAA", which conflicts with the
  methodology resolution in favour of 8 AA cells (level L1, confirmed by L0).
- `index.md` says the project will "explore new features using modern tools";
  no such feature or tool is present in the repository.
