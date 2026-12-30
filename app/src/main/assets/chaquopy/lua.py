"""
Open Lua bytecode inspector, header parser (Lua 5.1-5.4), and open container packer/restorer.
Mirrors the Kotlin LuaTool workflow cleanly without native libluac.so.
"""

import os
import struct
import tempfile
import zlib

LUA_SIGNATURE = b"\x1bLua"
LUAC_DATA = b"\x19\x93\r\n\x1a\n"
DECOY_MARKER = b"RJTOOL_VM_DECOY_OPEN\x00"


def _atomic_write(dst_path, content_bytes):
    parent = os.path.dirname(os.path.abspath(dst_path))
    os.makedirs(parent, exist_ok=True)
    fd, tmp_path = tempfile.mkstemp(prefix=".rjtmp-", dir=parent)
    try:
        with os.fdopen(fd, "wb") as out:
            out.write(content_bytes)
        os.replace(tmp_path, dst_path)
    except Exception:
        if os.path.exists(tmp_path):
            os.remove(tmp_path)
        raise


def _read_lua_header(data):
    """Parse header metadata accurately for Lua 5.1, 5.2, 5.3, and 5.4 binary chunks."""
    if not data.startswith(LUA_SIGNATURE) or len(data) < 12:
        raise ValueError("Not a valid Lua binary chunk (missing \\x1bLua signature)")

    ver = data[4]
    major = (ver >> 4) & 0x0F
    minor = ver & 0x0F
    if major != 5 or minor not in (1, 2, 3, 4):
        raise ValueError(f"Unsupported Lua bytecode version: {major}.{minor}")

    fmt = data[5]
    if minor in (1, 2):
        endian = "little" if data[6] == 1 else "big"
        int_size, size_t_size, instr_size, num_size = data[7], data[8], data[9], data[10]
        header_len = 12 if minor == 1 else 18
    elif minor == 3:
        if len(data) < 33:
            raise ValueError("Truncated Lua 5.3 header")
        endian = "little"
        int_size, size_t_size, instr_size, _int_s, num_size = data[12], data[13], data[14], data[15], data[16]
        header_len = 33
    else:
        if len(data) < 31:
            raise ValueError("Truncated Lua 5.4 header")
        endian = "little"
        int_size, size_t_size = 4, 8
        instr_size, _int_s, num_size = data[12], data[13], data[14]
        header_len = 31

    return {
        "version": f"{major}.{minor}",
        "format": fmt,
        "endian": endian,
        "int_size": int_size,
        "size_t_size": size_t_size,
        "instr_size": instr_size,
        "num_size": num_size,
        "header_len": min(header_len, len(data)),
    }


def _try_restore_open_container(data):
    """Losslessly restore open Lua 5.3 containers created by compile_file."""
    if len(data) < 37 or data[4] != 0x53 or data[6:12] != LUAC_DATA:
        return None
    payload_len = struct.unpack_from("<I", data, 33)[0]
    if payload_len <= 0 or payload_len > len(data) - 37:
        return None
    try:
        restored = zlib.decompress(data[37 : 37 + payload_len])
        return restored if restored else None
    except zlib.error:
        return None


def _extract_printable_strings(data, min_len=3):
    out = []
    cur = bytearray()
    for b in data:
        if 32 <= b <= 126 or b == 9:
            cur.append(b)
        else:
            if len(cur) >= min_len:
                out.append(cur.decode("ascii", errors="ignore"))
            cur.clear()
    if len(cur) >= min_len:
        out.append(cur.decode("ascii", errors="ignore"))
    return out


def decompile_file(src_path, dst_path, tolerant=True, log_cb=None):
    """Inspect a Lua binary chunk or restore an open RJTool container atomically."""
    log = log_cb or (lambda _msg: None)
    if not os.path.isfile(src_path):
        raise FileNotFoundError(f"Lua input file not found: {src_path}")

    with open(src_path, "rb") as f:
        data = f.read()

    if not data.startswith(LUA_SIGNATURE):
        _atomic_write(dst_path, data)
        log(f"[LUA] Plain text source copied: {os.path.basename(src_path)}")
        return

    meta = _read_lua_header(data)
    restored = _try_restore_open_container(data)
    if restored is not None:
        has_decoy = b"RJTOOL_VM_DECOY_" in data[37:]
        if has_decoy and not tolerant:
            raise ValueError("Protected decoy marker found in container; enable tolerant mode")
        _atomic_write(dst_path, restored)
        log(f"[LUA] Restored open Lua {meta['version']} container: {os.path.basename(src_path)}")
        return

    strings = _extract_printable_strings(data[meta["header_len"] :])
    decoy_count = sum(1 for s in strings if s.startswith("RJTOOL_VM_DECOY_"))
    if decoy_count and not tolerant:
        raise ValueError("Protected decoy markers detected; enable tolerant mode to inspect")

    lines = [
        "-- Inspected by RJTool Open Python Reference (use Kotlin app LuaDecompiler for full AST/opcode listing)",
        f"-- Source: {os.path.basename(src_path)}",
        f"-- Lua bytecode version: {meta['version']} ({meta['endian']}-endian, instr={meta['instr_size']}B)",
        f"-- Size: {len(data)} bytes | Decoy markers: {decoy_count} | Tolerant: {tolerant}",
        "",
        "-- Extracted string constants:",
    ]
    for s in strings[:150]:
        if not s.startswith("RJTOOL_VM_DECOY_"):
            escaped = s.replace("\\", "\\\\").replace('"', '\\"')
            lines.append(f'local _s = "{escaped}"')
    lines.append("")
    lines.append(f'return {{ version = "{meta["version"]}", bytes = {len(data)} }}')
    _atomic_write(dst_path, ("\n".join(lines) + "\n").encode("utf-8"))
    log(f"[LUA] Inspected {os.path.basename(src_path)} (Lua {meta['version']}, {len(strings)} strings)")


def decompile_path(input_path, output_path, tolerant=True, log_cb=None):
    if not os.path.exists(input_path):
        raise FileNotFoundError(f"Lua input path not found: {input_path}")
    if os.path.isfile(input_path):
        target = os.path.join(output_path, os.path.basename(input_path)) if os.path.isdir(output_path) else output_path
        decompile_file(input_path, target, tolerant=tolerant, log_cb=log_cb)
        return 1
    os.makedirs(output_path, exist_ok=True)
    count = 0
    for name in sorted(os.listdir(input_path)):
        src = os.path.join(input_path, name)
        if os.path.isfile(src) and name.lower().endswith(".lua"):
            decompile_file(src, os.path.join(output_path, name), tolerant=tolerant, log_cb=log_cb)
            count += 1
    return count


def compile_file(src_path, dst_path, options=None, log_cb=None):
    """Wrap Lua source into an open Lua 5.3-tagged round-trip container atomically."""
    log = log_cb or (lambda _msg: None)
    if not os.path.isfile(src_path):
        raise FileNotFoundError(f"Lua source file not found: {src_path}")
    opts = options or {}
    with open(src_path, "rb") as f:
        source_bytes = f.read()

    raw_pad = opts.get("padding", 0)
    try:
        padding_pct = max(0, min(100, int(raw_pad)))
    except (TypeError, ValueError):
        padding_pct = 0

    traps = bool(opts.get("traps", False))
    header = bytearray(LUA_SIGNATURE)
    header += bytes([0x53, 0x00]) + LUAC_DATA + bytes([4, 8, 4, 8, 8])
    header += struct.pack("<q", 0x5678) + struct.pack("<d", 370.5)

    payload = zlib.compress(source_bytes, level=6)
    markers = DECOY_MARKER if traps else b""
    padding = b"\x00" * (padding_pct * 8)
    body = bytes(header) + struct.pack("<I", len(payload)) + payload + markers + padding

    _atomic_write(dst_path, body)
    log(f"[LUA] Packed open container {os.path.basename(src_path)} -> {len(body)} bytes")


def compile_path(input_path, output_path, options=None, log_cb=None):
    if not os.path.exists(input_path):
        raise FileNotFoundError(f"Lua input path not found: {input_path}")
    if os.path.isfile(input_path):
        target = os.path.join(output_path, os.path.basename(input_path)) if os.path.isdir(output_path) else output_path
        compile_file(input_path, target, options=options, log_cb=log_cb)
        return 1
    os.makedirs(output_path, exist_ok=True)
    count = 0
    for name in sorted(os.listdir(input_path)):
        src = os.path.join(input_path, name)
        if os.path.isfile(src) and name.lower().endswith(".lua"):
            compile_file(src, os.path.join(output_path, name), options=options, log_cb=log_cb)
            count += 1
    return count
