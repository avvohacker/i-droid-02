---
layout: default
title: Gaps
---

# Numeric gaps (`docs/hardware/`)

Values that the cited sources do not cover. No value has been invented to fill
them; each is recorded here with its source level and the reason it is a gap.
Companion page: [numeric-audit.md](numeric-audit.html).

## Power

- Cell chemistry (alkaline, NiMH, NiCd, LiPo) is not stated in the fascicoli
  or in the slides. Level L1/L2 do not cover it.
- The phrase "Vano definitivo per otto batterie" cited to fascicolo 13 was not
  found in the retrieved pages 10-16 of that fascicolo; the claim is recorded
  as not verifiable (see numeric-audit.md, row 2).
- No regulator, converter or protection circuit is described in the fascicoli
  beyond the pouch connector.
- No charging current, charging time or charger specification is given.
- No power consumption or autonomy figure is given at level L1; level L2 gives
  about 4 hours autonomy.
- The cell-size disagreement (AA vs AAA) between level L1 and level L2 is
  resolved in favour of AA by direct owner observation (L0); both values are
  retained as source data.

## Components without a public datasheet

- CMOS image sensor designations (Sino-Pro SP2030x / Pixel Plus P02030NC):
  no public datasheet found; treated as obsolete VGA CMOS sensor.
- ChinaSound CUR10G1A-40 / CUT10G1A-40 ultrasonic pair: no public datasheet
  found; dimensions, range, beam and frequency come from the slides only.
- Xiamen Ocular GDM1602H 16x2 LCD module: no public datasheet found; treated
  as a generic 16x2 module.

## Verified with caveats

- RSC-4128 chip-level operating current: the VR Stamp module datasheet states
  26 mA at 3 V for the complete module; the cited 49-page RSC-4128 datasheet
  could not be retrieved (only its landing page responds), so the chip-only
  figure (about 10 mA at 14.32 MHz, 3 V, per the 2002 Electronic Design
  article) is not confirmed against the cited source. The 26 mA module figure
  is retained.
- Cited NXP datasheet URLs (MC68HC908AP64, MC9S08GB60, MC9328MXL) return
  HTTP 404; values were re-verified against public mirrors and confirmed. The
  cited URLs should be updated to working mirrors in a separate link-health
  pass.
- Cited Vishay TSAL7600 URL returns HTTP 404; values re-verified via a public
  distributor copy.
- Cited Jameco LMX9830 URL returns HTTP 403; values re-verified via TI/Mouser.
