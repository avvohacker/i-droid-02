---
layout: default
title: Field card
---

# i-Droid 01 field card


Measures on this page: 15 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Print this page in A4 portrait. Keep the robot powered off while probing.

<style>
  .field-card { font-size: 0.9rem; line-height: 1.25; }
  .field-card h2 { font-size: 1.05rem; margin: 0.6rem 0 0.3rem; }
  .field-card table { width: 100%; border-collapse: collapse; margin: 0.3rem 0; }
  .field-card th, .field-card td { border: 1px solid #595959; padding: 0.2rem 0.35rem; vertical-align: top; }
  .field-card th { background: #eef1f5; }
  .field-card ul { margin: 0.2rem 0 0.4rem 1.1rem; padding: 0; }
  .field-card .footer-urls { font-size: 0.75rem; color: #445; }
  @media print {
    .site-header, .site-footer, nav, .page-header { display: none !important; }
    body { margin: 0; }
    .field-card { font-size: 8.5pt; line-height: 1.15; }
    .field-card h1 { font-size: 13pt; margin: 0 0 0.3rem; }
    .field-card h2 { font-size: 10pt; margin: 0.4rem 0 0.2rem; }
    .field-card table { page-break-inside: avoid; }
    .field-card tr { page-break-inside: avoid; }
    .field-card ul { margin: 0.1rem 0 0.3rem 1rem; }
    a { text-decoration: none; color: #000; }
  }
</style>

<div class="field-card">

## Seven modules (one line each)

| Module | Function |
| --- | --- |
| Motherboard | Distributes power, monitors both battery rails, display and 3-key keypad |
| Base controller | Wheel and sit/stand motors, their encoders, five ultrasonic sensors |
| Arms controller | Arm motors and encoders, temperature sensor, lights, tools, GPIO |
| Head controller | Three microphones, pan/tilt motors and encoders, touch sensor, eye/ear LEDs |
| Voice | Speaker-independent recognition, synthesis, recording, playback, biometric password |
| Bluetooth | Wireless link to phone, PDA or PC; class 2, about 30 m |
| Brain & Vision | Behaviour and mood via neural network; camera, face/hand/colour detection |

## Battery pack

- Eight cells in two groups: three cells (about 4.5 V [fonte](measures.json#F23-002)) and five cells (about 7.5 V [fonte](measures.json#F23-003)); rechargeable values are about 3.6 V [fonte](measures.json#F23-004) and 6 V [fonte](measures.json#F23-005) [23].
- Pouch connector: pin 1 ground, pin 2 about 4.5 V [fonte](measures.json#F23-002), pin 3 about 7.5 V [fonte](measures.json#F23-003) [23].
- Cell size: resolved in favour of AA by direct owner observation (L0, source [24]); level L2 states AAA and that value is retained as RoboTech's data. Record what your unit has.

## Three low-risk checks (do these first)

| ID | Check | Expected |
| --- | --- | --- |
| M1 | Continuity of the three pouch pins to the Motherboard | Continuity on all three pins |
| M2 | DC voltage of the three bus lines at rest | Record the value; compare with battery group voltages |
| M12 | Touch the head, wait 10-15 s, observe LEDs and motion | Record the sequence and timing |

## First checks in order

1. Batteries inserted with correct polarity; switch ON.
2. Measure the three-cell plate (about 4.5 V [fonte](measures.json#F23-002)) and the five-cell plate (about 7.5 V [fonte](measures.json#F23-003)).
3. Measure the three pouch pins (ground, about 4.5 V [fonte](measures.json#F23-002), about 7.5 V [fonte](measures.json#F23-003)).
4. If a pin reads zero while the plates are correct, check the contact between compartment plates and pouch elements.
5. Only then power the bus and measure M2.

## Six main component codes

| Code | Module |
| --- | --- |
| MC9328MXL | Brain & Vision (150 MHz, 16 MB flash, 16 MB RAM, Linux 2.4) |
| MC68HC908AP8 | Motherboard, Arms, Head (20 MHz, 8 KB) |
| MC9S08GT16 | Base (40 MHz, 16 KB) |
| RSC-4128 | Voice (1 MB flash) |
| LMX9830 | Bluetooth (class 2) |
| TSOP32238 | Head (IR receiver) |

## Five common faults and one-line remedies

1. No power: check polarity, switch, plates and pouch pins (about 4.5 V [fonte](measures.json#F23-002) / 7.5 V [fonte](measures.json#F23-003)).
2. Yellow or red eye LEDs flash at start: repeat head belt, gear and encoder disc checks.
3. Touch on the head does nothing: wait 10-15 s after power, do not touch during calibration.
4. Voice locked or no response: check no biometric password is active, or reactivate with the setting voice.
5. Bluetooth will not link: reduce distance, remove obstacles, try another device.

## Notes

- Bus level L2 (RoboTech slides): I2C with 7.5 V [fonte](measures.json#F23-003), 4.5 V [fonte](measures.json#F23-002) and 3 V [fonte](measures.json#F06-004) lines; addresses and speed not declared.
- Six gaps remain open; see the gap cards and the measurement plan.

<div class="footer-urls">
Full pages: avvohacker.github.io/i-droid-02/modules; avvohacker.github.io/i-droid-02/hardware/power.html; avvohacker.github.io/i-droid-02/repairs/measurement-plan.html; avvohacker.github.io/i-droid-02/research/gaps/; avvohacker.github.io/i-droid-02/troubleshooting.html
</div>

</div>
