# 5 · Restauro

> **Prima di iniziare.** Le procedure qui descritte includono batterie al litio, alimentatori e interventi su elettronica. Se non hai esperienza, fatti aiutare. Ogni intervento è a tuo rischio. Non alimentare il robot con tensioni superiori a quelle dichiarate e non collegare batterie al litio senza protezione.

## 1. Documenta prima di smontare

Fotografa ogni lato, ogni connettore, ogni vite. Metti i pezzi in buste etichettate. Un robot smontato senza foto è un puzzle senza scatola.

Registra:

- sigle e part number delle schede;
- colore e posizione dei fili;
- verso dei connettori;
- stato delle pile e dei contatti;
- eventuali modifiche già presenti.

## 2. I guasti tipici

| Sintomo | Causa probabile | Cosa fare |
| --- | --- | --- |
| Non si accende | Pile esaurite, contatti ossidati, interruttore | Pulisci i contatti, misura la tensione, bypassa l'interruttore per test |
| Si accende ma non si muove | Motori bloccati, riduttori secchi, encoder | Prova i motori a vuoto, pulisci e reingrassa |
| Si muove a scatti | Encoder sporchi, connettori lenti | Pulisci i dischi encoder, reseata i connettori |
| Non parla | Speaker, modulo Voice, wordset | Controlla il modulo RSC-4128 e il volume |
| Non riconosce la voce | Microfoni, rumore, lingua | Prova in silenzio, verifica il wordset |
| Bluetooth non si accoppia | Modulo, PIN, SO moderno | Usa un adattatore compatibile o l'app del 2022 |
| Video assente | Telecamera, cavo flat, Bluetooth lento | Verifica il flat, riduci la risoluzione |
| Display spento | Contrasto, flat, motherboard | Regola il contrasto, controlla il flat |

## 3. Le pile: il primo nemico

Il vano batterie originale ospita **8 pile AA**. Dopo anni di inattività le alcaline perdono acido e mangiano i contatti. Se trovi residui bianchi o verdi:

1. Rimuovi le pile con guanti.
2. Pulisci i contatti con aceto bianco diluito e uno spazzolino, poi neutralizza con bicarbonato e asciuga bene.
3. Se la pista è corrosa, va ricostruita: meglio chiedere a chi ripara elettronica.
4. Non usare il robot con contatti ossidati: la resistenza di contatto scalda e brucia.

## 4. Alimentazione: originale e moderna

### Opzione A — reversibile: NiMH AA

Otto stilo NiMH ricaricabili da 1,2 V (9,6 V nominali) sono la soluzione più semplice e reversibile. Attenzione: la tensione nominale è diversa dalle alcaline (12 V) e i motori potrebbero essere più lenti. Verifica le tensioni prima di collegare.

### Opzione B — LiPo (procedura Palingenesis)

La guida *I-Droid 01 Is Not Dead Yet* di Tim (Palingenesis, 2022) sostituisce il vano batterie con **sei celle LiPo 1S** da circa **27 × 9 × 56 mm** — le batterie dei piccoli quadricotteri — e un convertitore step-down.

Materiale:

- 6 batterie LiPo 1S con connettori;
- cavi e connettori compatibili;
- 1 convertitore **MH MINI 360**, impostato a **5,0 V** in uscita;
- 2 diodi di protezione **1N4001**;
- nastro isolante, termoresistente, connettori.

Regole non negoziabili:

- **La tensione di logica non deve superare 6 V.**
- Il convertitore va regolato a **5,0 V prima** di collegarlo al robot.
- Con interruttore acceso devi misurare **5 V** sul pin di logica; con interruttore spento, **0 V**.
- Rispetta la polarità: un inversione brucia la logica.
- Usa batterie con protezione e caricabatterie adeguato. Non lasciare le LiPo in carica incustodite.
- Se non sei sicuro, fermati e usa NiMH.

Lo schema del vano batterie è pubblicato nella guida originale: [I-Droid_01_Battery_Box_Power_Circuit.pdf](https://content.instructables.com/F28/X2YW/L9WSOJKL/F28X2YWL9WSOJKL.pdf).

## 5. Sequenza di test consigliata

1. **Ispezione visiva** — crepe, connettori, condensatori gonfi, piste bruciate.
2. **Continuità** — nessun corto tra rail e massa.
3. **Logica da sola** — alimentatore current-limited a 4,5 V, senza motori. Il display deve accendersi e il robot deve rispondere.
4. **Motori da soli** — rail 7,5 V, corrente limitata, ruote sollevate. Verifica rotazione e encoder.
5. **Testa e braccia** — un distretto alla volta, con comandi manuali.
6. **Voce** — microfono, speaker, wordset, comandi base.
7. **Bluetooth** — accoppiamento, porta COM, GUI.
8. **Telecamera** — frame rate e risoluzione.
9. **Programmi utente** — caricamento e esecuzione.

Non passare allo step successivo se il precedente non è stabile. Un guasto cercato con calma costa meno di una scheda bruciata.

## 6. Meccanica

- Pulisci i riduttori con un detergente delicato e **reingrassa** con grasso per plastiche.
- Controlla i denti degli ingranaggi: un dente saltato si sente come uno scatto periodico.
- Verifica i dischi degli encoder: polvere e graffi causano letture errate.
- Le boccole e gli snodi in plastica possono essere crepati: meglio rinforzare che forzare.
- Le ruote in gomma possono essersi indurite: la presa migliora con una pulizia, non con l'olio.

## 7. Elettronica

- Ispeziona i **condensatori elettrolitici**: se sono gonfi o perdono, vanno sostituiti con uguale capacità e tensione.
- Controlla i **regolatori di tensione** e i dissipatori: surriscaldamenti anomali sono un segnale.
- Non rifare saldature "a caso": le schede sono vecchie e le piazzole si staccano facilmente.
- I connettori a pettine e i flat vanno puliti con alcool isopropilico e reinseriti a fondo.
- Se una scheda è morta, cerca un esemplare donatore: le schede singole non si trovano nuove.

## 8. Software

Hai tre strade:

1. **Originale in VM** — Windows XP, CD originali, Bluetooth compatibile. È la più fedele, la più lenta da preparare.
2. **Tool del 2022** — controller Windows e app Android di Palingenesis. Vedi [Software moderno](06-software-moderno.md).
3. **Controller custom** — reverse engineering del protocollo. È il lavoro di i-Droid 02.

## 9. Checklist operativa

- [ ] Foto e inventario completati
- [ ] Pile rimosse e contatti puliti
- [ ] Corti esclusi sui rail
- [ ] Logica a 4,5 V stabile, senza motori
- [ ] Motori e encoder verificati a vuoto
- [ ] Testa e braccia testate una alla volta
- [ ] Voce e speaker verificati
- [ ] Bluetooth accoppiato e GUI connessa
- [ ] Telecamera verificata
- [ ] Meccanica pulita e reingrassata
- [ ] Software scelto e documentato

La stessa checklist è interattiva nel [sito del progetto](https://avvohacker.github.io/i-droid-02/#restauro).

## Crediti

La procedura LiPo, il controller Windows, l'app Android e il controllo IR sono di **Tim / Palingenesis** (Instructables, 2022). Questa pagina li riassume a scopo documentale; il merito è suo. Link in [Risorse](07-risorse.md).
