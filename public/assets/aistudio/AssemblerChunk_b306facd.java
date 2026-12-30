package unluac.assemble;

import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import p000r.revo;
import unluac.Version;
import unluac.decompile.CodeExtract;
import unluac.decompile.EnumC0015Op;
import unluac.decompile.Type;
import unluac.decompile.TypeMap;
import unluac.decompile.expression.Expression;
import unluac.parse.BHeader;
import unluac.parse.BInteger;
import unluac.parse.BIntegerType;
import unluac.parse.LAbsLineInfo;
import unluac.parse.LAbsLineInfoType;
import unluac.parse.LBoolean;
import unluac.parse.LBooleanType;
import unluac.parse.LConstantType;
import unluac.parse.LFunction;
import unluac.parse.LFunctionType;
import unluac.parse.LHeader;
import unluac.parse.LLocal;
import unluac.parse.LLocalType;
import unluac.parse.LNil;
import unluac.parse.LNumberType;
import unluac.parse.LObject;
import unluac.parse.LString;
import unluac.parse.LStringType;
import unluac.parse.LUpvalue;
import unluac.parse.LUpvalueType;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class AssemblerChunk {
    public int a_size;
    public int b_size;
    public int c_size;
    public LHeader.LEndianness endianness;
    public int format;
    public int instruction_size;
    public int int_size;
    public BIntegerType integer;
    public LNumberType lfloat;
    public LNumberType linteger;
    public LNumberType number;
    public boolean number_integral;
    public int number_size;
    public int op_size;
    public BIntegerType sizeT;
    public int size_t_size;
    public Map<Integer, EnumC0015Op> useropmap;
    public Map<Integer, Type> usertypemap;
    public Version version;
    public final Set<Directive> processed_directives = new HashSet();
    public AssemblerFunction main = null;
    public AssemblerFunction current = null;
    public CodeExtract extract = null;

    /* JADX INFO: renamed from: unluac.assemble.AssemblerChunk$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00061 {
        static final /* synthetic */ int[] $SwitchMap$unluac$assemble$AssemblerConstant$Type;
        static final /* synthetic */ int[] $SwitchMap$unluac$assemble$Directive;

        static {
            int[] iArr = new int[AssemblerConstant.Type.values().length];
            $SwitchMap$unluac$assemble$AssemblerConstant$Type = iArr;
            try {
                iArr[AssemblerConstant.Type.NIL.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$assemble$AssemblerConstant$Type[AssemblerConstant.Type.BOOLEAN.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$assemble$AssemblerConstant$Type[AssemblerConstant.Type.NUMBER.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$assemble$AssemblerConstant$Type[AssemblerConstant.Type.INTEGER.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$assemble$AssemblerConstant$Type[AssemblerConstant.Type.FLOAT.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$unluac$assemble$AssemblerConstant$Type[AssemblerConstant.Type.STRING.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$unluac$assemble$AssemblerConstant$Type[AssemblerConstant.Type.LONGSTRING.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$unluac$assemble$AssemblerConstant$Type[AssemblerConstant.Type.NAN.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            int[] iArr2 = new int[Directive.values().length];
            $SwitchMap$unluac$assemble$Directive = iArr2;
            try {
                iArr2[Directive.FORMAT.ordinal()] = 1;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.ENDIANNESS.ordinal()] = 2;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.INT_SIZE.ordinal()] = 3;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SIZE_T_SIZE.ordinal()] = 4;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.INSTRUCTION_SIZE.ordinal()] = 5;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SIZE_OP.ordinal()] = 6;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SIZE_A.ordinal()] = 7;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SIZE_B.ordinal()] = 8;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.SIZE_C.ordinal()] = 9;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.NUMBER_FORMAT.ordinal()] = 10;
            } catch (NoSuchFieldError unused18) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.INTEGER_FORMAT.ordinal()] = 11;
            } catch (NoSuchFieldError unused19) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.FLOAT_FORMAT.ordinal()] = 12;
            } catch (NoSuchFieldError unused20) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.TYPE.ordinal()] = 13;
            } catch (NoSuchFieldError unused21) {
            }
            try {
                $SwitchMap$unluac$assemble$Directive[Directive.f6OP.ordinal()] = 14;
            } catch (NoSuchFieldError unused22) {
            }
        }
    }

    public AssemblerChunk(Version version) {
        this.version = version;
    }

    private LFunction convert_function(BHeader bHeader, AssemblerFunction assemblerFunction) {
        LObject lObjectCreate;
        int[] iArr = new int[assemblerFunction.code.size()];
        Iterator<Integer> it = assemblerFunction.code.iterator();
        int i = 0;
        int i2 = 0;
        while (it.hasNext()) {
            iArr[i2] = it.next().intValue();
            i2++;
        }
        int[] iArr2 = new int[assemblerFunction.lines.size()];
        Iterator<Integer> it2 = assemblerFunction.lines.iterator();
        int i3 = 0;
        while (it2.hasNext()) {
            iArr2[i3] = it2.next().intValue();
            i3++;
        }
        LAbsLineInfo[] lAbsLineInfoArr = new LAbsLineInfo[assemblerFunction.abslineinfo.size()];
        int i4 = 0;
        for (AssemblerAbsLineInfo assemblerAbsLineInfo : assemblerFunction.abslineinfo) {
            lAbsLineInfoArr[i4] = new LAbsLineInfo(assemblerAbsLineInfo.f5pc, assemblerAbsLineInfo.line);
            i4++;
        }
        LLocal[] lLocalArr = new LLocal[assemblerFunction.locals.size()];
        int i5 = 0;
        for (AssemblerLocal assemblerLocal : assemblerFunction.locals) {
            lLocalArr[i5] = new LLocal(convert_string(bHeader, assemblerLocal.name), new BInteger(assemblerLocal.begin), new BInteger(assemblerLocal.end));
            i5++;
        }
        LObject[] lObjectArr = new LObject[assemblerFunction.constants.size()];
        int i6 = 0;
        for (AssemblerConstant assemblerConstant : assemblerFunction.constants) {
            switch (C00061.$SwitchMap$unluac$assemble$AssemblerConstant$Type[assemblerConstant.type.ordinal()]) {
                case 1:
                    lObjectCreate = LNil.NIL;
                    break;
                case 2:
                    lObjectCreate = assemblerConstant.booleanValue ? LBoolean.LTRUE : LBoolean.LFALSE;
                    break;
                case Expression.PRECEDENCE_COMPARE /* 3 */:
                    lObjectCreate = bHeader.number.create(assemblerConstant.numberValue);
                    break;
                case 4:
                    lObjectCreate = bHeader.linteger.create(assemblerConstant.integerValue);
                    break;
                case Expression.PRECEDENCE_BXOR /* 5 */:
                    lObjectCreate = bHeader.lfloat.create(assemblerConstant.numberValue);
                    break;
                case Expression.PRECEDENCE_BAND /* 6 */:
                    lObjectCreate = convert_string(bHeader, assemblerConstant.stringValue);
                    break;
                case Expression.PRECEDENCE_SHIFT /* 7 */:
                    lObjectCreate = convert_long_string(bHeader, assemblerConstant.stringValue);
                    break;
                case 8:
                    LNumberType lNumberType = bHeader.number;
                    lObjectCreate = lNumberType != null ? lNumberType.createNaN(assemblerConstant.nanValue) : bHeader.lfloat.createNaN(assemblerConstant.nanValue);
                    break;
                default:
                    throw new IllegalStateException();
            }
            lObjectArr[i6] = lObjectCreate;
            i6++;
        }
        LUpvalue[] lUpvalueArr = new LUpvalue[assemblerFunction.upvalues.size()];
        int i7 = 0;
        for (AssemblerUpvalue assemblerUpvalue : assemblerFunction.upvalues) {
            LUpvalue lUpvalue = new LUpvalue();
            lUpvalue.bname = convert_string(bHeader, assemblerUpvalue.name);
            lUpvalue.idx = assemblerUpvalue.index;
            lUpvalue.instack = assemblerUpvalue.instack;
            lUpvalueArr[i7] = lUpvalue;
            i7++;
        }
        LFunction[] lFunctionArr = new LFunction[assemblerFunction.children.size()];
        Iterator<AssemblerFunction> it3 = assemblerFunction.children.iterator();
        while (it3.hasNext()) {
            lFunctionArr[i] = convert_function(bHeader, it3.next());
            i++;
        }
        return new LFunction(bHeader, convert_string(bHeader, assemblerFunction.source), assemblerFunction.linedefined, assemblerFunction.lastlinedefined, iArr, iArr2, lAbsLineInfoArr, lLocalArr, lObjectArr, lUpvalueArr, lFunctionArr, assemblerFunction.maxStackSize, assemblerFunction.upvalues.size(), assemblerFunction.numParams, assemblerFunction.vararg);
    }

    private LString convert_long_string(BHeader bHeader, String str) {
        return new LString(str, (char) 0, true);
    }

    private LString convert_string(BHeader bHeader, String str) {
        return str == null ? LString.NULL : new LString(str, (char) 0);
    }

    public void fixup() throws AssemblerException {
        this.main.fixup(getCodeExtract());
    }

    public CodeExtract getCodeExtract() {
        if (this.extract == null) {
            this.extract = new CodeExtract(this.version, this.op_size, this.a_size, this.b_size, this.c_size);
        }
        return this.extract;
    }

    public void processFunctionDirective(Assembler assembler, Directive directive) throws AssemblerException, IOException {
        AssemblerFunction assemblerFunction = this.current;
        if (assemblerFunction == null) {
            throw new AssemblerException("Misplaced function directive before declaration of any function");
        }
        assemblerFunction.processFunctionDirective(assembler, directive);
    }

    public void processHeaderDirective(Assembler assembler, Directive directive) throws AssemblerException, IOException {
        if (!directive.repeatable && this.processed_directives.contains(directive)) {
            throw new AssemblerException(revo.nyxo("Duplicate ", directive.name(), " directive"));
        }
        this.processed_directives.add(directive);
        switch (C00061.$SwitchMap$unluac$assemble$Directive[directive.ordinal()]) {
            case 1:
                this.format = assembler.getInteger();
                return;
            case 2:
                String name = assembler.getName();
                name.getClass();
                if (name.equals("LITTLE")) {
                    this.endianness = LHeader.LEndianness.LITTLE;
                    return;
                } else {
                    if (!name.equals("BIG")) {
                        throw new AssemblerException(revo.nyxo("Unknown endianness \"", name, "\""));
                    }
                    this.endianness = LHeader.LEndianness.BIG;
                    return;
                }
            case Expression.PRECEDENCE_COMPARE /* 3 */:
                int integer = assembler.getInteger();
                this.int_size = integer;
                this.integer = BIntegerType.create50Type(true, integer, this.version.allownegativeint.get().booleanValue());
                return;
            case 4:
                int integer2 = assembler.getInteger();
                this.size_t_size = integer2;
                this.sizeT = BIntegerType.create50Type(false, integer2, false);
                return;
            case Expression.PRECEDENCE_BXOR /* 5 */:
                this.instruction_size = assembler.getInteger();
                return;
            case Expression.PRECEDENCE_BAND /* 6 */:
                this.op_size = assembler.getInteger();
                return;
            case Expression.PRECEDENCE_SHIFT /* 7 */:
                this.a_size = assembler.getInteger();
                return;
            case 8:
                this.b_size = assembler.getInteger();
                return;
            case Expression.PRECEDENCE_ADD /* 9 */:
                this.c_size = assembler.getInteger();
                return;
            case Expression.PRECEDENCE_MUL /* 10 */:
                String name2 = assembler.getName();
                name2.getClass();
                if (name2.equals("float")) {
                    this.number_integral = false;
                } else {
                    if (!name2.equals("integer")) {
                        throw new AssemblerException(revo.nyxo("Unknown number_format \"", name2, "\""));
                    }
                    this.number_integral = true;
                }
                int integer3 = assembler.getInteger();
                this.number_size = integer3;
                this.number = new LNumberType(integer3, this.number_integral, LNumberType.NumberMode.MODE_NUMBER);
                return;
            case Expression.PRECEDENCE_UNARY /* 11 */:
                this.linteger = new LNumberType(assembler.getInteger(), true, LNumberType.NumberMode.MODE_INTEGER);
                return;
            case Expression.PRECEDENCE_POW /* 12 */:
                this.lfloat = new LNumberType(assembler.getInteger(), false, LNumberType.NumberMode.MODE_FLOAT);
                return;
            case Expression.PRECEDENCE_ATOMIC /* 13 */:
                if (this.usertypemap == null) {
                    this.usertypemap = new HashMap();
                }
                int integer4 = assembler.getInteger();
                String name3 = assembler.getName();
                Type type = Type.get(name3);
                if (type == null) {
                    throw new AssemblerException(revo.nyxo("Unknown type name \"", name3, "\""));
                }
                this.usertypemap.put(Integer.valueOf(integer4), type);
                return;
            case 14:
                if (this.useropmap == null) {
                    this.useropmap = new HashMap();
                }
                int integer5 = assembler.getInteger();
                String name4 = assembler.getName();
                EnumC0015Op enumC0015Op = this.version.getOpcodeMap().get(name4);
                if (enumC0015Op == null) {
                    throw new AssemblerException(revo.nyxo("Unknown op name \"", name4, "\""));
                }
                this.useropmap.put(Integer.valueOf(integer5), enumC0015Op);
                return;
            default:
                throw new IllegalStateException("Unhandled directive: ".concat(String.valueOf(directive)));
        }
    }

    public void processNewFunction(Assembler assembler) throws AssemblerException, IOException {
        String name = assembler.getName();
        String[] strArrSplit = name.split("/");
        AssemblerFunction assemblerFunction = this.main;
        if (assemblerFunction != null) {
            if (strArrSplit.length == 1 || !strArrSplit[0].equals(assemblerFunction.name)) {
                throw new AssemblerException(revo.nyxo("Function \"", name, "\" isn't contained in the main function"));
            }
            this.current = this.main.getInnerParent(strArrSplit, 1).addChild(strArrSplit[strArrSplit.length - 1]);
            return;
        }
        if (strArrSplit.length != 1) {
            throw new AssemblerException("First (main) function declaration must not have a \"/\" in the name");
        }
        AssemblerFunction assemblerFunction2 = new AssemblerFunction(this, null, name);
        this.main = assemblerFunction2;
        this.current = assemblerFunction2;
    }

    public void processOp(Assembler assembler, EnumC0015Op enumC0015Op, int i) throws AssemblerException, IOException {
        AssemblerFunction assemblerFunction = this.current;
        if (assemblerFunction == null) {
            throw new AssemblerException("Misplaced code before declaration of any function");
        }
        assemblerFunction.processOp(assembler, getCodeExtract(), enumC0015Op, i);
    }

    public void write(OutputStream outputStream) throws IOException {
        LBooleanType lBooleanType = new LBooleanType();
        LStringType lStringType = this.version.getLStringType();
        LConstantType lConstantType = this.version.getLConstantType();
        LAbsLineInfoType lAbsLineInfoType = new LAbsLineInfoType();
        LLocalType lLocalType = new LLocalType();
        LUpvalueType lUpvalueType = this.version.getLUpvalueType();
        LFunctionType lFunctionType = this.version.getLFunctionType();
        CodeExtract codeExtract = getCodeExtract();
        if (this.integer == null) {
            BIntegerType bIntegerTypeCreate54 = BIntegerType.create54();
            this.integer = bIntegerTypeCreate54;
            this.sizeT = bIntegerTypeCreate54;
        }
        Map<Integer, Type> map = this.usertypemap;
        TypeMap typeMap = map != null ? new TypeMap(map) : this.version.getTypeMap();
        LHeader lHeader = new LHeader(this.format, this.endianness, this.integer, this.sizeT, lBooleanType, this.number, this.linteger, this.lfloat, lStringType, lConstantType, lAbsLineInfoType, lLocalType, lUpvalueType, lFunctionType, codeExtract);
        new BHeader(this.version, lHeader, typeMap, convert_function(new BHeader(this.version, lHeader, typeMap), this.main)).write(outputStream);
    }
}
