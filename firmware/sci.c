/* sci.c - SCI1 serial port for MC68HC908AP8
 *
 * UNMEASURED / UNVERIFIED (see sci.h):
 *   - SCBR value for 9600 baud is a placeholder.
 *   - Direct link to RSC-4128 unconfirmed.
 */

#include "sci.h"

#if defined(TEST_BUILD) || defined(CONSOLE)
/* Pure arithmetic: choose a divider for 9600 baud SCI.
 * SCI baud = bus / (16 * (SCR+1) * prescaler), prescaler in {1,3,4,13},
 * SCR in 0..31. When no divider gives exactly 9600 baud, the nearest one
 * is chosen; it is accepted only if the resulting baud error is within 2%.
 * Returns 0 when no divider keeps the error within 2%. */
unsigned int sci_divider_for_9600baud(unsigned long bus_clock_hz) {
    unsigned int prescalers[4] = {1, 3, 4, 13};
    int i, s;
    if (bus_clock_hz == 0) return 0;
    unsigned int best_den = 0;
    unsigned long best_diff = 0;
    int have = 0;
    for (i = 0; i < 4; i++) {
        for (s = 0; s < 32; s++) {
            unsigned long den = 16UL * (unsigned long)(s + 1) * prescalers[i];
            unsigned long prod = 9600UL * den;
            unsigned long diff = (bus_clock_hz > prod) ? (bus_clock_hz - prod) : (prod - bus_clock_hz);
            if (!have || diff < best_diff) {
                best_diff = diff;
                best_den = (unsigned int)den;
                have = 1;
            }
        }
    }
    if (!have) return 0;
    /* Accept only if the baud error is within 2%. */
    /* error% = best_diff * 100 / (9600 * best_den) */
    unsigned long denom = 9600UL * (unsigned long)best_den;
    if (denom == 0) return 0;
    unsigned long err_percent_x100 = best_diff * 10000UL / denom; /* 2.00% = 200 */
    if (err_percent_x100 > 200) return 0;
    return best_den;
}
#else
unsigned int sci_divider_for_9600baud(unsigned long bus_clock_hz) {
    (void)bus_clock_hz;
    return 0;
}
#endif

#if defined(TEST_BUILD)
/* Pure arithmetic: SCBR register value for 9600 baud from bus clock.
 * Returns 0 when no divider keeps the error within 2%. */
unsigned char sci_scbr_for_9600baud(unsigned long bus_clock_hz) {
    unsigned int prescalers[4] = {1, 3, 4, 13};
    int i, s;
    if (bus_clock_hz == 0) return 0;
    unsigned int best_den = 0;
    unsigned long best_diff = 0;
    int best_scp = 0, best_scr = 0;
    int have = 0;
    for (i = 0; i < 4; i++) {
        for (s = 0; s < 32; s++) {
            unsigned long den = 16UL * (unsigned long)(s + 1) * prescalers[i];
            unsigned long prod = 9600UL * den;
            unsigned long diff = (bus_clock_hz > prod) ? (bus_clock_hz - prod) : (prod - bus_clock_hz);
            if (!have || diff < best_diff) {
                best_diff = diff;
                best_den = (unsigned int)den;
                best_scp = i;
                best_scr = s;
                have = 1;
            }
        }
    }
    if (!have) return 0;
    unsigned long denom = 9600UL * (unsigned long)best_den;
    if (denom == 0) return 0;
    unsigned long err_percent_x100 = best_diff * 10000UL / denom;
    if (err_percent_x100 > 200) return 0;
    return (unsigned char)((best_scp << 6) | best_scr);
}
#else
unsigned char sci_scbr_for_9600baud(unsigned long bus_clock_hz) {
    (void)bus_clock_hz;
    return 0;
}
#endif

#ifndef TEST_BUILD

void sci_init(void) {
    /* Enable SCI, 8-bit, no parity (datasheet p. 155) */
    ENSCI = 1;           /* SCC1 bit 6: Enable SCI */
    LOOPS = 0;           /* SCC1 bit 7: Normal (not loopback) */
    M = 0;               /* SCC1 bit 4: 8-bit mode */
    PEN = 0;             /* SCC1 bit 1: No parity */

    /* Baud rate: target 9600 (datasheet p. 155, 299).
     * Bus clock = SCI_BUS_CLOCK_HZ (source: non documentato; not verified).
     * SCBR = 0x8C. With the manual formula (p. 177-178:
     * baud = SCI clock / (64 x PD x BD)) and PD=1, BD=16 (SCP=00,
     * SCR=100 in 0x8C), the actual baud is fBUS / 1024. The 9615 baud
     * claim that used a divisor of 16 was wrong. The real fBUS is not
     * set by this firmware (no CGM/CONFIG write); it depends on the
     * oscillator/crystal mounted and the MOR value ($FFCF), so the real
     * baud cannot be computed from the repository. Written as a constant
     * to keep the direct-page (DSEG) footprint unchanged.
     * Assumed value: see docs/research/firmware-status.md section 4.2. */
    SCBR = 0x8C;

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