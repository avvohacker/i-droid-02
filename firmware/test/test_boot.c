/* test_boot.c - Host-side tests for boot self-test */

#include <stdio.h>
#include <stdlib.h>
#include "../boot.h"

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

    /* Step order (p. not applicable - fixed order) */
    CHECK("step 0", boot_step_order(0), BOOT_STEP_RAM);
    CHECK("step 1", boot_step_order(1), BOOT_STEP_FLASH_PROT);
    CHECK("step 2", boot_step_order(2), BOOT_STEP_SERIAL);
    CHECK("step 3", boot_step_order(3), BOOT_STEP_HEARTBEAT);
    CHECK("step out of range", boot_step_order(4), -1);
    CHECK("step negative", boot_step_order(-1), -1);

    /* Failure codes for each step */
    CHECK("fail code RAM", boot_step_fail_code(BOOT_STEP_RAM), BOOT_FAIL_RAM);
    CHECK("fail code flash", boot_step_fail_code(BOOT_STEP_FLASH_PROT), BOOT_FAIL_FLASH_PROT);
    CHECK("fail code serial", boot_step_fail_code(BOOT_STEP_SERIAL), BOOT_FAIL_SERIAL);
    CHECK("fail code heartbeat", boot_step_fail_code(BOOT_STEP_HEARTBEAT), BOOT_FAIL_HEARTBEAT);
    CHECK("fail code invalid", boot_step_fail_code(99), 0);

    /* Skip codes */
    CHECK("skip code serial", boot_step_skip_code(BOOT_STEP_SERIAL), BOOT_SKIP_SERIAL);
    CHECK("skip code heartbeat", boot_step_skip_code(BOOT_STEP_HEARTBEAT), BOOT_SKIP_HEARTBEAT);
    CHECK("skip code RAM", boot_step_skip_code(BOOT_STEP_RAM), 0);
    CHECK("skip code flash", boot_step_skip_code(BOOT_STEP_FLASH_PROT), 0);

    /* Blink pattern for code 1: on, off, pause = 3 entries */
    CHECK("blink len 1", boot_blink_len(1), 3);
    CHECK("blink state 1[0]", boot_blink_state(1, 0), 1);
    CHECK("blink state 1[1]", boot_blink_state(1, 1), 0);
    CHECK("blink state 1[2]", boot_blink_state(1, 2), 0);
    CHECK("blink ms 1[0]", boot_blink_ms(1, 0), 200);
    CHECK("blink ms 1[1]", boot_blink_ms(1, 1), 200);
    CHECK("blink ms 1[2]", boot_blink_ms(1, 2), 1000);

    /* Blink pattern for code 2: on,off,on,off,pause = 5 entries */
    CHECK("blink len 2", boot_blink_len(2), 5);
    CHECK("blink state 2[0]", boot_blink_state(2, 0), 1);
    CHECK("blink state 2[1]", boot_blink_state(2, 1), 0);
    CHECK("blink state 2[2]", boot_blink_state(2, 2), 1);
    CHECK("blink state 2[3]", boot_blink_state(2, 3), 0);
    CHECK("blink state 2[4]", boot_blink_state(2, 4), 0);

    /* Blink pattern for code 4: 9 entries */
    CHECK("blink len 4", boot_blink_len(4), 9);

    /* Invalid code: 0 entries */
    CHECK("blink len 0", boot_blink_len(0), 0);
    CHECK("blink len 5", boot_blink_len(5), 0);

    /* Out of range position */
    CHECK("blink state oor", boot_blink_state(1, 5), 0);
    CHECK("blink ms oor", boot_blink_ms(1, 5), 0);

    /* Self-test returns OK in TEST_BUILD */
    CHECK("selftest ok", boot_selftest(), BOOT_OK);

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}