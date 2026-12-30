package unluac.decompile.target;

import unluac.decompile.Declaration;
import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class Target {
    public boolean beginsWithParen() {
        return false;
    }

    public int getIndex() {
        throw new IllegalStateException();
    }

    public boolean isDeclaration(Declaration declaration) {
        return false;
    }

    public boolean isFunctionName() {
        return true;
    }

    public boolean isLocal() {
        return false;
    }

    public abstract void print(Decompiler decompiler, Output output, boolean z);

    public abstract void printMethod(Decompiler decompiler, Output output);

    public abstract void walk(Walker walker);
}
