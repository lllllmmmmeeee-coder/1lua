package unluac.decompile.block;

import unluac.decompile.CloseType;
import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.statement.Return;
import unluac.decompile.statement.Statement;
import unluac.parse.LFunction;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class OuterBlock extends ContainerBlock {
    public OuterBlock(LFunction lFunction, int i) {
        super(lFunction, 0, i + 1, CloseType.NONE, -1, -2);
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
    public boolean isUnprotected() {
        return false;
    }

    @Override // unluac.decompile.statement.Statement
    public void print(Decompiler decompiler, Output output) {
        int size = this.statements.size() - 1;
        if (size < 0 || !(this.statements.get(size) instanceof Return)) {
            throw new IllegalStateException(this.statements.get(size).toString());
        }
        this.statements.remove(size);
        Statement.printSequence(decompiler, output, this.statements);
    }

    @Override // unluac.decompile.block.Block
    public int scopeEnd() {
        return this.function.header.version.outerblockscopeadjustment.get().intValue() + (this.end - 1);
    }
}
