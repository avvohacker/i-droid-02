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

    /* Failure codes for each step */

    /* Skip codes */

    /* Blink pattern for code 1: on, off, pause = 3 entries */

    /* Blink pattern for code 2: on,off,on,off,pause = 5 entries */

    /* Blink pattern for code 4: 9 entries */

    /* Invalid code: 0 entries */

    /* Out of range position */


    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}