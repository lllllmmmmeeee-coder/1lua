package unluac.decompile.condition;

import p000r.revo;
import unluac.decompile.Registers;
import unluac.decompile.expression.Expression;
import unluac.decompile.expression.UnaryExpression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class NotCondition implements Condition {
    private Condition cond;

    public NotCondition(Condition condition) {
        this.cond = condition;
    }

    @Override // unluac.decompile.condition.Condition
    public Expression asExpression(Registers registers) {
        return new UnaryExpression("not ", this.cond.asExpression(registers), 11);
    }

    @Override // unluac.decompile.condition.Condition
    public Condition inverse() {
        return this.cond;
    }

    @Override // unluac.decompile.condition.Condition
    public boolean invertible() {
        return true;
    }

    @Override // unluac.decompile.condition.Condition
    public boolean isOrCondition() {
        return false;
    }

    @Override // unluac.decompile.condition.Condition
    public boolean isRegisterTest() {
        return this.cond.isRegisterTest();
    }

    @Override // unluac.decompile.condition.Condition
    public boolean isSplitable() {
        return false;
    }

    @Override // unluac.decompile.condition.Condition
    public int register() {
        return this.cond.register();
    }

    @Override // unluac.decompile.condition.Condition
    public Condition[] split() {
        throw new IllegalStateException();
    }

    @Override // unluac.decompile.condition.Condition
    public String toString() {
        return revo.nyxo("not (", String.valueOf(this.cond), ")");
    }
}
