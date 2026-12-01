# i-Droid 01 Documentation

Part of the **i-Droid 02** project.

This is the reference documentation for the **i-Droid 01** robot — known in some markets as the **i-Qbot 01** or **ID-01**, and in Japan as the build featured in *Weekly My Robot*. It covers how it was born, how it works inside, how it is programmed, and how to bring it back to life almost twenty years later.

## Index

1. [History](01-history.md) — RoboTech, De Agostini, the international markets and editions, the European award, the legacy.
2. [Hardware](02-hardware.md) — chassis, degrees of freedom, sensors, vision, power.
3. [Electronics](03-electronics.md) — the nine microcontrollers, the I2C bus, the boards, the components.
4. [Software](04-software.md) — Linux 2.4 on ARM9, the three programming levels, voice, behaviours.
5. [Restoration](05-restoration.md) — batteries, power supplies, common faults, step-by-step procedure.
6. [Modern software](06-modern-software.md) — the 2022 tools, Bluetooth, Android, limits and alternatives.
7. [Resources](07-resources.md) — primary sources, links, downloads, community.
8. [FAQ](08-faq.md) — common questions, look-alikes, myths.
9. [i-Droid 02](09-i-droid-02.md) — the roadmap of this repository.

## Quick reference

| | |
| --- | --- |
| **Name** | i-Droid 01 (IT, PL), i-Qbot 01 (NL), ID-01 (JP); local names for ES, PT, BE and BR are not documented |
| **Publisher** | De Agostini |
| **Designer** | RoboTech srl, a spin-off of the Sant'Anna School of Advanced Studies in Pisa |
| **Year** | 2005 (Italy), 2006–2008 (documented launch months) |
| **Format** | Partwork, 75 issues at €8.90 in Italy |
| **Units** | about 100,000 (2005–2011) |
| **Complete robot cost** | about €660 in Italy, over 75 weeks |
| **Brain** | Freescale ARM9 at 150 MHz, Linux 2.4, 16 MB RAM / 16 MB flash |
| **Control** | 9 distributed microcontrollers on an I2C bus |
| **Mobility** | 2 driven wheels with encoders + passive rear wheel, 30 cm/s |
| **Sensors** | 4 microphones, 3 ultrasonic, 2 IR, touch, temperature, 7 encoders |
| **Vision** | CMOS 0.3 MP, 640×480 max, 160×120 typical |
| **Voice** | 84 speaker-independent commands, 220 phrases, 6 languages |
| **Radio** | Bluetooth 2.0 (National LMX9830) |
| **Power** | 8× AA, 4.5 V logic / 7.5 V motors, about 4 hours |
| **Mass** | about 2 kg (RoboTech) / 3 kg (Polish press) |
| **Height** | about 41 cm (Polish press) |

## Method and reliability

The documentation prioritises **primary sources**:

- RoboTech's technical slides presented at the Robotic Perception course of the Sant'Anna School of Advanced Studies (2007, 2008, 2009), archived on didawiki;
- the official De Agostini Japan archive;
- RoboTech's 2015 institutional presentation;
- contemporary specialist press (Robotyka.pl, 2006);
- owner reports (Instructables 2022, Reddit 2025, Digital Playground 2009).

Where sources disagree, the data is not silently normalised: both versions are reported with their source. Known examples:

- **number of assembly phases:** 9 according to adrirobot.it, 8 according to Elettronica Open Source;
- **mass:** 2 kg in the RoboTech slides, 3 kg in the Polish press;
- **brain clock:** 150 MHz in the slides, 200 MHz in the Polish press;
- **batteries:** 8× AA in one slide, "8 AAA" in another slide from the same period.

## Disclaimer

This is an independent documentation project. It is not affiliated with De Agostini or RoboTech. Restoration procedures — especially the use of LiPo batteries — carry risk and must be performed by competent people at their own responsibility. See [LICENSE](../LICENSE).
