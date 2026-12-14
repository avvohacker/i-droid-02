/* console.h - Line-based serial console (MC68HC908AP8)
 *
 * Built on the scheduler: console_task() is a periodic task that reads
 * serial input, parses a line, and runs one of a fixed set of commands.
 *
 * Every command that writes or erases flash calls the guarded functions
 * in flash.c (flash_program_byte, flash_erase_page). The console cannot
 * bypass those refusals: an out-of-range address or a protected block
 * returns the same error code the library returns. This matters because
 * the console is the one path a person on the bench can use to damage the
 * chip; routing through the guarded library keeps the safety rules in one
 * place instead of duplicating them.
 *
 * Build flag: CONSOLE=1 (like SNIFFER=1). Not included in the default
 * production image.
 *
 * Commands: read, write, erase, heartbeat, adc, sched, help,
 * and the eight robot command names (GO_FORWARD, STAND_UP, etc.).
 */

#ifndef CONSOLE_H
#define CONSOLE_H

#ifndef TEST_BUILD
#define CONSOLE_REENTRANT __reentrant
#else
#define CONSOLE_REENTRANT
#endif

#include "flash.h"
#include "chunk.h"

/* Command types returned by console_parse */
typedef enum {
    CONSOLE_CMD_READ = 0,
    CONSOLE_CMD_WRITE,
    CONSOLE_CMD_ERASE,
    CONSOLE_CMD_HEARTBEAT,
    CONSOLE_CMD_ADC,
    CONSOLE_CMD_SCHED,
    CONSOLE_CMD_HELP,
    CONSOLE_CMD_SEND,
    CONSOLE_CMD_UNKNOWN,
} console_cmd_t;

/* Parse a line into a command and up to two hex/decimal arguments.
 * Returns CONSOLE_CMD_UNKNOWN for unknown command or wrong arg count.
 * Sets *arg1 and *arg2 when not NULL. */
console_cmd_t console_parse(const char *line,
                            unsigned int *arg1, unsigned int *arg2) CONSOLE_REENTRANT;

/* Returns 1 if name is a known command. */
int console_is_known(const char *name);

/* Help text listing all commands. */
const char *console_help(void);

/* Execute individual commands. Return codes match flash.c where applicable. */
int console_do_read(unsigned int addr, unsigned char *out);
int console_do_write(unsigned int addr, unsigned char data) CONSOLE_REENTRANT;
int console_do_erase(unsigned int addr);
int console_do_heartbeat(void);
int console_do_adc(unsigned char channel, unsigned int *out);

/* Send a robot command by name: build the frame via the chunk encoder
 * and write each byte to the SCI port. Returns 0 on success,
 * -1 if the name is unknown. */
int console_do_send(const char *name);

/* Console task body (called by scheduler). */
void console_task(void);

/* Decode a frame's bytes and format as human-readable text.
 * Uses chunk_decode. On success prints fields + raw bytes.
 * On failure prints "malformed: <reason> raw=...".
 * Returns number of characters written. */
int console_decode_frame(const unsigned char *data, unsigned char data_len,
                        char *buf, unsigned char buf_size) CONSOLE_REENTRANT;

#endif