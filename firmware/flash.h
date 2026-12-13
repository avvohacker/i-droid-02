/* flash.h - FLASH programming for MC68HC908AP8
 *
 * Register addresses and bit names: MC68HC908AP Family Data Sheet, Rev. 3.
 *   FLCR at $FE08 (p. 43, Figure 2-3): HVEN(bit3), MASS(bit2), ERASE(bit1), PGM(bit0).
 *   FLBPR at $FE09 (p. 47, Figure 2-5): BPR[7:0].
 *   Flash range: $0860-$285F (p. 19, 30, 42).
 *
 * Sequences: p. 43-45, sections 2.5.3-2.5.5.
 * Timing values: tnvs 5us, terase 20ms, tme 200ms, tpgs 10us, tprog 20-40us,
 *   tnvh 5us, tnvh1 100us, trcv 1us. (pp. 43-45)
 */

#ifndef FLASH_H
#define FLASH_H

#define FLASH_OK          0
#define FLASH_ERR_RANGE   1  /* address outside $0860-$285F */
#define FLASH_ERR_PROTECT 2  /* FLBPR forbids the operation */
#define FLASH_ERR_PARAM   3  /* invalid parameter */

#define FLASH_START 0x0860
#define FLASH_END   0x285F

/* Program a single byte at address. Returns FLASH_OK or error code.
 * Sequence: p. 44-45, section 2.5.5. */
int flash_program_byte(unsigned int address, unsigned char data);

/* Erase a 512-byte page containing address. Returns FLASH_OK or error code.
 * Sequence: p. 43-44, section 2.5.3. */
int flash_erase_page(unsigned int address);

/* Mass erase entire flash. Returns FLASH_OK or error code.
 * Sequence: p. 44, section 2.5.4. */
int flash_erase_mass(void);

/* Check if an address is within flash range. */
int flash_in_range(unsigned int address);

/* Check if protection register allows operation at address.
 * Returns 1 if allowed, 0 if protected. */
int flash_not_protected(unsigned int address, unsigned char flbpr);

/* --- Pure sequencing (testable on host) --- */

/* Step identifiers for the program sequence. */
#define PROG_STEP_SET_PGM    0
#define PROG_STEP_DUMMY_WRITE 1
#define PROG_STEP_SET_HVEN   2
#define PROG_STEP_DATA_WRITE 3
#define PROG_STEP_CLEAR_PGM  4
#define PROG_STEP_CLEAR_HVEN 5

/* Step identifiers for the page erase sequence. */
#define ERASE_STEP_SET_ERASE  0
#define ERASE_STEP_DUMMY_WRITE 1
#define ERASE_STEP_SET_HVEN   2
#define ERASE_STEP_CLEAR_ERASE 3
#define ERASE_STEP_CLEAR_HVEN 4

/* Number of steps in each sequence. */
#define PROG_SEQ_LEN 6
#define ERASE_SEQ_LEN 5

/* Get the program sequence step at index (0..PROG_SEQ_LEN-1). */
int flash_prog_seq_step(int index);

/* Get the erase sequence step at index (0..ERASE_SEQ_LEN-1). */
int flash_erase_seq_step(int index);

#endif