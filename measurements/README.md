# Measurements

This directory holds measurements taken on a real i-Droid 01 unit.

## Recording a measurement

When a measurement from `docs/measure.md` has been performed, append one entry to `measurements/values.yaml`. The schema is intentionally minimal and can be filled in by hand.

```yaml
- id: M1
  value: "0.3"
  unit: "ohm"
  date: "2026-12-06"
  instrument: "multimeter, continuity mode"
  conditions: "battery removed, switch off, room temperature"
```

Fields:

- `id`: the stable identifier printed in `docs/measure.md` (for example `M1` or `FIELD-hardware-modules-motherboard.md-42`).
- `value`: the measured value, as a string so that units and qualifiers are preserved.
- `unit`: the unit of the value.
- `date`: ISO 8601 date of the measurement.
- `instrument`: the instrument used.
- `conditions`: free text describing the state of the unit and the environment.

A gap in `docs/gaps.md` is marked `closed` automatically by `tools/build_gaps.py` when an entry with its identifier exists in this file. Do not write `closed` by hand.