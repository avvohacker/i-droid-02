---
layout: default
title: Flash byte breakdown - console firmware
---

# Flash byte breakdown - console firmware

Firmware stamp: 26fd07a307037b7c1d62e2d677a1be6cad9977c9
Total flash used: 7307 bytes (matches size budget check)
Regenerate with: python3 tools/check_flash_breakdown.py

| Module | Bytes | % of total |
|---|---:|---:|
| chunk | 2589 | 35.4% |
| console | 1012 | 13.8% |
| (C library / sdcc hc08) | 843 | 11.5% |
| (constants / compiler-generated) | 615 | 8.4% |
| sci | 507 | 6.9% |
| commands | 437 | 6.0% |
| vectors | 387 | 5.3% |
| scheduler | 278 | 3.8% |
| flash | 260 | 3.6% |
| timing | 255 | 3.5% |
| main | 56 | 0.8% |
| (C runtime / sdcc startup) | 47 | 0.6% |
| i2c | 10 | 0.1% |
| adc | 6 | 0.1% |
| (alignment / padding) | 5 | 0.1% |
| **TOTAL** | **7307** | **100.0%** |

Notes:
- Source modules are attributed by symbol ranges in CSEG/CONST areas of firmware/firmware.map.
- GSINIT0/GSINIT/GSFINAL (sdcc startup) and CONST (compiler-generated constants) have no per-symbol module info; attributed as buckets.
- Library helpers (_divuint, _mullong, ...) grouped under (C library / sdcc hc08).
- CSEG trailing padding attributed to (alignment / padding).
