package unluac.decompile;

import unluac.decompile.expression.UpvalueExpression;
import unluac.parse.LFunction;
import unluac.parse.LUpvalue;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Upvalues {
    private final LUpvalue[] upvalues;

    public Upvalues(LFunction lFunction, Declaration[] declarationArr, int i) {
        LUpvalue[] lUpvalueArr = lFunction.upvalues;
        this.upvalues = lUpvalueArr;
        for (LUpvalue lUpvalue : lUpvalueArr) {
            String str = lUpvalue.name;
            if (str == null || str.isEmpty()) {
                if (!lUpvalue.instack) {
                    LUpvalue[] lUpvalueArr2 = lFunction.parent.upvalues;
                    int i2 = lUpvalue.idx;
                    if (i2 >= 0 && i2 < lUpvalueArr2.length) {
                        lUpvalue.name = lUpvalueArr2[i2].name;
                    }
                } else if (declarationArr != null) {
                    for (Declaration declaration : declarationArr) {
                        if (declaration.register == lUpvalue.idx && i >= declaration.begin && i < declaration.end) {
                            lUpvalue.name = declaration.name;
                            break;
                        }
                    }
                }
            }
        }
    }

    public UpvalueExpression getExpression(int i) {
        return new UpvalueExpression(getName(i));
    }

    public String getName(int i) {
        String str;
        LUpvalue[] lUpvalueArr = this.upvalues;
        if (i < lUpvalueArr.length && (str = lUpvalueArr[i].name) != null && !str.isEmpty()) {
            return this.upvalues[i].name;
        }
        return "_UPVALUE" + i + "_";
    }
}
