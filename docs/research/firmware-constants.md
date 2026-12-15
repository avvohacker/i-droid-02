---
layout: default
title: Firmware constant census
---

# Firmware constant census

Date: 2026-12-15

Scope: `#define` constants in `firmware/*.c` and `firmware/*.h`. Include guards,
aliases, return/status codes, step identifiers, buffer sizes, and other
convenience constants are excluded from the census. Only constants that carry
domain meaning (hardware registers, memory map, bit masks, protocol codes,
frequencies) are counted.

Categories:
- Cited with page: a source is named with a page or section.
- Cited without page: a source is named, but no page or section.
- Derivable: no source, but the value follows from a formula visible in the code.
- Unverifiable: no source and not derivable. These are the constants nobody can check.

## Counts

| Category | Count |
|---|---:|
| Cited with page | 55 |
| Cited without page | 0 |
| Derivable | 1 |
| Unverifiable | 3 |
| **Total counted** | **59** |

## Per-file table

| File | Cited with page | Cited without page | Derivable | Unverifiable | Total |
|---|---:|---:|---:|---:|---:|
| boot.c | 7 | 0 | 0 | 2 | 9 |
| chunk.h | 31 | 0 | 1 | 0 | 32 |
| flash.c | 6 | 0 | 0 | 0 | 6 |
| flash.h | 2 | 0 | 0 | 0 | 2 |
| memory.h | 9 | 0 | 0 | 0 | 9 |
| sci.h | 0 | 0 | 0 | 1 | 1 |
| **Total** | **55** | **0** | **1** | **3** | **59** |


## Machine-verifiable citations (chunk.h)
Each cited constant names the document, the section, and the exact quoted line.
The checker reads these comments and fails if the section is missing or the quoted line is absent.

| Constant | Value | Document | Section | Quoted line |
|---|---:|---|---|---|
| `CHUNK_ADDR_MAX` | 6 | `bluetooth-chunks.md` | 5 | Register index range: 0-31 (5 bits senza fonte). Internal address range: 0-6 (3 bits senza fonte). |
| `CHUNK_BUS_PAUSE` | 37 | `bluetooth-chunks.md` | 3.4 | \| 37 \| `BusPause` \| DN \| `[37, Duration_low, Duration_high]` - "Richiede una pausa fra la precedente e la successiva transazione sul bus I2C." (Requests a pause between the previous and next I2C transaction.) Duration: 0-65535 ms. \| |
| `CHUNK_BUS_RESULT` | 36 | `bluetooth-chunks.md` | 3.4 | \| 36 \| `BusResult` \| UP \| `[36, MsgNum, (Length, Data...)...]` - "Risponde ad una richiesta di trasferimento sul bus I2C." (Responds to an I2C bus transfer request.) MsgNum: 0-254 read messages, or 255 = error. \| |
| `CHUNK_BUS_TRANSFER` | 35 | `bluetooth-chunks.md` | 3.4 | \| 35 \| `BusTransfer` \| DN \| `[35, MsgNum, (SlaveAddr, Flag, Length, Data...)...]` - "Richiede una transazione sul bus I2C a basso livello." (Requests a low-level I2C bus transaction.) MsgNum: 1-254 messages. Each message: SlaveAddr (7 bits) + Flag (bit 7: 0=write, 1=read), Length (1-255), Data (if write). \| |
| `CHUNK_DIR_ENTRY` | 47 | `bluetooth-chunks.md` | 3.5 | \| 47 \| `DirEntry` \| UP \| `[47, Token, NameLength, EntryName...]` - "Risponde ad una richiesta di enumerazione di directory." (Responds to a directory enumeration request.) \| |
| `CHUNK_DIR_NEXT` | 46 | `bluetooth-chunks.md` | 3.5 | \| 46 \| `DirNext` \| DN \| `[46, Token]` - "Richiede la lettura dell'elemento successivo in una directory aperta per enumerazione." (Requests reading the next element in a directory open for enumeration.) \| |
| `CHUNK_DISCONNECT` | 4 | `bluetooth-chunks.md` | 3.1 | \| 4 \| `Disconnect` \| UP/DN \| `[4]` - "Segnala la chiusura del collegamento, senza attendere risposta." (Signals link closure, without waiting for a response.) \| |
| `CHUNK_FILE_DATA` | 45 | `bluetooth-chunks.md` | 3.5 | \| 45 \| `FileData` \| UP \| `[45, Token, Length_low, Length_high, Data...]` - "Risponde ad una lettura di dati da file." (Responds to a file data read.) \| |
| `CHUNK_FILE_OPEN` | 40 | `bluetooth-chunks.md` | 3.5 | \| 40 \| `FileOpen` \| DN \| `[40, Flags, NameLength, PathName...]` - "Richiede l'apertura di un file sull'host." (Requests opening a file on the host.) Flags: 1=Read, 2=Write, 16=Enum Dir, 33=Process Read, 34=Process Write, 64=Asynchronous. NameLength: 0-255. \| |
| `CHUNK_FILE_READ` | 44 | `bluetooth-chunks.md` | 3.5 | \| 44 \| `FileRead` \| DN \| `[44, Token, Length_low, Length_high]` - "Richiede la lettura di un blocco di dati da un file aperto in lettura." (Requests reading a block of data from a file open for reading.) \| |
| `CHUNK_FILE_RESULT` | 42 | `bluetooth-chunks.md` | 3.5 | \| 42 \| `FileResult` \| UP \| `[42, Token, Result]` - "Risponde alle richieste di operazioni sui file." (Responds to file operation requests.) Token: 0=none (open failed), 1-255=file token. Result: 0=Ok, 1=Read Error, 2=Write Error, 3=Open Error, 4=Close Error, 5=Token Error, 255=End of File/Dir. \| |
| `CHUNK_FILE_WRITE` | 43 | `bluetooth-chunks.md` | 3.5 | \| 43 \| `FileWrite` \| DN \| `[43, Token, Length_low, Length_high, Data...]` - "Richiede la scrittura di un blocco di dati su un file aperto in scrittura." (Requests writing a block of data to a file open for writing.) \| |
| `CHUNK_INTERNAL_DATA1` | 31 | `bluetooth-chunks.md` | 3.2 | \| 31 \| `InternalData1` \| UP \| `[31, value1]` - "Risponde alla lettura relativa con successo e i valori letti." (Responds to the related read with success and the values read.) 2 bytes. \| |
| `CHUNK_INTERNAL_DATA2` | 32 | `bluetooth-chunks.md` | 3.2 | \| 32 \| `InternalData2` \| UP \| `[32, value1, value2]` - 3 bytes. \| |
| `CHUNK_INTERNAL_DATA3` | 33 | `bluetooth-chunks.md` | 3.2 | \| 33 \| `InternalData3` \| UP \| `[33, value1, value2, value3]` - 4 bytes. \| |
| `CHUNK_INTERNAL_READ1` | 29 | `bluetooth-chunks.md` | 3.2 | \| 29 \| `InternalRead1` \| DN \| `[29, (addr<<5)\|reg]` - "Legge fino a 3 byte da un registro I2C." (Reads up to 3 bytes from an I2C register.) 2 bytes. \| |
| `CHUNK_INTERNAL_READ2` | 28 | `bluetooth-chunks.md` | 3.2 | \| 28 \| `InternalRead2` \| DN \| `[28, (addr<<5)\|reg]` - 2 bytes. \| |
| `CHUNK_INTERNAL_READ3` | 27 | `bluetooth-chunks.md` | 3.2 | \| 27 \| `InternalRead3` \| DN \| `[27, (addr<<5)\|reg]` - 2 bytes. \| |
| `CHUNK_INTERNAL_READ_ERR` | 30 | `bluetooth-chunks.md` | 3.2 | \| 30 \| `InternalReadErr` \| UP \| `[30]` - "Risponde alla lettura di registri I2C con errore." (Responds to I2C register read with error.) \| |
| `CHUNK_INTERNAL_WRITE1` | 19 | `bluetooth-chunks.md` | 3.2 | \| 19 \| `InternalWrite1` \| DN \| `[19, (addr<<5)\|reg, value]` - "Scrive fino a 3 byte in un registro I2C." (Writes up to 3 bytes to an I2C register.) 3 bytes total. \| |
| `CHUNK_INTERNAL_WRITE2` | 18 | `bluetooth-chunks.md` | 3.2 | \| 18 \| `InternalWrite2` \| DN \| `[18, (addr<<5)\|reg, value1, value2]` - 4 bytes. \| |
| `CHUNK_INTERNAL_WRITE3` | 17 | `bluetooth-chunks.md` | 3.2 | \| 17 \| `InternalWrite3` \| DN \| `[17, (addr<<5)\|reg, value1, value2, value3]` - 5 bytes. \| |
| `CHUNK_INTERNAL_WRITE_ERR` | 20 | `bluetooth-chunks.md` | 3.2 | \| 20 \| `InternalWriteErr` \| UP \| `[20]` - "Risponde alla scrittura di registri I2C con errore." (Responds to I2C register write with error.) \| |
| `CHUNK_INTERNAL_WRITE_OK` | 21 | `bluetooth-chunks.md` | 3.2 | \| 21 \| `InternalWriteOk` \| UP \| `[21]` - "Risponde alla scrittura di registri I2C con successo." (Responds to I2C register write with success.) \| |
| `CHUNK_PING` | 1 | `bluetooth-chunks.md` | 3.1 | \| 1 \| `Ping` \| UP/DN \| `[1]` - "Richiede un'eco alla controparte e mantiene vivo il collegamento." (Requests an echo from the counterpart and keeps the link alive.) \| |
| `CHUNK_PONG` | 2 | `bluetooth-chunks.md` | 3.1 | \| 2 \| `Pong` \| UP/DN \| `[2]` - "Risponde alla richiesta di eco della controparte." (Responds to the counterpart's echo request.) \| |
| `CHUNK_SETUP` | 3 | `bluetooth-chunks.md` | 3.1 | \| 3 \| `Setup` \| UP/DN \| `[3, CapabilityMask, MaxSpeed]` - "Configura il collegamento." (Configures the link.) CapabilityMask at byte 1, MaxSpeed at byte 2. \| |
| `CHUNK_VIDEO_BLOCK` | 13 | `bluetooth-chunks.md` | 3.3 | \| 13 \| `VideoBlock` \| UP \| `[13, VideoData...]` - "Questo chunk contiene una parte dei dati video." (This chunk contains a part of the video data.) N bytes of video data. \| |
| `CHUNK_VIDEO_CONFIG` | 10 | `bluetooth-chunks.md` | 3.3 | \| 10 \| `VideoConfig` \| UP/DN \| `[10, FrameSize, (SmoothResize<<7)\|PixelFormat, FrameRate]` - "Imposta la risoluzione dei fotogrammi e il formato dei pixel." (Sets frame resolution and pixel format.) FrameSize: 0-255 = multiples of 8x6. SmoothResize: 0 = no interpolation (Bresenham), 1 = apply interpolation. PixelFormat: 0 = RGB565. FrameRate: 0 = auto. \| |
| `CHUNK_VIDEO_START` | 11 | `bluetooth-chunks.md` | 3.3 | \| 11 \| `VideoStart` \| UP/DN \| `[11, BlockSize_low, BlockSize_high]` - "Richiede l'inizio dello streaming video." (Requests the start of video streaming.) BlockSize: 0-65535. \| |
| `CHUNK_VIDEO_STOP` | 12 | `bluetooth-chunks.md` | 3.3 | \| 12 \| `VideoStop` \| UP/DN \| `[12]` - "Richiede la terminazione dello streaming video." (Requests the termination of video streaming.) \| |

### Derived from structure

| Constant | Value | Reason |
|---|---:|---|
| `CHUNK_REG_MAX` | 31 | derived: register index is bits 0-4 of byte 1 (5 bits), so maximum is 2^5 - 1 = 31 |

## Unverifiable constants (no source, not derivable)

| File | Line | Constant |
|---|---:|---|
| boot.c | 19 | HEARTBEAT_DDR |
| boot.c | 20 | HEARTBEAT_PORT |
| sci.h | 28 | SCI_BUS_CLOCK_HZ |

No citations were invented and no values were changed. A constant without a
source stays unsourced until a person finds the correct page.

Regenerate the census check with: `python3 tools/check_firmware_constants.py`
Verify with: `python3 tools/check_firmware_constants.py --check`

All rights reserved.
