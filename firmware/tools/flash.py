#!/usr/bin/env python3
"""Flash tool for the MC68HC908AP8 via monitor mode.

Reads an Intel HEX file (as produced by SDCC), converts it to monitor-mode
records, and drives the monitor over a serial line.

Serial settings: 9600 baud, 8 data bits, no parity, 1 stop bit (8N1).
Source: firmware-basis.md, section 3 (monitor mode baud rate, p. 117).

Flash range: $0860-$285F (8192 bytes). Source: firmware-basis.md, section 1 (p. 19, 30, 42).

Monitor command bytes below are PLACEHOLDERS. They must be verified against
the datasheet, pages 121-125, before the tool is used on real hardware.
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

# Monitor protocol command bytes.
# UNVERIFIED: check datasheet pp. 121-125 before use on real hardware.
SYNC_BYTE = 0x55
SYNC_RESPONSE = 0xAA
CMD_READ = 0x10
CMD_WRITE = 0x20
CMD_ERASE = 0x30
ACK = 0xAA
NACK = 0x55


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

        # Parse the record
        try:
            byte_count = int(line[1:3], 16)
            address = int(line[3:7], 16)
            record_type = int(line[7:9], 16)
            data_hex = line[9:9 + byte_count * 2]
            checksum = int(line[9 + byte_count * 2:11 + byte_count * 2], 16)
        except (ValueError, IndexError):
            raise ValueError("Malformed Intel HEX record: %s" % line)

        # Verify checksum
        total = byte_count + (address >> 8) + (address & 0xFF) + record_type
        for i in range(0, len(data_hex), 2):
            total += int(data_hex[i:i + 2], 16)
        calc_checksum = (0x100 - (total & 0xFF)) & 0xFF
        if calc_checksum != checksum:
            raise ValueError("Bad checksum in Intel HEX record: %s" % line)

        if record_type == 0x00:  # Data record
            data = [int(data_hex[i:i + 2], 16) for i in range(0, len(data_hex), 2)]
            full_address = base_address + address
            records.append((full_address, data))

        elif record_type == 0x01:  # EOF
            break

        elif record_type == 0x04:  # Extended linear address
            if byte_count == 2:
                base_address = int(data_hex, 16) << 16

        elif record_type == 0x02:  # Extended segment address
            if byte_count == 2:
                base_address = int(data_hex, 16) << 4

        # Other record types are ignored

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
        # Also check that the data does not extend past flash end
        end_addr = address + len(data) - 1
        if end_addr > FLASH_END:
            raise ValueError(
                "Data at 0x%04X extends past flash end $%04X"
                % (address, FLASH_END)
            )


# ---------------------------------------------------------------------------
# Monitor communication
# ---------------------------------------------------------------------------

def sync(serial_port):
    """Establish communication with the monitor. Returns True on success."""
    print("Sending sync byte 0x%02X..." % SYNC_BYTE)
    serial_port.write(bytes([SYNC_BYTE]))
    serial_port.flush()
    response = serial_port.read(1)
    print("  Received: %s" % _hex_bytes(response))
    if len(response) == 0:
        print("  ERROR: no response from monitor (timeout)")
        return False
    if response[0] != SYNC_RESPONSE:
        print("  ERROR: unexpected sync response 0x%02X (expected 0x%02X)"
              % (response[0], SYNC_RESPONSE))
        return False
    print("  Sync OK")
    return True


def read_memory(serial_port, address, length):
    """Read 'length' bytes from 'address'. Returns bytes or None on failure."""
    print("READ 0x%04X, %d byte(s)" % (address, length))
    serial_port.write(bytes([CMD_READ, (address >> 8) & 0xFF, address & 0xFF, length]))
    serial_port.flush()
    response = serial_port.read(length + 1)  # data + ACK/NACK
    print("  Sent:     %s" % _hex_bytes([CMD_READ, (address >> 8) & 0xFF, address & 0xFF, length]))
    print("  Received: %s" % _hex_bytes(response))
    if len(response) < length + 1:
        print("  ERROR: short response")
        return None
    if response[-1] != ACK:
        print("  ERROR: NACK (0x%02X)" % response[-1])
        return None
    print("  Read OK")
    return response[:length]


def write_memory(serial_port, address, data):
    """Write data bytes to address. Returns True on success."""
    print("WRITE 0x%04X, %d byte(s): %s" % (address, len(data), _hex_bytes(data)))
    cmd = [CMD_WRITE, (address >> 8) & 0xFF, address & 0xFF, len(data)] + list(data)
    serial_port.write(bytes(cmd))
    serial_port.flush()
    response = serial_port.read(1)
    print("  Sent:     %s" % _hex_bytes(cmd))
    print("  Received: %s" % _hex_bytes(response))
    if len(response) == 0:
        print("  ERROR: no response (timeout)")
        return False
    if response[0] != ACK:
        print("  ERROR: NACK (0x%02X)" % response[0])
        return False
    print("  Write OK")
    return True


def erase_flash(serial_port, start, end):
    """Erase flash from start to end (inclusive). Returns True on success."""
    print("ERASE 0x%04X-0x%04X" % (start, end))
    cmd = [CMD_ERASE, (start >> 8) & 0xFF, start & 0xFF,
           (end >> 8) & 0xFF, end & 0xFF]
    serial_port.write(bytes(cmd))
    serial_port.flush()
    response = serial_port.read(1)
    print("  Sent:     %s" % _hex_bytes(cmd))
    print("  Received: %s" % _hex_bytes(response))
    if len(response) == 0:
        print("  ERROR: no response (timeout)")
        return False
    if response[0] != ACK:
        print("  ERROR: NACK (0x%02X)" % response[0])
        return False
    print("  Erase OK")
    return True


def _hex_bytes(data):
    """Format bytes as hex string."""
    if isinstance(data, (bytes, bytearray)):
        return " ".join("0x%02X" % b for b in data)
    return " ".join("0x%02X" % b for b in data)


# ---------------------------------------------------------------------------
# Main flash procedure
# ---------------------------------------------------------------------------

def flash(records, serial_port, erase=False):
    """Flash records to the chip. Returns True on success.

    If erase is True, erases the full flash range first.
    """
    # Range check
    try:
        check_records(records)
    except ValueError as e:
        print("RANGE ERROR: %s" % e)
        return False

    # Sync
    if not sync(serial_port):
        print("FAILED: could not sync with monitor")
        return False

    # Erase if requested
    if erase:
        print("\n--- ERASE PHASE ---")
        if not erase_flash(serial_port, FLASH_START, FLASH_END):
            print("FAILED: erase failed")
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
                        help="Erase flash before programming (DESTRUCTIVE)")
    parser.add_argument("--baud", type=int, default=MONITOR_BAUD,
                        help="Baud rate (default: %d)" % MONITOR_BAUD)
    args = parser.parse_args()

    # Read HEX file
    try:
        with open(args.file, "r") as f:
            content = f.read()
    except IOError as e:
        print("ERROR: cannot read file %s: %s" % (args.file, e))
        sys.exit(1)

    # Parse
    try:
        records = parse_hex(content)
    except ValueError as e:
        print("ERROR: %s" % e)
        sys.exit(1)

    print("Parsed %d record(s) from %s" % (len(records), args.file))
    for address, data in records:
        print("  0x%04X: %d byte(s)" % (address, len(data)))

    # Open serial port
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

    # Flash
    if not args.erase:
        print("\nNOTE: running without --erase. Flash must be erased first")
        print("      or the write will fail. Pass --erase to erase+program.\n")

    success = flash(records, port, erase=args.erase)

    port.close()

    if success:
        print("\nSUCCESS: flash complete")
        sys.exit(0)
    else:
        print("\nFAILED: flash did not complete")
        sys.exit(1)


if __name__ == "__main__":
    main()