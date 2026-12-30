package cn.rjtool.mobile;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.os.Build;
import android.os.Debug;
import java.io.BufferedReader;
import java.io.FileReader;
import java.security.MessageDigest;
import java.util.Locale;

/* JADX INFO: renamed from: cn.rjtool.mobile.G */
/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
final class C0000G {
    static {
        System.loadLibrary("x");
    }

    private C0000G() {
    }

    /* JADX INFO: renamed from: c */
    public static boolean m0c(Context context) {
        Signature[] apkContentsSigners;
        try {
            if ((context.getApplicationInfo().flags & 2) == 0) {
                PackageManager packageManager = context.getPackageManager();
                if (Build.VERSION.SDK_INT >= 28) {
                    PackageInfo packageInfo = packageManager.getPackageInfo(context.getPackageName(), 134217728);
                    apkContentsSigners = packageInfo.signingInfo == null ? null : packageInfo.signingInfo.getApkContentsSigners();
                } else {
                    apkContentsSigners = packageManager.getPackageInfo(context.getPackageName(), 64).signatures;
                }
                if (apkContentsSigners != null && apkContentsSigners.length == 1) {
                    return m3v(MessageDigest.getInstance("SHA-256").digest(apkContentsSigners[0].toByteArray()));
                }
            }
        } catch (Throwable unused) {
        }
        return false;
    }

    /* JADX INFO: renamed from: d */
    public static boolean m1d() {
        try {
            if (!Debug.isDebuggerConnected() && !Debug.waitingForDebugger()) {
                BufferedReader bufferedReader = new BufferedReader(new FileReader("/proc/self/status"));
                while (true) {
                    try {
                        String line = bufferedReader.readLine();
                        if (line == null) {
                            bufferedReader.close();
                            String[] strArr = {"frida", "gadget", "xposed", "lsposed", "edxp", "substrate", "riru", "zygisk", "libinject", "injector", "magisk"};
                            BufferedReader bufferedReader2 = new BufferedReader(new FileReader("/proc/self/maps"));
                            while (true) {
                                try {
                                    String line2 = bufferedReader2.readLine();
                                    if (line2 == null) {
                                        bufferedReader2.close();
                                        break;
                                    }
                                    String lowerCase = line2.toLowerCase(Locale.ROOT);
                                    for (int i = 0; i < 11; i++) {
                                        if (lowerCase.contains(strArr[i])) {
                                            bufferedReader2.close();
                                            return true;
                                        }
                                    }
                                } catch (Throwable th) {
                                    try {
                                        bufferedReader2.close();
                                        throw th;
                                    } catch (Throwable th2) {
                                        th.addSuppressed(th2);
                                        throw th;
                                    }
                                }
                            }
                        } else if (line.startsWith("TracerPid:") && !line.substring(10).trim().equals("0")) {
                            bufferedReader.close();
                            return true;
                        }
                    } catch (Throwable th3) {
                        try {
                            bufferedReader.close();
                            throw th3;
                        } catch (Throwable th4) {
                            th3.addSuppressed(th4);
                            throw th3;
                        }
                    }
                }
                return false;
            }
            return true;
        } catch (Throwable unused) {
        }
    }

    /* JADX INFO: renamed from: k */
    public static native byte[] m2k();

    /* JADX INFO: renamed from: v */
    private static native boolean m3v(byte[] bArr);
}
