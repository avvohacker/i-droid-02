/* vectors.c - Reset and interrupt vectors for MC68HC908AP8
 *
 * Vector addresses: MC68HC908AP Family Data Sheet, Rev. 3
 *   Reset vector at $FFFE-$FFFF (datasheet p. 29, 30, 42).
 *   Interrupt vectors $FFD0-$FFFD (datasheet p. 29, 30).
 *
 * SDCC places the reset vector automatically in the CODEIVT area.
 */

#include <mc68hc908apxx.h>

/* Default interrupt handler */
void default_isr(void) __interrupt {
    /* do nothing */
}

/* Reset vector is placed by SDCC at 0xFFFE automatically.
 * Additional vectors can be added here as needed. */