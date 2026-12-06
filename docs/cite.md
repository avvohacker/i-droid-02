---
layout: default
title: How to cite this corpus
---

# How to cite this corpus

This page explains how to cite a page of the i-Droid 02 corpus in a paper, a thesis, or a legal brief. The corpus is a documentation work, not a peer-reviewed article; cite the page you read, on the date you read it.

## General rule

- Cite the page title and its canonical URL.
- Add the date you accessed the page, because the corpus is updated.
- When a fact comes from a machine-readable file, cite that file and the field or entry used.
- Keep any quotation in its original language; do not translate it.
- Do not remove or alter attribution to the original authors of the fascicoli or of any third-party datasheet.

## Unverified data

A datum that has no primary source is cited as declared, not as verified. The corpus marks such data with its source level (L1 to L4); repeat that level in your citation and do not present the datum as established fact. See [Methodology and source hierarchy](methodology.html) for the levels.

## Examples

### 1. A component card

> "Motherboard", i-Droid 02 corpus, https://avvohacker.github.io/i-droid-02/hardware/modules/motherboard.html, accessed 6 December 2026.

### 2. A research section

> "i-Droid 01 overview", section "Hardware", i-Droid 02 corpus, https://avvohacker.github.io/i-droid-02/research/overview.html, accessed 6 December 2026.

### 3. A measurement

> "Measurement sheet", i-Droid 02 corpus, https://avvohacker.github.io/i-droid-02/repairs/measurement-sheet.html, accessed 6 December 2026. The measured values are recorded there as taken on the bench; they are not derived from the fascicoli.

## Machine-readable data

When you use `data/fascicoli.json` or `repairs/parts.json`, cite the file, the version field, and the row or entry:

> i-Droid 02 corpus, `data/fascicoli.json`, version 1, entry for fascicolo 31, field "sections", accessed 6 December 2026.

## Repository citation

The whole corpus can be cited as a dataset using `CITATION.cff` in the repository root. All rights reserved.