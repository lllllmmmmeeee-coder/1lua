"""
Open, unencrypted loader for RJTool Python core.
Replaces the encrypted rjcore/base64/libx.so bootstrap with direct module imports.
"""

import core


def load(*_args, **_kwargs):
    """Return the plain core module directly without decryption or base64 decoding."""
    return core


def get_core_info():
    """Return human-readable runtime metadata for the open core self-check screen."""
    return {
        "ok": True,
        "name": "RJTool Open Core",
        "version": "1.0.59-open",
        "encrypted": False,
        "modules": ["rjloader.py", "core.py", "pak.py", "lua.py"],
    }


def android_unpack_pak(inputDir, outputDir, options=None):
    return core.android_unpack_pak(inputDir, outputDir, options)


def android_repack_pak(inputDir, editedDir, outputPak, indexCsv=""):
    return core.android_repack_pak(inputDir, editedDir, outputPak, indexCsv)


def android_decompile_lua(inputDir, outputDir, tolerant=True):
    return core.android_decompile_lua(inputDir, outputDir, tolerant)


def android_compile_lua(inputDir, outputDir, options=None):
    return core.android_compile_lua(inputDir, outputDir, options)
