package com.chaquo.python;

import java.util.Objects;

/* JADX INFO: loaded from: classes.dex */
public class Python {
    private static boolean failed;
    private static Python instance = new Python();
    private static Platform platform;

    public static class Platform {
        public String getPath() {
            return null;
        }

        public void onStart(Python python) {
        }
    }

    private Python() {
    }

    public static Python getInstance() {
        Python python;
        synchronized (Python.class) {
            try {
                if (!isStarted()) {
                    start(new GenericPlatform());
                }
                python = instance;
            } catch (Throwable th) {
                throw th;
            }
        }
        return python;
    }

    private native long getModuleNative(String str);

    public static Platform getPlatform() {
        Platform platform2;
        synchronized (Python.class) {
            try {
                platform2 = platform;
            } catch (Throwable th) {
                throw th;
            }
        }
        return platform2;
    }

    public static boolean isStarted() {
        boolean z;
        synchronized (Python.class) {
            try {
                z = platform != null;
            } catch (Throwable th) {
                throw th;
            }
        }
        return z;
    }

    public static void start(Platform platform2) {
        synchronized (Python.class) {
            try {
                if (isStarted()) {
                    throw new IllegalStateException("Python already started");
                }
                if (failed) {
                    throw new IllegalStateException("Python startup previously failed, and cannot be retried");
                }
                try {
                    startNative(platform2, platform2.getPath());
                    platform2.onStart(instance);
                    platform = platform2;
                } catch (Throwable th) {
                    failed = true;
                    throw th;
                }
            } catch (Throwable th2) {
                throw th2;
            }
        }
    }

    private static native void startNative(Platform platform2, String str);

    public PyObject getBuiltins() {
        return getModule("builtins");
    }

    public PyObject getModule(String str) {
        PyObject pyObject = PyObject.getInstance(getModuleNative(str));
        Objects.requireNonNull(pyObject);
        return pyObject;
    }
}
