package unluac.parse;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LLocal extends BObject {
    public final int end;
    public boolean forLoop = false;
    public final LString name;
    public final int start;

    public LLocal(LString lString, BInteger bInteger, BInteger bInteger2) {
        this.name = lString;
        this.start = bInteger.asInt();
        this.end = bInteger2.asInt();
    }

    public String toString() {
        return this.name.deref();
    }
}
