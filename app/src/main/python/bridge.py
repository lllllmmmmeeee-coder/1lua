"""Bridge between Kotlin and rjcore (embedded as Base64 in rjcore_embedded.py)."""
import os
import sys
import json
import traceback
import importlib.util
import tempfile

_rjcore = None


def _load_rjcore():
    global _rjcore
    if _rjcore is not None:
        return _rjcore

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

    try:
        from rjcore_embedded import get_bytes
    except Exception as e:
        raise RuntimeError(f"rjcore_embedded module missing: {e}")
    raw = get_bytes()

    tmp = tempfile.NamedTemporaryFile(suffix=".pyc", delete=False)
    try:
        tmp.write(raw)
        tmp.close()
        spec = importlib.util.spec_from_file_location("rjcore", tmp.name)
        module = importlib.util.module_from_spec(spec)
        sys.modules["rjcore"] = module
        spec.loader.exec_module(module)
        _rjcore = module
        return module
    except Exception:
        try:
            os.unlink(tmp.name)
        except Exception:
            pass
        raise


def _json_ok(data=None, **kw):
    d = {"ok": True}
    if data is not None:
        d["data"] = data
    d.update(kw)
    return json.dumps(d, ensure_ascii=False)


def _json_err(msg, tb=None, **kw):
    d = {"ok": False, "message": str(msg)}
    if tb:
        d["traceback"] = tb
    d.update(kw)
    return json.dumps(d, ensure_ascii=False)


def _normalize_rjcore_result(res):
    """Preserve real ok/count/log/message returned by rjcore instead of masking failures as ok=True."""
    if isinstance(res, dict):
        return res
    if isinstance(res, str):
        text = res.strip()
        if text.startswith("{") and text.endswith("}"):
            try:
                parsed = json.loads(text)
                if isinstance(parsed, dict):
                    return parsed
            except Exception:
                pass
        return {"ok": bool(text), "message": text, "log": text}
    return {"ok": res is not None and res is not False, "message": str(res or "")}


def _scan_output_files(output_dir):
    non_empty = 0
    empty = 0
    for root, _dirs, files in os.walk(output_dir):
        for name in files:
            if name.endswith(".tmp"):
                continue
            full = os.path.join(root, name)
            try:
                sz = os.path.getsize(full)
                if sz > 0:
                    non_empty += 1
                else:
                    empty += 1
            except OSError:
                pass
    return non_empty, empty


def _snapshot_files(output_dir):
    snap = {}
    if not os.path.isdir(output_dir):
        return snap
    for root, _dirs, files in os.walk(output_dir):
        for name in files:
            if name.endswith(".tmp"):
                continue
            full = os.path.join(root, name)
            try:
                st = os.stat(full)
                snap[full] = (st.st_size, st.st_mtime_ns)
            except OSError:
                pass
    return snap


def unpack_pak(input_path, output_dir, temp_dir, lua_only=False, decompile_lua=False, tolerant=True):
    try:
        rj = _load_rjcore()
        os.makedirs(temp_dir, exist_ok=True)
        os.makedirs(output_dir, exist_ok=True)
        before = _snapshot_files(output_dir)
        res = rj.android_unpack_pak(
            input_path,
            output_dir,
            bool(lua_only),
            bool(decompile_lua),
            temp_dir,
            bool(tolerant),
        )
        parsed = _normalize_rjcore_result(res)
        after = _snapshot_files(output_dir)

        new_non_empty = 0
        new_empty = 0
        for path, meta in after.items():
            if path not in before or before[path] != meta:
                if meta[0] > 0:
                    new_non_empty += 1
                else:
                    new_empty += 1

        total_non_empty, total_empty = _scan_output_files(output_dir)
        reported_ok = bool(parsed.get("ok", False))
        reported_msg = str(parsed.get("message") or parsed.get("error") or "")
        reported_log = str(parsed.get("log") or "")

        if not reported_ok:
            return _json_err(
                reported_msg or "rjcore unpack failed",
                count=0,
                log=reported_log,
                empty_count=new_empty,
            )

        effective_non_empty = new_non_empty if (new_non_empty > 0 or new_empty > 0) else total_non_empty
        effective_empty = new_empty if (new_non_empty > 0 or new_empty > 0) else total_empty
        if effective_non_empty == 0:
            return _json_err(
                f"PAK unpack produced no non-empty files (empty={effective_empty}). {reported_msg}".strip(),
                count=0,
                log=reported_log,
                empty_count=effective_empty,
            )

        return _json_ok(
            count=effective_non_empty,
            empty_count=effective_empty,
            log=reported_log,
            message=reported_msg or f"Unpacked {effective_non_empty} non-empty file(s)",
        )
    except Exception as e:
        return _json_err(e, traceback.format_exc())


def repack_pak(input_path, edit_dir, output_path, index_path, temp_dir):
    try:
        rj = _load_rjcore()
        res = rj.android_repack_pak(input_path, edit_dir, output_path, index_path, False)
        parsed = _normalize_rjcore_result(res)
        if not bool(parsed.get("ok", False)):
            return _json_err(
                parsed.get("message") or parsed.get("error") or "rjcore repack failed",
                log=str(parsed.get("log") or ""),
            )
        if output_path and (not os.path.isfile(output_path) or os.path.getsize(output_path) == 0):
            return _json_err(f"Repacked PAK missing or empty: {output_path}")
        return _json_ok(
            count=int(parsed.get("count", 1) or 1),
            log=str(parsed.get("log") or ""),
            message=str(parsed.get("message") or f"Repacked {output_path}"),
        )
    except Exception as e:
        return _json_err(e, traceback.format_exc())


def decompile_lua(input_path, output_dir, temp_dir, tolerant):
    try:
        rj = _load_rjcore()
        res = rj.android_decompile_lua(input_path, output_dir, temp_dir, True, tolerant)
        parsed = _normalize_rjcore_result(res)
        if not bool(parsed.get("ok", False)):
            return _json_err(parsed.get("message") or "rjcore decompile failed", log=str(parsed.get("log") or ""))
        return _json_ok(**parsed)
    except Exception as e:
        return _json_err(e, traceback.format_exc())


def compile_lua(input_path, output_dir, temp_dir, strength, options):
    try:
        rj = _load_rjcore()
        res = rj.android_compile_lua(input_path, output_dir, temp_dir, "", strength, options)
        parsed = _normalize_rjcore_result(res)
        if not bool(parsed.get("ok", False)):
            return _json_err(parsed.get("message") or "rjcore compile failed", log=str(parsed.get("log") or ""))
        return _json_ok(**parsed)
    except Exception as e:
        return _json_err(e, traceback.format_exc())
