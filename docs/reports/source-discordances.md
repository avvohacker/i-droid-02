---
layout: default
title: Source discordances
---

# Source discordances

Measures on this page: 0 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This report lists seven numeric claims that remain without a source marker because the held source does not contain the exact value stated on the page. No number, sentence or source marker has been changed to produce this list. Each row records the page, what the page states, what the held source states, the source page, and the decision still needed to close the claim.

| # | File and line | Page states | Held source states | Source page | What is needed to close |
|---:|---|---|---|---|---|
| 1 | `docs/hardware/modules/bluetooth.md` | 2.400-2.485 GHz | LMX9830: 2.402, 2.441 and 2.480 GHz | 7-8 | Choose between the three channels listed by the source and the continuous band |
| 2 | `docs/hardware/modules/brain-and-vision.md` | 2.5-3.3 V (PO2030N) | PO2030N: 2.5-3.1 V | 2 | Remove the value or correct it to 2.5-3.1 V |
| 3 | `docs/hardware/modules/brain-and-vision.md` | 16 bits (MC9328MXL) | MC9328MXL: "16 Bit/Pixel" (TFT panel mode, not bus width) | 51-52 | Clarify that 16 refers to bits per pixel, not bus width |
| 4 | `docs/research/hardware.md` | 8 kHz | MC68HC908AP64: only 32.768 kHz and 8.0 MHz present | (none) | Remove the value or replace it with a measured frequency |
| 5 | `docs/research/firmware-basis.md` | 100 kbps | MC68HC908AP64: 100 kHz | 241 | Replace kbps with kHz, or remove the value |
| 6 | `docs/research/firmware-basis.md` | 0.39 kHz | MC68HC908AP64: 0.3906 kHz | 241 | Replace the rounded value with 0.3906 kHz, or remove it |
| 7 | `docs/bom.md`, `docs/components.md`, `docs/manual.md`, `docs/methodology.md` | 4 microphones | Fascicoli 2 and 15: 3 microphones | 2, 15 | Correct 4 to 3, or explain the fourth microphone |
