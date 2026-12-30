package unluac.decompile.expression;

import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class UnaryExpression extends Expression {
    private final Expression expression;

    /* JADX INFO: renamed from: op */
    private final String f69op;

    public UnaryExpression(String str, Expression expression, int i) {
        super(i);
        this.f69op = str;
        this.expression = expression;
    }

    @Override // unluac.decompile.expression.Expression
    public int getConstantIndex() {
        return this.expression.getConstantIndex();
    }

    @Override // unluac.decompile.expression.Expression
    public boolean isUngrouped() {
        return true;
    }

    @Override // unluac.decompile.expression.Expression
    public void print(Decompiler decompiler, Output output) {
        output.print(this.f69op);
        if (this.precedence > this.expression.precedence) {
            output.print("(");
        }
        this.expression.print(decompiler, output);
        if (this.precedence > this.expression.precedence) {
            output.print(")");
        }
    }

    @Override // unluac.decompile.expression.Expression
    public void walk(Walker walker) {
        walker.visitExpression(this);
        this.expression.walk(walker);
    }
}
