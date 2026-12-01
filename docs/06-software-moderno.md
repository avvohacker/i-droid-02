# 6 · Software moderno

## Il problema

Il software originale di i-Droid 01 è un fossile:

- installer per **Windows XP**;
- runtime **Java** dell'epoca;
- driver Bluetooth e seriale a 32 bit;
- CD-ROM che si graffiano e ISO che circolano a fatica;
- manuali che pochissimi hanno ancora.

Su un computer moderno il pacchetto originale non parte. La community ha risposto in due modi: macchine virtuali con Windows XP, oppure nuovi tool che parlano direttamente al robot.

## I tool di Palingenesis (2022)

Tim, noto su Instructables come **Palingenesis**, ha pubblicato *I-Droid 01 Is Not Dead Yet [AKA I-Qbot 01]*: una guida completa con software nuovo per Windows e Android.

### Cosa include

| Tool | Piattaforma | Funzione |
| --- | --- | --- |
| **I-Droid 01 Remote Controller** | Windows | Controllo completo via Bluetooth: movimento, testa, braccia, voce, file, programmi |
| **Tims Addroid I-Droid 01 Controller** | Android | Controllo da telefono, video dalla telecamera, comandi base |
| **Sotto-app IR** | Windows | Controllo con un telecomando a infrarossi, dopo la configurazione Bluetooth |
| **Battery box circuit** | PDF | Schema del vano batterie per la conversione LiPo |

### Download

- Windows: [I-Droid_01_Remote_Controller.zip](https://drive.google.com/file/d/1Cboh1pa8SDBMsxbQxbu_JQhxrS9bs25N/view?usp=sharing) — versione 2.0.1.2, eseguire `Setup.exe`.
- Android: [Tims_Addroid_IDroid01_Controller.apk](https://drive.google.com/file/d/1mSb5ukh0aOGUJ5Oqge75xrWLNQZyy8tb/view?usp=sharing) — installare sul telefono.
- Schema elettrico: [I-Droid_01_Battery_Box_Power_Circuit.pdf](https://content.instructables.com/F28/X2YW/L9WSOJKL/F28X2YWL9WSOJKL.pdf).

> Sono file di terzi ospitati su Google Drive. Scaricali a tuo rischio, controllali con un antivirus e, se puoi, eseguili in una macchina virtuale. Questo repository non li ridistribuisce.

## Come si usa il controller Windows

1. **Accoppia** il robot al PC via Bluetooth. Serve un adattatore Bluetooth che supporti il profilo seriale (SPP).
2. Individua la **porta COM** creata dall'accoppiamento. Su Windows: *Impostazioni → Bluetooth e dispositivi → Altro → Porte COM*. Tim ha anche scritto una [guida alla configurazione del modulo Bluetooth](https://tims-xy-plotter.blogspot.com/2019/01/configuration-of-bluetooth-module.html).
3. Apri il controller, inserisci la porta COM e premi **Connect**.
4. Usa i comandi: movimento, testa, braccia, voce, luci.
5. Il pulsante di **file explorer** apre la cartella dei file del robot: foto scattate e programmi caricati.
6. Se il robot ha il ricevitore IR, la sotto-app permette di **apprendere** i comandi di un telecomando.
7. La **pinza** non è implementata: Tim non ne aveva una.

## Come si usa l'app Android

1. Accoppia il telefono al robot nelle impostazioni Bluetooth.
2. Apri l'app e seleziona il robot nella lista.
3. La connessione porta automaticamente alla schermata di controllo.
4. Attiva il **video**: la telecamera arriva a 160×120 via Bluetooth, quindi il frame rate è quello che è. L'interpolazione del telefono fa il resto.
5. I pulsanti **Normal** e **Fast** sono avanti e indietro.

Nota dell'autore: l'app ha avuto problemi con alcuni telefoni Sony. Se non funziona, prova con un altro dispositivo.

## I limiti

- **Nessun file explorer** nell'app Android.
- **Nessuna pinza** nel controller Windows.
- **Video a bassa risoluzione** per forza di cose: il collo di bottiglia è il Bluetooth, non la telecamera.
- **Nessuna riscrittura del sistema operativo**: i tool comandano il robot, non sostituiscono il firmware.
- **Nessuna compatibilità garantita** con esemplari modificati o con moduli Bluetooth diversi.

## L'alternativa: Windows XP in VM

Se vuoi il software originale:

1. procurati i CD dell'opera (o le ISO);
2. crea una macchina virtuale Windows XP a 32 bit;
3. passa al VM un adattatore Bluetooth USB compatibile;
4. installa i driver e il runtime Java dell'epoca;
5. collega il robot e usa la GUI originale.

Funziona, ma è lenta da preparare e fragile. Per un restauro "giusto per farlo muovere", i tool del 2022 sono la strada più corta.

## La strada di i-Droid 02

Il progetto vuole andare oltre il telecomando:

- documentare il **protocollo Bluetooth** (comandi, risposte, streaming video);
- costruire un **bridge** ESP32 o Raspberry Pi che esponga il robot su Wi-Fi;
- aggiungere **visione e voce moderne** senza toccare l'hardware originale;
- mantenere tutto **reversibile**: il robot deve poter tornare com'era.

Dettagli e stato in [i-Droid 02](09-i-droid-02.md).

## Fonti

- Instructables, *I-Droid 01 Is Not Dead Yet [AKA I-Qbot 01]*, Palingenesis, 1 novembre 2022.
- Blog di Tim, configurazione del modulo Bluetooth (2019).

Vedi [Risorse](07-risorse.md).
