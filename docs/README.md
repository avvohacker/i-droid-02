# Documentazione i-Droid 01

Questa è la documentazione di riferimento del robot **i-Droid 01** — noto anche come **i-Qbot 01**, **ID-01** e, in Giappone, come contenuto della serie *Weekly My Robot*. Racconta com'è nato, com'è fatto dentro, come si programma e come si rimette in funzione quasi vent'anni dopo.

## Indice

1. [Storia](01-storia.md) — RoboTech, De Agostini, le edizioni nel mondo, il premio europeo, l'eredità.
2. [Hardware](02-hardware.md) — telaio, gradi di libertà, sensori, visione, alimentazione.
3. [Elettronica](03-elettronica.md) — i nove microcontrollori, il bus I2C, le schede, i componenti.
4. [Software](04-software.md) — Linux 2.4 su ARM9, i tre livelli di programmazione, la voce, i comportamenti.
5. [Restauro](05-restauro.md) — batterie, alimentatori, guasti tipici, procedura passo per passo.
6. [Software moderno](06-software-moderno.md) — i tool del 2022, Bluetooth, Android, limiti e alternative.
7. [Risorse](07-risorse.md) — fonti primarie, link, download, community.
8. [FAQ](08-faq.md) — domande frequenti, omonimi, miti da sfatare.
9. [i-Droid 02](09-i-droid-02.md) — la roadmap di questo repository.

## Scheda rapida

| | |
| --- | --- |
| **Nome** | i-Droid 01 (IT, ES, PT, BR), i-Qbot 01 (NL, BE), ID-01 (JP) |
| **Editore** | De Agostini |
| **Progettista** | RoboTech srl, spin-off della Scuola Superiore Sant'Anna di Pisa |
| **Anno** | 2005 (Italia), 2006–2008 (altre edizioni) |
| **Formato** | Opera a fascicoli, 75 numeri in Italia a 8,90 € |
| **Esemplari** | circa 100.000 (2005–2011) |
| **Prezzo del robot completo** | circa 660 € in Italia, in 75 settimane |
| **Cervello** | Freescale ARM9 a 150 MHz, Linux 2.4, 16 MB RAM / 16 MB flash |
| **Controllo** | 9 microcontrollori distribuiti su bus I2C |
| **Mobilità** | 2 ruote motrici con encoder + ruota posteriore passiva, 30 cm/s |
| **Sensori** | 4 microfoni, 3 ultrasuoni, 2 IR, touch, temperatura, 7 encoder |
| **Visione** | CMOS 0,3 MP, 640×480 max, 160×120 tipica |
| **Voce** | 84 comandi speaker-independent, 220 frasi, 6 lingue |
| **Radio** | Bluetooth 2.0 (National LMX9830) |
| **Alimentazione** | 8× AA, 4,5 V logica / 7,5 V motori, ~4 ore |
| **Massa** | ~2 kg (dichiarati RoboTech), ~3 kg (stampa polacca) |
| **Altezza** | ~41 cm (stampa polacca) |

## Metodo e affidabilità

La documentazione privilegia le **fonti primarie**:

- le slide tecniche RoboTech presentate al corso di Percezione Robotica della Scuola Superiore Sant'Anna (2007, 2008, 2009), conservate su didawiki;
- l'archivio ufficiale De Agostini Japan;
- la presentazione istituzionale RoboTech del 2015;
- la stampa specializzata dell'epoca (Robotyka.pl, 2006);
- i resoconti dei proprietari (Instructables 2022, Reddit 2025, Digital Playground 2009).

Dove le fonti non concordano, il dato non viene "normalizzato" in silenzio: vengono riportate entrambe le versioni con la fonte. Esempi noti:

- **numero di fasi di montaggio:** 9 secondo adrirobot.it, 8 secondo Elettronica Open Source;
- **massa:** 2 kg nelle slide RoboTech, 3 kg nella stampa polacca;
- **clock del cervello:** 150 MHz nelle slide, 200 MHz nella stampa polacca;
- **pile:** 8× AA in una slide, "8 AAA" in un'altra slide dello stesso periodo.

## Avvertenza

Questo è un progetto indipendente di documentazione. Non è affiliato a De Agostini o RoboTech. Le procedure di restauro — in particolare l'uso di batterie LiPo — comportano rischi: vanno eseguite da persone competenti e sotto la propria responsabilità. Vedi [LICENSE](../LICENSE).
