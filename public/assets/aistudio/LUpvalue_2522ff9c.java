package unluac.parse;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LUpvalue extends BObject {
    public LString bname;
    public int idx;
    public boolean instack;
    public int kind;
    public String name;

    public boolean equals(Object obj) {
        if (obj instanceof LUpvalue) {
            LUpvalue lUpvalue = (LUpvalue) obj;
            if (this.instack == lUpvalue.instack && this.idx == lUpvalue.idx && this.kind == lUpvalue.kind) {
                String str = this.name;
                String str2 = lUpvalue.name;
                if (str == str2) {
                    return true;
                }
                if (str != null && str.equals(str2)) {
                    return true;
                }
            }
        }
        return false;
    }
}
