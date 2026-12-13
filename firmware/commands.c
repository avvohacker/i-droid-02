/* commands.c - Command table and dispatcher
 *
 * Frame bytes from docs/research/command-codes.md:
 *   bluetooth-protocol.html gives the InternalWrite1 chunk format
 *   (ChunkType 19). i2c-protocol.html gives module addresses and
 *   register indices. Movement values are the smallest in the documented
 *   range (our choice, documented in command-codes.md).
 *   STAND_UP and SIT_DOWN have no register mapping: they stay empty.
 */

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif
#include "commands.h"

/* Command table: one entry per documented command.
 * Each entry: { name, frame pointer, frame length }.
 * frame is NULL and frame_len is CMD_FRAME_UNKNOWN when bytes are not
 * documented. Source citation is in the comment above each entry. */

/* Frame bytes from docs/research/command-codes.md.
 * All filled frames use InternalWrite1 (ChunkType 19): 3 bytes.
 * byte 0 = 19, byte 1 = (InternalAddress << 5) | RegisterIndex,
 * byte 2 = RegisterValue1. */

/* GO_FORWARD: Base (addr 2), FWD_REG (reg 1), value 0x01 (slow) */
static const unsigned char frame_go_forward[] = { 0x13, 0x41, 0x01 };

/* HEAD_PAN_LEFT: Head (addr 1), PAN_REG_LEFT (reg 4), value 1 */
static const unsigned char frame_head_pan_left[] = { 0x13, 0x24, 0x01 };

/* HEAD_PAN_RIGHT: Head (addr 1), PAN_REG_RIGHT (reg 3), value 1 */
static const unsigned char frame_head_pan_right[] = { 0x13, 0x23, 0x01 };

/* HEAD_TILT_UP: Head (addr 1), TILT_REG_UP (reg 1), value 1 */
static const unsigned char frame_head_tilt_up[] = { 0x13, 0x21, 0x01 };

/* HEAD_TILT_DOWN: Head (addr 1), TILT_REG_DOWN (reg 2), value 1 */
static const unsigned char frame_head_tilt_down[] = { 0x13, 0x22, 0x01 };

/* ARM_MOVE: Arms (addr 4), LEFT_ARM_REG (reg 1), value 0x01 (raise) */
static const unsigned char frame_arm_move[] = { 0x13, 0x81, 0x01 };

static const struct {
    const char *name;
    const unsigned char *frame;
    unsigned char frame_len;
} cmd_table[] = {
    /* GO_FORWARD - i2c-protocol.html FWD_REG + bluetooth-protocol.html
     * InternalWrite1 chunk format. Value 0x01 = slow forward. */
    { "GO_FORWARD", frame_go_forward, 3 },

    /* "stand up" - fascicolo 14, p. 13. No register mapping in either
     * source. Frame stays unknown. */
    { "STAND_UP", (const unsigned char *)0, CMD_FRAME_UNKNOWN },

    /* "sit down" - fascicolo 14, p. 13. No register mapping. */
    { "SIT_DOWN", (const unsigned char *)0, CMD_FRAME_UNKNOWN },

    /* head pan left - i2c-protocol.html PAN_REG_LEFT + bluetooth-protocol
     * InternalWrite1. Value 1 = one position left. */
    { "HEAD_PAN_LEFT", frame_head_pan_left, 3 },

    /* head pan right - i2c-protocol.html PAN_REG_RIGHT + bluetooth-protocol
     * InternalWrite1. Value 1 = one position right. */
    { "HEAD_PAN_RIGHT", frame_head_pan_right, 3 },

    /* head tilt up - i2c-protocol.html TILT_REG_UP + bluetooth-protocol
     * InternalWrite1. Value 1 = one position up. */
    { "HEAD_TILT_UP", frame_head_tilt_up, 3 },

    /* head tilt down - i2c-protocol.html TILT_REG_DOWN + bluetooth-protocol
     * InternalWrite1. Value 1 = one position down. */
    { "HEAD_TILT_DOWN", frame_head_tilt_down, 3 },

    /* arm motors - i2c-protocol.html LEFT_ARM_REG + bluetooth-protocol
     * InternalWrite1. Value 0x01 = raise, no displacement. */
    { "ARM_MOVE", frame_arm_move, 3 },
};

#define CMD_TABLE_SIZE (sizeof(cmd_table) / sizeof(cmd_table[0]))

#ifdef TEST_BUILD
/* Test-only entry with a known 2-byte frame, for buffer-size testing.
 * This entry is NOT in the production table; it exists only to exercise
 * the CMD_BUF_SMALL path in host tests. */
static const unsigned char test_frame[] = { 0xAB, 0xCD };
static const struct {
    const char *name;
    const unsigned char *frame;
    unsigned char frame_len;
} test_cmd = { "TEST_CMD", test_frame, 2 };
#endif

unsigned char command_count(void) {
    return (unsigned char)CMD_TABLE_SIZE;
}

/* Manual string comparison (no library dependency). */
static unsigned char str_equal(const char *a, const char *b) {
    while (*a && *b) {
        if (*a != *b) return 0;
        a++;
        b++;
    }
    return (*a == *b);
}

int command_dispatch(const char *name, unsigned char *buf,
                     unsigned char buf_size, unsigned char *out_len) {
    unsigned char i;

    if (name == 0 || buf == 0 || out_len == 0) {
        return CMD_UNKNOWN;
    }

    /* Test-only entry (host tests only). */
#ifdef TEST_BUILD
    if (str_equal(name, test_cmd.name)) {
        if (test_cmd.frame_len == CMD_FRAME_UNKNOWN ||
            test_cmd.frame == 0) {
            *out_len = 0;
            return CMD_NO_FRAME;
        }
        if (buf_size < test_cmd.frame_len) {
            return CMD_BUF_SMALL;
        }
        {
            unsigned char j;
            for (j = 0; j < test_cmd.frame_len; j++) {
                buf[j] = test_cmd.frame[j];
            }
        }
        *out_len = test_cmd.frame_len;
        return CMD_OK;
    }
#endif

    for (i = 0; i < CMD_TABLE_SIZE; i++) {
        if (!str_equal(name, cmd_table[i].name)) continue;

        /* Found: check if frame is documented. */
        if (cmd_table[i].frame_len == CMD_FRAME_UNKNOWN ||
            cmd_table[i].frame == 0) {
            *out_len = 0;
            return CMD_NO_FRAME;
        }

        if (buf_size < cmd_table[i].frame_len) {
            return CMD_BUF_SMALL;
        }

        {
            unsigned char j;
            for (j = 0; j < cmd_table[i].frame_len; j++) {
                buf[j] = cmd_table[i].frame[j];
            }
        }
        *out_len = cmd_table[i].frame_len;
        return CMD_OK;
    }

    *out_len = 0;
    return CMD_UNKNOWN;
}