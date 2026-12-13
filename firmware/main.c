/* main.c - MC68HC908AP8 firmware skeleton
 *
 * Heartbeat: Timer 1 toggles PTA0 at ~1 Hz (datasheet p. 135).
 * Bus clock = 8 MHz (datasheet p. 19, 79).
 * Timer 1 prescaler = 64, modulo = 62500 (0xF424).
 *
 * Modules included: I2C master, SCI1, ADC (see respective .c files).
 * All modules have unmeasured values marked "unknown" or "placeholder".
 */

#include <mc68hc908apxx.h>
#include "i2c.h"
#include "sci.h"
#include "adc.h"

void main(void) {
    /* PTA0 as output (datasheet p. 21: DDRA) */
    DDRA = 0x01;

    /* Initialise modules */
    i2c_init();
    sci_init();
    adc_init();

    /* Timer 1: ~1 Hz blink on PTA0 (datasheet p. 135)
     * Prescaler /64, modulo 0xF424. */
    T1MODH = 0xF4;
    T1MODL = 0x24;
    T1SC = 0x30;   /* TRST=1, PS=100 (/64) */

    for(;;) {
        if (T1SC & 0x80) {   /* TOF set */
            T1SC &= ~0x80;    /* clear TOF */
            PTA ^= 0x01;      /* toggle heartbeat pin */
        }
    }
}