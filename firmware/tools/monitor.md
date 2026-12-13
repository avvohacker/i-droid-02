# Monitor Mode Command Reference — MC68HC908AP8

Source: MC68HC908AP Family Data Sheet, Rev. 3 (Freescale Semiconductor, 2005),
held as `sources/mc68hc908ap64.pdf`. All values below are quoted from that document.

## Entry sequence

1. After power-on reset, the MCU waits for the host to send **eight security bytes**.
   The bytes must match locations `$FFF6`–`$FFFD`. (p. 125, section 8.4)
2. After the security bytes, the MCU sends a **break signal** (start bit followed by
   nine logic 0 bits) to the host, indicating it is ready. (p. 119)
3. The host waits one bit time after each echo before sending the next byte. (p. 121)

## Data format

Standard NRZ mark/space. Transmit and receive baud rates must be identical.
(p. 120, section 8.3.2)

## Baud rate

9600 baud with external clock 4.9152 MHz (IRQ1 = VTST, PTB0 low),
9.8304 MHz (IRQ1 = VTST, PTB0 high), 9.8304 MHz (IRQ1 = VDD, reset vector blank),
or 32.768 kHz crystal (IRQ1 = VSS, reset vector blank). (p. 117–118, Table 8-1; p. 120, Table 8-3)

## Command bytes

Opcode values from Table 8-4 through Table 8-9 (pp. 122–124). Each received byte
is echoed back to PTA0 for error checking. An 11-bit delay at the end of each
command allows the host to send a break character to cancel. (p. 121)

| Command | Opcode | Page | Description | Operand | Data returned |
|---------|--------|------|-------------|---------|---------------|
| READ | $4A | p. 122, Table 8-4 | Read byte from memory | 2-byte address (high:low) | Contents of specified address |
| WRITE | $49 | p. 122, Table 8-5 | Write byte to memory | 2-byte address (high:low), then data byte | None |
| IREAD | $1A | p. 123, Table 8-6 | Read next 2 bytes from last address accessed | 2-byte address (high:low) | Contents of next two addresses |
| IWRITE | $19 | p. 123, Table 8-7 | Write to last address accessed + 1 | Single data byte | None |
| READSP | $0C | p. 124, Table 8-8 | Read stack pointer | None | Incremented SP (SP+1) in high:low order |
| RUN | $28 | p. 124, Table 8-9 | Execute PULH and RTI | None | None |

## Flash programming via monitor mode

The monitor ROM provides resident routines for flash program/erase (p. 115):
- PRGRNGE (program range): calling address $FC34 (p. 127–128)
- ERARNGE (erase range): calling address $FCE4 (p. 129–130)
- LDRNGE (load range): calling address $FC00 (p. 130)

ERARNGE erases a 512-byte page. Calling with address $FFFF erases the entire array
(mass erase). (p. 129)

## What is NOT documented

| Step | Status | Where to settle |
|------|--------|-----------------|
| Erase via monitor mode | not documented | The held text describes ERARNGE (p. 129) and RUN (p. 124), but does not state the full sequence to invoke ERARNGE through monitor mode (RAM data block setup, stack pointer manipulation, RUN invocation). Pages 115–130. |
| Flash programming via WRITE | Partially documented | WRITE ($49, p. 122) writes a byte to memory. Whether the monitor ROM handles flash programming timing automatically for flash addresses is implied but not explicitly stated. Pages 115, 121–122. |
| Security byte values | not documented | The eight bytes at $FFF6–$FFFD are user-defined. The tool cannot know them. p. 125. |

## What the tool does today

- Parses Intel HEX and converts to WRITE commands ($49) for each byte.
- Sends WRITE commands over serial at 9600 baud, 8N1.
- Refuses to erase: the ERARNGE-via-monitor sequence is not documented.
- Refuses to send any command not listed above.