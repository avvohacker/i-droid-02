/* flash.c - FLASH programming for MC68HC908AP8 */

#include "flash.h"

#ifndef TEST_BUILD
#include <mc68hc908apxx.h>
#endif

/* Register addresses from datasheet p. 29, 43, 47. */
#define FLCR_ADDR  0xFE08  /* FLASH control register (p. 43) */
#define FLBPR_ADDR 0xFE09  /* FLASH block protect register (p. 47) */

/* FLCR bits (p. 43, Figure 2-3) */
#define FLCR_HVEN  0x08
#define FLCR_MASS  0x04
#define FLCR_ERASE 0x02
#define FLCR_PGM   0x01

/* --- Pure sequencing tables (testable on host) --- */

static const int prog_seq[PROG_SEQ_LEN] = {
    PROG_STEP_SET_PGM,
    PROG_STEP_DUMMY_WRITE,
    PROG_STEP_SET_HVEN,
    PROG_STEP_DATA_WRITE,
    PROG_STEP_CLEAR_PGM,
    PROG_STEP_CLEAR_HVEN,
};

static const int erase_seq[ERASE_SEQ_LEN] = {
    ERASE_STEP_SET_ERASE,
    ERASE_STEP_DUMMY_WRITE,
    ERASE_STEP_SET_HVEN,
    ERASE_STEP_CLEAR_ERASE,
    ERASE_STEP_CLEAR_HVEN,
};

int flash_prog_seq_step(int index) {
    if (index < 0 || index >= PROG_SEQ_LEN) return -1;
    return prog_seq[index];
}

int flash_erase_seq_step(int index) {
    if (index < 0 || index >= ERASE_SEQ_LEN) return -1;
    return erase_seq[index];
}

/* --- Range and protection checks --- */

int flash_in_range(unsigned int address) {
    return (address >= FLASH_START && address <= FLASH_END) ? 1 : 0;
}

int flash_not_protected(unsigned int address, unsigned char flbpr) {
    /* If FLBPR == 0xFF, no protection (except $FFCF and $FFD0-$FFFF). */
    if (flbpr == 0xFF) {
        /* $FFCF and $FFD0-$FFFF always protected. */
        if (address >= 0xFFCF) return 0;
        return 1;
    }
    /* Protected range starts at (flbpr & 0xFE) << 8 ... wait.
     * BPR[7:1] = bits [15:9] of start address. BPR[7:0] with bit 0 = 0.
     * Protected from start address to $FFFF. */
    unsigned int protect_start = ((unsigned int)(flbpr & 0xFE)) << 8;
    /* Handle special cases from Table 2-2 (p. 47) */
    if (flbpr <= 0x09) {
        /* Entire flash protected */
        return 0;
    }
    if (address >= protect_start) return 0;
    return 1;
}

/* --- Hardware functions --- */

/* Register access helpers: no-ops in TEST_BUILD */
#ifdef TEST_BUILD
static unsigned char read_flbpr(void) { return 0xFF; }
static void write_flcr(unsigned char val) { (void)val; }
static void write_flash(unsigned int address, unsigned char data) { (void)address; (void)data; }
#else

static unsigned char read_flbpr(void) {
    return *((volatile unsigned char *)FLBPR_ADDR);
}

static void write_flcr(unsigned char val) {
    *((volatile unsigned char *)FLCR_ADDR) = val;
}

static void write_flash(unsigned int address, unsigned char data) {
    *((volatile unsigned char *)address) = data;
}
#endif

int flash_program_byte(unsigned int address, unsigned char data) {
    /* Range check */
    if (!flash_in_range(address)) return FLASH_ERR_RANGE;

    /* Protection check */
    if (!flash_not_protected(address, read_flbpr())) return FLASH_ERR_PROTECT;

    /* Step 1: Set PGM bit (p. 44, step 1) */
    write_flcr(FLCR_PGM);

    /* Step 2: Write dummy data to any location in the row (p. 44, step 2) */
    /* Row = 64 bytes aligned to $XX00, $XX40, $XX80, $XXC0 */
    unsigned int row_base = address & 0xFFC0;
    write_flash(row_base, 0x00);

    /* Step 3: Wait tnvs (5 us) — timing not enforced in software */

    /* Step 4: Set HVEN bit (p. 44, step 4) */
    write_flcr(FLCR_PGM | FLCR_HVEN);

    /* Step 5: Wait tpgs (10 us) — timing not enforced in software */

    /* Step 6: Write data to the FLASH location (p. 44, step 6) */
    write_flash(address, data);

    /* Step 7: Wait tprog (20-40 us) — timing not enforced in software */

    /* Step 8: (single byte, no repeat) */

    /* Step 9: Clear PGM bit (p. 45, step 9) */
    write_flcr(FLCR_HVEN);

    /* Step 10: Wait tnvh (5 us) — timing not enforced in software */

    /* Step 11: Clear HVEN bit (p. 45, step 11) */
    write_flcr(0x00);

    /* Step 12: Wait trcv (1 us) — timing not enforced in software */

    return FLASH_OK;
}

int flash_erase_page(unsigned int address) {
    /* Range check */
    if (!flash_in_range(address)) return FLASH_ERR_RANGE;

    /* Protection check */
    if (!flash_not_protected(address, read_flbpr())) return FLASH_ERR_PROTECT;

    /* Page = 512 bytes aligned to $X000, $X200, ..., $XE00 */
    unsigned int page_base = address & 0xFE00;

    /* Step 1: Set ERASE bit, clear MASS bit (p. 43, step 1) */
    write_flcr(FLCR_ERASE);

    /* Step 2: Write any data to any location in the page (p. 43, step 2) */
    write_flash(page_base, 0x00);

    /* Step 3: Wait tnvs (5 us) */

    /* Step 4: Set HVEN bit (p. 43, step 4) */
    write_flcr(FLCR_ERASE | FLCR_HVEN);

    /* Step 5: Wait terase (20 ms) */

    /* Step 6: Clear ERASE bit (p. 44, step 6) */
    write_flcr(FLCR_HVEN);

    /* Step 7: Wait tnvh (5 us) */

    /* Step 8: Clear HVEN bit (p. 44, step 8) */
    write_flcr(0x00);

    /* Step 9: Wait trcv (1 us) */

    return FLASH_OK;
}

int flash_erase_mass(void) {
    /* Protection: mass erase is not blocked by FLBPR for the whole array,
     * but the mask option register and vectors are always protected until
     * mass erase. (p. 45) */

    /* Step 1: Set both ERASE and MASS bits (p. 44, step 1) */
    write_flcr(FLCR_ERASE | FLCR_MASS);

    /* Step 2: Write any data to any FLASH location (p. 44, step 2) */
    write_flash(FLASH_START, 0x00);

    /* Step 3: Wait tnvs (5 us) */

    /* Step 4: Set HVEN bit (p. 44, step 4) */
    write_flcr(FLCR_ERASE | FLCR_MASS | FLCR_HVEN);

    /* Step 5: Wait tme (200 ms) */

    /* Step 6: Clear ERASE bit (p. 44, step 6) */
    write_flcr(FLCR_MASS | FLCR_HVEN);

    /* Step 7: Wait tnvh1 (100 us) */

    /* Step 8: Clear HVEN bit (p. 44, step 8) */
    write_flcr(0x00);

    /* Step 9: Wait trcv (1 us) */

    return FLASH_OK;
}

