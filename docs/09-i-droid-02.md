# 9 · i-Droid 02

## La visione

i-Droid 01 non è morto: è solo rimasto senza software. **i-Droid 02** è il progetto che lo riporta in vita senza tradirlo.

Tre principi:

1. **Reversibile.** Ogni modifica deve poter essere annullata. Niente tagli, niente parti originali distrutte.
2. **Documentato.** Ogni intervento produce foto, misure e note. La documentazione è il prodotto principale.
3. **Sicuro.** Batterie, alimentazioni e prove vanno fatte con criterio. Un robot che si brucia non è un restauro.

## Lo stato attuale

| Fase | Stato | Cosa produce |
| --- | --- | --- |
| **0 · Documentazione** | ✅ completata (1 dic 2026) | Questa documentazione e il sito |
| **1 · Inventario e teardown** | ⏳ pianificata | Foto, sigle, schema dei connettori, stato dei pezzi |
| **2 · Alimentazione** | ⏳ pianificata | Vano batterie sicuro, tensioni verificate, primo avvio |
| **3 · Comunicazioni** | ⏳ pianificata | Log del protocollo Bluetooth, comandi mappati |
| **4 · Bridge moderno** | ⏳ pianificata | ESP32/Raspberry Pi, API locale, controllo da browser |
| **5 · Comportamenti e AI** | ⏳ pianificata | Visione, voce, comportamenti aumentati |

## Architettura desiderata

```mermaid
flowchart LR
  ROBOT["i-Droid 01<br/>hardware originale"]
  LINK["Link<br/>Bluetooth SPP o seriale"]
  BRIDGE["Bridge<br/>Raspberry Pi / ESP32"]
  WEB["Interfaccia<br/>browser / app"]
  AI["Servizi AI<br/>voce, visione, LLM"]

  ROBOT <--> LINK
  LINK <--> BRIDGE
  BRIDGE <--> WEB
  BRIDGE <--> AI
```

L'idea è non sostituire il cervello del robot, ma **affiancarlo**. Il bridge:

- traduce i comandi in istruzioni che il robot già capisce;
- espone un'API locale e una UI web;
- aggiunge Wi-Fi, visione e voce moderne;
- può funzionare anche da solo, se il robot è spento.

## Le domande aperte

- **Protocollo Bluetooth:** quali comandi accetta il robot? Ci sono documentazione o reversing pubblici? I tool del 2022 sono l'unico riferimento noto.
- **Video:** come viene impacchettato lo stream a 160×120? Si può decodificare su un bridge?
- **Alimentazione:** qual è il consumo reale per rail? Quanto margine c'è per un convertitore moderno?
- **Meccanica:** quali motori e encoder sono montati? Servono part number e coppia.
- **Flash:** si può fare un dump del sistema ARM9? Con quale interfaccia?

## Cosa serve

- un esemplare completo e funzionante (o due, per i donatori);
- fascicoli e CD originali;
- un adattatore Bluetooth compatibile;
- un alimentatore da banco current-limited;
- un Raspberry Pi o ESP32;
- pazienza e un banco di lavoro.

## Non-obiettivi

- **Non** trasformare i-Droid 01 in un robot bipede.
- **Non** sostituire l'hardware originale con una replica moderna.
- **Non** promettere AI a bordo: il cervello del 2005 non può.
- **Non** ridistribuire software o manuali di terzi.

## Come contribuire

Apri una issue con:

- modello e stato del tuo esemplare;
- foto delle schede e dei connettori;
- misure di tensione e assorbimento;
- log Bluetooth;
- scansioni di fascicoli o CD (solo se hai i diritti per condividerli).

Ogni dato verificabile vale. La community di i-Droid 01 è piccola: basta poco per fare la differenza.
