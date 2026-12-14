/* main.c - MC68HC908AP8 firmware skeleton
 *
 * Heartbeat: Timer 1 toggles PTA0 at ~1 Hz (datasheet p. 135).
 * Bus clock = 8 MHz (datasheet p. 19, 79) (assumed; see
 * docs/research/firmware-status.md section 4.2).
 * Timer 1 prescaler = 64, modulo = 62500 (0xF424).
 *
 * Modules included: I2C master, SCI1, ADC (see respective .c files).
 * All modules have unmeasured values marked "unknown" or "placeholder".
 */

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif
#include "i2c.h"
#include "sci.h"
#include "adc.h"
#include "timing.h"

#ifndef TEST_BUILD
void main(void) {
    /* PTA0 as output (datasheet p. 21: DDRA) */
    DDRA = 0x01;

    /* Initialise modules */
    i2c_init();
    sci_init();
    adc_init();

    /* Timer 1: ~1 Hz blink on PTA0 (datasheet p. 135)
     * Prescaler /128, modulo from timing arithmetic.
     * T1SC PS bits: placeholder (datasheet p. 135 table unverified). */
    unsigned int mod = timer_modulo_for_hz(8000000UL, 128, 1);
    T1MODH = (mod >> 8) & 0xFF;
    T1MODL = mod & 0xFF;
    T1SC = 0x37;   /* TRST=1, PS=111 (/128) - placeholder */

    for(;;) {
        if (T1SC & 0x80) {   /* TOF set */
            T1SC &= ~0x80;    /* clear TOF */
            PTA ^= 0x01;      /* toggle heartbeat pin */
        }
    }
}
#endif