package unluac.decompile.expression;

import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Vararg extends Expression {
    private final boolean multiple;

    public Vararg(int i, boolean z) {
        super(13);
        this.multiple = z;
    }

    @Override // unluac.decompile.expression.Expression
    public int getConstantIndex() {
        return -1;
    }

    @Override // unluac.decompile.expression.Expression
    public boolean isMultiple() {
        return this.multiple;
    }

    @Override // unluac.decompile.expression.Expression
    public void print(Decompiler decompiler, Output output) {
        output.print(this.multiple ? "..." : "(...)");
    }

    @Override // unluac.decompile.expression.Expression
    public void printMultiple(Decompiler decompiler, Output output) {
        output.print(this.multiple ? "..." : "(...)");
    }

    @Override // unluac.decompile.expression.Expression
    public void walk(Walker walker) {
        walker.visitExpression(this);
    }
}
