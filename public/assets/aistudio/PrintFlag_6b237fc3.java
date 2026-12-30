package unluac.decompile;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class PrintFlag {
    public static final int DISASSEMBLER = 1;
    public static final int SHORT = 2;

    public static boolean test(int i, int i2) {
        return (i & i2) != 0;
    }
}
