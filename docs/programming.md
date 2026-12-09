---
layout: default
title: Programming
---

# Programming I-Droid01


Measures on this page: 3 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

What the fascicoli teach about programming the robot, what they do not say, and which routes exist today to try it. Sources are the hosted fascicoli (level L1, source [23]); every factual statement below carries its fascicolo number. Short Italian quotations are reproduced verbatim.

## 1. What the fascicoli teach

### 1.1 CD-ROM 1 tutorial: Logo

Fascicolo 30 introduces a tutorial that "presenta un'introduzione alla programmazione informatica" and states that "i principi basilari acquisibili usando Logo saranno utilizzabili per la programmazione di I-Droid01" (fascicolo 30, L1). The same fascicolo says the tutorial covers "alcune delle nozioni basilari della programmazione" and "simulare il controllo dei movimenti del robot e dei LED", using examples drawn from Logo, "un linguaggio di programmazione di semplice comprensione" (fascicolo 30, L1).

- Concepts covered: basic programming notions; simulating control of the robot's movements and of the LEDs.
- Applies to: the robot in general, as preparation. The fascicoli do not state that Logo runs on I-Droid01 itself; it is a teaching step whose principles "saranno utilizzabili" for I-Droid01 programming.

### 1.2 CD-ROM 2 tutorial: visual programming

Fascicolo 50 describes the second CD-ROM. Its TUTORIAL section is "un'introduzione alla programmazione visuale di I-D01" (fascicolo 50, L1). It presents "gli elementi costitutivi di un programma, i 'pezzi fondamentali' che ne formano la struttura (come i comportamenti del robot, le variabili e le procedure) e che sono usati nella programmazione visuale (consistente, in pratica, nella composizione di diagrammi utilizzando 'mattoncini' grafici)" (fascicolo 50, L1).

- Concepts covered: behaviours, variables, procedures; visual composition of diagrams from graphic blocks.
- Applies to: the Brain & Vision module, which must be mounted before intermediate-level programming is possible (fascicolo 50, L1: "la programmazione a livello intermedio del robot può avvenire solo se è presente il modulo Brain&Vision").

### 1.3 CD-ROM 2 software: Visual C-like Editor

Fascicolo 50 describes the SOFTWARE section of the second CD-ROM: "l'ambiente di programmazione a blocchi è il protagonista", with the installer of "Visual C-like Editor" (fascicolo 50, L1). "Il software di programmazione a blocchi traduce i programmi elaborati tramite icone grafiche in un codice in 'C-like'. Esso è un linguaggio di programmazione che il modulo Brain & Vision è in grado di capire ed eseguire" (fascicolo 50, L1).

The same section also contains the operating system for the B&V and a link to the installation procedure, plus updated PC and mobile control programs (fascicolo 50, L1).

- Applies to: the Brain & Vision module. "Fino a quando la scheda elettronica B&V non sarà stata installata a bordo non sarà possibile scaricare su I-D01 i programmi costruiti in C-like" (fascicolo 50, L1).
- Note: until the B&V is mounted, "è possibile cominciare a prendere confidenza con l'ambiente di programmazione a blocchi e con il C-like" (fascicolo 50, L1).

### 1.4 CD-ROM 3: C-like and Java

Fascicolo 71 states that "grazie al terzo CD-ROM, sono ora disponibili tutti i livelli di programmazione per I-Droid01" (fascicolo 71, L1). It distinguishes two paths:

- C-like: "i programmi vengono compilati ed eseguiti direttamente a bordo di I-D01, grazie al modulo B&V e al suo firmware"; "La programmazione in C-like mette a disposizione le stesse funzioni implementate dai blocchi del Visual C-like Editor"; "Per poter eseguire i programmi scritti in C-like è necessario utilizzare comunque il Visual C-like Editor: è tramite esso, infatti, che il codice (scritto con qualsiasi editor di testi) va aperto, trasferito a bordo del robot, compilato e infine eseguito" (fascicolo 71, L1).
- Java: "i programmi vengono compilati ed eseguiti a bordo del PC, che poi comunica con I-Droid01 tramite il collegamento Bluetooth"; "la programmazione in Java è destinata a utenti esperti" (fascicolo 71, L1). Java programs use "registri di comunicazione" for data exchange between PC and robot; libraries such as the included Java Communications API or open-source alternatives (e.g. www.rxtx.org) are required and must be linked (fascicolo 71, L1).

Fascicolo 66 adds that the third CD contains "il nuovo firmware da installare a bordo della scheda elettronica del B&V", updated Visual C-like Editor and control software, plus "la libreria Java che permetterà un nuovo livello di programmazione di I-D01, quello più avanzato, che sfrutta direttamente la potenza di calcolo del tuo PC, impiegando I-Droid01 come fosse una 'periferica intelligente'" (fascicolo 66, L1). Its MANUALI section documents the C-like language, I2C, Bluetooth connections, the Java library, and "il codice open source del kernel Linux, che costituisce il 'cuore' software del modulo B&V" (fascicolo 66, L1).

## 2. The Brain & Vision operating system

Fascicolo 14 states that the B&V module contains a Freescale DragonBall i.MXL microprocessor at 150 MHz [fonte](measures.json#F14-006) with 16 MB [fonte](measures.json#F14-007) Flash and 16 MB [fonte](measures.json#F14-007) RAM, and that "il sistema operativo installato su questo modulo è di tipo Linux embedded, in particolare dotato di kernel Linux 2.4 con appositi ampliamenti e alcune modifiche ad-hoc" (fascicolo 14, L1). The module is "necessario per la programmazione avanzata del robot" (fascicolo 14, L1).

What the fascicoli say about loading a program onto the module:

- "tutti i programmi da te creati tramite gli appositi linguaggi (che saranno utilizzabili grazie ai software presenti nei prossimi CD-ROM) saranno interpretati ed eseguiti da I-D01 grazie all'opera del B&V" (fascicolo 45, L1).
- "la scheda elettronica Brain & Vision avrà il compito di gestire la programmazione del robot a partire dalle indicazioni che saranno ricevute tramite il modulo Bluetooth, a sua volta collegato al PC" (fascicolo 45, L1).
- The B&V module "dovrà essere dotato di un sistema operativo: anche tale software è contenuto in questa sezione, assieme a un link che rimanda all'illustrazione della procedura di installazione" (fascicolo 50, L1).
- "prima di poter sfruttare al massimo le potenzialità del robot, quindi, è assolutamente necessario installare il nuovo sistema operativo" (fascicolo 68, L1).
- The CD-ROM 2 MONTAGGIO section shows "l'installazione del sistema operativo sul modulo B&V (procedura che, comunque, verrà illustrata anche in uno dei prossimi fascicoli), la stesura guidata di alcuni programmi di esempio tramite l'editor visuale, la procedura di trasferimento di uno dei programmi dal PC al robot e, infine, l'esecuzione di un programma da parte di I-Droid01" (fascicolo 50, L1).

What is not said: the fascicoli do not describe the boot process, the on-disk layout, the file format of a program, or a step-by-step installation procedure in text form; they point to video and CD-ROM documentation. No kernel source or firmware binary is reproduced in this repository.

## 3. Routes that exist today (our method, not proven)

The following are possible ways one might try to program an I-Droid01 today. They are our reading of the fascicoli and of general practice, not procedures we have verified. No step-by-step instructions are given here.

### 3.1 RS232 and USB ports in the backpack

- What would be needed: physical access to the ports, the original cables, and knowledge of the protocol the module expects.
- What is missing: the fascicoli document USB only as a way to reach the robot's memory as an external disk for photographs ("collegare il robot ... al computer attraverso il cavo USB allegato ... La memoria del robot sarà così vista come un disco esterno" (fascicolo 67, L1)). They do not document a programming or firmware-loading protocol over RS232 or USB, and they do not describe pinouts or commands.
- Uncertainty: high. Treat as unverified.

### 3.2 Talking to the module over Bluetooth

- What would be needed: a Bluetooth link between PC and robot, a COM port, and the Java Communications API or an equivalent (fascicolo 71, L1: "la porta COM creata dal modulo Bluetooth all'atto di collegamento tra PC e robot").
- What exists in the fascicoli: Bluetooth is documented for PC and mobile control, and Java programs run on the PC and communicate with I-Droid01 over Bluetooth (fascicolo 71, L1). The B&V "gestisce la programmazione del robot a partire dalle indicazioni che saranno ricevute tramite il modulo Bluetooth, a sua volta collegato al PC" (fascicolo 45, L1).
- What is missing: a documented way to upload arbitrary programs or firmware over Bluetooth outside the Visual C-like Editor flow.
- Uncertainty: medium for running the documented Java examples; high for any other use.

### 3.3 Rebuilding the period environment in a virtual machine

- What would be needed: the original CD-ROMs, period Windows, Java, the Visual C-like Editor, the firmware, and the documented examples.
- What is missing: the original media and installers are not in this repository, and compatibility with modern operating systems is untested.
- Uncertainty: medium to high, depending on availability of the original media. No legal claim is made about redistribution of that software.

## 4. Cross-reference

See [programming/compatibility.md](programming/compatibility.html) for the concept-by-concept table.
