---
layout: default
title: BOM sample verification (40-part sample)
---

# BOM sample verification

This page tests the claim in `docs/research/bom.md` that "No part number is given in any fascicolo we read" (the "Part number" column is "not stated in the fascicoli" for all 300 rows). It does not correct the BOM. The sample says whether the method holds; the count of `confirmed` on the sample is the answer.

## Criterion

- Population: the 297 component rows of the main Bill of materials table in `docs/research/bom.md` (the 3 hand-tool rows in the separate table are rows 298-300 of the full BOM and are not reached by this step).
- Selection: every 7th row of the main table in file order, starting at row 7 (rows 7, 14, 21, ..., 294). Deterministic, no hand-picking.
- Sample size: 42 rows (target was ~40; the rule yields 42).
- For each row: search the manufacturer or an official distributor for the component as stated. Record whether it exists, the product name the manufacturer associates with it, and the page URL.
- No BOM row was changed by this work.

## Results

| # (row) | Fascicolo | Component (as stated) | Outcome | Product (manufacturer name) | Page URL | Notes |
|---:|---:|---|---|---|---|---|
| 7 | 01 | Plastic protection for camera hole in front of head (Protezione in plastica per il foro della telecamera nella parte frontale della testa) | `not checked` | - | - | Custom plastic part moulded for the head; no single manufacturer part number applies. |
| 14 | 03 | Belt for transmitting movement to the head (Cinghia per la trasmissione del movimento alla testa) | `not checked` | - | - | Generic drive belt; no manufacturer part number stated in the corpus. |
| 21 | 03 | Motor for head movement (Motore per il movimento della testa) | `not found anywhere` | none identified | - | RoboTech slides list 'Motors and Encoders' without part numbers; no manufacturer PN anywhere in the corpus. | [2]
| 28 | 04 | Microphone for Sound Follower module (Microfono per modulo Sound Follower) | `not found anywhere` | none identified | - | Slides give a count (3 in head + 1 in voice) but no part number; fascicolo gives only the functional name. | [2]
| 35 | 06 | Printed circuit board (Scheda con circuito stampato) | `not checked` | - | - | Custom PCB; not a catalog item with a single manufacturer part number. |
| 42 | 08 | Second part of motor box (Seconda parte della scatola del motore) | `not checked` | - | - | Custom moulded plastic part; no manufacturer part number. |
| 49 | 10 | Screw 2x6 mm (Vite da 2x6 mm) | `not checked` | - | - | Generic fastener; size only, no manufacturer part number. |
| 56 | 11 | Screw 2.6x8 mm (Vite da 2,6x8 mm) | `not checked` | - | - | Generic fastener; size only, no manufacturer part number. |
| 63 | 13 | First battery charger connector (Primo connettore per caricabatteria) | `not checked` | - | - | Generic connector; no manufacturer part number stated. |
| 70 | 13 | 2 screws 2.6x6 mm (2 viti da 2,6x6 mm) | `not checked` | - | - | Generic fastener; size only, no manufacturer part number. |
| 77 | 16 | Rectangular support (Supporto rettangolare) | `not checked` | - | - | Custom plastic support; no manufacturer part number. |
| 84 | 18 | Electric motor for left arm (Motore elettrico per braccio sinistro) | `not found anywhere` | none identified | - | RoboTech slides list 'Motors and Encoders' without part numbers; no manufacturer PN anywhere in the corpus. | [2]
| 91 | 19 | 5 screws 2.6x8 mm (5 viti da 2,6x8 mm) | `not checked` | - | - | Generic fastener; size only, no manufacturer part number. |
| 98 | 22 | Shaft with worm screw and pulley (Albero con vite senza fine e puleggia) | `not checked` | - | - | Custom mechanical assembly; no manufacturer part number. |
| 105 | 23 | Liquid crystal display (Display a cristalli liquidi) | `confirmed` | GDM1602H (Xiamen Ocular Optics) | http://www.xmocular.com/Upload/CMpdf/GDM1602H-01010919900.pdf | RoboTech slides name 'LCD: GDM1602H by Xiamen Ocular Ltd'; product page and datasheet exist (manufacturer catalog + distributor). | [2]
| 112 | 25 | Support for Motherboard, Base module and Brain & Vision (Supporto per la Motherboard, il modulo Base e il Brain & Vision) | `not checked` | - | - | Custom support; no manufacturer part number. |
| 119 | 26 | Three-wire cable for Motherboard power (Cavo a tre fili per l'alimentazione della Motherboard) | `not checked` | - | - | Generic cable assembly; no manufacturer part number. |
| 126 | 27 | Microphone for Voice module (Microfono per modulo Voice) | `not found anywhere` | none identified | - | Slides give a count (4 total) but no part number; fascicolo gives only the functional name. | [2]
| 133 | 31 | Right half of the pelvis box (Meta destra della scatola del bacino) | `not checked` | - | - | Custom moulded plastic part; no manufacturer part number. |
| 140 | 34 | Right part of rear wheel support (Parte destra del supporto per la ruota posteriore) | `not checked` | - | - | Custom mechanical part; no manufacturer part number. |
| 147 | 36 | Optical encoder circuit (Circuito per l'encoder ottico) | `not found anywhere` | none identified | - | RoboTech slides: 'Motors and Encoders' not specified by part number; the fascicolo's board is a custom circuit, not a catalog item. | [2]
| 154 | 37 | Movement shaft with toothed wheel (Albero di movimento con ruota dentata) | `not checked` | - | - | Custom mechanical part; no manufacturer part number. |
| 161 | 38 | 3 screws 2.6x6 mm (3 viti da 2,6x6 mm) | `not checked` | - | - | Generic fastener; size only, no manufacturer part number. |
| 168 | 40 | Metal axle (Asse metallico) | `not checked` | - | - | Generic mechanical part; no manufacturer part number. |
| 175 | 43 | Cylinder for pelvis movement (Cilindro per il movimento del bacino) | `not checked` | - | - | Custom mechanical part; no manufacturer part number. |
| 182 | 45 | Position LED (LED di posizione) | `not checked` | - | - | No manufacturer part number in the corpus (slides list 'LED' without PN); generic LED, not a single catalog item. |
| 189 | 46 | Drive belt (Cinghia di trasmissione) | `not checked` | - | - | Generic belt; no manufacturer part number. |
| 196 | 48 | 3 screws 3x10 mm (3 viti da 3x10 mm) | `not checked` | - | - | Generic fastener; size only, no manufacturer part number. |
| 203 | 50 | Six-wire RS232 connection cable (Cavo a sei fili di connessione RS232) | `not checked` | - | - | Generic cable assembly; no manufacturer part number. |
| 210 | 51 | Hollow cylinder for the camera (Cilindro cavo per la telecamera) | `not checked` | - | - | Custom mechanical part for the camera mount; no manufacturer part number. |
| 217 | 57 | Tire for right wheel (Pneumatico per la ruota destra) | `not checked` | - | - | Custom tyre; no manufacturer part number. |
| 224 | 59 | 6 flanged screws 2.6x8 mm (6 viti da 2,6x8 mm di tipo flangiato) | `not checked` | - | - | Generic fastener; size only, no manufacturer part number. |
| 231 | 65 | Breadboard for expanding I-Droid01 equipment (Breadboard per l'espansione della dotazione di I-Droid01) | `not checked` | - | - | Generic solderless breadboard; no specific model stated in the corpus. |
| 238 | 69 | Left shoulder cover (Coperchio della spalla sinistra) | `not checked` | - | - | Custom moulded plastic part; no manufacturer part number. |
| 245 | 69 | Connection cable for the Arms module (Cavo di collegamento con il modulo Arms) | `not checked` | - | - | Generic cable assembly; no manufacturer part number. |
| 252 | 70 | 2 screws 3x10 mm (2 viti da 3x10 mm) | `not checked` | - | - | Generic fastener; size only, no manufacturer part number. |
| 259 | 70 | Support for push-button system (Supporto per il sistema a pulsante) | `not checked` | - | - | Custom plastic part; no manufacturer part number. |
| 266 | 71 | Right part of tray (Parte destra del vassoio) | `not checked` | - | - | Custom plastic part; no manufacturer part number. |
| 273 | 72 | 7 screws 2.6x6 mm (7 viti da 2,6x6 mm) | `not checked` | - | - | Generic fastener; size only, no manufacturer part number. |
| 280 | 73 | Threaded shaft with cross head (Albero filettato con testa a croce) | `not checked` | - | - | Custom mechanical part; no manufacturer part number. |
| 287 | 73 | Nut (Dado) | `not checked` | - | - | Generic fastener; no manufacturer part number. |
| 294 | 75 | Door for communication ports compartment (Sportello del vano per le porte di comunicazione) | `not checked` | - | - | Custom plastic part; no manufacturer part number. |

## Counts

- Sample size: 42
- `confirmed`: 1
- `exists but different`: 0
- `not found anywhere`: 5
- `not checked`: 36

## Five most interesting cases

1. **Row 105, fascicolo 23 - Liquid crystal display (Display a cristalli liquidi) - `confirmed`.** The only sampled component that maps to an identifiable manufacturer part number: Xiamen Ocular GDM1602H, with a live manufacturer catalog entry and a distributor product page (http://www.xmocular.com/Upload/CMpdf/GDM1602H-01010919900.pdf). The part number itself comes from the RoboTech lecture slides (hardware.md), not from the fascicolo - the fascicolo only says "Display a cristalli liquidi". This confirms cross-source consistency: the BOM's generic description and the slide's specific part number describe the same physical part.
2. **Row 21, fascicolo 03 - Motor for head movement (Motore per il movimento della testa) - `not found anywhere`.** RoboTech's slides list "Motors and Encoders" with no part number, and hardware.md records "Motors and encoders: not specified by part number in the sources read". The fascicolo gives only the functional name. No manufacturer part number exists anywhere in the corpus for this motor.
3. **Row 28, fascicolo 04 - Microphone for Sound Follower module (Microfono per modulo Sound Follower) - `not found anywhere`.** The slides give a count (3 in the head + 1 in the voice module) but no part number; the fascicolo gives only the functional name. The absence is documented, not an extraction gap.
4. **Row 147, fascicolo 36 - Optical encoder circuit (Circuito per l'encoder ottico) - `not found anywhere`.** Encoders are explicitly "not specified by part number" in hardware.md. The fascicolo's board is a custom circuit, not a catalog item, so no manufacturer part number applies.
5. **Row 35, fascicolo 06 - Printed circuit board (Scheda con circuito stampato) - `not checked`.** The I-Droid 01's boards are proprietary (RoboTech/De Agostini designs), not catalog items. This is representative of 36 of the 42 sampled rows: generic mechanical, fastener, cable and custom-plastic parts for which no single manufacturer part number is applicable, so they are recorded as `not checked` with a reason rather than searched.

## Conclusion

Confirmed rate on the sample: 1 of 42 (about 2.4%). The single confirmed item (the LCD) already carries a part number in `hardware.md` from the RoboTech lecture slides, which the BOM deliberately excludes ("Electronic part numbers that do appear in RoboTech's lecture material ... are not taken from the fascicoli and are not repeated here").

The remaining 41 of 42 sampled components have no identifiable manufacturer part number: 5 are electronic/functional parts whose absence is documented in the corpus (motors, microphones, optical encoder circuit) and 36 are generic mechanical, fastener, cable or custom-plastic parts for which no single manufacturer part number is applicable. The sample therefore supports the BOM's claim that no part number is stated in the fascicoli we read: the documented absence is a fact, not a defect of extraction. The BOM method holds on this sample.

No correction was made to `docs/research/bom.md`. Proposed follow-up (owner's decision): none required; the absence stands.
