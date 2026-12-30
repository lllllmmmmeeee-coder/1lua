package unluac.decompile.condition;

import unluac.decompile.Registers;
import unluac.decompile.expression.BinaryExpression;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class BinaryCondition implements Condition {
    private final boolean inverted;
    private final Condition.Operand left;
    private final int line;

    /* JADX INFO: renamed from: op */
    private final Operator f54op;
    private final Condition.Operand right;

    /* JADX INFO: renamed from: unluac.decompile.condition.BinaryCondition$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00251 {
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$condition$BinaryCondition$Operator;

        static {
            int[] iArr = new int[Operator.values().length];
            $SwitchMap$unluac$decompile$condition$BinaryCondition$Operator = iArr;
            try {
                iArr[Operator.EQ.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$decompile$condition$BinaryCondition$Operator[Operator.LT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$decompile$condition$BinaryCondition$Operator[Operator.LE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$decompile$condition$BinaryCondition$Operator[Operator.GT.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$decompile$condition$BinaryCondition$Operator[Operator.GE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum Operator {
        EQ,
        LT,
        LE,
        GT,
        GE
    }

    public BinaryCondition(Operator operator, int i, Condition.Operand operand, Condition.Operand operand2) {
        this(operator, i, operand, operand2, false);
    }

    private static String operator_to_string(Operator operator, boolean z, boolean z2) {
        int i = C00251.$SwitchMap$unluac$decompile$condition$BinaryCondition$Operator[operator.ordinal()];
        if (i == 1) {
            return z ? "~=" : "==";
        }
        if (i == 2) {
            return z2 ? ">" : "<";
        }
        if (i == 3) {
            return z2 ? ">=" : "<=";
        }
        if (i == 4) {
            return z2 ? "<" : ">";
        }
        if (i == 5) {
            return z2 ? "<=" : ">=";
        }
        throw new IllegalStateException();
    }

    /* JADX WARN: Code duplicated, block: B:19:0x005a  */
    @Override // unluac.decompile.condition.Condition
    public Expression asExpression(Registers registers) {
        Expression expressionAsExpression = this.left.asExpression(registers, this.line);
        Expression expressionAsExpression2 = this.right.asExpression(registers, this.line);
        boolean z = false;
        if (this.f54op != Operator.EQ || this.left.type == Condition.OperandType.K) {
            if (!this.left.isRegister(registers) || !this.right.isRegister(registers)) {
                int constantIndex = expressionAsExpression2.getConstantIndex();
                int constantIndex2 = expressionAsExpression.getConstantIndex();
                if (constantIndex != -1 && constantIndex2 != -1 && ((this.left.type == Condition.OperandType.K && constantIndex == constantIndex2) || constantIndex < constantIndex2)) {
                    z = true;
                }
            } else if (this.left.getUpdated(registers, this.line) > this.right.getUpdated(registers, this.line)) {
                z = true;
            }
        }
        return new BinaryExpression(operator_to_string(this.f54op, this.inverted, z), !z ? expressionAsExpression : expressionAsExpression2, !z ? expressionAsExpression2 : expressionAsExpression, 3, 1);
    }

    @Override // unluac.decompile.condition.Condition
    public Condition inverse() {
        Operator operator = this.f54op;
        return operator == Operator.EQ ? new BinaryCondition(operator, this.line, this.left, this.right, !this.inverted) : new NotCondition(this);
    }

    @Override // unluac.decompile.condition.Condition
    public boolean invertible() {
        return this.f54op == Operator.EQ;
    }

    @Override // unluac.decompile.condition.Condition
    public boolean isOrCondition() {
        return false;
    }

    @Override // unluac.decompile.condition.Condition
    public boolean isRegisterTest() {
        return false;
    }

    @Override // unluac.decompile.condition.Condition
    public boolean isSplitable() {
        return false;
    }

    @Override // unluac.decompile.condition.Condition
    public int register() {
        return -1;
    }

    @Override // unluac.decompile.condition.Condition
    public Condition[] split() {
        throw new IllegalStateException();
    }

    @Override // unluac.decompile.condition.Condition
    public String toString() {
        return String.valueOf(this.left) + " " + operator_to_string(this.f54op, this.inverted, false) + " " + String.valueOf(this.right);
    }

    private BinaryCondition(Operator operator, int i, Condition.Operand operand, Condition.Operand operand2, boolean z) {
        this.f54op = operator;
        this.line = i;
        this.left = operand;
        this.right = operand2;
        this.inverted = z;
    }
}
