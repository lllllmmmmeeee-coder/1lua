"""Bridge between Kotlin and rjcore_extracted.pyc."""
import os
import sys
import json
import traceback
import importlib.util
from pathlib import Path

_rjcore = None

def _load_rjcore():
    global _rjcore
    if _rjcore is not None:
        return _rjcore
    here = Path(__file__).parent
    pyc = here / "rjcore_extracted.pyc"
    if not pyc.exists():
        raise FileNotFoundError(f"rjcore_extracted.pyc missing at {pyc}")

    import builtins
    class _Stub:
        @staticmethod
        def reportPakProgress(*a, **k): pass
        @staticmethod
        def reportLuaCompileProgress(*a, **k): pass
        @staticmethod
        def reportLuaDecompileProgress(*a, **k): pass

    def _jclass(name):
        if "MainActivity" in name or "LuaToolchain" in name:
            return _Stub
        raise RuntimeError(f"Unknown jclass: {name}")
    builtins.jclass = _jclass

    spec = importlib.util.spec_from_file_location("rjcore", str(pyc))
    module = importlib.util.module_from_spec(spec)
    sys.modules["rjcore"] = module
    spec.loader.exec_module(module)
    _rjcore = module
    return module

def _json_ok(data=None, **kw):
    d = {"ok": True}
    if data is not None: d["data"] = data
    d.update(kw)
    return json.dumps(d, ensure_ascii=False)

def _json_err(msg, tb=None):
    d = {"ok": False, "message": str(msg)}
    if tb: d["traceback"] = tb
    return json.dumps(d, ensure_ascii=False)

def unpack_pak(input_path, output_dir, temp_dir):
    try:
        rj = _load_rjcore()
        os.makedirs(temp_dir, exist_ok=True)
        os.makedirs(output_dir, exist_ok=True)
        res = rj.android_unpack_pak(input_path, output_dir, False, True, temp_dir, True)
        return _json_ok(str(res))
    except Exception as e:
        return _json_err(e, traceback.format_exc())

def repack_pak(input_path, edit_dir, output_path, index_path, temp_dir):
    try:
        rj = _load_rjcore()
        res = rj.android_repack_pak(input_path, edit_dir, output_path, index_path, False)
        return _json_ok(str(res))
    except Exception as e:
        return _json_err(e, traceback.format_exc())

def decompile_lua(input_path, output_dir, temp_dir, tolerant):
    try:
        rj = _load_rjcore()
        res = rj.android_decompile_lua(input_path, output_dir, temp_dir, True, tolerant)
        return _json_ok(str(res))
    except Exception as e:
        return _json_err(e, traceback.format_exc())

def compile_lua(input_path, output_dir, temp_dir, strength, options):
    try:
        rj = _load_rjcore()
        res = rj.android_compile_lua(input_path, output_dir, temp_dir, "", strength, options)
        return _json_ok(str(res))
    except Exception as e:
        return _json_err(e, traceback.format_exc())
