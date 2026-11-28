#!/usr/bin/env python3
"""Write a GameTest structure template (.nbt).

GameTest needs a structure template per test, and a template is a gzipped NBT file —
not something to hand-write. Minecraft can export one from a structure block in game,
but a flat platform is quicker to generate than to build.

1.21.1 reads these from `data/<namespace>/structure/<name>.nbt` — note the singular
directory name, which changed from `structures` in earlier versions
(StructureTemplateManager.STRUCTURE_RESOURCE_DIRECTORY_NAME).

Usage:
    python3 scripts/make_gametest_template.py <out.nbt> [--size 5 5 5] [--floor minecraft:polished_andesite]
"""

from __future__ import annotations

import argparse
import gzip
import struct
from pathlib import Path

# 1.21.1. A template loads with a mismatched DataVersion, but block states are then
# run through DataFixerUpper, so keep this honest.
DATA_VERSION = 3955

TAG_END = 0
TAG_INT = 3
TAG_STRING = 8
TAG_LIST = 9
TAG_COMPOUND = 10


def _int(value: int) -> bytes:
    return struct.pack(">i", value)


def _string_payload(text: str) -> bytes:
    raw = text.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def _named(tag_id: int, name: str, payload: bytes) -> bytes:
    return bytes([tag_id]) + _string_payload(name) + payload


def _int_list_payload(values: list[int]) -> bytes:
    return bytes([TAG_INT]) + _int(len(values)) + b"".join(_int(v) for v in values)


def _list_payload(element_type: int, elements: list[bytes]) -> bytes:
    if not elements:
        # An empty ListTag is written with element type TAG_End; CompoundTag.getList
        # accepts that for any requested type.
        return bytes([TAG_END]) + _int(0)
    return bytes([element_type]) + _int(len(elements)) + b"".join(elements)


def _compound_payload(fields: list[bytes]) -> bytes:
    return b"".join(fields) + bytes([TAG_END])


def build(size: tuple[int, int, int], floor_block: str | None) -> bytes:
    width, height, depth = size

    palette: list[bytes] = []
    blocks: list[bytes] = []

    if floor_block is not None:
        palette.append(_compound_payload([_named(TAG_STRING, "Name", _string_payload(floor_block))]))
        for x in range(width):
            for z in range(depth):
                blocks.append(
                    _compound_payload(
                        [
                            _named(TAG_LIST, "pos", _int_list_payload([x, 0, z])),
                            _named(TAG_INT, "state", _int(0)),
                        ]
                    )
                )

    root = _compound_payload(
        [
            _named(TAG_LIST, "size", _int_list_payload([width, height, depth])),
            _named(TAG_LIST, "palette", _list_payload(TAG_COMPOUND, palette)),
            _named(TAG_LIST, "blocks", _list_payload(TAG_COMPOUND, blocks)),
            _named(TAG_LIST, "entities", _list_payload(TAG_COMPOUND, [])),
            _named(TAG_INT, "DataVersion", _int(DATA_VERSION)),
        ]
    )

    return _named(TAG_COMPOUND, "", root)


def main() -> None:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("out", type=Path)
    parser.add_argument("--size", type=int, nargs=3, default=(5, 5, 5), metavar=("X", "Y", "Z"))
    parser.add_argument(
        "--floor",
        default="minecraft:polished_andesite",
        help="block id for the y=0 layer, or 'none' for an empty template",
    )
    args = parser.parse_args()

    floor = None if args.floor == "none" else args.floor
    args.out.parent.mkdir(parents=True, exist_ok=True)
    # mtime=0 so regenerating an unchanged template produces an identical file.
    with gzip.GzipFile(filename=args.out, mode="wb", mtime=0) as handle:
        handle.write(build(tuple(args.size), floor))
    print(f"wrote {args.out} ({args.out.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
