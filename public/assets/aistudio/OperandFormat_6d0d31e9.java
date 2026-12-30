package unluac.decompile;

/* JADX WARN: Enum visitor error
jadx.core.utils.exceptions.JadxRuntimeException: Init of enum field 'A' uses external variables
	at jadx.core.dex.visitors.EnumVisitor.createEnumFieldByConstructor(EnumVisitor.java:485)
	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByField(EnumVisitor.java:399)
	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByWrappedInsn(EnumVisitor.java:364)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromFilledArray(EnumVisitor.java:349)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:284)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInvoke(EnumVisitor.java:315)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:288)
	at jadx.core.dex.visitors.EnumVisitor.convertToEnum(EnumVisitor.java:153)
	at jadx.core.dex.visitors.EnumVisitor.visit(EnumVisitor.java:102)
 */
/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final class OperandFormat {
    private static final /* synthetic */ OperandFormat[] $VALUES;

    /* JADX INFO: renamed from: A */
    public static final OperandFormat f25A;

    /* JADX INFO: renamed from: AR */
    public static final OperandFormat f26AR;

    /* JADX INFO: renamed from: AU */
    public static final OperandFormat f27AU;

    /* JADX INFO: renamed from: Ax */
    public static final OperandFormat f28Ax;

    /* JADX INFO: renamed from: B */
    public static final OperandFormat f29B;

    /* JADX INFO: renamed from: BI */
    public static final OperandFormat f30BI;

    /* JADX INFO: renamed from: BK */
    public static final OperandFormat f31BK;
    public static final OperandFormat BKS;

    /* JADX INFO: renamed from: BR */
    public static final OperandFormat f32BR;
    public static final OperandFormat BRK;

    /* JADX INFO: renamed from: BU */
    public static final OperandFormat f33BU;
    public static final OperandFormat BsI;

    /* JADX INFO: renamed from: Bx */
    public static final OperandFormat f34Bx;
    public static final OperandFormat BxF;
    public static final OperandFormat BxJ;
    public static final OperandFormat BxJ1;
    public static final OperandFormat BxJn;
    public static final OperandFormat BxK;

    /* JADX INFO: renamed from: C */
    public static final OperandFormat f35C;

    /* JADX INFO: renamed from: CI */
    public static final OperandFormat f36CI;

    /* JADX INFO: renamed from: CK */
    public static final OperandFormat f37CK;
    public static final OperandFormat CKI;
    public static final OperandFormat CKS;

    /* JADX INFO: renamed from: CR */
    public static final OperandFormat f38CR;
    public static final OperandFormat CRK;
    public static final OperandFormat CRK54;
    public static final OperandFormat CsI;

    /* JADX INFO: renamed from: k */
    public static final OperandFormat f39k;
    public static final OperandFormat sBxF;
    public static final OperandFormat sBxI;
    public static final OperandFormat sBxJ;

    /* JADX INFO: renamed from: sJ */
    public static final OperandFormat f40sJ;

    /* JADX INFO: renamed from: x */
    public static final OperandFormat f41x;
    public final Field field;
    public final Format format;
    public final int offset;

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum Field {
        A,
        B,
        C,
        k,
        Ax,
        sJ,
        Bx,
        sBx,
        x
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum Format {
        RAW,
        REGISTER,
        UPVALUE,
        REGISTER_K,
        REGISTER_K54,
        CONSTANT,
        CONSTANT_INTEGER,
        CONSTANT_STRING,
        FUNCTION,
        IMMEDIATE_INTEGER,
        IMMEDIATE_SIGNED_INTEGER,
        IMMEDIATE_FLOAT,
        JUMP,
        JUMP_NEGATIVE
    }

    private static /* synthetic */ OperandFormat[] $values() {
        return new OperandFormat[]{f25A, f26AR, f27AU, f29B, f32BR, BRK, f31BK, BKS, f30BI, BsI, f33BU, f35C, f38CR, CRK, CRK54, f37CK, CKI, CKS, f36CI, CsI, f39k, f28Ax, f40sJ, f34Bx, BxK, BxJ, BxJ1, BxJn, BxF, sBxJ, sBxI, sBxF, f41x};
    }

    static {
        Field field = Field.A;
        Format format = Format.RAW;
        f25A = new OperandFormat("A", 0, field, format);
        Format format2 = Format.REGISTER;
        f26AR = new OperandFormat("AR", 1, field, format2);
        Format format3 = Format.UPVALUE;
        f27AU = new OperandFormat("AU", 2, field, format3);
        Field field2 = Field.B;
        f29B = new OperandFormat("B", 3, field2, format);
        f32BR = new OperandFormat("BR", 4, field2, format2);
        Format format4 = Format.REGISTER_K;
        BRK = new OperandFormat("BRK", 5, field2, format4);
        Format format5 = Format.CONSTANT;
        f31BK = new OperandFormat("BK", 6, field2, format5);
        Format format6 = Format.CONSTANT_STRING;
        BKS = new OperandFormat("BKS", 7, field2, format6);
        Format format7 = Format.IMMEDIATE_INTEGER;
        f30BI = new OperandFormat("BI", 8, field2, format7);
        Format format8 = Format.IMMEDIATE_SIGNED_INTEGER;
        BsI = new OperandFormat("BsI", 9, field2, format8);
        f33BU = new OperandFormat("BU", 10, field2, format3);
        Field field3 = Field.C;
        f35C = new OperandFormat("C", 11, field3, format);
        f38CR = new OperandFormat("CR", 12, field3, format2);
        CRK = new OperandFormat("CRK", 13, field3, format4);
        CRK54 = new OperandFormat("CRK54", 14, field3, Format.REGISTER_K54);
        f37CK = new OperandFormat("CK", 15, field3, format5);
        CKI = new OperandFormat("CKI", 16, field3, Format.CONSTANT_INTEGER);
        CKS = new OperandFormat("CKS", 17, field3, format6);
        f36CI = new OperandFormat("CI", 18, field3, format7);
        CsI = new OperandFormat("CsI", 19, field3, format8);
        f39k = new OperandFormat("k", 20, Field.k, format);
        f28Ax = new OperandFormat("Ax", 21, Field.Ax, format);
        Field field4 = Field.sJ;
        Format format9 = Format.JUMP;
        f40sJ = new OperandFormat("sJ", 22, field4, format9);
        Field field5 = Field.Bx;
        f34Bx = new OperandFormat("Bx", 23, field5, format);
        BxK = new OperandFormat("BxK", 24, field5, format5);
        BxJ = new OperandFormat("BxJ", 25, field5, format9);
        BxJ1 = new OperandFormat("BxJ1", 26, field5, format9, 1);
        BxJn = new OperandFormat("BxJn", 27, field5, Format.JUMP_NEGATIVE);
        BxF = new OperandFormat("BxF", 28, field5, Format.FUNCTION);
        Field field6 = Field.sBx;
        sBxJ = new OperandFormat("sBxJ", 29, field6, format9);
        sBxI = new OperandFormat("sBxI", 30, field6, format7);
        sBxF = new OperandFormat("sBxF", 31, field6, Format.IMMEDIATE_FLOAT);
        f41x = new OperandFormat("x", 32, Field.x, format);
        $VALUES = $values();
    }

    private OperandFormat(String str, int i, Field field, Format format) {
        this(str, i, field, format, 0);
    }

    public static OperandFormat valueOf(String str) {
        return (OperandFormat) Enum.valueOf(OperandFormat.class, str);
    }

    public static OperandFormat[] values() {
        return (OperandFormat[]) $VALUES.clone();
    }

    private OperandFormat(String str, int i, Field field, Format format, int i2) {
        super(str, i);
        this.field = field;
        this.format = format;
        this.offset = i2;
    }
}
