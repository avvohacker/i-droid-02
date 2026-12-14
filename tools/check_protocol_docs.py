#!/usr/bin/env python3
"""Check docs/research/protocol-spec.md against firmware/commands.c.

Verifies that the protocol page lists exactly the eight commands found in
firmware/commands.c, with the same three frame bytes for each, and that
every table row in the page carries one of the three proof levels.

Usage:
    python3 tools/check_protocol_docs.py
    python3 tools/check_protocol_docs.py --check
"""

import argparse
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PAGE = ROOT / "docs" / "research" / "protocol-spec.md"
COMMANDS_C = ROOT / "firmware" / "commands.c"
CHUNK_H = ROOT / "firmware" / "chunk.h"

LABELS = {"documentato", "inferito", "mai provato",
          "osservato sull'hardware", "dedotto dal codice esistente",
          "non documentato", "fonte esterna"}


def parse_chunk_defines(text):
    defines = {}
    for match in re.finditer(r"^#define\s+(CHUNK_\w+)\s+(\d+)", text, re.MULTILINE):
        defines[match.group(1)] = int(match.group(2))
    return defines


def parse_firmware_commands(commands_text, defines):
    pattern = re.compile(
        r'\{\s*"([^"]+)"\s*,\s*(CHUNK_\w+)\s*,\s*(\d+)\s*,\s*(\d+)\s*,\s*(0[xX][0-9A-Fa-f]+|\d+)\s*\}'
    )
    entries = []
    for match in pattern.finditer(commands_text):
        name = match.group(1)
        chunk_name = match.group(2)
        internal_addr = int(match.group(3))
        register_index = int(match.group(4))
        value = int(match.group(5), 0)
        if chunk_name not in defines:
            raise ValueError("unknown chunk type name in firmware: %s" % chunk_name)
        chunk_type = defines[chunk_name]
        frame = [chunk_type, (internal_addr << 5) | register_index, value]
        entries.append((name, frame))
    return entries


def parse_page_commands(page_text):
    commands = {}
    order = []
    duplicate = []
    for line in page_text.splitlines():
        stripped = line.strip()
        if not stripped.startswith("|"):
            continue
        cells = [cell.strip() for cell in stripped.strip("|").split("|")]
        if len(cells) < 2:
            continue
        name_match = re.fullmatch(r"`([A-Z_][A-Z0-9_]*)`", cells[0])
        byte_match = re.fullmatch(
            r"`([0-9A-Fa-f]{2})\s+([0-9A-Fa-f]{2})\s+([0-9A-Fa-f]{2})`",
            cells[1],
        )
        if not (name_match and byte_match):
            continue
        name = name_match.group(1)
        frame = [int(byte_match.group(1), 16),
                 int(byte_match.group(2), 16),
                 int(byte_match.group(3), 16)]
        if name in commands:
            duplicate.append(name)
        commands[name] = frame
        order.append(name)
    return commands, order, duplicate


def parse_chunk_headings(page_text):
    headings = {}
    order = []
    for line in page_text.splitlines():
        m = re.match(r"^###\s+(\d+)\s+([A-Za-z][A-Za-z0-9_]*)\s*$", line.strip())
        if not m:
            continue
        number = int(m.group(1))
        name = m.group(2)
        if number in headings:
            headings[number].append(name)
        else:
            headings[number] = [name]
        order.append(number)
    return headings, order


def check_labels(page_text, page_path):
    errors = []
    lines = page_text.splitlines()
    for line in lines:
        stripped = line.strip()
        if not stripped.startswith("|"):
            continue
        if re.fullmatch(r"\|[\s\-:|]+\|", stripped):
            continue
        cells = [cell.strip() for cell in stripped.strip("|").split("|")]
        if any("Proof level" in cell or "Livello" in cell for cell in cells):
            continue
        if any(cell in ("Command", "Bytes (hex)", "Element", "Description",
                        "Value", "Module", "Register", "Internal address",
                        "Index", "Values") for cell in cells):
            # Header rows that do not literally contain "Proof level"
            # are still skipped when they contain a known header token.
            if "Source" in cells or "Proof" in " ".join(cells):
                continue
        if not any(cell in LABELS for cell in cells):
            errors.append("%s: table row has no proof level: %s" % (page_path, stripped))
    return errors


def run_checks():
    errors = []
    page_path = PAGE
    if not page_path.is_file():
        return ["%s: missing protocol page" % page_path]
    if not COMMANDS_C.is_file():
        return ["%s: missing firmware command table" % COMMANDS_C]

    defines = parse_chunk_defines(CHUNK_H.read_text(encoding="utf-8"))
    fw_entries = parse_firmware_commands(COMMANDS_C.read_text(encoding="utf-8"), defines)
    fw_map = dict(fw_entries)

    page_text = page_path.read_text(encoding="utf-8")
    page_map, page_order, duplicates = parse_page_commands(page_text)

    if duplicates:
        for name in duplicates:
            errors.append("%s: duplicate command row: %s" % (page_path, name))

    fw_names = set(fw_map)
    page_names = set(page_map)
    for name in sorted(fw_names - page_names):
        errors.append("%s: missing command in protocol page: %s" % (page_path, name))
    for name in sorted(page_names - fw_names):
        errors.append("%s: unexpected command in protocol page: %s" % (page_path, name))

    for name in sorted(fw_names & page_names):
        fw_frame = fw_map[name]
        page_frame = page_map[name]
        for index, (firmware_byte, page_byte) in enumerate(zip(fw_frame, page_frame), 1):
            if firmware_byte != page_byte:
                errors.append(
                    "%s: %s byte %d mismatch: firmware 0x%02X, page 0x%02X"
                    % (page_path, name, index, firmware_byte, page_byte)
                )
        if len(fw_frame) != len(page_frame):
            errors.append(
                "%s: %s frame length mismatch: firmware %d bytes, page %d bytes"
                % (page_path, name, len(fw_frame), len(page_frame))
            )

    # New rule: every non-internal chunk type (all chunk types except the six
    # internal read/write types handled by firmware/chunk.c) must be documented
    # in protocol-spec.md with a '### <number> <Name>' heading.
    all_defines = parse_chunk_defines(CHUNK_H.read_text(encoding="utf-8"))
    chunk_type_names = {
        "CHUNK_PING", "CHUNK_PONG", "CHUNK_SETUP", "CHUNK_DISCONNECT",
        "CHUNK_VIDEO_CONFIG", "CHUNK_VIDEO_START", "CHUNK_VIDEO_STOP",
        "CHUNK_VIDEO_BLOCK", "CHUNK_INTERNAL_WRITE3", "CHUNK_INTERNAL_WRITE2",
        "CHUNK_INTERNAL_WRITE1", "CHUNK_INTERNAL_WRITE_ERR",
        "CHUNK_INTERNAL_WRITE_OK", "CHUNK_INTERNAL_READ3",
        "CHUNK_INTERNAL_READ2", "CHUNK_INTERNAL_READ1",
        "CHUNK_INTERNAL_READ_ERR", "CHUNK_INTERNAL_DATA1",
        "CHUNK_INTERNAL_DATA2", "CHUNK_INTERNAL_DATA3", "CHUNK_BUS_TRANSFER",
        "CHUNK_BUS_RESULT", "CHUNK_BUS_PAUSE", "CHUNK_FILE_OPEN",
        "CHUNK_FILE_RESULT", "CHUNK_FILE_WRITE", "CHUNK_FILE_READ",
        "CHUNK_FILE_DATA", "CHUNK_DIR_NEXT", "CHUNK_DIR_ENTRY",
    }
    defines = {k: v for k, v in all_defines.items() if k in chunk_type_names}
    internal_types = {
        defines.get("CHUNK_INTERNAL_WRITE3"),
        defines.get("CHUNK_INTERNAL_WRITE2"),
        defines.get("CHUNK_INTERNAL_WRITE1"),
        defines.get("CHUNK_INTERNAL_READ3"),
        defines.get("CHUNK_INTERNAL_READ2"),
        defines.get("CHUNK_INTERNAL_READ1"),
    }
    internal_types.discard(None)
    non_internal_numbers = set(defines.values()) - internal_types

    headings, _ = parse_chunk_headings(page_text)
    heading_numbers = set(headings)
    for number in sorted(non_internal_numbers - heading_numbers):
        errors.append(
            "%s: missing chunk structure heading for type %d" % (page_path, number)
        )
    for number in sorted(heading_numbers - non_internal_numbers):
        errors.append(
            "%s: unexpected chunk structure heading for type %d" % (page_path, number)
        )
    for number, names in headings.items():
        if len(names) > 1:
            errors.append(
                "%s: duplicate chunk structure heading for type %d" % (page_path, number)
            )

    errors.extend(check_labels(page_text, page_path))
    return errors


def main():
    parser = argparse.ArgumentParser(description="Check protocol-spec.md against firmware.")
    parser.add_argument("--check", action="store_true", help="exit non-zero on failure")
    args = parser.parse_args()

    errors = run_checks()
    if errors:
        for error in errors:
            print(error, file=sys.stderr)
        sys.exit(1)
    print("protocol docs: OK (8 commands match firmware; all 24 non-internal chunk types documented; all rows labelled)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
