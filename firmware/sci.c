/* sci.c - SCI1 serial port for MC68HC908AP8
 *
 * UNMEASURED / UNVERIFIED (see sci.h):
 *   - SCBR value for 9600 baud is a placeholder.
 *   - Direct link to RSC-4128 unconfirmed.
 */

#include "sci.h"

/* Pure arithmetic: compute the ideal divider for 9600 baud SCI.
 * SCI baud = bus / (16 * (SCR+1) * prescaler), prescaler in {1,3,4,13}.
 * Returns 0 if the rate cannot be reached exactly within range. */
unsigned int sci_divider_for_9600baud(unsigned long bus_clock_hz) {
    unsigned int prescalers[4] = {1, 3, 4, 13};
    int i;
    if (bus_clock_hz == 0) return 0;
    if (bus_clock_hz % 9600UL != 0) return 0;
    unsigned long ideal = bus_clock_hz / 9600UL;
    /* ideal must equal 16 * (SCR+1) * prescaler, SCR in 0..31 */
    for (i = 0; i < 4; i++) {
        if (ideal % (16UL * prescalers[i]) != 0) continue;
        unsigned long scr_plus_1 = ideal / (16UL * prescalers[i]);
        if (scr_plus_1 >= 1 && scr_plus_1 <= 32) {
            return (unsigned int)ideal;
        }
    }
    return 0;
}

#ifndef TEST_BUILD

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

#endif /* !TEST_BUILD */

#ifdef TEST_BUILD
/* Fake SCI for host-side tests. Captures bytes written via sci_putc into
 * fake_sci_buf, and serves bytes pushed via sci_fake_input_push* through
 * sci_getc (a FIFO read queue). */
static unsigned char fake_sci_buf[256];
static unsigned int fake_sci_pos = 0;

static unsigned char fake_sci_in[256];
static unsigned int fake_sci_in_head = 0;
static unsigned int fake_sci_in_tail = 0;
static unsigned int fake_sci_in_count = 0;

void sci_putc(unsigned char c) {
    if (fake_sci_pos < 256) {
        fake_sci_buf[fake_sci_pos++] = c;
    }
}

unsigned char sci_getc(void) {
    unsigned char c = 0;
    if (fake_sci_in_count > 0) {
        c = fake_sci_in[fake_sci_in_tail];
        fake_sci_in_tail = (fake_sci_in_tail + 1) % 256;
        fake_sci_in_count--;
    }
    return c;
}

unsigned char sci_available(void) {
    return (fake_sci_in_count > 0) ? 1 : 0;
}

void sci_fake_reset(void) {
    fake_sci_pos = 0;
    fake_sci_in_head = 0;
    fake_sci_in_tail = 0;
    fake_sci_in_count = 0;
}

unsigned int sci_fake_count(void) {
    return fake_sci_pos;
}

unsigned char sci_fake_byte(unsigned int i) {
    if (i < fake_sci_pos) return fake_sci_buf[i];
    return 0;
}

void sci_fake_input_push(unsigned char c) {
    if (fake_sci_in_count < 256) {
        fake_sci_in[fake_sci_in_head] = c;
        fake_sci_in_head = (fake_sci_in_head + 1) % 256;
        fake_sci_in_count++;
    }
}

void sci_fake_input_push_str(const char *s) {
    if (!s) return;
    while (*s) {
        sci_fake_input_push((unsigned char)*s);
        s++;
    }
}

unsigned int sci_fake_input_available(void) {
    return fake_sci_in_count;
}
#endif /* TEST_BUILD */