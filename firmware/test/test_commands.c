/* test_commands.c - Host-side tests for command dispatch
 *
 * Compile: gcc -DTEST_BUILD -I.. test_commands.c ../commands.c -o test_commands
 * Run: ./test_commands
 */

#include <stdio.h>
#include <stdlib.h>
#include "../commands.h"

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
    unsigned char buf[CMD_MAX_FRAME];
    unsigned char len;
    int rc;

    /* All eight commands now have documented frames (CMD_OK). */
    CHECK("GO_FORWARD", command_dispatch("GO_FORWARD", buf, CMD_MAX_FRAME, &len), CMD_OK);
    CHECK("STAND_UP", command_dispatch("STAND_UP", buf, CMD_MAX_FRAME, &len), CMD_OK);
    CHECK("SIT_DOWN", command_dispatch("SIT_DOWN", buf, CMD_MAX_FRAME, &len), CMD_OK);
    CHECK("HEAD_PAN_LEFT", command_dispatch("HEAD_PAN_LEFT", buf, CMD_MAX_FRAME, &len), CMD_OK);
    CHECK("HEAD_PAN_RIGHT", command_dispatch("HEAD_PAN_RIGHT", buf, CMD_MAX_FRAME, &len), CMD_OK);
    CHECK("HEAD_TILT_UP", command_dispatch("HEAD_TILT_UP", buf, CMD_MAX_FRAME, &len), CMD_OK);
    CHECK("HEAD_TILT_DOWN", command_dispatch("HEAD_TILT_DOWN", buf, CMD_MAX_FRAME, &len), CMD_OK);
    CHECK("ARM_MOVE", command_dispatch("ARM_MOVE", buf, CMD_MAX_FRAME, &len), CMD_OK);

    /* Verify filled frame bytes. */
    command_dispatch("GO_FORWARD", buf, CMD_MAX_FRAME, &len);
    CHECK("GO_FORWARD len", len, 3);
    CHECK("GO_FORWARD byte0", buf[0], 0x13);
    CHECK("GO_FORWARD byte1", buf[1], 0x41);
    CHECK("GO_FORWARD byte2", buf[2], 0x01);

    command_dispatch("HEAD_PAN_LEFT", buf, CMD_MAX_FRAME, &len);
    CHECK("HEAD_PAN_LEFT len", len, 3);
    CHECK("HEAD_PAN_LEFT byte0", buf[0], 0x13);
    CHECK("HEAD_PAN_LEFT byte1", buf[1], 0x24);
    CHECK("HEAD_PAN_LEFT byte2", buf[2], 0x01);

    command_dispatch("HEAD_PAN_RIGHT", buf, CMD_MAX_FRAME, &len);
    CHECK("HEAD_PAN_RIGHT len", len, 3);
    CHECK("HEAD_PAN_RIGHT byte0", buf[0], 0x13);
    CHECK("HEAD_PAN_RIGHT byte1", buf[1], 0x23);
    CHECK("HEAD_PAN_RIGHT byte2", buf[2], 0x01);

    command_dispatch("HEAD_TILT_UP", buf, CMD_MAX_FRAME, &len);
    CHECK("HEAD_TILT_UP len", len, 3);
    CHECK("HEAD_TILT_UP byte0", buf[0], 0x13);
    CHECK("HEAD_TILT_UP byte1", buf[1], 0x21);
    CHECK("HEAD_TILT_UP byte2", buf[2], 0x01);

    command_dispatch("HEAD_TILT_DOWN", buf, CMD_MAX_FRAME, &len);
    CHECK("HEAD_TILT_DOWN len", len, 3);
    CHECK("HEAD_TILT_DOWN byte0", buf[0], 0x13);
    CHECK("HEAD_TILT_DOWN byte1", buf[1], 0x22);
    CHECK("HEAD_TILT_DOWN byte2", buf[2], 0x01);

    command_dispatch("ARM_MOVE", buf, CMD_MAX_FRAME, &len);
    CHECK("ARM_MOVE len", len, 3);
    CHECK("ARM_MOVE byte0", buf[0], 0x13);
    CHECK("ARM_MOVE byte1", buf[1], 0x81);
    CHECK("ARM_MOVE byte2", buf[2], 0x01);

    command_dispatch("STAND_UP", buf, CMD_MAX_FRAME, &len);
    CHECK("STAND_UP len", len, 3);
    CHECK("STAND_UP byte0", buf[0], 0x13);
    CHECK("STAND_UP byte1", buf[1], 0x49);
    CHECK("STAND_UP byte2", buf[2], 0x04);

    command_dispatch("SIT_DOWN", buf, CMD_MAX_FRAME, &len);
    CHECK("SIT_DOWN len", len, 3);
    CHECK("SIT_DOWN byte0", buf[0], 0x13);
    CHECK("SIT_DOWN byte1", buf[1], 0x49);
    CHECK("SIT_DOWN byte2", buf[2], 0x08);

    /* Unknown command is refused. */
    CHECK("unknown cmd", command_dispatch("NONEXISTENT", buf, CMD_MAX_FRAME, &len), CMD_UNKNOWN);

    /* NULL name is refused. */
    CHECK("NULL name", command_dispatch(NULL, buf, CMD_MAX_FRAME, &len), CMD_UNKNOWN);

    /* NULL buffer is refused. */
    CHECK("NULL buf", command_dispatch("GO_FORWARD", NULL, CMD_MAX_FRAME, &len), CMD_UNKNOWN);

    /* NULL out_len is refused. */
    CHECK("NULL out_len", command_dispatch("GO_FORWARD", buf, CMD_MAX_FRAME, NULL), CMD_UNKNOWN);

    /* command_count returns the right number. */
    CHECK("command_count", command_count(), 8);

    /* Buffer too small: use a real command with small buffer. */
    rc = command_dispatch("GO_FORWARD", buf, 1, &len);
    CHECK("buf too small", rc, CMD_BUF_SMALL);

    /* --- Round-trip: decoded frame from the wire has same fields. --- */
    {
        unsigned char ct, addr, reg, val;
        int drc;
        command_dispatch("GO_FORWARD", buf, CMD_MAX_FRAME, &len);
        drc = chunk_decode(buf, len, &ct, &addr, &reg, &val);
        CHECK("round-trip decode rc", drc, CHUNK_OK);
        CHECK("round-trip type", ct, CHUNK_INTERNAL_WRITE1);
        CHECK("round-trip addr", addr, 2);
        CHECK("round-trip reg", reg, 1);
        CHECK("round-trip value", val, 0x01);
    }

    /* --- Malformed input on the receive path. --- */
    {
        unsigned char short_buf[2];
        unsigned char ct, addr, reg, val;
        int drc;
        short_buf[0] = CHUNK_INTERNAL_WRITE1;
        short_buf[1] = (1 << 5) | 3;
        drc = chunk_decode(short_buf, 2, &ct, &addr, &reg, &val);
        CHECK("malformed short rejected", drc, CHUNK_TOO_SHORT);
    }

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}