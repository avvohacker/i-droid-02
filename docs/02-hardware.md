# 2 · Hardware

## In sintesi

i-Droid 01 è un robot su ruote con sembianze umanoidi: testa con pan e tilt, due braccia, un tronco che si alza e si abbassa, una base a due ruote motrici e una ruota posteriore passiva. Non cammina: si muove, e lo fa con una certa eleganza per l'epoca.

| Voce | Valore |
| --- | --- |
| Massa | ~2 kg (RoboTech) / ~3 kg (stampa polacca) |
| Altezza | ~41 cm (stampa polacca) |
| Gradi di libertà | 8 attuati + 4 passivi |
| Velocità massima | 30 cm/s senza PID, 20 cm/s con PID |
| Autonomia | ~4 ore (tipica) |
| Alimentazione | 8× AA da 1,5 V |
| Rails | 7,5 V motori, 4,5 V elettronica, 3 V logica |
| Cervello | Freescale ARM9, 150 MHz, 16 MB RAM, 16 MB flash |
| Sistema operativo | Linux 2.4 con compilatore Tiny C a bordo |

## Gradi di libertà

| Distretto | DOF | Movimento | Posizioni |
| --- | --- | --- | --- |
| Base | 2 | Due ruote motrici anteriori con encoder | Velocità continua |
| Bacino | 1 | Alzata/abbassata del tronco | 2 |
| Testa | 2 | Pan (sinistra/destra) e tilt (su/giù) | 13 pan, 5 tilt |
| Braccia | 2 | Spalle attuate, gomiti passivi | 16 per braccio |
| Mano | 1 | Apertura/chiusura | 2 |

I **4 DOF passivi** sono la ruota posteriore, i due gomiti e la rotazione libera della pinza. La pinza ("claw") è l'ultimo componente distribuito con l'opera: chi non l'ha ricevuta non può usarla, e infatti il software del 2022 non la implementa.

## Sensori

| Sensore | Quantità | Dettaglio |
| --- | --- | --- |
| Encoder | 7 | Ruote, testa (pan/tilt), braccia, bacino |
| Microfoni | 4 | Riconoscimento vocale e sound follower |
| Ultrasuoni | 3 ricevitori + 2 trasmettitori | Modelli ChinaSound CUR10G1A-40 / CUT10G1A-40 |
| Infrarossi | 2 | Trasmettitore Vishay TSAL7600, ricevitore TSOP32238, portata 20–60 cm |
| Touch | 1 | Su testa/tronco |
| Temperatura | 1 | LM35, alloggiato nello "zaino" |
| Luce | 2 | Sensori luminosi citati dalla stampa polacca |
| Telecamera | 1 | CMOS Sino-Pro SP2030x, 0,3 MP, RGB |

## Visione e voce

- **Telecamera:** risoluzione massima 640×480, risoluzione standard 160×120, 0,3 megapixel. Il video viaggia su Bluetooth: non aspettarti un framerate moderno, ma su uno smartphone attuale l'interpolazione lo rende più che guardabile.
- **Riconoscimento vocale:** 84 comandi *speaker independent* e una password biometrica *speaker dependent*.
- **Sintesi vocale:** 220 frasi e suoni precaricati; 10 messaggi registrabili da 16 secondi ciascuno.
- **Lingue:** italiano, giapponese, polacco, olandese, spagnolo e portoghese, organizzate in 11 wordset.

## Luci, display eInterface

- **24 LED** totali: 3+3 negli occhi (rosso, verde, giallo), LED ciano nelle orecchie, LED nella base.
- **Display LCD** 2 righe × 16 colonne, modello Xiamen Ocular GDM1602H.
- **Tastiera** sulla motherboard, sotto il display.
- **Speaker** per la voce e i suoni.

## Connettività e I/O

| Interfaccia | Dettaglio |
| --- | --- |
| Bluetooth | Modulo National LMX9830, Bluetooth 2.0, Serial Port Profile |
| RS-232 | Collegamento seriale tra moduli e verso l'esterno |
| USB | Porta USB in modalità *device* |
| GPIO | 6 linee: 4 digitali I/O + 2 analogiche |
| Breadboard | Area per circuiti personalizzati dell'utente |
| Telecomando | URC a infrarossi universale, con modulo dedicato |
| Uscita analogica | PWM filtrata passa-basso a 8 kHz dal modulo Brain & Vision |

## Alimentazione

Il robot funziona con **8 pile AA** (una slide RoboTech dice "AAA": è una delle incongruenze note). Le slide indicano **4,5 V per l'elettronica** e **7,5 V per i motori**, con un'autonomia tipica di **4 ore**.

Il vano batterie è il punto debole storico: pile alcaline lasciate dentro per anni, contatti ossidati, molle deformate. È anche il primo intervento consigliato per qualsiasi restauro — vedi [Restauro](05-restauro.md).

## Meccanica e montaggio

La costruzione è divisa in fasi progressive. Le fonti non concordano sul numero esatto (8 o 9), ma il percorso è chiaro:base, tronco, testa, braccia, elettronica, voce, sensori, software. Le sette schede elettroniche arrivano con i fascicoli e vanno inserite in alloggiamenti precisi; il robot è pensato per essere montato con cacciavite e pazienza, senza saldatore.

La meccanica usa ruote con encoder ottici, motoriduttori, ingranaggi in plastica e snodi con finecorsa. Con il tempo la plastica può diventare fragile e il grasso originale può indurirsi: prima di forzare un giunto, va pulito e reingrassato.

## Cosa non è

- **Non è un robot bipede.** Cammina solo la fantasia del marketing: si sposta su ruote.
- **Non è open source.** Il firmware e il sistema sono proprietari; l'utente può caricare programmi, non riscrivere il sistema operativo senza un lavoro di reverse engineering.
- **Non è un giocattolo autonomo pronto all'uso.** È un kit: senza montaggio, calibrazione e software non fa nulla.

## Fonti

- RoboTech, slide tecniche 2008/2009 (specifiche, componenti, sensori).
- Robotyka.pl, 2006 (altezza, massa, sensori, clock).
- Instructables / Palingenesis, 2022 (telecamera 160×120, pinza, batterie).
- adrirobot.it, Elettronica Open Source (fasi e schede).

Vedi [Risorse](07-risorse.md) per i link.
