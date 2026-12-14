/* boot.c - Start-up self-test (MC68HC908AP8) */

#include "boot.h"

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif

/* Register addresses from datasheet p. 29, 43, 47. */
#define FLBPR_ADDR 0xFE09  /* FLASH block protect register (p. 47) */
#define SCI_BASE   0x0013  /* SCI registers start (p. 29) */
#define SCI_SCBR   0x0019  /* SCI baud rate register (p. 29) */
#define SCI_SCDR   0x0018  /* SCI data register (p. 29) */
#define SCI_SCCR1  0x0015  /* SCI control register 1 (p. 29) */
#define SCI_SCCR2  0x0016  /* SCI control register 2 (p. 29) */
#define SCI_SCISR  0x0017  /* SCI status register (p. 29) */

/* Heartbeat pin: PTB0 (example, adjust to actual board) */
#define HEARTBEAT_DDR 0x0001  /* data direction register */
#define HEARTBEAT_PORT 0x0000 /* port register */

/* Blink timing */
#define BLINK_ON_MS  200
#define BLINK_OFF_MS 200
#define BLINK_PAUSE_MS 1000

/* --- Pure logic tables (testable on host) --- */

static const int step_order[BOOT_STEP_COUNT] = {
    BOOT_STEP_RAM,
    BOOT_STEP_FLASH_PROT,
    BOOT_STEP_SERIAL,
    BOOT_STEP_HEARTBEAT,
};

int boot_step_order(int index) {
    if (index < 0 || index >= BOOT_STEP_COUNT) return -1;
    return step_order[index];
}

/* Blink pattern for a failure code N (1-4):
 * N pairs of (on 200ms, off 200ms), then (off 1000ms) pause.
 * Total entries: 2*N + 1. */
int boot_blink_len(int code) {
    if (code < 1 || code > 4) return 0;
    return 2 * code + 1;
}


