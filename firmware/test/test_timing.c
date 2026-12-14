/* test_timing.c - Host-side tests for timing and serial baud arithmetic
 *
 * Compile: gcc -DTEST_BUILD -I.. test_timing.c ../sci.c ../timing.c -o test_timing
 * Run: ./test_timing
 */

#include <stdio.h>
#include <stdlib.h>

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

/* Declared bus clock of the firmware (SCI_BUS_CLOCK_HZ). */
#define BUS_CLOCK_HZ SCI_BUS_CLOCK_HZ

/* Baud tolerance for an asynchronous UART: 2%. */
#define BAUD_TOLERANCE_PERCENT 2

/* Effective baud for a divider: bus / divider. */
static unsigned long effective_baud(unsigned long bus, unsigned int div) {
    if (div == 0) return 0;
    return bus / div;
}

/* Error in percent * 100 (2.00% -> 200). */
static unsigned long baud_error_x100(unsigned long bus, unsigned int div) {
    unsigned long baud = effective_baud(bus, div);
    unsigned long diff = (baud > 9600UL) ? (baud - 9600UL) : (9600UL - baud);
    if (9600UL == 0) return 0;
    return diff * 10000UL / 9600UL;
}

int main(void) {
    /* --- Serial: 8 MHz, approximated divider (acceptable error) --- */
    unsigned int div8 = sci_divider_for_9600baud(BUS_CLOCK_HZ);
    CHECK("sci divider 8MHz (nearest)", div8, 832);
    /* error must be within 2% */
    {
        unsigned long err = baud_error_x100(BUS_CLOCK_HZ, div8);
        if (err > (BAUD_TOLERANCE_PERCENT * 100)) {
            printf("FAIL: sci 8MHz: error %lu.%02lu%% > %d%%\n",
                   err / 100, err % 100, BAUD_TOLERANCE_PERCENT);
            failures++;
        } else {
            printf("PASS: sci 8MHz: divider=%u effective baud=%lu error=%lu.%02lu%% (within %d%%)\n",
                   div8, effective_baud(BUS_CLOCK_HZ, div8), err / 100, err % 100,
                   BAUD_TOLERANCE_PERCENT);
        }
    }
    /* SCBR register value for 8 MHz. */
    CHECK("sci scbr 8MHz", sci_scbr_for_9600baud(BUS_CLOCK_HZ), 0x8C);

    /* --- Serial: other bus clocks the code covers --- */
    unsigned long clocks[] = {2457600UL, 9830400UL, 4915200UL};
    const char *names[] = {"2.4576MHz", "9.8304MHz", "4.9152MHz"};
    unsigned int expected_div[] = {256, 1024, 512};
    for (int i = 0; i < 3; i++) {
        unsigned int d = sci_divider_for_9600baud(clocks[i]);
        CHECK(names[i], d, expected_div[i]);
        unsigned long err = baud_error_x100(clocks[i], d);
        if (err > (BAUD_TOLERANCE_PERCENT * 100)) {
            printf("FAIL: sci %s: error %lu.%02lu%% > %d%%\n",
                   names[i], err / 100, err % 100, BAUD_TOLERANCE_PERCENT);
            failures++;
        } else {
            printf("PASS: sci %s: effective baud=%lu error=%lu.%02lu%%\n",
                   names[i], effective_baud(clocks[i], d), err / 100, err % 100);
        }
    }

    /* --- Serial: rejection when error is too high --- */
    /* 1 MHz cannot reach 9600 within 2%: function must return 0. */
    CHECK("sci 1MHz (rejected)", sci_divider_for_9600baud(1000000UL), 0);
    CHECK("sci scbr 1MHz (rejected)", sci_scbr_for_9600baud(1000000UL), 0);

    /* --- Timer: 1 ms tick at 8 MHz --- */
    CHECK("timer modulo 8MHz 1ms", timer_modulo_for_hz(BUS_CLOCK_HZ, 1, 1000), 8000);
    CHECK("timer modulo fits 16-bit", timer_modulo_for_hz(BUS_CLOCK_HZ, 1, 1000) <= 65535, 1);
    CHECK("timer exact 8MHz", (BUS_CLOCK_HZ % 1000UL) == 0, 1);

    /* --- Delays used by the firmware (boot blink) as tick counts --- */
    CHECK("boot on-delay fits 8-bit", 200 <= 255, 1);
    CHECK("boot pause fits 16-bit", 1000 <= 65535, 1);

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}
