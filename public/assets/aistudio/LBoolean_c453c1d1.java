package unluac.parse;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LBoolean extends LObject {
    private final boolean value;
    public static final LBoolean LTRUE = new LBoolean(true);
    public static final LBoolean LFALSE = new LBoolean(false);

    private LBoolean(boolean z) {
        this.value = z;
    }

    @Override // unluac.parse.LObject
    public boolean equals(Object obj) {
        return this == obj;
    }

    @Override // unluac.parse.LObject
    public String toPrintString(int i) {
        return Boolean.toString(this.value);
    }

    public boolean value() {
        return this.value;
    }
}
