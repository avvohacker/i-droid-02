# 3 · Elettronica

## Controllo distribuito

La scelta progettuale più interessante di i-Droid 01 è l'architettura **distribuita**: nessun singolo processore fa tutto. Nove microcontrollori si dividono i distretti del robot e comunicano su un bus I2C, mentre il cervello ARM9 coordina comportamenti, visione e voce.

Questo rende il robot modulare e relativamente facile da diagnosticare: se la testa non si muove, il problema è nel suo controller, non necessariamente nel cervello.

```mermaid
flowchart LR
  PC["PC / smartphone<br/>GUI Java · Bluetooth SPP"]
  BT["µc6 · Bluetooth<br/>National LMX9830"]
  BV["µc5 · Brain &amp; Vision<br/>ARM9 150 MHz · Linux 2.4"]
  MB["µc4 · Motherboard<br/>LCD 2×16 · tastiera"]
  VO["µc7 · Voice<br/>Sensory RSC-4128"]
  I2C{{"Bus I2C"}}
  HEAD["µc3 · Head<br/>pan/tilt · sound follower"]
  BASE["µc1 · Base<br/>ruote · sensori"]
  ARMS["µc2 · Arms<br/>spalle · pinza"]
  URC["URC · IR<br/>MC9S08QG8"]
  HAND["Hand<br/>MC9S08QG4"]

  PC <-->|Bluetooth| BT
  BT <--> BV
  BV <--> I2C
  MB <--> I2C
  VO <--> I2C
  I2C <--> HEAD
  I2C <--> BASE
  I2C <--> ARMS
  I2C <--> URC
  ARMS <--> HAND
  BV --- MB
  BV --- VO
```

## I nove microcontrollori

| Modulo | Processore | Clock | Memoria | Compito |
| --- | --- | --- | --- | --- |
| µc1 · Base Controller | Freescale MC9S08GT16 (una slide indica MC68HCS909GT16) | 40 MHz | 16 KB | Ruote, encoder, sensori di base |
| µc2 · Arms Controller | Freescale MC68HC908AP8 | 20 MHz | 8 KB | Spalle, braccia, pinza |
| µc3 · Head Controller | Freescale MC68HC908AP8 | 20 MHz | 8 KB | Pan/tilt, sound follower, LED |
| µc4 · Motherboard | Freescale MC68HC908AP8 | 20 MHz | 8 KB | Display LCD, tastiera, gestione |
| µc5 · Brain & Vision | Freescale MC9328MXLVF15, ARM9 | 150 MHz | 16 MB RAM + 16 MB flash | Linux 2.4, visione, comportamenti |
| µc6 · Bluetooth | National LMX9830 | — | — | Radio Bluetooth 2.0, SPP |
| µc7 · Voice | Sensory RSC-4128 | — | 1 MB flash | Riconoscimento e sintesi vocale |
| URC | Freescale MC9S08QG8 | — | — | Telecomando a infrarossi |
| Hand | Freescale MC9S08QG4 | — | — | Apertura/chiusura mano |

> **Nota sulla numerazione:** le slide RoboTech usano "µc7" sia per il modulo Voice sia per l'URC. La tabella sopra separa i due moduli per chiarezza; i nomi dei chip sono quelli dichiarati nelle slide.

## Le sette schede

1. **Motherboard** — display LCD 2×16, tastiera, distribuzione dei segnali.
2. **Head Controller** — due assi con encoder, LED degli occhi e delle orecchie, sound follower.
3. **Base Controller** — due ruote motrici con encoder, sensori a ultrasuoni e infrarossi, alimentazione dei motori.
4. **Arms Controller** — spalle, braccia, pinza, GPIO aggiuntivi e breadboard.
5. **Brain & Vision** — ARM9 con Linux, telecamera CMOS, elaborazione immagini, supervisione.
6. **Voice** — riconoscimento vocale e sintesi, con memoria flash da 1 MB.
7. **Bluetooth** — modulo radio e antenna.

A queste si aggiungono i moduli più piccoli: **URC** per il telecomando infrarosso e **Hand** per la mano.

## BOM: i componenti identificati

| Componente | Modello | Produttore |
| --- | --- | --- |
| Telecamera CMOS | SP2030x | Sino-Pro Ltd |
| Sensori a ultrasuoni | CUR10G1A-40 (RX), CUT10G1A-40 (TX) | ChinaSound |
| Trasmettitore IR | TSAL7600 | Vishay |
| Ricevitore IR | TSOP32238 | Vishay |
| Sensore di temperatura | LM35 | National Semiconductor |
| Display LCD | GDM1602H, 2×16 | Xiamen Ocular |
| Bluetooth | LMX9830 | National Semiconductor |
| Microcontrollori | MC68HC908AP8, MC9S08GT16, MC9328MXL, MC9S08QG8/QG4 | Freescale |
| Voce | RSC-4128 | Sensory |

I motori e gli encoder non sono identificati pubblicamente con un part number nelle slide. Chi smonta il robot può contribuire con foto e sigle: è uno dei buchi di documentazione da colmare.

## Bus, alimentazioni e segnali

- **I2C** collega i moduli periferici al cervello. È il bus di servizio del robot.
- **RS-232** collega tra loro alcuni moduli e consente il dialogo con l'esterno.
- **USB device** serve al collegamento diretto con il PC.
- **Bluetooth SPP** è il canale principale per la GUI Java su PC e telefono.
- **Alimentazioni:** 7,5 V per i motori, 4,5 V per l'elettronica, 3 V per la logica. Sono rail dichiarati nelle slide e vanno verificati sul proprio esemplare prima di collegare qualsiasi cosa.

## Punti di misura utili

Prima di alimentare il robot dopo un restauro, controlla:

1. **Continuità e cortocircuiti** sui rail principali, a robot spento.
2. **4,5 V** all'ingresso della logica con alimentatore current-limited, senza motori collegati.
3. **7,5 V** sul rail motori, separatamente.
4. **5 V** sul pin di logica del vano batterie, se hai eseguito la modifica LiPo: con interruttore acceso devono esserci 5 V, con interruttore spento zero.
5. **Assorbimento a vuoto** dei motori, per individuare riduttori grippati.

## Perché è ancora interessante

Nove microcontrollori, un bus I2C, un ARM9 con Linux e un compilatore C a bordo: nel 2005 era una architettura da laboratorio travestita da giocattolo. Oggi è un ottimo caso di studio per chi vuole capire come si distribuisce il controllo in un robot piccolo, con vincoli di costo e di spazio.

## Fonti

- RoboTech, slide *I-DROID 01 HARDWARE ARCHITECTURE* (2008/2009).
- RoboTech, slide *I-Droid 01 sensors, motors and components*.
- adrirobot.it / Elettronica Open Source (elenco delle sette schede).

Vedi [Risorse](07-risorse.md).
