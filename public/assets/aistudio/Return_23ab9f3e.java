package unluac.decompile.statement;

import java.util.ArrayList;
import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Return extends Statement {
    private Expression[] values;

    public Return() {
        this.values = new Expression[0];
    }

    @Override // unluac.decompile.statement.Statement
    public void print(Decompiler decompiler, Output output) {
        output.print("do ");
        printTail(decompiler, output);
        output.print(" end");
    }

    @Override // unluac.decompile.statement.Statement
    public void printTail(Decompiler decompiler, Output output) {
        output.print("return");
        if (this.values.length > 0) {
            output.print(" ");
            ArrayList arrayList = new ArrayList(this.values.length);
            for (Expression expression : this.values) {
                arrayList.add(expression);
            }
            Expression.printSequence(decompiler, output, arrayList, false, true);
        }
    }

    @Override // unluac.decompile.statement.Statement
    public void walk(Walker walker) {
        walker.visitStatement(this);
        for (Expression expression : this.values) {
            expression.walk(walker);
        }
    }

    public Return(Expression expression) {
        this.values = new Expression[]{expression};
    }

    public Return(Expression[] expressionArr) {
        this.values = expressionArr;
    }
}
