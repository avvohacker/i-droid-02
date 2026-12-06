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
- Colour and contrast: measured with tools/check_contrast.py on the compiled stylesheet; see the closed items below.
- Touch targets: link and button sizes depend on the theme defaults.
- Mobile layout: wide tables and the architecture SVG were checked for overflow.

## What was corrected

- The architecture diagram image now has a descriptive alternative text that states the same information as the arrows, not just "diagram".
- The architecture SVG gained a `<desc>` element describing the connections and the legend.
- A responsive stylesheet (`assets/main.scss`) was added: tables scroll horizontally instead of breaking the page, images and SVGs scale to the viewport, and page padding is reduced on small screens.
- The site language was set to English in `_config.yml` for assistive technology.

## What was closed with a measurement

- Colour contrast: closed. tools/check_contrast.py computes the WCAG 2.1 relative luminance and contrast ratio for every colour pair in the compiled stylesheet. Two pairs failed (link colour 4.15:1 and grey text 3.78:1); the stylesheet now overrides them to #1a56a0 (6.34:1 and above) and #555555 (6.47:1 and above). The button border was raised to #595959 (6.47:1).
- Tables on phones: closed. Every table now becomes a card under 600 pixels, with one block per row and the column header beside its value; no data is hidden or removed.

## What remains open

- Touch target sizes were not enlarged; they rely on the minima theme.
- The mobile menu behaviour is provided by the theme and was not changed.
- The print layout of the field card was not verified on paper, because no renderer was available in this environment.
- No screen reader or keyboard navigation test was performed.

## Counts

- Pages checked: 45.
- Problems found and corrected: 6 (1 image alternative text, 1 SVG description, 1 responsive stylesheet covering 18 tables and 1 SVG, 1 language declaration, 2 contrast pairs corrected, 1 table-to-card variant added).
- Problems found and not corrected: 0 new items; the open items above are limits of this review, not defects found in the pages.