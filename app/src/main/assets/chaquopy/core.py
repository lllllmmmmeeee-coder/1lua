"""
Open RJTool core API exposing the four standard JSON-returning entrypoints:
- android_unpack_pak(inputDir, outputDir, options)
- android_repack_pak(inputDir, editedDir, outputPak, indexCsv)
- android_decompile_lua(inputDir, outputDir, tolerant)
- android_compile_lua(inputDir, outputDir, options)
"""

import json
import os

import lua as lua_tool
import pak as pak_tool


def _parse_options(options):
    if options is None:
        return {}
    if isinstance(options, dict):
        return options
    if isinstance(options, str) and options.strip():
        parsed = json.loads(options)
        if not isinstance(parsed, dict):
            raise ValueError("Options JSON must be an object")
        return parsed
    return {}


def _response(ok, count=0, log="", message=""):
    return json.dumps(
        {
            "ok": bool(ok),
            "count": int(count),
            "log": str(log),
            "message": str(message),
        },
        ensure_ascii=False,
    )


def android_unpack_pak(inputDir, outputDir, options=None):
    """Unpack a .pak file (or directory of .pak files) into outputDir."""
    logs = []
    try:
        opts = _parse_options(options)
        count = pak_tool.unpack_pak(
            input_path=inputDir,
            output_dir=outputDir,
            lua_only=bool(opts.get("pak_lua_only", False)),
            decompile_lua=bool(opts.get("pak_decompile_lua", False)),
            tolerant=bool(opts.get("lua_decompile_tolerant", True)),
            log_cb=logs.append,
        )
        return _response(True, count, "\n".join(logs), f"Unpacked {count} files to {outputDir}")
    except Exception as exc:
        logs.append(f"[ERROR] {type(exc).__name__}: {exc}")
        return _response(False, 0, "\n".join(logs), str(exc))


def android_repack_pak(inputDir, editedDir, outputPak, indexCsv=""):
    """Repack edited files into outputPak using index.csv mapping or EDITTED structure."""
    logs = []
    try:
        csv_path = str(indexCsv).strip() if indexCsv else ""
        if csv_path and not os.path.isfile(csv_path):
            raise FileNotFoundError(f"index.csv does not exist: {csv_path}")
        mode = "index" if csv_path else "edited"
        count = pak_tool.repack_pak(
            original_pak=inputDir,
            edited_dir=editedDir,
            output_pak=outputPak,
            index_csv=csv_path,
            mode=mode,
            log_cb=logs.append,
        )
        return _response(True, count, "\n".join(logs), f"Repacked {count} entries into {outputPak}")
    except Exception as exc:
        logs.append(f"[ERROR] {type(exc).__name__}: {exc}")
        return _response(False, 0, "\n".join(logs), str(exc))


def android_decompile_lua(inputDir, outputDir, tolerant=True):
    """Decompile/inspect Lua bytecode file(s) into readable Lua listing or restored source."""
    logs = []
    try:
        count = lua_tool.decompile_path(
            input_path=inputDir,
            output_path=outputDir,
            tolerant=bool(tolerant),
            log_cb=logs.append,
        )
        return _response(True, count, "\n".join(logs), f"Processed {count} Lua file(s)")
    except Exception as exc:
        logs.append(f"[ERROR] {type(exc).__name__}: {exc}")
        return _response(False, 0, "\n".join(logs), str(exc))


def android_compile_lua(inputDir, outputDir, options=None):
    """Pack Lua source file(s) into open reference containers (Android Kotlin app uses LuaJ for real bytecode)."""
    logs = []
    try:
        opts = _parse_options(options)
        count = lua_tool.compile_path(
            input_path=inputDir,
            output_path=outputDir,
            options=opts,
            log_cb=logs.append,
        )
        return _response(True, count, "\n".join(logs), f"Packed {count} Lua file(s)")
    except Exception as exc:
        logs.append(f"[ERROR] {type(exc).__name__}: {exc}")
        return _response(False, 0, "\n".join(logs), str(exc))
