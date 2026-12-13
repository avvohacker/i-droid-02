#!/usr/bin/env python3
"""Flash tool for the MC68HC908AP8 via monitor mode.

Reads an Intel HEX file (as produced by SDCC), converts it to monitor-mode
WRITE commands, and programs the chip over a serial line.

Serial settings: 9600 baud, 8 data bits, no parity, 1 stop bit (8N1).
Source: firmware-basis.md, section 3 (monitor mode baud rate, p. 117).

Flash range: $0860-$285F (8192 bytes). Source: firmware-basis.md, section 1 (p. 19, 30, 42).

Monitor command bytes are verified against MC68HC908AP Family Data Sheet, Rev. 3,
pp. 122-124 (Tables 8-4 through 8-9). See firmware/tools/monitor.md.
"""

import argparse
import sys

# ---------------------------------------------------------------------------
# Constants
# ---------------------------------------------------------------------------

# Flash range from firmware-basis.md (p. 19, 30, 42)
FLASH_START = 0x0860
FLASH_END = 0x285F
FLASH_SIZE = FLASH_END - FLASH_START + 1  # 8192

# Serial settings from firmware-basis.md (p. 117)
MONITOR_BAUD = 9600

# Monitor command bytes — verified, datasheet pp. 122-124
CMD_READ = 0x4A    # p. 122, Table 8-4
CMD_WRITE = 0x49   # p. 122, Table 8-5
CMD_IREAD = 0x1A   # p. 123, Table 8-6
CMD_IWRITE = 0x19  # p. 123, Table 8-7
CMD_READSP = 0x0C  # p. 124, Table 8-8
CMD_RUN = 0x28     # p. 124, Table 8-9

# Security bytes: 8 bytes sent at entry. Default $FF for blank (erased) chips.
# p. 125, section 8.4. User-defined for programmed chips.
DEFAULT_SECURITY = [0xFF] * 8

# ERASE: not a direct monitor command. ERARNGE routine exists (p. 129) but
# invoking it through monitor mode is not documented. Tool refuses.
ERASE_NOT_DOCUMENTED = True


# ---------------------------------------------------------------------------
# Intel HEX parsing
# ---------------------------------------------------------------------------

def parse_hex(content):
    """Parse Intel HEX content into a list of (address, bytes) records.

    Returns a list of tuples: [(start_address, [byte, byte, ...]), ...].
    Only data records (type 00) are returned. Extended address records
    (type 04) update the base address. EOF records (type 01) end parsing.
    """
    records = []
    base_address = 0

    for line in content.strip().splitlines():
        line = line.strip()
        if not line or not line.startswith(":"):
            continue

        try:
            byte_count = int(line[1:3], 16)
            address = int(line[3:7], 16)
            record_type = int(line[7:9], 16)
            data_hex = line[9:9 + byte_count * 2]
            checksum = int(line[9 + byte_count * 2:11 + byte_count * 2], 16)
        except (ValueError, IndexError):
            raise ValueError("Malformed Intel HEX record: %s" % line)

        total = byte_count + (address >> 8) + (address & 0xFF) + record_type
        for i in range(0, len(data_hex), 2):
            total += int(data_hex[i:i + 2], 16)
        calc_checksum = (0x100 - (total & 0xFF)) & 0xFF
        if calc_checksum != checksum:
            raise ValueError("Bad checksum in Intel HEX record: %s" % line)

        if record_type == 0x00:
            data = [int(data_hex[i:i + 2], 16) for i in range(0, len(data_hex), 2)]
            full_address = base_address + address
            records.append((full_address, data))

        elif record_type == 0x01:
            break

        elif record_type == 0x04:
            if byte_count == 2:
                base_address = int(data_hex, 16) << 16

        elif record_type == 0x02:
            if byte_count == 2:
                base_address = int(data_hex, 16) << 4

    return records


def check_range(address):
    """Raise ValueError if address is outside flash range."""
    if address < FLASH_START or address > FLASH_END:
        raise ValueError(
            "Address 0x%04X is outside flash range $%04X-$%04X"
            % (address, FLASH_START, FLASH_END)
        )


def check_records(records):
    """Verify all record addresses are within flash range."""
    for address, data in records:
        check_range(address)
        end_addr = address + len(data) - 1
        if end_addr > FLASH_END:
            raise ValueError(
                "Data at 0x%04X extends past flash end $%04X"
                % (address, FLASH_END)
            )


# ---------------------------------------------------------------------------
# Monitor communication
# ---------------------------------------------------------------------------

def send_security_bytes(serial_port, security_bytes=None):
    """Send 8 security bytes at monitor mode entry. p. 125."""
    if security_bytes is None:
        security_bytes = DEFAULT_SECURITY
    if len(security_bytes) != 8:
        raise ValueError("Security bytes must be exactly 8 bytes")
    print("Sending 8 security bytes: %s" % _hex_bytes(security_bytes))
    serial_port.write(bytes(security_bytes))
    serial_port.flush()
    # MCU responds with a break signal (10 zero bits) after security bytes.
    # p. 119. Break is a line condition, not a data byte.
    # Break is a line condition, not a data byte. No read needed.
    print("  Security bytes sent (break signal expected from MCU)")


def write_memory(serial_port, address, data):
    """Write data bytes to address using WRITE command ($49). Returns True on success.

    Each byte is echoed back by the monitor for error checking (p. 121).
    Wait one bit time after each echo before sending next byte (p. 121).
    """
    print("WRITE 0x%04X, %d byte(s): %s" % (address, len(data), _hex_bytes(data)))
    # Command: $49, address high, address low, data byte (one byte at a time per WRITE spec)
    for i, byte in enumerate(data):
        addr = address + i
        cmd = [CMD_WRITE, (addr >> 8) & 0xFF, addr & 0xFF, byte]
        serial_port.write(bytes(cmd))
        serial_port.flush()
        # Read echoes: 4 bytes echoed (command + addr_hi + addr_lo + data)
        echo = serial_port.read(len(cmd))
        print("  Sent:     %s" % _hex_bytes(cmd))
        print("  Echo:     %s" % _hex_bytes(echo))
        if len(echo) < len(cmd):
            print("  ERROR: short echo (got %d, expected %d)" % (len(echo), len(cmd)))
            return False
        if list(echo) != cmd:
            print("  ERROR: echo mismatch")
            return False
    print("  Write OK")
    return True


def read_memory(serial_port, address):
    """Read one byte from address using READ command ($4A). Returns byte or None."""
    print("READ 0x%04X" % address)
    cmd = [CMD_READ, (address >> 8) & 0xFF, address & 0xFF]
    serial_port.write(bytes(cmd))
    serial_port.flush()
    # Read echoes (3 bytes) + data byte (2 bit delay before data return, p. 121)
    response = serial_port.read(len(cmd) + 1)
    print("  Sent:     %s" % _hex_bytes(cmd))
    print("  Received: %s" % _hex_bytes(response))
    if len(response) < len(cmd) + 1:
        print("  ERROR: short response")
        return None
    # Verify echoes
    if list(response[:len(cmd)]) != cmd:
        print("  ERROR: echo mismatch")
        return None
    data = response[len(cmd)]
    print("  Read OK: 0x%02X" % data)
    return data


def erase_flash(serial_port):
    """Erase is NOT documented as a direct monitor command.

    ERARNGE routine exists (p. 129) but invoking it through monitor mode
    is not documented in the held text. Refuse.
    """
    print("ERASE: not documented as a direct monitor command.")
    print("  ERARNGE routine exists at $FCE4 (p. 129) but the monitor-mode")
    print("  invocation sequence (RAM data block, RUN) is not stated.")
    print("  See firmware/tools/monitor.md, 'What is NOT documented'.")
    return False


def _hex_bytes(data):
    """Format bytes as hex string."""
    if isinstance(data, (bytes, bytearray)):
        return " ".join("0x%02X" % b for b in data)
    return " ".join("0x%02X" % b for b in data)


# ---------------------------------------------------------------------------
# Main flash procedure
# ---------------------------------------------------------------------------

def flash(records, serial_port, erase=False, security_bytes=None):
    """Flash records to the chip. Returns True on success.

    Erase is refused (not documented). The --erase flag is accepted for
    compatibility but the tool will not erase.
    """
    # Range check
    try:
        check_records(records)
    except ValueError as e:
        print("RANGE ERROR: %s" % e)
        return False

    # Entry: send security bytes (p. 119, 125)
    print("\n--- ENTRY PHASE ---")
    send_security_bytes(serial_port, security_bytes)

    # Erase if requested (refused — not documented)
    if erase:
        print("\n--- ERASE PHASE ---")
        if not erase_flash(serial_port):
            print("FAILED: erase not available (not documented)")
            return False

    # Program
    print("\n--- PROGRAM PHASE ---")
    for address, data in records:
        if not data:
            continue
        if not write_memory(serial_port, address, data):
            print("FAILED: write failed at 0x%04X" % address)
            return False

    print("\n--- FLASH COMPLETE ---")
    return True


# ---------------------------------------------------------------------------
# CLI
# ---------------------------------------------------------------------------

def main():
    parser = argparse.ArgumentParser(
        description="Flash MC68HC908AP8 via monitor mode"
    )
    parser.add_argument("--port", required=True, help="Serial port (e.g. /dev/ttyUSB0)")
    parser.add_argument("--file", required=True, help="Intel HEX file to flash")
    parser.add_argument("--erase", action="store_true",
                        help="Request erase (refused: not documented)")
    parser.add_argument("--baud", type=int, default=MONITOR_BAUD,
                        help="Baud rate (default: %d)" % MONITOR_BAUD)
    parser.add_argument("--security", default=None,
                        help="8 security bytes as hex (default: FF FF FF FF FF FF FF FF)")
    args = parser.parse_args()

    # Parse security bytes
    security_bytes = None
    if args.security:
        try:
            security_bytes = [int(b, 16) for b in args.security.split()]
        except ValueError:
            print("ERROR: invalid security bytes")
            sys.exit(1)
        if len(security_bytes) != 8:
            print("ERROR: need exactly 8 security bytes")
            sys.exit(1)

    # Read HEX file
    try:
        with open(args.file, "r") as f:
            content = f.read()
    except IOError as e:
        print("ERROR: cannot read file %s: %s" % (args.file, e))
        sys.exit(1)

    try:
        records = parse_hex(content)
    except ValueError as e:
        print("ERROR: %s" % e)
        sys.exit(1)

    print("Parsed %d record(s) from %s" % (len(records), args.file))
    for address, data in records:
        print("  0x%04X: %d byte(s)" % (address, len(data)))

    try:
        import serial as pyserial
    except ImportError:
        print("ERROR: pyserial not installed. Run: pip install -r requirements.txt")
        sys.exit(1)

    try:
        port = pyserial.Serial(args.port, args.baud, bytesize=8, parity="N",
                               stopbits=1, timeout=2)
    except Exception as e:
        print("ERROR: cannot open port %s: %s" % (args.port, e))
        sys.exit(1)

    print("Opened %s at %d baud, 8N1" % (args.port, args.baud))

    if args.erase:
        print("\nNOTE: --erase requested but erase is not documented.")
        print("      The tool will refuse to erase. See monitor.md.\n")

    success = flash(records, port, erase=args.erase, security_bytes=security_bytes)

    port.close()

    if success:
        print("\nSUCCESS: flash complete")
        sys.exit(0)
    else:
        print("\nFAILED: flash did not complete")
        sys.exit(1)


if __name__ == "__main__":
    main()