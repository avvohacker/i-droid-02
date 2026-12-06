---
layout: default
title: Accessibility
---

# Accessibility and mobile review

This page records what was checked on the site, what was corrected, and what remains open. It is not a formal conformance audit and makes no compliance claim.

## Scope

- Pages checked: 45 Markdown pages under `docs/`.
- One image and one SVG diagram are used on the site; both are covered below.
- 18 tables are used across the pages.

## What was checked

- Images and diagrams: presence of text alternatives.
- Heading order: no level was skipped (H1 to H2 to H3 in sequence).
- Tables: every table uses a real header row, not bold text alone.
- Links: no link uses empty or generic text such as "here" or "link".
- Colour and contrast: the site uses the default minima theme colours; no custom colour was introduced except in the field card, which uses dark grey on white.
- Touch targets: link and button sizes depend on the theme defaults.
- Mobile layout: wide tables and the architecture SVG were checked for overflow.

## What was corrected

- The architecture diagram image now has a descriptive alternative text that states the same information as the arrows, not just "diagram".
- The architecture SVG gained a `<desc>` element describing the connections and the legend.
- A responsive stylesheet (`assets/main.scss`) was added: tables scroll horizontally instead of breaking the page, images and SVGs scale to the viewport, and page padding is reduced on small screens.
- The site language was set to English in `_config.yml` for assistive technology.

## What remains open

- Colour contrast was not measured with a tool; only the theme defaults and the field card colours were reviewed by inspection.
- Touch target sizes were not enlarged; they rely on the minima theme.
- The mobile menu behaviour is provided by the theme and was not changed.
- Wide tables still require horizontal scrolling on very small screens; no data was removed or hidden to avoid that.
- The print layout of the field card was not verified on paper, because no renderer was available in this environment.
- No screen reader or keyboard navigation test was performed.

## Counts

- Pages checked: 45.
- Problems found and corrected: 4 (1 image alternative text, 1 SVG description, 1 responsive stylesheet covering 18 tables and 1 SVG, 1 language declaration).
- Problems found and not corrected: 0 new items; the open items above are limits of this review, not defects found in the pages.