package unluac.decompile;

import unluac.Version;
import unluac.parse.BHeader;
import unluac.parse.LFunction;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Code {
    private final int[] code;
    private final boolean[] extraByte;
    private final CodeExtract extractor;
    public final int length;
    private final OpcodeMap map;
    private final boolean[] upvalue;

    public Code(LFunction lFunction) {
        int i;
        int[] iArr = lFunction.code;
        this.code = iArr;
        int length = iArr.length;
        this.length = length;
        BHeader bHeader = lFunction.header;
        this.map = bHeader.opmap;
        this.extractor = bHeader.extractor;
        this.extraByte = new boolean[length];
        int i2 = 0;
        int i3 = 0;
        while (true) {
            i = this.length;
            boolean z = true;
            if (i3 >= i) {
                break;
            }
            int i4 = i3 + 1;
            EnumC0015Op enumC0015OpM11op = m11op(i4);
            boolean[] zArr = this.extraByte;
            if (enumC0015OpM11op == null || !enumC0015OpM11op.hasExtraByte(codepoint(i4), this.extractor)) {
                z = false;
            }
            zArr[i3] = z;
            i3 = i4;
        }
        this.upvalue = new boolean[i];
        if (lFunction.header.version.upvaluedeclarationtype.get() == Version.UpvalueDeclarationType.INLINE) {
            while (i2 < this.length) {
                int i5 = i2 + 1;
                if (m11op(i5) == EnumC0015Op.CLOSURE) {
                    int iM8Bx = m8Bx(i5);
                    LFunction[] lFunctionArr = lFunction.functions;
                    if (iM8Bx < lFunctionArr.length) {
                        int i6 = lFunctionArr[iM8Bx].numUpvalues;
                        for (int i7 = 1; i7 <= i6; i7++) {
                            int i8 = i2 + i7;
                            if (i8 < this.length) {
                                this.upvalue[i8] = true;
                            }
                        }
                    }
                }
                i2 = i5;
            }
        }
    }

    /* JADX INFO: renamed from: A */
    public int m5A(int i) {
        return this.extractor.f9A.extract(this.code[i - 1]);
    }

    /* JADX INFO: renamed from: Ax */
    public int m6Ax(int i) {
        return this.extractor.f10Ax.extract(this.code[i - 1]);
    }

    /* JADX INFO: renamed from: B */
    public int m7B(int i) {
        return this.extractor.f11B.extract(this.code[i - 1]);
    }

    /* JADX INFO: renamed from: Bx */
    public int m8Bx(int i) {
        return this.extractor.f12Bx.extract(this.code[i - 1]);
    }

    /* JADX INFO: renamed from: C */
    public int m9C(int i) {
        return this.extractor.f13C.extract(this.code[i - 1]);
    }

    public int codepoint(int i) {
        return this.code[i - 1];
    }

    public CodeExtract getExtractor() {
        return this.extractor;
    }

    public boolean isUpvalueDeclaration(int i) {
        return this.upvalue[i - 1];
    }

    /* JADX INFO: renamed from: k */
    public boolean m10k(int i) {
        return this.extractor.f14k.extract(this.code[i - 1]) != 0;
    }

    public int length() {
        return this.code.length;
    }

    /* JADX INFO: renamed from: op */
    public EnumC0015Op m11op(int i) {
        return (i < 2 || !this.extraByte[i + (-2)]) ? this.map.get(opcode(i)) : EnumC0015Op.EXTRABYTE;
    }

    public int opcode(int i) {
        return this.extractor.f15op.extract(this.code[i - 1]);
    }

    public int register(int i) {
        return m11op(i).target(codepoint(i), this.extractor);
    }

    /* JADX INFO: renamed from: sB */
    public int m12sB(int i) {
        return m7B(i) - (this.extractor.f11B.max() / 2);
    }

    public int sBx(int i) {
        return this.extractor.sBx.extract(this.code[i - 1]);
    }

    /* JADX INFO: renamed from: sC */
    public int m13sC(int i) {
        return m9C(i) - (this.extractor.f13C.max() / 2);
    }

    public int target(int i) {
        return m11op(i).jumpField(codepoint(i), this.extractor) + i + 1;
    }

    public String toString(int i) {
        return m11op(i).codePointToString(0, null, codepoint(i), this.extractor, null, false);
    }
}
