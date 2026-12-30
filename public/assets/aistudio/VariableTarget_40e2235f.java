package unluac.decompile.target;

import unluac.decompile.Declaration;
import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class VariableTarget extends Target {
    public final Declaration decl;

    public VariableTarget(Declaration declaration) {
        this.decl = declaration;
    }

    public boolean equals(Object obj) {
        return (obj instanceof VariableTarget) && this.decl == ((VariableTarget) obj).decl;
    }

    @Override // unluac.decompile.target.Target
    public int getIndex() {
        return this.decl.register;
    }

    @Override // unluac.decompile.target.Target
    public boolean isDeclaration(Declaration declaration) {
        return this.decl == declaration;
    }

    @Override // unluac.decompile.target.Target
    public boolean isLocal() {
        return true;
    }

    @Override // unluac.decompile.target.Target
    public void print(Decompiler decompiler, Output output, boolean z) {
        output.print(this.decl.name);
        if (z && this.decl.tbc) {
            output.print(" <close>");
        }
    }

    @Override // unluac.decompile.target.Target
    public void printMethod(Decompiler decompiler, Output output) {
        throw new IllegalStateException();
    }

    @Override // unluac.decompile.target.Target
    public void walk(Walker walker) {
    }
}
