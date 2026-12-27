#!/usr/bin/env python3
"""Validate the runtime sprite PNG assets without third-party packages."""
from pathlib import Path
import struct
import sys
import zlib

ROOT = Path(__file__).resolve().parents[1]

def inspect_png(relative_path, expected_size, require_alpha=False):
    path = ROOT / relative_path
    data = path.read_bytes()
    if not data.startswith(b"\x89PNG\r\n\x1a\n"):
        raise ValueError(f"{relative_path}: invalid PNG signature")

    offset = 8
    width = height = color_type = None
    has_transparency = False
    idat = []
    saw_iend = False

    while offset + 12 <= len(data):
        length = struct.unpack(">I", data[offset:offset + 4])[0]
        chunk_type = data[offset + 4:offset + 8]
        end = offset + 12 + length
        if end > len(data):
            raise ValueError(f"{relative_path}: truncated {chunk_type!r} chunk")
        payload = data[offset + 8:offset + 8 + length]
        stored_crc = struct.unpack(">I", data[offset + 8 + length:end])[0]
        actual_crc = zlib.crc32(chunk_type + payload) & 0xFFFFFFFF
        if stored_crc != actual_crc:
            raise ValueError(f"{relative_path}: CRC mismatch in {chunk_type.decode('ascii')}")

        if chunk_type == b"IHDR":
            if length != 13:
                raise ValueError(f"{relative_path}: invalid IHDR length")
            width, height, bit_depth, color_type, compression, filtering, interlace = struct.unpack(">IIBBBBB", payload)
            if compression != 0 or filtering != 0 or interlace not in (0, 1):
                raise ValueError(f"{relative_path}: unsupported PNG header")
        elif chunk_type == b"tRNS":
            has_transparency = True
        elif chunk_type == b"IDAT":
            idat.append(payload)
        elif chunk_type == b"IEND":
            saw_iend = True
            offset = end
            break
        offset = end

    if not saw_iend or offset != len(data):
        raise ValueError(f"{relative_path}: missing IEND or trailing bytes")
    if (width, height) != expected_size:
        raise ValueError(f"{relative_path}: expected {expected_size}, got {(width, height)}")
    if not idat:
        raise ValueError(f"{relative_path}: missing image data")
    zlib.decompress(b"".join(idat))
    alpha_present = color_type in (4, 6) or (color_type == 3 and has_transparency)
    if require_alpha and not alpha_present:
        raise ValueError(f"{relative_path}: transparent pixels are required")
    print(f"OK {relative_path}: {width}x{height}, PNG color type {color_type}, alpha={alpha_present}")

def main():
    legacy = ROOT / "app/src/main/assets/character_sprites.png"
    if legacy.exists():
        raise ValueError("obsolete shared atlas must not be restored; foe/boss vector fallback is intentional")
    inspect_png("app/src/main/assets/hero_sprites.png", (128, 160), require_alpha=True)

if __name__ == "__main__":
    try:
        main()
    except Exception as exc:
        print(f"ASSET VALIDATION FAILED: {exc}", file=sys.stderr)
        raise SystemExit(1)
