package unluac;

import java.util.HashSet;
import java.util.Set;
import unluac.decompile.EnumC0015Op;
import unluac.decompile.OpcodeMap;
import unluac.decompile.TypeMap;
import unluac.parse.LConstantType;
import unluac.parse.LFunctionType;
import unluac.parse.LHeaderType;
import unluac.parse.LStringType;
import unluac.parse.LUpvalueType;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Version {
    public final Setting<Boolean> allownegativeint;
    public final Setting<Boolean> allowpreceedingsemicolon;
    public final Setting<Boolean> closeinscope;
    public final Setting<CloseSemantics> closesemantics;
    public final Setting<ListLengthMode> constantslengthmode;
    private final EnumC0015Op defaultop;
    public final Setting<String> environmenttable;
    public final Setting<Boolean> extendedrepeatscope;
    public final Setting<EnumC0015Op> fortarget;
    public final Setting<ListLengthMode> functionslengthmode;
    public final Setting<InstructionFormat> instructionformat;
    private final LConstantType lconstanttype;
    private final LFunctionType lfunctiontype;
    private final LHeaderType lheadertype;
    public final Setting<ListLengthMode> locallengthmode;
    private final LStringType lstringtype;
    private final LUpvalueType lupvaluetype;
    private final int major;
    private final int minor;
    private final String name;
    private final OpcodeMap opcodemap;
    public final Setting<Integer> outerblockscopeadjustment;
    private final Set<String> reservedWords;
    public final Setting<Integer> rkoffset;
    public final Setting<EnumC0015Op> tfortarget;
    private final TypeMap typemap;
    public final Setting<UpvalueDeclarationType> upvaluedeclarationtype;
    public final Setting<ListLengthMode> upvaluelengthmode;
    public final Setting<Boolean> usegoto;
    public final Setting<Boolean> useifbreakrewrite;
    public final Setting<Boolean> usenestinglongstrings;
    public final Setting<Boolean> useupvaluecountinheader;
    public final Setting<VarArgType> varargtype;
    public final Setting<WhileFormat> whileformat;

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum CloseSemantics {
        DEFAULT,
        JUMP,
        LUA54
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum FunctionType {
        LUA50,
        LUA51,
        LUA52,
        LUA53,
        LUA54
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum HeaderType {
        LUA50,
        LUA51,
        LUA52,
        LUA53,
        LUA54
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum InstructionFormat {
        LUA50,
        LUA51,
        LUA54
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum ListLengthMode {
        STRICT,
        ALLOW_NEGATIVE,
        IGNORE
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum OpcodeMapType {
        LUA50,
        LUA51,
        LUA52,
        LUA53,
        LUA54
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class Setting<T> {
        private final T value;

        public Setting(T t) {
            this.value = t;
        }

        public T get() {
            return this.value;
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum StringType {
        LUA50,
        LUA53,
        LUA54
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum TypeMapType {
        LUA50,
        LUA52,
        LUA53,
        LUA54
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum UpvalueDeclarationType {
        INLINE,
        HEADER
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum UpvalueType {
        LUA50,
        LUA54
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum VarArgType {
        ARG,
        HYBRID,
        ELLIPSIS
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum WhileFormat {
        TOP_CONDITION,
        BOTTOM_CONDITION
    }

    private Version(Configuration configuration, int i, int i2) {
        HeaderType headerType;
        StringType stringType;
        TypeMapType typeMapType;
        OpcodeMapType opcodeMapType;
        UpvalueType upvalueType;
        FunctionType functionType;
        FunctionType functionType2;
        TypeMapType typeMapType2;
        OpcodeMapType opcodeMapType2;
        this.major = i;
        this.minor = i2;
        this.name = i + "." + i2;
        boolean z = configuration.luaj;
        if (i != 5 || i2 < 0 || i2 > 4) {
            throw new IllegalStateException();
        }
        if (i2 != 0) {
            if (i2 == 1) {
                this.varargtype = new Setting<>(VarArgType.HYBRID);
                Boolean bool = Boolean.FALSE;
                this.useupvaluecountinheader = new Setting<>(bool);
                HeaderType headerType2 = HeaderType.LUA51;
                StringType stringType2 = StringType.LUA50;
                UpvalueType upvalueType2 = UpvalueType.LUA50;
                functionType2 = FunctionType.LUA51;
                typeMapType2 = TypeMapType.LUA50;
                opcodeMapType2 = OpcodeMapType.LUA51;
                this.defaultop = EnumC0015Op.DEFAULT;
                this.instructionformat = new Setting<>(InstructionFormat.LUA51);
                this.outerblockscopeadjustment = new Setting<>(-1);
                this.extendedrepeatscope = new Setting<>(bool);
                this.closeinscope = new Setting<>(Boolean.TRUE);
                this.closesemantics = new Setting<>(CloseSemantics.DEFAULT);
                this.upvaluedeclarationtype = new Setting<>(UpvalueDeclarationType.INLINE);
                this.fortarget = new Setting<>(null);
                this.tfortarget = new Setting<>(EnumC0015Op.TFORLOOP);
                this.whileformat = new Setting<>(WhileFormat.TOP_CONDITION);
                this.allowpreceedingsemicolon = new Setting<>(bool);
                this.usenestinglongstrings = new Setting<>(bool);
                this.environmenttable = new Setting<>(null);
                this.useifbreakrewrite = new Setting<>(bool);
                this.usegoto = new Setting<>(bool);
                this.rkoffset = new Setting<>(256);
                this.allownegativeint = new Setting<>(Boolean.valueOf(z));
                this.constantslengthmode = new Setting<>(z ? ListLengthMode.ALLOW_NEGATIVE : ListLengthMode.STRICT);
                this.functionslengthmode = new Setting<>(z ? ListLengthMode.ALLOW_NEGATIVE : ListLengthMode.STRICT);
                this.locallengthmode = new Setting<>(z ? ListLengthMode.ALLOW_NEGATIVE : ListLengthMode.STRICT);
                this.upvaluelengthmode = new Setting<>(z ? ListLengthMode.ALLOW_NEGATIVE : ListLengthMode.STRICT);
                headerType = headerType2;
                stringType = stringType2;
                upvalueType = upvalueType2;
            } else if (i2 == 2) {
                this.varargtype = new Setting<>(VarArgType.ELLIPSIS);
                Boolean bool2 = Boolean.FALSE;
                this.useupvaluecountinheader = new Setting<>(bool2);
                HeaderType headerType3 = HeaderType.LUA52;
                StringType stringType3 = StringType.LUA50;
                UpvalueType upvalueType3 = UpvalueType.LUA50;
                FunctionType functionType3 = FunctionType.LUA52;
                TypeMapType typeMapType3 = TypeMapType.LUA52;
                OpcodeMapType opcodeMapType3 = OpcodeMapType.LUA52;
                this.defaultop = EnumC0015Op.DEFAULT;
                this.instructionformat = new Setting<>(InstructionFormat.LUA51);
                this.outerblockscopeadjustment = new Setting<>(0);
                this.extendedrepeatscope = new Setting<>(bool2);
                this.closeinscope = new Setting<>(null);
                this.closesemantics = new Setting<>(CloseSemantics.JUMP);
                this.upvaluedeclarationtype = new Setting<>(UpvalueDeclarationType.HEADER);
                this.fortarget = new Setting<>(null);
                this.tfortarget = new Setting<>(EnumC0015Op.TFORCALL);
                this.whileformat = new Setting<>(WhileFormat.TOP_CONDITION);
                Boolean bool3 = Boolean.TRUE;
                this.allowpreceedingsemicolon = new Setting<>(bool3);
                this.usenestinglongstrings = new Setting<>(bool2);
                this.environmenttable = new Setting<>("_ENV");
                this.useifbreakrewrite = new Setting<>(bool3);
                this.usegoto = new Setting<>(bool3);
                this.rkoffset = new Setting<>(256);
                this.allownegativeint = new Setting<>(Boolean.valueOf(z));
                this.constantslengthmode = new Setting<>(z ? ListLengthMode.ALLOW_NEGATIVE : ListLengthMode.STRICT);
                this.functionslengthmode = new Setting<>(z ? ListLengthMode.ALLOW_NEGATIVE : ListLengthMode.STRICT);
                this.locallengthmode = new Setting<>(z ? ListLengthMode.ALLOW_NEGATIVE : ListLengthMode.STRICT);
                this.upvaluelengthmode = new Setting<>(z ? ListLengthMode.ALLOW_NEGATIVE : ListLengthMode.STRICT);
                headerType = headerType3;
                stringType = stringType3;
                upvalueType = upvalueType3;
                functionType = functionType3;
                typeMapType = typeMapType3;
                opcodeMapType = opcodeMapType3;
            } else if (i2 == 3) {
                this.varargtype = new Setting<>(VarArgType.ELLIPSIS);
                Boolean bool4 = Boolean.TRUE;
                this.useupvaluecountinheader = new Setting<>(bool4);
                headerType = HeaderType.LUA53;
                stringType = StringType.LUA53;
                upvalueType = UpvalueType.LUA50;
                functionType2 = FunctionType.LUA53;
                typeMapType2 = TypeMapType.LUA53;
                opcodeMapType2 = OpcodeMapType.LUA53;
                this.defaultop = EnumC0015Op.DEFAULT;
                this.instructionformat = new Setting<>(InstructionFormat.LUA51);
                this.outerblockscopeadjustment = new Setting<>(0);
                Boolean bool5 = Boolean.FALSE;
                this.extendedrepeatscope = new Setting<>(bool5);
                this.closeinscope = new Setting<>(null);
                this.closesemantics = new Setting<>(CloseSemantics.JUMP);
                this.upvaluedeclarationtype = new Setting<>(UpvalueDeclarationType.HEADER);
                this.fortarget = new Setting<>(null);
                this.tfortarget = new Setting<>(EnumC0015Op.TFORCALL);
                this.whileformat = new Setting<>(WhileFormat.TOP_CONDITION);
                this.allowpreceedingsemicolon = new Setting<>(bool4);
                this.usenestinglongstrings = new Setting<>(bool5);
                this.environmenttable = new Setting<>("_ENV");
                this.useifbreakrewrite = new Setting<>(bool4);
                this.usegoto = new Setting<>(bool4);
                this.rkoffset = new Setting<>(256);
                this.allownegativeint = new Setting<>(bool4);
                ListLengthMode listLengthMode = ListLengthMode.STRICT;
                this.constantslengthmode = new Setting<>(listLengthMode);
                this.functionslengthmode = new Setting<>(listLengthMode);
                this.locallengthmode = new Setting<>(listLengthMode);
                this.upvaluelengthmode = new Setting<>(listLengthMode);
            } else {
                if (i2 != 4) {
                    throw new IllegalStateException();
                }
                this.varargtype = new Setting<>(VarArgType.ELLIPSIS);
                Boolean bool6 = Boolean.TRUE;
                this.useupvaluecountinheader = new Setting<>(bool6);
                headerType = HeaderType.LUA54;
                stringType = StringType.LUA54;
                upvalueType = UpvalueType.LUA54;
                functionType = FunctionType.LUA54;
                typeMapType = TypeMapType.LUA54;
                opcodeMapType = OpcodeMapType.LUA54;
                this.defaultop = EnumC0015Op.DEFAULT54;
                this.instructionformat = new Setting<>(InstructionFormat.LUA54);
                this.outerblockscopeadjustment = new Setting<>(0);
                Boolean bool7 = Boolean.FALSE;
                this.extendedrepeatscope = new Setting<>(bool7);
                this.closeinscope = new Setting<>(bool7);
                this.closesemantics = new Setting<>(CloseSemantics.LUA54);
                this.upvaluedeclarationtype = new Setting<>(UpvalueDeclarationType.HEADER);
                this.fortarget = new Setting<>(null);
                this.tfortarget = new Setting<>(null);
                this.whileformat = new Setting<>(WhileFormat.TOP_CONDITION);
                this.allowpreceedingsemicolon = new Setting<>(bool6);
                this.usenestinglongstrings = new Setting<>(bool7);
                this.environmenttable = new Setting<>("_ENV");
                this.useifbreakrewrite = new Setting<>(bool6);
                this.usegoto = new Setting<>(bool6);
                this.rkoffset = new Setting<>(null);
                this.allownegativeint = new Setting<>(bool6);
                ListLengthMode listLengthMode2 = ListLengthMode.STRICT;
                this.constantslengthmode = new Setting<>(listLengthMode2);
                this.functionslengthmode = new Setting<>(listLengthMode2);
                this.locallengthmode = new Setting<>(listLengthMode2);
                this.upvaluelengthmode = new Setting<>(ListLengthMode.IGNORE);
            }
            functionType = functionType2;
            typeMapType = typeMapType2;
            opcodeMapType = opcodeMapType2;
        } else {
            this.varargtype = new Setting<>(VarArgType.ARG);
            Boolean bool8 = Boolean.FALSE;
            this.useupvaluecountinheader = new Setting<>(bool8);
            headerType = HeaderType.LUA50;
            stringType = StringType.LUA50;
            UpvalueType upvalueType4 = UpvalueType.LUA50;
            FunctionType functionType4 = FunctionType.LUA50;
            typeMapType = TypeMapType.LUA50;
            opcodeMapType = OpcodeMapType.LUA50;
            this.defaultop = EnumC0015Op.DEFAULT;
            this.instructionformat = new Setting<>(InstructionFormat.LUA50);
            this.outerblockscopeadjustment = new Setting<>(-1);
            Boolean bool9 = Boolean.TRUE;
            this.extendedrepeatscope = new Setting<>(bool9);
            this.closeinscope = new Setting<>(bool9);
            this.closesemantics = new Setting<>(CloseSemantics.DEFAULT);
            this.upvaluedeclarationtype = new Setting<>(UpvalueDeclarationType.INLINE);
            this.fortarget = new Setting<>(EnumC0015Op.FORLOOP);
            this.tfortarget = new Setting<>(null);
            this.whileformat = new Setting<>(WhileFormat.BOTTOM_CONDITION);
            this.allowpreceedingsemicolon = new Setting<>(bool8);
            this.usenestinglongstrings = new Setting<>(bool9);
            this.environmenttable = new Setting<>(null);
            this.useifbreakrewrite = new Setting<>(bool8);
            this.usegoto = new Setting<>(bool8);
            this.rkoffset = new Setting<>(250);
            this.allownegativeint = new Setting<>(bool8);
            ListLengthMode listLengthMode3 = ListLengthMode.STRICT;
            this.constantslengthmode = new Setting<>(listLengthMode3);
            this.functionslengthmode = new Setting<>(listLengthMode3);
            this.locallengthmode = new Setting<>(listLengthMode3);
            this.upvaluelengthmode = new Setting<>(listLengthMode3);
            upvalueType = upvalueType4;
            functionType = functionType4;
        }
        HashSet hashSet = new HashSet();
        this.reservedWords = hashSet;
        hashSet.add("and");
        hashSet.add("break");
        hashSet.add("do");
        hashSet.add("else");
        hashSet.add("elseif");
        hashSet.add("end");
        hashSet.add("false");
        hashSet.add("for");
        hashSet.add("function");
        hashSet.add("if");
        hashSet.add("in");
        hashSet.add("local");
        hashSet.add("nil");
        hashSet.add("not");
        hashSet.add("or");
        hashSet.add("repeat");
        hashSet.add("return");
        hashSet.add("then");
        hashSet.add("true");
        hashSet.add("until");
        hashSet.add("while");
        if (this.usegoto.get().booleanValue()) {
            hashSet.add("goto");
        }
        this.lheadertype = LHeaderType.get(headerType);
        this.lstringtype = LStringType.get(stringType);
        this.lconstanttype = new LConstantType();
        this.lupvaluetype = LUpvalueType.get(upvalueType);
        this.lfunctiontype = LFunctionType.get(functionType);
        this.typemap = new TypeMap(typeMapType);
        this.opcodemap = new OpcodeMap(opcodeMapType);
    }

    public static Version getVersion(Configuration configuration, int i, int i2) {
        return new Version(configuration, i, i2);
    }

    public EnumC0015Op getDefaultOp() {
        return this.defaultop;
    }

    public LConstantType getLConstantType() {
        return this.lconstanttype;
    }

    public LFunctionType getLFunctionType() {
        return this.lfunctiontype;
    }

    public LHeaderType getLHeaderType() {
        return this.lheadertype;
    }

    public LStringType getLStringType() {
        return this.lstringtype;
    }

    public LUpvalueType getLUpvalueType() {
        return this.lupvaluetype;
    }

    public String getName() {
        return this.name;
    }

    public OpcodeMap getOpcodeMap() {
        return this.opcodemap;
    }

    public TypeMap getTypeMap() {
        return this.typemap;
    }

    public int getVersionMajor() {
        return this.major;
    }

    public int getVersionMinor() {
        return this.minor;
    }

    public boolean isEnvironmentTable(String str) {
        String str2 = this.environmenttable.get();
        if (str2 != null) {
            return str.equals(str2);
        }
        return false;
    }

    public boolean isReserved(String str) {
        return this.reservedWords.contains(str);
    }
}
