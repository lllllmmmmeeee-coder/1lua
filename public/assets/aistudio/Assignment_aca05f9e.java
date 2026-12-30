package unluac.decompile.statement;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import unluac.decompile.Declaration;
import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;
import unluac.decompile.expression.Expression;
import unluac.decompile.target.Target;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Assignment extends Statement {
    private boolean allnil;
    private boolean declare;
    private int declareStart;
    private final ArrayList<Integer> lines;
    private int register;
    private final ArrayList<Target> targets;
    private final ArrayList<Expression> values;

    public Assignment() {
        this.targets = new ArrayList<>(5);
        this.values = new ArrayList<>(5);
        this.lines = new ArrayList<>(5);
        this.allnil = true;
        this.declare = false;
        this.declareStart = 0;
        this.register = -1;
    }

    public void addExcessValue(Expression expression, int i, int i2) {
        this.values.add(expression);
        this.lines.add(Integer.valueOf(i));
        this.allnil = false;
        int size = i2 - (this.values.size() - 1);
        int i3 = this.register;
        if (i3 != -1 && i3 != size) {
            throw new IllegalStateException();
        }
        this.register = size;
    }

    public void addFirst(Target target, Expression expression, int i) {
        boolean z = false;
        this.targets.add(0, target);
        this.values.add(0, expression);
        this.lines.add(0, Integer.valueOf(i));
        if (this.allnil && expression.isNil()) {
            z = true;
        }
        this.allnil = z;
    }

    public void addLast(Target target, Expression expression, int i) {
        if (this.targets.contains(target)) {
            int iIndexOf = this.targets.indexOf(target);
            this.targets.remove(iIndexOf);
            Expression expressionRemove = this.values.remove(iIndexOf);
            this.lines.remove(iIndexOf);
            expression = expressionRemove;
        }
        int size = this.targets.size();
        this.targets.add(target);
        this.values.add(size, expression);
        this.lines.add(size, Integer.valueOf(i));
        this.allnil = this.allnil && expression.isNil();
    }

    public boolean assignListEquals(List<Declaration> list) {
        if (list.size() != this.targets.size()) {
            return false;
        }
        ArrayList<Target> arrayList = this.targets;
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Target target = arrayList.get(i);
            i++;
            Target target2 = target;
            Iterator<Declaration> it = list.iterator();
            while (it.hasNext()) {
                if (target2.isDeclaration(it.next())) {
                }
            }
            return false;
        }
        return true;
    }

    public boolean assigns(Declaration declaration) {
        ArrayList<Target> arrayList = this.targets;
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Target target = arrayList.get(i);
            i++;
            if (target.isDeclaration(declaration)) {
                return true;
            }
        }
        return false;
    }

    public boolean assignsTarget(Declaration declaration) {
        ArrayList<Target> arrayList = this.targets;
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Target target = arrayList.get(i);
            i++;
            if (target.isDeclaration(declaration)) {
                return true;
            }
        }
        return false;
    }

    @Override // unluac.decompile.statement.Statement
    public boolean beginsWithParen() {
        return !this.declare && this.targets.get(0).beginsWithParen();
    }

    public boolean canDeclare(List<Declaration> list) {
        ArrayList<Target> arrayList = this.targets;
        int size = arrayList.size();
        int i = 0;
        while (i < size) {
            Target target = arrayList.get(i);
            i++;
            Target target2 = target;
            Iterator<Declaration> it = list.iterator();
            while (it.hasNext()) {
                if (target2.isDeclaration(it.next())) {
                }
            }
            return false;
        }
        return true;
    }

    public void declare(int i) {
        this.declare = true;
        this.declareStart = i;
    }

    public int getArity() {
        return this.targets.size();
    }

    public int getFirstLine() {
        return this.lines.get(0).intValue();
    }

    public Target getFirstTarget() {
        return this.targets.get(0);
    }

    public Expression getFirstValue() {
        return this.values.get(0);
    }

    public int getLastRegister() {
        return getRegister(this.values.size() - 1);
    }

    public Target getLastTarget() {
        ArrayList<Target> arrayList = this.targets;
        return arrayList.get(arrayList.size() - 1);
    }

    public int getRegister(int i) {
        if (i < 0 || i >= this.values.size()) {
            throw new IndexOutOfBoundsException();
        }
        int i2 = this.register;
        if (i2 != -1) {
            return i2 + i;
        }
        throw new IllegalStateException();
    }

    public Expression getValue(int i) {
        ArrayList<Target> arrayList = this.targets;
        int size = arrayList.size();
        int i2 = 0;
        int i3 = 0;
        while (i3 < size) {
            Target target = arrayList.get(i3);
            i3++;
            Target target2 = target;
            if (target2.isLocal() && target2.getIndex() == i) {
                return this.values.get(i2);
            }
            i2++;
        }
        throw new IllegalStateException();
    }

    public boolean hasExcess() {
        return this.values.size() > this.targets.size();
    }

    public boolean isDeclaration() {
        return this.declare;
    }

    /* JADX WARN: Code duplicated, block: B:48:0x0106  */
    /* JADX WARN: Code duplicated, block: B:50:0x010a  */
    /* JADX WARN: Code duplicated, block: B:56:0x0120  */
    /* JADX WARN: Code duplicated, block: B:58:0x0123  */
    /* JADX WARN: Code duplicated, block: B:78:0x0126 A[SYNTHETIC] */
    @Override // unluac.decompile.statement.Statement
    public void print(Decompiler decompiler, Output output) {
        boolean z;
        int i;
        boolean z2;
        Expression expression;
        if (this.targets.isEmpty()) {
            return;
        }
        if (this.targets.size() == 1 && this.values.size() == 1 && this.values.get(0).isClosure() && this.targets.get(0).isFunctionName()) {
            Expression expression2 = this.values.get(0);
            z = !this.declare || this.declareStart >= expression2.closureUpvalueLine();
            if (this.targets.get(0).isLocal() && expression2.isUpvalueOf(this.targets.get(0).getIndex())) {
                z = true;
            }
        } else {
            z = false;
        }
        if (z) {
            output.paragraph();
        }
        if (this.declare) {
            output.print("local ");
        }
        if (z) {
            this.values.get(0).printClosure(decompiler, output, this.targets.get(0));
            output.paragraph();
        } else {
            this.targets.get(0).print(decompiler, output, this.declare);
            for (int i2 = 1; i2 < this.targets.size(); i2++) {
                output.print(", ");
                this.targets.get(i2).print(decompiler, output, this.declare);
            }
            if (!this.declare || !this.allnil) {
                output.print(" = ");
                LinkedList linkedList = new LinkedList();
                int size = this.values.size();
                if (size >= 2) {
                    int i3 = size - 1;
                    if (this.values.get(i3).isNil() && (this.lines.get(i3).intValue() == this.values.get(i3).getConstantLine() || this.values.get(i3).getConstantLine() == -1)) {
                        linkedList.addAll(this.values);
                    } else {
                        z2 = false;
                        for (i = size - 1; i >= 0; i--) {
                            expression = this.values.get(i);
                            if (z2 || !expression.isNil() || expression.getConstantIndex() != -1) {
                                z2 = true;
                            }
                            if (z2) {
                                linkedList.addFirst(expression);
                            }
                        }
                        if (linkedList.isEmpty() && !this.declare) {
                            linkedList.addAll(this.values);
                        }
                    }
                } else {
                    z2 = false;
                    while (i >= 0) {
                        expression = this.values.get(i);
                        if (z2) {
                            z2 = true;
                        } else {
                            z2 = true;
                        }
                        if (z2) {
                            linkedList.addFirst(expression);
                        }
                    }
                    if (linkedList.isEmpty()) {
                        linkedList.addAll(this.values);
                    }
                }
                Expression.printSequence(decompiler, output, linkedList, false, this.targets.size() > linkedList.size());
            }
        }
        if (this.comment != null) {
            output.print(" -- ");
            output.print(this.comment);
        }
    }

    public void replaceLastValue(Expression expression) {
        ArrayList<Expression> arrayList = this.values;
        arrayList.set(arrayList.size() - 1, expression);
    }

    public void replaceValue(int i, Expression expression) {
        ArrayList<Target> arrayList = this.targets;
        int size = arrayList.size();
        int i2 = 0;
        int i3 = 0;
        while (i3 < size) {
            Target target = arrayList.get(i3);
            i3++;
            Target target2 = target;
            if (target2.isLocal() && target2.getIndex() == i) {
                this.values.set(i2, expression);
                return;
            }
            i2++;
        }
        throw new IllegalStateException();
    }

    @Override // unluac.decompile.statement.Statement
    public void walk(Walker walker) {
        walker.visitStatement(this);
        ArrayList<Target> arrayList = this.targets;
        int size = arrayList.size();
        int i = 0;
        int i2 = 0;
        while (i2 < size) {
            Target target = arrayList.get(i2);
            i2++;
            target.walk(walker);
        }
        ArrayList<Expression> arrayList2 = this.values;
        int size2 = arrayList2.size();
        while (i < size2) {
            Expression expression = arrayList2.get(i);
            i++;
            expression.walk(walker);
        }
    }

    public Assignment(Target target, Expression expression, int i) {
        ArrayList<Target> arrayList = new ArrayList<>(5);
        this.targets = arrayList;
        ArrayList<Expression> arrayList2 = new ArrayList<>(5);
        this.values = arrayList2;
        ArrayList<Integer> arrayList3 = new ArrayList<>(5);
        this.lines = arrayList3;
        this.allnil = true;
        this.declare = false;
        this.declareStart = 0;
        this.register = -1;
        arrayList.add(target);
        arrayList2.add(expression);
        arrayList3.add(Integer.valueOf(i));
        this.allnil = this.allnil && expression.isNil();
    }
}
