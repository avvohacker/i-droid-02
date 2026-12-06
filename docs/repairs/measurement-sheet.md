---
layout: default
title: Measurement sheet
---

# Measurement sheet

Copy this table for each unit tested. Fill it in by hand or paste it into a spreadsheet; the completed sheet can be added to the repository as a new file under `docs/repairs/measurements/`.

| Date | Unit | Measure ID | Description | Value read | Instrument | Conditions | Notes |
| --- | --- | --- | --- | --- | --- | --- | --- |
|  |  | M1 | Pouch connector continuity |  |  | Battery removed |  |
|  |  | M2 | Bus voltages at rest |  |  | Powered, idle |  |
|  |  | M3 | Bus voltages under load |  |  |  |  |
|  |  | M4 | Bus clock presence and frequency |  |  |  |  |
|  |  | M5 | Bus data activity |  |  |  |  |
|  |  | M6 | I2C address scan |  |  |  |  |
|  |  | M7 | Voice to bus correlation |  |  |  |  |
|  |  | M8 | Base wheel motor current |  |  |  |  |
|  |  | M9 | Arm motor current |  |  |  |  |
|  |  | M10 | Head motor current |  |  |  |  |
|  |  | M11 | Encoder signal levels |  |  |  |  |
|  |  | M12 | Touch to motion correlation |  |  |  |  |
|  |  | M13 | Camera supply voltage |  |  |  |  |
|  |  | M14 | Camera data activity |  |  |  |  |

## Fields

- Date: ISO date (YYYY-MM-DD).
- Unit: serial or owner identifier of the robot tested.
- Measure ID: one of M1 to M14 from [measurement-plan.md](measurement-plan.html).
- Value read: number with unit, or "none observed".
- Instrument: model and range used.
- Conditions: battery type and charge state, switch position, software state, mechanical load.
- Notes: anything unexpected, including photographs taken.