package unluac.decompile;

import unluac.Version;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class CodeExtract {

    /* JADX INFO: renamed from: A */
    public final Field f9A;

    /* JADX INFO: renamed from: Ax */
    public final Field f10Ax;

    /* JADX INFO: renamed from: B */
    public final Field f11B;

    /* JADX INFO: renamed from: Bx */
    public final Field f12Bx;

    /* JADX INFO: renamed from: C */
    public final Field f13C;

    /* JADX INFO: renamed from: k */
    public final Field f14k;

    /* JADX INFO: renamed from: op */
    public final Field f15op;
    private final int rk_offset;
    public final Field sBx;

    /* JADX INFO: renamed from: sJ */
    public final Field f16sJ;

    /* JADX INFO: renamed from: x */
    public final Field f17x;

    /* JADX INFO: renamed from: unluac.decompile.CodeExtract$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00091 {
        static final /* synthetic */ int[] $SwitchMap$unluac$Version$InstructionFormat;

        static {
            int[] iArr = new int[Version.InstructionFormat.values().length];
            $SwitchMap$unluac$Version$InstructionFormat = iArr;
            try {
                iArr[Version.InstructionFormat.LUA50.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$Version$InstructionFormat[Version.InstructionFormat.LUA51.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$Version$InstructionFormat[Version.InstructionFormat.LUA54.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class Field {
        private final int mask;
        private final int offset;
        private final int shift;
        public final int size;

        public Field(int i, int i2) {
            this(i, i2, 0);
        }

        public boolean check(int i) {
            return ((i + this.offset) & (~this.mask)) == 0;
        }

        public int clear(int i) {
            return i & (~(this.mask << this.shift));
        }

        public int encode(int i) {
            return (i + this.offset) << this.shift;
        }

        public int extract(int i) {
            return ((i >>> this.shift) & this.mask) - this.offset;
        }

        public int max() {
            return this.mask - this.offset;
        }

        public Field(int i, int i2, int i3) {
            this.size = i;
            this.shift = i2;
            this.mask = CodeExtract.size_to_mask(i);
            this.offset = i3;
        }
    }

    public CodeExtract(Version version, int i, int i2, int i3, int i4) {
        int i5 = C00091.$SwitchMap$unluac$Version$InstructionFormat[version.instructionformat.get().ordinal()];
        if (i5 == 1) {
            this.f15op = new Field(i, 0);
            int i6 = i3 + i4;
            this.f9A = new Field(i2, i6 + i);
            this.f11B = new Field(i3, i3 + i);
            this.f13C = new Field(i4, i);
            this.f14k = null;
            this.f10Ax = null;
            this.f16sJ = null;
            this.f12Bx = new Field(i6, i);
            this.sBx = new Field(i6, i, size_to_mask(i6) / 2);
            this.f17x = new Field(32, 0);
        } else if (i5 == 2) {
            this.f15op = new Field(6, 0);
            this.f9A = new Field(8, 6);
            this.f11B = new Field(9, 23);
            this.f13C = new Field(9, 14);
            this.f14k = null;
            this.f10Ax = new Field(26, 6);
            this.f16sJ = null;
            this.f12Bx = new Field(18, 14);
            this.sBx = new Field(18, 14, 131071);
            this.f17x = new Field(32, 0);
        } else {
            if (i5 != 3) {
                throw new IllegalStateException();
            }
            this.f15op = new Field(7, 0);
            this.f9A = new Field(8, 7);
            this.f11B = new Field(8, 16);
            this.f13C = new Field(8, 24);
            this.f14k = new Field(1, 15);
            this.f10Ax = new Field(25, 7);
            this.f16sJ = new Field(25, 7, 16777215);
            this.f12Bx = new Field(17, 15);
            this.sBx = new Field(17, 15, 65535);
            this.f17x = new Field(32, 0);
        }
        Integer num = version.rkoffset.get();
        this.rk_offset = num == null ? -1 : num.intValue();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static int size_to_mask(int i) {
        return (int) ((1 << i) - 1);
    }

    public int encode_k(int i) {
        return i + this.rk_offset;
    }

    public int get_k(int i) {
        return i - this.rk_offset;
    }

    public boolean is_k(int i) {
        return i >= this.rk_offset;
    }
}
