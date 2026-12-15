/* chunk.h - Chunk encoder/decoder for i-Droid 01 Bluetooth protocol
 *
 * Layout from docs/research/bluetooth-chunks.md, which quotes
 * bluetooth-protocol.html (protocol ZIP, win.adrirobot.it).
 *
 * The encoder handles the Internal write/read chunks (types 17-19, 27-29)
 * because those carry an internal address, register index, and value.
 * All other chunk types are documented in bluetooth-chunks.md but are
 * not encoded by chunk_encode() in this version.
 *
 * Frame format for internal chunks:
 *   byte 0 = ChunkType
 *   byte 1 = (InternalAddress << 5) | RegisterIndex
 *   bytes 2+ = RegisterValue(s)
 *
 * Register index: 0-31 (5 bits). Internal address: 0-6 (3 bits).
 */

#ifndef CHUNK_H
#define CHUNK_H

/* Return codes */
#define CHUNK_OK           0
#define CHUNK_TOO_SHORT    1  /* frame shorter than the type requires */
#define CHUNK_UNKNOWN_TYPE  2  /* chunk type not defined by the source */
#define CHUNK_BAD_ADDR     3  /* internal address out of range (0-6) */
#define CHUNK_BAD_REG      4  /* register index out of range (0-31) */
#define CHUNK_BUF_SMALL    5  /* output buffer too small */

/* Chunk types from bluetooth-protocol.html */
#define CHUNK_PING             1    /* bluetooth-chunks.md §3.1: | 1 | `Ping` | UP/DN | `[1]` - "Richiede un'eco alla controparte e mantiene vivo il collegamento." (Requests an echo from the counterpart and keeps the link alive.) | */
#define CHUNK_PONG             2    /* bluetooth-chunks.md §3.1: | 2 | `Pong` | UP/DN | `[2]` - "Risponde alla richiesta di eco della controparte." (Responds to the counterpart's echo request.) | */
#define CHUNK_SETUP            3    /* bluetooth-chunks.md §3.1: | 3 | `Setup` | UP/DN | `[3, CapabilityMask, MaxSpeed]` - "Configura il collegamento." (Configures the link.) CapabilityMask at byte 1, MaxSpeed at byte 2. | */
#define CHUNK_DISCONNECT       4    /* bluetooth-chunks.md §3.1: | 4 | `Disconnect` | UP/DN | `[4]` - "Segnala la chiusura del collegamento, senza attendere risposta." (Signals link closure, without waiting for a response.) | */
#define CHUNK_VIDEO_CONFIG     10   /* bluetooth-chunks.md §3.3: | 10 | `VideoConfig` | UP/DN | `[10, FrameSize, (SmoothResize<<7)|PixelFormat, FrameRate]` - "Imposta la risoluzione dei fotogrammi e il formato dei pixel." (Sets frame resolution and pixel format.) FrameSize: 0-255 = multiples of 8x6. SmoothResize: 0 = no interpolation (Bresenham), 1 = apply interpolation. PixelFormat: 0 = RGB565. FrameRate: 0 = auto. | */
#define CHUNK_VIDEO_START      11   /* bluetooth-chunks.md §3.3: | 11 | `VideoStart` | UP/DN | `[11, BlockSize_low, BlockSize_high]` - "Richiede l'inizio dello streaming video." (Requests the start of video streaming.) BlockSize: 0-65535. | */
#define CHUNK_VIDEO_STOP       12   /* bluetooth-chunks.md §3.3: | 12 | `VideoStop` | UP/DN | `[12]` - "Richiede la terminazione dello streaming video." (Requests the termination of video streaming.) | */
#define CHUNK_VIDEO_BLOCK      13   /* bluetooth-chunks.md §3.3: | 13 | `VideoBlock` | UP | `[13, VideoData...]` - "Questo chunk contiene una parte dei dati video." (This chunk contains a part of the video data.) N bytes of video data. | */
#define CHUNK_INTERNAL_WRITE3  17   /* bluetooth-chunks.md §3.2: | 17 | `InternalWrite3` | DN | `[17, (addr<<5)|reg, value1, value2, value3]` - 5 bytes. | */
#define CHUNK_INTERNAL_WRITE2  18   /* bluetooth-chunks.md §3.2: | 18 | `InternalWrite2` | DN | `[18, (addr<<5)|reg, value1, value2]` - 4 bytes. | */
#define CHUNK_INTERNAL_WRITE1  19   /* bluetooth-chunks.md §3.2: | 19 | `InternalWrite1` | DN | `[19, (addr<<5)|reg, value]` - "Scrive fino a 3 byte in un registro I2C." (Writes up to 3 bytes to an I2C register.) 3 bytes total. | */
#define CHUNK_INTERNAL_WRITE_ERR 20   /* bluetooth-chunks.md §3.2: | 20 | `InternalWriteErr` | UP | `[20]` - "Risponde alla scrittura di registri I2C con errore." (Responds to I2C register write with error.) | */
#define CHUNK_INTERNAL_WRITE_OK 21   /* bluetooth-chunks.md §3.2: | 21 | `InternalWriteOk` | UP | `[21]` - "Risponde alla scrittura di registri I2C con successo." (Responds to I2C register write with success.) | */
#define CHUNK_INTERNAL_READ3   27   /* bluetooth-chunks.md §3.2: | 27 | `InternalRead3` | DN | `[27, (addr<<5)|reg]` - 2 bytes. | */
#define CHUNK_INTERNAL_READ2   28   /* bluetooth-chunks.md §3.2: | 28 | `InternalRead2` | DN | `[28, (addr<<5)|reg]` - 2 bytes. | */
#define CHUNK_INTERNAL_READ1   29   /* bluetooth-chunks.md §3.2: | 29 | `InternalRead1` | DN | `[29, (addr<<5)|reg]` - "Legge fino a 3 byte da un registro I2C." (Reads up to 3 bytes from an I2C register.) 2 bytes. | */
#define CHUNK_INTERNAL_READ_ERR 30   /* bluetooth-chunks.md §3.2: | 30 | `InternalReadErr` | UP | `[30]` - "Risponde alla lettura di registri I2C con errore." (Responds to I2C register read with error.) | */
#define CHUNK_INTERNAL_DATA1   31   /* bluetooth-chunks.md §3.2: | 31 | `InternalData1` | UP | `[31, value1]` - "Risponde alla lettura relativa con successo e i valori letti." (Responds to the related read with success and the values read.) 2 bytes. | */
#define CHUNK_INTERNAL_DATA2   32   /* bluetooth-chunks.md §3.2: | 32 | `InternalData2` | UP | `[32, value1, value2]` - 3 bytes. | */
#define CHUNK_INTERNAL_DATA3   33   /* bluetooth-chunks.md §3.2: | 33 | `InternalData3` | UP | `[33, value1, value2, value3]` - 4 bytes. | */
#define CHUNK_BUS_TRANSFER     35   /* bluetooth-chunks.md §3.4: | 35 | `BusTransfer` | DN | `[35, MsgNum, (SlaveAddr, Flag, Length, Data...)...]` - "Richiede una transazione sul bus I2C a basso livello." (Requests a low-level I2C bus transaction.) MsgNum: 1-254 messages. Each message: SlaveAddr (7 bits) + Flag (bit 7: 0=write, 1=read), Length (1-255), Data (if write). | */
#define CHUNK_BUS_RESULT       36   /* bluetooth-chunks.md §3.4: | 36 | `BusResult` | UP | `[36, MsgNum, (Length, Data...)...]` - "Risponde ad una richiesta di trasferimento sul bus I2C." (Responds to an I2C bus transfer request.) MsgNum: 0-254 read messages, or 255 = error. | */
#define CHUNK_BUS_PAUSE        37   /* bluetooth-chunks.md §3.4: | 37 | `BusPause` | DN | `[37, Duration_low, Duration_high]` - "Richiede una pausa fra la precedente e la successiva transazione sul bus I2C." (Requests a pause between the previous and next I2C transaction.) Duration: 0-65535 ms. | */
#define CHUNK_FILE_OPEN        40   /* bluetooth-chunks.md §3.5: | 40 | `FileOpen` | DN | `[40, Flags, NameLength, PathName...]` - "Richiede l'apertura di un file sull'host." (Requests opening a file on the host.) Flags: 1=Read, 2=Write, 16=Enum Dir, 33=Process Read, 34=Process Write, 64=Asynchronous. NameLength: 0-255. | */
#define CHUNK_FILE_RESULT      42   /* bluetooth-chunks.md §3.5: | 42 | `FileResult` | UP | `[42, Token, Result]` - "Risponde alle richieste di operazioni sui file." (Responds to file operation requests.) Token: 0=none (open failed), 1-255=file token. Result: 0=Ok, 1=Read Error, 2=Write Error, 3=Open Error, 4=Close Error, 5=Token Error, 255=End of File/Dir. | */
#define CHUNK_FILE_WRITE       43   /* bluetooth-chunks.md §3.5: | 43 | `FileWrite` | DN | `[43, Token, Length_low, Length_high, Data...]` - "Richiede la scrittura di un blocco di dati su un file aperto in scrittura." (Requests writing a block of data to a file open for writing.) | */
#define CHUNK_FILE_READ        44   /* bluetooth-chunks.md §3.5: | 44 | `FileRead` | DN | `[44, Token, Length_low, Length_high]` - "Richiede la lettura di un blocco di dati da un file aperto in lettura." (Requests reading a block of data from a file open for reading.) | */
#define CHUNK_FILE_DATA        45   /* bluetooth-chunks.md §3.5: | 45 | `FileData` | UP | `[45, Token, Length_low, Length_high, Data...]` - "Risponde ad una lettura di dati da file." (Responds to a file data read.) | */
#define CHUNK_DIR_NEXT         46   /* bluetooth-chunks.md §3.5: | 46 | `DirNext` | DN | `[46, Token]` - "Richiede la lettura dell'elemento successivo in una directory aperta per enumerazione." (Requests reading the next element in a directory open for enumeration.) | */
#define CHUNK_DIR_ENTRY        47   /* bluetooth-chunks.md §3.5: | 47 | `DirEntry` | UP | `[47, Token, NameLength, EntryName...]` - "Risponde ad una richiesta di enumerazione di directory." (Responds to a directory enumeration request.) | */

/* Internal address range (0-6). */
#define CHUNK_ADDR_MIN  0
#define CHUNK_ADDR_MAX         6    /* bluetooth-chunks.md §5: Register index range: 0-31 (5 bits senza fonte). Internal address range: 0-6 (3 bits senza fonte). */

/* Register index range (0-31). */
#define CHUNK_REG_MIN   0
#define CHUNK_REG_MAX          31   /* derived: register index is bits 0-4 of byte 1 (5 bits), so maximum is 2^5 - 1 = 31 */

/* Encode: produce bytes for a chunk.
 * For internal write/read types, uses addr, reg, value.
 * For all other known types, produces a single-byte frame (type only).
 * Returns CHUNK_OK on success (*out_len set).
 * Returns CHUNK_UNKNOWN_TYPE if type is not defined.
 * Returns CHUNK_BAD_ADDR if internal_addr > 6.
 * Returns CHUNK_BAD_REG if register_index > 31.
 * Returns CHUNK_BUF_SMALL if buf_size < required frame size. */
int chunk_encode(unsigned char chunk_type,
                 unsigned char internal_addr,
                 unsigned char register_index,
                 unsigned char value,
                 unsigned char *buf,
                 unsigned char buf_size,
                 unsigned char *out_len);

/* Decode: extract fields from bytes.
 * Returns CHUNK_OK on success.
 * Returns CHUNK_TOO_SHORT if frame is too short for the type.
 * Returns CHUNK_UNKNOWN_TYPE if type byte is not defined.
 * Returns CHUNK_BAD_ADDR if extracted internal_addr > 6.
 * Returns CHUNK_BAD_REG if extracted register_index > 31. */
int chunk_decode(const unsigned char *buf,
                 unsigned char buf_len,
                 unsigned char *chunk_type,
                 unsigned char *internal_addr,
                 unsigned char *register_index,
                 unsigned char *value);

/* Decode bytes and format as human-readable text.
 * On success: "type=N addr=N reg=N value=N raw=XX XX ..."
 * On failure: "malformed: <reason> raw=XX XX ..."
 * Returns number of characters written (excluding null terminator). */
int chunk_decode_format(const unsigned char *buf, unsigned char buf_len,
                       char *out, unsigned char out_size);

/* Number of chunk types defined by the source. */
unsigned char chunk_type_count(void);

/* Returns 1 if the chunk type is defined by the source. */
int chunk_type_known(unsigned char t);

/* Minimum frame length (in bytes) for a chunk type. */
unsigned char chunk_min_len(unsigned char t);

#endif
