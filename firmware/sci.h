/* sci.h - SCI1 serial port for MC68HC908AP8
 *
 * Register addresses and bit names: MC68HC908AP Family Data Sheet, Rev. 3
 *   SCI registers at $0013-$0019 (datasheet p. 155).
 *   PTB2 = TxD, PTB3 = RxD (datasheet p. 21).
 *
 * UNMEASURED / UNVERIFIED:
 *   - The SCBR value for 9600 baud is a placeholder. The exact prescaler
 *     and divider must be checked against the baud-rate table on datasheet p. 155.
 *     Bus clock = 8 MHz (datasheet p. 19, 79).
 *   - Monitor mode uses 9600 baud (datasheet p. 299).
 *   - Whether the robot uses SCI1 for a direct link to the RSC-4128 or only
 *     for monitor mode is unknown (measurement-protocol.md, section 3).
 */

#ifndef SCI_H
#define SCI_H

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif

/* Pure arithmetic: divider for 9600 baud SCI from bus clock.
 * Returns 0 if the rate cannot be reached exactly. */
unsigned int sci_divider_for_9600baud(unsigned long bus_clock_hz);

#ifndef TEST_BUILD
void sci_init(void);
void sci_putc(unsigned char c);
unsigned char sci_getc(void);
unsigned char sci_available(void);
#else
void sci_putc(unsigned char c);
unsigned char sci_getc(void);
unsigned char sci_available(void);
void sci_fake_reset(void);
unsigned int sci_fake_count(void);
unsigned char sci_fake_byte(unsigned int i);
/* Integration-test helpers: feed bytes into the fake read queue. */
void sci_fake_input_push(unsigned char c);
void sci_fake_input_push_str(const char *s);
unsigned int sci_fake_input_available(void);
#endif

#endif