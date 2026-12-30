package unluac.decompile;

import unluac.parse.LLocal;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Declaration {
    public final int begin;
    public final int end;
    public boolean forLoop = false;
    public boolean forLoopExplicit = false;
    public final String name;
    public int register;
    public boolean tbc;

    public Declaration(LLocal lLocal, Code code) {
        EnumC0015Op enumC0015OpM11op;
        int i = lLocal.start;
        int i2 = (i < 1 || !((enumC0015OpM11op = code.m11op(i)) == EnumC0015Op.MMBIN || enumC0015OpM11op == EnumC0015Op.MMBINI || enumC0015OpM11op == EnumC0015Op.MMBINK || enumC0015OpM11op == EnumC0015Op.EXTRAARG)) ? 0 : -1;
        String string = lLocal.toString();
        if (string != null && string.startsWith("(")) {
            string = string.replace("(", "_").replace(")", "_").replace(" ", "_");
        }
        this.name = string;
        this.begin = lLocal.start + i2;
        this.end = lLocal.end;
        this.tbc = false;
    }

    public boolean isSplitBy(int i, int i2, int i3) {
        int i4 = i3 - 1;
        if (i2 == i3) {
            i2--;
        }
        int i5 = this.begin;
        if (i5 >= i && i5 < i2) {
            return true;
        }
        int i6 = this.end;
        if (i6 >= i && i6 < i2) {
            return true;
        }
        if (i5 >= i2 || i6 < i2 || i6 >= i4) {
            return i5 >= i2 && i5 <= i4 && i6 > i4;
        }
        return true;
    }

    public Declaration(String str, int i, int i2) {
        if (str != null && str.startsWith("(")) {
            str = str.replace("(", "_").replace(")", "_").replace(" ", "_");
        }
        this.name = str;
        this.begin = i;
        this.end = i2;
    }
}
