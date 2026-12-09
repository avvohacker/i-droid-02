---
layout: default
title: Bench plan
---

# Bench plan: order of work


Measures on this page: 3 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Last updated: 2026-12-07.

This page is the order in which to run the 24 open measurements. It is not the list (that is `measurement-form.html` and `bench-sheet.html`); it is the sequence, grouped by preparation so that two measurements needing the same disassembly are done in one sitting. No time, risk or preparation step is invented: where the corpus does not state it, the entry says so.

Estimated bench time for the 14 measures that carry a declared time in `repairs/measurement-plan.md`: about 5 hours (300 minutes). The 10 FIELD-* measures carry no declared time in the corpus, so no time is assigned to them and no total for all 24 is stated; the mean declared time per measure among the 14 is about 21 minutes (300 / 14).

## Preparation groups

Groups are ordered from the least invasive preparation to the most invasive. Within a group, measures are ordered from low risk to high risk. Two measures in the same group share the same disassembly and should be run consecutively.

| Group | Preparation | Measures | Count |
| --- | --- | --- | --- |
| A | No disassembly: battery pouch removed from the robot; general switch off unless power is explicitly required | M1, M2, M3 | 3 |
| B | No disassembly beyond opening the bus connector; robot powered | M4, M5, M6, M7 | 4 |
| C | No disassembly: robot powered, head free to move | M12 | 1 |
| D | Controller connectors and motor supply lines reachable (covers removed); motors mechanically free | M8, M9, M10, M11 | 4 |
| E | Brain & Vision module and its camera connector reachable | M13, M14 | 2 |
| F | Each module opened on the bench; pinout unknown until probed | 10 FIELD-* measures | 10 |

Total: 24 measures (3 + 4 + 1 + 4 + 2 + 10).

## Group A - Pouch and battery path (no disassembly)

Preparation: battery pack removed from the robot and general switch off until a measurement explicitly requires power; battery pouch removed from the robot before probing its connector; insulated probe tips and clip leads; record the battery type (AA or AAA, disposable or rechargeable) and the charge state for every powered measurement. Source: `repairs/measurement-plan.md`, "Before you touch anything".

- M1 - Continuity of the pouch connector. Risk: low. Time: 10 minutes. Instrument: multimeter in continuity and resistance mode. Power: no. Expected: continuity on all three pouch pins to the Motherboard input; an open circuit on any pin is a fault.
- M2 - Bus line voltages at rest. Risk: low if probes are insulated. Time: 10 minutes. Instrument: multimeter in DC voltage mode, or oscilloscope DC-coupled. Power: yes (robot powered and idle). Expected: record the observed value; compare with battery group voltages. No declared value exists.
- M3 - Bus line voltages under load. Risk: medium. Time: 20 minutes. Instrument: multimeter or oscilloscope. Power: yes (one motor at a time). Expected: record the observed value and the drop from M2. No declared value exists.

What can go wrong: shorting the 7.5 V [fonte](measures.json#F23-003), 4.5 V [fonte](measures.json#F23-002) or 3 V [fonte](measures.json#F06-004) bus lines together or to ground; a probe slip on the pouch connector; a weak or wrong battery type changing the rails. Covered by: `repairs/measurement-plan.md`, "Before you touch anything" (battery removed until power required; pouch removed before probing; insulated probes; never short the rails; record battery type and charge state).

## Group B - Bus electronics on the Motherboard (no disassembly beyond opening the bus connector)

Preparation: robot powered; bus connector or test points on the Motherboard accessible; for M7 the Voice module and the Brain & Vision module must be connected and powered. Insulated probes.

- M4 - Clock presence and frequency on the bus. Risk: medium (probe only, no injection). Time: 15 minutes. Instrument: oscilloscope. Power: yes. Expected: record the observed frequency. No declared value exists.
- M5 - Data activity on the bus. Risk: medium. Time: 20 minutes. Instrument: oscilloscope, or logic analyser if available. Power: yes (during a known action such as a voice command or a touch on the head). Expected: record whether transitions occur and at what level. No declared value exists.
- M6 - I2C address scan. Risk: medium (passive scan only; do not let the adapter become the bus master). Time: 30 minutes. Instrument: microcontroller or PC I2C scanner, logic analyser. Power: yes, adapter connected to the bus lines only and not driving them. Expected: record every address that acknowledges. No declared value exists.
- M7 - Correlation between voice command and bus activity. Risk: medium. Time: 30 minutes. Instrument: oscilloscope or logic analyser. Power: yes, plus a recognised voice command. Expected: record which address appears after the command. No declared value exists.

What can go wrong: the I2C adapter becoming the bus master (M6); absence of a clock (M4); no transitions (M5); the command being handled locally by the Voice module rather than producing bus traffic (M7). Covered by: `repairs/measurement-plan.md` M4, M5, M6 and M7 "If the value is different" lines and the M6 risk note "passive scan only; do not let the adapter become the bus master".

## Group C - Head and touch (no disassembly)

Preparation: robot powered from the pouch; head free to move; wait 10-15 seconds after power before touching the head (calibration).

- M12 - Touch to motion correlation. Risk: low. Time: 20 minutes. Instrument: multimeter or oscilloscope for the sensor, plus observation of the robot. Power: yes. Expected: record the sequence and timing. No declared value exists.

What can go wrong: touching the head during the 10-15 second calibration; absence of motion after bus traffic. Covered by: `field-card.html` ("Three common faults", item 3: wait 10-15 s after power, do not touch during calibration) and `repairs/measurement-plan.md` M12 "If the value is different" (absence of motion after bus traffic is itself a result; record the module states).

## Group D - Motor current and encoder levels (controller connectors reachable)

Preparation: robot powered; motor supply lines on the Base, Arms and Head controllers (or the motor connectors) reachable, which may require removing covers; motors mechanically free to stop before measuring current under load; defined load available for M8.

- M8 - Motor current, base wheels. Risk: medium-high (motor under load). Time: 30 minutes. Instrument: multimeter in current mode, or a current clamp. Power: yes. Expected: record the observed value at rest, free running and under a defined load. No declared value exists.
- M9 - Motor current, arms. Risk: medium. Time: 20 minutes. Instrument: multimeter in current mode, or a current clamp. Power: yes. Expected: record the observed value at rest and during a movement. No declared value exists.
- M10 - Motor current, head pan and tilt. Risk: medium. Time: 20 minutes. Instrument: multimeter in current mode, or a current clamp. Power: yes. Expected: record the observed value at rest and during a movement. No declared value exists.
- M11 - Encoder signal levels. Risk: medium. Time: 30 minutes. Instrument: oscilloscope. Power: yes. Expected: record high and low levels and pulse width. No declared value exists.

What can go wrong: a stalled or binding motor drawing more than the wiring is sized for; probing moving parts; ambiguous encoder levels. Covered by: `repairs/measurement-plan.md` "Before you touch anything" (do not measure current by putting a meter in series with a motor while the motor is driving a load unless the motor is mechanically free to stop) and M8, M9, M10, M11 "If the value is different" lines.

## Group E - Camera on the Brain & Vision module

Preparation: robot powered; camera connector on the Brain & Vision module reachable; software state recorded for M14.

- M13 - Camera supply voltage. Risk: medium. Time: 15 minutes. Instrument: multimeter in DC voltage mode. Power: yes. Expected: record the observed value. No declared value exists.
- M14 - Camera data activity. Risk: medium (probe only). Time: 30 minutes. Instrument: oscilloscope or logic analyser. Power: yes. Expected: record which pins toggle and at what frequency. No declared value exists.

What can go wrong: the camera not being initialised by the software (M14); a probe slip on the small camera connector. The first is covered by `repairs/measurement-plan.md` M14 "If the value is different" (absence of activity may mean the camera is not initialised by the software; record the software state). The second (probe slip on the camera connector) is not covered in the corpus.

## Group F - Module-level electrical unknowns (FIELD-*)

Preparation: each module opened on the bench and probed; pinout and signal levels are not stated in the corpus, so they are unknown until measured. Cell chemistry (FIELD-hardware-power.md-38) is determined by physical inspection of the cells and their compartment.

- FIELD-hardware-modules-arms-controller.md-33 - Power supply voltage, pinout and signal levels not stated in the fascicoli. Time: not stated in the corpus.
- FIELD-hardware-modules-base-controller.md-35 - Power supply voltage, pinout and signal levels not stated in the fascicoli. Time: not stated in the corpus.
- FIELD-hardware-modules-bluetooth.md-33 - Module interface to the rest of the robot not described in the fascicoli. Time: not stated in the corpus.
- FIELD-hardware-modules-brain-and-vision.md-28 - CMOS image sensor designation unresolved (Sino-Pro SP2030x vs Pixel Plus P02030NC). Time: not stated in the corpus.
- FIELD-hardware-modules-brain-and-vision.md-37 - Other connections, power supply voltage and signal levels not stated in the fascicoli. Time: not stated in the corpus.
- FIELD-hardware-modules-head-controller.md-27 - Vishay TSAL7600 infrared emitter and TSOP32238 infrared receiver: function not stated in the slides. Time: not stated in the corpus.
- FIELD-hardware-modules-head-controller.md-37 - Power supply voltage, pinout and signal levels not stated in the fascicoli. Time: not stated in the corpus.
- FIELD-hardware-modules-motherboard.md-35 - Power supply voltage, pinout and signal levels not stated in the fascicoli. Time: not stated in the corpus.
- FIELD-hardware-modules-voice.md-34 - Microphone and speaker connections: pinout and signal levels not stated in the fascicoli. Time: not stated in the corpus.
- FIELD-hardware-power.md-38 - Cell chemistry (alkaline, NiMH, NiCd, LiPo) not stated in the fascicoli. Time: not stated in the corpus.

What can go wrong: an unknown pinout raises the risk of shorting a pin or applying an external voltage to it; no per-module probe procedure exists in the corpus. The general rules apply (do not apply an external voltage to any pin; measure only; measure only), but specific failure modes for these 10 measures are not covered in the corpus.

## Notes

- All times come from `repairs/measurement-plan.md` (the "Time" line of each measure). The FIELD-* measures have no "Time" line, so no time is assigned to them and no total for all 24 is stated.
- Risk bands come from `repairs/measurement-plan.md` (the "Risk" line of each measure). The FIELD-* measures have no "Risk" line, so their risk band is "not stated".
- Safety reminders are taken only from `repairs/measurement-plan.md` "Before you touch anything" and from `repairs/replacements.md` section 8; no new safety advice is added.

All rights reserved.
