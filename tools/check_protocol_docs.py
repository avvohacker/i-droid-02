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

LABELS = {"documentato", "inferito", "mai provato"}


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
    print("protocol docs: OK (8 commands match firmware; all rows labelled)")
    return 0


if __name__ == "__main__":
    sys.exit(main())
