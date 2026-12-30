package unluac.parse;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class LNumber extends LObject {
    public static LNumber makeDouble(double d) {
        return new LDoubleNumber(d, LNumberType.NumberMode.MODE_FLOAT);
    }

    public static LNumber makeInteger(int i) {
        return new LIntNumber(i);
    }

    public abstract long bits();

    public abstract boolean integralType();

    @Override // unluac.parse.LObject
    public abstract String toPrintString(int i);

    public abstract double value();
}
