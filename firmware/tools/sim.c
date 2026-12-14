/* sim.c - PC simulator for the i-Droid 01 robot
 *
 * Pretends to be the robot on the bench: keeps the register state we know
 * in memory, receives chunk frames byte by byte through the same receive
 * state machine the firmware uses, applies each write to the matching
 * register, and prints what happened.
 *
 * Known registers (from i2c-protocol.html):
 *   Base (internal address 2): FWD_REG reg 1  (0 stop, 1 slow, 2 fast)
 *                             BASE_REG reg 9  (4 raise/stand up, 8 lower/sit down)
 *   Head (internal address 1): regs 1-4 (tilt up, tilt down, pan right, pan left)
 *   Arms (internal address 4): regs 1-2 (left arm, right arm)
 *
 * Input: whitespace-separated hex bytes on stdin, e.g.
 *        echo "19 41 01 19 49 04" | ./sim
 * Output: one line per completed frame:
 *        addr=2 reg=1 value=1 action=forward slow raw=13 41 01
 *
 * Compile with one command:
 *   cd firmware/tools && gcc -DTEST_BUILD -I.. sim.c ../rx.c ../commands.c -o sim
 *
 * All rights reserved.
 */

#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "../rx.h"
#include "../chunk.h"
#include "../commands.h"

static unsigned char R[8][32]; /* R[internal_addr][register] */

static void describe(unsigned char addr, unsigned char reg, unsigned char val,
                     char *out, size_t sz) {
    if (addr == 2 && reg == 1) {
        if (val == 0) snprintf(out, sz, "forward stop");
        else if (val == 1) snprintf(out, sz, "forward slow");
        else if (val == 2) snprintf(out, sz, "forward fast");
        else snprintf(out, sz, "forward value %u", val);
    } else if (addr == 2 && reg == 9) {
        if (val == 4) snprintf(out, sz, "base raise (stand up)");
        else if (val == 8) snprintf(out, sz, "base lower (sit down)");
        else snprintf(out, sz, "base value %u", val);
    } else if (addr == 1) {
        const char *rn = (reg == 1) ? "tilt up" :
                         (reg == 2) ? "tilt down" :
                         (reg == 3) ? "pan right" :
                         (reg == 4) ? "pan left" : "reg";
        snprintf(out, sz, "head %s (value %u)", rn, val);
    } else if (addr == 4) {
        const char *arm = (reg == 1) ? "left arm" :
                          (reg == 2) ? "right arm" : "arm";
        snprintf(out, sz, "%s command %u", arm, val);
    } else {
        snprintf(out, sz, "write register");
    }
}

int main(void) {
    rx_state_t rx;
    char token[64];
    unsigned char byte;
    int frames = 0;

    memset(R, 0, sizeof(R));
    rx_init(&rx);

    while (scanf("%63s", token) == 1) {
        byte = (unsigned char)strtoul(token, NULL, 16);

        if (rx_feed_byte(&rx, byte)) {
            /* A complete frame is available in rx.out_frames[0]. */
            unsigned char ct = 0, addr = 0, reg = 0, val = 0;
            char action[96];
            unsigned char i;

            chunk_decode(rx.out_frames[0], rx.out_lens[0], &ct, &addr, &reg, &val);

            if (addr < 8 && reg < 32) {
                R[addr][reg] = val;
            }
            describe(addr, reg, val, action, sizeof(action));

            printf("addr=%u reg=%u value=%u action=%s raw=", addr, reg, val, action);
            for (i = 0; i < rx.out_lens[0]; i++) {
                printf("%02X", rx.out_frames[0][i]);
                if (i + 1 < rx.out_lens[0]) {
                    printf(" ");
                }
            }
            printf("\n");
            fflush(stdout);
            frames++;
        }
    }

    /* Echo the final register state for the known modules. */
    printf("--- register state ---\n");
    printf("base FWD_REG(1)=%u BASE_REG(9)=%u\n", R[2][1], R[2][9]);
    printf("head reg1=%u reg2=%u reg3=%u reg4=%u\n",
           R[1][1], R[1][2], R[1][3], R[1][4]);
    printf("arms left=%u right=%u\n", R[4][1], R[4][2]);
    printf("frames processed: %d\n", frames);

    return 0;
}
