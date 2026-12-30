package unluac.decompile.expression;

import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class TableReference extends Expression {
    private final Expression index;
    private final Expression table;

    public TableReference(Expression expression, Expression expression2) {
        super(13);
        this.table = expression;
        this.index = expression2;
    }

    @Override // unluac.decompile.expression.Expression
    public boolean beginsWithParen() {
        return this.table.isUngrouped() || this.table.beginsWithParen();
    }

    @Override // unluac.decompile.expression.Expression
    public int getConstantIndex() {
        return Math.max(this.table.getConstantIndex(), this.index.getConstantIndex());
    }

    @Override // unluac.decompile.expression.Expression
    public String getField() {
        return this.index.asName();
    }

    @Override // unluac.decompile.expression.Expression
    public Expression getTable() {
        return this.table;
    }

    @Override // unluac.decompile.expression.Expression
    public boolean isDotChain() {
        return this.index.isIdentifier() && this.table.isDotChain();
    }

    @Override // unluac.decompile.expression.Expression
    public boolean isMemberAccess() {
        return this.index.isIdentifier();
    }

    @Override // unluac.decompile.expression.Expression
    public void print(Decompiler decompiler, Output output) {
        boolean z = this.table.isEnvironmentTable(decompiler) && this.index.isIdentifier();
        if (!z) {
            if (this.table.isUngrouped()) {
                output.print("(");
                this.table.print(decompiler, output);
                output.print(")");
            } else {
                this.table.print(decompiler, output);
            }
        }
        if (this.index.isIdentifier()) {
            if (!z) {
                output.print(".");
            }
            output.print(this.index.asName());
        } else {
            output.print("[");
            this.index.printBraced(decompiler, output);
            output.print("]");
        }
    }

    @Override // unluac.decompile.expression.Expression
    public void walk(Walker walker) {
        walker.visitExpression(this);
        this.table.walk(walker);
        this.index.walk(walker);
    }
}
