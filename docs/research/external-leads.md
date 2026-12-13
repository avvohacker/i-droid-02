---
layout: default
title: External leads
---

# External leads

This page records public material found outside this repository that may help
close gaps in the i-Droid 01 firmware rewrite. Links and descriptions only.
Scans of third-party documents are not redistributed here; the repository
holds no copy of any external document.

## 1. Leads

| # | URL | What it is | What it might contain | Reachable today? | Cost status |
|---|-----|-----------|----------------------|-------------------|-------------|
| 1 | https://win.adrirobot.it/id_01/le_pagine_di_chiccow/Doc/Protocolli%20bluetooth%20e%20i2c.zip | ZIP archive (14,388 bytes) hosted on win.adrirobot.it, linked from the "Protocolli bluetooth e i2c" page. | The I2C protocol document and the Bluetooth protocol document for the robot. The CD3 page on the same site says the Manuals section "presents the documentation relative to the I2C protocol, used in data transmission between the various electronic boards of the robot" and the Bluetooth connections. This is the single most likely source of command codes and wire format. | Yes (HTTP 200, verified 2026-12-13) | Free |
| 2 | https://github.com/Palingenesis/I-Droid-01 | GitHub repository by Palingenesis (Tim Jackson, England). Programs written for the I-Droid 01 robot. GPL-3.0 licence. 23 commits. | PC and Android applications that control the robot over Bluetooth. The PC application sends commands to the robot; its source code may contain the command byte table or at least the command names used on the wire. | Yes (public repository) | Free (open source, GPL-3.0) |
| 3 | https://www.instructables.com/I-Droid-01-Is-Not-Dead-Yet-AKA-I-Qbot-01 | Instructables article by Palingenesis (2022). "I-Droid 01 Is Not Dead Yet." | States that "the robot did come with documentation on what commands it will respond to via Bluetooth." Links to a YouTube video (https://youtube.com/watch?v=UwblEIpiM28) showing the PC software. May contain screenshots of the command list. | Yes | Free |
| 4 | https://web.archive.org/web/2007/http://www.i-droid01.com | Archived version of the official i-droid01.com website on the Wayback Machine. | The official site hosted firmware updates, CD contents, manuals, and a forum. The forum may contain threads about command codes or wire format. The site is no longer live. | Yes (Wayback Machine has captures from 2007) | Free |
| 5 | https://didawiki.cli.di.unipi.it/lib/exe/fetch.php/pro/pro2009-d1-robotumanoide.pdf | University of Pisa lecture slides (2009) by RoboTech Srl. | Hardware architecture, software architecture, I2C manager, 9 threads, 84 voice commands. No command byte table. Confirms module list and bus speed. | Yes | Free (academic, university-hosted) |
| 6 | https://didawiki.cli.di.unipi.it/lib/exe/fetch.php/pro/pro2008/lezione_d.i_2008_-_esercitazione_robot_umanoide.pdf | University of Pisa lecture slides (2008) by RoboTech Srl. | Same as above, earlier version. Hardware and software architecture. No command byte table. | Yes | Free (academic) |
| 7 | https://win.adrirobot.it/id_01/CD/CD3/CD3.htm | Page describing the third programming CD-ROM (fascicolo 66). | States that the Manuals section of CD3 contains "the documentation relative to the I2C protocol, used in data transmission between the various electronic boards of the robot" and the Bluetooth connections, plus the Java library. | Yes | Free |
| 8 | https://win.adrirobot.it/id_01/software/id_01_sofware.htm | Software page on win.adrirobot.it. | Links to firmware update guide, PC Control guide, Mobile Control guide, and the Brain & Vision operating system. Mentions "Protocolli di comunicazione bluetooth e i2c" as a ZIP download. | Yes | Free |
| 9 | https://win.adrirobot.it/id_01/le_pagine_di_chiccow/Software.html | User-contributed page by "Chiccow" on win.adrirobot.it. | States that Java programming requires knowledge of the Bluetooth and I2C communication protocols, and links to the protocol ZIP. Also links to firmware update guide. | Yes | Free |
| 10 | https://win.adrirobot.it/id_01/istruzioni/Fascicolo_77-pagine_11-16.pdf | Fascicolo 77 (pp. 11-16). Java programming example. | Shows Java code using `protocol.connect()`, `protocol.setup(5000)`, `SerialJavaxCommProvider(portName, 9600)`. Confirms serial baud rate 9600. No command byte table. | Yes | Free |
| 11 | https://www.robotechsrl.com/ | RoboTech Srl company website (Pisa, Italy). | Company profile. I-Droid 01 sold ~100,000 units in 8 countries. Winner of EURON/EUnited Robotics Technology Transfer Award 2008. No technical protocol details. | Yes | Free |
| 12 | https://github.com/Palingenesis/PulseView-Decoder-I2C-ASCII | GitHub repository by Palingenesis. PulseView I2C decoder modified to show ASCII characters. | A tool for decoding I2C traffic in PulseView. Could be used to sniff the i-Droid bus. No command table included. | Yes | Free (open source) |
| 13 | https://www.youtube.com/watch?v=UwblEIpiM28 | YouTube video by Palingenesis showing PC software for I-Droid 01. | Visual demonstration of the PC control software. May show command names or buttons. | Yes | Free |
| 14 | https://github.com/idroid-project/openiBoot | GitHub repository. openiBoot for the iDroid project (iPhones). | Unrelated to the De Agostini robot. Different project. | Yes | Free (open source) |
| 15 | https://www.reddit.com/r/robotics/comments/1luvpm4/ | Reddit thread (2025): "Does anyone remember i-Droid 01 / i-QBot 01?" | Discussion. One commenter states the robot was "just a toy" and "you couldn't reprogram their main OS." No protocol details. | Yes | Free |

## 2. Verdict per lead

| # | Can it close a gap? | Verdict |
|---|---------------------|---------|
| 1 | **Yes, most likely.** The protocol ZIP is the strongest candidate. It was written by the robot's designers or by the publisher and is linked from the page that describes the I2C and Bluetooth protocols. If it contains a command table, it closes the command-frame gap directly. | **Pursue first.** |
| 2 | **Maybe.** The PC application sends commands over Bluetooth. If the source code contains a command-name-to-byte mapping, it closes the gap. If the application only uses the Java library (which wraps the protocol), the mapping may be hidden in a compiled JAR. | **Pursue second.** |
| 3 | **Unlikely to contain bytes, but useful.** The article says documentation exists but does not reproduce it. The YouTube video may show command names on screen. | **Low priority.** Watch the video for command names. |
| 4 | **Maybe.** The official forum may have threads about reverse engineering or command codes. The Wayback Machine captures may include the forum. | **Pursue third.** Search archived forum pages. |
| 5 | **No.** Confirms hardware architecture and module list. No command bytes. | **Already absorbed.** |
| 6 | **No.** Same as above. | **Already absorbed.** |
| 7 | **Indirectly.** Confirms that the I2C protocol document exists on CD3. Points to lead #1. | **Already absorbed.** |
| 8 | **Indirectly.** Links to the protocol ZIP and to firmware update guides. | **Already absorbed.** |
| 9 | **Indirectly.** Same as above. | **Already absorbed.** |
| 10 | **No.** Confirms baud rate 9600. Already known. | **Already absorbed.** |
| 11 | **No.** Company profile only. | **Not useful.** |
| 12 | **No.** A tool, not data. Could be used for sniffing. | **Useful tool, not a data source.** |
| 13 | **Maybe.** May show command names on screen. | **Low priority.** |
| 14 | **No.** Unrelated project (iPhone iDroid, not the robot). | **Not useful.** |
| 15 | **No.** No protocol details. | **Not useful.** |

## 3. Three leads most worth pursuing

### Lead 1: The protocol ZIP on win.adrirobot.it

**What it is:** A 14,388-byte ZIP file at
`https://win.adrirobot.it/id_01/le_pagine_di_chiccow/Doc/Protocolli%20bluetooth%20e%20i2c.zip`,
linked from the "Protocolli bluetooth e i2c" page. The CD3 page on the same
site confirms that the I2C protocol document is part of the Manuals section.

**What it would take to get it:** Download the ZIP file (free, no login
required), extract it, and read the I2C protocol document inside. If the
document contains a command table with byte values, the command-frame gap
closes. If it contains only a description of the bus format (addresses,
speed, frame structure) without specific command bytes, it narrows the gap
but does not close it.

**Risk:** The document may be in Italian. The repository rules require English
for repository content; source quotations in Italian are allowed but must be
marked as quotations. The document may be copyright-protected by De Agostini
or RoboTech; it must not be redistributed in the repository.

### Lead 2: The Palingenesis GitHub repository and PC application

**What it is:** A public GitHub repository (GPL-3.0) at
`https://github.com/Palingenesis/I-Droid-01` containing PC and Android
applications written to control the robot. The author (Tim Jackson, England)
also wrote an Instructables article and a blog post.

**What it would take to get it:** Clone or browse the repository. Look for
command-name-to-byte mappings in the PC application source (likely Java or
C++). If the application uses a compiled library, decompile the JAR and search
for byte constants. Contact the author (via GitHub or his blog at
timsblogplace.blogspot.com) and ask if he has the command table or sniffed
the bus.

**Risk:** The application may use the Java library provided by De Agostini,
which wraps the protocol and hides the bytes. The author may not have the raw
command table.

### Lead 3: The archived i-droid01.com forum

**What it is:** The official website (now offline) hosted a forum where users
discussed the robot. The Wayback Machine has captures from 2007 onward.

**What it would take to get it:** Search the Wayback Machine for forum threads
containing keywords like "I2C", "protocol", "command", "sniff", or "byte".
The CDX API can list archived URLs. Forum threads may contain user-contributed
reverse engineering or command tables.

**Risk:** The forum may not have been fully archived. Search may take time.
The forum content is in multiple languages (Italian, English, Dutch, etc.).

---

*Scans of third-party documents are not redistributed in this repository.
All external material referenced here remains the property of its respective
owners. Only links and descriptions are recorded.*