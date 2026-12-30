package unluac.parse;

import p000r.revo;
import unluac.decompile.PrintFlag;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class LDoubleNumber extends LNumber {
    public final LNumberType.NumberMode mode;
    public final double number;

    public LDoubleNumber(double d, LNumberType.NumberMode numberMode) {
        this.number = d;
        this.mode = numberMode;
    }

    @Override // unluac.parse.LNumber
    public long bits() {
        return Double.doubleToRawLongBits(this.number);
    }

    @Override // unluac.parse.LObject
    public boolean equals(Object obj) {
        if (obj instanceof LDoubleNumber) {
            return Double.doubleToRawLongBits(this.number) == Double.doubleToRawLongBits(((LDoubleNumber) obj).number);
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
            double d = this.number;
            if (d == Math.round(d)) {
                return Double.doubleToRawLongBits(this.number) == Double.doubleToRawLongBits(-0.0d) ? "-0" : Long.toString((long) this.number);
            }
        }
        if (Double.isInfinite(this.number)) {
            return this.number > 0.0d ? "1e9999" : "-1e9999";
        }
        if (!Double.isNaN(this.number)) {
            return Double.toString(this.number);
        }
        if (!PrintFlag.test(i, 1)) {
            return "(0/0)";
        }
        long jDoubleToRawLongBits = Double.doubleToRawLongBits(this.number);
        long jDoubleToRawLongBits2 = Double.doubleToRawLongBits(Double.NaN);
        if (jDoubleToRawLongBits == jDoubleToRawLongBits2) {
            return "NaN";
        }
        if (jDoubleToRawLongBits < 0) {
            jDoubleToRawLongBits ^= Long.MIN_VALUE;
            str = "-";
        } else {
            str = "+";
        }
        return revo.nyxo("NaN", str, Long.toHexString(jDoubleToRawLongBits ^ jDoubleToRawLongBits2));
    }

    @Override // unluac.parse.LNumber
    public double value() {
        return this.number;
    }
}
