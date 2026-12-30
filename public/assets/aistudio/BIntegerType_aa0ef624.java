package unluac.parse;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class BIntegerType extends BObjectType<BInteger> {
    public static BIntegerType create50Type(boolean z, int i, boolean z2) {
        return new BIntegerType50(z, i, z2);
    }

    public static BIntegerType create54() {
        return new BIntegerType54();
    }

    public BInteger create(int i) {
        return new BInteger(i);
    }

    public int getSize() {
        throw new IllegalStateException();
    }
}
