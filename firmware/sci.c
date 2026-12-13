/* sci.c - SCI1 serial port for MC68HC908AP8
 *
 * UNMEASURED / UNVERIFIED (see sci.h):
 *   - SCBR value for 9600 baud is a placeholder.
 *   - Direct link to RSC-4128 unconfirmed.
 */

#include "sci.h"

void sci_init(void) {
    /* Enable SCI, 8-bit, no parity (datasheet p. 155) */
    ENSCI = 1;           /* SCC1 bit 6: Enable SCI */
    LOOPS = 0;           /* SCC1 bit 7: Normal (not loopback) */
    M = 0;               /* SCC1 bit 4: 8-bit mode */
    PEN = 0;             /* SCC1 bit 1: No parity */

    /* Baud rate: 9600 (datasheet p. 155, 299)
     * Bus clock = 8 MHz (datasheet p. 19, 79).
     * SCP and SCR values: unknown. Using placeholder 0x02.
     * TODO: verify against datasheet table p. 155. */
    SCBR = 0x02;         /* placeholder */

    /* Enable transmitter and receiver */
    TE = 1;              /* SCC2 bit 3 */
    RE = 1;              /* SCC2 bit 2 */
}

void sci_putc(unsigned char c) {
    while (!SCTE) { }    /* wait for transmit buffer empty */
    SCDR = c;
}

unsigned char sci_getc(void) {
    while (!SCRF) { }    /* wait for receive buffer full */
    return SCDR;
}

unsigned char sci_available(void) {
    return SCRF ? 1 : 0;
}