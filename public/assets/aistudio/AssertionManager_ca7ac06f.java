package unluac.decompile;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class AssertionManager {
    private AssertionManager() {
    }

    public static boolean assertCritical(boolean z, String str) {
        if (z) {
            return z;
        }
        critical(str);
        return z;
    }

    public static void critical(String str) {
        throw new IllegalStateException(str);
    }
}
