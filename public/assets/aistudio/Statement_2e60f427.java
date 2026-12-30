package unluac.decompile.statement;

import java.util.List;
import unluac.decompile.Decompiler;
import unluac.decompile.Function;
import unluac.decompile.Output;
import unluac.decompile.Walker;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class Statement {
    public String comment;

    public static void printSequence(Decompiler decompiler, Output output, List<Statement> list) {
        int size = list.size();
        int i = 0;
        while (i < size) {
            int i2 = i + 1;
            boolean z = i2 == size;
            Statement statement = list.get(i);
            if (statement.beginsWithParen() && (i > 0 || decompiler.getVersion().allowpreceedingsemicolon.get().booleanValue())) {
                output.print(";");
            }
            if (z) {
                statement.printTail(decompiler, output);
            } else {
                statement.print(decompiler, output);
            }
            if (!statement.suppressNewline()) {
                output.println();
            }
            i = i2;
        }
    }

    public void addComment(String str) {
        this.comment = str;
    }

    public boolean beginsWithParen() {
        return false;
    }

    public abstract void print(Decompiler decompiler, Output output);

    public void printTail(Decompiler decompiler, Output output) {
        print(decompiler, output);
    }

    public boolean suppressNewline() {
        return false;
    }

    public boolean useConstant(Function function, int i) {
        return false;
    }

    public abstract void walk(Walker walker);
}
