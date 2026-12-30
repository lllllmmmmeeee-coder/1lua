package unluac.decompile.operation;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import unluac.decompile.Registers;
import unluac.decompile.block.Block;
import unluac.decompile.expression.Expression;
import unluac.decompile.expression.TableLiteral;
import unluac.decompile.statement.Assignment;
import unluac.decompile.statement.Statement;
import unluac.decompile.target.TableTarget;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class TableSet extends Operation {
    private Expression index;
    private boolean isTable;
    private Expression table;
    private int timestamp;
    private Expression value;

    public TableSet(int i, Expression expression, Expression expression2, Expression expression3, boolean z, int i2) {
        super(i);
        this.table = expression;
        this.index = expression2;
        this.value = expression3;
        this.isTable = z;
        this.timestamp = i2;
    }

    @Override // unluac.decompile.operation.Operation
    public List<Statement> process(Registers registers, Block block) {
        if (registers.isNoDebug || !this.table.isTableLiteral() || (!this.value.isMultiple() && !this.table.isNewEntryAllowed())) {
            return Arrays.asList(new Assignment(new TableTarget(this.table, this.index), this.value, this.line));
        }
        this.table.addEntry(new TableLiteral.Entry(this.index, this.value, true ^ this.isTable, this.timestamp));
        return Collections.EMPTY_LIST;
    }
}
