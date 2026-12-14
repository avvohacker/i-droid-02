/* test_rx.c - Host-side tests for incremental receive state machine
 *
 * Compile: gcc -DTEST_BUILD -I.. test_rx.c ../rx.c -o test_rx
 * Run: ./test_rx
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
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

int main(void) {
    rx_state_t rx;
    unsigned char a, b, c;
    int rc;

    /* 1. Three separate single bytes. */
    rx_init(&rx);
    a = 0x13; b = 0x41; c = 0x01;
    rc = rx_feed_byte(&rx, a);
    CHECK("3sep first out", rc, 0);
    CHECK("3sep first leftover", rx.leftover, 1);
    rc = rx_feed_byte(&rx, b);
    CHECK("3sep second out", rc, 0);
    CHECK("3sep second leftover", rx.leftover, 2);
    rc = rx_feed_byte(&rx, c);
    CHECK("3sep third out", rc, 1);
    CHECK("3sep third leftover", rx.leftover, 0);
    CHECK("3sep count", rx.out_count, 1);
    CHECK("3sep byte0", rx.out_frames[0][0], 0x13);
    CHECK("3sep byte1", rx.out_frames[0][1], 0x41);
    CHECK("3sep byte2", rx.out_frames[0][2], 0x01);

    /* 2. Two then one. */
    rx_init(&rx);
    {
        unsigned char two[2] = { 0x13, 0x41 };
        rc = rx_feed(&rx, two, 2);
        CHECK("2+1 first out", rc, 0);
        CHECK("2+1 first leftover", rx.leftover, 2);
        c = 0x01;
        rc = rx_feed_byte(&rx, c);
        CHECK("2+1 second out", rc, 1);
        CHECK("2+1 second leftover", rx.leftover, 0);
        CHECK("2+1 count", rx.out_count, 1);
        CHECK("2+1 byte1", rx.out_frames[0][1], 0x41);
        CHECK("2+1 byte2", rx.out_frames[0][2], 0x01);
    }

    /* 3. One then two. */
    rx_init(&rx);
    {
        unsigned char two[2] = { 0x41, 0x01 };
        a = 0x13;
        rc = rx_feed_byte(&rx, a);
        CHECK("1+2 first out", rc, 0);
        CHECK("1+2 first leftover", rx.leftover, 1);
        rc = rx_feed(&rx, two, 2);
        CHECK("1+2 second out", rc, 1);
        CHECK("1+2 second leftover", rx.leftover, 0);
        CHECK("1+2 count", rx.out_count, 1);
        CHECK("1+2 byte0", rx.out_frames[0][0], 0x13);
        CHECK("1+2 byte2", rx.out_frames[0][2], 0x01);
    }

    /* 4. Garbage byte before a good frame. */
    rx_init(&rx);
    {
        unsigned char data[4] = { 0x99, 0x13, 0x41, 0x01 };
        rc = rx_feed(&rx, data, 4);
        CHECK("garbage out", rc, 1);
        CHECK("garbage leftover", rx.leftover, 0);
        CHECK("garbage count", rx.out_count, 1);
        CHECK("garbage byte0", rx.out_frames[0][0], 0x13);
    }

    /* 5. Frame cut off and a new one starting (must not glue). */
    rx_init(&rx);
    {
        unsigned char data[4] = { 0x13, 0x13, 0x49, 0x01 };
        rc = rx_feed(&rx, data, 4);
        CHECK("cutoff out", rc, 1);
        CHECK("cutoff leftover", rx.leftover, 0);
        CHECK("cutoff count", rx.out_count, 1);
        CHECK("cutoff byte0", rx.out_frames[0][0], 0x13);
        CHECK("cutoff byte1", rx.out_frames[0][1], 0x49);
        CHECK("cutoff byte2", rx.out_frames[0][2], 0x01);
    }

    /* 6. Two frames back to back in one read. */
    rx_init(&rx);
    {
        unsigned char data[6] = { 0x13, 0x41, 0x01, 0x13, 0x49, 0x04 };
        rc = rx_feed(&rx, data, 6);
        CHECK("back2back out", rc, 2);
        CHECK("back2back leftover", rx.leftover, 0);
        CHECK("back2back count", rx.out_count, 2);
        CHECK("back2back f0b0", rx.out_frames[0][0], 0x13);
        CHECK("back2back f0b2", rx.out_frames[0][2], 0x01);
        CHECK("back2back f1b0", rx.out_frames[1][0], 0x13);
        CHECK("back2back f1b1", rx.out_frames[1][1], 0x49);
        CHECK("back2back f1b2", rx.out_frames[1][2], 0x04);
    }

    /* 7. Leftover partial stays. */
    rx_init(&rx);
    {
        unsigned char data[2] = { 0x13, 0x41 };
        rc = rx_feed(&rx, data, 2);
        CHECK("partial out", rc, 0);
        CHECK("partial leftover", rx.leftover, 2);
        CHECK("partial rx_leftover", rx_leftover(&rx), 2);
    }

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}