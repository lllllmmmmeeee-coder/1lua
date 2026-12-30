package unluac.test;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LuaSpec {
    private boolean isDefault;
    private int minorVersion;
    private NumberFormat numberFormat;
    private boolean strip;
    private int version;

    /* JADX INFO: renamed from: unluac.test.LuaSpec$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00401 {
        static final /* synthetic */ int[] $SwitchMap$unluac$test$LuaSpec$NumberFormat;

        static {
            int[] iArr = new int[NumberFormat.values().length];
            $SwitchMap$unluac$test$LuaSpec$NumberFormat = iArr;
            try {
                iArr[NumberFormat.DEFAULT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$test$LuaSpec$NumberFormat[NumberFormat.FLOAT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$test$LuaSpec$NumberFormat[NumberFormat.INT32.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$test$LuaSpec$NumberFormat[NumberFormat.INT64.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum NumberFormat {
        DEFAULT,
        FLOAT,
        INT32,
        INT64
    }

    public LuaSpec() {
        this.isDefault = true;
        this.version = 0;
        this.numberFormat = NumberFormat.DEFAULT;
        this.strip = false;
    }

    private String getMinorVersionString() {
        int i = this.minorVersion;
        return i >= 0 ? Integer.toString(i) : "";
    }

    private String getNumberFormatString() {
        int i = C00401.$SwitchMap$unluac$test$LuaSpec$NumberFormat[this.numberFormat.ordinal()];
        if (i == 1) {
            return "";
        }
        if (i == 2) {
            return "_float";
        }
        if (i == 3) {
            return "_int32";
        }
        if (i == 4) {
            return "_int64";
        }
        throw new IllegalStateException();
    }

    private String getVersionString() {
        return this.isDefault ? "" : Integer.toHexString(this.version);
    }

    public boolean compatible(TestFile testFile) {
        int i = testFile.version;
        if (i == 80) {
            return compatible(testFile.name);
        }
        return this.version >= i;
    }

    public String[] getArgs() {
        return this.strip ? new String[]{"-s"} : new String[0];
    }

    public String getLuaCName() {
        return "luac" + getVersionString() + getMinorVersionString() + getNumberFormatString();
    }

    /* JADX INFO: renamed from: id */
    public String m14id() {
        return ("lua" + Integer.toHexString(this.version)) + getMinorVersionString();
    }

    public void setNumberFormat(NumberFormat numberFormat) {
        this.numberFormat = numberFormat;
    }

    public void setStrip(boolean z) {
        this.strip = z;
    }

    public boolean compatible(String str) {
        int i;
        int iIndexOf = str.indexOf(95);
        if (iIndexOf != -1) {
            try {
                i = Integer.parseInt(str.substring(0, iIndexOf), 16);
            } catch (NumberFormatException unused) {
                i = 0;
            }
        } else {
            i = 0;
        }
        return i == 0 || this.version >= i;
    }

    public LuaSpec(int i) {
        this(i, -1);
    }

    public LuaSpec(int i, int i2) {
        this.isDefault = false;
        this.version = i;
        this.minorVersion = i2;
        this.numberFormat = NumberFormat.DEFAULT;
        this.strip = false;
    }
}
