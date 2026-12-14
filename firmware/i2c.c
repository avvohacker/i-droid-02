/* i2c.c - I2C master for MC68HC908AP8 (MMIIC module)
 *
 * UNMEASURED / UNVERIFIED (see i2c.h):
 *   - MMFDR value for 100 kHz is a placeholder (datasheet p. 241).
 *   - I2C module addresses unknown (need bus scan).
 *   - Bus voltage unresolved.
 */

#include "i2c.h"

/* Pure arithmetic: compute the ideal divider for 100 kHz I2C.
 * Returns 0 if the rate cannot be reached exactly within range.
 * Datasheet: MMIIC has 8 selectable rates (p. 241); exact table unverified. */
unsigned int i2c_divider_for_100khz(unsigned long bus_clock_hz) {
    if (bus_clock_hz == 0) return 0;
    if (bus_clock_hz % 100000UL != 0) return 0;
    unsigned long div = bus_clock_hz / 100000UL;
    if (div == 0 || div > 255) return 0;
    return (unsigned int)div;
}

#ifndef TEST_BUILD

void i2c_init(void) {
    /* Enable MMIIC module (datasheet p. 229) */
    MMEN = 1;            /* MMCR1 bit 7: Module Enable */

    /* Set frequency divider for ~100 kHz (datasheet p. 241).
     * Bus clock = 8 MHz (datasheet p. 19, 79) (assumed; see
     * docs/research/firmware-status.md section 4.2).
     * MMBR = unknown; using 0 (lowest divider) as placeholder.
     * TODO: verify against datasheet table p. 241. */
    MMFDR = 0x00;        /* placeholder: MMBR2=0, MMBR1=0, MMBR0=0 */

    /* Clear bus busy / arbitration flags */
    MMALIF = 0;
    MMNAKIF = 0;
}

unsigned char i2c_write(unsigned char addr, const unsigned char *data, unsigned char len) {
    unsigned char i;

    /* Wait for bus free */
    while (MMBB) { }

    /* Start + address (write) */
    MMAST = 1;           /* become master */
    MMRW = 0;            /* write */
    MMADR = (addr << 1) & 0xFE;  /* 7-bit address, write bit */
    MMDTR = MMADR;

    /* Wait for transfer complete */
    while (!MMTXIF) { }

    if (MMRXAK) {
        /* NAK received */
        MMAST = 0;
        return 1;
    }

    for (i = 0; i < len; i++) {
        MMDTR = data[i];
        while (!MMTXIF) { }
        if (MMRXAK) {
            MMAST = 0;
            return 1;
        }
    }

    /* Stop condition */
    MMAST = 0;
    return 0;
}

unsigned char i2c_read(unsigned char addr, unsigned char *data, unsigned char len) {
    unsigned char i;

    while (MMBB) { }

    MMAST = 1;
    MMRW = 1;            /* read */
    MMADR = (addr << 1) | 0x01;
    MMDTR = MMADR;

    while (!MMTXIF) { }

    if (MMRXAK) {
        MMAST = 0;
        return 1;
    }

    for (i = 0; i < len; i++) {
        /* Acknowledge all but last byte */
        if (i < len - 1)
            MMTXAK = 0;
        else
            MMTXAK = 1;
        while (!MMRXBF) { }
        data[i] = MMDRR;
    }

    MMAST = 0;
    return 0;
}

#endif /* TEST_BUILD */