package unluac.decompile.statement;

import java.util.List;
import unluac.decompile.Declaration;
import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Declare extends Statement {
    private final List<Declaration> decls;

    public Declare(List<Declaration> list) {
        this.decls = list;
    }

    @Override // unluac.decompile.statement.Statement
    public void print(Decompiler decompiler, Output output) {
        output.print("local ");
        output.print(this.decls.get(0).name);
        for (int i = 1; i < this.decls.size(); i++) {
            output.print(", ");
            output.print(this.decls.get(i).name);
        }
    }

    @Override // unluac.decompile.statement.Statement
    public void walk(Walker walker) {
        walker.visitStatement(this);
    }
}
