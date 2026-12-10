---
layout: default
title: Technical sheet
---

# Technical sheet


Measures on this page: 5 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

The robot has seven electronic modules on a distributed architecture.[^adri-main] Each module carries its own processor. The module pages in this corpus give the component detail, the electrical restoration data, and the state of the public datasheet for each part; this sheet is the short form, with the source next to each row.

| Module (English; Italian original) | Processor | Manufacturer datasheet in this corpus | Module page |
|---|---|---|---|
| Head Controller, Sound Follower (Modulo Sound Follower) | Freescale MC68HC908AP8 | Family datasheet MC68HC908AP64, saved in `sources/` | [Head Controller](hardware/modules/head-controller.html) |
| Motherboard (Motherboard) | Freescale MC68HC908AP8 | Family datasheet MC68HC908AP64, saved in `sources/` | [Motherboard](hardware/modules/motherboard.html) |
| Arms Controller (Modulo Arms) | Freescale MC68HC908AP8 | Family datasheet MC68HC908AP64, saved in `sources/` | [Arms Controller](hardware/modules/arms-controller.html) |
| Voice (Modulo Voice) | Sensory RSC-4128 | RSC-4128 data sheet P/N 80-0206-J, saved in `sources/` | [Voice](hardware/modules/voice.html) |
| Bluetooth Module (Modulo Bluetooth) | National Semiconductor LMX9830A, Class 2 | LMX9830 data sheet, saved in `sources/` | [Bluetooth Module](hardware/modules/bluetooth.html) |
| Brain & Vision (Modulo Brain & Vision) | Freescale MC9328MXL (i.MXL), 150 MHz class | MC9328MXL Rev. 8, saved in `sources/` | [Brain & Vision](hardware/modules/brain-and-vision.html) |
| Base Controller (Modulo Base) | Freescale MC9S08GT16 | MC9S08GB/GT family datasheet, saved in `sources/` | [Base Controller](hardware/modules/base-controller.html) |

The seven modules, their processors, and the statement that most processors came from Freescale are from Gandolfo's processor page.[^adri-proc] The Voice module is described there as RSC-4128 with 1 MB [fonte](measures.json#F14-005) Flash with simultaneous read and write (1 MB [fonte](measures.json#F14-005) Flash Simultaneous R/W) and the Bluetooth module as Class 2 with LMX9830A.[^adri-proc] The Brain & Vision figures printed on the presentation page are 150 MHz [fonte](measures.json#F14-006), 16 MB [fonte](measures.json#F14-007) Flash and 16 MB [fonte](measures.json#F14-007) SDRAM (synchronous dynamic random-access memory); the module page in this corpus records the same board figures from fascicolo 47 and marks which of them no saved datasheet covers.[^adri-main]

| Item | As stated in the source | Source |
|---|---|---|
| Operating system (sistema operativo) | Embedded Linux 2.4 on the Brain & Vision module | Gandolfo, technical sheet[^adri-main] |
| Neural network (rete neurale) | SOM (self-organising map), described there as exclusive to the robot's emotional evolution | Gandolfo, technical sheet[^adri-main] |
| Voice recognition (riconoscimento vocale) | Voice module, 50 speaker-independent commands from a vocabulary of more than 40 terms, not expandable at the time of writing, plus one speaker-dependent biometric password | Gandolfo, technical sheet[^adri-main] |
| Voice synthesis (sintesi vocale) | More than 60 pre-loaded phrases, not expandable at the time of writing | Gandolfo, technical sheet[^adri-main] |

Two cautions belong with this table. First, the counts above are Gandolfo's as printed; this corpus has not re-tested a Voice module, so they are recorded as stated, not as measured. Second, the SOM line is a claim about purpose, not a specification: no network size, learning rule parameter, or training set is given on that page, and none is invented here.

[^adri-main]: Adriano Gandolfo, I-Droid 01 presentation and technical page, module table, operating system, neural network, voice recognition and synthesis rows, https://win.adrirobot.it/id_01/principale/id_01.htm (accessed 2026-12-10).

[^adri-proc]: Adriano Gandolfo, “Descrizione processori utilizzati per il robot I-Droid 01”, processor pages with manufacturer datasheet links, https://win.adrirobot.it/id_01/principale/processori.htm (accessed 2026-12-10).
