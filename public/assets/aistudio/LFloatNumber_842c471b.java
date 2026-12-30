package unluac.parse;

import p000r.revo;
import unluac.decompile.PrintFlag;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class LFloatNumber extends LNumber {
    public static final int NAN_SHIFT_OFFSET = 29;
    public final LNumberType.NumberMode mode;
    public final float number;

    public LFloatNumber(float f, LNumberType.NumberMode numberMode) {
        this.number = f;
        this.mode = numberMode;
    }

    @Override // unluac.parse.LNumber
    public long bits() {
        return Float.floatToRawIntBits(this.number);
    }

    @Override // unluac.parse.LObject
    public boolean equals(Object obj) {
        if (obj instanceof LFloatNumber) {
            return Float.floatToRawIntBits(this.number) == Float.floatToRawIntBits(((LFloatNumber) obj).number);
        }
        return (obj instanceof LNumber) && value() == ((LNumber) obj).value();
    }

    @Override // unluac.parse.LNumber
    public boolean integralType() {
        return false;
    }

    @Override // unluac.parse.LNumber, unluac.parse.LObject
    public String toPrintString(int i) {
        String str;
        if (this.mode == LNumberType.NumberMode.MODE_NUMBER) {
            float f = this.number;
            if (f == Math.round(f)) {
                return Float.floatToRawIntBits(this.number) == Float.floatToRawIntBits(-0.0f) ? "-0" : Integer.toString((int) this.number);
            }
        }
        if (Float.isInfinite(this.number)) {
            return ((double) this.number) > 0.0d ? "1e9999" : "-1e9999";
        }
        if (!Float.isNaN(this.number)) {
            return Float.toString(this.number);
        }
        if (!PrintFlag.test(i, 1)) {
            return "(0/0)";
        }
        int iFloatToRawIntBits = Float.floatToRawIntBits(this.number);
        int iFloatToRawIntBits2 = Float.floatToRawIntBits(Float.NaN);
        if (iFloatToRawIntBits == iFloatToRawIntBits2) {
            return "NaN";
        }
        if (iFloatToRawIntBits < 0) {
            iFloatToRawIntBits ^= Integer.MIN_VALUE;
            str = "-";
        } else {
            str = "+";
        }
        return revo.nyxo("NaN", str, Long.toHexString(((long) (iFloatToRawIntBits ^ iFloatToRawIntBits2)) << 29));
    }

    @Override // unluac.parse.LNumber
    public double value() {
        return this.number;
    }
}
