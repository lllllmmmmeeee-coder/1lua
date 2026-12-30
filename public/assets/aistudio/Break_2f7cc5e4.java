package unluac.decompile.block;

import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;
import unluac.decompile.statement.Statement;
import unluac.parse.LFunction;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Break extends Block {
    public String comment;
    public final int target;

    public Break(LFunction lFunction, int i, int i2) {
        super(lFunction, i, i, 2);
        this.target = i2;
    }

    @Override // unluac.decompile.block.Block
    public void addStatement(Statement statement) {
        throw new IllegalStateException();
    }

    @Override // unluac.decompile.block.Block
    public boolean breakable() {
        return false;
    }

    @Override // unluac.decompile.block.Block
    public int getLoopback() {
        throw new IllegalStateException();
    }

    @Override // unluac.decompile.block.Block
    public boolean hasHeader() {
        return false;
    }

    @Override // unluac.decompile.block.Block
    public boolean isContainer() {
        return false;
    }

    @Override // unluac.decompile.block.Block
    public boolean isEmpty() {
        return true;
    }

    @Override // unluac.decompile.block.Block
    public boolean isUnprotected() {
        return false;
    }

    @Override // unluac.decompile.statement.Statement
    public void print(Decompiler decompiler, Output output) {
        output.print("do break end");
        String str = this.comment;
        if (str != null) {
            output.print(" -- " + str);
        }
    }

    @Override // unluac.decompile.statement.Statement
    public void printTail(Decompiler decompiler, Output output) {
        output.print("break");
        String str = this.comment;
        if (str != null) {
            output.print(" -- " + str);
        }
    }

    @Override // unluac.decompile.statement.Statement
    public void walk(Walker walker) {
        walker.visitStatement(this);
    }
}
