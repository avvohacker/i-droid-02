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
  26 mA at 3 V for the complete module. The cited 49-page RSC-4128 datasheet
  is now saved in the repository (`sources/rsc4128.pdf`); page 1 states
  12 mA (typical) operating current at 3 V and page 38 states 10 mA active
  current at VDD = 3 V with high-impedance outputs. The 26 mA figure is a
  complete-module value, not a chip value, so the hardware pages now cite
  the chip figure (12 mA typical at 3 V). The module figure is retained here
  as a module-level value only.
- RSC-4128 supply range: earlier research quoted VDD 2.7-3.6 V from the
  VR Stamp module sheet. The saved chip datasheet states 2.4-3.6 V operation
  (page 1; page 38 operating conditions VDD = 2.4 V - 3.6 V), so the hardware
  pages now cite 2.4-3.6 V. System clock is 14.32 MHz (page 38) from a
  3.58 MHz crystal (page 1), not 14 MHz from 3.57 MHz.
- MC9328MXL core voltage: earlier research quoted 1.7-1.98 V from a public
  copy. The saved Rev. 8 datasheet (`sources/mc9328mxl.pdf`, page 3) states
  "Operating Voltage Range: 1.7 V to 1.9 V core, 1.7 V to 3.3 V I/O"; page 11
  gives QVDD 1.70-1.90 V at 150 MHz and 1.80-2.00 V at 200 MHz. The hardware
  pages now cite the page-3 headline range 1.7-1.9 V; the 200 MHz table row
  is recorded here because a single headline range does not cover it.
- Measure source pages: all 269 measures carry `source_key` and
  `source_page` in their JSON cards and in `docs/measures.json`
  (see `tools/verify_measure_pages.py`). For 22 of the 194 fascicolo
  measures the same quantity is also stated in a datasheet already in this
  repository (`sources/*.pdf`); the datasheet key, page, value and verdict
  are recorded on the measure itself. 20 of them agree (`ok-datasheet`) and
  2 disagree (`conflict`, both sources kept, neither chosen). The remaining
  172 measures stay `no-page`, each with a `no_page_reason` on its JSON card:
  either the fascicolo PDF is not shipped and no datasheet in the repository
  covers the quantity, or the quantity belongs to a component for which this
  repository holds no datasheet (motors, encoders, microphones, speaker,
  ultrasonic pair, keypad). Do not fill these pages by guesswork.
- Public datasheets downloaded this round and recorded in
  `docs/data/sources-files.json` (bytes, sha256, pages, text safety) by
  `tools/record_source_files.py`: LM35, LM324 and LM339 (TI, public PDF).
  Their measures are now in `docs/data/datasheets/` and verify on the page
  (`ok`). The TSOP32238 file already in `sources/` is the Vishay TSOP322
  family datasheet, so no second copy was added. Searched but not
  downloaded, recorded as `metadata-only` with a reason: ChinaSound
  CUR10G1A-40 and CUT10G1A-40 (no public PDF for the exact part numbers),
  and the motor+encoder units, microphones and speaker (no manufacturer
  part number is stated anywhere, so no datasheet surface exists). The LM35
  confirms no fascicolo measure directly: the only temperature-sensor
  fascicolo measures are screw counts for its mounting.
- Cited NXP datasheet URLs (MC68HC908AP64, MC9S08GB60, MC9328MXL) return
  HTTP 404; values were re-verified against public mirrors and confirmed. The
  cited URLs should be updated to working mirrors in a separate link-health
  pass.
- Cited Vishay TSAL7600 URL returns HTTP 404; values re-verified via a public
  distributor copy.
- Cited Jameco LMX9830 URL returns HTTP 403; values re-verified via TI/Mouser.
