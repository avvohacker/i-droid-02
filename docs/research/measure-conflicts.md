---
layout: default
title: Measure conflicts
---

# Cross-source measure conflicts

Comparison between measures recorded in the fascicoli (`docs/data/fascicoli/*.json`)
and measures extracted from the component datasheets (`docs/data/datasheets/*.json`).
Values are not corrected in this pass; the choice of which source prevails is left
to the maintainer.

| Quantity | Fascicolo value (page) | Datasheet value (page) | Status | Plausible reason |
|---|---|---|---|
| Brain & Vision main processor clock (MC9328MXL) | 150 MHz (fascicolo 14, p. 13) | 200 MHz max (scheda MC9328MXL, p. 1) | explained | Slide states the operating clock used on the robot; the datasheet lists the maximum core clock of the ARM920T. |
| Bluetooth radio band | 2.400-2.485 MHz (fascicolo 40, p. 16) | 2.400-2.4835 GHz ISM band (scheda LMX9830, p. 1) | explained | The fascicolo prints MHz for a value that is in fact GHz; the datasheet confirms the 2.4 GHz ISM band. |
| Bluetooth data throughput | 1-3 Mbps (fascicolo 40, p. 16) | 704 kbps theoretical maximum over RFComm (scheda LMX9830, p. 1) | explained | Different layers: the fascicolo states the radio link rate, the datasheet states the application-level RFComm maximum. |
| Bluetooth range in open field | 1-100 m (fascicolo 40, p. 16) | about 30 m for class 2 in open field (scheda LMX9830, p. 1) | explained | The fascicolo gives the generic Bluetooth class 1-3 range; the LMX9830 is a class 2 device. |

No other quantity present in both sources was found to be incompatible.
