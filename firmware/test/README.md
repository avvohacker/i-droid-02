# Host-side tests for the firmware arithmetic

These tests run on a normal computer. No chip, no SDCC, no hardware needed.

## How to run

```sh
cd firmware/test
make test
```

Or manually:

```sh
cd firmware/test
gcc -DTEST_BUILD -I.. test_dividers.c ../i2c.c ../sci.c ../timing.c -o test_dividers
./test_dividers
```

## What the tests prove

- The divider arithmetic is correct for the clock values the datasheet names.
- The 8 MHz bus clock (datasheet p. 19, 79) and the crystal options listed on the
  firmware basis page (32 kHz, 32.768 kHz, 4.9152 MHz, 9.8304 MHz) are covered.
- Error cases (rate cannot be reached within the divider range) are detected.

## What the tests do NOT prove

- They do NOT prove that any peripheral on the real board behaves as the datasheet says.
- They do NOT test register writes, timing, or hardware behaviour.
- They prove arithmetic only. A passing test means the number is right; it says
  nothing about whether the chip accepts that number.