package unluac.decompile.block;

import java.util.Arrays;
import java.util.List;
import unluac.decompile.CloseType;
import unluac.decompile.Decompiler;
import unluac.decompile.Registers;
import unluac.decompile.operation.Operation;
import unluac.decompile.statement.Statement;
import unluac.parse.LFunction;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class Block extends Statement implements Comparable<Block> {
    public int begin;
    public int end;
    protected final LFunction function;
    private final int priority;
    public boolean loopRedirectAdjustment = false;
    protected boolean scopeUsed = false;
    public int closeRegister = -1;

    public Block(LFunction lFunction, int i, int i2, int i3) {
        this.function = lFunction;
        this.begin = i;
        this.end = i2;
        this.priority = i3;
    }

    public abstract void addStatement(Statement statement);

    public boolean allowsPreDeclare() {
        return false;
    }

    public abstract boolean breakable();

    public boolean contains(Block block) {
        return contains(block.begin, block.end);
    }

    public int getCloseLine() {
        throw new IllegalStateException();
    }

    public abstract int getLoopback();

    public int getUnprotectedLine() {
        throw new IllegalStateException(toString());
    }

    public int getUnprotectedTarget() {
        throw new IllegalStateException(toString());
    }

    public boolean hasCloseLine() {
        return false;
    }

    public abstract boolean hasHeader();

    public abstract boolean isContainer();

    public abstract boolean isEmpty();

    public boolean isSplitable() {
        return false;
    }

    public abstract boolean isUnprotected();

    public Operation process(Decompiler decompiler) {
        return new Operation(this.end - 1) { // from class: unluac.decompile.block.Block.1
            @Override // unluac.decompile.operation.Operation
            public List<Statement> process(Registers registers, Block block) {
                return Arrays.asList(this);
            }
        };
    }

    public int scopeEnd() {
        return this.end - 1;
    }

    public Block[] split(int i, CloseType closeType) {
        throw new IllegalStateException();
    }

    public void useClose() {
        throw new IllegalStateException();
    }

    public void useScope() {
        this.scopeUsed = true;
    }

    @Override // java.lang.Comparable
    public int compareTo(Block block) {
        int i;
        int i2;
        int i3 = this.begin;
        int i4 = block.begin;
        if (i3 < i4) {
            return -1;
        }
        if (i3 != i4 || (i = this.end) < (i2 = block.end)) {
            return 1;
        }
        if (i == i2) {
            return this.priority - block.priority;
        }
        return -1;
    }

    public boolean contains(int i) {
        return this.begin <= i && i < this.end;
    }

    public boolean contains(int i, int i2) {
        return this.begin <= i && this.end >= i2;
    }

    public void resolve(Registers registers) {
    }
}
