#!/usr/bin/env python3
"""Writes a small all-air structure template used by the in-game mechanic tests.

The NBT layout mirrors vanilla 26.3's data/minecraft/structure/empty.nbt.
Only stdlib is required.
"""

from __future__ import annotations

import gzip
import struct
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/data/bountyharvest/structure/test_plot.nbt"

TAG_END, TAG_BYTE, TAG_SHORT, TAG_INT, TAG_LONG, TAG_FLOAT, TAG_DOUBLE = 0, 1, 2, 3, 4, 5, 6
TAG_BYTE_ARRAY, TAG_STRING, TAG_LIST, TAG_COMPOUND, TAG_INT_ARRAY, TAG_LONG_ARRAY = 7, 8, 9, 10, 11, 12


def s(value: str) -> bytes:
    encoded = value.encode("utf-8")
    return struct.pack(">H", len(encoded)) + encoded


def i(value: int) -> bytes:
    return struct.pack(">i", value)


def named(tag: int, name: str, payload: bytes) -> bytes:
    return bytes([tag]) + s(name) + payload


def int_list(values) -> bytes:
    return bytes([TAG_INT]) + i(len(values)) + b"".join(i(v) for v in values)


def empty_list() -> bytes:
    return bytes([TAG_END]) + i(0)


def compound_int(name: str, values) -> bytes:
    return named(TAG_LIST, name, int_list(values))


def build(size=(11, 6, 11), data_version=5023) -> bytes:
    # Root compound payload; an all-air palette with one explicit origin cell
    # matches the shape the 26.3 StructureTemplate loader expects.
    # List elements are bare compound payloads (no tag type or name prefix).
    block_entry = compound_int("pos", [0, 0, 0]) + named(TAG_INT, "state", i(0)) + bytes([TAG_END])
    blocks = named(TAG_LIST, "blocks", bytes([TAG_COMPOUND]) + i(1) + block_entry)
    palette_entry = named(TAG_STRING, "id", s("minecraft:air")) + bytes([TAG_END])
    palette = named(TAG_LIST, "palette", bytes([TAG_COMPOUND]) + i(1) + palette_entry)

    payload = b"".join([
        compound_int("size", size),
        named(TAG_LIST, "entities", empty_list()),
        blocks,
        palette,
        named(TAG_INT, "DataVersion", i(data_version)),
    ])
    root = bytes([TAG_COMPOUND]) + s("") + payload + bytes([TAG_END])
    return gzip.compress(root, mtime=0)


if __name__ == "__main__":
    OUT.parent.mkdir(parents=True, exist_ok=True)
    data = build()
    OUT.write_bytes(data)
    print(f"wrote {OUT.relative_to(ROOT)} ({len(data)} bytes): 11x6x11 air test plot")
