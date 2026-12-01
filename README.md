# i-droid-02

**i-Droid 01 non è morto.** Questo repository raccoglie la documentazione completa del robot umanoide da edicola che De Agostini e RoboTech hanno venduto in tutto il mondo dal 2005 al 2011 — e il piano per riportarlo in vita con strumenti moderni.

- **Sito:** [avvohacker.github.io/i-droid-02](https://avvohacker.github.io/i-droid-02/)
- **Documentazione:** [docs/](docs/README.md)
- **Licenza:** All Rights Reserved — vedi [LICENSE](LICENSE)

## Cos'è i-Droid 01

Un robot umanoide in kit, venduto a fascicoli in edicola: 75 numeri a 8,90 € in Italia dal 2005, con interni Linux su ARM9, Bluetooth 2.0, telecamera CMOS, riconoscimento vocale e nove microcontrollori distribuiti. Progettato da RoboTech, spin-off della Scuola Superiore Sant'Anna di Pisa, è stato venduto in Italia, Giappone, Polonia, Spagna, Paesi Bassi, Portogallo, Belgio e Brasile per circa 100.000 esemplari.

## La documentazione

| Documento | Contenuto |
| --- | --- |
| [Storia](docs/01-storia.md) | Origini, De Agostini, edizioni internazionali, premio, eredità |
| [Hardware](docs/02-hardware.md) | Specifiche, gradi di libertà, sensori, alimentazione |
| [Elettronica](docs/03-elettronica.md) | Nove microcontrollori, bus, schede, componenti |
| [Software](docs/04-software.md) | Linux 2.4, tre livelli di programmazione, voce, comportamenti |
| [Restauro](docs/05-restauro.md) | Batterie, LiPo, alimentazioni, guasti tipici, checklist |
| [Software moderno](docs/06-software-moderno.md) | Controller Windows/Android, IR, Bluetooth, limiti |
| [Risorse](docs/07-risorse.md) | Fonti, link, download, materiali della community |
| [FAQ](docs/08-faq.md) | Domande frequenti e disambiguazione degli omonimi |
| [i-Droid 02](docs/09-i-droid-02.md) | Visione, roadmap e architettura del progetto |

Tutti i dati sono ricavati da fonti primarie — le slide tecniche RoboTech del 2007–2009, l'archivio De Agostini Japan, la stampa specializzata e i resoconti dei proprietari — e sono citati documento per documento. Dove le fonti si contraddicono, la documentazione riporta entrambi i valori.

## Struttura del repository

```
docs/     documentazione in Markdown
site/     sito statico (HTML/CSS/JS, nessuna build)
.github/  workflow di deploy su GitHub Pages
```

## Sito e GitHub Pages

`site/` è un sito statico senza dipendenze di build. Il workflow `.github/workflows/pages.yml` lo pubblica a ogni push su `main`.

> **Prima attivazione:** in *Settings → Pages → Build and deployment → Source* va scelta una volta **GitHub Actions**. Il `GITHUB_TOKEN` non può creare il sito Pages da solo.

## Stato

| Fase | Stato |
| --- | --- |
| 0 · Documentazione | ✅ completata (1 dicembre 2026) |
| 1 · Inventario e teardown | ⏳ pianificata |
| 2 · Alimentazione | ⏳ pianificata |
| 3 · Comunicazioni | ⏳ pianificata |
| 4 · Bridge moderno | ⏳ pianificata |
| 5 · Comportamenti e AI | ⏳ pianificata |

Dettagli in [docs/09-i-droid-02.md](docs/09-i-droid-02.md).

## Contribuire

Servono foto, misure, scansioni dei fascicoli, log Bluetooth e resoconti di restauro. Apri una issue o una pull request: la documentazione è il prodotto, e ogni dato verificabile vale.
