/* timing.c - Pure arithmetic for timer values (MC68HC908AP8)
 *
 * No hardware registers. Compilable on PC for testing.
 */

#include "timing.h"

unsigned int timer_modulo_for_hz(unsigned long bus_clock_hz,
                                unsigned int prescaler,
                                unsigned int target_hz) {
    if (bus_clock_hz == 0 || prescaler == 0 || target_hz == 0) return 0;
    if (bus_clock_hz % ((unsigned long)prescaler * target_hz) != 0) return 0;
    unsigned long mod = bus_clock_hz / ((unsigned long)prescaler * target_hz);
    if (mod == 0 || mod > 65535UL) return 0;
    return (unsigned int)mod;
}