package unluac.decompile.operation;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import unluac.decompile.Registers;
import unluac.decompile.block.Block;
import unluac.decompile.expression.Expression;
import unluac.decompile.statement.Assignment;
import unluac.decompile.statement.Statement;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class MultipleRegisterSet extends Operation {
    public final int registerFirst;
    public final int registerLast;
    public final Expression value;

    public MultipleRegisterSet(int i, int i2, int i3, Expression expression) {
        super(i);
        this.registerFirst = i2;
        this.registerLast = i3;
        this.value = expression;
    }

    @Override // unluac.decompile.operation.Operation
    public List<Statement> process(Registers registers, Block block) {
        Assignment assignment = new Assignment();
        int iMin = Math.min(this.registerLast, registers.registers - 1);
        int i = 0;
        for (int i2 = this.registerFirst; i2 <= iMin; i2++) {
            registers.setValue(i2, this.line, this.value);
            if (registers.isAssignable(i2, this.line)) {
                assignment.addLast(registers.getTarget(i2, this.line), this.value, this.line);
                i++;
            }
        }
        return i > 0 ? Arrays.asList(assignment) : Collections.EMPTY_LIST;
    }
}
