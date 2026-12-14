/* adc.h - ADC for MC68HC908AP8
 *
 * Register addresses and bit names: MC68HC908AP Family Data Sheet, Rev. 3
 *   ADC registers at $0057-$005E (datasheet p. 248).
 *   PTA0-PTA7 = ADC0-ADC7 (datasheet p. 21, 248).
 *
 * UNMEASURED / UNVERIFIED:
 *   - Which ADC channel reads the LM35 temperature sensor is unknown.
 *     The Arms controller manages the LM35 (fascicolo 8). The pin is not stated.
 *   - ADC clock divider for 8 MHz bus clock unknown (assumed; see
 *     docs/research/firmware-status.md section 4.2).
 */

#ifndef ADC_H
#define ADC_H

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif

#ifndef TEST_BUILD
void adc_init(void);
unsigned int adc_read(unsigned char channel);
#endif

#endif