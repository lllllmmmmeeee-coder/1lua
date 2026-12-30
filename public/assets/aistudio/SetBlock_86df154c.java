package unluac.decompile.block;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import unluac.decompile.ControlFlowHandler;
import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Registers;
import unluac.decompile.Walker;
import unluac.decompile.condition.Condition;
import unluac.decompile.expression.Expression;
import unluac.decompile.operation.Operation;
import unluac.decompile.statement.Assignment;
import unluac.decompile.statement.Statement;
import unluac.parse.LFunction;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class SetBlock extends Block {
    private Assignment assign;
    public final Condition cond;
    private boolean finalize;

    /* JADX INFO: renamed from: r */
    private Registers f53r;
    public final int target;

    public SetBlock(LFunction lFunction, Condition condition, int i, int i2, int i3, int i4, Registers registers) {
        super(lFunction, i3, i4, 2);
        this.finalize = false;
        if (i3 == i4) {
            throw new IllegalStateException();
        }
        this.target = i;
        this.cond = condition;
        this.f53r = registers;
        if (i == -1) {
            throw new IllegalStateException();
        }
    }

    @Override // unluac.decompile.block.Block
    public void addStatement(Statement statement) {
        if (this.finalize || !(statement instanceof Assignment)) {
            return;
        }
        this.assign = (Assignment) statement;
    }

    @Override // unluac.decompile.block.Block
    public boolean breakable() {
        return false;
    }

    @Override // unluac.decompile.block.Block
    public int getLoopback() {
        throw new IllegalStateException();
    }

    public Expression getValue() {
        return this.cond.asExpression(this.f53r);
    }

    @Override // unluac.decompile.block.Block
    public boolean hasHeader() {
        return true;
    }

    @Override // unluac.decompile.block.Block
    public boolean isContainer() {
        return true;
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
        Assignment assignment = this.assign;
        if (assignment == null || assignment.getFirstTarget() == null) {
            throw new IllegalStateException();
        }
        new Assignment(this.assign.getFirstTarget(), getValue(), this.assign.getFirstLine()).print(decompiler, output);
    }

    @Override // unluac.decompile.block.Block
    public Operation process(Decompiler decompiler) {
        if (ControlFlowHandler.verbose) {
            System.out.print("set expression: ");
            this.cond.asExpression(this.f53r).print(decompiler, new Output());
            System.out.println();
        }
        Assignment assignment = this.assign;
        if (assignment == null) {
            return new Operation(this.end - 1) { // from class: unluac.decompile.block.SetBlock.2
                @Override // unluac.decompile.operation.Operation
                public List<Statement> process(Registers registers, Block block) {
                    SetBlock setBlock = SetBlock.this;
                    if (registers.isLocal(setBlock.target, setBlock.end - 1)) {
                        SetBlock setBlock2 = SetBlock.this;
                        return Arrays.asList(new Assignment(registers.getTarget(setBlock2.target, setBlock2.end - 1), SetBlock.this.cond.asExpression(registers), SetBlock.this.end - 1));
                    }
                    SetBlock setBlock3 = SetBlock.this;
                    registers.setValue(setBlock3.target, setBlock3.end - 1, setBlock3.cond.asExpression(registers));
                    return Collections.EMPTY_LIST;
                }
            };
        }
        assignment.replaceValue(this.target, getValue());
        return new Operation(this.end - 1) { // from class: unluac.decompile.block.SetBlock.1
            @Override // unluac.decompile.operation.Operation
            public List<Statement> process(Registers registers, Block block) {
                return Arrays.asList(SetBlock.this.assign);
            }
        };
    }

    public void useAssignment(Assignment assignment) {
        this.assign = assignment;
    }

    @Override // unluac.decompile.statement.Statement
    public void walk(Walker walker) {
        throw new IllegalStateException();
    }
}
