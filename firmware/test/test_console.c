/* test_console.c - Host-side tests for console parser */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../console.h"
#include "../flash.h"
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

int main(void) {
    unsigned int a1, a2;

    /* Parser accepts documented commands with correct args */
    CHECK("parse read", console_parse("read 0x0860", &a1, &a2), CONSOLE_CMD_READ);
    CHECK("read addr", a1, 0x0860);

    CHECK("parse write", console_parse("write 0x0860 0x01", &a1, &a2), CONSOLE_CMD_WRITE);
    CHECK("write addr", a1, 0x0860);
    CHECK("write data", a2, 0x01);

    CHECK("parse erase", console_parse("erase 0x0860", &a1, &a2), CONSOLE_CMD_ERASE);
    CHECK("erase addr", a1, 0x0860);

    CHECK("parse heartbeat", console_parse("heartbeat", &a1, &a2), CONSOLE_CMD_HEARTBEAT);
    CHECK("parse adc", console_parse("adc 3", &a1, &a2), CONSOLE_CMD_ADC);
    CHECK("adc channel", a1, 3);
    CHECK("parse sched", console_parse("sched", &a1, &a2), CONSOLE_CMD_SCHED);
    CHECK("parse help", console_parse("help", &a1, &a2), CONSOLE_CMD_HELP);

    /* Decimal args */
    CHECK("parse decimal", console_parse("read 2144", &a1, &a2), CONSOLE_CMD_READ);
    CHECK("decimal addr", a1, 2144);

    /* Unknown command rejected */
    CHECK("unknown cmd", console_parse("foo 1 2", &a1, &a2), CONSOLE_CMD_UNKNOWN);

    /* Wrong arg counts rejected */
    CHECK("read no arg", console_parse("read", &a1, &a2), CONSOLE_CMD_UNKNOWN);
    CHECK("read extra arg", console_parse("read 1 2", &a1, &a2), CONSOLE_CMD_UNKNOWN);
    CHECK("write one arg", console_parse("write 0x0860", &a1, &a2), CONSOLE_CMD_UNKNOWN);
    CHECK("write three args", console_parse("write 1 2 3", &a1, &a2), CONSOLE_CMD_UNKNOWN);
    CHECK("heartbeat with arg", console_parse("heartbeat 1", &a1, &a2), CONSOLE_CMD_UNKNOWN);
    CHECK("adc no arg", console_parse("adc", &a1, &a2), CONSOLE_CMD_UNKNOWN);
    CHECK("sched with arg", console_parse("sched 1", &a1, &a2), CONSOLE_CMD_UNKNOWN);

    /* console_is_known */
    CHECK("known read", console_is_known("read"), 1);
    CHECK("known write", console_is_known("write"), 1);
    CHECK("unknown foo", console_is_known("foo"), 0);

    /* Write outside flash range returns same error code as library */
    CHECK("write out of range", console_do_write(0x0000, 0x01), FLASH_ERR_RANGE);
    CHECK("write out of range 2", console_do_write(0x3000, 0x01), FLASH_ERR_RANGE);

    /* Erase outside flash range returns same error code */
    CHECK("erase out of range", console_do_erase(0x0000), FLASH_ERR_RANGE);

    /* Write inside flash range returns OK (in TEST_BUILD, no-op) */
    CHECK("write in range", console_do_write(0x0860, 0x01), FLASH_OK);

    /* Help text is non-null */
    CHECK("help non-null", console_help() != NULL ? 1 : 0, 1);

    /* Receive path: decode a valid frame. */
    {
        unsigned char data[3] = { 0x13, 0x41, 0x01 };
        char dbuf[64];
        int n = console_decode_frame(data, 3, dbuf, 64);
        CHECK("console decode ok", n > 0, 1);
    }

    /* Receive path: malformed input produces "malformed" text. */
    {
        unsigned char bad[1] = { 0x13 };
        char dbuf[64];
        int n = console_decode_frame(bad, 1, dbuf, 64);
        CHECK("console malformed ok", n > 0, 1);
        CHECK("console malformed text", (strstr(dbuf, "malformed") != NULL) ? 1 : 0, 1);
    }

    /* Send command by name: each of the eight produces exact three bytes. */
    {
        struct { const char *name; unsigned char b0, b1, b2; } cases[] = {
            { "GO_FORWARD",     0x13, 0x41, 0x01 },
            { "STAND_UP",       0x13, 0x49, 0x04 },
            { "SIT_DOWN",       0x13, 0x49, 0x08 },
            { "HEAD_PAN_LEFT",  0x13, 0x24, 0x01 },
            { "HEAD_PAN_RIGHT", 0x13, 0x23, 0x01 },
            { "HEAD_TILT_UP",   0x13, 0x21, 0x01 },
            { "HEAD_TILT_DOWN", 0x13, 0x22, 0x01 },
            { "ARM_MOVE",       0x13, 0x81, 0x01 },
        };
        int ci;
        for (ci = 0; ci < 8; ci++) {
            char label[64];
            int rc;
            sci_fake_reset();
            rc = console_do_send(cases[ci].name);
            snprintf(label, sizeof(label), "send %s rc", cases[ci].name);
            CHECK(label, rc, 0);
            snprintf(label, sizeof(label), "send %s count", cases[ci].name);
            CHECK(label, (int)sci_fake_count(), 3);
            snprintf(label, sizeof(label), "send %s byte0", cases[ci].name);
            CHECK(label, sci_fake_byte(0), cases[ci].b0);
            snprintf(label, sizeof(label), "send %s byte1", cases[ci].name);
            CHECK(label, sci_fake_byte(1), cases[ci].b1);
            snprintf(label, sizeof(label), "send %s byte2", cases[ci].name);
            CHECK(label, sci_fake_byte(2), cases[ci].b2);
        }
    }

    /* Unknown name is refused. */
    CHECK("send unknown", console_do_send("FOO"), -1);

    /* Parser: empty line rejected. */
    CHECK("parse empty", console_parse("", &a1, &a2), CONSOLE_CMD_UNKNOWN);

    /* Parser: lowercase name rejected (case-sensitive). */
    CHECK("parse lowercase", console_parse("go_forward", &a1, &a2), CONSOLE_CMD_UNKNOWN);

    /* Parser: line too long does not crash and is rejected. */
    {
        char longline[256];
        memset(longline, 'A', 255);
        longline[255] = '\0';
        CHECK("parse too long", console_parse(longline, &a1, &a2), CONSOLE_CMD_UNKNOWN);
    }

    /* Parser: command names parse as CONSOLE_CMD_SEND. */
    CHECK("parse GO_FORWARD", console_parse("GO_FORWARD", &a1, &a2), CONSOLE_CMD_SEND);
    CHECK("parse STAND_UP", console_parse("STAND_UP", &a1, &a2), CONSOLE_CMD_SEND);

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}