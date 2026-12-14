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



#endif /* TEST_BUILD */