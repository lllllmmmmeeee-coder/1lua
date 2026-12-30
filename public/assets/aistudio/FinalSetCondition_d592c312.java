package unluac.decompile.condition;

import unluac.decompile.Registers;
import unluac.decompile.expression.ConstantExpression;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class FinalSetCondition implements Condition {
    public int line;
    private int register;
    public Type type = Type.NONE;

    /* JADX INFO: renamed from: unluac.decompile.condition.FinalSetCondition$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00271 {
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$condition$FinalSetCondition$Type;

        static {
            int[] iArr = new int[Type.values().length];
            $SwitchMap$unluac$decompile$condition$FinalSetCondition$Type = iArr;
            try {
                iArr[Type.REGISTER.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$decompile$condition$FinalSetCondition$Type[Type.VALUE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$decompile$condition$FinalSetCondition$Type[Type.NONE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum Type {
        NONE,
        REGISTER,
        VALUE
    }

    public FinalSetCondition(int i, int i2) {
        this.line = i;
        this.register = i2;
        if (i2 < 0) {
            throw new IllegalStateException();
        }
    }

    @Override // unluac.decompile.condition.Condition
    public Expression asExpression(Registers registers) {
        Expression expression;
        int i = C00271.$SwitchMap$unluac$decompile$condition$FinalSetCondition$Type[this.type.ordinal()];
        if (i == 1) {
            expression = registers.getExpression(this.register, this.line + 1);
        } else if (i != 2) {
            expression = ConstantExpression.createDouble((((double) this.line) / 100.0d) + ((double) this.register));
        } else {
            expression = registers.getValue(this.register, this.line + 1);
        }
        if (expression != null) {
            return expression;
        }
        throw new IllegalStateException();
    }

    @Override // unluac.decompile.condition.Condition
    public Condition inverse() {
        return new NotCondition(this);
    }

    @Override // unluac.decompile.condition.Condition
    public boolean invertible() {
        return false;
    }

    @Override // unluac.decompile.condition.Condition
    public boolean isOrCondition() {
        return false;
    }

    @Override // unluac.decompile.condition.Condition
    public boolean isRegisterTest() {
        return false;
    }

    @Override // unluac.decompile.condition.Condition
    public boolean isSplitable() {
        return false;
    }

    @Override // unluac.decompile.condition.Condition
    public int register() {
        return this.register;
    }

    @Override // unluac.decompile.condition.Condition
    public Condition[] split() {
        throw new IllegalStateException();
    }

    @Override // unluac.decompile.condition.Condition
    public String toString() {
        return "(" + this.register + ")";
    }
}
