package unluac.assemble;

import java.math.BigInteger;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class AssemblerConstant {
    public boolean booleanValue;
    public BigInteger integerValue;
    public String name;
    public long nanValue;
    public double numberValue;
    public String stringValue;
    public Type type;

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum Type {
        NIL,
        BOOLEAN,
        NUMBER,
        INTEGER,
        FLOAT,
        STRING,
        LONGSTRING,
        NAN
    }
}
