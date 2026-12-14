/* test_dividers.c - Host-side tests for firmware arithmetic
 *
 * Compile: gcc -DTEST_BUILD -I.. test_dividers.c ../i2c.c ../sci.c ../timing.c -o test_dividers
 * Run: ./test_dividers
 */

#include <stdio.h>
#include <stdlib.h>
#include "../i2c.h"
#include "../sci.h"
#include "../timing.h"

static int failures = 0;

#define CHECK(name, got, expected) do { \
    if ((got) != (expected)) { \
        printf("FAIL: %s: got %u, expected %u\n", (name), (unsigned)(got), (unsigned)(expected)); \
        failures++; \
    } else { \
        printf("PASS: %s = %u\n", (name), (unsigned)(got)); \
    } \
} while(0)

int main(void) {
    /* I2C divider for 100 kHz (datasheet p. 229, 241) */
    /* 8 MHz bus clock (datasheet p. 19, 79) (assumed; see
     * docs/research/firmware-status.md section 4.2): 8000000/100000 = 80 */
    CHECK("i2c 8MHz", i2c_divider_for_100khz(8000000UL), 80);
    /* 2.4576 MHz bus clock (monitor mode, p. 117): 2457600/100000 = 24.576 -> not integer */
    CHECK("i2c 2.4576MHz", i2c_divider_for_100khz(2457600UL), 0);
    /* 9.8304 MHz crystal (p. 117): 9830400/100000 = 98.304 -> not integer */
    CHECK("i2c 9.8304MHz", i2c_divider_for_100khz(9830400UL), 0);
    /* 4.9152 MHz crystal (p. 117): 4915200/100000 = 49.152 -> not integer */
    CHECK("i2c 4.9152MHz", i2c_divider_for_100khz(4915200UL), 0);
    /* 32.768 kHz crystal (p. 117): too slow */
    CHECK("i2c 32.768kHz", i2c_divider_for_100khz(32768UL), 0);
    /* 32 kHz crystal (p. 19): too slow */
    CHECK("i2c 32kHz", i2c_divider_for_100khz(32000UL), 0);
    /* zero clock: error */
    CHECK("i2c 0Hz", i2c_divider_for_100khz(0UL), 0);

    /* SCI divider for 9600 baud (datasheet p. 155) */
    /* 8 MHz assumed: nearest divider 832. Actual baud = fBUS / 1024,
     * not 9615; fBUS is not verified (see firmware/sci.c and
     * docs/research/firmware-status.md section 4.2). */
    CHECK("sci 8MHz", sci_divider_for_9600baud(8000000UL), 832);
    /* 2.4576 MHz: 2457600/9600 = 256 -> valid (16*16*1) */
    CHECK("sci 2.4576MHz", sci_divider_for_9600baud(2457600UL), 256);
    /* 9.8304 MHz: 9830400/9600 = 1024 -> valid (16*16*4) */
    CHECK("sci 9.8304MHz", sci_divider_for_9600baud(9830400UL), 1024);
    /* 4.9152 MHz: 4915200/9600 = 512 -> valid (16*8*4) */
    CHECK("sci 4.9152MHz", sci_divider_for_9600baud(4915200UL), 512);
    /* 32.768 kHz: too slow */
    CHECK("sci 32.768kHz", sci_divider_for_9600baud(32768UL), 0);
    /* 32 kHz: too slow */
    CHECK("sci 32kHz", sci_divider_for_9600baud(32000UL), 0);
    /* zero clock: error */
    CHECK("sci 0Hz", sci_divider_for_9600baud(0UL), 0);

    /* Timer modulo for 1 Hz (datasheet p. 135) */
    /* 8 MHz, prescaler 128: 8000000/128 = 62500 (assumed; see
     * docs/research/firmware-status.md section 4.2) */
    CHECK("timer 8MHz /128", timer_modulo_for_hz(8000000UL, 128, 1), 62500);
    /* 2.4576 MHz, prescaler 128: 2457600/128 = 19200 */
    CHECK("timer 2.4576MHz /128", timer_modulo_for_hz(2457600UL, 128, 1), 19200);
    /* 9.8304 MHz, prescaler 128: 9830400/128 = 76800 > 65535 -> error */
    CHECK("timer 9.8304MHz /128", timer_modulo_for_hz(9830400UL, 128, 1), 0);
    /* 32.768 kHz, prescaler 128: 32768/128 = 256 */
    CHECK("timer 32.768kHz /128", timer_modulo_for_hz(32768UL, 128, 1), 256);
    /* zero clock: error */
    CHECK("timer 0Hz", timer_modulo_for_hz(0UL, 128, 1), 0);

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}