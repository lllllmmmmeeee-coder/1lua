package unluac.parse;

import unluac.decompile.PrintFlag;
import unluac.util.StringUtils;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LString extends LObject {
    public static final LString NULL = new LString("");
    public boolean islong;
    public final char terminator;
    public final String value;

    public LString(String str) {
        this(str, (char) 0, false);
    }

    @Override // unluac.parse.LObject
    public String deref() {
        return this.value;
    }

    @Override // unluac.parse.LObject
    public boolean equals(Object obj) {
        LString lString = NULL;
        if (this == lString || obj == lString) {
            return this == obj;
        }
        if (obj instanceof LString) {
            LString lString2 = (LString) obj;
            if (lString2.value.equals(this.value) && lString2.islong == this.islong) {
                return true;
            }
        }
        return false;
    }

    @Override // unluac.parse.LObject
    public String toPrintString(int i) {
        if (this == NULL) {
            return "null";
        }
        String str = this.islong ? "L" : "";
        if (!PrintFlag.test(i, 2)) {
            return str + StringUtils.toPrintString(this.value);
        }
        String str2 = this.value.length() > 20 ? " (truncated)" : "";
        return str + StringUtils.toPrintString(this.value, 20) + str2;
    }

    public LString(String str, char c) {
        this(str, c, false);
    }

    public LString(String str, char c, boolean z) {
        this.value = str;
        this.terminator = c;
        this.islong = z;
    }
}
