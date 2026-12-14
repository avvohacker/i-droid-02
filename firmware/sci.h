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

/* Bus clock used by the firmware. Source: not documented ("non documentato") in
 * the available sources; 8 MHz is the maximum bus clock of the MC68HC908AP8
 * (datasheet p. 19, 79) and is the value assumed by the existing code. The
 * actual oscillator/crystal on the robot is not documented.
 * Assumed value: see docs/research/firmware-status.md section 4.2. */
#define SCI_BUS_CLOCK_HZ 8000000UL

/* Pure arithmetic: divider for 9600 baud SCI from bus clock.
 * Returns the nearest valid divider when the baud error is within 2%;
 * returns 0 when no divider keeps the error within 2%. */
unsigned int sci_divider_for_9600baud(unsigned long bus_clock_hz);

/* Pure arithmetic: SCBR register value for 9600 baud from bus clock.
 * Returns 0 when no divider keeps the error within 2%. */
unsigned char sci_scbr_for_9600baud(unsigned long bus_clock_hz);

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