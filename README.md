# i-droid-02

i-Droid 02 brings De Agostini's i-Droid 01 build-it-yourself robot back to life. The project aims to restore the original hardware, document how it works, and explore new features using modern tools. This repository collects restoration notes, experiments, and practical fixes to help other i-Droid 01 owners get their robots working again.

## Status

Work in progress. The first milestone is a verified source bibliography and a hardware/software overview built only from sources we could check. See the project site for the current status and next steps:

- Project site: https://avvohacker.github.io/i-droid-02/
- Sources: [docs/sources.md](docs/sources.md)
- Status: [docs/status.md](docs/status.md)
- Health: [docs/health.md](docs/health.md)
- Next steps: [docs/next-steps.md](docs/next-steps.md)

## Documentation

- [Overview](docs/research/overview.md)
- [Hardware](docs/research/hardware.md)
- [Software](docs/research/software.md)
- [Components](docs/research/components.md)
- [Known issues](docs/research/known-issues.md)
- [Restoration notes](docs/research/restoration.md)

## License

All rights reserved. Third-party material remains under its own licence; see [docs/sources.md](docs/sources.md).

## Link health

`tools/check_links.py` checks every URL cited in `docs/` and writes `docs/link-health.md`. It is run by hand, not in CI on every push: a slow or flaky network must not block a commit. `--check` only re-renders the page from the committed cache (`docs/data/link-health.json`) and compares it to the file, without touching the network. Run `python3 tools/check_links.py` to refresh it. Run it again before every release.

`tools/check_source_drift.py` records a content fingerprint (SHA-256 of the extracted text) for every cited source in `docs/data/source-drift.json` and reports changes in `docs/source-drift.md`. It is also run by hand, not in CI; `--check` only re-renders from the committed cache. Run it before every release alongside the link check.

## Measurement form

`tools/build_measurement_form.py` generates `docs/measurement-form.md` from the protocol entries in `docs/measure.md` and the schema of `measurements/values.yaml`. Two steps: print the form, fill it in at the bench, then paste the completed YAML block into `measurements/values.yaml` and re-run the generator (together with `tools/build_measurements.py` and `tools/build_gaps.py`) to close the corresponding gap.

Measure-component links: add an entry to `measures/links.yaml` with the measure id, the exact component name from `docs/research/bom.md`, and the source where the link is established; validate with `python3 tools/check_measure_links.py`.

Measurement outcomes: every entry in `measurements/values.yaml` ends in one of three outcomes, validated by `python3 tools/check_measure_values.py`:
- `measured`: a value was obtained at the bench; requires `value` and `unit`.
- `not doable`: the measurement could not be performed; requires `reason`.
- `not needed`: the measurement is superseded by something else; requires `replaced_by`.
