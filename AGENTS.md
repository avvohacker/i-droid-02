# AGENTS.md — i-droid-02

Regole del progetto. Valgono per chiunque lavori in questa repo, umano o automatico.

## 1. Autori e commit puliti

- Nessun trailer, nessuna firma, nessun `Co-Authored-By`, nessun "Generated with" e nessuna menzione di Freebuff, Codebuff, bot o assistenti nei messaggi di commit.
- I contributor restano solo quelli reali: niente nomi inventati, niente "zio paperone", niente bot aggiunti a mano.
- Messaggi di commit brevi, in italiano, all'infinito: cosa cambia e perché.
- L'autore dei commit è `Avvohacker <avvohacker@gmail.com>`.

## 2. Il lavoro non si ferma

- Delega a un subagente ogni task che richiede attesa — ricerca, build lunghe, download, deploy — e continua a lavorare nel main thread.
- Non bloccare il main agent su una singola operazione: prepara il resto, poi raccogli il risultato.
- Preferisci batch di tool call indipendenti.

## 3. Push automatico

- Ogni modifica significativa viene committata e pushatta su `main`: il push è parte del lavoro, non un extra.
- Dopo il push verifica che GitHub Pages sia aggiornata.
- Niente force push, niente riscrittura della storia.

## Contesto

- `docs/` è la documentazione su i-Droid 01; `site/` è il sito statico pubblicato su GitHub Pages dal branch `main` con GitHub Actions.
- La lingua del progetto è l'italiano; i termini tecnici restano in inglese quando è più chiaro.
- Le fonti vanno citate: dati, quote e link, non "si dice in giro".

## Licenza

All Rights Reserved. Vedi [LICENSE](LICENSE).
