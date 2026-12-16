---
layout: default
title: Firmware Basis
---

# Firmware Basis


Measures on this page: 14 with source (fonte), 0 without source (senza fonte).

Source marks are generated from the measures register (`measures.json`); a measure marked fonte links to its register entry, and a measure without a register entry stays visible and is marked (senza fonte).

This page is the ground on which the firmware rewrite stands. It records what the manufacturer's datasheet says about the MC68HC908AP8, what tools can compile code for it today, how firmware gets onto the chip, and what is still unknown.

Sources: MC68HC908AP Family Data Sheet, Rev. 3 (Freescale Semiconductor, 2005), held as `sources/mc68hc908ap64.pdf` (mirror: http://win.adrirobot.it/datasheet/processori/pdf/MC68HC908AP64.pdf, fetched 2026-12-11, sha256: 278172911a13e0f577314a50f9a5c698060bcd21bbb7beea39fdc212684d55b2). Every figure below carries a page number in that document.

## 1. The chip itself (datasheet only)

### Memory

| Item | Value | Page |
|---|---|---|
| User FLASH | 8,192 bytes (MC68HC908AP8), address range $0860-$285F | p. 19, 30, 42 |
| User RAM | 1,024 bytes, address range $0060-$045F | p. 19, 30 |
| Monitor ROM | 959 bytes, addresses $FC00-$FDFF and $FE10-$FFCE | p. 29 |
| User interrupt vectors | 48 bytes, addresses $FFD0-$FFFF | p. 29, 42 |
| Mask option register | 1 byte at $FFCF | p. 29 |
| I/O registers | 96 bytes, addresses $0000-$005F | p. 29 |

### Clock and bus speed

| Item | Value | Page |
|---|---|---|
| Maximum internal bus frequency | 8 MHz | p. 19, 79 |
| Clock input options | RC oscillator; 32 kHz crystal with 32 MHz internal PLL | p. 19 |
| Bus clock derivation | CGMOUT divided by 2 | p. 79 |
| PLL max bus frequency | 8 MHz | p. 79 |

### Ports and pins

The MC68HC908AP8 has four I/O ports (A, B, C, D), 8 bits [fonte](../measures.json#MC68HC908AP64-018) each, 32 pins total [p. 21, 31].

| Port | Pins | Shared functions | Page |
|---|---|---|---|
| Port A | PTA0-PTA7 | ADC0-ADC7 (10-bit, 8 channels); LED direct sink pins | p. 21, 248 |
| Port B | PTB0-PTB7 | PTB0/SDA (IIC), PTB1/SCL (IIC), PTB2/TxD (SCI), PTB3/RxD (SCI), PTB4/T1CH0, PTB5/T1CH1, PTB6/T2CH0, PTB7/T2CH1 | p. 21, 135 |
| Port C | PTC0-PTC7 | PTC0/IRQ2, PTC2/MISO, PTC3/MOSI, PTC4/SS, PTC5/SPSCK, PTC6/SCTxD (infrared SCI), PTC7/SCRxD (infrared SCI) | p. 21, 209 |
| Port D | PTD0-PTD7 | KBI0-KBI7 (keyboard interrupt inputs) | p. 21, 268 |

Note: PTC1 is not bonded on the 42-pin SDIP package [p. 21].

### Timers

| Item | Value | Page |
|---|---|---|
| Number of timers | 2 (TIM1, TIM2), each 16-bit, 2 channels | p. 19, 135 |
| Functions per channel | Input capture, output compare, PWM | p. 135 |
| Prescaler | 7 selectable divisors of the internal bus clock | p. 135 |
| Operating modes | Free-running or modulo up-count | p. 135 |
| TIM1 pins | PTB4/T1CH0, PTB5/T1CH1 | p. 135 |
| TIM2 pins | PTB6/T2CH0, PTB7/T2CH1 | p. 135 |

### Serial interfaces

| Interface | Details | Page |
|---|---|---|
| SCI1 (standard) | Full-duplex, NRZ, 8-bit or 9-bit characters, 32 programmable baud rates, separate Tx/Rx interrupts, parity, wakeup | p. 155 |
| SCI2 (infrared) | SCI with infrared modulator/demodulator | p. 155 |
| SPI | Full-duplex, master and slave, 4 master frequencies (max = bus/2), max slave = bus, two interrupts (SPRF, SPTE) | p. 209 |
| IIC (MMIIC) | Multi-master, two-wire, max 100 kbps, max bus capacitance 400 pF, 8 selectable baud rates, SMBus 1.0/1.1 compatible, CRC generation | p. 229, 241 |

### Analogue inputs

| Item | Value | Page |
|---|---|---|
| ADC channels | 8 (PTA0/ADC0 to PTA7/ADC7) | p. 248 |
| Resolution | 10-bit | p. 248 |
| Auto-scan mode | Yes, with 4 data registers | p. 248 |

### Interrupt sources

21 maskable interrupt sources, from lowest to highest priority [p. 108]:

Timebase, infrared SCI transmit/receive/error, SPI transmit/receive, ADC conversion complete, keyboard, SCI transmit/receive/error, MMIIC, TIM2 overflow/channel 1/channel 0, TIM1 overflow/channel 1/channel 0, PLL, IRQ2, IRQ1, plus SWI (non-maskable) and Reset.

### Reset and monitor mode

| Item | Value | Page |
|---|---|---|
| Reset sources | POR, LVI, COP, illegal opcode, illegal address | p. 109, 283 |
| COP timeout | 2^18-2^4 or 2^13-2^4 ICLK cycles (selectable via COPRS bit) | p. 283 |
| Monitor mode baud rate | 9600 baud | p. 117 |
| Monitor mode entry (blank vector) | VDD on IRQ1, 9.8304 MHz external clock (bus = clock/4) or 32.768 kHz crystal (PLL enabled) | p. 117-118 |
| Monitor mode entry (programmed vector) | VTST on IRQ1, 4.9152 MHz (PTB0 low) or 9.8304 MHz (PTB0 high) | p. 117 |
| VTST (monitor entry voltage) | 1.4 x VDD, maximum 8.5 V | p. 25, 299 |
| COP disabled in monitor mode | Yes (when entered with blank vector or VTST on IRQ1) | p. 117 |

### Package

42-pin SDIP [p. 24].

## 2. Toolchain

What compiles code for the HC08 instruction set today:

| Tool | Type | Cost | Notes |
|---|---|---|---|
| SDCC (Small Device C Compiler) | C compiler | Free (GPL) | Has an HC08 port (sdcc-m08). Targets the CPU08 instruction set. Open source. Entry route: C code compiled to HC08 assembly, then assembled and linked. |
| AS (Macroassembler by Alfred Arnold) | Assembler | Free | Supports HC05/HC08. Entry route: write HC08 assembly, assemble to S-record or Intel HEX. |
| Cosmic C compiler (cxhc08) | C compiler | Commercial | ANSI C, optimising, with macro assembler, linker, librarian. Supports HC08 and HCS08. |
| ImageCraft ICC08 | C compiler | Commercial | HC08 ANSI-C cross-compiler with Windows IDE. |
| CodeWarrior for HC08 | IDE + compiler | Historical (Freescale/NXP) | Freescale's own tool. Discontinued; was the standard tool during the robot's era. |

If nothing free is available, say so: SDCC and AS are free and target the HC08. A firmware rewrite can be done in C (SDCC) or assembly (AS) at no cost. Cosmic and ImageCraft are commercial alternatives if optimisation or debugging support is needed.

## 3. How firmware gets onto the chip

### Monitor mode route (no desoldering needed)

The MC68HC908AP8 has a monitor ROM that allows in-circuit programming [p. 115-118]. Two entry paths:

1. **Blank chip (erased reset vector):** Apply VDD to IRQ1 (can use the internal pullup). Use an external 9.8304 MHz [fonte](../measures.json#MC68HC908AP64-012) clock (bus = clock/4 = 2.4576 MHz [fonte](../measures.json#MC68HC908AP64-013)) or a 32.768 kHz [fonte](../measures.json#MC68HC908AP64-014) crystal (PLL enabled, bus = 2.4576 MHz [fonte](../measures.json#MC68HC908AP64-013)). The COP is disabled. Communication at 9600 baud via SCI1 (PTB2/TxD, PTB3/RxD).

2. **Programmed chip:** Apply VTST (1.4 x VDD, max 8.5 V [fonte](../measures.json#MC68HC908AP64-016)) to IRQ1. Use an external 4.9152 MHz [fonte](../measures.json#MC68HC908AP64-015) clock (PTB0 low, bus = clock/2) or 9.8304 MHz [fonte](../measures.json#MC68HC908AP64-012) (PTB0 high, bus = clock/4). Communication at 9600 baud.

**Hardware needed:** A serial interface (RS-232 or USB-to-serial adapter), an external oscillator (9.8304 MHz [fonte](../measures.json#MC68HC908AP64-012) or 4.9152 MHz [fonte](../measures.json#MC68HC908AP64-015), or a 32.768 kHz [fonte](../measures.json#MC68HC908AP64-014) crystal), and a way to apply VTST (8.5 V [fonte](../measures.json#MC68HC908AP64-016) max) to IRQ1 for reprogramming an already-programmed chip. The SPGMR08 tool (open source, SourceForge) is a programmer utility for Linux.

### In-circuit programming route

The monitor mode IS the in-circuit programming route for this chip. There is no separate flash programming interface (no JTAG, no SWD). The monitor ROM provides commands to read, program, and erase flash [p. 121-125].

**Conclusion:** Avvohacker can flash the robot without desoldering, provided he can access the IRQ1, TxD, RxD, and clock pins, and apply VTST (or use the blank-vector path on a fresh chip).

## 4. Gap list: 35 undocumented rows grouped by firmware need

### Group A: Motor command timing (11 rows)

What firmware needs: which pins drive which motors, what pulse width or voltage the motors expect, encoder resolution and timing.

| Row | Source needed to close |
|---|---|
| Motor part numbers | Service manual or parts list |
| Pulse width or control signal | Service manual, schematic, or oscilloscope measurement |
| Encoder type and resolution | Service manual or measurement |
| Drive circuit (H-bridge, transistor) | Schematic |
| Motor drive pins (MC68HC908AP8) | Schematic or board layout |
| Encoder input pins (MC68HC908AP8) | Schematic or board layout |
| Pinout (which pin goes where on the board) | Wiring diagram or schematic |
| Microphone and speaker pinout | Fascicolo 27, pages 1-11 (not held) or schematic |

**Closing document:** A wiring diagram or schematic of the motherboard and module boards. This single document would close most of Group A.

### Group B: Sensor sampling (9 rows)

What firmware needs: how the ultrasonic sensors are driven and read, how the IR pair is used, how the temperature sensor is sampled.

| Row | Source needed to close |
|---|---|
| Drive circuit (ultrasonic) | Schematic or service manual |
| Echo timing (pulse width, return time) | Schematic, service manual, or measurement |
| Pinout on the base controller board (ultrasonic) | Schematic or board layout |
| Signal carried (IR pair) | Wiring diagram or service manual |
| Pinout on the head board (IR pair) | Schematic or board layout |
| I2C pins (SDA, SCL) on MC68HC908AP8 | Schematic or board layout |
| ADC pins on MC68HC908AP8 | Schematic or board layout |
| Microphone connectors (3 in head, 1 in voice) | Schematic |
| Touch sensor connector (top of head) | Schematic |

**Closing document:** A schematic of the base and head controller boards. A single oscilloscope capture of the ultrasonic drive and echo would close the timing row.

### Group C: Serial link to RSC-4128 (5 rows)

What firmware needs: how the Motherboard talks to the RSC-4128, baud rate, protocol, pin connections.

| Row | Source needed to close |
|---|---|
| Direct pin connection (Motherboard to RSC-4128) | Wiring diagram or schematic |
| Baud rate of any direct link | Wiring diagram, schematic, or datasheet |
| Protocol of any direct link | Wiring diagram or schematic |
| Microphone and speaker pinout (Voice module) | Fascicolo 27, pages 1-11 (not held) or schematic |
| LCD connector (GDM1602H) pinout | Schematic or LCD datasheet |

**Closing document:** A wiring diagram of the Motherboard and Voice module. Note: the RSC-4128 datasheet describes a UART interface, but the board-level connection between the Motherboard and the RSC-4128 is not stated in any held file.

### Group D: Power and reset behaviour (10 rows)

What firmware needs: voltage rails, reset circuit, charger specification, power consumption.

| Row | Source needed to close |
|---|---|
| Charger connector on the pouch | Fascicolo 13 or schematic (no current, time, or connector type stated) |
| LCD connector pinout | Schematic or datasheet |
| Keypad connector pinout | Schematic |
| Encoder connectors | Schematic |
| Bluetooth module interface to the robot | Schematic or service manual |
| Brain & Vision camera interface | Schematic or i.MXL datasheet |
| USB (device) port pinout/speed | Schematic or measurement |
| RS-232 port pinout/baud rate | Schematic or measurement |
| Breadboard GPIO pinout | Schematic |
| Universal Remote Controller interface | Schematic |

**Closing documents:** A schematic of each module board. For the charger, fascicolo 13 (held) or a service manual.

### Additional rows not in the above groups

| Row | Source needed to close |
|---|---|
| I2C addresses of each module | Bus scan (measurement M6) or service manual |
| Bus speed (common I2C speeds or other) | Measurement or service manual |
| Transaction format, master/slave roles | Service manual or measurement |
| UART pins on MC68HC908AP8 | Schematic or board layout |
| Crystal oscillator pin on MC68HC908AP8 | Schematic or board layout |
| Crystal oscillator pin on MC68HC908AP8 | Schematic or board layout |

**Closing document:** A bus capture (oscilloscope or logic analyser) would close the I2C rows. A schematic would close the pin rows.

## 5. Verdict

**What can be written today:**
- The MC68HC908AP8 firmware skeleton: reset vector, clock setup (PLL or external), port configuration, timer setup, interrupt table. All of this is fully specified in the datasheet.
- The IIC master driver: the datasheet gives the register set, baud rate dividers, and protocol (multi-master, 100 kbps [fonte](../measures.json#ADRIROBOT-PROCESSORI-001) max).
- The SCI driver: 32 baud rates, 8/9-bit characters, parity. The baud rate registers are documented.
- The ADC driver: 8 channels [fonte](../measures.json#MC68HC908AP64-020), 10-bit, auto-scan mode.
- The SPI driver: master/slave, 4 frequencies, full-duplex.
- The monitor-mode flashing tool: the entry conditions, baud rate (9600), and clock requirements are all in the datasheet.

**What must wait for a measurement:**
- I2C addresses of each module (bus scan, measurement M6).
- Bus speed and transaction format (bus capture).
- Ultrasonic drive frequency and echo timing (oscilloscope measurement).
- Motor control signals (oscilloscope measurement of motor supply lines).

**What is blocked on a document:**
- All pin-to-connector mappings (needs a schematic or wiring diagram).
- Motor part numbers and control signals (needs a service manual or parts list).
- Charger specification (needs fascicolo 13 details or a service manual).
- Microphone and speaker pinout (needs fascicolo 27, pages 1-11, which are not held).
- Connector details for fascicolo 28 and 29 (not held).
- Board layout or Gerber files (needed to confirm pin-to-connector mapping).

**Summary:** The chip is well documented. The firmware can be written for the chip itself. What is missing is the board-level wiring: which pin goes to which motor, sensor, or connector. That information is in a schematic that has not been found.
