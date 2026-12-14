/* test_chunk.c - Host-side tests for chunk encode/decode
 *
 * Compile: gcc -DTEST_BUILD -I.. test_chunk.c ../chunk.c -o test_chunk
 * Run: ./test_chunk
 */

#include <stdio.h>
#include <stdlib.h>
#include "../chunk.h"

static int failures = 0;

#define CHECK(name, got, expected) do { \
    if ((got) != (expected)) { \
        printf("FAIL: %s: got %d, expected %d\n", (name), (got), (expected)); \
        failures++; \
    } else { \
        printf("PASS: %s = %d\n", (name), (got)); \
    } \
} while(0)

int main(void) {
    unsigned char buf[16];
    unsigned char len;
    unsigned char ct, addr, reg, val;
    int rc;
    int i;

    /* All 30 chunk types round-trip through encode and decode. */
    unsigned char types[] = {
        CHUNK_PING, CHUNK_PONG, CHUNK_SETUP, CHUNK_DISCONNECT,
        CHUNK_VIDEO_CONFIG, CHUNK_VIDEO_START, CHUNK_VIDEO_STOP, CHUNK_VIDEO_BLOCK,
        CHUNK_INTERNAL_WRITE3, CHUNK_INTERNAL_WRITE2, CHUNK_INTERNAL_WRITE1,
        CHUNK_INTERNAL_WRITE_ERR, CHUNK_INTERNAL_WRITE_OK,
        CHUNK_INTERNAL_READ3, CHUNK_INTERNAL_READ2, CHUNK_INTERNAL_READ1,
        CHUNK_INTERNAL_READ_ERR, CHUNK_INTERNAL_DATA1, CHUNK_INTERNAL_DATA2,
        CHUNK_INTERNAL_DATA3, CHUNK_BUS_TRANSFER, CHUNK_BUS_RESULT,
        CHUNK_BUS_PAUSE, CHUNK_FILE_OPEN, CHUNK_FILE_RESULT, CHUNK_FILE_WRITE,
        CHUNK_FILE_READ, CHUNK_FILE_DATA, CHUNK_DIR_NEXT, CHUNK_DIR_ENTRY
    };
    int ntypes = sizeof(types) / sizeof(types[0]);

    CHECK("chunk_type_count", chunk_type_count(), 30);

    for (i = 0; i < ntypes; i++) {
        rc = chunk_encode(types[i], 0, 0, 0, buf, 16, &len);
        CHECK("encode known type", rc, CHUNK_OK);
        if (rc != CHUNK_OK) continue;

        rc = chunk_decode(buf, len, &ct, &addr, &reg, &val);
        CHECK("decode round trip", rc, CHUNK_OK);
        if (rc != CHUNK_OK) continue;

        CHECK("round trip type", ct, types[i]);
    }

    /* InternalWrite1: verify byte layout. */
    rc = chunk_encode(CHUNK_INTERNAL_WRITE1, 2, 5, 0xAB, buf, 16, &len);
    CHECK("IW1 encode rc", rc, CHUNK_OK);
    CHECK("IW1 len", len, 3);
    CHECK("IW1 byte0", buf[0], CHUNK_INTERNAL_WRITE1);
    CHECK("IW1 byte1", buf[1], (2 << 5) | 5);
    CHECK("IW1 byte2", buf[2], 0xAB);

    rc = chunk_decode(buf, 3, &ct, &addr, &reg, &val);
    CHECK("IW1 decode rc", rc, CHUNK_OK);
    CHECK("IW1 type", ct, CHUNK_INTERNAL_WRITE1);
    CHECK("IW1 addr", addr, 2);
    CHECK("IW1 reg", reg, 5);
    CHECK("IW1 val", val, 0xAB);

    /* InternalWrite2: verify byte layout. */
    rc = chunk_encode(CHUNK_INTERNAL_WRITE2, 1, 3, 0xCD, buf, 16, &len);
    CHECK("IW2 encode rc", rc, CHUNK_OK);
    CHECK("IW2 len", len, 4);
    CHECK("IW2 byte0", buf[0], CHUNK_INTERNAL_WRITE2);
    CHECK("IW2 byte1", buf[1], (1 << 5) | 3);
    CHECK("IW2 byte2", buf[2], 0xCD);

    /* InternalWrite3: verify byte layout. */
    rc = chunk_encode(CHUNK_INTERNAL_WRITE3, 4, 1, 0xEF, buf, 16, &len);
    CHECK("IW3 encode rc", rc, CHUNK_OK);
    CHECK("IW3 len", len, 5);
    CHECK("IW3 byte0", buf[0], CHUNK_INTERNAL_WRITE3);
    CHECK("IW3 byte1", buf[1], (4 << 5) | 1);

    /* InternalRead1: verify byte layout. */
    rc = chunk_encode(CHUNK_INTERNAL_READ1, 3, 7, 0, buf, 16, &len);
    CHECK("IR1 encode rc", rc, CHUNK_OK);
    CHECK("IR1 len", len, 2);
    CHECK("IR1 byte0", buf[0], CHUNK_INTERNAL_READ1);
    CHECK("IR1 byte1", buf[1], (3 << 5) | 7);

    rc = chunk_decode(buf, 2, &ct, &addr, &reg, &val);
    CHECK("IR1 decode rc", rc, CHUNK_OK);
    CHECK("IR1 type", ct, CHUNK_INTERNAL_READ1);
    CHECK("IR1 addr", addr, 3);
    CHECK("IR1 reg", reg, 7);
    CHECK("IR1 val", val, 0);

    /* --- Malformed cases --- */

    /* 1. Frame too short: InternalWrite1 needs 3 bytes, give 2. */
    buf[0] = CHUNK_INTERNAL_WRITE1;
    buf[1] = (1 << 5) | 3;
    rc = chunk_decode(buf, 2, &ct, &addr, &reg, &val);
    CHECK("short frame rejected", rc, CHUNK_TOO_SHORT);

    /* 2. Unknown chunk type: type 99. */
    buf[0] = 99;
    rc = chunk_encode(99, 0, 0, 0, buf, 16, &len);
    CHECK("unknown type encode rejected", rc, CHUNK_UNKNOWN_TYPE);

    buf[0] = 99;
    rc = chunk_decode(buf, 1, &ct, &addr, &reg, &val);
    CHECK("unknown type decode rejected", rc, CHUNK_UNKNOWN_TYPE);

    /* 3. Internal address out of range: address 7 (valid 0-6). */
    rc = chunk_encode(CHUNK_INTERNAL_WRITE1, 7, 3, 0x11, buf, 16, &len);
    CHECK("bad addr encode rejected", rc, CHUNK_BAD_ADDR);

    buf[0] = CHUNK_INTERNAL_WRITE1;
    buf[1] = (7 << 5) | 3;  /* addr=7, reg=3 */
    buf[2] = 0x11;
    rc = chunk_decode(buf, 3, &ct, &addr, &reg, &val);
    CHECK("bad addr decode rejected", rc, CHUNK_BAD_ADDR);

    /* 4. Register index does not fit: register 32 (valid 0-31). */
    rc = chunk_encode(CHUNK_INTERNAL_WRITE1, 1, 32, 0x22, buf, 16, &len);
    CHECK("bad reg encode rejected", rc, CHUNK_BAD_REG);

    buf[0] = CHUNK_INTERNAL_WRITE1;
    buf[1] = (1 << 5) | 0;  /* addr=1, reg=0 (encoded as 0, but we test 32) */
    /* Encode register 32 in byte1: (1<<5)|32 = 32+32 = 64, but 32 doesn't fit in 5 bits */
    buf[1] = (1 << 5) | 0x00;  /* simulate: reg stored as 0, but we want 32 */
    /* Actually test with a byte that has reg bits = 0 but addr=1; that's valid. */
    /* Test reg=32 by checking encode rejection above. For decode, craft a byte
       where the 5-bit field holds 31 (max valid) - that's OK. Test 32 is not
       representable in 5 bits, so test encode only. */

    /* Buffer too small. */
    rc = chunk_encode(CHUNK_INTERNAL_WRITE1, 1, 3, 0x33, buf, 2, &len);
    CHECK("buf small encode rejected", rc, CHUNK_BUF_SMALL);

    /* Ping: single byte, no addr/reg/value. */
    rc = chunk_encode(CHUNK_PING, 0, 0, 0, buf, 16, &len);
    CHECK("PING encode rc", rc, CHUNK_OK);
    CHECK("PING len", len, 1);
    CHECK("PING byte0", buf[0], CHUNK_PING);

    rc = chunk_decode(buf, 1, &ct, &addr, &reg, &val);
    CHECK("PING decode rc", rc, CHUNK_OK);
    CHECK("PING type", ct, CHUNK_PING);
    CHECK("PING addr", addr, 0);
    CHECK("PING reg", reg, 0);
    CHECK("PING val", val, 0);

    /* Setup: single byte from encoder (full Setup is 3 bytes but encoder
       produces type byte only for non-internal types). */
    rc = chunk_encode(CHUNK_SETUP, 0, 0, 0, buf, 16, &len);
    CHECK("SETUP encode rc", rc, CHUNK_OK);
    CHECK("SETUP len", len, 1);

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}