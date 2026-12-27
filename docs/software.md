---
layout: default
title: Software
---

# Software

This page collects what the fascicoli say about the software supplied with I-Droid01, and separates it from what we can only infer or report from third parties. Source level is L1 (source [23]) unless marked otherwise.

## What the fascicoli say

- The first CD-ROM (fascicolo 30) contains, among other things, the control software for I-Droid01 for PC and mobile phone, a simulator of the robot's movements, assembly videos, technical manuals and datasheets, and a tutorial on programming basics using Logo [23] (fascicolo 30).
- The same CD contains the Java 2 Runtime Environment Standard Edition and Adobe Acrobat Reader, plus a link to download the most up-to-date Java version [23] (fascicolo 30, 31).
- The software section of the CD also contains an indicative list of mobile phones compatible with the control software; the list is not exhaustive and a phone not listed may still work [23] (fascicolo 30).
- The software can be installed from the CD's SOFTWARE menu or by running the installers directly from the `software` folder of the CD: `pc-setup.exe` for PC Control and `mobile-setup.exe` for Mobile Control [23] (fascicolo 31).
- I-Droid01 PC Control is written in Java and requires the Java Runtime to be active on the PC; it was built for Windows operating systems, with an "unsupported" version for Linux environments available in the `software` folder of the CD [23] (fascicolo 31).
- On Windows the installer creates a folder `I-Droid01/PC Control` under the programs folder, containing the help file (CHM format) and `uninstall.exe`, plus a Start menu shortcut; a typical installation is requested [23] (fascicolo 31).
- I-Droid01 Mobile Control is installed in two phases: first the software is copied to the PC, then the file `dea.robot.midlet.jar` is sent to the phone and installed there; both PC and phone need a Bluetooth device and must be paired [23] (fascicolo 31).
- The mobile control software requires a phone with Bluetooth supporting Java MIDP 2.0 and the JSR-82 Bluetooth API [23] (fascicolo 42).
- Alternatively, the mobile software can be installed directly on the phone by connecting to the WAP site `wap.i-droid01.com` [23] (fascicolo 31).
- The second CD-ROM (fascicolo 50) contains the Visual C-like Editor block programming environment, the operating system for the Brain & Vision module, updated versions of the PC and mobile control software with added functions (including video feedback after installing the B&V module and the CMOS camera), assembly videos and manuals [23] (fascicolo 50).
- The block programming environment translates programs built with graphic icons into C-like code, which the Brain & Vision module can understand and execute; programs can only be downloaded to the robot when the B&V module is installed and running its operating system [23] (fascicolo 50).
- The operating system of the Brain & Vision module is Linux-based, specifically Linux kernel 2.4 with specific extensions and ad-hoc modifications [23] (fascicolo 14).
- The diagnostic menu of the robot shows the firmware version installed on each module (Head, Voice, Motherboard, Brain, Base, Arms, Bluetooth); the Voice module's voice recognition can be switched on and off from that menu [23] (fascicolo 54).
- The control software connects to the robot over Bluetooth (class 2 device, roughly thirty metres in open field, affected by obstacles and interference) [23] (fascicolo 14, 42).
- The backpack of the completed robot provides access to RS232 and USB ports [23] (fascicolo 75).
- Voice recognition is performed on board by the Voice module: it is speaker-independent, and a biometric password can be set so the robot stops responding to other users until reactivated by the person who set it [23] (fascicolo 14). It does not depend on the PC.
- The IR universal remote control mentioned in fascicolo 75 is an optional expansion, not part of the supplied software, and would need its own control system [23] (fascicolo 75).

## What the fascicoli do not say

- No licence or terms of use for the supplied software is stated in the fascicoli.
- No system requirements beyond Windows (and an unsupported Linux version) and Java Runtime are stated; no minimum CPU, RAM or disk space is given.
- No update or patch procedure for the PC or mobile software is described.
- No procedure for installing or updating the firmware of the modules is described beyond installing the operating system on the B&V module.
- No direct download location for the software is given other than the WAP site `wap.i-droid01.com` for the mobile software.

## Running it today (our assessment)

This section is our own assessment, not a statement from the fascicoli. Where it draws on community reports it is marked level L4. Nothing in this section has been tested by us, because we do not have the robot or the original media.

- The PC software is a Java application from 2006 aimed at Windows; running it on a modern machine means providing a compatible Java Runtime and a Bluetooth adapter, and the original CD-ROM or its files. We have not tested this.
- The mobile software targets phones with Java MIDP 2.0 and JSR-82, a combination that is effectively unavailable on current phones; running it today would require an old compatible handset. We have not tested this.
- The Linux version shipped on the CD is marked "unsupported" by the fascicoli; we do not know whether it runs on any current distribution.
- The second CD adds the block programming environment and the B&V operating system; the same hardware and media constraints apply.
- Community replacement software exists (level L4): Palingenesis published PC and Android control software, plus IR remote control support, under GPL-3.0, but the repository we retrieved contains compiled binaries only, with no visible source code [15][16]. We have not tested it.
- A practical path today is to keep the original media, run the PC software in a period-correct Windows environment or virtual machine, and use a compatible Bluetooth adapter; for the phone side, an old compatible handset or the community software may be the only options. This is our assessment, not a verified procedure.

We also wrote our own small Java control tool in `control/pc`. It is not the original De Agostini software, and its safety on real hardware is untested. See [PC control (Java)](software/control-pc.html) for what it does today, how to run it, and what has not been tried on a real robot.

## Compatibility

See [software/compatibility.md](software/compatibility.html).
