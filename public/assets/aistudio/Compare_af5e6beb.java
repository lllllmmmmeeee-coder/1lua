package unluac.test;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import unluac.Configuration;
import unluac.parse.BHeader;
import unluac.parse.LAbsLineInfo;
import unluac.parse.LFunction;
import unluac.parse.LLocal;
import unluac.parse.LObject;
import unluac.parse.LUpvalue;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Compare {
    private final Mode mode;

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum Mode {
        NORMAL,
        FULL
    }

    public Compare(Mode mode) {
        this.mode = mode;
    }

    public boolean bytecode_equal(String str, String str2) {
        return function_equal(file_to_function(str), file_to_function(str2));
    }

    public LFunction file_to_function(String str) throws Throwable {
        RandomAccessFile randomAccessFile;
        RandomAccessFile randomAccessFile2 = null;
        try {
            randomAccessFile = new RandomAccessFile(str, "r");
            try {
                ByteBuffer byteBufferAllocate = ByteBuffer.allocate((int) randomAccessFile.length());
                byteBufferAllocate.order(ByteOrder.LITTLE_ENDIAN);
                FileChannel channel = randomAccessFile.getChannel();
                for (int length = (int) randomAccessFile.length(); length > 0; length -= channel.read(byteBufferAllocate)) {
                }
                LFunction lFunction = new BHeader(byteBufferAllocate, new Configuration()).main;
                try {
                    randomAccessFile.close();
                } catch (IOException unused) {
                }
                return lFunction;
            } catch (IOException unused2) {
                if (randomAccessFile != null) {
                    try {
                        randomAccessFile.close();
                    } catch (IOException unused3) {
                    }
                }
                return null;
            } catch (Throwable th) {
                th = th;
                randomAccessFile2 = randomAccessFile;
                if (randomAccessFile2 != null) {
                    try {
                        randomAccessFile2.close();
                    } catch (IOException unused4) {
                    }
                }
                throw th;
            }
        } catch (IOException unused5) {
            randomAccessFile = null;
        } catch (Throwable th2) {
            th = th2;
        }
    }

    public boolean function_equal(LFunction lFunction, LFunction lFunction2) {
        if (lFunction.maximumStackSize != lFunction2.maximumStackSize || lFunction.numParams != lFunction2.numParams || lFunction.numUpvalues != lFunction2.numUpvalues || lFunction.vararg != lFunction2.vararg || lFunction.code.length != lFunction2.code.length) {
            return false;
        }
        int i = 0;
        while (true) {
            int[] iArr = lFunction.code;
            if (i < iArr.length) {
                if (iArr[i] != lFunction2.code[i]) {
                    return false;
                }
                i++;
            } else {
                if (lFunction.constants.length != lFunction2.constants.length) {
                    return false;
                }
                int i2 = 0;
                while (true) {
                    LObject[] lObjectArr = lFunction.constants;
                    if (i2 < lObjectArr.length) {
                        if (!object_equal(lObjectArr[i2], lFunction2.constants[i2])) {
                            return false;
                        }
                        i2++;
                    } else {
                        if (lFunction.locals.length != lFunction2.locals.length) {
                            return false;
                        }
                        int i3 = 0;
                        while (true) {
                            LLocal[] lLocalArr = lFunction.locals;
                            if (i3 < lLocalArr.length) {
                                if (!local_equal(lLocalArr[i3], lFunction2.locals[i3])) {
                                    return false;
                                }
                                i3++;
                            } else {
                                if (lFunction.upvalues.length != lFunction2.upvalues.length) {
                                    return false;
                                }
                                int i4 = 0;
                                while (true) {
                                    LUpvalue[] lUpvalueArr = lFunction.upvalues;
                                    if (i4 < lUpvalueArr.length) {
                                        if (!lUpvalueArr[i4].equals(lFunction2.upvalues[i4])) {
                                            return false;
                                        }
                                        i4++;
                                    } else {
                                        if (lFunction.functions.length != lFunction2.functions.length) {
                                            return false;
                                        }
                                        int i5 = 0;
                                        while (true) {
                                            LFunction[] lFunctionArr = lFunction.functions;
                                            if (i5 >= lFunctionArr.length) {
                                                if (this.mode == Mode.FULL) {
                                                    if (!lFunction.name.equals(lFunction2.name) || lFunction.linedefined != lFunction2.linedefined || lFunction.lastlinedefined != lFunction2.lastlinedefined || lFunction.lines.length != lFunction2.lines.length) {
                                                        return false;
                                                    }
                                                    int i6 = 0;
                                                    while (true) {
                                                        int[] iArr2 = lFunction.lines;
                                                        if (i6 >= iArr2.length) {
                                                            LAbsLineInfo[] lAbsLineInfoArr = lFunction.abslineinfo;
                                                            boolean z = lAbsLineInfoArr == null;
                                                            LAbsLineInfo[] lAbsLineInfoArr2 = lFunction2.abslineinfo;
                                                            if (z == (lAbsLineInfoArr2 == null)) {
                                                                if (lAbsLineInfoArr == null) {
                                                                    break;
                                                                }
                                                                if (lAbsLineInfoArr.length == lAbsLineInfoArr2.length) {
                                                                    int i7 = 0;
                                                                    while (true) {
                                                                        LAbsLineInfo[] lAbsLineInfoArr3 = lFunction.abslineinfo;
                                                                        if (i7 >= lAbsLineInfoArr3.length) {
                                                                            break;
                                                                        }
                                                                        if (!lAbsLineInfoArr3[i7].equals(lFunction2.abslineinfo[i7])) {
                                                                            return false;
                                                                        }
                                                                        i7++;
                                                                    }
                                                                } else {
                                                                    return false;
                                                                }
                                                            } else {
                                                                return false;
                                                            }
                                                        } else {
                                                            if (iArr2[i6] != lFunction2.lines[i6]) {
                                                                return false;
                                                            }
                                                            i6++;
                                                        }
                                                    }
                                                }
                                                return true;
                                            }
                                            if (!function_equal(lFunctionArr[i5], lFunction2.functions[i5])) {
                                                return false;
                                            }
                                            i5++;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public boolean local_equal(LLocal lLocal, LLocal lLocal2) {
        return lLocal.start == lLocal2.start && lLocal.end == lLocal2.end && lLocal.name.equals(lLocal2.name);
    }

    public boolean object_equal(LObject lObject, LObject lObject2) {
        return lObject.equals(lObject2);
    }
}
