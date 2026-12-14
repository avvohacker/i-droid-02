/* adc.c - ADC for MC68HC908AP8
 *
 * UNMEASURED / UNVERIFIED (see adc.h):
 *   - ADC channel for LM35 unknown.
 *   - ADC clock divider for 8 MHz bus clock unknown.
 */

#include "adc.h"

#ifndef TEST_BUILD
void adc_init(void) {
    /* ADC clock: bus clock / 2 (ADIV=0, ADICLK=0)
     * 8-bit mode (ADMODE=0) for simplicity.
     * Bus clock assumed (see docs/research/firmware-status.md section 4.2).
     * Datasheet p. 248. */
    ADCLK = 0x00;        /* placeholder: verify against datasheet p. 248 */
    ADCO = 0;            /* single conversion mode */
}

unsigned int adc_read(unsigned char channel) {
    /* Select channel (ADCH0-ADCH4) */
    ADSCR = (channel & 0x1F) | 0x00;  /* COCO cleared by write */

    /* Wait for conversion complete */
    while (!COCO) { }

    /* Read 10-bit result (ADRH0 high 2 bits + ADRL0 low 8 bits) */
    return ((unsigned int)(ADRH0 & 0x03) << 8) | ADRL0;
}
#endif