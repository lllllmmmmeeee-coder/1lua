package unluac.assemble;

import java.io.IOException;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import p000r.revo;
import unluac.decompile.CodeExtract;
import unluac.decompile.EnumC0015Op;
import unluac.decompile.OperandFormat;
import unluac.decompile.expression.Expression;
import unluac.util.StringUtils;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class AssemblerFunction {
    public AssemblerChunk chunk;
    public int lastlinedefined;
    public int linedefined;
    public int maxStackSize;
    public String name;
    public int numParams;
    public AssemblerFunction parent;
    public String source;
    public int vararg;
    public List<AssemblerFunction> children = new ArrayList();
    public boolean hasSource = false;
    public boolean hasLineDefined = false;
    public boolean hasLastLineDefined = false;
    public boolean hasMaxStackSize = false;
    public boolean hasNumParams = false;
    public boolean hasVararg = false;
    public List<AssemblerLabel> labels = new ArrayList();
    public List<AssemblerConstant> constants = new ArrayList();
    public List<AssemblerUpvalue> upvalues = new ArrayList();
    public List<Integer> code = new ArrayList();
    public List<Integer> lines = new ArrayList();
    public List<AssemblerAbsLineInfo> abslineinfo = new ArrayList();
    public List<AssemblerLocal> locals = new ArrayList();
    public List<FunctionFixup> f_fixup = new ArrayList();
    public List<JumpFixup> j_fixup = new ArrayList();

    /* JADX INFO: renamed from: unluac.assemble.AssemblerFunction$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00071 {
        static final /* synthetic */ int[] $SwitchMap$unluac$assemble$Directive;
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$OperandFormat$Field;
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$OperandFormat$Format;

        static {
            int[] iArr = new int[OperandFormat.Format.values().length];
            $SwitchMap$unluac$decompile$OperandFormat$Format = iArr;
            try {
                iArr[OperandFormat.Format.RAW.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.IMMEDIATE_INTEGER.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.IMMEDIATE_FLOAT.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.IMMEDIATE_SIGNED_INTEGER.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.REGISTER.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.REGISTER_K.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.REGISTER_K54.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.CONSTANT.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.CONSTANT_INTEGER.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.CONSTANT_STRING.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.UPVALUE.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.FUNCTION.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.JUMP.ordinal()] = 13;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.JUMP_NEGATIVE.ordinal()] = 14;
            } catch (NoSuchFieldError unused14) {
            }
            int[] iArr2 = new int[OperandFormat.Field.values().length];
            $SwitchMap$unluac$decompile$OperandFormat$Field = iArr2;
            try {
                iArr2[OperandFormat.Field.A.ordinal()] = 1;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Field[OperandFormat.Field.B.ordinal()] = 2;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Field[OperandFormat.Field.C.ordinal()] = 3;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Field[OperandFormat.Field.k.ordinal()] = 4;
            } catch (NoSuchFieldError unused18) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Field[OperandFormat.Field.Ax.ordinal()] = 5;
            } catch (NoSuchFieldError unused19) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Field[OperandFormat.Field.sJ.ordinal()] = 6;
            } catch (NoSuchFieldError unused20) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Field[OperandFormat.Field.Bx.ordinal()] = 7;
            } catch (NoSuchFieldError unused21) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Field[OperandFormat.Field.sBx.ordinal()] = 8;
            } catch (NoSuchFieldError unused22) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Field[OperandFormat.Field.x.ordinal()] = 9;
            } catch (NoSuchFieldError unused23) {
            }
            int[] iArr3 = new int[Directive.values().length];
            $SwitchMap$unluac$assemble$Directive = iArr3;
            try {
                iArr3[Directive.SOURCE.ordinal()] = 1;
            } catch (NoSuchFieldError unused24) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.LINEDEFINED.ordinal()] = 2;
            } catch (NoSuchFieldError unused25) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.LASTLINEDEFINED.ordinal()] = 3;
            } catch (NoSuchFieldError unused26) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.MAXSTACKSIZE.ordinal()] = 4;
            } catch (NoSuchFieldError unused27) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.NUMPARAMS.ordinal()] = 5;
            } catch (NoSuchFieldError unused28) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.IS_VARARG.ordinal()] = 6;
            } catch (NoSuchFieldError unused29) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.LABEL.ordinal()] = 7;
            } catch (NoSuchFieldError unused30) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.CONSTANT.ordinal()] = 8;
            } catch (NoSuchFieldError unused31) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.LINE.ordinal()] = 9;
            } catch (NoSuchFieldError unused32) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.ABSLINEINFO.ordinal()] = 10;
            } catch (NoSuchFieldError unused33) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.LOCAL.ordinal()] = 11;
            } catch (NoSuchFieldError unused34) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.UPVALUE.ordinal()] = 12;
            } catch (NoSuchFieldError unused35) {
            }
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public class FunctionFixup {
        int code_index;
        CodeExtract.Field field;
        String function;

        public FunctionFixup() {
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public class JumpFixup {
        int code_index;
        CodeExtract.Field field;
        String label;
        boolean negate;

        public JumpFixup() {
        }
    }

    public AssemblerFunction(AssemblerChunk assemblerChunk, AssemblerFunction assemblerFunction, String str) {
        this.chunk = assemblerChunk;
        this.parent = assemblerFunction;
        this.name = str;
    }

    public AssemblerFunction addChild(String str) {
        AssemblerFunction assemblerFunction = new AssemblerFunction(this.chunk, this, str);
        this.children.add(assemblerFunction);
        return assemblerFunction;
    }

    public void fixup(CodeExtract codeExtract) throws AssemblerException {
        int i;
        boolean z;
        Iterator<FunctionFixup> it = this.f_fixup.iterator();
        while (true) {
            int i2 = 0;
            if (!it.hasNext()) {
                for (JumpFixup jumpFixup : this.j_fixup) {
                    int iIntValue = this.code.get(jumpFixup.code_index).intValue();
                    Iterator<AssemblerLabel> it2 = this.labels.iterator();
                    while (true) {
                        if (!it2.hasNext()) {
                            i = 0;
                            z = false;
                            break;
                        }
                        AssemblerLabel next = it2.next();
                        if (jumpFixup.label.equals(next.name)) {
                            int i3 = next.code_index - jumpFixup.code_index;
                            z = true;
                            i = i3 - 1;
                            if (!jumpFixup.negate) {
                                break;
                            }
                            i = -i;
                            break;
                        }
                    }
                    if (!z) {
                        throw new AssemblerException("Unknown label: " + jumpFixup.label);
                    }
                    this.code.set(jumpFixup.code_index, Integer.valueOf(jumpFixup.field.clear(iIntValue) | jumpFixup.field.encode(i)));
                }
                Iterator<AssemblerFunction> it3 = this.children.iterator();
                while (it3.hasNext()) {
                    it3.next().fixup(codeExtract);
                }
                return;
            }
            FunctionFixup next2 = it.next();
            int iIntValue2 = this.code.get(next2.code_index).intValue();
            while (true) {
                if (i2 >= this.children.size()) {
                    i2 = -1;
                    break;
                }
                if (next2.function.equals(this.children.get(i2).name)) {
                    break;
                } else {
                    i2++;
                }
            }
            if (i2 == -1) {
                throw new AssemblerException("Unknown function: " + next2.function);
            }
            this.code.set(next2.code_index, Integer.valueOf(next2.field.encode(i2) | next2.field.clear(iIntValue2)));
        }
    }

    public AssemblerFunction getInnerParent(String[] strArr, int i) throws AssemblerException {
        int i2 = i + 1;
        if (i2 == strArr.length) {
            return this;
        }
        for (AssemblerFunction assemblerFunction : this.children) {
            if (assemblerFunction.name.equals(strArr[i])) {
                return assemblerFunction.getInnerParent(strArr, i2);
            }
        }
        throw new AssemblerException("Can't find outer function");
    }

    public void processFunctionDirective(Assembler assembler, Directive directive) throws AssemblerException, IOException {
        switch (C00071.$SwitchMap$unluac$assemble$Directive[directive.ordinal()]) {
            case 1:
                if (this.hasSource) {
                    throw new AssemblerException("Duplicate .source directive");
                }
                this.hasSource = true;
                this.source = assembler.getString();
                return;
            case 2:
                if (this.hasLineDefined) {
                    throw new AssemblerException("Duplicate .linedefined directive");
                }
                this.hasLineDefined = true;
                this.linedefined = assembler.getInteger();
                return;
            case Expression.PRECEDENCE_COMPARE /* 3 */:
                if (this.hasLastLineDefined) {
                    throw new AssemblerException("Duplicate .lastlinedefined directive");
                }
                this.hasLastLineDefined = true;
                this.lastlinedefined = assembler.getInteger();
                return;
            case 4:
                if (this.hasMaxStackSize) {
                    throw new AssemblerException("Duplicate .maxstacksize directive");
                }
                this.hasMaxStackSize = true;
                this.maxStackSize = assembler.getInteger();
                return;
            case Expression.PRECEDENCE_BXOR /* 5 */:
                if (this.hasNumParams) {
                    throw new AssemblerException("Duplicate .numparams directive");
                }
                this.hasNumParams = true;
                this.numParams = assembler.getInteger();
                return;
            case Expression.PRECEDENCE_BAND /* 6 */:
                if (this.hasVararg) {
                    throw new AssemblerException("Duplicate .is_vararg directive");
                }
                this.hasVararg = true;
                this.vararg = assembler.getInteger();
                return;
            case Expression.PRECEDENCE_SHIFT /* 7 */:
                String any = assembler.getAny();
                AssemblerLabel assemblerLabel = new AssemblerLabel();
                assemblerLabel.name = any;
                assemblerLabel.code_index = this.code.size();
                this.labels.add(assemblerLabel);
                return;
            case 8:
                String name = assembler.getName();
                String any2 = assembler.getAny();
                AssemblerConstant assemblerConstant = new AssemblerConstant();
                assemblerConstant.name = name;
                if (any2.equals("nil")) {
                    assemblerConstant.type = AssemblerConstant.Type.NIL;
                } else if (any2.equals("true")) {
                    assemblerConstant.type = AssemblerConstant.Type.BOOLEAN;
                    assemblerConstant.booleanValue = true;
                } else if (any2.equals("false")) {
                    assemblerConstant.type = AssemblerConstant.Type.BOOLEAN;
                    assemblerConstant.booleanValue = false;
                } else if (any2.startsWith("\"")) {
                    assemblerConstant.type = AssemblerConstant.Type.STRING;
                    assemblerConstant.stringValue = StringUtils.fromPrintString(any2);
                } else if (any2.startsWith("L\"")) {
                    assemblerConstant.type = AssemblerConstant.Type.LONGSTRING;
                    assemblerConstant.stringValue = StringUtils.fromPrintString(any2.substring(1));
                } else if (any2.equals("null")) {
                    assemblerConstant.type = AssemblerConstant.Type.STRING;
                    assemblerConstant.stringValue = null;
                } else if (any2.equals("NaN")) {
                    assemblerConstant.type = AssemblerConstant.Type.NAN;
                    assemblerConstant.nanValue = 0L;
                } else {
                    try {
                        if (any2.startsWith("NaN+") || any2.startsWith("NaN-")) {
                            long jKrif = revo.krif(any2.substring(4));
                            if (jKrif < 0 || (Double.doubleToRawLongBits(Double.NaN) & jKrif) != 0) {
                                throw new AssemblerException("Unrecognized NaN value: ".concat(any2));
                            }
                            if (any2.startsWith("NaN-")) {
                                jKrif ^= Long.MIN_VALUE;
                            }
                            assemblerConstant.type = AssemblerConstant.Type.NAN;
                            assemblerConstant.nanValue = jKrif;
                        } else if (this.chunk.number != null) {
                            assemblerConstant.numberValue = Double.parseDouble(any2);
                            assemblerConstant.type = AssemblerConstant.Type.NUMBER;
                        } else if (any2.contains(".") || any2.contains("E") || any2.contains("e")) {
                            assemblerConstant.numberValue = Double.parseDouble(any2);
                            assemblerConstant.type = AssemblerConstant.Type.FLOAT;
                        } else {
                            assemblerConstant.integerValue = new BigInteger(any2);
                            assemblerConstant.type = AssemblerConstant.Type.INTEGER;
                        }
                    } catch (NumberFormatException unused) {
                        throw new AssemblerException("Unrecognized constant value: ".concat(any2));
                    }
                }
                this.constants.add(assemblerConstant);
                return;
            case Expression.PRECEDENCE_ADD /* 9 */:
                this.lines.add(Integer.valueOf(assembler.getInteger()));
                return;
            case Expression.PRECEDENCE_MUL /* 10 */:
                AssemblerAbsLineInfo assemblerAbsLineInfo = new AssemblerAbsLineInfo();
                assemblerAbsLineInfo.f5pc = assembler.getInteger();
                assemblerAbsLineInfo.line = assembler.getInteger();
                this.abslineinfo.add(assemblerAbsLineInfo);
                return;
            case Expression.PRECEDENCE_UNARY /* 11 */:
                AssemblerLocal assemblerLocal = new AssemblerLocal();
                assemblerLocal.name = assembler.getString();
                assemblerLocal.begin = assembler.getInteger();
                assemblerLocal.end = assembler.getInteger();
                this.locals.add(assemblerLocal);
                return;
            case Expression.PRECEDENCE_POW /* 12 */:
                AssemblerUpvalue assemblerUpvalue = new AssemblerUpvalue();
                assemblerUpvalue.name = assembler.getString();
                assemblerUpvalue.index = assembler.getInteger();
                assemblerUpvalue.instack = assembler.getBoolean();
                this.upvalues.add(assemblerUpvalue);
                return;
            default:
                throw new IllegalStateException("Unhandled directive: ".concat(String.valueOf(directive)));
        }
    }

    /* JADX WARN: Code duplicated, block: B:49:0x0139 A[LOOP:0: B:15:0x0032->B:49:0x0139, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:59:0x0142 A[SYNTHETIC] */
    /* JADX WARN: Type inference fix 'apply assigned field type' failed
    java.lang.UnsupportedOperationException: ArgType.getObject(), call class: class jadx.core.dex.instructions.args.ArgType$UnknownArg
    	at jadx.core.dex.instructions.args.ArgType.getObject(ArgType.java:596)
    	at jadx.core.dex.attributes.nodes.ClassTypeVarsAttr.getTypeVarsMapFor(ClassTypeVarsAttr.java:35)
    	at jadx.core.dex.nodes.utils.TypeUtils.replaceClassGenerics(TypeUtils.java:177)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.insertExplicitUseCast(FixTypesVisitor.java:397)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.tryFieldTypeWithNewCasts(FixTypesVisitor.java:359)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.applyFieldType(FixTypesVisitor.java:309)
    	at jadx.core.dex.visitors.typeinference.FixTypesVisitor.visit(FixTypesVisitor.java:94)
     */
    public void processOp(Assembler assembler, CodeExtract codeExtract, EnumC0015Op enumC0015Op, int i) throws AssemblerException, IOException {
        CodeExtract.Field field;
        int integer;
        if (!this.hasMaxStackSize) {
            throw new AssemblerException("Expected .maxstacksize before code");
        }
        if (i >= 0 && !codeExtract.f15op.check(i)) {
            throw new IllegalStateException("Invalid opcode: " + i);
        }
        int iEncode = i >= 0 ? codeExtract.f15op.encode(i) : 0;
        for (OperandFormat operandFormat : enumC0015Op.operands) {
            switch (C00071.$SwitchMap$unluac$decompile$OperandFormat$Field[operandFormat.field.ordinal()]) {
                case 1:
                    field = codeExtract.f9A;
                    break;
                case 2:
                    field = codeExtract.f11B;
                    break;
                case Expression.PRECEDENCE_COMPARE /* 3 */:
                    field = codeExtract.f13C;
                    break;
                case 4:
                    field = codeExtract.f14k;
                    break;
                case Expression.PRECEDENCE_BXOR /* 5 */:
                    field = codeExtract.f10Ax;
                    break;
                case Expression.PRECEDENCE_BAND /* 6 */:
                    field = codeExtract.f16sJ;
                    break;
                case Expression.PRECEDENCE_SHIFT /* 7 */:
                    field = codeExtract.f12Bx;
                    break;
                case 8:
                    field = codeExtract.sBx;
                    break;
                case Expression.PRECEDENCE_ADD /* 9 */:
                    field = codeExtract.f17x;
                    break;
                default:
                    throw new IllegalStateException("Unhandled field: ".concat(String.valueOf(operandFormat.field)));
            }
            switch (C00071.$SwitchMap$unluac$decompile$OperandFormat$Format[operandFormat.format.ordinal()]) {
                case 1:
                case 2:
                case Expression.PRECEDENCE_COMPARE /* 3 */:
                    integer = assembler.getInteger();
                    if (field.check(integer)) {
                        throw new AssemblerException(revo.nyxo("Operand ", String.valueOf(operandFormat.field), " out of range"));
                    }
                    iEncode |= field.encode(integer);
                    break;
                    break;
                case 4:
                    integer = assembler.getInteger() + (field.max() / 2);
                    if (field.check(integer)) {
                        throw new AssemblerException(revo.nyxo("Operand ", String.valueOf(operandFormat.field), " out of range"));
                    }
                    iEncode |= field.encode(integer);
                    break;
                    break;
                case Expression.PRECEDENCE_BXOR /* 5 */:
                    integer = assembler.getRegister();
                    if (field.check(integer)) {
                        throw new AssemblerException(revo.nyxo("Operand ", String.valueOf(operandFormat.field), " out of range"));
                    }
                    iEncode |= field.encode(integer);
                    break;
                    break;
                case Expression.PRECEDENCE_BAND /* 6 */:
                    Assembler.RKInfo registerK54 = assembler.getRegisterK54();
                    int i2 = registerK54.f4x;
                    integer = registerK54.constant ? this.chunk.version.rkoffset.get().intValue() + i2 : i2;
                    if (field.check(integer)) {
                        throw new AssemblerException(revo.nyxo("Operand ", String.valueOf(operandFormat.field), " out of range"));
                    }
                    iEncode |= field.encode(integer);
                    break;
                    break;
                case Expression.PRECEDENCE_SHIFT /* 7 */:
                    Assembler.RKInfo registerK55 = assembler.getRegisterK54();
                    iEncode |= codeExtract.f14k.encode(registerK55.constant ? 1 : 0);
                    integer = registerK55.f4x;
                    if (field.check(integer)) {
                        throw new AssemblerException(revo.nyxo("Operand ", String.valueOf(operandFormat.field), " out of range"));
                    }
                    iEncode |= field.encode(integer);
                    break;
                    break;
                case 8:
                case Expression.PRECEDENCE_ADD /* 9 */:
                case Expression.PRECEDENCE_MUL /* 10 */:
                    integer = assembler.getConstant();
                    if (field.check(integer)) {
                        throw new AssemblerException(revo.nyxo("Operand ", String.valueOf(operandFormat.field), " out of range"));
                    }
                    iEncode |= field.encode(integer);
                    break;
                    break;
                case Expression.PRECEDENCE_UNARY /* 11 */:
                    integer = assembler.getUpvalue();
                    if (field.check(integer)) {
                        throw new AssemblerException(revo.nyxo("Operand ", String.valueOf(operandFormat.field), " out of range"));
                    }
                    iEncode |= field.encode(integer);
                    break;
                    break;
                case Expression.PRECEDENCE_POW /* 12 */:
                    FunctionFixup functionFixup = new FunctionFixup();
                    functionFixup.code_index = this.code.size();
                    functionFixup.function = assembler.getAny();
                    functionFixup.field = field;
                    this.f_fixup.add(functionFixup);
                    integer = 0;
                    if (field.check(integer)) {
                        throw new AssemblerException(revo.nyxo("Operand ", String.valueOf(operandFormat.field), " out of range"));
                    }
                    iEncode |= field.encode(integer);
                    break;
                    break;
                case Expression.PRECEDENCE_ATOMIC /* 13 */:
                    JumpFixup jumpFixup = new JumpFixup();
                    jumpFixup.code_index = this.code.size();
                    jumpFixup.label = assembler.getAny();
                    jumpFixup.field = field;
                    jumpFixup.negate = false;
                    this.j_fixup.add(jumpFixup);
                    integer = 0;
                    if (field.check(integer)) {
                        throw new AssemblerException(revo.nyxo("Operand ", String.valueOf(operandFormat.field), " out of range"));
                    }
                    iEncode |= field.encode(integer);
                    break;
                    break;
                case 14:
                    JumpFixup jumpFixup2 = new JumpFixup();
                    jumpFixup2.code_index = this.code.size();
                    jumpFixup2.label = assembler.getAny();
                    jumpFixup2.field = field;
                    jumpFixup2.negate = true;
                    this.j_fixup.add(jumpFixup2);
                    integer = 0;
                    if (field.check(integer)) {
                        throw new AssemblerException(revo.nyxo("Operand ", String.valueOf(operandFormat.field), " out of range"));
                    }
                    iEncode |= field.encode(integer);
                    break;
                    break;
                default:
                    throw new IllegalStateException("Unhandled operand format: ".concat(String.valueOf(operandFormat.format)));
            }
        }
        this.code.add(Integer.valueOf(iEncode));
    }
}
