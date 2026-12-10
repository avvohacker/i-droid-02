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

## Numeric audit note (2026-12-10)

Each numeric claim in `docs/hardware/` was checked again against the cited
fascicolo JSON card (`docs/data/fascicoli/*.json`), the datasheet JSON card
(`docs/data/datasheets/*.json`), and the PDF saved in `sources/`. Only values
contradicted by the cited source were changed. Values that no available
source covers are listed here; no replacement value has been invented. The full checkpoint status is in the [check report](../check-report.md).

### Corrected because the saved source contradicts the claim

- MC9S08GT16 substitute criterion (`hardware/modules/base-controller.md`):
  the page said "verify 5 V I/O". The saved MC9S08GB/GT datasheet
  (`sources/mc9s08gb60.pdf`) prints a VDD range of 1.8-3.6 V, so 5 V I/O is
  impossible for this part. The criterion now reads 1.8-3.6 V.
- Brain & Vision RAM source links (`hardware/modules/brain-and-vision.md`,
  `research/source-drift.md`): 16 MB RAM is linked to measure F14-007,
  which the register defines as 16 MB Flash (RAM is F14-008). Both values
  are 16 MB, so the numbers are unchanged; the generated source marks
  (`tools/build_source_marks.py`) resolve the repeated token to the first
  register entry, so the link distinction cannot be kept without changing
  that generator. Recorded here instead of weakening the check.
- RSC-4128 availability (`hardware/modules/voice.md`): the page said the
  full datasheet was not available and the copy was unverified. The 49-page
  datasheet is saved in this repository (`sources/rsc4128.pdf`, P/N
  80-0206-J); its page 1 prints 2.4-3.6 V operation and 12 mA typical
  operating current at 3 V, and page 38 prints 10 mA active current at
  VDD = 3 V with high-impedance outputs. The page now cites the saved sheet.
  The "sleep under 20 uA" wording is kept only as a loose bound: page 38
  prints ISLEEP 1 uA typical / 4 uA maximum and IIDLE 4 uA typical /
  7 uA maximum, so the precise chip figures are those, not 20 uA.
- Measure provenance "matches" verdicts (`research/measure-provenance.md`):
  12 rows claimed `matches` against the six PDFs added last week. Reading
  those PDFs in this repository shows the values are not printed there as
  claimed, so all 12 verdicts were withdrawn (now 0 matches, 24 value not
  printed in available datasheet, 8 no named component, 5 confirmed):
  - Energizer L91 (`sources/energizer-l91-aa.pdf`, 2 pages, sha256
    065bb4a5bf8c...): primary lithium (Li/FeS2), 1.5 V nominal per cell.
    It does not print 4.5 V, 7.5 V, 3.6 V or 6 V pack values; 4.5 V and
    7.5 V are the disposable sums (3 and 5 cells) and 3.6 V and 6 V are
    the rechargeable sums (3 and 5 cells at 1.2 V). The provenance hash
    and page count previously recorded (f095b1fb..., 3 pages) also did
    not match the saved file.
  - Panasonic resistor (`sources/panasonic-resistor.pdf`, 6 pages): the
    low-resistance ERJ L1W sheet (milliohm range, 1 W). It does not print
    an 8 ohm value or a 0.25 W rating for a named part. The fascicolo
    figures describe the speaker (fascicolo 25), not this sheet.
  - Digi XBee (`sources/xbee3-zigbee3.pdf`, 6 pages, sha256
    ca915d84...): this is the XBee XR 868 sheet (863-870 MHz, RF data
    rate 10 or 80 kbps), not an XBee 3 Zigbee 3 sheet. It does not print
    1-3 Mbps. The previously recorded hash and page count (9f76082e...,
    28 pages) did not match the saved file.
  - OV7670 (`sources/ov7670-ds.pdf`, 8 pages): an ArduCAM camera module
    sheet. It prints 640x480 VGA and up to 30 fps, but it is a different
    part from the PO2030N camera named in the slides, and it does not
    print 307200 (640x480 arithmetic), 5.2 um pixel size, 26.7 fps or
    27 MHz.
  - STM32F103C8 (`sources/stm32f103c8.pdf`, 114 pages): not the camera
    part. It prints 12-bit ADCs and "9 com. interfaces" on page 1; it
    does not print a 9 bit ADC. The provenance "9 bit" reading appears
    to come from "9 com. interfaces".
  - The Winbond W25Q64FV rows were not in the 12: the saved sheet prints
    64M-bit / 8M-byte, which does not cover the 8 KB, 1 MB or 16 MB
    robot Flash figures; those rows already read "value not printed".

### Checked and confirmed (value as printed in the saved source)

- LM35: 10 mV/degC, 4-30 V, -55 to +150 degC, under 60 uA (TI sheet, p. 1).
- LMX9830: 6.1 x 9.1 x 1.2 mm, 3.3 V, UART up to 921.6 kbps, -40 to +85 degC
  (TI sheet). No numeric claim in `docs/hardware/` cites LM324 or LM339.
- MC68HC908AP family: 5 V operation, 2.5 V on-chip regulator, 100 nF bypass.
  The AP64 file is the family datasheet, so citing it for the AP8 is correct.
- MC9S08GB/GT: VDD 1.8-3.6 V at the lower bus frequency; the corpus cites
  this range. It is not an unconditional range at every bus frequency.
- MC9328MXL (Rev. 8, saved sheet p. 3): core 1.7-1.9 V, I/O 1.7-3.3 V, up to
  200 MHz; p. 11 gives QVDD 1.70-1.90 V at 150 MHz and 1.80-2.00 V at
  200 MHz. Rows 39, 57-60 of `numeric-audit.md` are superseded by the saved
  sheets (earlier copies printed 1.7-1.98 V, 2.7-3.6 V, 26 mA module current,
  14 MHz / 3.57 MHz); the hardware pages already cite the saved values.
- TSAL7600 / TSAL6400: the two saved Vishay sheets agree except radiant
  intensity (25 mW/sr vs 50 mW/sr typical) and half-intensity angle
  (+/-30 deg vs +/-25 deg), which the corpus states correctly per part.
  Shared values on both sheets: 940 nm, 100 mA forward, 5 V reverse,
  160 mW, -40 to +85 degC, -40 to +100 degC storage, 260 degC soldering,
  230 K/W.
- PO2030N (saved brief sheet, 28 Feb 2005): 1/4.5 inch, 640x480, I/O
  2.5-2.8 V (max 3.1 V), 32 mA active, 30 uW standby, -30 to 40 degC,
  image area 3.37 x 2.54 mm, pixel 5.2 um, 27 MHz master clock, 30 fps.
  It also prints 9Bit Bayer data; that is an output format, not a 9-bit ADC.
- GDM1602H: 4.7-5.5 V (5 V version), 1.5-4 mA, module 65.5 x 36.7 mm,
  viewing area 54.0 x 14.4 mm, character 2.55 x 4.99 mm (saved sheet, p. 1).
- TSOP32238: 38 kHz, 6.0 x 6.95 x 5.6 mm, supply 2.0-5.5 V.
- Power (fascicolo 23 cards): 4.5 V / 7.5 V disposable AA groups and
  3.6 V / 6 V rechargeable groups, 3 + 5 cells. Cell chemistry is still
  not stated in any fascicolo card or slide we hold (see Power above).

### Not covered by any available source (recorded, not filled)

- Ultrasonic pair CUR10G1A-40 / CUT10G1A-40: 9.9 x 6.0 mm, 260-1000 mm
  range and 55 degree beam rest on the slides only; no datasheet for the
  exact part numbers is in this repository.
- Camera operating points from fascicolo 46 that the PO2030N brief sheet
  does not print: 26.7 fps used by the robot and 24 MHz used by the robot
  (the sheet prints maxima: 30 fps at a 27 MHz master clock). The 9-bit
  ADC wording is not covered either (see above). 307200 is arithmetic
  from 640x480, not a printed datasheet value.
- Bluetooth throughput 1-3 Mbps (fascicolo 40) against the LMX9830 sheet
  figure of 704 kbps theoretical maximum over RFComm: different layers,
  already recorded as explained in `measure-conflicts.md`. The fascicolo
  prints the band unit as MHz; the corpus note (GHz ISM band) is kept.
- Board-level Brain & Vision figures (16 MB RAM at max 133 MHz, 16 MB
  Flash with 20 years retention, 100 ns access, 240 us write, USB at
  12 Mb/s, 32-bit / 150 MHz) rest on fascicoli 14 and 47. No chip
  datasheet in this repository covers the RAM or Flash figures, and the
  W25Q64FV capacity (8 MB) does not cover them.
- Speaker 8 ohm / about 0.25 W (fascicolo 25): no speaker part number is
  stated anywhere, so no datasheet surface exists.
- Cell chemistry, charging current, charger specification, regulator or
  protection circuit, and power consumption at level L1: not stated in
  the fascicoli (see Power above).
