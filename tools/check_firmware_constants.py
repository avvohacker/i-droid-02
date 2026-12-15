#!/usr/bin/env python3
"""Census and check of constants defined in the firmware source.

Usage:
    python3 tools/check_firmware_constants.py            # report counts
    python3 tools/check_firmware_constants.py --check     # fail on new unverifiable constants
    python3 tools/check_firmware_constants.py --baseline  # regenerate the grandfathered list
"""
import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
FIRMWARE = ROOT / "firmware"
BASELINE = ROOT / "docs" / "data" / "firmware-constants.unverifiable.baseline"

# Constants that are sourced (cited, with or without page) or derivable.
# Each entry is (relative file, constant name).
SOURCED = {
    ("firmware/boot.c", "FLBPR_ADDR"),
    ("firmware/boot.c", "SCI_BASE"),
    ("firmware/boot.c", "SCI_SCBR"),
    ("firmware/boot.c", "SCI_SCDR"),
    ("firmware/boot.c", "SCI_SCCR1"),
    ("firmware/boot.c", "SCI_SCCR2"),
    ("firmware/boot.c", "SCI_SCISR"),
    ("firmware/chunk.h", "CHUNK_PING"),
    ("firmware/chunk.h", "CHUNK_PONG"),
    ("firmware/chunk.h", "CHUNK_SETUP"),
    ("firmware/chunk.h", "CHUNK_DISCONNECT"),
    ("firmware/chunk.h", "CHUNK_VIDEO_CONFIG"),
    ("firmware/chunk.h", "CHUNK_VIDEO_START"),
    ("firmware/chunk.h", "CHUNK_VIDEO_STOP"),
    ("firmware/chunk.h", "CHUNK_VIDEO_BLOCK"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_WRITE3"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_WRITE2"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_WRITE1"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_WRITE_ERR"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_WRITE_OK"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_READ3"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_READ2"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_READ1"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_READ_ERR"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_DATA1"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_DATA2"),
    ("firmware/chunk.h", "CHUNK_INTERNAL_DATA3"),
    ("firmware/chunk.h", "CHUNK_BUS_TRANSFER"),
    ("firmware/chunk.h", "CHUNK_BUS_RESULT"),
    ("firmware/chunk.h", "CHUNK_BUS_PAUSE"),
    ("firmware/chunk.h", "CHUNK_FILE_OPEN"),
    ("firmware/chunk.h", "CHUNK_FILE_RESULT"),
    ("firmware/chunk.h", "CHUNK_FILE_WRITE"),
    ("firmware/chunk.h", "CHUNK_FILE_READ"),
    ("firmware/chunk.h", "CHUNK_FILE_DATA"),
    ("firmware/chunk.h", "CHUNK_DIR_NEXT"),
    ("firmware/chunk.h", "CHUNK_DIR_ENTRY"),
    ("firmware/chunk.h", "CHUNK_ADDR_MAX"),
    ("firmware/chunk.h", "CHUNK_REG_MAX"),
    ("firmware/flash.c", "FLCR_ADDR"),
    ("firmware/flash.c", "FLBPR_ADDR"),
    ("firmware/flash.c", "FLCR_HVEN"),
    ("firmware/flash.c", "FLCR_MASS"),
    ("firmware/flash.c", "FLCR_ERASE"),
    ("firmware/flash.c", "FLCR_PGM"),
    ("firmware/flash.h", "FLASH_START"),
    ("firmware/flash.h", "FLASH_END"),
    ("firmware/memory.h", "FLASH_START"),
    ("firmware/memory.h", "FLASH_END"),
    ("firmware/memory.h", "FLASH_SIZE"),
    ("firmware/memory.h", "RAM_START"),
    ("firmware/memory.h", "RAM_END"),
    ("firmware/memory.h", "RAM_SIZE"),
    ("firmware/memory.h", "VECTORS_START"),
    ("firmware/memory.h", "VECTORS_END"),
    ("firmware/memory.h", "RESET_VECTOR"),
}

# Constants that are grandfathered as unverifiable (no source, not derivable).
UNVERIFIABLE_BASELINE_SET = {
    ("firmware/boot.c", "HEARTBEAT_DDR"),
    ("firmware/boot.c", "HEARTBEAT_PORT"),
    ("firmware/sci.h", "SCI_BUS_CLOCK_HZ"),
}

# Constants whose value is derived from a formula or from other constants in the
# code, not taken from a document. Counted in their own "Derivable" category.
DERIVED = {
    ("firmware/chunk.h", "CHUNK_REG_MAX"),
}

# Convenience constants: not counted in the census.
CONVENIENCE = {
    "ADC_H",
    "BOOT_H",
    "CHUNK_H",
    "COMMANDS_H",
    "CONSOLE_H",
    "FLASH_H",
    "I2C_H",
    "MEMORY_H",
    "RX_H",
    "SCHEDULER_H",
    "SCI_H",
    "SNIFFER_H",
    "TIMING_H",
    "CONSOLE_XDATA",
    "CONSOLE_REENTRANT",
    "SNIFFER_XDATA",
    "BOOT_STEP_RAM",
    "BOOT_STEP_FLASH_PROT",
    "BOOT_STEP_SERIAL",
    "BOOT_STEP_HEARTBEAT",
    "BOOT_STEP_COUNT",
    "BOOT_OK",
    "BOOT_FAIL_RAM",
    "BOOT_FAIL_FLASH_PROT",
    "BOOT_FAIL_SERIAL",
    "BOOT_FAIL_HEARTBEAT",
    "BOOT_SKIP_SERIAL",
    "BOOT_SKIP_HEARTBEAT",
    "CHUNK_OK",
    "CHUNK_TOO_SHORT",
    "CHUNK_UNKNOWN_TYPE",
    "CHUNK_BAD_ADDR",
    "CHUNK_BAD_REG",
    "CHUNK_BUF_SMALL",
    "CHUNK_ADDR_MIN",
    "CHUNK_REG_MIN",
    "CMD_FRAME_UNKNOWN",
    "CMD_OK",
    "CMD_UNKNOWN",
    "CMD_NO_FRAME",
    "CMD_BUF_SMALL",
    "FLASH_OK",
    "FLASH_ERR_RANGE",
    "FLASH_ERR_PROTECT",
    "FLASH_ERR_PARAM",
    "PROG_STEP_SET_PGM",
    "PROG_STEP_DUMMY_WRITE",
    "PROG_STEP_SET_HVEN",
    "PROG_STEP_DATA_WRITE",
    "PROG_STEP_CLEAR_PGM",
    "PROG_STEP_CLEAR_HVEN",
    "ERASE_STEP_SET_ERASE",
    "ERASE_STEP_DUMMY_WRITE",
    "ERASE_STEP_SET_HVEN",
    "ERASE_STEP_CLEAR_ERASE",
    "ERASE_STEP_CLEAR_HVEN",
    "PROG_SEQ_LEN",
    "ERASE_SEQ_LEN",
    "RX_MAX_FRAME",
    "RX_MAX_FRAMES",
    "SNIFFER_MAX_DATA",
    "SNIFFER_RING_SIZE",
    "CMD_MAX_FRAME",
    "SCHED_MAX_TASKS",
    "CMD_TABLE_SIZE",
    "BLINK_ON_MS",
    "BLINK_OFF_MS",
    "BLINK_PAUSE_MS",
    "recv_init",
    "recv_reset",
    "recv_feed_byte",
    "recv_feed",
    "recv_leftover",
    "receive_init",
    "receive_reset",
    "receive_feed_byte",
    "receive_feed",
    "receive_leftover",
    "stream_init",
    "stream_reset",
    "stream_feed_byte",
    "stream_feed",
    "stream_leftover",
    "frame_rx_init",
    "frame_rx_reset",
    "frame_rx_feed_byte",
    "frame_rx_feed",
    "frame_rx_leftover",
}


def scan_constants():
    """Return list of (relpath, name, value) for #define constants in firmware."""
    results = []
    for path in sorted(FIRMWARE.glob("*.c")) + sorted(FIRMWARE.glob("*.h")):
        rel = path.relative_to(ROOT).as_posix()
        for line in path.read_text(encoding="utf-8").splitlines():
            m = re.match(r"^\s*#\s*define\s+(\w+)\s*(.*)$", line)
            if not m:
                continue
            name = m.group(1)
            value = m.group(2).strip()
            # strip trailing comment
            value = re.sub(r"/\*.*", "", value).strip()
            value = re.sub(r"//.*", "", value).strip()
            results.append((rel, name, value, line))
    return results


def classify(rel, name, value):
    if name in CONVENIENCE:
        return "convenience"
    if value == "":
        return "convenience"
    # alias: value is a bare identifier
    if re.fullmatch(r"[A-Za-z_][A-Za-z0-9_]*", value):
        return "convenience"
    if (rel, name) in DERIVED:
        return "derived"
    if (rel, name) in SOURCED:
        return "sourced"
    if (rel, name) in UNVERIFIABLE_BASELINE_SET:
        return "unverifiable"
    return "new"


def read_baseline():
    if not BASELINE.exists():
        return set()
    keys = set()
    for row in BASELINE.read_text(encoding="utf-8").splitlines():
        row = row.strip()
        if row and not row.startswith("#"):
            parts = row.split()
            if len(parts) >= 2:
                keys.add((parts[0], parts[1]))
    return keys


def write_baseline(unverifiable):
    BASELINE.parent.mkdir(parents=True, exist_ok=True)
    lines = ["# Grandfathered unverifiable firmware constants (file name).",
             "# Regenerate with: python3 tools/check_firmware_constants.py --baseline"]
    for rel, name in sorted(unverifiable):
        lines.append(f"{rel} {name}")
    BASELINE.write_text("\n".join(lines) + "\n", encoding="utf-8")



def extract_citation(line):
    """Return (doc, section, quote) from a sourced constant comment, or None."""
    m = re.search(r"/\*\s*(.*?)\s*\*/", line)
    if not m:
        return None
    body = m.group(1)
    m = re.match(r"^(.+?)\s+§(\S+?):\s*(.*)$", body)
    if not m:
        return None
    return m.group(1).strip(), m.group(2).strip(), m.group(3).strip()


def resolve_doc(token):
    path = ROOT / token
    if path.is_file():
        return path
    matches = [p for p in ROOT.rglob(token) if p.is_file()]
    return matches[0] if matches else None


def section_text(text, section):
    """Return the text of the given section, or None if the heading is absent."""
    heading_re = re.compile(r"^#{1,6}\s+" + re.escape(section) + r"\b", re.MULTILINE)
    m = heading_re.search(text)
    if not m:
        return None
    start = m.start()
    # find the next heading after this one
    rest = text[m.end():]
    next_m = re.search(r"^#{1,6}\s+\d", rest, re.MULTILINE)
    if next_m:
        end = m.end() + next_m.start()
    else:
        end = len(text)
    return text[start:end]


def verify_sourced_citation(rel, name, line):
    errors = []
    citation = extract_citation(line)
    if citation is None:
        return errors  # legacy citation, not machine-checked
    doc_token, section, quote = citation
    path = resolve_doc(doc_token)
    if path is None:
        errors.append(f"{rel}: {name}: source document not found: {doc_token}")
        return errors
    text = path.read_text(encoding="utf-8")
    sec = section_text(text, section)
    if sec is None:
        errors.append(f"{rel}: {name}: section {section} not found in {doc_token}")
        return errors
    if quote not in sec:
        errors.append(f"{rel}: {name}: quoted text not found in {doc_token} section {section}")
    return errors


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--check", action="store_true")
    ap.add_argument("--baseline", action="store_true")
    args = ap.parse_args()

    constants = scan_constants()
    convenience = []
    sourced = []
    unverifiable = []
    derived_list = []
    new_constants = []
    sourced_lines = {}
    for rel, name, value, line in constants:
        cat = classify(rel, name, value)
        if cat == "convenience":
            convenience.append((rel, name))
        elif cat == "sourced":
            sourced.append((rel, name))
            sourced_lines[(rel, name)] = line
        elif cat == "unverifiable":
            unverifiable.append((rel, name))
        elif cat == "derived":
            derived_list.append((rel, name))
        else:
            new_constants.append((rel, name))

    print(f"firmware constants: total #defines={len(constants)}")
    print(f"  convenience (excluded): {len(convenience)}")
    print(f"  sourced: {len(sourced)}")
    print(f"  unverifiable (grandfathered): {len(unverifiable)}")
    print(f"  derived: {len(derived_list)}")
    print(f"  new unverifiable: {len(new_constants)}")

    if args.baseline:
        write_baseline(set(unverifiable) | UNVERIFIABLE_BASELINE_SET)
        print(f"wrote baseline: {BASELINE}")
        # Fall through to check logic only if --check

    if args.check:
        bl = read_baseline()
        current = set(unverifiable) | set(new_constants)
        # New unverifiable = those not in baseline
        unexpected = sorted(current - bl)
        if unexpected:
            print("firmware constants: FAIL - new unverifiable constants:")
            for rel, name in unexpected:
                print(f"  {rel}: {name}")
            print("Add a source citation or regenerate the census.")
            sys.exit(1)
        if new_constants:
            # Should have been caught above, but guard anyway
            print("firmware constants: FAIL - unclassified constants:")
            for rel, name in new_constants:
                print(f"  {rel}: {name}")
            sys.exit(1)
        citation_errors = []
        for rel, name in sourced:
            citation_errors.extend(verify_sourced_citation(rel, name, sourced_lines[(rel, name)]))
        if citation_errors:
            print("firmware constants: FAIL - bad source citations:")
            for err in citation_errors:
                print(f"  {err}")
            sys.exit(1)
        print("firmware constants: OK - no new unverifiable constants")
        sys.exit(0)

    # default: just print
    if new_constants:
        print("WARNING: unclassified constants present:")
        for rel, name in new_constants:
            print(f"  {rel}: {name}")
    citation_errors = []
    for rel, name in sourced:
        citation_errors.extend(verify_sourced_citation(rel, name, sourced_lines[(rel, name)]))
    if citation_errors:
        print("WARNING: bad source citations:")
        for err in citation_errors:
            print(f"  {err}")


if __name__ == "__main__":
    main()
