package unluac.decompile.block;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import unluac.decompile.CloseType;
import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Registers;
import unluac.decompile.Walker;
import unluac.decompile.condition.AndCondition;
import unluac.decompile.condition.Condition;
import unluac.decompile.condition.FinalSetCondition;
import unluac.decompile.condition.OrCondition;
import unluac.decompile.expression.Expression;
import unluac.decompile.operation.Operation;
import unluac.decompile.statement.Assignment;
import unluac.decompile.statement.Statement;
import unluac.parse.LFunction;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class IfThenEndBlock extends ContainerBlock {
    private final Condition cond;
    private Expression condexpr;

    /* JADX INFO: renamed from: r */
    private final Registers f52r;
    private final boolean redirected;

    public IfThenEndBlock(LFunction lFunction, Registers registers, Condition condition, int i, int i2) {
        this(lFunction, registers, condition, i, i2, CloseType.NONE, -1, false);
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
        output.print("if ");
        this.condexpr.print(decompiler, output);
        output.print(" then");
        output.println();
        output.indent();
        Statement.printSequence(decompiler, output, this.statements);
        output.dedent();
        output.print("end");
    }

    /* JADX WARN: Code duplicated, block: B:21:0x004e  */
    @Override // unluac.decompile.block.Block
    public Operation process(Decompiler decompiler) {
        Assignment assignment;
        final Assignment assignment2;
        int firstLine;
        final int iRegister = this.cond.register();
        if (!this.scopeUsed && !this.redirected && iRegister >= 0 && this.f52r.getUpdated(iRegister, this.end - 1) >= this.begin && !decompiler.getNoDebug()) {
            boolean z = false;
            if (this.statements.size() == 1) {
                Statement statement = this.statements.get(0);
                if (statement instanceof Assignment) {
                    assignment = (Assignment) statement;
                    if (assignment.getArity() > 1 && (firstLine = assignment.getFirstLine()) >= this.begin && firstLine < this.end) {
                        assignment = null;
                    }
                } else {
                    assignment = null;
                }
            } else {
                assignment = null;
            }
            if (assignment != null && (!assignment.hasExcess() ? !(!assignment.getLastTarget().isLocal() || assignment.getLastTarget().getIndex() != iRegister) : assignment.getLastRegister() == iRegister)) {
                z = true;
            }
            if ((assignment != null && ((this.cond.isRegisterTest() || this.cond.isOrCondition() || assignment.isDeclaration()) && z)) || this.statements.isEmpty()) {
                FinalSetCondition finalSetCondition = new FinalSetCondition(this.end - 1, iRegister);
                finalSetCondition.type = FinalSetCondition.Type.VALUE;
                final Condition orCondition = this.cond.invertible() ? new OrCondition(this.cond.inverse(), finalSetCondition) : new AndCondition(this.cond, finalSetCondition);
                if (assignment != null) {
                    assignment.replaceLastValue(orCondition.asExpression(this.f52r));
                    assignment2 = assignment;
                } else {
                    assignment2 = null;
                }
                return new Operation(this.end - 1) { // from class: unluac.decompile.block.IfThenEndBlock.1
                    @Override // unluac.decompile.operation.Operation
                    public List<Statement> process(Registers registers, Block block) {
                        Assignment assignment3 = assignment2;
                        if (assignment3 != null) {
                            return Arrays.asList(assignment3);
                        }
                        registers.setValue(iRegister, IfThenEndBlock.this.end - 1, orCondition.asExpression(registers));
                        return Collections.EMPTY_LIST;
                    }
                };
            }
        }
        return super.process(decompiler);
    }

    @Override // unluac.decompile.block.Block
    public void resolve(Registers registers) {
        this.condexpr = this.cond.asExpression(registers);
    }

    @Override // unluac.decompile.block.Block
    public int scopeEnd() {
        return (this.usingClose && this.closeType == CloseType.CLOSE) ? this.closeLine - 1 : super.scopeEnd();
    }

    @Override // unluac.decompile.block.ContainerBlock, unluac.decompile.statement.Statement
    public void walk(Walker walker) {
        walker.visitStatement(this);
        this.condexpr.walk(walker);
        Iterator<Statement> it = this.statements.iterator();
        while (it.hasNext()) {
            it.next().walk(walker);
        }
    }

    public IfThenEndBlock(LFunction lFunction, Registers registers, Condition condition, int i, int i2, CloseType closeType, int i3, boolean z) {
        super(lFunction, i == i2 ? i - 1 : i, i2, closeType, i3, -1);
        this.f52r = registers;
        this.cond = condition;
        this.redirected = z;
    }
}
