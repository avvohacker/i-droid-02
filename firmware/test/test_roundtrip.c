/* test_roundtrip.c - Host-side round-trip test: name -> bytes -> rx -> name
 *
 * For every documented command:
 *   1. Start from the command name.
 *   2. Get its frame bytes with command_dispatch() (the encoder path).
 *   3. Feed those bytes to the receive state machine one byte per call,
 *      as a slow bus would deliver them.
 *   4. Check that the reassembled frame maps back to the same name.
 *
 * Also checks two frames back to back in one buffer, and a stray byte in the
 * middle that must not glue the two surrounding frames together.
 *
 * Compile: gcc -DTEST_BUILD -I.. test_roundtrip.c ../commands.c ../rx.c -o test_roundtrip
 * Run: ./test_roundtrip
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../commands.h"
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

static const char *CMD_NAMES[] = {
    "GO_FORWARD", "STAND_UP", "SIT_DOWN", "HEAD_PAN_LEFT",
    "HEAD_PAN_RIGHT", "HEAD_TILT_UP", "HEAD_TILT_DOWN", "ARM_MOVE"
};
#define NCMD (sizeof(CMD_NAMES) / sizeof(CMD_NAMES[0]))

static int frame_matches_name(const unsigned char *frame, unsigned char flen,
                             const char *name) {
    unsigned char buf[CMD_MAX_FRAME];
    unsigned char len = 0;
    unsigned char i;
    if (command_dispatch(name, buf, CMD_MAX_FRAME, &len) != CMD_OK) {
        return 0;
    }
    if (len != flen) {
        return 0;
    }
    for (i = 0; i < len; i++) {
        if (buf[i] != frame[i]) {
            return 0;
        }
    }
    return 1;
}

static const char *name_for_frame(const unsigned char *frame, unsigned char flen) {
    unsigned char k;
    for (k = 0; k < NCMD; k++) {
        if (frame_matches_name(frame, flen, CMD_NAMES[k])) {
            return CMD_NAMES[k];
        }
    }
    return NULL;
}

int main(void) {
    rx_state_t rx;
    unsigned char buf[CMD_MAX_FRAME];
    unsigned char len;
    int rc;
    unsigned char ci, i;

    for (ci = 0; ci < NCMD; ci++) {
        char label[64];
        const char *got_name;

        rc = command_dispatch(CMD_NAMES[ci], buf, CMD_MAX_FRAME, &len);
        snprintf(label, sizeof(label), "%s dispatch rc", CMD_NAMES[ci]);
        CHECK(label, rc, CMD_OK);

        rx_init(&rx);
        for (i = 0; i < len; i++) {
            int r = rx_feed_byte(&rx, buf[i]);
            if (i < (unsigned char)(len - 1)) {
                snprintf(label, sizeof(label), "%s byte %u rc", CMD_NAMES[ci], i);
                CHECK(label, r, 0);
                snprintf(label, sizeof(label), "%s byte %u leftover", CMD_NAMES[ci], i);
                CHECK(label, rx.leftover, (int)(i + 1));
            } else {
                snprintf(label, sizeof(label), "%s last byte rc", CMD_NAMES[ci]);
                CHECK(label, r, 1);
            }
        }

        snprintf(label, sizeof(label), "%s out_count", CMD_NAMES[ci]);
        CHECK(label, rx.out_count, 1);
        snprintf(label, sizeof(label), "%s leftover", CMD_NAMES[ci]);
        CHECK(label, rx.leftover, 0);
        snprintf(label, sizeof(label), "%s rx_leftover", CMD_NAMES[ci]);
        CHECK(label, rx_leftover(&rx), 0);

        got_name = name_for_frame(rx.out_frames[0], rx.out_lens[0]);
        snprintf(label, sizeof(label), "%s roundtrip name", CMD_NAMES[ci]);
        CHECK(label, (got_name != NULL && strcmp(got_name, CMD_NAMES[ci]) == 0) ? 1 : 0, 1);
    }

    {
        unsigned char two[6];
        const char *n0, *n1;
        command_dispatch("GO_FORWARD", buf, CMD_MAX_FRAME, &len);
        for (i = 0; i < len; i++) two[i] = buf[i];
        command_dispatch("STAND_UP", buf, CMD_MAX_FRAME, &len);
        for (i = 0; i < len; i++) two[3 + i] = buf[i];

        rx_init(&rx);
        rc = rx_feed(&rx, two, 6);
        CHECK("back2back rc", rc, 2);
        CHECK("back2back leftover", rx.leftover, 0);
        CHECK("back2back count", rx.out_count, 2);

        n0 = name_for_frame(rx.out_frames[0], rx.out_lens[0]);
        n1 = name_for_frame(rx.out_frames[1], rx.out_lens[1]);
        CHECK("back2back name0", (n0 && strcmp(n0, "GO_FORWARD") == 0) ? 1 : 0, 1);
        CHECK("back2back name1", (n1 && strcmp(n1, "STAND_UP") == 0) ? 1 : 0, 1);
    }

    {
        unsigned char three[7];
        const char *n0, *n1;
        command_dispatch("STAND_UP", buf, CMD_MAX_FRAME, &len);
        for (i = 0; i < len; i++) three[i] = buf[i];
        three[3] = 0x99;
        command_dispatch("SIT_DOWN", buf, CMD_MAX_FRAME, &len);
        for (i = 0; i < len; i++) three[4 + i] = buf[i];

        rx_init(&rx);
        rc = rx_feed(&rx, three, 7);
        CHECK("stray rc", rc, 2);
        CHECK("stray leftover", rx.leftover, 0);
        CHECK("stray count", rx.out_count, 2);

        n0 = name_for_frame(rx.out_frames[0], rx.out_lens[0]);
        n1 = name_for_frame(rx.out_frames[1], rx.out_lens[1]);
        CHECK("stray name0", (n0 && strcmp(n0, "STAND_UP") == 0) ? 1 : 0, 1);
        CHECK("stray name1", (n1 && strcmp(n1, "SIT_DOWN") == 0) ? 1 : 0, 1);
    }

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}
