/* test_sniffer.c - Host-side tests for sniffer ring buffer and formatting
 *
 * Compile: gcc -DTEST_BUILD -I.. test_sniffer.c ../sniffer.c -o test_sniffer
 * Run: ./test_sniffer
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../sniffer.h"

static int failures = 0;

#define CHECK(name, got, expected) do { \
    if ((got) != (expected)) { \
        printf("FAIL: %s: got %d, expected %d\n", (name), (got), (expected)); \
        failures++; \
    } else { \
        printf("PASS: %s = %d\n", (name), (got)); \
    } \
} while(0)

#define CHECK_STR(name, got, expected) do { \
    if (strcmp((got), (expected)) != 0) { \
        printf("FAIL: %s: got \"%s\", expected \"%s\"\n", (name), (got), (expected)); \
        failures++; \
    } else { \
        printf("PASS: %s = \"%s\"\n", (name), (got)); \
    } \
} while(0)

int main(void) {
    sniffer_ring_t ring;
    sniffer_entry_t e;
    char buf[64];
    int i;

    sniffer_ring_init(&ring);

    /* Empty buffer reads as empty. */
    CHECK("empty count", sniffer_ring_count(&ring), 0);
    CHECK("empty flag", sniffer_ring_empty(&ring), 1);
    CHECK("get from empty", sniffer_ring_get(&ring, 0, &e), -1);

    /* Push one entry. */
    e.addr = 0x50;
    e.rw = 0;
    e.data[0] = 0x01;
    e.data[1] = 0x02;
    e.data_len = 2;
    e.complete = 1;
    sniffer_ring_push(&ring, &e);
    CHECK("count after 1", sniffer_ring_count(&ring), 1);
    CHECK("not empty", sniffer_ring_empty(&ring), 0);

    /* Full buffer overwrites oldest. */
    sniffer_ring_init(&ring);
    for (i = 0; i < SNIFFER_RING_SIZE + 1; i++) {
        e.addr = (unsigned char)(0x10 + i);
        e.rw = 0;
        e.data_len = 0;
        e.complete = 1;
        sniffer_ring_push(&ring, &e);
    }
    CHECK("count full", sniffer_ring_count(&ring), SNIFFER_RING_SIZE);
    /* Oldest surviving entry should be index 1 (0x11), not 0 (0x10). */
    sniffer_ring_get(&ring, 0, &e);
    CHECK("oldest addr", e.addr, 0x11);
    /* Newest entry should be last pushed (0x10 + SNIFFER_RING_SIZE). */
    sniffer_ring_get(&ring, SNIFFER_RING_SIZE - 1, &e);
    CHECK("newest addr", e.addr, 0x10 + SNIFFER_RING_SIZE);

    /* Partial transaction marked. */
    sniffer_ring_init(&ring);
    e.addr = 0x3C;
    e.rw = 1;
    e.data[0] = 0xAA;
    e.data_len = 1;
    e.complete = 0;
    sniffer_ring_push(&ring, &e);
    sniffer_ring_get(&ring, 0, &e);
    CHECK("partial flag", e.complete, 0);

    /* Receive path: decode a valid frame. */
    {
        unsigned char data[3] = { 0x13, 0x41, 0x01 };
        char dbuf[64];
        int n = sniffer_decode_frame(data, 3, dbuf, 64);
        CHECK("decode frame ok", n > 0, 1);
    }

    /* Receive path: malformed input produces "malformed" text. */
    {
        unsigned char bad[2] = { 0x13, 0x41 };
        char dbuf[64];
        int n = sniffer_decode_frame(bad, 2, dbuf, 64);
        CHECK("malformed decode ok", n > 0, 1);
        CHECK("malformed text", (strstr(dbuf, "malformed") != NULL) ? 1 : 0, 1);
    }

    /* Text output for a given transaction is exactly expected. */
    e.addr = 0x50;
    e.rw = 0;
    e.data[0] = 0x01;
    e.data[1] = 0x02;
    e.data[2] = 0x03;
    e.data_len = 3;
    e.complete = 1;
    sniffer_format(&e, buf, 64);
    CHECK_STR("format write", buf, "W 0x50: 01 02 03");

    e.addr = 0x3C;
    e.rw = 1;
    e.data[0] = 0xAA;
    e.data_len = 1;
    e.complete = 1;
    sniffer_format(&e, buf, 64);
    CHECK_STR("format read", buf, "R 0x3C: AA");

    e.addr = 0x50;
    e.rw = 0;
    e.data[0] = 0x01;
    e.data_len = 1;
    e.complete = 0;
    sniffer_format(&e, buf, 64);
    CHECK_STR("format partial", buf, "W 0x50: 01 [PARTIAL]");

    e.addr = 0x50;
    e.rw = 0;
    e.data_len = 0;
    e.complete = 1;
    sniffer_format(&e, buf, 64);
    CHECK_STR("format no data", buf, "W 0x50:");

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}