package unluac.assemble;

import java.util.HashMap;
import java.util.Map;
import unluac.decompile.OpV;
import unluac.decompile.Output;
import unluac.decompile.expression.Expression;
import unluac.parse.BHeader;
import unluac.parse.LFunction;
import unluac.parse.LHeader;
import unluac.parse.LNumberType;

/* JADX WARN: Enum visitor error
jadx.core.utils.exceptions.JadxRuntimeException: Init of enum field 'FORMAT' uses external variables
	at jadx.core.dex.visitors.EnumVisitor.createEnumFieldByConstructor(EnumVisitor.java:485)
	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByField(EnumVisitor.java:399)
	at jadx.core.dex.visitors.EnumVisitor.processEnumFieldByWrappedInsn(EnumVisitor.java:364)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromFilledArray(EnumVisitor.java:349)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:284)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInvoke(EnumVisitor.java:315)
	at jadx.core.dex.visitors.EnumVisitor.extractEnumFieldsFromInsn(EnumVisitor.java:288)
	at jadx.core.dex.visitors.EnumVisitor.convertToEnum(EnumVisitor.java:153)
	at jadx.core.dex.visitors.EnumVisitor.visit(EnumVisitor.java:102)
 */
/* JADX WARN: Failed to restore enum class, 'enum' modifier and super class removed */
/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final class Directive {
    private static final /* synthetic */ Directive[] $VALUES;
    public static final Directive ABSLINEINFO;
    public static final Directive CONSTANT;
    public static final Directive ENDIANNESS;
    public static final Directive FLOAT_FORMAT;
    public static final Directive FORMAT;
    public static final Directive FUNCTION;
    public static final Directive INSTRUCTION_SIZE;
    public static final Directive INTEGER_FORMAT;
    public static final Directive INT_SIZE;
    public static final Directive IS_VARARG;
    public static final Directive LABEL;
    public static final Directive LASTLINEDEFINED;
    public static final Directive LINE;
    public static final Directive LINEDEFINED;
    public static final Directive LOCAL;
    public static final Directive MAXSTACKSIZE;
    public static final Directive NUMBER_FORMAT;
    public static final Directive NUMPARAMS;

    /* JADX INFO: renamed from: OP */
    public static final Directive f6OP;
    public static final Directive SIZE_A;
    public static final Directive SIZE_B;
    public static final Directive SIZE_C;
    public static final Directive SIZE_OP;
    public static final Directive SIZE_T_SIZE;
    public static final Directive SOURCE;
    public static final Directive TYPE;
    public static final Directive UPVALUE;
    static Map<String, Directive> lookup;
    public final boolean repeatable;
    public final String token;
    public final DirectiveType type;

    /* JADX INFO: renamed from: unluac.assemble.Directive$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00081 {
        static final /* synthetic */ int[] $SwitchMap$unluac$assemble$Directive;

        static {
            int[] iArr = new int[Directive.values().length];
            $SwitchMap$unluac$assemble$Directive = iArr;
            try {
                iArr[Directive.FORMAT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.ENDIANNESS.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.INT_SIZE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SIZE_T_SIZE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.INSTRUCTION_SIZE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SIZE_OP.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SIZE_A.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SIZE_B.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SIZE_C.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.NUMBER_FORMAT.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.INTEGER_FORMAT.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.FLOAT_FORMAT.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SOURCE.ordinal()] = 13;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.LINEDEFINED.ordinal()] = 14;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.LASTLINEDEFINED.ordinal()] = 15;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.NUMPARAMS.ordinal()] = 16;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.IS_VARARG.ordinal()] = 17;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.MAXSTACKSIZE.ordinal()] = 18;
            } catch (NoSuchFieldError unused18) {
            }
        }
    }

    private static /* synthetic */ Directive[] $values() {
        return new Directive[]{FORMAT, ENDIANNESS, INT_SIZE, SIZE_T_SIZE, INSTRUCTION_SIZE, SIZE_OP, SIZE_A, SIZE_B, SIZE_C, NUMBER_FORMAT, INTEGER_FORMAT, FLOAT_FORMAT, TYPE, f6OP, FUNCTION, SOURCE, LINEDEFINED, LASTLINEDEFINED, NUMPARAMS, IS_VARARG, MAXSTACKSIZE, LABEL, CONSTANT, LINE, ABSLINEINFO, LOCAL, UPVALUE};
    }

    static {
        DirectiveType directiveType = DirectiveType.HEADER;
        FORMAT = new Directive("FORMAT", 0, ".format", directiveType, 1);
        ENDIANNESS = new Directive("ENDIANNESS", 1, ".endianness", directiveType, 1);
        INT_SIZE = new Directive("INT_SIZE", 2, ".int_size", directiveType, 1);
        SIZE_T_SIZE = new Directive("SIZE_T_SIZE", 3, ".size_t_size", directiveType, 1);
        INSTRUCTION_SIZE = new Directive("INSTRUCTION_SIZE", 4, ".instruction_size", directiveType, 1);
        SIZE_OP = new Directive("SIZE_OP", 5, ".size_op", directiveType, 1);
        SIZE_A = new Directive("SIZE_A", 6, ".size_a", directiveType, 1);
        SIZE_B = new Directive("SIZE_B", 7, ".size_b", directiveType, 1);
        SIZE_C = new Directive("SIZE_C", 8, ".size_c", directiveType, 1);
        NUMBER_FORMAT = new Directive("NUMBER_FORMAT", 9, ".number_format", directiveType, 2);
        INTEGER_FORMAT = new Directive("INTEGER_FORMAT", 10, ".integer_format", directiveType, 1);
        FLOAT_FORMAT = new Directive("FLOAT_FORMAT", 11, ".float_format", directiveType, 1);
        TYPE = new Directive("TYPE", 12, ".type", directiveType, 2, true);
        f6OP = new Directive("OP", 13, ".op", directiveType, 2, true);
        FUNCTION = new Directive("FUNCTION", 14, ".function", DirectiveType.NEWFUNCTION, 1);
        DirectiveType directiveType2 = DirectiveType.FUNCTION;
        SOURCE = new Directive("SOURCE", 15, ".source", directiveType2, 1);
        LINEDEFINED = new Directive("LINEDEFINED", 16, ".linedefined", directiveType2, 1);
        LASTLINEDEFINED = new Directive("LASTLINEDEFINED", 17, ".lastlinedefined", directiveType2, 1);
        NUMPARAMS = new Directive("NUMPARAMS", 18, ".numparams", directiveType2, 1);
        IS_VARARG = new Directive("IS_VARARG", 19, ".is_vararg", directiveType2, 1);
        MAXSTACKSIZE = new Directive("MAXSTACKSIZE", 20, ".maxstacksize", directiveType2, 1);
        LABEL = new Directive("LABEL", 21, ".label", directiveType2, 1);
        CONSTANT = new Directive("CONSTANT", 22, ".constant", directiveType2, 2);
        LINE = new Directive("LINE", 23, ".line", directiveType2, 1);
        ABSLINEINFO = new Directive("ABSLINEINFO", 24, ".abslineinfo", directiveType2, 2);
        LOCAL = new Directive("LOCAL", 25, ".local", directiveType2, 3);
        UPVALUE = new Directive("UPVALUE", 26, ".upvalue", directiveType2, 2);
        $VALUES = $values();
        lookup = new HashMap();
        for (Directive directive : values()) {
            lookup.put(directive.token, directive);
        }
    }

    private Directive(String str, int i, String str2, DirectiveType directiveType, int i2) {
        this(str, i, str2, directiveType, i2, false);
    }

    public static Directive valueOf(String str) {
        return (Directive) Enum.valueOf(Directive.class, str);
    }

    public static Directive[] values() {
        return (Directive[]) $VALUES.clone();
    }

    public void disassemble(Output output, BHeader bHeader, LHeader lHeader) {
        output.print(this.token + "\t");
        switch (C00081.$SwitchMap$unluac$assemble$Directive[ordinal()]) {
            case 1:
                output.println(String.valueOf(lHeader.format));
                return;
            case 2:
                output.println(lHeader.endianness.toString());
                return;
            case Expression.PRECEDENCE_COMPARE /* 3 */:
                output.println(String.valueOf(lHeader.integer.getSize()));
                return;
            case 4:
                output.println(String.valueOf(lHeader.sizeT.getSize()));
                return;
            case Expression.PRECEDENCE_BXOR /* 5 */:
                output.println("4");
                return;
            case Expression.PRECEDENCE_BAND /* 6 */:
                output.println(String.valueOf(lHeader.extractor.f15op.size));
                return;
            case Expression.PRECEDENCE_SHIFT /* 7 */:
                output.println(String.valueOf(lHeader.extractor.f9A.size));
                return;
            case 8:
                output.println(String.valueOf(lHeader.extractor.f11B.size));
                return;
            case Expression.PRECEDENCE_ADD /* 9 */:
                output.println(String.valueOf(lHeader.extractor.f13C.size));
                return;
            case Expression.PRECEDENCE_MUL /* 10 */:
                LNumberType lNumberType = lHeader.number;
                String str = lNumberType.integral ? "integer" : "float";
                output.println(str + "\t" + lNumberType.size);
                return;
            case Expression.PRECEDENCE_UNARY /* 11 */:
                output.println(String.valueOf(lHeader.linteger.size));
                return;
            case Expression.PRECEDENCE_POW /* 12 */:
                output.println(String.valueOf(lHeader.lfloat.size));
                return;
            default:
                throw new IllegalStateException();
        }
    }

    private Directive(String str, int i, String str2, DirectiveType directiveType, int i2, boolean z) {
        super(str, i);
        this.token = str2;
        this.type = directiveType;
        this.repeatable = z;
    }

    public void disassemble(Output output, BHeader bHeader, LFunction lFunction, int i) {
        output.print(this.token + "\t");
        switch (C00081.$SwitchMap$unluac$assemble$Directive[ordinal()]) {
            case Expression.PRECEDENCE_ATOMIC /* 13 */:
                output.println(lFunction.name.toPrintString(i));
                return;
            case 14:
                output.println(String.valueOf(lFunction.linedefined));
                return;
            case 15:
                output.println(String.valueOf(lFunction.lastlinedefined));
                return;
            case OpV.LUA54 /* 16 */:
                output.println(String.valueOf(lFunction.numParams));
                return;
            case 17:
                output.println(String.valueOf(lFunction.vararg));
                return;
            case 18:
                output.println(String.valueOf(lFunction.maximumStackSize));
                return;
            default:
                throw new IllegalStateException();
        }
    }
}
