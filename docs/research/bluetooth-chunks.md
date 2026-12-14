---
layout: default
title: Bluetooth chunks
---

# Bluetooth chunks


Measures on this page: 0 with source (fonte), 4 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page lists every chunk type defined in `bluetooth-protocol.html`
(protocol ZIP, `win.adrirobot.it`). The source is in Italian. Source
terms are quoted; an English rendering follows each.

Facts and short quotations only. No source code was copied. The protocol
ZIP contains HTML documents, not code. The Palingenesis GitHub repository
is licensed GPL-3.0 and contains compiled binaries only; no source code
was read from it.

Source: `bluetooth-protocol.html` (32,095 bytes) in
`Protocolli bluetooth e i2c.zip`.

## 1. Definitions (source terms)

- `host`: "Il modulo di I-Droid 01 che controlla il modulo Bluetooth.
  Può essere il Brain o la Motherboard." (The module of I-Droid 01 that
  controls the Bluetooth module. It can be the Brain or the Motherboard.)
- `client`: "La controparte nella comunicazione: PC, palmare o telefono."
  (The counterpart in the communication: PC, handheld, or phone.)
- `chunk`: "Blocco di dati trasferito da o verso l'host." (Block of data
  transferred to or from the host.)
- `upstream`: "Flusso dati in uscita dall'host, verso il client."
  (Data flow out of the host, toward the client.)
- `downstream`: "Flusso dati in ingresso all'host, proveniente dal client."
  (Data flow into the host, from the client.)

UP/DN after a chunk name means the chunk can travel upstream, downstream,
or both.

## 2. Capability bits (Setup chunk, byte 1)

| Bit | Source name | Meaning |
|-----|-------------|---------|
| 0 | `Internal` | "Supports access to internal I2C modules registers" |
| 1 | `Bus` | "Supports access to generic I2C modules" |
| 3 | `Video` | "Supports video streaming" |
| 6 | `Transfer` | "Supports file transfers" |

`MaxSpeed` (byte 2): "0-255 = Maximum UART baud rate, in multiples of
9600 (e.g. 6 -> 57600, 96 -> 921600)."

## 3. Chunk types

### 3.1 Control (Capability: none)

| # | Source name | UP/DN | Frame layout (bytes) |
|---|-------------|-------|---------------------|
| 1 | `Ping` | UP/DN | `[1]` - "Richiede un'eco alla controparte e mantiene vivo il collegamento." (Requests an echo from the counterpart and keeps the link alive.) |
| 2 | `Pong` | UP/DN | `[2]` - "Risponde alla richiesta di eco della controparte." (Responds to the counterpart's echo request.) |
| 3 | `Setup` | UP/DN | `[3, CapabilityMask, MaxSpeed]` - "Configura il collegamento." (Configures the link.) CapabilityMask at byte 1, MaxSpeed at byte 2. |
| 4 | `Disconnect` | UP/DN | `[4]` - "Segnala la chiusura del collegamento, senza attendere risposta." (Signals link closure, without waiting for a response.) |

### 3.2 Internal commands (Capability = Internal)

Access to the first 32 registers of internal I2C modules. "L'accesso è
limitato ai primi 32 registri con lunghezze di 1, 2 o 3 byte senza fonte." (Access
is limited to the first 32 registers with lengths of 1, 2, or 3 bytes senza fonte.)

`InternalAddress`: 0 = Brain, 1 = Head, 2 = Base, 3 = Voice/Motherboard,
4 = Arms, 5 = Hand, 6 = URC.

Register index is in bits 0-4 of byte 1. Internal address is in bits 5-7.

| # | Source name | UP/DN | Frame layout (bytes) |
|---|-------------|-------|---------------------|
| 19 | `InternalWrite1` | DN | `[19, (addr<<5)|reg, value]` - "Scrive fino a 3 byte in un registro I2C." (Writes up to 3 bytes to an I2C register.) 3 bytes total. |
| 18 | `InternalWrite2` | DN | `[18, (addr<<5)|reg, value1, value2]` - 4 bytes. |
| 17 | `InternalWrite3` | DN | `[17, (addr<<5)|reg, value1, value2, value3]` - 5 bytes. |
| 21 | `InternalWriteOk` | UP | `[21]` - "Risponde alla scrittura di registri I2C con successo." (Responds to I2C register write with success.) |
| 20 | `InternalWriteErr` | UP | `[20]` - "Risponde alla scrittura di registri I2C con errore." (Responds to I2C register write with error.) |
| 29 | `InternalRead1` | DN | `[29, (addr<<5)|reg]` - "Legge fino a 3 byte da un registro I2C." (Reads up to 3 bytes from an I2C register.) 2 bytes. |
| 28 | `InternalRead2` | DN | `[28, (addr<<5)|reg]` - 2 bytes. |
| 27 | `InternalRead3` | DN | `[27, (addr<<5)|reg]` - 2 bytes. |
| 30 | `InternalReadErr` | UP | `[30]` - "Risponde alla lettura di registri I2C con errore." (Responds to I2C register read with error.) |
| 31 | `InternalData1` | UP | `[31, value1]` - "Risponde alla lettura relativa con successo e i valori letti." (Responds to the related read with success and the values read.) 2 bytes. |
| 32 | `InternalData2` | UP | `[32, value1, value2]` - 3 bytes. |
| 33 | `InternalData3` | UP | `[33, value1, value2, value3]` - 4 bytes. |

### 3.3 Video (Capability = Video)

| # | Source name | UP/DN | Frame layout (bytes) |
|---|-------------|-------|---------------------|
| 10 | `VideoConfig` | UP/DN | `[10, FrameSize, (SmoothResize<<7)|PixelFormat, FrameRate]` - "Imposta la risoluzione dei fotogrammi e il formato dei pixel." (Sets frame resolution and pixel format.) FrameSize: 0-255 = multiples of 8x6. SmoothResize: 0 = no interpolation (Bresenham), 1 = apply interpolation. PixelFormat: 0 = RGB565. FrameRate: 0 = auto. |
| 11 | `VideoStart` | UP/DN | `[11, BlockSize_low, BlockSize_high]` - "Richiede l'inizio dello streaming video." (Requests the start of video streaming.) BlockSize: 0-65535. |
| 12 | `VideoStop` | UP/DN | `[12]` - "Richiede la terminazione dello streaming video." (Requests the termination of video streaming.) |
| 13 | `VideoBlock` | UP | `[13, VideoData...]` - "Questo chunk contiene una parte dei dati video." (This chunk contains a part of the video data.) N bytes of video data. |

### 3.4 Bus (Capability = Bus)

| # | Source name | UP/DN | Frame layout (bytes) |
|---|-------------|-------|---------------------|
| 35 | `BusTransfer` | DN | `[35, MsgNum, (SlaveAddr, Flag, Length, Data...)...]` - "Richiede una transazione sul bus I2C a basso livello." (Requests a low-level I2C bus transaction.) MsgNum: 1-254 messages. Each message: SlaveAddr (7 bits) + Flag (bit 7: 0=write, 1=read), Length (1-255), Data (if write). |
| 36 | `BusResult` | UP | `[36, MsgNum, (Length, Data...)...]` - "Risponde ad una richiesta di trasferimento sul bus I2C." (Responds to an I2C bus transfer request.) MsgNum: 0-254 read messages, or 255 = error. |
| 37 | `BusPause` | DN | `[37, Duration_low, Duration_high]` - "Richiede una pausa fra la precedente e la successiva transazione sul bus I2C." (Requests a pause between the previous and next I2C transaction.) Duration: 0-65535 ms. |

### 3.5 File transfer (Capability = Transfer)

| # | Source name | UP/DN | Frame layout (bytes) |
|---|-------------|-------|---------------------|
| 40 | `FileOpen` | DN | `[40, Flags, NameLength, PathName...]` - "Richiede l'apertura di un file sull'host." (Requests opening a file on the host.) Flags: 1=Read, 2=Write, 16=Enum Dir, 33=Process Read, 34=Process Write, 64=Asynchronous. NameLength: 0-255. |
| 42 | `FileResult` | UP | `[42, Token, Result]` - "Risponde alle richieste di operazioni sui file." (Responds to file operation requests.) Token: 0=none (open failed), 1-255=file token. Result: 0=Ok, 1=Read Error, 2=Write Error, 3=Open Error, 4=Close Error, 5=Token Error, 255=End of File/Dir. |
| 43 | `FileWrite` | DN | `[43, Token, Length_low, Length_high, Data...]` - "Richiede la scrittura di un blocco di dati su un file aperto in scrittura." (Requests writing a block of data to a file open for writing.) |
| 44 | `FileRead` | DN | `[44, Token, Length_low, Length_high]` - "Richiede la lettura di un blocco di dati da un file aperto in lettura." (Requests reading a block of data from a file open for reading.) |
| 45 | `FileData` | UP | `[45, Token, Length_low, Length_high, Data...]` - "Risponde ad una lettura di dati da file." (Responds to a file data read.) |
| 46 | `DirNext` | DN | `[46, Token]` - "Richiede la lettura dell'elemento successivo in una directory aperta per enumerazione." (Requests reading the next element in a directory open for enumeration.) |
| 47 | `DirEntry` | UP | `[47, Token, NameLength, EntryName...]` - "Risponde ad una richiesta di enumerazione di directory." (Responds to a directory enumeration request.) |

## 4. Internal address table

| Value | Source name | Our name |
|-------|-------------|----------|
| 0 | Brain | Brain module |
| 1 | Head | Head module |
| 2 | Base | Base module |
| 3 | Voice/Motherboard | Motherboard module |
| 4 | Arms | Arms module |
| 5 | Hand | Hand module |
| 6 | URC | URC module |

## 5. What the encoder/decoder covers

The encoder in `firmware/chunk.c` handles the Internal write/read chunks
(types 17, 18, 19, 27, 28, 29) because those are the ones that carry an
internal address, register index, and value. All other chunk types are
single-byte or multi-byte frames with different layouts; they are
documented here but not encoded by `chunk_encode` in this version. The
decoder returns the chunk type and zeroes for address/register/value for
types that do not use those fields.

Frame format for internal chunks: byte 0 = ChunkType, byte 1 =
`(InternalAddress << 5) | RegisterIndex`, bytes 2+ = RegisterValue(s).

Register index range: 0-31 (5 bits senza fonte). Internal address range: 0-6 (3 bits senza fonte).

## 6. Licence note

The facts on this page come from `bluetooth-protocol.html` (Copyright
RoboTech srl, All Rights Reserved). Short quotations are reproduced in
their original Italian with an English rendering beside them. No source
code was copied. The Palingenesis GitHub repository (GPL-3.0) contains
only compiled binaries; no code was read from it.
