package unluac.decompile.condition;

import unluac.decompile.Registers;
import unluac.decompile.expression.BinaryExpression;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class AndCondition implements Condition {
    private Condition left;
    private Condition right;

    public AndCondition(Condition condition, Condition condition2) {
        this.left = condition;
        this.right = condition2;
    }

    @Override // unluac.decompile.condition.Condition
    public Expression asExpression(Registers registers) {
        return new BinaryExpression("and", this.left.asExpression(registers), this.right.asExpression(registers), 2, 0);
    }

    @Override // unluac.decompile.condition.Condition
    public Condition inverse() {
        return invertible() ? new OrCondition(this.left.inverse(), this.right.inverse()) : new NotCondition(this);
    }

    @Override // unluac.decompile.condition.Condition
    public boolean invertible() {
        return this.right.invertible();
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
        return true;
    }

    @Override // unluac.decompile.condition.Condition
    public int register() {
        return this.right.register();
    }

    @Override // unluac.decompile.condition.Condition
    public Condition[] split() {
        return new Condition[]{this.left, this.right};
    }

    @Override // unluac.decompile.condition.Condition
    public String toString() {
        return String.valueOf(this.left) + " and " + String.valueOf(this.right);
    }
}
