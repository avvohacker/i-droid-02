# 4 · Software

## Un Linux in salotto

Il cervello di i-Droid 01 è un **Freescale MC9328MXL** con architettura ARM9 a 150 MHz, 16 MB di RAM e 16 MB di flash. Sopra gira **Linux 2.4** con un compilatore **Tiny C** a bordo. Nel 2005, dentro un robot da edicola, è una configurazione che spiega da sola perché il progetto sia ancora ricordato.

Il sistema è organizzato in due processi principali:

- **System Controller** — esegue i comportamenti del robot.
- **User Process** — esegue i programmi caricati dall'utente.

Il controllo è **behavior-based**: ogni comportamento è un thread, e più thread girano insieme. Le slide RoboTech parlano di **9 thread concorrenti** e di una struttura globale condivisa che rappresenta lo stato del robot (sensori, attuatori, modo, umore). Accanto ai comportamenti c'è una componente a **reti neurali** per l'apprendimento e l'adattamento.

## I tre livelli di programmazione

| Livello | Linguaggio | Chi lo usa | Come funziona |
| --- | --- | --- | --- |
| **Basic** | Visual C-like a icone | Principianti, ragazzi | Si compone il programma graficamente, con blocchi e icone |
| **Intermediate** | C-like | Maker e studenti | Si scrive codice in un dialetto C semplificato |
| **Advanced** | Java | Programmatori | Si usa la libreria Java del robot, con accesso a sensori e motori |

La pipeline è elegante: il **Visual C-like SDK** (sviluppato appositamente) traduce i programmi in C, il C viene compilato in un eseguibile e il risultato viene scaricato sul **µc5** (Brain & Vision). In alternativa, i programmi Java usano la **Java Robot Library**, che espone stato dei sensori e comandi ai motori attraverso il Bluetooth.

```mermaid
flowchart LR
  V["Visual C-like<br/>icone"] -->|traduzione automatica| C["C-like"]
  C -->|compilazione| EXE["Eseguibile"]
  J["Java<br/>Java Robot Library"] --> BT["Bluetooth"]
  EXE -->|download su µc5| SYS["System Controller"]
  BT --> SYS
  SYS --> ROBOT["Sensori e motori"]
```

## La GUI e il controllo remoto

Le interfacce per PC e telefono sono **basate su Java**. Il collegamento è Bluetooth, con profilo seriale (SPP). La GUI permette di:

- muovere base, testa e braccia;
- leggere lo stato dei sensori;
- vedere il video della telecamera;
- caricare e selezionare programmi utente;
- parlare con il robot e addestrarlo alla voce.

Sul PC l'utente deve conoscere la **porta COM** assegnata al Bluetooth; sul telefono deve prima accoppiare il robot. Sono due dettagli che sembrano banali ma sono la causa numero uno dei "non funziona".

## Voce

Il modulo **Sensory RSC-4128** gestisce riconoscimento e sintesi senza caricare il processore principale.

| Voce | Valore |
| --- | --- |
| Comandi speaker-independent | 84 |
| Password biometrica speaker-dependent | 1 |
| Frasi e suoni precaricati | 220 |
| Messaggi registrabili | 10, da 16 secondi |
| Wordset | 11 |
| Lingue | italiano, giapponese, polacco, olandese, spagnolo, portoghese |

Il robot può anche **localizzare la direzione del suono** grazie ai quattro microfoni e al sound follower: è il comportamento che gli fa girare la testa verso chi parla.

## Comportamenti e personalità

Le slide RoboTech descrivono:

- espressione di **emozioni e umore** (occhi e LED, movimenti);
- **inseguimento** di un oggetto colorato e ricerca dello stesso;
- **evitamento degli ostacoli** con gli ultrasuoni (indicato "on request");
- **tracking** di un oggetto in movimento (indicato "on request");
- riconoscimento visivo e rilevamento della direzione del suono;
- una struttura di **mood** e personalità gestita da un Mood Manager.

Non aspettarti un assistente conversazionale: è un robot a comportamenti, con un'illusione di personalità costruita con LED, voce e piccoli movimenti. Ed è proprio questo il suo fascino.

## Il software originale oggi

Il software fornito con l'opera è figlio del suo tempo:

- CD-ROM con installer per Windows XP;
- runtime Java dell'epoca;
- driver Bluetooth e seriale a 32 bit;
- manuali cartacei e PDF sparsi.

Su Windows 11 o macOS moderni non funziona quasi nulla. Le strade praticabili sono tre:

1. **Macchina virtuale Windows XP** con i CD originali e un adattatore Bluetooth compatibile.
2. **I tool del 2022** di Palingenesis: controller Windows e app Android che parlano direttamente il protocollo Bluetooth del robot. Vedi [Software moderno](06-software-moderno.md).
3. **Reverse engineering** del protocollo e scrittura di un controller proprio. È la strada di i-Droid 02, ma richiede tempo e un esemplare funzionante.

## Si può riscrivere il sistema operativo?

In teoria sì: il cervello è un ARM9 con Linux, e la flash contiene un sistema modificabile. In pratica servono JTAG, documentazione del bootloader, immagini del kernel e un lavoro di reverse engineering non banale. Le slide parlano di "reprogrammable" riferendosi ai **programmi utente**, non alla sostituzione del sistema.

Per un progetto moderno la via più sensata non è sostituire il cervello, ma **affiancarlo**: un Raspberry Pi o un ESP32 che parla al robot via Bluetooth o seriale e aggiunge capacità moderne (Wi-Fi, LLM, visione). È l'architettura proposta in [i-Droid 02](09-i-droid-02.md).

## Fonti

- RoboTech, slide *Software Architecture* e *I-Droid 01 Programming* (2008/2009).
- RoboTech, slide su voice control e user interfaces.
- Instructables / Palingenesis, 2022.
- r/robotics, 2025 (limiti e aspettative dei proprietari).

Vedi [Risorse](07-risorse.md).
