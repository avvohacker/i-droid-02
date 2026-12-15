---
layout: default
title: Flash byte breakdown - console firmware
---

# Flash byte breakdown - console firmware

Date: 2026-12-15
Firmware stamp: cf5af76ec7832f30548db4620271d8a853840da6-dirty-da39a3ee
Total flash used: 8818 bytes (matches size budget check)
Regenerate with: python3 tools/check_flash_breakdown.py

| Module | Bytes | % of total |
|---|---:|---:|
| chunk | 2595 | 29.4% |
| console | 1378 | 15.6% |
| (C library / sdcc hc08) | 1063 | 12.1% |
| (constants / compiler-generated) | 645 | 7.3% |
| commands | 512 | 5.8% |
| sci | 507 | 5.7% |
| scheduler | 404 | 4.6% |
| vectors | 387 | 4.4% |
| boot | 366 | 4.2% |
| flash | 356 | 4.0% |
| i2c | 284 | 3.2% |
| timing | 183 | 2.1% |
| main | 56 | 0.6% |
| (C runtime / sdcc startup) | 47 | 0.5% |
| adc | 30 | 0.3% |
| (alignment / padding) | 5 | 0.1% |
| **TOTAL** | **8818** | **100.0%** |

Notes:
- Source modules are attributed by symbol ranges in CSEG/CONST areas of firmware/firmware.map.
- GSINIT0/GSINIT/GSFINAL (sdcc startup) and CONST (compiler-generated constants) have no per-symbol module info; attributed as buckets.
- Library helpers (_divuint, _mullong, ...) grouped under (C library / sdcc hc08).
- CSEG trailing padding attributed to (alignment / padding).
