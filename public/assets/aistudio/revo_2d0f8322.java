package p000r;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract /* synthetic */ class revo {
    /* JADX WARN: Code duplicated, block: B:51:0x00aa A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:57:0x009d A[SYNTHETIC] */
    public static /* synthetic */ long krif(String str) {
        long j;
        long j2;
        long j3;
        int length = str.length();
        if (length == 0) {
            throw new NumberFormatException("empty string");
        }
        int i = 16;
        long j4 = 16;
        long j5 = 0;
        int i2 = 0;
        long j6 = Long.MIN_VALUE;
        if (j4 >= 0) {
            long j7 = (Long.MAX_VALUE / j4) << 1;
            j = j7 + ((long) ((((-1) - (j7 * j4)) ^ Long.MIN_VALUE) >= (j4 ^ Long.MIN_VALUE) ? 1 : 0));
        } else if (Long.MAX_VALUE < (j4 ^ Long.MIN_VALUE)) {
            j = 0;
            j5 = 0;
        } else {
            j = 1;
            j5 = 0;
        }
        if (str.charAt(0) == '+' && length > 1) {
            i2 = 1;
        }
        long j8 = j5;
        while (i2 < length) {
            long j9 = j6;
            int iDigit = Character.digit(str.charAt(i2), i);
            if (iDigit == -1) {
                throw new NumberFormatException(str.toString());
            }
            if (j8 >= j5 && j8 <= j) {
                if (j8 == j) {
                    if (j4 < 0) {
                        if (Long.MAX_VALUE < (j4 ^ j9)) {
                            j3 = -1;
                        } else {
                            j2 = (-1) - j4;
                        }
                        if (iDigit <= ((int) j3)) {
                        }
                    } else {
                        long j10 = (-1) - (((Long.MAX_VALUE / j4) << 1) * j4);
                        j2 = j10 - ((j10 ^ j9) >= (j4 ^ j9) ? j4 : j5);
                    }
                    j3 = j2;
                    if (iDigit <= ((int) j3)) {
                    }
                } else {
                    j4 = j4;
                }
                j8 = (j8 * j4) + ((long) iDigit);
                i2++;
                j6 = j9;
                j4 = j4;
                i = 16;
            }
            throw new NumberFormatException("Too large for unsigned long: ".concat(str.toString()));
        }
        return j8;
    }

    public static String nyxo(String str, String str2, String str3) {
        return str + str2 + str3;
    }

    public static /* synthetic */ int pluq(int i) {
        if (i != 0) {
            return i - 1;
        }
        throw null;
    }

    public static final String qvax(int i) {
        if (i == 1 || i == 2) {
            return "PAK_ORIGINAL";
        }
        if (i == 3) {
            return "LUA_ORIGINAL";
        }
        return i == 4 ? "LUA_UNPACK" : "";
    }

    public static final String zemu(int i) {
        if (i == 1) {
            return "PAK_UNPACK";
        }
        if (i == 2) {
            return "RESULT_PAK";
        }
        if (i == 3) {
            return "LUA_UNPACK";
        }
        return i == 4 ? "EDITTED" : "";
    }
}
