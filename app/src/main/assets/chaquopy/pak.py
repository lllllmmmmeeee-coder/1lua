"""
Open Unreal Engine PAK archive reader/writer (magic 0x5A6F12E1, zlib compression).
Streaming implementation with full bounds checks, realpath traversal protection,
and atomic temp-file writes mirroring PakTool.kt.
"""

import hashlib
import os
import struct
import tempfile
import zlib

import lua as lua_tool

PAK_MAGIC = 0x5A6F12E1
PAK_VERSION_DEFAULT = 4
FOOTER_SIZE = 44
MAX_FOOTER_SCAN = 256
MAX_INDEX_BYTES = 128 * 1024 * 1024
MAX_ENTRY_COUNT = 1_000_000
MAX_BLOCK_COUNT = 200_000
MAX_FSTRING_BYTES = 16 * 1024
COMPRESS_NONE = 0
COMPRESS_ZLIB = 1
INLINE_HEADER_SIZE = 53
IO_CHUNK = 16 * 1024


def _read_fstring(buf, offset):
    if offset + 4 > len(buf):
        raise ValueError("Truncated FString length")
    length = struct.unpack_from("<i", buf, offset)[0]
    offset += 4
    if length == 0:
        return "", offset
    if length == -2147483648:
        raise ValueError("Invalid FString length (INT_MIN)")
    if length < 0:
        byte_len = (-length) * 2
        if byte_len > MAX_FSTRING_BYTES or offset + byte_len > len(buf):
            raise ValueError(f"UTF-16 FString out of bounds (bytes={byte_len})")
        raw = buf[offset : offset + byte_len]
        offset += byte_len
        return raw.decode("utf-16-le", errors="replace").rstrip("\x00"), offset
    if length > MAX_FSTRING_BYTES or offset + length > len(buf):
        raise ValueError(f"UTF-8 FString out of bounds (bytes={length})")
    raw = buf[offset : offset + length]
    offset += length
    return raw.decode("utf-8", errors="replace").rstrip("\x00"), offset


def _write_fstring(text):
    encoded = text.encode("utf-8") + b"\x00"
    return struct.pack("<i", len(encoded)) + encoded


def _is_safe_child(base_dir, candidate):
    base_real = os.path.realpath(base_dir)
    cand_real = os.path.realpath(candidate)
    try:
        return os.path.commonpath([base_real, cand_real]) == base_real and cand_real != base_real
    except ValueError:
        return False


def _load_index_csv(index_csv):
    """Map lowercase filename -> canonical relative PAK path from index.csv."""
    mapping = {}
    if not index_csv or not os.path.isfile(index_csv):
        raise FileNotFoundError(f"index.csv not found: {index_csv}")
    with open(index_csv, "r", encoding="utf-8", errors="ignore") as f:
        for line in f:
            rel = line.strip().replace("\\", "/").lstrip("/")
            if not rel:
                continue
            name = os.path.basename(rel).lower()
            if name not in mapping:
                mapping[name] = rel
    return mapping


def _find_footer(f):
    """Locate the Unreal PAK footer (magic 0x5A6F12E1) near the end of file stream."""
    f.seek(0, os.SEEK_END)
    file_len = f.tell()
    if file_len < FOOTER_SIZE:
        raise ValueError("File is too small to be a valid Unreal PAK archive")

    scan_len = min(file_len, MAX_FOOTER_SCAN)
    scan_start = file_len - scan_len
    f.seek(scan_start)
    tail = f.read(scan_len)

    magic_bytes = struct.pack("<I", PAK_MAGIC)
    rel_pos = tail.rfind(magic_bytes)
    if rel_pos == -1 or (scan_start + rel_pos + FOOTER_SIZE) > file_len:
        raise ValueError(f"Valid PAK magic 0x{PAK_MAGIC:08X} footer not found")

    version, index_offset, index_size = struct.unpack_from("<IQQ", tail, rel_pos + 4)
    if index_size > MAX_INDEX_BYTES or index_offset > file_len - index_size:
        raise ValueError("PAK index offset/size exceeds archive size")
    return version, index_offset, index_size, file_len


def _parse_index(f, index_offset, index_size, file_len):
    """Parse mount point and entry records from the bounded PAK index block."""
    f.seek(index_offset)
    idx = f.read(index_size)
    if len(idx) != index_size:
        raise ValueError("Truncated PAK index data")

    cursor = 0
    mount_point, cursor = _read_fstring(idx, cursor)
    if cursor + 4 > len(idx):
        raise ValueError("Truncated PAK entry count")
    entry_count = struct.unpack_from("<i", idx, cursor)[0]
    cursor += 4
    if entry_count < 0 or entry_count > MAX_ENTRY_COUNT:
        raise ValueError(f"Invalid PAK entry count: {entry_count}")

    entries = []
    for _ in range(entry_count):
        filename, cursor = _read_fstring(idx, cursor)
        if cursor + 48 > len(idx):
            raise ValueError(f"Truncated entry header for '{filename}'")
        pos, comp_size, uncomp_size, comp_method = struct.unpack_from("<QQQI", idx, cursor)
        cursor += 28
        sha1 = idx[cursor : cursor + 20]
        cursor += 20

        blocks = []
        if comp_method != COMPRESS_NONE:
            if cursor + 4 > len(idx):
                raise ValueError(f"Truncated block count for '{filename}'")
            block_count = struct.unpack_from("<i", idx, cursor)[0]
            cursor += 4
            if block_count < 0 or block_count > MAX_BLOCK_COUNT or cursor + block_count * 16 > len(idx):
                raise ValueError(f"Invalid block count ({block_count}) for '{filename}'")
            for _ in range(block_count):
                b_start, b_end = struct.unpack_from("<QQ", idx, cursor)
                cursor += 16
                if b_end < b_start or b_end > file_len:
                    raise ValueError(f"Invalid block range [{b_start}, {b_end}] for '{filename}'")
                blocks.append((b_start, b_end))
        if cursor + 5 > len(idx):
            raise ValueError(f"Truncated entry flags for '{filename}'")
        encrypted = idx[cursor] != 0
        cursor += 1
        comp_block_size = struct.unpack_from("<I", idx, cursor)[0]
        cursor += 4

        entries.append(
            {
                "name": filename.replace("\\", "/").lstrip("/"),
                "pos": pos,
                "comp_size": comp_size,
                "uncomp_size": uncomp_size,
                "comp_method": comp_method,
                "sha1": sha1,
                "blocks": blocks,
                "encrypted": encrypted,
                "comp_block_size": comp_block_size,
            }
        )
    return mount_point, entries


def _copy_bounded(f, out_f, count):
    remaining = count
    while remaining > 0:
        chunk = f.read(min(remaining, IO_CHUNK))
        if not chunk:
            raise ValueError("Unexpected EOF reading uncompressed PAK entry")
        out_f.write(chunk)
        remaining -= len(chunk)


def _inflate_bounded(f, out_f, comp_len):
    decomp = zlib.decompressobj()
    remaining = comp_len
    while remaining > 0:
        chunk = f.read(min(remaining, IO_CHUNK))
        if not chunk:
            raise ValueError("Unexpected EOF reading zlib stream")
        remaining -= len(chunk)
        out_f.write(decomp.decompress(chunk))
    out_f.write(decomp.flush())


def _extract_entry_to_stream(f, file_len, entry, out_f):
    if entry["encrypted"]:
        raise ValueError(f"Entry is encrypted and cannot be read in open mode: {entry['name']}")

    if entry["comp_method"] == COMPRESS_NONE:
        start = entry["pos"] + INLINE_HEADER_SIZE
        if entry["uncomp_size"] > file_len - start:
            start = entry["pos"]
        if entry["uncomp_size"] > file_len - start:
            raise ValueError(f"Entry exceeds archive bounds: {entry['name']}")
        f.seek(start)
        _copy_bounded(f, out_f, entry["uncomp_size"])
        return

    if entry["comp_method"] == COMPRESS_ZLIB:
        if entry["blocks"]:
            for b_start, b_end in entry["blocks"]:
                f.seek(b_start)
                _inflate_bounded(f, out_f, b_end - b_start)
        else:
            start = entry["pos"] + INLINE_HEADER_SIZE
            if entry["comp_size"] > file_len - start:
                raise ValueError(f"Compressed entry exceeds archive bounds: {entry['name']}")
            f.seek(start)
            _inflate_bounded(f, out_f, entry["comp_size"])
        return

    raise ValueError(f"Unsupported compression method {entry['comp_method']} in {entry['name']}")


def unpack_pak(input_path, output_dir, lua_only=False, decompile_lua=False, tolerant=True, log_cb=None):
    """Unpack one .pak file or all .pak files in input_path into output_dir."""
    log = log_cb or (lambda _msg: None)
    pak_files = []
    if os.path.isdir(input_path):
        for name in sorted(os.listdir(input_path)):
            full = os.path.join(input_path, name)
            if os.path.isfile(full) and name.lower().endswith(".pak"):
                pak_files.append(full)
    elif os.path.isfile(input_path):
        pak_files.append(input_path)
    else:
        raise FileNotFoundError(f"Input PAK path not found: {input_path}")

    if not pak_files:
        raise ValueError(f"No .pak files found in: {input_path}")

    os.makedirs(output_dir, exist_ok=True)
    total_extracted = 0

    for pak_file in pak_files:
        log(f"[PAK] Opening {os.path.basename(pak_file)}")
        pak_out = (
            os.path.join(output_dir, os.path.splitext(os.path.basename(pak_file))[0])
            if os.path.isdir(input_path)
            else output_dir
        )
        os.makedirs(pak_out, exist_ok=True)

        with open(pak_file, "rb") as f:
            version, index_offset, index_size, file_len = _find_footer(f)
            mount_point, entries = _parse_index(f, index_offset, index_size, file_len)
            log(f"[PAK] Version={version}, Mount='{mount_point}', Entries={len(entries)}")

            for entry in entries:
                rel = entry["name"]
                if lua_only and not rel.lower().endswith(".lua"):
                    continue
                target = os.path.join(pak_out, rel)
                if not _is_safe_child(pak_out, target):
                    log(f"[SKIP] Unsafe path: {rel}")
                    continue

                parent = os.path.dirname(target)
                os.makedirs(parent, exist_ok=True)
                fd, tmp_path = tempfile.mkstemp(prefix=".rjtmp-", dir=parent)
                try:
                    with os.fdopen(fd, "wb") as out:
                        _extract_entry_to_stream(f, file_len, entry, out)
                    os.replace(tmp_path, target)
                except Exception:
                    if os.path.exists(tmp_path):
                        os.remove(tmp_path)
                    raise

                if decompile_lua and rel.lower().endswith(".lua"):
                    with open(target, "rb") as chk:
                        is_bc = chk.read(4) == b"\x1bLua"
                    if is_bc:
                        stem = os.path.splitext(target)[0]
                        decomp_target = stem + ".decompiled.lua"
                        try:
                            lua_tool.decompile_file(target, decomp_target, tolerant=tolerant, log_cb=log)
                        except Exception as exc:
                            log(f"[WARN] Lua decompile skipped for {rel}: {exc}")

                total_extracted += 1

    log(f"[DONE] Extracted {total_extracted} file(s)")
    return total_extracted


def repack_pak(original_pak, edited_dir, output_pak, index_csv="", mode="edited", log_cb=None):
    """Build a valid zlib-compressed Unreal PAK archive atomically from edited_dir."""
    log = log_cb or (lambda _msg: None)
    if not os.path.isdir(edited_dir):
        raise FileNotFoundError(f"EDITTED directory not found: {edited_dir}")

    if original_pak and os.path.isfile(original_pak):
        if os.path.realpath(original_pak) == os.path.realpath(output_pak):
            raise ValueError("Output PAK must not overwrite original PAK")

    csv_map = _load_index_csv(index_csv) if mode == "index" else {}
    overlay_files = {}
    seen_names = {}

    for root, _, files in os.walk(edited_dir):
        for fname in sorted(files):
            full_path = os.path.join(root, fname)
            rel_path = os.path.relpath(full_path, edited_dir).replace("\\", "/")
            if mode == "index":
                key = fname.lower()
                if key in seen_names and seen_names[key] != rel_path:
                    log(f"[WARN] Basename collision in INDEX mode: {seen_names[key]} vs {rel_path}")
                seen_names[key] = rel_path
                mapped = csv_map.get(key)
                if mapped:
                    rel_path = mapped
            if rel_path.startswith("/") or ".." in rel_path.split("/"):
                log(f"[SKIP] Unsafe overlay path: {rel_path}")
                continue
            overlay_files[rel_path] = full_path

    out_dir = os.path.dirname(os.path.abspath(output_pak))
    os.makedirs(out_dir, exist_ok=True)
    fd, tmp_pak = tempfile.mkstemp(prefix=".rjtmp-", suffix=".pak", dir=out_dir)

    try:
        orig_f = open(original_pak, "rb") if (original_pak and os.path.isfile(original_pak)) else None
        try:
            base_entries = {}
            mount_point = "../../../"
            file_len = 0
            if orig_f is not None:
                log(f"[PAK] Loading base archive: {os.path.basename(original_pak)}")
                _, idx_off, idx_size, file_len = _find_footer(orig_f)
                mount_point, orig_list = _parse_index(orig_f, idx_off, idx_size, file_len)
                for entry in orig_list:
                    base_entries[entry["name"]] = entry

            all_keys = sorted(set(base_entries.keys()) | set(overlay_files.keys()))
            if not all_keys:
                raise ValueError("No files available to pack into output PAK")

            log(f"[PAK] Packing {len(all_keys)} entries ({len(overlay_files)} from EDITTED)")
            index_buf = bytearray()
            index_buf += _write_fstring(mount_point)
            index_buf += struct.pack("<i", len(all_keys))

            with os.fdopen(fd, "wb") as out:
                fd = -1
                for rel_path in all_keys:
                    if rel_path in overlay_files:
                        with open(overlay_files[rel_path], "rb") as src:
                            raw = src.read()
                    else:
                        import io
                        buf = io.BytesIO()
                        _extract_entry_to_stream(orig_f, file_len, base_entries[rel_path], buf)
                        raw = buf.getvalue()

                    compressed = zlib.compress(raw, level=6)
                    use_zlib = len(compressed) < len(raw)
                    body = compressed if use_zlib else raw
                    method = COMPRESS_ZLIB if use_zlib else COMPRESS_NONE
                    sha1 = hashlib.sha1(body).digest()

                    entry_pos = out.tell()
                    out.write(struct.pack("<QQQI", 0, len(body), len(raw), method))
                    out.write(sha1)
                    out.write(struct.pack("<BI", 0, len(raw) if use_zlib else 0))
                    if use_zlib:
                        block_start = out.tell()
                        out.write(body)
                        block_end = out.tell()
                        blocks = [(block_start, block_end)]
                    else:
                        out.write(body)
                        blocks = []

                    index_buf += _write_fstring(rel_path)
                    index_buf += struct.pack("<QQQI", entry_pos, len(body), len(raw), method)
                    index_buf += sha1
                    if use_zlib:
                        index_buf += struct.pack("<i", len(blocks))
                        for b_start, b_end in blocks:
                            index_buf += struct.pack("<QQ", b_start, b_end)
                    index_buf += struct.pack("<BI", 0, len(raw) if use_zlib else 0)

                index_offset = out.tell()
                out.write(index_buf)
                footer = struct.pack("<IIQQ", PAK_MAGIC, PAK_VERSION_DEFAULT, index_offset, len(index_buf))
                footer += hashlib.sha1(index_buf).digest()
                out.write(footer)

            os.replace(tmp_pak, output_pak)
            log(f"[DONE] Wrote {output_pak} ({len(all_keys)} entries)")
            return len(all_keys)
        finally:
            if orig_f is not None:
                orig_f.close()
    except Exception:
        if fd != -1:
            os.close(fd)
        if os.path.exists(tmp_pak):
            os.remove(tmp_pak)
        raise
