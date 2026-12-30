package unluac.decompile.statement;

import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;
import unluac.decompile.expression.FunctionCall;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class FunctionCallStatement extends Statement {
    private FunctionCall call;

    public FunctionCallStatement(FunctionCall functionCall) {
        this.call = functionCall;
    }

    @Override // unluac.decompile.statement.Statement
    public boolean beginsWithParen() {
        return this.call.beginsWithParen();
    }

    @Override // unluac.decompile.statement.Statement
    public void print(Decompiler decompiler, Output output) {
        this.call.print(decompiler, output);
    }

    @Override // unluac.decompile.statement.Statement
    public void walk(Walker walker) {
        walker.visitStatement(this);
        this.call.walk(walker);
    }
}
