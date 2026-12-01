# 8 · FAQ

### Che cos'è i-Droid 01?

Un robot umanoide in kit, venduto a fascicoli da De Agostini dal 2005. Progettato da RoboTech (spin-off della Scuola Superiore Sant'Anna di Pisa), ha un cervello ARM9 con Linux, nove microcontrollori, telecamera, Bluetooth e riconoscimento vocale.

### Quanti esemplari sono stati venduti?

Circa **100.000** tra il 2005 e il 2011, in Italia, Giappone, Polonia, Spagna, Paesi Bassi, Portogallo, Belgio e Brasile (fonte: RoboTech).

### Quanto costava?

In Italia **8,90 € a fascicolo per 75 fascicoli**, quindi circa **660 €** per il robot completo, in un anno e mezzo. In Polonia i primi numeri costavano 14,90 e 29,90 zł, poi 39,90 zł.

### È davvero programmabile?

Sì, su tre livelli: **grafico a icone** (Visual C-like), **C-like** e **Java**. I programmi vengono compilati e scaricati sul modulo Brain & Vision. Non puoi riscrivere il sistema operativo senza reverse engineering, ma puoi caricare programmi utente.

### Posso collegarlo a un PC moderno?

Sì, con qualche compromesso. Il robot parla Bluetooth SPP. Le strade sono:

1. i tool del 2022 (Windows + Android);
2. una VM Windows XP con i CD originali;
3. un controller custom, se reverse engineering il protocollo.

Vedi [Software moderno](06-software-moderno.md).

### Posso far girare ChatGPT sul robot?

No, non direttamente. Il cervello ha **16 MB di RAM** e un ARM9 a 150 MHz: non è hardware per un modello linguistico. La soluzione sensata è un **Raspberry Pi o ESP32** che parla al robot e fa da ponte verso un servizio AI. È una delle idee di [i-Droid 02](09-i-droid-02.md).

### Che batterie usa?

**8 pile AA** (1,5 V), con 4,5 V per l'elettronica e 7,5 V per i motori. La mod LiPo documentata usa sei celle 1S e un convertitore a 5 V. Vedi [Restauro](05-restauro.md).

### Quanto dura la batteria?

Circa **4 ore** di autonomia tipica, secondo le slide RoboTech.

### Che differenza c'è tra i-Droid 01, i-Qbot 01 e ID-01?

Sono lo stesso robot, con nomi diversi per mercato:

- **i-Droid 01** — Italia, Spagna, Portogallo, Brasile;
- **i-Qbot 01** — Paesi Bassi e Belgio;
- **ID-01** — Giappone, nella serie *Weekly My Robot*.

### Allora è lo stesso iDroid di Android su iPhone?

No. **iDroid** (senza trattino) è il progetto che nel 2010 portò Android su iPhone 2G/3G. **i-Droid 01** è un robot da edicola. Esiste anche un **Brando iDroid**, robot giocattolo del 2012. Sono tre cose diverse.

### Si trovano ancora i fascicoli e i manuali?

Sui mercati dell'usato (eBay, Subito, forum) sì, ma con pazienza. I PDF dei fascicoli sono rari e spesso coperti da copyright: non sono ridistribuiti qui. Le slide RoboTech e le guide della community coprono la parte tecnica.

### Il mio robot non si accende. Da dove comincio?

Dalle pile. Contatti ossidati e perdite sono la causa più comune. Poi interruttore, tensioni e connettori. Segui la sequenza in [Restauro](05-restauro.md).

### Non riconosce la voce. Perché?

Controlla nell'ordine: microfoni collegati, wordset e lingua corretti, rumore ambientale, addestramento della password biometrica. Il modulo è un Sensory RSC-4128: se è morto, serve un donatore.

### La telecamera si vede male. È normale?

Sì. La risoluzione tipica è **160×120** e il video passa su Bluetooth. Non è un problema di oggi: è il progetto del 2005.

### Posso usare un alimentatore da banco?

Sì, ma con cautela: corrente limitata, tensioni corrette, polarità verificata, motori scollegati al primo test. Non collegare un alimentatore "a caso" per vedere se si accende.

### Vale la pena restaurarlo?

Se ti piace il progetto, sì: è un pezzo di storia della robotica educational italiana, con una community piccola ma viva. Non aspettarti un investimento: il valore è affettivo e documentale, non speculativo.

### Posso contribuire?

Sì. Servono foto, misure, sigle dei motori, log Bluetooth, scansioni e resoconti di restauro. Apri una issue o una pull request.
