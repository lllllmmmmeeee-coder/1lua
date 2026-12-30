package unluac.parse;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LAbsLineInfo extends LObject {
    public final int line;

    /* JADX INFO: renamed from: pc */
    public final int f72pc;

    public LAbsLineInfo(int i, int i2) {
        this.f72pc = i;
        this.line = i2;
    }

    @Override // unluac.parse.LObject
    public boolean equals(Object obj) {
        if (obj instanceof LAbsLineInfo) {
            LAbsLineInfo lAbsLineInfo = (LAbsLineInfo) obj;
            if (this.f72pc == lAbsLineInfo.f72pc && this.line == lAbsLineInfo.line) {
                return true;
            }
        }
        return false;
    }
}
