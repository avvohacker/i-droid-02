/* test_flash_hw.c - Host-side tests for flash module sequencing
 *
 * Compile: gcc -DTEST_BUILD -I.. test_flash_hw.c ../flash.c -o test_flash_hw
 * Run: ./test_flash_hw
 */

#include <stdio.h>
#include <stdlib.h>
#include "../flash.h"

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
    int i;

    /* Program sequence order (p. 44-45, section 2.5.5) */
    CHECK("prog seq 0", flash_prog_seq_step(0), PROG_STEP_SET_PGM);
    CHECK("prog seq 1", flash_prog_seq_step(1), PROG_STEP_DUMMY_WRITE);
    CHECK("prog seq 2", flash_prog_seq_step(2), PROG_STEP_SET_HVEN);
    CHECK("prog seq 3", flash_prog_seq_step(3), PROG_STEP_DATA_WRITE);
    CHECK("prog seq 4", flash_prog_seq_step(4), PROG_STEP_CLEAR_PGM);
    CHECK("prog seq 5", flash_prog_seq_step(5), PROG_STEP_CLEAR_HVEN);
    CHECK("prog seq out of range", flash_prog_seq_step(6), -1);
    CHECK("prog seq negative", flash_prog_seq_step(-1), -1);

    /* Erase sequence order (p. 43-44, section 2.5.3) */
    CHECK("erase seq 0", flash_erase_seq_step(0), ERASE_STEP_SET_ERASE);
    CHECK("erase seq 1", flash_erase_seq_step(1), ERASE_STEP_DUMMY_WRITE);
    CHECK("erase seq 2", flash_erase_seq_step(2), ERASE_STEP_SET_HVEN);
    CHECK("erase seq 3", flash_erase_seq_step(3), ERASE_STEP_CLEAR_ERASE);
    CHECK("erase seq 4", flash_erase_seq_step(4), ERASE_STEP_CLEAR_HVEN);
    CHECK("erase seq out of range", flash_erase_seq_step(5), -1);

    /* Range check: in range */
    CHECK("in range 0x0860", flash_in_range(0x0860), 1);
    CHECK("in range 0x285F", flash_in_range(0x285F), 1);
    CHECK("in range 0x1000", flash_in_range(0x1000), 1);

    /* Range check: out of range */
    CHECK("out of range 0x0000", flash_in_range(0x0000), 0);
    CHECK("out of range 0x3000", flash_in_range(0x3000), 0);
    CHECK("out of range 0x085F", flash_in_range(0x085F), 0);
    CHECK("out of range 0x2860", flash_in_range(0x2860), 0);

    /* Protection check: FLBPR = 0xFF means no protection */
    CHECK("protect 0xFF 0x0860", flash_not_protected(0x0860, 0xFF), 1);
    CHECK("protect 0xFF 0x285F", flash_not_protected(0x285F, 0xFF), 1);

    /* Protection check: $FFCF and $FFD0-$FFFF always protected */
    CHECK("protect 0xFF 0xFFCF", flash_not_protected(0xFFCF, 0xFF), 0);
    CHECK("protect 0xFF 0xFFD0", flash_not_protected(0xFFD0, 0xFF), 0);
    CHECK("protect 0xFF 0xFFFF", flash_not_protected(0xFFFF, 0xFF), 0);

    /* Protection check: FLBPR = 0x00 protects everything */
    CHECK("protect 0x00 0x0860", flash_not_protected(0x0860, 0x00), 0);
    CHECK("protect 0x00 0x285F", flash_not_protected(0x285F, 0x00), 0);

    /* Protection check: FLBPR = 0x0A protects $0A00-$FFFF */
    CHECK("protect 0x0A 0x0860", flash_not_protected(0x0860, 0x0A), 1);
    CHECK("protect 0x0A 0x0A00", flash_not_protected(0x0A00, 0x0A), 0);
    CHECK("protect 0x0A 0x285F", flash_not_protected(0x285F, 0x0A), 0);

    /* flash_program_byte refuses out of range */
    CHECK("prog range refuse", flash_program_byte(0x0000, 0x01), FLASH_ERR_RANGE);
    CHECK("prog range refuse 2", flash_program_byte(0x3000, 0x01), FLASH_ERR_RANGE);

    /* flash_erase_page refuses out of range */
    CHECK("erase range refuse", flash_erase_page(0x0000), FLASH_ERR_RANGE);

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}