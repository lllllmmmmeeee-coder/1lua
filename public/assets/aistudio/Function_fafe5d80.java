package unluac.decompile;

import unluac.Version;
import unluac.decompile.expression.ConstantExpression;
import unluac.decompile.expression.GlobalExpression;
import unluac.parse.LFunction;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Function {
    private Constant[] constants;
    private final CodeExtract extract;
    private Version version;

    public Function(LFunction lFunction) {
        this.version = lFunction.header.version;
        this.constants = new Constant[lFunction.constants.length];
        int i = 0;
        while (true) {
            Constant[] constantArr = this.constants;
            if (i >= constantArr.length) {
                this.extract = lFunction.header.extractor;
                return;
            } else {
                constantArr[i] = new Constant(lFunction.constants[i]);
                i++;
            }
        }
    }

    private int getSafeConstantIndex(int i) {
        Constant[] constantArr = this.constants;
        if (i < constantArr.length && i >= 0) {
            return i;
        }
        int i2 = i & 255;
        return (i2 < constantArr.length || constantArr.length <= 0) ? i2 : i2 % constantArr.length;
    }

    public int constantIndex(int i) {
        return this.extract.get_k(i);
    }

    public ConstantExpression getConstantExpression(int i) {
        if (this.constants.length == 0) {
            return ConstantExpression.createNil(-1);
        }
        int safeConstantIndex = getSafeConstantIndex(i);
        Constant constant = this.constants[safeConstantIndex];
        return new ConstantExpression(constant, constant.isIdentifier(this.version), safeConstantIndex);
    }

    public GlobalExpression getGlobalExpression(int i) {
        return new GlobalExpression(getGlobalName(i), i);
    }

    public ConstantExpression getGlobalName(int i) {
        if (this.constants.length == 0) {
            return ConstantExpression.createNil(-1);
        }
        int safeConstantIndex = getSafeConstantIndex(i);
        return new ConstantExpression(this.constants[safeConstantIndex], true, safeConstantIndex);
    }

    public Version getVersion() {
        return this.version;
    }

    public boolean isConstant(int i) {
        return this.extract.is_k(i);
    }
}
