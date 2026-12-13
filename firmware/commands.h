/* commands.h - Command table for i-Droid 01 Motherboard firmware
 *
 * Commands are taken from the held documents (fascicolo 14, pp. 12-13;
 * measurement-protocol.md, section 3). Each entry cites its source.
 *
 * Frame bytes: six of eight commands now have documented frames from
 * docs/research/command-codes.md (bluetooth-protocol.html chunk format +
 * i2c-protocol.html register map). STAND_UP and SIT_DOWN remain unknown.
 * Entries with unknown frames carry frame_len == CMD_FRAME_UNKNOWN (0) and
 * a NULL frame pointer, so dispatch() refuses to send them.
 *
 * Register addresses and bit names: MC68HC908AP Family Data Sheet, Rev. 3.
 */

#ifndef COMMANDS_H
#define COMMANDS_H

/* Marker: frame bytes not documented. */
#define CMD_FRAME_UNKNOWN  0

/* Return codes for command_dispatch */
#define CMD_OK        0   /* frame copied to buf, out_len set */
#define CMD_UNKNOWN   1   /* command name not in table */
#define CMD_NO_FRAME  2   /* command known but frame bytes not documented */
#define CMD_BUF_SMALL 3   /* buffer too small for the frame */

/* Maximum frame size for any command. */
#define CMD_MAX_FRAME 8

/* Dispatch: look up name, copy its frame into buf.
 * Returns CMD_OK on success (*out_len set to frame length).
 * Returns CMD_UNKNOWN if name is not in the table or is NULL.
 * Returns CMD_NO_FRAME if the command is known but undocumented.
 * Returns CMD_BUF_SMALL if buf_size < frame length. */
int command_dispatch(const char *name, unsigned char *buf,
                     unsigned char buf_size, unsigned char *out_len);

/* Number of documented commands in the table. */
unsigned char command_count(void);

#endif