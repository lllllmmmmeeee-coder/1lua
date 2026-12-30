package unluac.decompile.expression;

import unluac.decompile.Decompiler;
import unluac.decompile.Output;
import unluac.decompile.Walker;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class BinaryExpression extends Expression {
    private final int associativity;
    private final Expression left;

    /* JADX INFO: renamed from: op */
    private final String f65op;
    private final Expression right;

    public BinaryExpression(String str, Expression expression, Expression expression2, int i, int i2) {
        super(i);
        this.f65op = str;
        this.left = expression;
        this.right = expression2;
        this.associativity = i2;
    }

    private boolean leftGroup() {
        int i = this.precedence;
        int i2 = this.left.precedence;
        if (i <= i2) {
            return i == i2 && this.associativity == 2;
        }
        return true;
    }

    public static BinaryExpression replaceRight(BinaryExpression binaryExpression, Expression expression) {
        return new BinaryExpression(binaryExpression.f65op, binaryExpression.left, expression, binaryExpression.precedence, binaryExpression.associativity);
    }

    private boolean rightGroup() {
        int i = this.precedence;
        int i2 = this.right.precedence;
        return i > i2 || (i == i2 && this.associativity == 1);
    }

    @Override // unluac.decompile.expression.Expression
    public boolean beginsWithParen() {
        return leftGroup() || this.left.beginsWithParen();
    }

    @Override // unluac.decompile.expression.Expression
    public int getConstantIndex() {
        return Math.max(this.left.getConstantIndex(), this.right.getConstantIndex());
    }

    public String getOp() {
        return this.f65op;
    }

    @Override // unluac.decompile.expression.Expression
    public boolean isUngrouped() {
        return !beginsWithParen();
    }

    @Override // unluac.decompile.expression.Expression
    public void print(Decompiler decompiler, Output output) {
        boolean zLeftGroup = leftGroup();
        boolean zRightGroup = rightGroup();
        if (zLeftGroup) {
            output.print("(");
        }
        this.left.print(decompiler, output);
        if (zLeftGroup) {
            output.print(")");
        }
        output.print(" ");
        output.print(this.f65op);
        output.print(" ");
        if (zRightGroup) {
            output.print("(");
        }
        this.right.print(decompiler, output);
        if (zRightGroup) {
            output.print(")");
        }
    }

    @Override // unluac.decompile.expression.Expression
    public void walk(Walker walker) {
        walker.visitExpression(this);
        this.left.walk(walker);
        this.right.walk(walker);
    }
}
