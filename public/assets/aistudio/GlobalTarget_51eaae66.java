package unluac.decompile.target;

import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;
import unluac.decompile.expression.ConstantExpression;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class GlobalTarget extends Target {
    private final Expression name;

    public GlobalTarget(ConstantExpression constantExpression) {
        this.name = constantExpression;
    }

    @Override // unluac.decompile.target.Target
    public void print(Decompiler decompiler, Output output, boolean z) {
        output.print(this.name.asName());
    }

    @Override // unluac.decompile.target.Target
    public void printMethod(Decompiler decompiler, Output output) {
        throw new IllegalStateException();
    }

    @Override // unluac.decompile.target.Target
    public void walk(Walker walker) {
        this.name.walk(walker);
    }
}
