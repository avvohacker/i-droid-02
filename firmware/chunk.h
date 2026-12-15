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
#define CHUNK_PING             1    /* bluetooth-chunks.md §3.1 */
#define CHUNK_PONG             2    /* bluetooth-chunks.md §3.1 */
#define CHUNK_SETUP            3    /* bluetooth-chunks.md §3.1 */
#define CHUNK_DISCONNECT       4    /* bluetooth-chunks.md §3.1 */
#define CHUNK_VIDEO_CONFIG     10   /* bluetooth-chunks.md §3.3 */
#define CHUNK_VIDEO_START      11   /* bluetooth-chunks.md §3.3 */
#define CHUNK_VIDEO_STOP       12   /* bluetooth-chunks.md §3.3 */
#define CHUNK_VIDEO_BLOCK      13   /* bluetooth-chunks.md §3.3 */
#define CHUNK_INTERNAL_WRITE3  17   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_WRITE2  18   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_WRITE1  19   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_WRITE_ERR 20   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_WRITE_OK 21   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_READ3   27   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_READ2   28   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_READ1   29   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_READ_ERR 30   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_DATA1   31   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_DATA2   32   /* bluetooth-chunks.md §3.2 */
#define CHUNK_INTERNAL_DATA3   33   /* bluetooth-chunks.md §3.2 */
#define CHUNK_BUS_TRANSFER     35   /* bluetooth-chunks.md §3.4 */
#define CHUNK_BUS_RESULT       36   /* bluetooth-chunks.md §3.4 */
#define CHUNK_BUS_PAUSE        37   /* bluetooth-chunks.md §3.4 */
#define CHUNK_FILE_OPEN        40   /* bluetooth-chunks.md §3.5 */
#define CHUNK_FILE_RESULT      42   /* bluetooth-chunks.md §3.5 */
#define CHUNK_FILE_WRITE       43   /* bluetooth-chunks.md §3.5 */
#define CHUNK_FILE_READ        44   /* bluetooth-chunks.md §3.5 */
#define CHUNK_FILE_DATA        45   /* bluetooth-chunks.md §3.5 */
#define CHUNK_DIR_NEXT         46   /* bluetooth-chunks.md §3.5 */
#define CHUNK_DIR_ENTRY        47   /* bluetooth-chunks.md §3.5 */

/* Internal address range (0-6). */
#define CHUNK_ADDR_MIN  0
#define CHUNK_ADDR_MAX         6    /* bluetooth-chunks.md §5 */

/* Register index range (0-31). */
#define CHUNK_REG_MIN   0
#define CHUNK_REG_MAX          31   /* bluetooth-chunks.md §5 */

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
