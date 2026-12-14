/* sniffer.c - I2C bus sniffer for MC68HC908AP8 */

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif
#include "sniffer.h"
#include "chunk.h"
#include "rx.h"

static const char hex_chars[] = "0123456789ABCDEF";

/* --- Pure logic: ring buffer --- */

void sniffer_ring_init(sniffer_ring_t *ring) {
    unsigned char i;
    ring->head = 0;
    ring->count = 0;
    for (i = 0; i < SNIFFER_RING_SIZE; i++) {
        ring->entries[i].addr = 0;
        ring->entries[i].rw = 0;
        ring->entries[i].data_len = 0;
        ring->entries[i].complete = 0;
    }
}

void sniffer_ring_push(sniffer_ring_t *ring, const sniffer_entry_t *entry) {
    ring->entries[ring->head] = *entry;
    ring->head = (unsigned char)((ring->head + 1) % SNIFFER_RING_SIZE);
    if (ring->count < SNIFFER_RING_SIZE) {
        ring->count++;
    }
}

unsigned char sniffer_ring_count(const sniffer_ring_t *ring) {
    return ring->count;
}

unsigned char sniffer_ring_empty(const sniffer_ring_t *ring) {
    return (ring->count == 0) ? 1 : 0;
}

int sniffer_ring_get(const sniffer_ring_t *ring, unsigned char index, sniffer_entry_t *out) {
    int slot;
    if (index >= ring->count) return -1;
    slot = ((int)ring->head - (int)ring->count + (int)index + SNIFFER_RING_SIZE) % SNIFFER_RING_SIZE;
    *out = ring->entries[slot];
    return 0;
}

/* --- Pure logic: formatting --- */

int sniffer_format(const sniffer_entry_t *entry, char *buf, unsigned char buf_size) {
    int pos = 0;
    unsigned char i;

    if (buf_size == 0) return 0;

    /* Direction */
    if (pos < (int)buf_size - 1) buf[pos++] = entry->rw ? 'R' : 'W';
    if (pos < (int)buf_size - 1) buf[pos++] = ' ';

    /* Address: 0xXX */
    if (pos < (int)buf_size - 1) buf[pos++] = '0';
    if (pos < (int)buf_size - 1) buf[pos++] = 'x';
    if (pos < (int)buf_size - 1) buf[pos++] = hex_chars[(entry->addr >> 4) & 0x0F];
    if (pos < (int)buf_size - 1) buf[pos++] = hex_chars[entry->addr & 0x0F];
    if (pos < (int)buf_size - 1) buf[pos++] = ':';

    /* Data bytes */
    if (entry->data_len > 0) {
        for (i = 0; i < entry->data_len; i++) {
            if (pos < (int)buf_size - 1) buf[pos++] = ' ';
            if (pos < (int)buf_size - 1) buf[pos++] = hex_chars[(entry->data[i] >> 4) & 0x0F];
            if (pos < (int)buf_size - 1) buf[pos++] = hex_chars[entry->data[i] & 0x0F];
        }
    }

    /* Partial marker */
    if (!entry->complete) {
        if (pos < (int)buf_size - 1) { buf[pos++] = ' '; }
        /* [PARTIAL] */
        if (pos < (int)buf_size - 1) buf[pos++] = '[';
        if (pos < (int)buf_size - 1) buf[pos++] = 'P';
        if (pos < (int)buf_size - 1) buf[pos++] = 'A';
        if (pos < (int)buf_size - 1) buf[pos++] = 'R';
        if (pos < (int)buf_size - 1) buf[pos++] = 'T';
        if (pos < (int)buf_size - 1) buf[pos++] = 'I';
        if (pos < (int)buf_size - 1) buf[pos++] = 'A';
        if (pos < (int)buf_size - 1) buf[pos++] = 'L';
        if (pos < (int)buf_size - 1) buf[pos++] = ']';
    }

    buf[pos] = '\0';
    return pos;
}

/* --- Decode received frame --- */

int sniffer_decode_frame(const unsigned char *data, unsigned char data_len,
                        char *buf, unsigned char buf_size) {
    return chunk_decode_format(data, data_len, buf, buf_size);
}

/* --- Hardware: only when SNIFFER defined and not TEST_BUILD --- */

#ifndef TEST_BUILD
#ifdef SNIFFER
#include "i2c.h"
#include "sci.h"

#ifdef __SDCC
#define SNIFFER_XDATA __xdata
#else
#define SNIFFER_XDATA
#endif

static SNIFFER_XDATA sniffer_ring_t sniff_ring;
static SNIFFER_XDATA rx_state_t sniff_rx;

void sniffer_init(void) {
    sniffer_ring_init(&sniff_ring);
    rx_init(&sniff_rx);
    /* TODO: configure MMIIC in slave/listen mode.
     * Whether the MC68HC908AP8 can listen without ACKing or clock-stretching
     * is not established from the held documents. This is a placeholder. */
}

void sniffer_poll(void) {
    /* TODO: read MMIIC data register if a transaction is available.
     * Determine address, direction, data bytes. Mark complete or partial.
     * Push to sniff_ring. */
}

void sniffer_dump(void) {
    unsigned char i;
    char buf[64];
    for (i = 0; i < sniffer_ring_count(&sniff_ring); i++) {
        sniffer_entry_t e;
        if (sniffer_ring_get(&sniff_ring, i, &e) == 0) {
            sniffer_format(&e, buf, 64);
            /* TODO: send buf over SCI */
        }
    }
}
#endif
#endif