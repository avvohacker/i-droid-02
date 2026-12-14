/* sniffer.h - I2C bus sniffer for MC68HC908AP8
 *
 * Captures I2C transactions into a fixed ring buffer in RAM and formats
 * them as readable lines for the serial port.
 *
 * Pure logic (ring buffer, formatting) is testable on host with TEST_BUILD.
 * Hardware bus watching is compiled only when SNIFFER is defined.
 */

#ifndef SNIFFER_H
#define SNIFFER_H

#define SNIFFER_MAX_DATA  8
#define SNIFFER_RING_SIZE 16

typedef struct {
    unsigned char addr;
    unsigned char rw;
    unsigned char data[SNIFFER_MAX_DATA];
    unsigned char data_len;
    unsigned char complete;
} sniffer_entry_t;

typedef struct {
    sniffer_entry_t entries[SNIFFER_RING_SIZE];
    unsigned char head;
    unsigned char count;
} sniffer_ring_t;

void sniffer_ring_init(sniffer_ring_t *ring);
void sniffer_ring_push(sniffer_ring_t *ring, const sniffer_entry_t *entry);
unsigned char sniffer_ring_count(const sniffer_ring_t *ring);
unsigned char sniffer_ring_empty(const sniffer_ring_t *ring);
int sniffer_ring_get(const sniffer_ring_t *ring, unsigned char index, sniffer_entry_t *out);
int sniffer_format(const sniffer_entry_t *entry, char *buf, unsigned char buf_size);

/* Decode a frame's data bytes and format as human-readable text.
 * Uses chunk_decode. On success prints fields + raw bytes.
 * On failure prints "malformed: <reason> raw=...".
 * Returns number of characters written. */
int sniffer_decode_frame(const unsigned char *data, unsigned char data_len,
                        char *buf, unsigned char buf_size);

#ifndef TEST_BUILD
#ifdef SNIFFER
void sniffer_init(void);
void sniffer_poll(void);
void sniffer_dump(void);
#endif
#endif

#endif