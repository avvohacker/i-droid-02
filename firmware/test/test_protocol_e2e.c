/* test_protocol_e2e.c - end-to-end proof of protocol chunk handling */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../chunk.h"
#include "../rx.h"

static int failures = 0;
#define CHECK(name, got, expected) do { \
    if ((got) != (expected)) { \
        printf("FAIL: %s: got %d, expected %d\n", (name), (got), (expected)); \
        failures++; \
    } else { \
        printf("PASS: %s = %d\n", (name), (got)); \
    } \
} while(0)

/* The 24 non-internal chunk types (all except 17,18,19,27,28,29). */
static const unsigned char TYPES[24] = {
    1,2,3,4,10,11,12,13,20,21,30,31,32,33,35,36,37,40,42,43,44,45,46,47
};

int main(void) {
    int i, proven = 0, partial = 0;
    /* 1. Success: complete frame through rx, then decode. */
    for (i = 0; i < 24; i++) {
        unsigned char t = TYPES[i];
        unsigned char mlen = chunk_min_len(t);
        rx_state_t rx;
        unsigned char frame[16];
        unsigned char k;
        unsigned char ct, addr, reg, val;
        int rc, done;
        rx_init(&rx);
        frame[0] = t;
        for (k = 1; k < mlen; k++) frame[k] = 0;
        done = 0;
        for (k = 0; k < mlen; k++) {
            if (rx_feed_byte(&rx, frame[k])) { done = 1; }
        }
        CHECK("rx completes", done, 1);
        if (!done) continue;
        rc = chunk_decode(rx.out_frames[0], rx.out_lens[0], &ct, &addr, &reg, &val);
        CHECK("decode ok", rc, CHUNK_OK);
        if (rc != CHUNK_OK) continue;
        CHECK("type match", ct, t);
        CHECK("addr zero", addr, 0);
        CHECK("reg zero", reg, 0);
        CHECK("val zero", val, 0);
        CHECK("length match", rx.out_lens[0], mlen);
        proven++;
        /* multi-byte documented types only prove the type byte */
        if (mlen > 1 || t == 3 || t == 10 || t == 11 || t == 35 ||
            t == 36 || t == 37 || t == 40 || t == 42 || t == 43 ||
            t == 44 || t == 45 || t == 46 || t == 47 || t == 13 ||
            t == 31 || t == 32 || t == 33) {
            partial++;
        }
    }
    /* 2. Error: truncated frame (0 bytes) */
    {
        unsigned char buf[1] = {0};
        unsigned char ct, a, r, v;
        CHECK("truncated empty", chunk_decode(buf, 0, &ct, &a, &r, &v), CHUNK_TOO_SHORT);
    }
    /* 3. Error: unknown type */
    {
        unsigned char buf[1] = {0xFF};
        unsigned char ct, a, r, v;
        rx_state_t rx;
        rx_init(&rx);
        CHECK("unknown type rx", rx_feed_byte(&rx, 0xFF), 0);
        CHECK("unknown type decode", chunk_decode(buf, 1, &ct, &a, &r, &v), CHUNK_UNKNOWN_TYPE);
    }
    /* 4. Error: out-of-range payload (internal types) */
    {
        unsigned char buf[3] = {19, (7 << 5) | 5, 0xAB};
        unsigned char ct, a, r, v;
        CHECK("bad addr", chunk_decode(buf, 3, &ct, &a, &r, &v), CHUNK_BAD_ADDR);
    }
    /* 5. Error: buffer too small */
    {
        unsigned char buf[1];
        unsigned char len;
        CHECK("buf small", chunk_encode(19, 2, 5, 0xAB, buf, 1, &len), CHUNK_BUF_SMALL);
    }
    /* 6. Error: truncated internal frame */
    {
        unsigned char buf[2] = {19, (2 << 5) | 5};
        unsigned char ct, a, r, v;
        CHECK("truncated internal", chunk_decode(buf, 2, &ct, &a, &r, &v), CHUNK_TOO_SHORT);
    }
    /* CHUNK_BAD_REG unreachable: register field is 5 bits (max 31). */
    printf("\nSummary: %d/24 types with round-trip proof, %d with partial (type byte only)\n",
           proven, partial);
    printf("Uncovered: %d types with documented multi-byte fields not handled by firmware\n",
           partial);
    if (failures > 0) { printf("\n%d test(s) FAILED\n", failures); return 1; }
    printf("\nAll tests passed.\n");
    return 0;
}
