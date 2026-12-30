package cn.rjtool.mobile;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import unluac.Configuration;
import unluac.Main;
import unluac.Remapper;
import unluac.parse.BHeader;
import unluac.parse.LFunction;
import unluac.parse.LObject;
import unluac.parse.LString;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final class LuaToolchain {
    private LuaToolchain() {
    }

    public static boolean decompile(String str, String str2, String str3) {
        return decompile(str, str2, str3, true);
    }

    private static boolean hasProtectedMarker(LFunction lFunction) {
        String str;
        LObject[] lObjectArr = lFunction.constants;
        if (lObjectArr == null) {
            return false;
        }
        for (LObject lObject : lObjectArr) {
            if ((lObject instanceof LString) && (str = ((LString) lObject).value) != null && str.startsWith("RJTOOL_VM_DECOY_")) {
                return true;
            }
        }
        return false;
    }

    private static int injectProtectedJump(LFunction lFunction) {
        int length;
        if (hasProtectedMarker(lFunction)) {
            int[] iArr = lFunction.code;
            int i = 0;
            for (int length2 = iArr.length - 1; length2 >= 0; length2--) {
                int i2 = iArr[length2];
                if ((i2 & 63) == 30 && (length = ((iArr.length + 2048) - length2) - (-131070)) >= 0 && length <= 262143) {
                    iArr[length2] = (i2 & 16383) | (length << 14);
                    i++;
                    if (i >= 6) {
                        break;
                    }
                }
            }
            if (i > 0) {
                return i;
            }
        }
        int iInjectProtectedJump = 0;
        for (LFunction lFunction2 : lFunction.functions) {
            iInjectProtectedJump += injectProtectedJump(lFunction2);
        }
        return iInjectProtectedJump;
    }

    private static byte[] readBytes(File file) throws IOException {
        FileInputStream fileInputStream = new FileInputStream(file);
        try {
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream((int) Math.min(file.length(), 4194304L));
            try {
                byte[] bArr = new byte[65536];
                while (true) {
                    int i = fileInputStream.read(bArr);
                    if (i == -1) {
                        byte[] byteArray = byteArrayOutputStream.toByteArray();
                        byteArrayOutputStream.close();
                        fileInputStream.close();
                        return byteArray;
                    }
                    byteArrayOutputStream.write(bArr, 0, i);
                    try {
                        fileInputStream.close();
                    } catch (Throwable th) {
                        th.addSuppressed(th);
                    }
                    throw th;
                }
            } catch (Throwable th2) {
                try {
                    byteArrayOutputStream.close();
                } catch (Throwable th3) {
                    th2.addSuppressed(th3);
                }
                throw th2;
            }
        } catch (Throwable th4) {
            fileInputStream.close();
            throw th4;
        }
    }

    public static void remap(String str, String str2, String str3) {
        Remapper.remap(str, str2, str3);
    }

    public static void remapProtected(String str, String str2, String str3) throws IOException {
        remapProtected(str, str2, str3, "", 0, 0);
    }

    private static void reportProgress(String str, String str2, int i, int i2, double d) {
        if (str == null || str.isEmpty() || i2 <= i) {
            return;
        }
        MainActivity.reportLuaCompileProgress(str, str2, i + ((int) Math.round(((double) (i2 - i)) * d)));
    }

    /* JADX WARN: Code duplicated, block: B:19:0x0049  */
    private static int sanitizeProtectedControlFlow(LFunction lFunction) {
        int i;
        int[] iArr = lFunction.code;
        int iSanitizeProtectedControlFlow = 0;
        for (int i2 = 0; i2 < iArr.length; i2++) {
            int i3 = iArr[i2];
            if ((i3 & 63) == 30) {
                long j = ((long) i2) + 1 + ((long) (((i3 >>> 14) & 262143) - 131071));
                if (j < 0 || j >= iArr.length) {
                    iArr[i2] = 17;
                    int i4 = iSanitizeProtectedControlFlow + 1;
                    if (i2 > 0) {
                        int i5 = i2 - 1;
                        int i6 = iArr[i5] & 63;
                        if (i6 < 31 || i6 > 35) {
                            iSanitizeProtectedControlFlow = i4;
                        } else {
                            iArr[i5] = 17;
                            iSanitizeProtectedControlFlow += 2;
                        }
                    } else {
                        iSanitizeProtectedControlFlow = i4;
                    }
                }
            }
        }
        for (int i7 = 0; i7 < iArr.length; i7++) {
            int i8 = iArr[i7] & 63;
            if (i8 >= 31 && i8 <= 35 && ((i = i7 + 1) >= iArr.length || (iArr[i] & 63) != 30)) {
                iArr[i7] = 17;
                iSanitizeProtectedControlFlow++;
            }
        }
        for (LFunction lFunction2 : lFunction.functions) {
            iSanitizeProtectedControlFlow += sanitizeProtectedControlFlow(lFunction2);
        }
        return iSanitizeProtectedControlFlow;
    }

    public static boolean decompile(String str, String str2, String str3, boolean z) throws Exception {
        Configuration configuration = new Configuration();
        configuration.opmap = str3;
        try {
            Main.decompile(str, str2, configuration);
            return false;
        } catch (Exception e) {
            if (!z) {
                throw e;
            }
            File file = new File(str);
            File file2 = new File(str2);
            File parentFile = file2.getParentFile();
            try {
                Configuration configuration2 = new Configuration();
                configuration2.opmap = str3;
                configuration2.variable = Configuration.VariableMode.NODEBUG;
                if (file2.exists() && !file2.delete()) {
                    throw new IllegalStateException("无法清理反编译临时文件");
                }
                Main.decompile(str, str2, configuration2);
                return true;
            } catch (Exception e2) {
                if (file2.exists() && !file2.delete()) {
                    throw new IllegalStateException("无法清理反编译临时文件", e2);
                }
                File fileCreateTempFile = File.createTempFile(".rjtool-tolerant-", ".luac", parentFile);
                try {
                    Configuration configuration3 = new Configuration();
                    configuration3.opmap = str3;
                    BHeader bHeader = new BHeader(ByteBuffer.wrap(readBytes(file)), configuration3);
                    if (sanitizeProtectedControlFlow(bHeader.main) == 0) {
                        throw e;
                    }
                    FileOutputStream fileOutputStream = new FileOutputStream(fileCreateTempFile);
                    try {
                        bHeader.write(fileOutputStream);
                        fileOutputStream.close();
                        if (file2.exists() && !file2.delete()) {
                            throw new IllegalStateException("无法替换反编译临时文件");
                        }
                        Configuration configuration4 = new Configuration();
                        configuration4.opmap = str3;
                        configuration4.variable = Configuration.VariableMode.NODEBUG;
                        Main.decompile(fileCreateTempFile.getAbsolutePath(), str2, configuration4);
                        if (fileCreateTempFile.exists()) {
                            fileCreateTempFile.delete();
                        }
                        return true;
                    } catch (Throwable th) {
                        try {
                            fileOutputStream.close();
                        } catch (Throwable th2) {
                            th.addSuppressed(th2);
                        }
                        throw th;
                    }
                } catch (Throwable th3) {
                    if (fileCreateTempFile.exists()) {
                        fileCreateTempFile.delete();
                    }
                    throw th3;
                }
            }
        }
    }

    public static void remapProtected(String str, String str2, String str3, String str4, int i, int i2) throws IOException {
        reportProgress(str4, "remap_opcodes", i, i2, 0.0d);
        Remapper.remap(str, str2, str3);
        reportProgress(str4, "analyze_bytecode", i, i2, 0.45d);
        File file = new File(str2);
        Configuration configuration = new Configuration();
        configuration.opmap = str3;
        BHeader bHeader = new BHeader(ByteBuffer.wrap(readBytes(file)), configuration);
        if (injectProtectedJump(bHeader.main) == 0) {
            throw new IllegalStateException("保护跳转标记未找到");
        }
        reportProgress(str4, "write_bytecode", i, i2, 0.75d);
        FileOutputStream fileOutputStream = new FileOutputStream(file);
        try {
            bHeader.write(fileOutputStream);
            fileOutputStream.close();
            reportProgress(str4, "write_bytecode", i, i2, 1.0d);
        } catch (Throwable th) {
            try {
                fileOutputStream.close();
                throw th;
            } catch (Throwable th2) {
                th.addSuppressed(th2);
                throw th;
            }
        }
    }
}
