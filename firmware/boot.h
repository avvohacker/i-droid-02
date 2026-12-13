/* boot.h - Start-up self-test (MC68HC908AP8)
 *
 * Runs before the scheduler. Fixed order, each step has a numbered
 * failure code. On failure the caller blinks the code on the heartbeat pin.
 *
 * Steps that need a measurement (serial transmit, pin toggle) are skipped
 * with their own code rather than failing, because there is no way to
 * verify them without external equipment.
 */

#ifndef BOOT_H
#define BOOT_H

/* Step identifiers (execution order) */
#define BOOT_STEP_RAM        0
#define BOOT_STEP_FLASH_PROT 1
#define BOOT_STEP_SERIAL     2
#define BOOT_STEP_HEARTBEAT  3
#define BOOT_STEP_COUNT      4

/* Result codes */
#define BOOT_OK              0

/* Failure codes (stop and blink) */
#define BOOT_FAIL_RAM        1
#define BOOT_FAIL_FLASH_PROT 2
#define BOOT_FAIL_SERIAL     3
#define BOOT_FAIL_HEARTBEAT  4

/* Skip codes (step not verifiable, continue) */
#define BOOT_SKIP_SERIAL     5
#define BOOT_SKIP_HEARTBEAT  6

/* Step order: step ID at index (0..BOOT_STEP_COUNT-1) */
int boot_step_order(int index);

/* Failure code for a step ID (0 if none) */
int boot_step_fail_code(int step);

/* Skip code for a step ID (0 if none) */
int boot_step_skip_code(int step);

/* Blink pattern for a failure code.
 * Returns number of entries (state+duration pairs). */
int boot_blink_len(int code);

/* State (0=off, 1=on) at position pos in blink pattern for code. */
int boot_blink_state(int code, int pos);

/* Duration in ms at position pos in blink pattern for code. */
int boot_blink_ms(int code, int pos);

/* Run the self-test. Returns 0 on success, 1-4 on failure. */
int boot_selftest(void);

#endif