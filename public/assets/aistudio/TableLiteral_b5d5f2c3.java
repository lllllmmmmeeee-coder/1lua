package unluac.decompile.expression;

import java.util.ArrayList;
import java.util.Collections;
import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class TableLiteral extends Expression {
    private ArrayList<Entry> entries;
    private int hashCount;
    private final int hashSize;
    private boolean isList;
    private boolean isObject;
    private int listLength;

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class Entry implements Comparable<Entry> {
        private boolean hash;
        public final boolean isList;
        public final Expression key;
        public final int timestamp;
        public final Expression value;

        public Entry(Expression expression, Expression expression2, boolean z, int i) {
            this.key = expression;
            this.value = expression2;
            this.isList = z;
            this.timestamp = i;
        }

        @Override // java.lang.Comparable
        public int compareTo(Entry entry) {
            return Integer.valueOf(this.timestamp).compareTo(Integer.valueOf(entry.timestamp));
        }
    }

    public TableLiteral(int i, int i2) {
        super(13);
        this.isObject = true;
        this.isList = true;
        this.listLength = 1;
        this.entries = new ArrayList<>(i + i2);
        this.hashSize = i2;
        this.hashCount = 0;
    }

    private void printEntry(Decompiler decompiler, int i, Output output) {
        Entry entry = this.entries.get(i);
        Expression expression = entry.key;
        Expression expression2 = entry.value;
        boolean z = entry.isList;
        boolean z2 = i + 1 >= this.entries.size() || expression2.isMultiple();
        if (z && expression.isInteger() && this.listLength == expression.asInteger()) {
            if (z2) {
                expression2.printMultiple(decompiler, output);
            } else {
                expression2.print(decompiler, output);
            }
            this.listLength++;
            return;
        }
        if (entry.hash) {
            output.print(expression.asName());
            output.print(" = ");
            expression2.print(decompiler, output);
        } else {
            output.print("[");
            expression.printBraced(decompiler, output);
            output.print("] = ");
            expression2.print(decompiler, output);
        }
    }

    @Override // unluac.decompile.expression.Expression
    public void addEntry(Entry entry) {
        if (this.hashCount < this.hashSize && entry.key.isIdentifier()) {
            entry.hash = true;
            this.hashCount++;
        }
        this.entries.add(entry);
        this.isObject = this.isObject && (entry.isList || entry.key.isIdentifier());
        this.isList = this.isList && entry.isList;
    }

    @Override // unluac.decompile.expression.Expression
    public int getConstantIndex() {
        ArrayList<Entry> arrayList = this.entries;
        int size = arrayList.size();
        int iMax = -1;
        int i = 0;
        while (i < size) {
            Entry entry = arrayList.get(i);
            i++;
            Entry entry2 = entry;
            iMax = Math.max(entry2.value.getConstantIndex(), Math.max(entry2.key.getConstantIndex(), iMax));
        }
        return iMax;
    }

    @Override // unluac.decompile.expression.Expression
    public boolean isBrief() {
        return false;
    }

    @Override // unluac.decompile.expression.Expression
    public boolean isNewEntryAllowed() {
        return true;
    }

    @Override // unluac.decompile.expression.Expression
    public boolean isTableLiteral() {
        return true;
    }

    @Override // unluac.decompile.expression.Expression
    public boolean isUngrouped() {
        return true;
    }

    @Override // unluac.decompile.expression.Expression
    public void print(Decompiler decompiler, Output output) {
        this.listLength = 1;
        if (this.entries.isEmpty()) {
            output.print("{}");
            return;
        }
        boolean z = (this.isList && this.entries.size() > 5) || (this.isObject && this.entries.size() > 2) || !this.isObject;
        if (!z) {
            ArrayList<Entry> arrayList = this.entries;
            int size = arrayList.size();
            int i = 0;
            while (i < size) {
                Entry entry = arrayList.get(i);
                i++;
                if (!entry.value.isBrief()) {
                    z = true;
                    break;
                }
            }
        }
        output.print("{");
        if (z) {
            output.println();
            output.indent();
        }
        printEntry(decompiler, 0, output);
        if (!this.entries.get(0).value.isMultiple()) {
            for (int i2 = 1; i2 < this.entries.size(); i2++) {
                output.print(",");
                if (z) {
                    output.println();
                } else {
                    output.print(" ");
                }
                printEntry(decompiler, i2, output);
                if (this.entries.get(i2).value.isMultiple()) {
                    break;
                }
            }
        }
        if (z) {
            output.println();
            output.dedent();
        }
        output.print("}");
    }

    @Override // unluac.decompile.expression.Expression
    public void walk(Walker walker) {
        Collections.sort(this.entries);
        walker.visitExpression(this);
        ArrayList<Entry> arrayList = this.entries;
        int size = arrayList.size();
        boolean z = false;
        int i = 0;
        while (i < size) {
            Entry entry = arrayList.get(i);
            i++;
            Entry entry2 = entry;
            entry2.key.walk(walker);
            if (!z) {
                entry2.value.walk(walker);
                if (entry2.value.isMultiple()) {
                    z = true;
                }
            }
        }
    }
}
