package unluac.decompile.expression;

import java.util.List;
import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;
import unluac.decompile.target.Target;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class Expression {
    public static final int ASSOCIATIVITY_LEFT = 1;
    public static final int ASSOCIATIVITY_NONE = 0;
    public static final int ASSOCIATIVITY_RIGHT = 2;
    public static final int PRECEDENCE_ADD = 9;
    public static final int PRECEDENCE_AND = 2;
    public static final int PRECEDENCE_ATOMIC = 13;
    public static final int PRECEDENCE_BAND = 6;
    public static final int PRECEDENCE_BOR = 4;
    public static final int PRECEDENCE_BXOR = 5;
    public static final int PRECEDENCE_COMPARE = 3;
    public static final int PRECEDENCE_CONCAT = 8;
    public static final int PRECEDENCE_MUL = 10;
    public static final int PRECEDENCE_OR = 1;
    public static final int PRECEDENCE_POW = 12;
    public static final int PRECEDENCE_SHIFT = 7;
    public static final int PRECEDENCE_UNARY = 11;
    public final int precedence;

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum BinaryOperation {
        CONCAT("..", 8, 2),
        ADD("+", 9, 1),
        SUB("-", 9, 1),
        MUL("*", 10, 1),
        DIV("/", 10, 1),
        IDIV("//", 10, 1),
        MOD("%", 10, 1),
        POW("^", 12, 2),
        BAND("&", 6, 1),
        BOR("|", 4, 1),
        BXOR("~", 5, 1),
        SHL("<<", 7, 1),
        SHR(">>", 7, 1),
        OR("or", 1, 0),
        AND("and", 2, 0);

        public final int associativity;

        /* JADX INFO: renamed from: op */
        public final String f67op;
        public final int precedence;

        BinaryOperation(String str, int i, int i2) {
            this.f67op = str;
            this.precedence = i;
            this.associativity = i2;
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum UnaryOperation {
        UNM("-"),
        NOT("not "),
        LEN("#"),
        BNOT("~");


        /* JADX INFO: renamed from: op */
        public final String f68op;

        UnaryOperation(String str) {
            this.f68op = str;
        }
    }

    public Expression(int i) {
        this.precedence = i;
    }

    public static BinaryExpression make(BinaryOperation binaryOperation, Expression expression, Expression expression2) {
        return make(binaryOperation, expression, expression2, false);
    }

    public static void printBinary(Decompiler decompiler, Output output, String str, Expression expression, Expression expression2) {
        expression.print(decompiler, output);
        output.print(" ");
        output.print(str);
        output.print(" ");
        expression2.print(decompiler, output);
    }

    public static void printSequence(Decompiler decompiler, Output output, List<Expression> list, boolean z, boolean z2) {
        int size = list.size();
        int i = 1;
        for (Expression expression : list) {
            boolean z3 = i == size;
            if (expression.isMultiple()) {
                z3 = true;
            }
            if (z3) {
                if (z2) {
                    expression.printMultiple(decompiler, output);
                    return;
                } else {
                    expression.print(decompiler, output);
                    return;
                }
            }
            expression.print(decompiler, output);
            output.print(",");
            if (z) {
                output.println();
            } else {
                output.print(" ");
            }
            i++;
        }
    }

    public static void printUnary(Decompiler decompiler, Output output, String str, Expression expression) {
        output.print(str);
        expression.print(decompiler, output);
    }

    public void addEntry(TableLiteral.Entry entry) {
        throw new IllegalStateException();
    }

    public int asInteger() {
        throw new IllegalStateException();
    }

    public String asName() {
        throw new IllegalStateException();
    }

    public boolean beginsWithParen() {
        return false;
    }

    public int closureUpvalueLine() {
        throw new IllegalStateException();
    }

    public abstract int getConstantIndex();

    public int getConstantLine() {
        return -1;
    }

    public String getField() {
        throw new IllegalStateException();
    }

    public Expression getTable() {
        throw new IllegalStateException();
    }

    public boolean isBoolean() {
        return false;
    }

    public boolean isBrief() {
        return false;
    }

    public boolean isClosure() {
        return false;
    }

    public boolean isConstant() {
        return false;
    }

    public boolean isDotChain() {
        return false;
    }

    public boolean isEnvironmentTable(Decompiler decompiler) {
        return false;
    }

    public boolean isIdentifier() {
        return false;
    }

    public boolean isInteger() {
        return false;
    }

    public boolean isMemberAccess() {
        return false;
    }

    public boolean isMultiple() {
        return false;
    }

    public boolean isNewEntryAllowed() {
        throw new IllegalStateException();
    }

    public boolean isNil() {
        return false;
    }

    public boolean isString() {
        return false;
    }

    public boolean isTableLiteral() {
        return false;
    }

    public boolean isUngrouped() {
        return false;
    }

    public boolean isUpvalueOf(int i) {
        throw new IllegalStateException();
    }

    public abstract void print(Decompiler decompiler, Output output);

    public void printBraced(Decompiler decompiler, Output output) {
        print(decompiler, output);
    }

    public void printClosure(Decompiler decompiler, Output output, Target target) {
        throw new IllegalStateException();
    }

    public void printMultiple(Decompiler decompiler, Output output) {
        print(decompiler, output);
    }

    public abstract void walk(Walker walker);

    public static BinaryExpression make(BinaryOperation binaryOperation, Expression expression, Expression expression2, boolean z) {
        Expression expression3;
        Expression expression4;
        if (z) {
            expression4 = expression;
            expression3 = expression2;
        } else {
            expression3 = expression;
            expression4 = expression2;
        }
        return new BinaryExpression(binaryOperation.f67op, expression3, expression4, binaryOperation.precedence, binaryOperation.associativity);
    }

    public static UnaryExpression make(UnaryOperation unaryOperation, Expression expression) {
        return new UnaryExpression(unaryOperation.f68op, expression, 11);
    }
}
