/* commands.c - Command table and dispatcher
 *
 * Each command holds a chunk type, internal address, register index and
 * value. Dispatch calls chunk_encode() to produce the frame bytes at
 * send time. This keeps one path for speaking: the chunk encoder.
 *
 * Frame bytes from docs/research/command-codes.md:
 *   bluetooth-protocol.html gives the InternalWrite1 chunk format
 *   (ChunkType 19). i2c-protocol.html gives module addresses and
 *   register indices. Movement values are the smallest in the documented
 *   range (our choice, documented in command-codes.md).
 *   All eight commands now have documented frames.
 */

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif
#include "commands.h"
#include "chunk.h"

/* Command table: one entry per documented command.
 * Each entry: { name, chunk_type, internal_addr, register_index, value }.
 * chunk_type == 0 means the frame is not documented. */
static const struct {
    const char *name;
    unsigned char chunk_type;
    unsigned char internal_addr;
    unsigned char register_index;
    unsigned char value;
} cmd_table[] = {
    /* GO_FORWARD - i2c-protocol.html FWD_REG + bluetooth-protocol.html
     * InternalWrite1 chunk format. Value 0x01 = slow forward.
     * Base (addr 2), FWD_REG (reg 1), value 0x01. */
    { "GO_FORWARD", CHUNK_INTERNAL_WRITE1, 2, 1, 0x01 },

    /* STAND_UP - i2c-protocol.html BASE_REG (reg 9) value 4 = Alza
     * (raise). Base (addr 2), BASE_REG (reg 9), value 4.
     * PC Control guide: key 8 = "Il robot si alza". */
    { "STAND_UP", CHUNK_INTERNAL_WRITE1, 2, 9, 0x04 },

    /* SIT_DOWN - i2c-protocol.html BASE_REG (reg 9) value 8 = Abbassa
     * (lower). Base (addr 2), BASE_REG (reg 9), value 8.
     * PC Control guide: key 2 = "Il robot si siede". */
    { "SIT_DOWN", CHUNK_INTERNAL_WRITE1, 2, 9, 0x08 },

    /* head pan left - i2c-protocol.html PAN_REG_LEFT + bluetooth-protocol
     * InternalWrite1. Value 1 = one position left.
     * Head (addr 1), PAN_REG_LEFT (reg 4), value 1. */
    { "HEAD_PAN_LEFT", CHUNK_INTERNAL_WRITE1, 1, 4, 0x01 },

    /* head pan right - i2c-protocol.html PAN_REG_RIGHT + bluetooth-protocol
     * InternalWrite1. Value 1 = one position right.
     * Head (addr 1), PAN_REG_RIGHT (reg 3), value 1. */
    { "HEAD_PAN_RIGHT", CHUNK_INTERNAL_WRITE1, 1, 3, 0x01 },

    /* head tilt up - i2c-protocol.html TILT_REG_UP + bluetooth-protocol
     * InternalWrite1. Value 1 = one position up.
     * Head (addr 1), TILT_REG_UP (reg 1), value 1. */
    { "HEAD_TILT_UP", CHUNK_INTERNAL_WRITE1, 1, 1, 0x01 },

    /* head tilt down - i2c-protocol.html TILT_REG_DOWN + bluetooth-protocol
     * InternalWrite1. Value 1 = one position down.
     * Head (addr 1), TILT_REG_DOWN (reg 2), value 1. */
    { "HEAD_TILT_DOWN", CHUNK_INTERNAL_WRITE1, 1, 2, 0x01 },

    /* arm motors - i2c-protocol.html LEFT_ARM_REG + bluetooth-protocol
     * InternalWrite1. Value 0x01 = raise, no displacement.
     * Arms (addr 4), LEFT_ARM_REG (reg 1), value 0x01. */
    { "ARM_MOVE", CHUNK_INTERNAL_WRITE1, 4, 1, 0x01 },
};

#define CMD_TABLE_SIZE (sizeof(cmd_table) / sizeof(cmd_table[0]))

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

    for (i = 0; i < CMD_TABLE_SIZE; i++) {
        if (!str_equal(name, cmd_table[i].name)) continue;

        /* Found: check if frame is documented. */
        if (cmd_table[i].chunk_type == 0) {
            *out_len = 0;
            return CMD_NO_FRAME;
        }

        /* Encode via chunk layer. */
        {
            unsigned char len = 0;
            int rc = chunk_encode(cmd_table[i].chunk_type,
                                 cmd_table[i].internal_addr,
                                 cmd_table[i].register_index,
                                 cmd_table[i].value,
                                 buf, buf_size, &len);
            if (rc == CHUNK_BUF_SMALL) {
                return CMD_BUF_SMALL;
            }
            if (rc != CHUNK_OK) {
                *out_len = 0;
                return CMD_NO_FRAME;
            }
            *out_len = len;
            return CMD_OK;
        }
    }

    *out_len = 0;
    return CMD_UNKNOWN;
}