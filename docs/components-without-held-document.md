---
layout: default
title: Components without a held document
---

# Components without a held document

This page lists every component of i-Droid 01 for which we do not hold a datasheet, and states plainly what we have instead. No value that rests on a slide or on another designation's brief is treated as a measurement: it is not in the register and it is not cited as a source.

| Part number | What we have instead | Values that sit outside the register | What would settle it |
|---|---|---|---|
| ChinaSound CUR10G1A-40 (receiver) and CUT10G1A-40 (transmitter) | Slide values only (RoboTech lecture slides [2][3]): 40 kHz drive frequency, 9.9 x 6.0 mm size, 260-1000 mm range, 55 degree beam. No public datasheet found. | 40 kHz drive frequency — no held document prints it. 9.9 x 6.0 mm size — no held document prints it. 260-1000 mm range — no held document prints it. 55 degree beam — no held document prints it. | A manufacturer datasheet for CUR10G1A-40 / CUT10G1A-40. None is known to exist in public. |
| Sino-Pro SP2030x CMOS image sensor | The Pixel Plus PO2030N brief (9 pages, `sources/po2030n.pdf`) is the only public document found, and it is for a different designation. It establishes 640 x 480 pixels, 2.5-2.8 V I/O, 27 MHz master clock, 30 fps and 32 mA active for the PO2030N part. It does not establish the electrical, optical or timing values for the Sino-Pro SP2030x part. The Sino-Pro designation stays unresolved. | No Sino-Pro SP2030x value is in the register. | A Sino-Pro SP2030x datasheet. None is known to exist in public. |

## Notes

- The ultrasonic pair is used on the Base Controller module (five sensors: two transmitters, three receivers). See [base-controller](hardware/modules/base-controller.html).
- The camera designation is used on the Brain & Vision module. See [brain-and-vision](hardware/modules/brain-and-vision.html).
- The PO2030N brief is held and its values are in the register as `PO2030N-001` ... `PO2030N-012`. Those values describe the PO2030N part, not the Sino-Pro part.
- Full identification report: [part-numbers.md](reports/part-numbers.html).
