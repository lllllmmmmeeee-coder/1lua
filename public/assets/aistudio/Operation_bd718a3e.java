package unluac.decompile.operation;

import java.util.List;
import unluac.decompile.Registers;
import unluac.decompile.block.Block;
import unluac.decompile.statement.Statement;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class Operation {
    public final int line;

    public Operation(int i) {
        this.line = i;
    }

    public abstract List<Statement> process(Registers registers, Block block);
}
