package unluac.decompile.target;

import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;
import unluac.decompile.expression.Expression;
import unluac.decompile.expression.TableReference;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class TableTarget extends Target {
    private final Expression index;
    private final Expression table;

    public TableTarget(Expression expression, Expression expression2) {
        this.table = expression;
        this.index = expression2;
    }

    @Override // unluac.decompile.target.Target
    public boolean beginsWithParen() {
        return this.table.isUngrouped() || this.table.beginsWithParen();
    }

    @Override // unluac.decompile.target.Target
    public boolean isFunctionName() {
        return this.index.isIdentifier() && this.table.isDotChain();
    }

    @Override // unluac.decompile.target.Target
    public void print(Decompiler decompiler, Output output, boolean z) {
        new TableReference(this.table, this.index).print(decompiler, output);
    }

    @Override // unluac.decompile.target.Target
    public void printMethod(Decompiler decompiler, Output output) {
        this.table.print(decompiler, output);
        output.print(":");
        output.print(this.index.asName());
    }

    @Override // unluac.decompile.target.Target
    public void walk(Walker walker) {
        this.table.walk(walker);
        this.index.walk(walker);
    }
}
