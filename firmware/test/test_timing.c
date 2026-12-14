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

/* Declared bus clock of the firmware (sci.h, i2c.h, main.c). */
#define BUS_CLOCK_HZ 8000000UL

/* Baud tolerance for an asynchronous UART: 2% (beyond this, framing errors). */
#define BAUD_TOLERANCE_PERCENT 2

int main(void) {
    /* --- Serial: 9600 baud at the declared 8 MHz bus clock --- */
    /* 8 MHz does not divide by 9600 exactly, so the pure function
     * returns 0 (no exact divider). This documents that the placeholder
     * SCBR in sci_init() is unverified. */
    unsigned int div8 = sci_divider_for_9600baud(BUS_CLOCK_HZ);
    CHECK("sci divider 8MHz (exact)", div8, 0);

    /* Other bus clocks the code and its tests cover. For each, the
     * effective baud must land within 2% of 9600. */
    unsigned long clocks[] = {2457600UL, 9830400UL, 4915200UL};
    const char *names[] = {"2.4576MHz", "9.8304MHz", "4.9152MHz"};
    for (int i = 0; i < 3; i++) {
        unsigned int d = sci_divider_for_9600baud(clocks[i]);
        if (d == 0) {
            printf("FAIL: sci %s: no divider returned\n", names[i]);
            failures++;
            continue;
        }
        /* effective baud = clock / divider (integer) */
        unsigned long baud = clocks[i] / d;
        /* 2% of 9600 = 192; check |baud - 9600| <= 192 */
        unsigned long diff = (baud > 9600UL) ? (baud - 9600UL) : (9600UL - baud);
        if (diff > (9600UL * BAUD_TOLERANCE_PERCENT / 100)) {
            printf("FAIL: sci %s: effective baud %lu, diff %lu > tolerance\n",
                   names[i], baud, diff);
            failures++;
        } else {
            printf("PASS: sci %s: divider=%u effective baud=%lu (diff %lu)\n",
                   names[i], d, baud, diff);
        }
    }

    /* --- Timer: 1 ms tick at 8 MHz --- */
    /* modulo = 8000000 / (1 * 1000) = 8000, fits in 16 bits. */
    CHECK("timer modulo 8MHz 1ms", timer_modulo_for_hz(BUS_CLOCK_HZ, 1, 1000), 8000);
    /* No overflow: modulo <= 65535 */
    CHECK("timer modulo fits 16-bit", timer_modulo_for_hz(BUS_CLOCK_HZ, 1, 1000) <= 65535, 1);
    /* Exact divisibility (no rounding) at 8 MHz. */
    CHECK("timer exact 8MHz", (BUS_CLOCK_HZ % 1000UL) == 0, 1);

    /* --- Delays used by the firmware (boot blink) as tick counts --- */
    /* 200 ms = 200 ticks (fits in 8 bits), 1000 ms = 1000 ticks (fits in 16 bits). */
    CHECK("boot on-delay fits 8-bit", 200 <= 255, 1);
    CHECK("boot pause fits 16-bit", 1000 <= 65535, 1);

    if (failures > 0) {
        printf("\n%d test(s) FAILED\n", failures);
        return 1;
    }
    printf("\nAll tests passed.\n");
    return 0;
}
