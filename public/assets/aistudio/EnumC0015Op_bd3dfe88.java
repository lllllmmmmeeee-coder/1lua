package unluac.decompile;

import com.chaquo.python.internal.Common;
import unluac.Version;
import unluac.decompile.expression.Expression;
import unluac.parse.LFloatNumber;
import unluac.parse.LFunction;
import unluac.test.TestFile;

/* JADX WARN: Enum visitor error
jadx.core.utils.exceptions.JadxRuntimeException: Init of enum field 'MOVE' uses external variables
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
/* JADX INFO: renamed from: unluac.decompile.Op */
/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final class EnumC0015Op {
    private static final /* synthetic */ EnumC0015Op[] $VALUES;
    public static final EnumC0015Op ADD;
    public static final EnumC0015Op ADD54;
    public static final EnumC0015Op ADDI;
    public static final EnumC0015Op ADDK;
    public static final EnumC0015Op BAND;
    public static final EnumC0015Op BAND54;
    public static final EnumC0015Op BANDK;
    public static final EnumC0015Op BNOT;
    public static final EnumC0015Op BOR;
    public static final EnumC0015Op BOR54;
    public static final EnumC0015Op BORK;
    public static final EnumC0015Op BXOR;
    public static final EnumC0015Op BXOR54;
    public static final EnumC0015Op BXORK;
    public static final EnumC0015Op CALL;
    public static final EnumC0015Op CLOSE;
    public static final EnumC0015Op CLOSURE;
    public static final EnumC0015Op CONCAT;
    public static final EnumC0015Op CONCAT54;
    public static final EnumC0015Op DEFAULT;
    public static final EnumC0015Op DEFAULT54;
    public static final EnumC0015Op DIV;
    public static final EnumC0015Op DIV54;
    public static final EnumC0015Op DIVK;

    /* JADX INFO: renamed from: EQ */
    public static final EnumC0015Op f22EQ;
    public static final EnumC0015Op EQ54;
    public static final EnumC0015Op EQI;
    public static final EnumC0015Op EQK;
    public static final EnumC0015Op EXTRAARG;
    public static final EnumC0015Op EXTRABYTE;
    public static final EnumC0015Op FORLOOP;
    public static final EnumC0015Op FORLOOP54;
    public static final EnumC0015Op FORPREP;
    public static final EnumC0015Op FORPREP54;
    public static final EnumC0015Op GEI;
    public static final EnumC0015Op GETFIELD;
    public static final EnumC0015Op GETGLOBAL;
    public static final EnumC0015Op GETI;
    public static final EnumC0015Op GETTABLE;
    public static final EnumC0015Op GETTABLE54;
    public static final EnumC0015Op GETTABUP;
    public static final EnumC0015Op GETTABUP54;
    public static final EnumC0015Op GETUPVAL;
    public static final EnumC0015Op GTI;
    public static final EnumC0015Op IDIV;
    public static final EnumC0015Op IDIV54;
    public static final EnumC0015Op IDIVK;
    public static final EnumC0015Op JMP;
    public static final EnumC0015Op JMP52;
    public static final EnumC0015Op JMP54;

    /* JADX INFO: renamed from: LE */
    public static final EnumC0015Op f23LE;
    public static final EnumC0015Op LE54;
    public static final EnumC0015Op LEI;
    public static final EnumC0015Op LEN;
    public static final EnumC0015Op LFALSESKIP;
    public static final EnumC0015Op LOADBOOL;
    public static final EnumC0015Op LOADF;
    public static final EnumC0015Op LOADFALSE;
    public static final EnumC0015Op LOADI;
    public static final EnumC0015Op LOADK;
    public static final EnumC0015Op LOADKX;
    public static final EnumC0015Op LOADNIL;
    public static final EnumC0015Op LOADNIL52;
    public static final EnumC0015Op LOADTRUE;

    /* JADX INFO: renamed from: LT */
    public static final EnumC0015Op f24LT;
    public static final EnumC0015Op LT54;
    public static final EnumC0015Op LTI;
    public static final EnumC0015Op MMBIN;
    public static final EnumC0015Op MMBINI;
    public static final EnumC0015Op MMBINK;
    public static final EnumC0015Op MOD;
    public static final EnumC0015Op MOD54;
    public static final EnumC0015Op MODK;
    public static final EnumC0015Op MOVE;
    public static final EnumC0015Op MUL;
    public static final EnumC0015Op MUL54;
    public static final EnumC0015Op MULK;
    public static final EnumC0015Op NEWTABLE;
    public static final EnumC0015Op NEWTABLE50;
    public static final EnumC0015Op NEWTABLE54;
    public static final EnumC0015Op NOT;
    public static final EnumC0015Op POW;
    public static final EnumC0015Op POW54;
    public static final EnumC0015Op POWK;
    public static final EnumC0015Op RETURN;
    public static final EnumC0015Op RETURN0;
    public static final EnumC0015Op RETURN1;
    public static final EnumC0015Op RETURN54;
    public static final EnumC0015Op SELF;
    public static final EnumC0015Op SELF54;
    public static final EnumC0015Op SETFIELD;
    public static final EnumC0015Op SETGLOBAL;
    public static final EnumC0015Op SETI;
    public static final EnumC0015Op SETLIST;
    public static final EnumC0015Op SETLIST50;
    public static final EnumC0015Op SETLIST52;
    public static final EnumC0015Op SETLIST54;
    public static final EnumC0015Op SETLISTO;
    public static final EnumC0015Op SETTABLE;
    public static final EnumC0015Op SETTABLE54;
    public static final EnumC0015Op SETTABUP;
    public static final EnumC0015Op SETTABUP54;
    public static final EnumC0015Op SETUPVAL;
    public static final EnumC0015Op SHL;
    public static final EnumC0015Op SHL54;
    public static final EnumC0015Op SHLI;
    public static final EnumC0015Op SHR;
    public static final EnumC0015Op SHR54;
    public static final EnumC0015Op SHRI;
    public static final EnumC0015Op SUB;
    public static final EnumC0015Op SUB54;
    public static final EnumC0015Op SUBK;
    public static final EnumC0015Op TAILCALL;
    public static final EnumC0015Op TAILCALL54;
    public static final EnumC0015Op TBC;
    public static final EnumC0015Op TEST;
    public static final EnumC0015Op TEST50;
    public static final EnumC0015Op TEST54;
    public static final EnumC0015Op TESTSET;
    public static final EnumC0015Op TESTSET54;
    public static final EnumC0015Op TFORCALL;
    public static final EnumC0015Op TFORCALL54;
    public static final EnumC0015Op TFORLOOP;
    public static final EnumC0015Op TFORLOOP52;
    public static final EnumC0015Op TFORLOOP54;
    public static final EnumC0015Op TFORPREP;
    public static final EnumC0015Op TFORPREP54;
    public static final EnumC0015Op UNM;
    public static final EnumC0015Op VARARG;
    public static final EnumC0015Op VARARG54;
    public static final EnumC0015Op VARARGPREP;
    public final String name;
    public final OperandFormat[] operands;
    public final int versions;

    /* JADX INFO: renamed from: unluac.decompile.Op$1, reason: invalid class name */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$Op;
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$OperandFormat$Field;
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$OperandFormat$Format;

        static {
            int[] iArr = new int[OperandFormat.Format.values().length];
            $SwitchMap$unluac$decompile$OperandFormat$Format = iArr;
            try {
                iArr[OperandFormat.Format.IMMEDIATE_INTEGER.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.IMMEDIATE_FLOAT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.RAW.ordinal()] = 3;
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
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.UPVALUE.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.REGISTER_K.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.REGISTER_K54.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.CONSTANT.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.CONSTANT_INTEGER.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$unluac$decompile$OperandFormat$Format[OperandFormat.Format.CONSTANT_STRING.ordinal()] = 11;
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
            int[] iArr3 = new int[EnumC0015Op.values().length];
            $SwitchMap$unluac$decompile$Op = iArr3;
            try {
                iArr3[EnumC0015Op.FORPREP54.ordinal()] = 1;
            } catch (NoSuchFieldError unused24) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORPREP54.ordinal()] = 2;
            } catch (NoSuchFieldError unused25) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORLOOP54.ordinal()] = 3;
            } catch (NoSuchFieldError unused26) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORLOOP54.ordinal()] = 4;
            } catch (NoSuchFieldError unused27) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP.ordinal()] = 5;
            } catch (NoSuchFieldError unused28) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORLOOP.ordinal()] = 6;
            } catch (NoSuchFieldError unused29) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORPREP.ordinal()] = 7;
            } catch (NoSuchFieldError unused30) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP52.ordinal()] = 8;
            } catch (NoSuchFieldError unused31) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORLOOP52.ordinal()] = 9;
            } catch (NoSuchFieldError unused32) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORPREP.ordinal()] = 10;
            } catch (NoSuchFieldError unused33) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP54.ordinal()] = 11;
            } catch (NoSuchFieldError unused34) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MOVE.ordinal()] = 12;
            } catch (NoSuchFieldError unused35) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADI.ordinal()] = 13;
            } catch (NoSuchFieldError unused36) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADF.ordinal()] = 14;
            } catch (NoSuchFieldError unused37) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADK.ordinal()] = 15;
            } catch (NoSuchFieldError unused38) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADKX.ordinal()] = 16;
            } catch (NoSuchFieldError unused39) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADBOOL.ordinal()] = 17;
            } catch (NoSuchFieldError unused40) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADFALSE.ordinal()] = 18;
            } catch (NoSuchFieldError unused41) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LFALSESKIP.ordinal()] = 19;
            } catch (NoSuchFieldError unused42) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADTRUE.ordinal()] = 20;
            } catch (NoSuchFieldError unused43) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETUPVAL.ordinal()] = 21;
            } catch (NoSuchFieldError unused44) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABUP.ordinal()] = 22;
            } catch (NoSuchFieldError unused45) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABUP54.ordinal()] = 23;
            } catch (NoSuchFieldError unused46) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETGLOBAL.ordinal()] = 24;
            } catch (NoSuchFieldError unused47) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABLE.ordinal()] = 25;
            } catch (NoSuchFieldError unused48) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABLE54.ordinal()] = 26;
            } catch (NoSuchFieldError unused49) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETI.ordinal()] = 27;
            } catch (NoSuchFieldError unused50) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETFIELD.ordinal()] = 28;
            } catch (NoSuchFieldError unused51) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE50.ordinal()] = 29;
            } catch (NoSuchFieldError unused52) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE.ordinal()] = 30;
            } catch (NoSuchFieldError unused53) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE54.ordinal()] = 31;
            } catch (NoSuchFieldError unused54) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADD.ordinal()] = 32;
            } catch (NoSuchFieldError unused55) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SUB.ordinal()] = 33;
            } catch (NoSuchFieldError unused56) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MUL.ordinal()] = 34;
            } catch (NoSuchFieldError unused57) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DIV.ordinal()] = 35;
            } catch (NoSuchFieldError unused58) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.IDIV.ordinal()] = 36;
            } catch (NoSuchFieldError unused59) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MOD.ordinal()] = 37;
            } catch (NoSuchFieldError unused60) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.POW.ordinal()] = 38;
            } catch (NoSuchFieldError unused61) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BAND.ordinal()] = 39;
            } catch (NoSuchFieldError unused62) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BOR.ordinal()] = 40;
            } catch (NoSuchFieldError unused63) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BXOR.ordinal()] = 41;
            } catch (NoSuchFieldError unused64) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHL.ordinal()] = 42;
            } catch (NoSuchFieldError unused65) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHR.ordinal()] = 43;
            } catch (NoSuchFieldError unused66) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADD54.ordinal()] = 44;
            } catch (NoSuchFieldError unused67) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SUB54.ordinal()] = 45;
            } catch (NoSuchFieldError unused68) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MUL54.ordinal()] = 46;
            } catch (NoSuchFieldError unused69) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DIV54.ordinal()] = 47;
            } catch (NoSuchFieldError unused70) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.IDIV54.ordinal()] = 48;
            } catch (NoSuchFieldError unused71) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MOD54.ordinal()] = 49;
            } catch (NoSuchFieldError unused72) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.POW54.ordinal()] = 50;
            } catch (NoSuchFieldError unused73) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BAND54.ordinal()] = 51;
            } catch (NoSuchFieldError unused74) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BOR54.ordinal()] = 52;
            } catch (NoSuchFieldError unused75) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BXOR54.ordinal()] = 53;
            } catch (NoSuchFieldError unused76) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHL54.ordinal()] = 54;
            } catch (NoSuchFieldError unused77) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHR54.ordinal()] = 55;
            } catch (NoSuchFieldError unused78) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADDK.ordinal()] = 56;
            } catch (NoSuchFieldError unused79) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SUBK.ordinal()] = 57;
            } catch (NoSuchFieldError unused80) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MULK.ordinal()] = 58;
            } catch (NoSuchFieldError unused81) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DIVK.ordinal()] = 59;
            } catch (NoSuchFieldError unused82) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.IDIVK.ordinal()] = 60;
            } catch (NoSuchFieldError unused83) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MODK.ordinal()] = 61;
            } catch (NoSuchFieldError unused84) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.POWK.ordinal()] = 62;
            } catch (NoSuchFieldError unused85) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BANDK.ordinal()] = 63;
            } catch (NoSuchFieldError unused86) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BORK.ordinal()] = 64;
            } catch (NoSuchFieldError unused87) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BXORK.ordinal()] = 65;
            } catch (NoSuchFieldError unused88) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADDI.ordinal()] = 66;
            } catch (NoSuchFieldError unused89) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHLI.ordinal()] = 67;
            } catch (NoSuchFieldError unused90) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHRI.ordinal()] = 68;
            } catch (NoSuchFieldError unused91) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.UNM.ordinal()] = 69;
            } catch (NoSuchFieldError unused92) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NOT.ordinal()] = 70;
            } catch (NoSuchFieldError unused93) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LEN.ordinal()] = 71;
            } catch (NoSuchFieldError unused94) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BNOT.ordinal()] = 72;
            } catch (NoSuchFieldError unused95) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CONCAT.ordinal()] = 73;
            } catch (NoSuchFieldError unused96) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CONCAT54.ordinal()] = 74;
            } catch (NoSuchFieldError unused97) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CLOSURE.ordinal()] = 75;
            } catch (NoSuchFieldError unused98) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TEST50.ordinal()] = 76;
            } catch (NoSuchFieldError unused99) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TESTSET.ordinal()] = 77;
            } catch (NoSuchFieldError unused100) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TESTSET54.ordinal()] = 78;
            } catch (NoSuchFieldError unused101) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MMBIN.ordinal()] = 79;
            } catch (NoSuchFieldError unused102) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MMBINI.ordinal()] = 80;
            } catch (NoSuchFieldError unused103) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MMBINK.ordinal()] = 81;
            } catch (NoSuchFieldError unused104) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADNIL.ordinal()] = 82;
            } catch (NoSuchFieldError unused105) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADNIL52.ordinal()] = 83;
            } catch (NoSuchFieldError unused106) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETGLOBAL.ordinal()] = 84;
            } catch (NoSuchFieldError unused107) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETUPVAL.ordinal()] = 85;
            } catch (NoSuchFieldError unused108) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABUP.ordinal()] = 86;
            } catch (NoSuchFieldError unused109) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABUP54.ordinal()] = 87;
            } catch (NoSuchFieldError unused110) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABLE.ordinal()] = 88;
            } catch (NoSuchFieldError unused111) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABLE54.ordinal()] = 89;
            } catch (NoSuchFieldError unused112) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETI.ordinal()] = 90;
            } catch (NoSuchFieldError unused113) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETFIELD.ordinal()] = 91;
            } catch (NoSuchFieldError unused114) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TAILCALL.ordinal()] = 92;
            } catch (NoSuchFieldError unused115) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TAILCALL54.ordinal()] = 93;
            } catch (NoSuchFieldError unused116) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN.ordinal()] = 94;
            } catch (NoSuchFieldError unused117) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN54.ordinal()] = 95;
            } catch (NoSuchFieldError unused118) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN0.ordinal()] = 96;
            } catch (NoSuchFieldError unused119) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN1.ordinal()] = 97;
            } catch (NoSuchFieldError unused120) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORCALL.ordinal()] = 98;
            } catch (NoSuchFieldError unused121) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORCALL54.ordinal()] = 99;
            } catch (NoSuchFieldError unused122) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORLOOP.ordinal()] = 100;
            } catch (NoSuchFieldError unused123) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TBC.ordinal()] = 101;
            } catch (NoSuchFieldError unused124) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CLOSE.ordinal()] = 102;
            } catch (NoSuchFieldError unused125) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EXTRAARG.ordinal()] = 103;
            } catch (NoSuchFieldError unused126) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SELF.ordinal()] = 104;
            } catch (NoSuchFieldError unused127) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SELF54.ordinal()] = 105;
            } catch (NoSuchFieldError unused128) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f22EQ.ordinal()] = 106;
            } catch (NoSuchFieldError unused129) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f24LT.ordinal()] = 107;
            } catch (NoSuchFieldError unused130) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f23LE.ordinal()] = 108;
            } catch (NoSuchFieldError unused131) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EQ54.ordinal()] = 109;
            } catch (NoSuchFieldError unused132) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LT54.ordinal()] = 110;
            } catch (NoSuchFieldError unused133) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LE54.ordinal()] = 111;
            } catch (NoSuchFieldError unused134) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EQK.ordinal()] = 112;
            } catch (NoSuchFieldError unused135) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EQI.ordinal()] = 113;
            } catch (NoSuchFieldError unused136) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LTI.ordinal()] = 114;
            } catch (NoSuchFieldError unused137) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LEI.ordinal()] = 115;
            } catch (NoSuchFieldError unused138) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GTI.ordinal()] = 116;
            } catch (NoSuchFieldError unused139) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GEI.ordinal()] = 117;
            } catch (NoSuchFieldError unused140) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TEST.ordinal()] = 118;
            } catch (NoSuchFieldError unused141) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TEST54.ordinal()] = 119;
            } catch (NoSuchFieldError unused142) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST50.ordinal()] = 120;
            } catch (NoSuchFieldError unused143) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLISTO.ordinal()] = 121;
            } catch (NoSuchFieldError unused144) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST.ordinal()] = 122;
            } catch (NoSuchFieldError unused145) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST52.ordinal()] = 123;
            } catch (NoSuchFieldError unused146) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST54.ordinal()] = 124;
            } catch (NoSuchFieldError unused147) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.VARARGPREP.ordinal()] = 125;
            } catch (NoSuchFieldError unused148) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CALL.ordinal()] = 126;
            } catch (NoSuchFieldError unused149) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.VARARG.ordinal()] = 127;
            } catch (NoSuchFieldError unused150) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.VARARG54.ordinal()] = 128;
            } catch (NoSuchFieldError unused151) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EXTRABYTE.ordinal()] = 129;
            } catch (NoSuchFieldError unused152) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DEFAULT.ordinal()] = 130;
            } catch (NoSuchFieldError unused153) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DEFAULT54.ordinal()] = 131;
            } catch (NoSuchFieldError unused154) {
            }
        }
    }

    private static /* synthetic */ EnumC0015Op[] $values() {
        return new EnumC0015Op[]{MOVE, LOADK, LOADBOOL, LOADNIL, GETUPVAL, GETGLOBAL, GETTABLE, SETGLOBAL, SETUPVAL, SETTABLE, NEWTABLE, SELF, ADD, SUB, MUL, DIV, MOD, POW, UNM, NOT, LEN, CONCAT, JMP, f22EQ, f24LT, f23LE, TEST, TESTSET, CALL, TAILCALL, RETURN, FORLOOP, FORPREP, TFORLOOP, SETLIST, CLOSE, CLOSURE, VARARG, JMP52, LOADNIL52, LOADKX, GETTABUP, SETTABUP, SETLIST52, TFORCALL, TFORLOOP52, EXTRAARG, NEWTABLE50, SETLIST50, SETLISTO, TFORPREP, TEST50, IDIV, BAND, BOR, BXOR, SHL, SHR, BNOT, LOADI, LOADF, LOADFALSE, LFALSESKIP, LOADTRUE, GETTABUP54, GETTABLE54, GETI, GETFIELD, SETTABUP54, SETTABLE54, SETI, SETFIELD, NEWTABLE54, SELF54, ADDI, ADDK, SUBK, MULK, MODK, POWK, DIVK, IDIVK, BANDK, BORK, BXORK, SHRI, SHLI, ADD54, SUB54, MUL54, MOD54, POW54, DIV54, IDIV54, BAND54, BOR54, BXOR54, SHL54, SHR54, MMBIN, MMBINI, MMBINK, CONCAT54, TBC, JMP54, EQ54, LT54, LE54, EQK, EQI, LTI, LEI, GTI, GEI, TEST54, TESTSET54, TAILCALL54, RETURN54, RETURN0, RETURN1, FORLOOP54, FORPREP54, TFORPREP54, TFORCALL54, TFORLOOP54, SETLIST54, VARARG54, VARARGPREP, EXTRABYTE, DEFAULT, DEFAULT54};
    }

    static {
        OperandFormat operandFormat = OperandFormat.f26AR;
        OperandFormat operandFormat2 = OperandFormat.f32BR;
        MOVE = new EnumC0015Op("MOVE", 0, "move", 31, operandFormat, operandFormat2);
        OperandFormat operandFormat3 = OperandFormat.BxK;
        LOADK = new EnumC0015Op("LOADK", 1, "loadk", 31, operandFormat, operandFormat3);
        OperandFormat operandFormat4 = OperandFormat.f29B;
        OperandFormat operandFormat5 = OperandFormat.f35C;
        LOADBOOL = new EnumC0015Op("LOADBOOL", 2, "loadbool", 15, operandFormat, operandFormat4, operandFormat5);
        LOADNIL = new EnumC0015Op("LOADNIL", 3, "loadnil", 3, operandFormat, operandFormat2);
        OperandFormat operandFormat6 = OperandFormat.f33BU;
        GETUPVAL = new EnumC0015Op("GETUPVAL", 4, "getupval", 31, operandFormat, operandFormat6);
        GETGLOBAL = new EnumC0015Op("GETGLOBAL", 5, "getglobal", 3, operandFormat, operandFormat3);
        OperandFormat operandFormat7 = OperandFormat.CRK;
        GETTABLE = new EnumC0015Op("GETTABLE", 6, "gettable", 15, operandFormat, operandFormat2, operandFormat7);
        SETGLOBAL = new EnumC0015Op("SETGLOBAL", 7, "setglobal", 3, operandFormat, operandFormat3);
        SETUPVAL = new EnumC0015Op("SETUPVAL", 8, "setupval", 31, operandFormat, operandFormat6);
        OperandFormat operandFormat8 = OperandFormat.BRK;
        SETTABLE = new EnumC0015Op("SETTABLE", 9, "settable", 15, operandFormat, operandFormat8, operandFormat7);
        NEWTABLE = new EnumC0015Op("NEWTABLE", 10, "newtable", 14, operandFormat, operandFormat4, operandFormat5);
        SELF = new EnumC0015Op("SELF", 11, "self", 15, operandFormat, operandFormat2, operandFormat7);
        ADD = new EnumC0015Op("ADD", 12, "add", 15, operandFormat, operandFormat8, operandFormat7);
        SUB = new EnumC0015Op("SUB", 13, "sub", 15, operandFormat, operandFormat8, operandFormat7);
        MUL = new EnumC0015Op("MUL", 14, "mul", 15, operandFormat, operandFormat8, operandFormat7);
        DIV = new EnumC0015Op("DIV", 15, "div", 15, operandFormat, operandFormat8, operandFormat7);
        MOD = new EnumC0015Op("MOD", 16, "mod", 14, operandFormat, operandFormat8, operandFormat7);
        POW = new EnumC0015Op("POW", 17, "pow", 15, operandFormat, operandFormat8, operandFormat7);
        UNM = new EnumC0015Op("UNM", 18, "unm", 15, operandFormat, operandFormat2);
        NOT = new EnumC0015Op("NOT", 19, "not", 15, operandFormat, operandFormat2);
        LEN = new EnumC0015Op("LEN", 20, "len", 14, operandFormat, operandFormat2);
        CONCAT = new EnumC0015Op("CONCAT", 21, "concat", 15, operandFormat, operandFormat8, operandFormat7);
        OperandFormat operandFormat9 = OperandFormat.sBxJ;
        JMP = new EnumC0015Op("JMP", 22, "jmp", 3, operandFormat9);
        OperandFormat operandFormat10 = OperandFormat.f25A;
        f22EQ = new EnumC0015Op("EQ", 23, "eq", 15, operandFormat10, operandFormat8, operandFormat7);
        f24LT = new EnumC0015Op("LT", 24, "lt", 15, operandFormat10, operandFormat8, operandFormat7);
        f23LE = new EnumC0015Op("LE", 25, "le", 15, operandFormat10, operandFormat8, operandFormat7);
        TEST = new EnumC0015Op("TEST", 26, "test", 14, operandFormat, operandFormat5);
        TESTSET = new EnumC0015Op("TESTSET", 27, "testset", 14, operandFormat, operandFormat2, operandFormat5);
        CALL = new EnumC0015Op("CALL", 28, "call", 31, operandFormat, operandFormat4, operandFormat5);
        TAILCALL = new EnumC0015Op("TAILCALL", 29, "tailcall", 15, operandFormat, operandFormat4);
        RETURN = new EnumC0015Op("RETURN", 30, "return", 15, operandFormat, operandFormat4);
        FORLOOP = new EnumC0015Op("FORLOOP", 31, "forloop", 15, operandFormat, operandFormat9);
        FORPREP = new EnumC0015Op("FORPREP", 32, "forprep", 14, operandFormat, operandFormat9);
        TFORLOOP = new EnumC0015Op("TFORLOOP", 33, "tforloop", 3, operandFormat, operandFormat5);
        SETLIST = new EnumC0015Op("SETLIST", 34, "setlist", 2, operandFormat, operandFormat4, operandFormat5);
        CLOSE = new EnumC0015Op("CLOSE", 35, "close", 19, operandFormat);
        CLOSURE = new EnumC0015Op("CLOSURE", 36, "closure", 31, operandFormat, OperandFormat.BxF);
        VARARG = new EnumC0015Op("VARARG", 37, "vararg", 14, operandFormat, operandFormat4);
        JMP52 = new EnumC0015Op("JMP52", 38, "jmp", 12, operandFormat10, operandFormat9);
        LOADNIL52 = new EnumC0015Op("LOADNIL52", 39, "loadnil", 28, operandFormat, operandFormat4);
        LOADKX = new EnumC0015Op("LOADKX", 40, "loadkx", 28, operandFormat);
        GETTABUP = new EnumC0015Op("GETTABUP", 41, "gettabup", 12, operandFormat, operandFormat6, operandFormat7);
        OperandFormat operandFormat11 = OperandFormat.f27AU;
        SETTABUP = new EnumC0015Op("SETTABUP", 42, "settabup", 12, operandFormat11, operandFormat8, operandFormat7);
        SETLIST52 = new EnumC0015Op("SETLIST52", 43, "setlist", 12, operandFormat, operandFormat4, operandFormat5);
        TFORCALL = new EnumC0015Op("TFORCALL", 44, "tforcall", 12, operandFormat, operandFormat5);
        TFORLOOP52 = new EnumC0015Op("TFORLOOP52", 45, "tforloop", 12, operandFormat, operandFormat9);
        EXTRAARG = new EnumC0015Op("EXTRAARG", 46, "extraarg", 28, OperandFormat.f28Ax);
        NEWTABLE50 = new EnumC0015Op("NEWTABLE50", 47, "newtable", 1, operandFormat, operandFormat4, operandFormat5);
        OperandFormat operandFormat12 = OperandFormat.f34Bx;
        SETLIST50 = new EnumC0015Op("SETLIST50", 48, "setlist", 1, operandFormat, operandFormat12);
        SETLISTO = new EnumC0015Op("SETLISTO", 49, "setlisto", 1, operandFormat, operandFormat12);
        TFORPREP = new EnumC0015Op("TFORPREP", 50, "tforprep", 1, operandFormat, operandFormat9);
        TEST50 = new EnumC0015Op("TEST50", 51, "test", 1, operandFormat, operandFormat2, operandFormat5);
        IDIV = new EnumC0015Op("IDIV", 52, "idiv", 8, operandFormat, operandFormat8, operandFormat7);
        BAND = new EnumC0015Op("BAND", 53, "band", 8, operandFormat, operandFormat8, operandFormat7);
        BOR = new EnumC0015Op("BOR", 54, "bor", 8, operandFormat, operandFormat8, operandFormat7);
        BXOR = new EnumC0015Op("BXOR", 55, "bxor", 8, operandFormat, operandFormat8, operandFormat7);
        SHL = new EnumC0015Op("SHL", 56, "shl", 8, operandFormat, operandFormat8, operandFormat7);
        SHR = new EnumC0015Op("SHR", 57, "shr", 8, operandFormat, operandFormat8, operandFormat7);
        BNOT = new EnumC0015Op("BNOT", 58, "bnot", 24, operandFormat, operandFormat2);
        LOADI = new EnumC0015Op("LOADI", 59, "loadi", 16, operandFormat, OperandFormat.sBxI);
        LOADF = new EnumC0015Op("LOADF", 60, "loadf", 16, operandFormat, OperandFormat.sBxF);
        LOADFALSE = new EnumC0015Op("LOADFALSE", 61, "loadfalse", 16, operandFormat);
        LFALSESKIP = new EnumC0015Op("LFALSESKIP", 62, "lfalseskip", 16, operandFormat);
        LOADTRUE = new EnumC0015Op("LOADTRUE", 63, "loadtrue", 16, operandFormat);
        OperandFormat operandFormat13 = OperandFormat.CKS;
        GETTABUP54 = new EnumC0015Op("GETTABUP54", 64, "gettabup", 16, operandFormat, operandFormat6, operandFormat13);
        OperandFormat operandFormat14 = OperandFormat.f38CR;
        GETTABLE54 = new EnumC0015Op("GETTABLE54", 65, "gettable", 16, operandFormat, operandFormat2, operandFormat14);
        GETI = new EnumC0015Op("GETI", 66, "geti", 16, operandFormat, operandFormat2, OperandFormat.f36CI);
        GETFIELD = new EnumC0015Op("GETFIELD", 67, "getfield", 16, operandFormat, operandFormat2, operandFormat13);
        OperandFormat operandFormat15 = OperandFormat.f31BK;
        OperandFormat operandFormat16 = OperandFormat.CRK54;
        SETTABUP54 = new EnumC0015Op("SETTABUP54", 68, "settabup", 16, operandFormat11, operandFormat15, operandFormat16);
        SETTABLE54 = new EnumC0015Op("SETTABLE54", 69, "settable", 16, operandFormat, operandFormat2, operandFormat16);
        SETI = new EnumC0015Op("SETI", 70, "seti", 16, operandFormat, OperandFormat.f30BI, operandFormat16);
        SETFIELD = new EnumC0015Op("SETFIELD", 71, "setfield", 16, operandFormat, OperandFormat.BKS, operandFormat16);
        OperandFormat operandFormat17 = OperandFormat.f39k;
        NEWTABLE54 = new EnumC0015Op("NEWTABLE54", 72, "newtable", 16, operandFormat, operandFormat4, operandFormat5, operandFormat17);
        SELF54 = new EnumC0015Op("SELF54", 73, "self", 16, operandFormat, operandFormat2, operandFormat16);
        OperandFormat operandFormat18 = OperandFormat.CsI;
        ADDI = new EnumC0015Op("ADDI", 74, "addi", 16, operandFormat, operandFormat2, operandFormat18);
        OperandFormat operandFormat19 = OperandFormat.f37CK;
        ADDK = new EnumC0015Op("ADDK", 75, "addk", 16, operandFormat, operandFormat2, operandFormat19);
        SUBK = new EnumC0015Op("SUBK", 76, "subk", 16, operandFormat, operandFormat2, operandFormat19);
        MULK = new EnumC0015Op("MULK", 77, "mulk", 16, operandFormat, operandFormat2, operandFormat19);
        MODK = new EnumC0015Op("MODK", 78, "modk", 16, operandFormat, operandFormat2, operandFormat19);
        POWK = new EnumC0015Op("POWK", 79, "powk", 16, operandFormat, operandFormat2, operandFormat19);
        DIVK = new EnumC0015Op("DIVK", 80, "divk", 16, operandFormat, operandFormat2, operandFormat19);
        IDIVK = new EnumC0015Op("IDIVK", 81, "idivk", 16, operandFormat, operandFormat2, operandFormat19);
        OperandFormat operandFormat20 = OperandFormat.CKI;
        BANDK = new EnumC0015Op("BANDK", 82, "bandk", 16, operandFormat, operandFormat2, operandFormat20);
        BORK = new EnumC0015Op("BORK", 83, "bork", 16, operandFormat, operandFormat2, operandFormat20);
        BXORK = new EnumC0015Op("BXORK", 84, "bxork", 16, operandFormat, operandFormat2, operandFormat20);
        SHRI = new EnumC0015Op("SHRI", 85, "shri", 16, operandFormat, operandFormat2, operandFormat18);
        SHLI = new EnumC0015Op("SHLI", 86, "shli", 16, operandFormat, operandFormat18, operandFormat2);
        ADD54 = new EnumC0015Op("ADD54", 87, "add", 16, operandFormat, operandFormat2, operandFormat14);
        SUB54 = new EnumC0015Op("SUB54", 88, "sub", 16, operandFormat, operandFormat2, operandFormat14);
        MUL54 = new EnumC0015Op("MUL54", 89, "mul", 16, operandFormat, operandFormat2, operandFormat14);
        MOD54 = new EnumC0015Op("MOD54", 90, "mod", 16, operandFormat, operandFormat2, operandFormat14);
        POW54 = new EnumC0015Op("POW54", 91, "pow", 16, operandFormat, operandFormat2, operandFormat14);
        DIV54 = new EnumC0015Op("DIV54", 92, "div", 16, operandFormat, operandFormat2, operandFormat14);
        IDIV54 = new EnumC0015Op("IDIV54", 93, "idiv", 16, operandFormat, operandFormat2, operandFormat14);
        BAND54 = new EnumC0015Op("BAND54", 94, "band", 16, operandFormat, operandFormat2, operandFormat14);
        BOR54 = new EnumC0015Op("BOR54", 95, "bor", 16, operandFormat, operandFormat2, operandFormat14);
        BXOR54 = new EnumC0015Op("BXOR54", 96, "bxor", 16, operandFormat, operandFormat2, operandFormat14);
        SHL54 = new EnumC0015Op("SHL54", 97, "shl", 16, operandFormat, operandFormat2, operandFormat14);
        SHR54 = new EnumC0015Op("SHR54", 98, "shr", 16, operandFormat, operandFormat2, operandFormat14);
        MMBIN = new EnumC0015Op("MMBIN", 99, "mmbin", 16, operandFormat, operandFormat2, operandFormat5);
        OperandFormat operandFormat21 = OperandFormat.BsI;
        MMBINI = new EnumC0015Op("MMBINI", 100, "mmbini", 16, operandFormat, operandFormat21, operandFormat5, operandFormat17);
        MMBINK = new EnumC0015Op("MMBINK", 101, "mmbink", 16, operandFormat, operandFormat15, operandFormat5, operandFormat17);
        CONCAT54 = new EnumC0015Op("CONCAT54", 102, "concat", 16, operandFormat, operandFormat4);
        TBC = new EnumC0015Op("TBC", 103, "tbc", 16, operandFormat);
        JMP54 = new EnumC0015Op("JMP54", 104, "jmp", 16, OperandFormat.f40sJ);
        EQ54 = new EnumC0015Op("EQ54", 105, "eq", 16, operandFormat, operandFormat2, operandFormat17, operandFormat5);
        LT54 = new EnumC0015Op("LT54", 106, "lt", 16, operandFormat, operandFormat2, operandFormat17, operandFormat5);
        LE54 = new EnumC0015Op("LE54", 107, "le", 16, operandFormat, operandFormat2, operandFormat17, operandFormat5);
        EQK = new EnumC0015Op("EQK", 108, "eqk", 16, operandFormat, operandFormat15, operandFormat17, operandFormat5);
        EQI = new EnumC0015Op("EQI", 109, "eqi", 16, operandFormat, operandFormat21, operandFormat17, operandFormat5);
        LTI = new EnumC0015Op("LTI", 110, "lti", 16, operandFormat, operandFormat21, operandFormat17, operandFormat5);
        LEI = new EnumC0015Op("LEI", 111, "lei", 16, operandFormat, operandFormat21, operandFormat17, operandFormat5);
        GTI = new EnumC0015Op("GTI", 112, "gti", 16, operandFormat, operandFormat21, operandFormat17, operandFormat5);
        GEI = new EnumC0015Op("GEI", 113, "gei", 16, operandFormat, operandFormat21, operandFormat17, operandFormat5);
        TEST54 = new EnumC0015Op("TEST54", 114, "test", 16, operandFormat, operandFormat17);
        TESTSET54 = new EnumC0015Op("TESTSET54", 115, "testset", 16, operandFormat, operandFormat2, operandFormat17);
        TAILCALL54 = new EnumC0015Op("TAILCALL54", 116, "tailcall", 16, operandFormat, operandFormat4, operandFormat5, operandFormat17);
        RETURN54 = new EnumC0015Op("RETURN54", 117, "return", 16, operandFormat, operandFormat4, operandFormat5, operandFormat17);
        RETURN0 = new EnumC0015Op("RETURN0", 118, "return0", 16, operandFormat, operandFormat4, operandFormat5, operandFormat17);
        RETURN1 = new EnumC0015Op("RETURN1", 119, "return1", 16, operandFormat, operandFormat4, operandFormat5, operandFormat17);
        OperandFormat operandFormat22 = OperandFormat.BxJn;
        FORLOOP54 = new EnumC0015Op("FORLOOP54", 120, "forloop", 16, operandFormat, operandFormat22);
        OperandFormat operandFormat23 = OperandFormat.BxJ;
        FORPREP54 = new EnumC0015Op("FORPREP54", 121, "forprep", 16, operandFormat, operandFormat23);
        TFORPREP54 = new EnumC0015Op("TFORPREP54", 122, "tforprep", 16, operandFormat, operandFormat23);
        TFORCALL54 = new EnumC0015Op("TFORCALL54", 123, "tforcall", 16, operandFormat, operandFormat5);
        TFORLOOP54 = new EnumC0015Op("TFORLOOP54", 124, "tforloop", 16, operandFormat, operandFormat22);
        SETLIST54 = new EnumC0015Op("SETLIST54", 125, "setlist", 16, operandFormat, operandFormat4, operandFormat5, operandFormat17);
        VARARG54 = new EnumC0015Op("VARARG54", 126, "vararg", 16, operandFormat, operandFormat5);
        VARARGPREP = new EnumC0015Op("VARARGPREP", 127, "varargprep", 16, operandFormat10);
        EXTRABYTE = new EnumC0015Op("EXTRABYTE", 128, "extrabyte", 31, OperandFormat.f41x);
        DEFAULT = new EnumC0015Op("DEFAULT", 129, "default", 0, operandFormat, operandFormat8, operandFormat7);
        DEFAULT54 = new EnumC0015Op("DEFAULT54", 130, "default", 0, operandFormat, operandFormat2, operandFormat5, operandFormat17);
        $VALUES = $values();
    }

    private EnumC0015Op(String str, int i, String str2, int i2) {
        super(str, i);
        this.name = str2;
        this.versions = i2;
        this.operands = new OperandFormat[0];
    }

    private static String constantOperand(int i) {
        return "k" + i;
    }

    public static String defaultToString(int i, LFunction lFunction, int i2, Version version, CodeExtract codeExtract, boolean z) {
        return toStringHelper(i, lFunction, String.format("op%02d", Integer.valueOf(codeExtract.f15op.extract(i2))), version.getDefaultOp().operands, i2, codeExtract, null, z);
    }

    private static String fixedOperand(int i) {
        return Integer.toString(i);
    }

    private static String functionOperand(int i) {
        return "f" + i;
    }

    private static String registerOperand(int i) {
        return "r" + i;
    }

    private static String toStringHelper(int i, LFunction lFunction, String str, OperandFormat[] operandFormatArr, int i2, CodeExtract codeExtract, String str2, boolean z) {
        CodeExtract.Field field;
        StringBuilder sb = new StringBuilder();
        sb.append(str);
        for (int i3 = 0; i3 < 10 - str.length(); i3++) {
            sb.append(' ');
        }
        int length = operandFormatArr.length;
        String[] strArr = new String[length];
        int _kVar = -1;
        for (int i4 = 0; i4 < operandFormatArr.length; i4++) {
            switch (AnonymousClass1.$SwitchMap$unluac$decompile$OperandFormat$Field[operandFormatArr[i4].field.ordinal()]) {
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
                    throw new IllegalStateException();
            }
            int iExtract = field.extract(i2);
            switch (AnonymousClass1.$SwitchMap$unluac$decompile$OperandFormat$Format[operandFormatArr[i4].format.ordinal()]) {
                case 1:
                case 2:
                case Expression.PRECEDENCE_COMPARE /* 3 */:
                    strArr[i4] = fixedOperand(iExtract);
                    continue;
                    break;
                case 4:
                    strArr[i4] = fixedOperand(iExtract - (field.max() / 2));
                    continue;
                    break;
                case Expression.PRECEDENCE_BXOR /* 5 */:
                    strArr[i4] = registerOperand(iExtract);
                    continue;
                    break;
                case Expression.PRECEDENCE_BAND /* 6 */:
                    strArr[i4] = upvalueOperand(iExtract);
                    continue;
                    break;
                case Expression.PRECEDENCE_SHIFT /* 7 */:
                    if (codeExtract.is_k(iExtract)) {
                        _kVar = codeExtract.get_k(iExtract);
                        strArr[i4] = constantOperand(_kVar);
                        continue;
                    } else {
                        strArr[i4] = registerOperand(iExtract);
                    }
                    break;
                case 8:
                    if (codeExtract.f14k.extract(i2) != 0) {
                        strArr[i4] = constantOperand(iExtract);
                    } else {
                        strArr[i4] = registerOperand(iExtract);
                    }
                    break;
                case Expression.PRECEDENCE_ADD /* 9 */:
                case Expression.PRECEDENCE_MUL /* 10 */:
                case Expression.PRECEDENCE_UNARY /* 11 */:
                    strArr[i4] = constantOperand(iExtract);
                    break;
                case Expression.PRECEDENCE_POW /* 12 */:
                    strArr[i4] = functionOperand(iExtract);
                    continue;
                    break;
                case Expression.PRECEDENCE_ATOMIC /* 13 */:
                    if (str2 != null) {
                        strArr[i4] = str2;
                        continue;
                    } else {
                        strArr[i4] = fixedOperand(iExtract + operandFormatArr[i4].offset);
                    }
                    break;
                case 14:
                    if (str2 != null) {
                        strArr[i4] = str2;
                        continue;
                    } else {
                        strArr[i4] = fixedOperand(-iExtract);
                    }
                    break;
                default:
                    throw new IllegalStateException();
            }
            _kVar = iExtract;
        }
        for (int i5 = 0; i5 < length; i5++) {
            String str3 = strArr[i5];
            sb.append(' ');
            for (int i6 = 0; i6 < 5 - str3.length(); i6++) {
                sb.append(' ');
            }
            sb.append(str3);
        }
        if (z) {
            sb.append(" ; upvalue declaration");
        } else if (lFunction != null && _kVar >= 0) {
            sb.append(" ; ");
            sb.append(constantOperand(_kVar));
            if (_kVar < lFunction.constants.length) {
                sb.append(" = ");
                sb.append(lFunction.constants[_kVar].toPrintString(i | 2));
            } else {
                sb.append(" out of range");
            }
        }
        return sb.toString();
    }

    private static String upvalueOperand(int i) {
        return "u" + i;
    }

    public static EnumC0015Op valueOf(String str) {
        return (EnumC0015Op) Enum.valueOf(EnumC0015Op.class, str);
    }

    public static EnumC0015Op[] values() {
        return (EnumC0015Op[]) $VALUES.clone();
    }

    public String codePointToString(int i, LFunction lFunction, int i2, CodeExtract codeExtract, String str, boolean z) {
        return toStringHelper(i, lFunction, this.name, this.operands, i2, codeExtract, str, z);
    }

    public boolean hasExtraByte(int i, CodeExtract codeExtract) {
        return this == SETLIST && codeExtract.f13C.extract(i) == 0;
    }

    public boolean hasJump() {
        int i = 0;
        while (true) {
            OperandFormat[] operandFormatArr = this.operands;
            if (i >= operandFormatArr.length) {
                return false;
            }
            OperandFormat.Format format = operandFormatArr[i].format;
            if (format == OperandFormat.Format.JUMP || format == OperandFormat.Format.JUMP_NEGATIVE) {
                return true;
            }
            i++;
        }
    }

    public int jumpField(int i, CodeExtract codeExtract) {
        switch (AnonymousClass1.$SwitchMap$unluac$decompile$Op[ordinal()]) {
            case 1:
            case 2:
                return codeExtract.f12Bx.extract(i);
            case Expression.PRECEDENCE_COMPARE /* 3 */:
            case 4:
                return -codeExtract.f12Bx.extract(i);
            case Expression.PRECEDENCE_BXOR /* 5 */:
            case Expression.PRECEDENCE_BAND /* 6 */:
            case Expression.PRECEDENCE_SHIFT /* 7 */:
            case 8:
            case Expression.PRECEDENCE_ADD /* 9 */:
            case Expression.PRECEDENCE_MUL /* 10 */:
                return codeExtract.sBx.extract(i);
            case Expression.PRECEDENCE_UNARY /* 11 */:
                return codeExtract.f16sJ.extract(i);
            default:
                throw new IllegalStateException();
        }
    }

    public int target(int i, CodeExtract codeExtract) {
        switch (AnonymousClass1.$SwitchMap$unluac$decompile$Op[ordinal()]) {
            case 1:
            case 2:
            case Expression.PRECEDENCE_COMPARE /* 3 */:
            case 4:
            case Expression.PRECEDENCE_BXOR /* 5 */:
            case Expression.PRECEDENCE_BAND /* 6 */:
            case Expression.PRECEDENCE_SHIFT /* 7 */:
            case 8:
            case Expression.PRECEDENCE_ADD /* 9 */:
            case Expression.PRECEDENCE_MUL /* 10 */:
            case Expression.PRECEDENCE_UNARY /* 11 */:
            case 84:
            case 85:
            case 86:
            case 87:
            case 88:
            case 89:
            case 90:
            case 91:
            case 92:
            case 93:
            case 94:
            case 95:
            case 96:
            case 97:
            case 98:
            case 99:
            case 100:
            case 101:
            case 102:
            case 103:
            case 104:
            case 105:
            case 106:
            case 107:
            case 108:
            case 109:
            case 110:
            case 111:
            case 112:
            case 113:
            case 114:
            case 115:
            case 116:
            case 117:
            case 118:
            case 119:
            case 120:
            case 121:
            case 122:
            case 123:
            case 124:
            case 125:
                return -1;
            case Expression.PRECEDENCE_POW /* 12 */:
            case Expression.PRECEDENCE_ATOMIC /* 13 */:
            case 14:
            case 15:
            case OpV.LUA54 /* 16 */:
            case 17:
            case 18:
            case 19:
            case 20:
            case 21:
            case 22:
            case 23:
            case Common.MIN_SDK_VERSION /* 24 */:
            case 25:
            case 26:
            case 27:
            case 28:
            case LFloatNumber.NAN_SHIFT_OFFSET /* 29 */:
            case 30:
            case 31:
            case 32:
            case 33:
            case 34:
            case 35:
            case Common.COMPILE_SDK_VERSION /* 36 */:
            case 37:
            case 38:
            case 39:
            case 40:
            case 41:
            case 42:
            case 43:
            case 44:
            case 45:
            case 46:
            case 47:
            case 48:
            case 49:
            case 50:
            case 51:
            case 52:
            case 53:
            case 54:
            case 55:
            case 56:
            case 57:
            case 58:
            case 59:
            case 60:
            case 61:
            case 62:
            case 63:
            case 64:
            case 65:
            case 66:
            case 67:
            case 68:
            case 69:
            case 70:
            case 71:
            case 72:
            case 73:
            case 74:
            case 75:
            case 76:
            case 77:
            case 78:
                return codeExtract.f9A.extract(i);
            case 82:
                if (codeExtract.f9A.extract(i) == codeExtract.f11B.extract(i)) {
                    return codeExtract.f9A.extract(i);
                }
            case 79:
            case TestFile.DEFAULT_VERSION /* 80 */:
            case 81:
                return -1;
            case 83:
                if (codeExtract.f11B.extract(i) == 0) {
                    return codeExtract.f9A.extract(i);
                }
                return -1;
            case 126:
                int iExtract = codeExtract.f9A.extract(i);
                int iExtract2 = codeExtract.f13C.extract(i);
                if (iExtract2 == 1 || iExtract2 == 2) {
                    return iExtract;
                }
                return -1;
            case 127:
                int iExtract3 = codeExtract.f9A.extract(i);
                int iExtract4 = codeExtract.f11B.extract(i);
                if (iExtract4 == 1 || iExtract4 == 2) {
                    return iExtract3;
                }
                return -1;
            case 128:
                int iExtract5 = codeExtract.f9A.extract(i);
                int iExtract6 = codeExtract.f13C.extract(i);
                if (iExtract6 == 1 || iExtract6 == 2) {
                    return iExtract5;
                }
                return -1;
            case 129:
                return -1;
            case 130:
            case 131:
                throw new IllegalStateException();
            default:
                throw new IllegalStateException(name());
        }
    }

    private EnumC0015Op(String str, int i, String str2, int i2, OperandFormat operandFormat) {
        super(str, i);
        this.name = str2;
        this.versions = i2;
        this.operands = new OperandFormat[]{operandFormat};
    }

    private EnumC0015Op(String str, int i, String str2, int i2, OperandFormat operandFormat, OperandFormat operandFormat2) {
        super(str, i);
        this.name = str2;
        this.versions = i2;
        this.operands = new OperandFormat[]{operandFormat, operandFormat2};
    }

    private EnumC0015Op(String str, int i, String str2, int i2, OperandFormat operandFormat, OperandFormat operandFormat2, OperandFormat operandFormat3) {
        super(str, i);
        this.name = str2;
        this.versions = i2;
        this.operands = new OperandFormat[]{operandFormat, operandFormat2, operandFormat3};
    }

    private EnumC0015Op(String str, int i, String str2, int i2, OperandFormat operandFormat, OperandFormat operandFormat2, OperandFormat operandFormat3, OperandFormat operandFormat4) {
        super(str, i);
        this.name = str2;
        this.versions = i2;
        this.operands = new OperandFormat[]{operandFormat, operandFormat2, operandFormat3, operandFormat4};
    }
}
