---
layout: default
title: Bluetooth Module
---

# Bluetooth Module


Measures on this page: 23 with source (fonte), 1 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

Level of every statement below is L1 unless marked otherwise (source [23], fascicolo 14).

## Function

- Allows the robot to communicate wirelessly with devices such as mobile phones, PDAs and compatible personal computers [23] (fascicolo 14, p. 13).
- The core of the module is a chip compatible with the "Bluetooth 1.2 Core Specification" [23] (fascicolo 14, p. 13).
- It is a class 2 device, that is, an intermediate power class [23] (fascicolo 14, p. 13).
- In practice, a link between two class 2 devices in open field can be established at a distance of about thirty metres; the actual range and link quality depend on obstacles, electromagnetic interference and the counterpart device [23] (fascicolo 14, p. 13).

## Electronics

- Not stated in the fascicoli beyond the compatibility and class information above [23].

## Identified components (level L2)

Sources: RoboTech lecture slides [2][3]. Every entry below is level L2; no fascicolo states these part numbers.

- National Semiconductor / Texas Instruments LMX9830 Bluetooth serial-port module. Function: Bluetooth 2.0 class 2 node; the slides only state "Bluetooth: National LMX9830A" without describing the function. The module integrates radio, baseband and a Bluetooth stack (GAP, SDAP, SPP) with a UART command/data interface up to 921.6 kbps [fonte](../../measures.json#LMX9830-003) (datasheet). Datasheet: public, TI LMX9830, SNOSAU0B (Rev. B), saved as sources/lmx9830.pdf (mirror URL http://radioaktiv.ru/ds/ti/snosau0b.pdf; official TI and Mouser URLs returned HTTP 404 / connection errors on 2026-12-07). Restoration data: 6.1 x 9.1 x 1.2 mm [fonte](../../measures.json#LMX9830-001) (p. 3), 3.3 V [fonte](../../measures.json#LMX9830-002) radio supply (p. 6), class 2, UART 2.4 to 921.6 kbps [fonte](../../measures.json#LMX9830-003) (pp. 1, 13), input sensitivity better than -80 dBm [fonte](../../measures.json#LMX9830-004) (pp. 1-2), -40 to +85 C [fonte](../../measures.json#LMX9830-005) (p. 23). Status: legacy module; production status not verified in this search. Functional substitute criterion: Bluetooth serial-port module with UART interface, 3.3 V [fonte](../../measures.json#LMX9830-002) logic and class 2 range, with an integrated stack; verify voltage translation and antenna.

## Imported values (fascicolo sources)

These values are stated in the fascicoli and are not present in the RoboTech slides (level L2). Each is cited to its fascicolo and page; values that come from a single fascicolo are marked as single source.

- Radio parameters (fascicolo 40, p. 16, single source): 2.400-2.485 GHz (the fascicolo prints MHz), 79 channels [fonte](../../measures.json#F40-002) of 1 MHz [fonte](../../measures.json#LMX9830-008), 1-3 Mbps [fonte](../../measures.json#F40-004) throughput, 1-100 m [fonte](../../measures.json#F40-003) range.

## Imported values (datasheet sources)

- LMX9830 (scheda LMX9830, p. 3): dimensions 6.1 x 9.1 x 1.2 mm [fonte](../../measures.json#LMX9830-001); radio supply 3.3 V [fonte](../../measures.json#LMX9830-002) (p. 6); UART 2.4-921.6 kbps [fonte](../../measures.json#LMX9830-003) (pp. 1, 13); input sensitivity better than -80 dBm [fonte](../../measures.json#LMX9830-004) (pp. 1-2); operating -40 to 85 C [fonte](../../measures.json#LMX9830-005) (p. 23); theoretical max data rate 704 kbps [fonte](../../measures.json#LMX9830-006) (p. 1).
- Conflict note (explained): radio band stated as 2.400-2.485 MHz (fascicolo 40, p. 16) is a printing error for GHz; the datasheet confirms the 2.4 GHz [fonte](../../measures.json#LMX9830-007) ISM band (scheda LMX9830, p. 1).
- Conflict note (explained): throughput 1-3 Mbps [fonte](../../measures.json#F40-004) (fascicolo 40, p. 16) is the radio link rate, while 704 kbps [fonte](../../measures.json#LMX9830-006) (scheda LMX9830, p. 1) is the theoretical maximum over RFComm; they are different layers of the same stack.
- Conflict note (explained): range 1-100 m [fonte](../../measures.json#F40-003) (fascicolo 40, p. 16) is the generic Bluetooth class 1-3 range, while about 30 m [fonte](../../measures.json#F14-013) (scheda LMX9830, p. 1) is the class 2 open-field figure for this device.

## Electrical characteristics for a substitute (datasheet, level L2)

LMX9830 Bluetooth serial-port module (scheda LMX9830, p. 3):

| Parameter | Value | Register entry | Page in held document |
|---|---|---|---|
| Module dimensions (L x W x H) | 6.1 x 9.1 x 1.2 mm | LMX9830-001 | p. 3  [fonte] |
| Radio supply voltage (nominal) | 3.3 V | LMX9830-002 | p. 6  [fonte] |
| UART baud rate range | 2.4-921.6 kbps | LMX9830-003 | pp. 1, 13  [fonte] |
| Input sensitivity (better than) | -80 dBm | LMX9830-004 | pp. 1-2  [fonte] |
| Operating temperature range | -40 to 85 C | LMX9830-005 | p. 23  [fonte] |
| Theoretical maximum data rate over RFComm | 704 kbps | LMX9830-006 | p. 1  [fonte] |
| Radio band (ISM) | 2.4 GHz | LMX9830-007 | p. 1  [fonte] |

## Mounting location

- Not stated in the fascicoli [23].

## Connections, power and signals

- Not stated in the fascicoli [23]. The module's interface to the rest of the robot is not described in the fascicoli we read [23].

## Fascicoli in which it appears

09, 14, 24, 25, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 45, 50, 51, 54, 55, 59, 66, 67, 68, 71, 72, 75 (source [23]).
