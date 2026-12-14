/* console.c - Line-based serial console (MC68HC908AP8) */

#include "console.h"
#include "scheduler.h"
#include "chunk.h"

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif

/* --- String helpers (no library dependency) --- */

static int str_equal(const char *a, const char *b) {
    while (*a && *b) {
        if (*a != *b) return 0;
        a++;
        b++;
    }
    return *a == *b;
}

static int parse_number(const char *s, unsigned int *out) {
    unsigned int val = 0;
    int has_digits = 0;
    /* Skip leading spaces */
    while (*s == ' ') s++;
    if (*s == '0' && (s[1] == 'x' || s[1] == 'X')) {
        s += 2;
        while ((*s >= '0' && *s <= '9') ||
               (*s >= 'a' && *s <= 'f') ||
               (*s >= 'A' && *s <= 'F')) {
            val = val * 16;
            if (*s >= '0' && *s <= '9') val += *s - '0';
            else if (*s >= 'a' && *s <= 'f') val += *s - 'a' + 10;
            else val += *s - 'A' + 10;
            s++;
            has_digits = 1;
        }
    } else {
        while (*s >= '0' && *s <= '9') {
            val = val * 10 + (*s - '0');
            s++;
            has_digits = 1;
        }
    }
    if (!has_digits) return 0;
    *out = val;
    return 1;
}

/* --- Parser --- */

console_cmd_t console_parse(const char *line, unsigned int *arg1,
                           unsigned int *arg2) {
    char cmd[16];
    int ci = 0;
    const char *p = line;
    unsigned int a1 = 0, a2 = 0;
    int nargs = 0;

    if (!line) return CONSOLE_CMD_UNKNOWN;

    /* Skip leading spaces */
    while (*p == ' ') p++;

    /* Read command name */
    while (*p && *p != ' ' && ci < 15) {
        cmd[ci++] = *p++;
    }
    cmd[ci] = '\0';

    /* Skip spaces */
    while (*p == ' ') p++;

    /* Parse first arg */
    if (*p) {
        if (!parse_number(p, &a1)) return CONSOLE_CMD_UNKNOWN;
        nargs++;
        /* Advance past number */
        while (*p && *p != ' ') p++;
        while (*p == ' ') p++;
        /* Parse second arg */
        if (*p) {
            if (!parse_number(p, &a2)) return CONSOLE_CMD_UNKNOWN;
            nargs++;
            /* Advance past number */
            while (*p && *p != ' ') p++;
            while (*p == ' ') p++;
            /* Reject trailing garbage */
            if (*p) return CONSOLE_CMD_UNKNOWN;
        }
    }

    if (str_equal(cmd, "read")) {
        if (nargs != 1) return CONSOLE_CMD_UNKNOWN;
        if (arg1) *arg1 = a1;
        return CONSOLE_CMD_READ;
    }
    if (str_equal(cmd, "write")) {
        if (nargs != 2) return CONSOLE_CMD_UNKNOWN;
        if (arg1) *arg1 = a1;
        if (arg2) *arg2 = a2;
        return CONSOLE_CMD_WRITE;
    }
    if (str_equal(cmd, "erase")) {
        if (nargs != 1) return CONSOLE_CMD_UNKNOWN;
        if (arg1) *arg1 = a1;
        return CONSOLE_CMD_ERASE;
    }
    if (str_equal(cmd, "heartbeat")) {
        if (nargs != 0) return CONSOLE_CMD_UNKNOWN;
        return CONSOLE_CMD_HEARTBEAT;
    }
    if (str_equal(cmd, "adc")) {
        if (nargs != 1) return CONSOLE_CMD_UNKNOWN;
        if (arg1) *arg1 = a1;
        return CONSOLE_CMD_ADC;
    }
    if (str_equal(cmd, "sched")) {
        if (nargs != 0) return CONSOLE_CMD_UNKNOWN;
        return CONSOLE_CMD_SCHED;
    }
    if (str_equal(cmd, "help")) {
        if (nargs != 0) return CONSOLE_CMD_UNKNOWN;
        return CONSOLE_CMD_HELP;
    }
    return CONSOLE_CMD_UNKNOWN;
}

int console_is_known(const char *name) {
    if (str_equal(name, "read")) return 1;
    if (str_equal(name, "write")) return 1;
    if (str_equal(name, "erase")) return 1;
    if (str_equal(name, "heartbeat")) return 1;
    if (str_equal(name, "adc")) return 1;
    if (str_equal(name, "sched")) return 1;
    if (str_equal(name, "help")) return 1;
    return 0;
}

const char *console_help(void) {
    return "Commands:\n"
           "  read <addr>          Read byte from flash\n"
           "  write <addr> <data>  Program byte to flash\n"
           "  erase <addr>         Erase 512-byte page\n"
           "  heartbeat            Toggle heartbeat pin\n"
           "  adc <channel>        Read ADC channel\n"
           "  sched                Print scheduler table\n"
           "  help                 This list\n";
}

/* --- Command implementations --- */

int console_do_read(unsigned int addr, unsigned char *out) {
    (void)addr;
#ifndef TEST_BUILD
    if (out) *out = *((volatile unsigned char *)addr);
#else
    if (out) *out = 0;
#endif
    return 0;
}

int console_do_write(unsigned int addr, unsigned char data) {
    /* Goes through the guarded flash function. */
    return flash_program_byte(addr, data);
}

int console_do_erase(unsigned int addr) {
    /* Goes through the guarded flash function. */
    return flash_erase_page(addr);
}

int console_do_heartbeat(void) {
#ifndef TEST_BUILD
    /* Toggle heartbeat pin */
    volatile unsigned char *port = (volatile unsigned char *)0x0000;
    *port ^= 0x01;
#endif
    return 0;
}

int console_do_adc(unsigned char channel, unsigned int *out) {
    (void)channel;
#ifndef TEST_BUILD
    /* Read ADC channel - placeholder, not verified */
    if (out) *out = 0;
#else
    if (out) *out = 0;
#endif
    return 0;
}

/* --- Decode received frame --- */

int console_decode_frame(const unsigned char *data, unsigned char data_len,
                        char *buf, unsigned char buf_size) {
    return chunk_decode_format(data, data_len, buf, buf_size);
}

/* --- Console task --- */

#ifndef TEST_BUILD
static char line_buf[64];
static unsigned char line_pos = 0;

void console_task(void) {
    /* Read serial input (non-blocking), accumulate line, dispatch */
    /* Placeholder: actual serial read depends on SCI registers */
    (void)line_buf;
    (void)line_pos;
}
#else
void console_task(void) {
    /* No-op on host */
}
#endif