/* test_integration.c - Host-side integration test.
 *
 * Connects console.c, commands.c, chunk.c, rx.c and the decoder (sniffer/
 * chunk decode) through one fake serial port in memory. Drives the firmware
 * the way the robot would: a command name written to the read queue, the
 * console run to end of line, then the produced bytes verified on the port.
 *
 * Compile: gcc -DTEST_BUILD -I.. test_integration.c ../console.c ../commands.c \
 *          ../chunk.c ../rx.c ../sci.c ../flash.c ../sniffer.c -o test_integration
 * Run: ./test_integration
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>

#include "../console.h"
#include "../commands.h"
#include "../chunk.h"
#include "../rx.h"
#include "../sniffer.h"
#include "../sci.h"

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

static const unsigned char EXPECTED_BYTES[8][3] = {
    { 0x13, 0x41, 0x01 },
    { 0x13, 0x49, 0x04 },
    { 0x13, 0x49, 0x08 },
    { 0x13, 0x24, 0x01 },
    { 0x13, 0x23, 0x01 },
    { 0x13, 0x21, 0x01 },
    { 0x13, 0x22, 0x01 },
    { 0x13, 0x81, 0x01 },
};

static int frame_matches_name(const unsigned char *frame, unsigned char flen,
                             const char *name) {
    unsigned char buf[CMD_MAX_FRAME];
    unsigned char len = 0;
    unsigned char i;
    if (command_dispatch(name, buf, CMD_MAX_FRAME, &len) != CMD_OK) return 0;
    if (len != flen) return 0;
    for (i = 0; i < len; i++) if (buf[i] != frame[i]) return 0;
    return 1;
}

static const char *name_for_frame(const unsigned char *frame, unsigned char flen) {
    unsigned char k;
    for (k = 0; k < NCMD; k++) {
        if (frame_matches_name(frame, flen, CMD_NAMES[k])) return CMD_NAMES[k];
    }
    return NULL;
}

static void run_console(void) {
    int guard = 0;
    while (sci_fake_input_available() && guard < 10000) {
        console_task();
        guard++;
    }
    /* Drain any trailing partial without input. */
    console_task();
}

int main(void) {
    unsigned char cmd_bytes[8][3];
    int ci, i;
    char label[96];

    /* 1. Each command name -> exactly three bytes on the port. */
    for (ci = 0; ci < (int)NCMD; ci++) {
        char line[64];
        snprintf(line, sizeof(line), "%s\n", CMD_NAMES[ci]);
        sci_fake_reset();
        sci_fake_input_push_str(line);
        run_console();

        snprintf(label, sizeof(label), "%s output count", CMD_NAMES[ci]);
        CHECK(label, (int)sci_fake_count(), 3);
        for (i = 0; i < 3; i++) {
            snprintf(label, sizeof(label), "%s byte %d", CMD_NAMES[ci], i);
            CHECK(label, sci_fake_byte(i), EXPECTED_BYTES[ci][i]);
            cmd_bytes[ci][i] = sci_fake_byte(i);
        }
    }

    /* 2. Invented command -> rejection, no byte on the bus. */
    {
        sci_fake_reset();
        sci_fake_input_push_str("NOT_A_COMMAND\n");
        run_console();
        CHECK("unknown cmd output count", (int)sci_fake_count(), 0);
        CHECK("unknown cmd send rc", console_do_send("NOT_A_COMMAND"), -1);
    }

    /* 3. Two commands in a row -> six bytes in order. */
    {
        sci_fake_reset();
        sci_fake_input_push_str("GO_FORWARD\nSTAND_UP\n");
        run_console();
        CHECK("two-in-a-row count", (int)sci_fake_count(), 6);
        /* GO_FORWARD */
        CHECK("two-in-a-row b0", sci_fake_byte(0), 0x13);
        CHECK("two-in-a-row b1", sci_fake_byte(1), 0x41);
        CHECK("two-in-a-row b2", sci_fake_byte(2), 0x01);
        /* STAND_UP */
        CHECK("two-in-a-row b3", sci_fake_byte(3), 0x13);
        CHECK("two-in-a-row b4", sci_fake_byte(4), 0x49);
        CHECK("two-in-a-row b5", sci_fake_byte(5), 0x04);
    }

    /* 4. Decode: captured bytes -> original name, via read queue. */
    for (ci = 0; ci < (int)NCMD; ci++) {
        rx_state_t rx;
        const char *got;
        char dbuf[64];
        int n;

        rx_init(&rx);
        sci_fake_reset();
        for (i = 0; i < 3; i++) sci_fake_input_push(cmd_bytes[ci][i]);
        while (sci_fake_input_available()) {
            unsigned char b = sci_getc();
            rx_feed_byte(&rx, b);
        }
        snprintf(label, sizeof(label), "%s decode out_count", CMD_NAMES[ci]);
        CHECK(label, rx.out_count, 1);
        snprintf(label, sizeof(label), "%s decode leftover", CMD_NAMES[ci]);
        CHECK(label, rx.leftover, 0);

        got = name_for_frame(rx.out_frames[0], rx.out_lens[0]);
        snprintf(label, sizeof(label), "%s decode name", CMD_NAMES[ci]);
        CHECK(label, (got != NULL && strcmp(got, CMD_NAMES[ci]) == 0) ? 1 : 0, 1);

        /* sniffer decoder must not report malformed. */
        n = sniffer_decode_frame(rx.out_frames[0], rx.out_lens[0], dbuf, 64);
        snprintf(label, sizeof(label), "%s sniffer decode", CMD_NAMES[ci]);
        CHECK(label, n > 0, 1);
        snprintf(label, sizeof(label), "%s sniffer not malformed", CMD_NAMES[ci]);
        CHECK(label, (strstr(dbuf, "malformed") == NULL) ? 1 : 0, 1);
    }

    /* 5. Stray byte between two frames must not change decoded names. */
    {
        rx_state_t rx;
        const char *n0, *n1;
        unsigned char stream[7];
        for (i = 0; i < 3; i++) stream[i] = cmd_bytes[0][i];
        stream[3] = 0x99;
        for (i = 0; i < 3; i++) stream[4 + i] = cmd_bytes[1][i];

        rx_init(&rx);
        rx_feed(&rx, stream, 7);
        CHECK("stray out_count", rx.out_count, 2);
        CHECK("stray leftover", rx.leftover, 0);

        n0 = name_for_frame(rx.out_frames[0], rx.out_lens[0]);
        n1 = name_for_frame(rx.out_frames[1], rx.out_lens[1]);
        CHECK("stray name0", (n0 && strcmp(n0, CMD_NAMES[0]) == 0) ? 1 : 0, 1);
        CHECK("stray name1", (n1 && strcmp(n1, CMD_NAMES[1]) == 0) ? 1 : 0, 1);
    }

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}
