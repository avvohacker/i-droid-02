/* timing.h - Pure arithmetic for timer values (MC68HC908AP8)
 *
 * No hardware registers. Compilable on PC for testing.
 */

#ifndef TIMING_H
#define TIMING_H

/* Compute timer modulo for a target frequency.
 * Returns 0 if the value cannot be reached exactly within 16 bits. */
unsigned int timer_modulo_for_hz(unsigned long bus_clock_hz,
                                unsigned int prescaler,
                                unsigned int target_hz);

#endif