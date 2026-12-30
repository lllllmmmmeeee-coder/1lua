package unluac.decompile.condition;

import unluac.decompile.Registers;
import unluac.decompile.expression.ConstantExpression;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class FixedCondition implements Condition {
    public static FixedCondition TRUE = new FixedCondition(ConstantExpression.createBoolean(true));
    private Expression expression;

    private FixedCondition(Expression expression) {
        this.expression = expression;
    }

    @Override // unluac.decompile.condition.Condition
    public Expression asExpression(Registers registers) {
        return this.expression;
    }

    @Override // unluac.decompile.condition.Condition
    public Condition inverse() {
        throw new IllegalStateException();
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
        return -1;
    }

    @Override // unluac.decompile.condition.Condition
    public Condition[] split() {
        throw new IllegalStateException();
    }
}
