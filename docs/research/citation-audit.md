---
layout: default
title: Citation audit
---

# Citation audit of the hardware (fascicolo-derived) pages


Measures on this page: 56 with source (fonte), 8 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Scope: the nine Markdown pages under `docs/hardware/` (`power.md` and `modules/*.md`), which carry the robot facts taken from the fascicoli. JSON cards under `docs/data/fascicoli/`, the bill of materials and the index pages are not in this audit.

## Summary

| File | Statements | Carry a page | Component names | Carry Italian original |
|---|---:|---:|---:|---:|
| hardware/modules/arms-controller.md | 10 | 2 | 2 | 0 |
| hardware/modules/base-controller.md | 11 | 1 | 2 | 0 |
| hardware/modules/bluetooth.md | 13 | 6 | 1 | 0 |
| hardware/modules/brain-and-vision.md | 18 | 7 | 2 | 0 |
| hardware/modules/head-controller.md | 16 | 4 | 2 | 0 |
| hardware/modules/index.md | 4 | 0 | 13 | 0 |
| hardware/modules/motherboard.md | 12 | 3 | 2 | 0 |
| hardware/modules/voice.md | 14 | 5 | 1 | 0 |
| hardware/power.md | 21 | 0 | 0 | 0 |
| **Total** | **119** | **28** | **25** | **0** |

## Statements without a page

- `hardware/modules/arms-controller.md` (line 17): - Manages the arm motors and their optical encoders [23] (fascicolo 14).
- `hardware/modules/arms-controller.md` (line 18): - Controls the temperature sensor, the position lights, any tools connected to the arms, and all general-purpose inputs and outputs available on the breadboard mounted above the pouch (marsupio) of I-Droid01 [23] (fascicolo 14).
- `hardware/modules/arms-controller.md` (line 22): - Microcontroller: 8-bit, 8 KB [fonte](../measures.json#F14-001) Flash, 1 KB [fonte](../measures.json#F14-002) RAM [23] (fascicolo 14).
- `hardware/modules/arms-controller.md` (line 28): - Freescale MC68HC908AP8 microcontroller. Function: 8-bit MCU with 8 KB [fonte](../measures.json#F14-001) flash and 20 MHz senza fonte clock (slide); manages arm motors and optical encoders, the temperature sensor, position lights, arm tools and breadboard GPIO (function stated in fascicolo 14, level L1). Datasheet: public, NXP MC68HC908AP family Rev. 4 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC68HC908AP64.pdf; official product page http://web.archive.org/web/20260717110705/https://www.nxp.com/products/HC08AP (archived), HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20240915180858/https://www.nxp.com/docs/en/data-sheet/MC68HC908AP64.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: 5 V [fonte](../measures.json#MC68HC908AP64-001) I/O, on-chip voltage regulator with 100 nF [fonte](../measures.json#MC68HC908AP64-003) bypass, crystal oscillator. Status: legacy 8-bit MCU. Functional substitute criterion: 8-bit (or better) MCU with at least 8 KB [fonte](../measures.json#F14-001) flash, 1 KB [fonte](../measures.json#F14-002) RAM, timers for motor and encoder capture, and an ADC for the temperature sensor; verify 5 V [fonte](../measures.json#MC68HC908AP64-001) I/O and clock.
- `hardware/modules/arms-controller.md` (line 29): - National Semiconductor / Texas Instruments LM35 temperature sensor. Function: temperature sensor managed by the Arms controller (fascicolo 14, level L1; part number from level L2). Datasheet: public, TI LM35 (https://www.ti.com/lit/ds/symlink/lm35.pdf). Restoration data: analog output 10 mV [fonte](../measures.json#LM35-001) per degree C, 4-30 V [fonte](../measures.json#LM35-002) supply, -55 to +150 C [fonte](../measures.json#LM35-004) range, under 60 uA [fonte](../measures.json#LM35-003) drain. Status: active (TI lists it as production data). Functional substitute criterion: analog temperature sensor with a documented transfer function and a supply range compatible with the module; verify calibration and self-heating.
- `hardware/modules/arms-controller.md` (line 43): - The breadboard it manages is mounted above the pouch (marsupio) of I-Droid01 [23] (fascicolo 14). The mounting position of the Arms controller board itself is not stated in the fascicoli.
- `hardware/modules/arms-controller.md` (line 47): - Connected to the arm motors and their optical encoders, the temperature sensor, the position lights, any tools connected to the arms, and the general-purpose I/O on the breadboard [23] (fascicolo 14).
- `hardware/modules/arms-controller.md` (line 48): - Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].
- `hardware/modules/base-controller.md` (line 17): - Manages the two wheel motors and their optical encoders [23] (fascicolo 14).
- `hardware/modules/base-controller.md` (line 18): - Manages the motor that allows the robot to "stand up and sit down" [23] (fascicolo 14).
- `hardware/modules/base-controller.md` (line 19): - Directly supervises the five ultrasonic sensors (two transmitters and three receivers) that let I-Droid01 "see" obstacles around it; the information from the sensors is made available on the communication bus [23] (fascicolo 14).
- `hardware/modules/base-controller.md` (line 23): - Microcontroller: 8-bit, 16 KB [fonte](../measures.json#F14-009) Flash, 1 KB [fonte](../measures.json#F14-002) RAM [23] (fascicolo 14).
- `hardware/modules/base-controller.md` (line 29): - Freescale MC9S08GT16 microcontroller. Function: 8-bit MCU with 16 KB [fonte](../measures.json#F14-009) flash and 40 MHz [fonte](../measures.json#MC9S08GB60-003) clock (slide); manages the two wheel motors and their optical encoders, the sit/stand motor, and the five ultrasonic sensors (function stated in fascicolo 14, level L1). Datasheet: public, NXP MC9S08GB/GT Rev. 2.3 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC9S08GB60.pdf; official product page link retired, source not reachable at 2026-12-08, HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20260905083136/https://www.nxp.com/docs/en/data-sheet/MC9S08GB60.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: HCS08 core, 1.8-3.6 V [fonte](../measures.json#MC9S08GB60-001) I/O (per datasheet VDD range), -40 to +85 C [fonte](../measures.json#LMX9830-005). Status: legacy HCS08. Functional substitute criterion: 8-bit (or better) MCU with at least 16 KB [fonte](../measures.json#F14-009) flash, timers and an ADC; verify 1.8-3.6 V [fonte](../measures.json#MC9S08GB60-001) I/O and clock.
- `hardware/modules/base-controller.md` (line 30): - ChinaSound CUR10G1A-40 (receiver) and CUT10G1A-40 (transmitter) ultrasonic sensors. Function: five 40 kHz senza fonte ultrasonic sensors, two transmitters and three receivers, for obstacle detection (fascicolo 14, level L1; part numbers from level L2). No public datasheet found in this search. Status: unknown; treat as obsolete. Restoration data from the slides: 9.9 x 6.0 mm, 260-1000 mm senza fonte range, 55 degree beam, 40 kHz senza fonte. Functional substitute criterion: 40 kHz senza fonte ultrasonic transducer pair with a matching range and beam, compatible with the 40 kHz senza fonte drive circuit; verify acoustic and electrical compatibility.
- `hardware/modules/base-controller.md` (line 38): - Not stated in the fascicoli [23].
- `hardware/modules/base-controller.md` (line 42): - Connected to the wheel motors and their optical encoders, the sit/stand motor, and the five ultrasonic sensors [23] (fascicolo 14).
- `hardware/modules/base-controller.md` (line 43): - Information from the sensors is made available on the communication bus [23] (fascicolo 14).
- `hardware/modules/base-controller.md` (line 44): - Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].
- `hardware/modules/bluetooth.md` (line 17): - Allows the robot to communicate wirelessly with devices such as mobile phones, PDAs and compatible personal computers [23] (fascicolo 14).
- `hardware/modules/bluetooth.md` (line 18): - The core of the module is a chip compatible with the "Bluetooth 1.2 Core Specification" [23] (fascicolo 14).
- `hardware/modules/bluetooth.md` (line 19): - It is a class 2 device, that is, an intermediate power class [23] (fascicolo 14).
- `hardware/modules/bluetooth.md` (line 20): - In practice, a link between two class 2 devices in open field can be established at a distance of about thirty metres; the actual range and link quality depend on obstacles, electromagnetic interference and the counterpart device [23] (fascicolo 14).
- `hardware/modules/bluetooth.md` (line 24): - Not stated in the fascicoli beyond the compatibility and class information above [23].
- `hardware/modules/bluetooth.md` (line 47): - Not stated in the fascicoli [23].
- `hardware/modules/bluetooth.md` (line 51): - Not stated in the fascicoli [23]. The module's interface to the rest of the robot is not described in the fascicoli we read [23].
- `hardware/modules/brain-and-vision.md` (line 17): - Described as the most "powerful" module in the robot [23] (fascicolo 14).
- `hardware/modules/brain-and-vision.md` (line 18): - Manages the behaviour of I-Droid and its "emotional system", through a software neural network that evolves over time based on the sensory inputs received; changes in the neural network change the robot's mood and therefore its behaviour [23] (fascicolo 14).
- `hardware/modules/brain-and-vision.md` (line 19): - Directly connected to the CMOS camera, from which it receives and processes images "seen" by the robot, and can recognise the presence and movement of faces, hands or other coloured objects [23] (fascicolo 14).
- `hardware/modules/brain-and-vision.md` (line 20): - Necessary for advanced programming of the robot [23] (fascicolo 14).
- `hardware/modules/brain-and-vision.md` (line 25): - Operating system: embedded Linux, in particular Linux kernel 2.4 with specific extensions and some ad-hoc modifications [23] (fascicolo 14).
- `hardware/modules/brain-and-vision.md` (line 26): - Camera: CMOS (the fascicolo does not state the part number; the Sino-Pro SP2030x part number comes from level L2 [2][3]).
- `hardware/modules/brain-and-vision.md` (line 32): - Freescale MC9328MXL (i.MXL) applications processor. Function: main processor of the Brain & Vision module (slide: "Freescale MC9328MXL 150 MHz [fonte](../measures.json#F14-006), 16 MB [fonte](../measures.json#F14-007) Flash, 16 MB [fonte](../measures.json#F14-007) SDRAM"; fascicolo 14 describes the module's behaviour but not the part number). Datasheet: public, NXP/Freescale MC9328MXL data sheet Rev. 8 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC9328MXL.pdf; official product page link retired, source not reachable at 2026-12-08, HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20250210100659/https://www.nxp.com/docs/en/data-sheet/MC9328MXL.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: ARM920T core up to 200 MHz [fonte](../measures.json#MC9328MXL-001), core voltage 1.7-1.9 V [fonte](../measures.json#MC9328MXL-002), I/O voltage 1.7-3.3 V [fonte](../measures.json#MC9328MXL-003), 225/256 MAPBGA. Status: obsolete. No direct replacement stated in the slides; functional substitute criterion is an ARM-class applications processor with SDRAM and flash, an LCD controller and a camera interface, plus a Linux 2.4 board support package.
- `hardware/modules/brain-and-vision.md` (line 33): - CMOS image sensor: the slides name two designations, Sino-Pro SP2030x (2008 lecture) and Pixel Plus P02030NC (2009 lecture). Function: camera for the Brain & Vision module; function not stated in the slides beyond "CMOS camera". Public brief datasheet found for the Pixel Plus P02030NC designation: Pixelplus PO2030N, 1/4.5 inch [fonte](../measures.json#PO2030N-001) VGA single-chip CMOS image sensor, 640x480, 9-page brief (mirror: https://win.adrirobot.it/id_01/moduli/camera_cmos/PO2030_B.pdf; original Pixelplus product pages not located). For the Sino-Pro SP2030x designation no public datasheet was found in this search. Status: unknown; treat as obsolete VGA CMOS sensor. Functional substitute criterion: VGA CMOS sensor with parallel digital output compatible with the i.MXL video port and 2.5-3.3 V senza fonte I/O; verify pinout and clock before use.
- `hardware/modules/brain-and-vision.md` (line 51): - Not stated in the fascicoli [23].
- `hardware/modules/brain-and-vision.md` (line 55): - Directly connected to the CMOS camera [23] (fascicolo 14).
- `hardware/modules/brain-and-vision.md` (line 56): - Other connections, power supply voltage and signal levels: not stated in the fascicoli [23].
- `hardware/modules/head-controller.md` (line 17): - Processes the signals from three microphones placed inside the "eyes" and in the rear of the head, to determine the direction of a sound [23] (fascicolo 14).
- `hardware/modules/head-controller.md` (line 18): - Manages both degrees of mobility of the head: pan (left/right rotation) and tilt (up/down rotation) [23] (fascicolo 14).
- `hardware/modules/head-controller.md` (line 19): - Uses the optical encoders connected to the two head motors to coordinate head movement and reach the desired position at any time [23] (fascicolo 14).
- `hardware/modules/head-controller.md` (line 20): - Receives the touch sensor on the top of the head and forwards the information to all other modules over the bus, in particular to the Brain & Vision module, which implements the neural network that manages the robot's "personality" [23] (fascicolo 14).
- `hardware/modules/head-controller.md` (line 21): - Controls all coloured LEDs of the "eyes" and "ears", making them usable by all other modules connected to the bus [23] (fascicolo 14).
- `hardware/modules/head-controller.md` (line 25): - Microcontroller: 8-bit, 8 KB [fonte](../measures.json#F14-001) Flash, 1 KB [fonte](../measures.json#F14-002) RAM [23] (fascicolo 14).
- `hardware/modules/head-controller.md` (line 31): - Freescale MC68HC908AP8 microcontroller. Function: 8-bit MCU with 8 KB [fonte](../measures.json#F14-001) flash and 20 MHz senza fonte clock (slide); processes the three microphone signals for sound direction, manages pan and tilt motors and their encoders, the touch sensor, and the eye and ear LEDs (function stated in fascicolo 14, level L1). Datasheet: public, NXP MC68HC908AP family Rev. 4 (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC68HC908AP64.pdf; official product page http://web.archive.org/web/20260717110705/https://www.nxp.com/products/HC08AP (archived), HTTP 200, product page, no datasheet link; original URL http://web.archive.org/web/20240915180858/https://www.nxp.com/docs/en/data-sheet/MC68HC908AP64.pdf (archived) returned HTTP 404 on 2026-12-07). Restoration data: 5 V [fonte](../measures.json#MC68HC908AP64-001) I/O, on-chip regulator with 100 nF [fonte](../measures.json#MC68HC908AP64-003) bypass. Status: legacy 8-bit MCU. Functional substitute criterion: as for the Arms controller.
- `hardware/modules/head-controller.md` (line 32): - Vishay TSAL7600 infrared emitter and TSOP32238 infrared receiver. Function: not stated in the slides (listed among the sensors without a module assignment). Datasheet: TSAL7600 public but obsolete (Vishay, Rev. 1.9, mirror: https://media.digikey.com/pdf/Data%20Sheets/Vishay%20Semiconductors/TSAL7600.pdf; original URL http://web.archive.org/web/20170807105027/http://www.vishay.com/docs/81015/tsal7600.pdf (archived) returned HTTP 404 on 2026-12-07); TSOP32238 public (Vishay, https://www.vishay.com/docs/82489/tsop322.pdf). Restoration data: TSAL7600 is a 940 nm [fonte](../measures.json#TSAL6400-001) GaAlAs IR LED, 100 mA [fonte](../measures.json#TSAL6400-003) forward current, 5 V [fonte](../measures.json#MC68HC908AP64-001) reverse, T-1 3/4 package; TSOP32238 is a 38 kHz [fonte](../measures.json#TSOP32238-004) IR receiver module, 6.0 x 6.95 x 5.6 mm [fonte](../measures.json#TSOP32238-003) [fonte](../measures.json#F02-001). Status: TSAL7600 obsolete, available substitutes such as TSAL6400; TSOP32238 current. Functional substitute criterion: 940 nm [fonte](../measures.json#TSAL6400-001) IR emitter with similar radiant intensity and forward current, and a 38 kHz [fonte](../measures.json#TSOP32238-004) IR receiver module with matching pinout and supply voltage.
- `hardware/modules/head-controller.md` (line 43): - Not stated in the fascicoli. The module is called the head controller, but its physical mounting position is not described [23].
- `hardware/modules/head-controller.md` (line 47): - Connected to the other modules through the communication bus [23] (fascicolo 14).
- `hardware/modules/head-controller.md` (line 48): - Connected to the three microphones, the two head motors and their optical encoders, the touch sensor, and the "eye" and "ear" LEDs [23] (fascicolo 14).
- `hardware/modules/head-controller.md` (line 49): - Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].
- `hardware/modules/index.md` (line 30): - Derived summary: components identified per module: Brain & Vision 2, Bluetooth 1, Voice 1, Arms controller 2, Base controller 2, Head controller 3, Motherboard 2 (13 component-module pairs in total).
- `hardware/modules/index.md` (line 31): - Derived summary: components with a public datasheet found: 10 of 13.
- `hardware/modules/index.md` (line 32): - Derived summary: components with no public datasheet found in this search: 2 (CMOS image sensor designations Sino-Pro SP2030x / Pixel Plus P02030NC; ultrasonic pair CUR10G1A-40 / CUT10G1A-40 by ChinaSound).
- `hardware/modules/index.md` (line 33): - Derived summary: components explicitly obsolete: 2 (TSAL7600, RSC-4128). The MCUs are legacy devices whose production status was not verified here; the LM35 and TSOP32238 are current parts.
- `hardware/modules/motherboard.md` (line 17): - Supplies the correct voltage to all other modules; this is the origin of its name [23] (fascicolo 14).
- `hardware/modules/motherboard.md` (line 18): - Monitors the battery voltage of both the motor batteries and the electronics batteries, and makes that information available over the communication bus [23] (fascicolo 14).
- `hardware/modules/motherboard.md` (line 19): - Manages the alphanumeric display and the three-button keypad on the front of the robot's body [23] (fascicolo 14).
- `hardware/modules/motherboard.md` (line 23): - Microcontroller: 8-bit, 8 KB [fonte](../measures.json#F14-001) Flash, 1 KB [fonte](../measures.json#F14-002) RAM [23] (fascicolo 14).
- `hardware/modules/motherboard.md` (line 30): - Xiamen Ocular GDM1602H 16x2 character LCD module. Function: alphanumeric display on the robot body (fascicolo 14, level L1; part number from level L2). Public datasheet found: Xiamen Ocular GDM1602H, 16x2 character LCD module, 1 page (mirror: http://www.xmocular.com/Upload/CMpdf/GDM1602H-01010919900.pdf; manufacturer index http://www.xmocular.com/datasheet.aspx?page=5, HTTP 200 on 2026-12-07). Status: unknown; treat as a generic 16x2 module. Functional substitute criterion: 16x2 character LCD with an HD44780-compatible interface and matching pinout and supply voltage; verify before replacement.
- `hardware/modules/motherboard.md` (line 39): - Not stated in the fascicoli. The module is described as the central power and monitoring board, but its physical mounting position is not given [23].
- `hardware/modules/motherboard.md` (line 43): - Connected to all other modules over the communication bus [23] (fascicolo 14).
- `hardware/modules/motherboard.md` (line 44): - Connected to the battery packs, the display and the keypad [23] (fascicolo 14).
- `hardware/modules/motherboard.md` (line 45): - Power supply voltage, pinout and signal levels: not stated in the fascicoli [23].
- `hardware/modules/voice.md` (line 17): - Responsible for voice recognition, speech synthesis, and recording and playback of sound messages [23] (fascicolo 14).
- `hardware/modules/voice.md` (line 18): - Voice recognition is speaker-independent: the robot can be commanded by any person [23] (fascicolo 14).
- `hardware/modules/voice.md` (line 19): - A biometric password can be configured and activated so that the robot no longer responds to "stranger" users until it is reactivated by the person who configured the password; this process is called speaker verification [23] (fascicolo 14).
- `hardware/modules/voice.md` (line 20): - Its functions are available to the other modules through the communication bus [23] (fascicolo 14).
- `hardware/modules/voice.md` (line 24): - Based on a microcontroller specific to voice applications and an external 1 MB [fonte](../measures.json#F14-005) Flash memory [23] (fascicolo 14).
- `hardware/modules/voice.md` (line 30): - Sensory RSC-4128 speech-recognition processor. Function: 8-bit mixed-signal speech processor used for speaker-independent recognition, synthesis, recording and playback; the slides state "Voice: Sensory RSC-4128, 1 MB [fonte](../measures.json#F14-005) Flash Simultaneous R/W". The device is described in the third-party archive listing only as a speech-recognition processor; the peripheral and electrical details below are recorded from the 49-page datasheet saved in this repository. Datasheet: public, Sensory RSC-4128 data sheet (P/N 80-0206-J), saved as sources/rsc4128.pdf. Restoration data: VDD 2.4-3.6 V [fonte](../measures.json#RSC4128-001), 12 mA [fonte](../measures.json#RSC4128-002) typical at 3 V [fonte](../measures.json#F06-004), sleep under 20 uA [fonte](../measures.json#RSC4128-003), 14.32 MHz [fonte](../measures.json#RSC4128-004) system clock from a 3.58 MHz [fonte](../measures.json#RSC4128-005) crystal. Status: obsolete (device from the 2005 era). Functional substitute criterion: embedded speech-recognition MCU or a host MCU with an audio codec, microphone preamp and enough flash for the vocabulary; verify firmware availability and timing.
- `hardware/modules/voice.md` (line 47): - Not stated in the fascicoli [23].
- `hardware/modules/voice.md` (line 51): - Connected to the other modules through the communication bus [23] (fascicolo 14).
- `hardware/modules/voice.md` (line 52): - Microphone and speaker connections: the fascicoli name a microphone for the Voice module (issue 27) and a speaker (issue 25), but pinout and signal levels are not stated [23].
- `hardware/power.md` (line 17): - The final battery compartment holds eight cells [23] (fascicolo 14).
- `hardware/power.md` (line 18): - Fascicolo 14 states that the compartment "dovrà contenere otto pile di tipo AA" (must contain eight AA cells) [23].
- `hardware/power.md` (line 19): - Fascicolo 13 lists a "Vano definitivo per otto batterie" without stating the cell size [23].
- `hardware/power.md` (line 20): - The cells are split into two groups: three cells and five cells, feeding different voltage rails [23] (fascicolo 23).
- `hardware/power.md` (line 24): - For disposable AA cells, the group of three cells should provide about 4.5 V [fonte](../measures.json#F23-002) and the group of five cells about 7.5 V [fonte](../measures.json#F23-003) [23] (fascicolo 23).
- `hardware/power.md` (line 25): - For rechargeable cells the voltages are lower: about 3.6 V [fonte](../measures.json#F23-004) and 6 V [fonte](../measures.json#F23-005) respectively [23] (fascicolo 23).
- `hardware/power.md` (line 26): - The three-pin connector on the pouch (marsupio), viewed left to right starting from the pin nearest the "ON" marking of the general switch, has: pin 1 ground, pin 2 about 4.5 V [fonte](../measures.json#F23-002), pin 3 about 7.5 V [fonte](../measures.json#F23-003) (disposable AA cells) [23] (fascicolo 23).
- `hardware/power.md` (line 27): - The power cable from the pouch to the head carries power to the Sound Follower board [23] (fascicolo 23).
- `hardware/power.md` (line 31): - A general switch (interruttore generale) is located on the pouch [23] (fascicolo 23).
- `hardware/power.md` (line 32): - The pouch carries connectors for the battery charger [23] (fascicolo 13).
- `hardware/power.md` (line 33): - The charger is to be used only if rechargeable batteries are used [23] (fascicolo 11).
- `hardware/power.md` (line 34): - Fascicolo 11 describes a charger connector and the pouch connections for the charger cable [23].
- `hardware/power.md` (line 38): - A tester (multimeter) can be used to check the voltage of the battery compartment and of the pouch connector [23] (fascicolo 23).
- `hardware/power.md` (line 39): - The battery compartment has three metal plates: one ground, one grouping three cells, one grouping the remaining five [23] (fascicolo 23).
- `hardware/power.md` (line 43): - Cell chemistry (alkaline, NiMH, NiCd, LiPo) is not stated in the fascicoli. Level L2 (RoboTech slides [2][3]) gives 8 AAA cells, which disagreed with level L1 on the cell size; the disagreement is resolved in favour of AA by direct owner observation (L0, source [24]). Level L2's value is retained as RoboTech's data. Cell chemistry remains unstated.
- `hardware/power.md` (line 44): - No regulator, converter or protection circuit is described in the fascicoli beyond the pouch connector [23].
- `hardware/power.md` (line 45): - No charging current, charging time or charger specification is given [23].
- `hardware/power.md` (line 46): - No power consumption or autonomy figure is given at level L1. Level L2 gives about 4 hours autonomy [2][3].
- `hardware/power.md` (line 52): - Identified power-related component: none beyond the battery pack, the general switch and the pouch connectors described above [23].
- `hardware/power.md` (line 53): - No public datasheet is applicable: no part number is given for any power component in the slides or in the fascicoli we read [2][3][23].
- `hardware/power.md` (line 57): - Cell size disagreement: level L1 says AA cells [23]; level L2 says AAA cells [2][3]; resolved in favour of AA by direct owner observation (L0, source [24]). See [methodology.md](../methodology.html).

## Names without the Italian original

- `hardware/modules/arms-controller.md` (line 28): Freescale MC68HC908AP8 microcontroller.
- `hardware/modules/arms-controller.md` (line 29): National Semiconductor / Texas Instruments LM35 temperature sensor.
- `hardware/modules/base-controller.md` (line 29): Freescale MC9S08GT16 microcontroller.
- `hardware/modules/base-controller.md` (line 30): ChinaSound CUR10G1A-40 (receiver) and CUT10G1A-40 (transmitter) ultrasonic sensors.
- `hardware/modules/bluetooth.md` (line 30): National Semiconductor / Texas Instruments LMX9830 Bluetooth serial-port module.
- `hardware/modules/brain-and-vision.md` (line 32): Freescale MC9328MXL (i.MXL) applications processor.
- `hardware/modules/brain-and-vision.md` (line 33): CMOS image sensor: the slides name two designations, Sino-Pro SP2030x (2008 lecture) and Pixel Plus P02030NC (2009 lecture).
- `hardware/modules/head-controller.md` (line 31): Freescale MC68HC908AP8 microcontroller.
- `hardware/modules/head-controller.md` (line 32): Vishay TSAL7600 infrared emitter and TSOP32238 infrared receiver.
- `hardware/modules/index.md` (line 14): Freescale MC9328MXL (i.MXL)
- `hardware/modules/index.md` (line 15): CMOS image sensor: Sino-Pro SP2030x / Pixel Plus P02030NC
- `hardware/modules/index.md` (line 16): National / TI LMX9830
- `hardware/modules/index.md` (line 17): Sensory RSC-4128
- `hardware/modules/index.md` (line 18): Freescale MC68HC908AP8
- `hardware/modules/index.md` (line 19): National / TI LM35
- `hardware/modules/index.md` (line 20): Freescale MC9S08GT16
- `hardware/modules/index.md` (line 21): ChinaSound CUR10G1A-40 / CUT10G1A-40 ultrasonic pair
- `hardware/modules/index.md` (line 22): Freescale MC68HC908AP8
- `hardware/modules/index.md` (line 23): Vishay TSAL7600 IR emitter
- `hardware/modules/index.md` (line 24): Vishay TSOP32238 IR receiver
- `hardware/modules/index.md` (line 25): Freescale MC68HC908AP8
- `hardware/modules/index.md` (line 26): Xiamen Ocular GDM1602H 16x2 LCD
- `hardware/modules/motherboard.md` (line 29): Freescale MC68HC908AP8 microcontroller.
- `hardware/modules/motherboard.md` (line 30): Xiamen Ocular GDM1602H 16x2 character LCD module.
- `hardware/modules/voice.md` (line 30): Sensory RSC-4128 speech-recognition processor.

## How the counts were made

One statement is one bullet line beginning with "- " in the audited page, excluding pure navigation-link bullets; one component name is one bullet under "## Identified components (level L2)" (or one row of the modules index table). A statement "carries a page" only if its bullet contains a fascicolo page reference ("p." or "pp." or "photo"); a component name "carries the Italian original" only if its bullet or table cell contains the Italian wording in parentheses. Counts are taken from the pages as they stand after the mechanical fixes applied in this turn.
