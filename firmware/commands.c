/* commands.c - Command table and dispatcher
 *
 * One entry per documented command. Frame bytes are all unknown (no held
 * document gives byte-level command frames). dispatch() refuses to send
 * any frame whose bytes are not documented.
 */

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif
#include "commands.h"

/* Command table: one entry per documented command.
 * Each entry: { name, frame pointer, frame length }.
 * frame is NULL and frame_len is CMD_FRAME_UNKNOWN when bytes are not
 * documented. Source citation is in the comment above each entry. */

static const struct {
    const char *name;
    const unsigned char *frame;
    unsigned char frame_len;
} cmd_table[] = {
    /* "go forward" - measurement-protocol.md, section 3 (example voice command);
     * wheel motors - fascicolo 14, p. 13 */
    { "GO_FORWARD", (const unsigned char *)0, CMD_FRAME_UNKNOWN },

    /* "stand up" - fascicolo 14, p. 13 ("stand up and sit down") */
    { "STAND_UP", (const unsigned char *)0, CMD_FRAME_UNKNOWN },

    /* "sit down" - fascicolo 14, p. 13 ("stand up and sit down") */
    { "SIT_DOWN", (const unsigned char *)0, CMD_FRAME_UNKNOWN },

    /* head pan left - fascicolo 14, p. 12 ("pan (left/right rotation)") */
    { "HEAD_PAN_LEFT", (const unsigned char *)0, CMD_FRAME_UNKNOWN },

    /* head pan right - fascicolo 14, p. 12 */
    { "HEAD_PAN_RIGHT", (const unsigned char *)0, CMD_FRAME_UNKNOWN },

    /* head tilt up - fascicolo 14, p. 12 ("tilt (up/down rotation)") */
    { "HEAD_TILT_UP", (const unsigned char *)0, CMD_FRAME_UNKNOWN },

    /* head tilt down - fascicolo 14, p. 12 */
    { "HEAD_TILT_DOWN", (const unsigned char *)0, CMD_FRAME_UNKNOWN },

    /* arm motors - fascicolo 14, p. 13 */
    { "ARM_MOVE", (const unsigned char *)0, CMD_FRAME_UNKNOWN },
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