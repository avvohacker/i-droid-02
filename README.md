# i-droid-02

**i-Droid 01 is not dead.** This repository collects the complete documentation of the partwork humanoid that De Agostini and RoboTech sold around the world from 2005 to 2011 — and the plan to bring it back with modern tools.

- **Website:** [avvohacker.github.io/i-droid-02](https://avvohacker.github.io/i-droid-02/)
- **Documentation:** [docs/](docs/README.md)
- **License:** All Rights Reserved — see [LICENSE](LICENSE)

## What i-Droid 01 is

A humanoid robot sold as a newsstand partwork: 75 issues at €8.90 in Italy from 2005, with Linux on an ARM9, Bluetooth 2.0, a CMOS camera, voice recognition and nine distributed microcontrollers. Designed by RoboTech, an academic spin-off of the Sant'Anna School of Advanced Studies in Pisa, it sold in Italy, Japan, Poland, Spain, the Netherlands, Portugal, Belgium and Brazil — about 100,000 units in total.

## Documentation

| Document | Contents |
| --- | --- |
| [History](docs/01-history.md) | Origins, De Agostini, international editions, award, legacy |
| [Hardware](docs/02-hardware.md) | Specifications, degrees of freedom, sensors, power |
| [Electronics](docs/03-electronics.md) | Nine microcontrollers, buses, boards, components |
| [Software](docs/04-software.md) | Linux 2.4, three programming levels, voice, behaviours |
| [Restoration](docs/05-restoration.md) | Batteries, LiPo, power rails, common faults, checklist |
| [Modern software](docs/06-modern-software.md) | Windows/Android controller, IR, Bluetooth, limits |
| [Resources](docs/07-resources.md) | Sources, links, downloads, community material |
| [FAQ](docs/08-faq.md) | Common questions and disambiguation |
| [i-Droid 02](docs/09-i-droid-02.md) | Vision, roadmap and architecture of this project |

Every data point comes from primary sources — RoboTech's 2007–2009 technical slides, the De Agostini Japan archive, contemporary specialist press and owner reports — and is cited document by document. Where sources disagree, both values are reported.

## Repository layout

```
docs/     Markdown documentation
site/     static site (HTML/CSS/JS, no build step)
.github/  GitHub Pages deployment workflow
```

## Website and GitHub Pages

`site/` is a static site with no build dependencies. The workflow in `.github/workflows/pages.yml` publishes it on every push to `main`.

## Status

| Phase | Status |
| --- | --- |
| 0 · Documentation | ✅ complete (1 December 2026) |
| 1 · Inventory and teardown | ⏳ planned |
| 2 · Power | ⏳ planned |
| 3 · Communications | ⏳ planned |
| 4 · Modern bridge | ⏳ planned |
| 5 · Behaviours and AI | ⏳ planned |

Details in [docs/09-i-droid-02.md](docs/09-i-droid-02.md).

## Contributing

Photos, measurements, scans of the partwork, Bluetooth logs and restoration reports are all welcome. Open an issue or a pull request: the documentation is the product, and every verifiable data point counts.
