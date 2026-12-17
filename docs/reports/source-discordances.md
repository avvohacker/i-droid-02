---
layout: default
title: Source discordances
---

# Source discordances

Measures on this page: 0 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This report lists seven numeric claims that remain without a source marker because the held source does not contain the exact value stated on the page. No number, sentence or source marker has been changed to produce this list. Each row records the page, what the page states, what the held source states, the source page, and the decision still needed to close the claim.

| # | File and line | Page states | Held source states | Source page | What is needed to close | Recent findings (passes 4-7) |
|---:|---|---|---|---|---|---|
| 1 | `docs/hardware/modules/bluetooth.md` | 2.400-2.485 GHz | LMX9830: 2.402, 2.441 and 2.480 GHz | 7-8 | Choose between the three channels listed by the source and the continuous band | No new source found; discordance stays open. |
| 2 | `docs/hardware/modules/brain-and-vision.md` | 2.5-3.3 V (PO2030N) | PO2030N: 2.5-3.1 V | 2 | Remove the value or correct it to 2.5-3.1 V | adrirobot.it camera_cmos page (archived as `sources/outside/adrirobot-camera-cmos/`) states "2.5 ~ 3.3V for I/O" for the PO2030 sensor, not for the Sino-Pro SP2030x. No SP2030x datasheet found online. Discordance stays open: the page value matches the PO2030 quote, but the held PO2030N datasheet states 2.5-3.1 V. |
| 3 | `docs/hardware/modules/brain-and-vision.md` | 16 bits (MC9328MXL) | MC9328MXL: "16 Bit/Pixel" (TFT panel mode, not bus width) | 51-52 | Clarify that 16 refers to bits per pixel, not bus width | Fascicolo 47, p. 15 (archived as `docs/data/fascicoli/47.json`) states the Flash write time is "per 16 bits" [fonte](../measures.json#F47-012). The fascicolo confirms 16 bits as Flash write width; the datasheet only states "16 Bit/Pixel" (TFT panel mode). Discordance narrows: the value is confirmed by the fascicolo for Flash, but the datasheet reference is for TFT. Still open. |
| 4 | `docs/research/hardware.md` | 8 kHz | MC68HC908AP64: only 32.768 kHz and 8.0 MHz present | (none) | Remove the value or replace it with a measured frequency | adrirobot.it presentation page (archived as `sources/outside/adrirobot-id01/adrirobot-id01.html`) states "PWM, low-pass 8KHz" for this robot. Independent web source confirms the value. The MC68HC908AP64 datasheet does not state 8 kHz. Discordance narrows: web source confirms the value, but the held MCU datasheet does not contain it. Still open. |
| 5 | `docs/research/firmware-basis.md` | 100 kbps | MC68HC908AP64: 100 kHz | 241 | Replace kbps with kHz, or remove the value | adrirobot.it processori page (archived as `sources/outside/adrirobot-processori/adrirobot-processori.html`) states "Inter-integrated circuit bus module to operate up to 100 kbps (I²C)" for this robot. Independent web source confirms the unit (kbps). The MC68HC908AP64 datasheet states 100 kHz. Discordance stays open: the page uses kbps, the datasheet uses kHz. Different unit. |
| 6 | `docs/research/firmware-basis.md` | 0.39 kHz | MC68HC908AP64: 0.3906 kHz | 241 | Replace the rounded value with 0.3906 kHz, or remove it | No web source found stating 0.39 kHz. The NXP MC68HC908AP64 datasheet (archived as `sources/outside/datasheets/mc68hc908ap64.pdf`) states 0.3906 kHz. Discordance stays open. |
| 7 | `docs/bom.md`, `docs/components.md`, `docs/manual.md`, `docs/methodology.md` | 4 microphones | Fascicoli 2 and 15: 3 microphones | 2, 15 | Correct 4 to 3, or explain the fourth microphone | adrirobot.it presentation page (archived as `sources/outside/adrirobot-id01/adrirobot-id01.html`) states "MICROFONI | 4" for this robot. Independent web source confirms 4 microphones. The fascicoli state 3. Discordance stays open: the web source says 4, the fascicoli say 3. Two sources contradict; left side by side. |
| 8 | `docs/commissioning.md` | 10 MHz (oscilloscope bandwidth) | No held source states an oscilloscope bandwidth | (none) | Tool specification; not a documentable value | Commissioning tool spec, not a source value; stays open as a gap. |
| 9 | `docs/commissioning.md` | ~1 Hz heartbeat | No held source states the heartbeat frequency | (none) | Protocol constant from firmware assumptions; not a source value | commissioning.md M-C1/M-C2; stays open as a gap. |
| 10 | `docs/commissioning.md` | 1 kHz (fBUS tolerance) | No held source states a tolerance | (none) | Measurement tolerance; not a source value | commissioning.md M-C2; stays open as a gap. |
| 11 | `docs/commissioning.md` | 1 ms (scheduler tick) | No held source states the scheduler tick | (none) | Assumed firmware value; not a source value | commissioning.md M-C2; stays open as a gap. |
| 12 | `docs/commissioning.md` | 0.01 V (supply tolerance) | No held source states a tolerance | (none) | Measurement tolerance; not a source value | commissioning.md M-C5; stays open as a gap. |
