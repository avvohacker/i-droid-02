/* i2c.h - I2C master for MC68HC908AP8 (MMIIC module)
 *
 * Register addresses and bit names: MC68HC908AP Family Data Sheet, Rev. 3
 *   MMIIC registers at $0048-$004F (datasheet p. 229, 241).
 *   PTB0 = SDA, PTB1 = SCL (datasheet p. 21).
 *
 * UNMEASURED / UNVERIFIED:
 *   - The MMIIC frequency divider value for 100 kHz (MMFDR) is set to a
 *     placeholder. The exact value must be checked against the baud-rate
 *     table on datasheet p. 241. The bus clock is 8 MHz (datasheet p. 19, 79)
 *     (assumed; see docs/research/firmware-status.md section 4.2).
 *   - The I2C addresses of every module on the robot bus are unknown.
 *     They must be discovered with a bus scan (measurement-protocol.md, section 5).
 *   - The bus voltage (5 V vs 7.5 V) is unresolved (slides [2][3]).
 *   - Pull-up resistor values on SDA/SCL are not documented.
 */

#ifndef I2C_H
#define I2C_H

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif

/* Pure arithmetic: divider for 100 kHz I2C from bus clock.
 * Returns 0 if the rate cannot be reached exactly. */
unsigned int i2c_divider_for_100khz(unsigned long bus_clock_hz);

#ifndef TEST_BUILD
void i2c_init(void);
unsigned char i2c_write(unsigned char addr, const unsigned char *data, unsigned char len);
unsigned char i2c_read(unsigned char addr, unsigned char *data, unsigned char len);
#endif

#endif