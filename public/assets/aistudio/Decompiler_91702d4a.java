package unluac.decompile;

import com.chaquo.python.internal.Common;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import unluac.Configuration;
import unluac.Version;
import unluac.decompile.block.Block;
import unluac.decompile.block.DoEndBlock;
import unluac.decompile.block.OuterBlock;
import unluac.decompile.expression.ConstantExpression;
import unluac.decompile.expression.Expression;
import unluac.decompile.operation.Operation;
import unluac.decompile.operation.RegisterSet;
import unluac.decompile.operation.TableSet;
import unluac.decompile.statement.Assignment;
import unluac.decompile.statement.Label;
import unluac.decompile.statement.Statement;
import unluac.decompile.target.GlobalTarget;
import unluac.decompile.target.TableTarget;
import unluac.decompile.target.Target;
import unluac.decompile.target.UpvalueTarget;
import unluac.decompile.target.VariableTarget;
import unluac.parse.LFunction;
import unluac.parse.LLocal;
import unluac.util.Stack;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Decompiler {
    public final Code code;
    public final Declaration[] declList;

    /* JADX INFO: renamed from: f */
    private final Function f20f;
    public final LFunction function;
    private final LFunction[] functions;
    private final int length;
    private final int params;
    private final int registers;
    private final Upvalues upvalues;
    private final int vararg;

    /* JADX INFO: renamed from: unluac.decompile.Decompiler$3 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00143 {
        static final /* synthetic */ int[] $SwitchMap$unluac$Version$VarArgType;
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$Op;

        static {
            int[] iArr = new int[EnumC0015Op.values().length];
            $SwitchMap$unluac$decompile$Op = iArr;
            try {
                iArr[EnumC0015Op.MOVE.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETUPVAL.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADI.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADF.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADK.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADKX.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADBOOL.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADFALSE.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LFALSESKIP.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADTRUE.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADNIL.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADNIL52.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETGLOBAL.ordinal()] = 13;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETGLOBAL.ordinal()] = 14;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETUPVAL.ordinal()] = 15;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABUP.ordinal()] = 16;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABUP54.ordinal()] = 17;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABLE.ordinal()] = 18;
            } catch (NoSuchFieldError unused18) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABLE54.ordinal()] = 19;
            } catch (NoSuchFieldError unused19) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETI.ordinal()] = 20;
            } catch (NoSuchFieldError unused20) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETFIELD.ordinal()] = 21;
            } catch (NoSuchFieldError unused21) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABLE.ordinal()] = 22;
            } catch (NoSuchFieldError unused22) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABLE54.ordinal()] = 23;
            } catch (NoSuchFieldError unused23) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETI.ordinal()] = 24;
            } catch (NoSuchFieldError unused24) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETFIELD.ordinal()] = 25;
            } catch (NoSuchFieldError unused25) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABUP.ordinal()] = 26;
            } catch (NoSuchFieldError unused26) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABUP54.ordinal()] = 27;
            } catch (NoSuchFieldError unused27) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE50.ordinal()] = 28;
            } catch (NoSuchFieldError unused28) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE.ordinal()] = 29;
            } catch (NoSuchFieldError unused29) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE54.ordinal()] = 30;
            } catch (NoSuchFieldError unused30) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SELF.ordinal()] = 31;
            } catch (NoSuchFieldError unused31) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SELF54.ordinal()] = 32;
            } catch (NoSuchFieldError unused32) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADD.ordinal()] = 33;
            } catch (NoSuchFieldError unused33) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SUB.ordinal()] = 34;
            } catch (NoSuchFieldError unused34) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MUL.ordinal()] = 35;
            } catch (NoSuchFieldError unused35) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DIV.ordinal()] = 36;
            } catch (NoSuchFieldError unused36) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.IDIV.ordinal()] = 37;
            } catch (NoSuchFieldError unused37) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MOD.ordinal()] = 38;
            } catch (NoSuchFieldError unused38) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.POW.ordinal()] = 39;
            } catch (NoSuchFieldError unused39) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BAND.ordinal()] = 40;
            } catch (NoSuchFieldError unused40) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BOR.ordinal()] = 41;
            } catch (NoSuchFieldError unused41) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BXOR.ordinal()] = 42;
            } catch (NoSuchFieldError unused42) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHL.ordinal()] = 43;
            } catch (NoSuchFieldError unused43) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHR.ordinal()] = 44;
            } catch (NoSuchFieldError unused44) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADD54.ordinal()] = 45;
            } catch (NoSuchFieldError unused45) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SUB54.ordinal()] = 46;
            } catch (NoSuchFieldError unused46) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MUL54.ordinal()] = 47;
            } catch (NoSuchFieldError unused47) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DIV54.ordinal()] = 48;
            } catch (NoSuchFieldError unused48) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.IDIV54.ordinal()] = 49;
            } catch (NoSuchFieldError unused49) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MOD54.ordinal()] = 50;
            } catch (NoSuchFieldError unused50) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.POW54.ordinal()] = 51;
            } catch (NoSuchFieldError unused51) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BAND54.ordinal()] = 52;
            } catch (NoSuchFieldError unused52) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BOR54.ordinal()] = 53;
            } catch (NoSuchFieldError unused53) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BXOR54.ordinal()] = 54;
            } catch (NoSuchFieldError unused54) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHL54.ordinal()] = 55;
            } catch (NoSuchFieldError unused55) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHR54.ordinal()] = 56;
            } catch (NoSuchFieldError unused56) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADDI.ordinal()] = 57;
            } catch (NoSuchFieldError unused57) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADDK.ordinal()] = 58;
            } catch (NoSuchFieldError unused58) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SUBK.ordinal()] = 59;
            } catch (NoSuchFieldError unused59) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MULK.ordinal()] = 60;
            } catch (NoSuchFieldError unused60) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DIVK.ordinal()] = 61;
            } catch (NoSuchFieldError unused61) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.IDIVK.ordinal()] = 62;
            } catch (NoSuchFieldError unused62) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MODK.ordinal()] = 63;
            } catch (NoSuchFieldError unused63) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.POWK.ordinal()] = 64;
            } catch (NoSuchFieldError unused64) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BANDK.ordinal()] = 65;
            } catch (NoSuchFieldError unused65) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BORK.ordinal()] = 66;
            } catch (NoSuchFieldError unused66) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BXORK.ordinal()] = 67;
            } catch (NoSuchFieldError unused67) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHRI.ordinal()] = 68;
            } catch (NoSuchFieldError unused68) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHLI.ordinal()] = 69;
            } catch (NoSuchFieldError unused69) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MMBIN.ordinal()] = 70;
            } catch (NoSuchFieldError unused70) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MMBINI.ordinal()] = 71;
            } catch (NoSuchFieldError unused71) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MMBINK.ordinal()] = 72;
            } catch (NoSuchFieldError unused72) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.UNM.ordinal()] = 73;
            } catch (NoSuchFieldError unused73) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NOT.ordinal()] = 74;
            } catch (NoSuchFieldError unused74) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LEN.ordinal()] = 75;
            } catch (NoSuchFieldError unused75) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BNOT.ordinal()] = 76;
            } catch (NoSuchFieldError unused76) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CONCAT.ordinal()] = 77;
            } catch (NoSuchFieldError unused77) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CONCAT54.ordinal()] = 78;
            } catch (NoSuchFieldError unused78) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP.ordinal()] = 79;
            } catch (NoSuchFieldError unused79) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP52.ordinal()] = 80;
            } catch (NoSuchFieldError unused80) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP54.ordinal()] = 81;
            } catch (NoSuchFieldError unused81) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f22EQ.ordinal()] = 82;
            } catch (NoSuchFieldError unused82) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f24LT.ordinal()] = 83;
            } catch (NoSuchFieldError unused83) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f23LE.ordinal()] = 84;
            } catch (NoSuchFieldError unused84) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EQ54.ordinal()] = 85;
            } catch (NoSuchFieldError unused85) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LT54.ordinal()] = 86;
            } catch (NoSuchFieldError unused86) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LE54.ordinal()] = 87;
            } catch (NoSuchFieldError unused87) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EQK.ordinal()] = 88;
            } catch (NoSuchFieldError unused88) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EQI.ordinal()] = 89;
            } catch (NoSuchFieldError unused89) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LTI.ordinal()] = 90;
            } catch (NoSuchFieldError unused90) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LEI.ordinal()] = 91;
            } catch (NoSuchFieldError unused91) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GTI.ordinal()] = 92;
            } catch (NoSuchFieldError unused92) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GEI.ordinal()] = 93;
            } catch (NoSuchFieldError unused93) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TEST.ordinal()] = 94;
            } catch (NoSuchFieldError unused94) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TEST54.ordinal()] = 95;
            } catch (NoSuchFieldError unused95) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TEST50.ordinal()] = 96;
            } catch (NoSuchFieldError unused96) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TESTSET.ordinal()] = 97;
            } catch (NoSuchFieldError unused97) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TESTSET54.ordinal()] = 98;
            } catch (NoSuchFieldError unused98) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CALL.ordinal()] = 99;
            } catch (NoSuchFieldError unused99) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TAILCALL.ordinal()] = 100;
            } catch (NoSuchFieldError unused100) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TAILCALL54.ordinal()] = 101;
            } catch (NoSuchFieldError unused101) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN.ordinal()] = 102;
            } catch (NoSuchFieldError unused102) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN54.ordinal()] = 103;
            } catch (NoSuchFieldError unused103) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN0.ordinal()] = 104;
            } catch (NoSuchFieldError unused104) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN1.ordinal()] = 105;
            } catch (NoSuchFieldError unused105) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORLOOP.ordinal()] = 106;
            } catch (NoSuchFieldError unused106) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORLOOP54.ordinal()] = 107;
            } catch (NoSuchFieldError unused107) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORPREP.ordinal()] = 108;
            } catch (NoSuchFieldError unused108) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORPREP54.ordinal()] = 109;
            } catch (NoSuchFieldError unused109) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORPREP.ordinal()] = 110;
            } catch (NoSuchFieldError unused110) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORPREP54.ordinal()] = 111;
            } catch (NoSuchFieldError unused111) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORCALL.ordinal()] = 112;
            } catch (NoSuchFieldError unused112) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORCALL54.ordinal()] = 113;
            } catch (NoSuchFieldError unused113) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORLOOP.ordinal()] = 114;
            } catch (NoSuchFieldError unused114) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORLOOP52.ordinal()] = 115;
            } catch (NoSuchFieldError unused115) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORLOOP54.ordinal()] = 116;
            } catch (NoSuchFieldError unused116) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST50.ordinal()] = 117;
            } catch (NoSuchFieldError unused117) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLISTO.ordinal()] = 118;
            } catch (NoSuchFieldError unused118) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST.ordinal()] = 119;
            } catch (NoSuchFieldError unused119) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST52.ordinal()] = 120;
            } catch (NoSuchFieldError unused120) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST54.ordinal()] = 121;
            } catch (NoSuchFieldError unused121) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TBC.ordinal()] = 122;
            } catch (NoSuchFieldError unused122) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CLOSE.ordinal()] = 123;
            } catch (NoSuchFieldError unused123) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CLOSURE.ordinal()] = 124;
            } catch (NoSuchFieldError unused124) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.VARARGPREP.ordinal()] = 125;
            } catch (NoSuchFieldError unused125) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.VARARG.ordinal()] = 126;
            } catch (NoSuchFieldError unused126) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.VARARG54.ordinal()] = 127;
            } catch (NoSuchFieldError unused127) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EXTRAARG.ordinal()] = 128;
            } catch (NoSuchFieldError unused128) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EXTRABYTE.ordinal()] = 129;
            } catch (NoSuchFieldError unused129) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DEFAULT.ordinal()] = 130;
            } catch (NoSuchFieldError unused130) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DEFAULT54.ordinal()] = 131;
            } catch (NoSuchFieldError unused131) {
            }
            int[] iArr2 = new int[Version.VarArgType.values().length];
            $SwitchMap$unluac$Version$VarArgType = iArr2;
            try {
                iArr2[Version.VarArgType.ARG.ordinal()] = 1;
            } catch (NoSuchFieldError unused132) {
            }
            try {
                $SwitchMap$unluac$Version$VarArgType[Version.VarArgType.HYBRID.ordinal()] = 2;
            } catch (NoSuchFieldError unused133) {
            }
            try {
                $SwitchMap$unluac$Version$VarArgType[Version.VarArgType.ELLIPSIS.ordinal()] = 3;
            } catch (NoSuchFieldError unused134) {
            }
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum Flag {
        SKIP,
        LABELS;

        public final int bit = 1 << ordinal();

        Flag() {
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class State {
        private byte[] flags;
        private Block outer;

        /* JADX INFO: renamed from: r */
        private Registers f21r;
    }

    public Decompiler(LFunction lFunction) {
        this(lFunction, null, -1);
    }

    private Expression.BinaryOperation decodeBinOp(int i) {
        switch (i) {
            case Expression.PRECEDENCE_BAND /* 6 */:
                return Expression.BinaryOperation.ADD;
            case Expression.PRECEDENCE_SHIFT /* 7 */:
                return Expression.BinaryOperation.SUB;
            case 8:
                return Expression.BinaryOperation.MUL;
            case Expression.PRECEDENCE_ADD /* 9 */:
                return Expression.BinaryOperation.MOD;
            case Expression.PRECEDENCE_MUL /* 10 */:
                return Expression.BinaryOperation.POW;
            case Expression.PRECEDENCE_UNARY /* 11 */:
                return Expression.BinaryOperation.DIV;
            case Expression.PRECEDENCE_POW /* 12 */:
                return Expression.BinaryOperation.IDIV;
            case Expression.PRECEDENCE_ATOMIC /* 13 */:
                return Expression.BinaryOperation.BAND;
            case 14:
                return Expression.BinaryOperation.BOR;
            case 15:
                return Expression.BinaryOperation.BXOR;
            case OpV.LUA54 /* 16 */:
                return Expression.BinaryOperation.SHL;
            case 17:
                return Expression.BinaryOperation.SHR;
            default:
                throw new IllegalStateException();
        }
    }

    private int fb2int(int i) {
        int i2 = (i >> 3) & 31;
        return i2 == 0 ? i : ((i & 7) + 8) << (i2 - 1);
    }

    private int fb2int50(int i) {
        return (i & 7) << (i >> 3);
    }

    private Target getMoveIntoTargetTarget(Registers registers, int i, int i2) {
        int i3 = C00143.$SwitchMap$unluac$decompile$Op[this.code.m11op(i).ordinal()];
        if (i3 == 1) {
            return registers.getTarget(this.code.m5A(i), i);
        }
        if (i3 == 14) {
            return new GlobalTarget(this.f20f.getGlobalName(this.code.m8Bx(i)));
        }
        if (i3 == 15) {
            return new UpvalueTarget(this.upvalues.getName(this.code.m7B(i)));
        }
        switch (i3) {
            case 22:
                return new TableTarget(registers.getExpression(this.code.m5A(i), i2), registers.getKExpression(this.code.m7B(i), i2));
            case 23:
                return new TableTarget(registers.getExpression(this.code.m5A(i), i2), registers.getExpression(this.code.m7B(i), i2));
            case Common.MIN_SDK_VERSION /* 24 */:
                return new TableTarget(registers.getExpression(this.code.m5A(i), i2), ConstantExpression.createInteger(this.code.m7B(i)));
            case 25:
                return new TableTarget(registers.getExpression(this.code.m5A(i), i2), this.f20f.getConstantExpression(this.code.m7B(i)));
            case 26:
                return new TableTarget(this.upvalues.getExpression(this.code.m5A(i)), registers.getKExpression(this.code.m7B(i), i2));
            case 27:
                return new TableTarget(this.upvalues.getExpression(this.code.m5A(i)), this.f20f.getConstantExpression(this.code.m7B(i)));
            default:
                throw new IllegalStateException();
        }
    }

    private Expression getMoveIntoTargetValue(Registers registers, int i, int i2) {
        int iM5A = this.code.m5A(i);
        int iM7B = this.code.m7B(i);
        int iM9C = this.code.m9C(i);
        int i3 = C00143.$SwitchMap$unluac$decompile$Op[this.code.m11op(i).ordinal()];
        if (i3 == 1) {
            return registers.getValue(iM7B, i2);
        }
        if (i3 == 14 || i3 == 15) {
            return registers.getExpression(iM5A, i2);
        }
        switch (i3) {
            case 22:
            case 26:
                if (this.f20f.isConstant(iM9C)) {
                    throw new IllegalStateException();
                }
                return registers.getExpression(iM9C, i2);
            case 23:
            case Common.MIN_SDK_VERSION /* 24 */:
            case 25:
            case 27:
                if (this.code.m10k(i)) {
                    throw new IllegalStateException();
                }
                return registers.getExpression(iM9C, i2);
            default:
                throw new IllegalStateException();
        }
    }

    private int getMoveIntoTargetValueRegister(Registers registers, int i, int i2) {
        int iM5A = this.code.m5A(i);
        int iM7B = this.code.m7B(i);
        int iM9C = this.code.m9C(i);
        int i3 = C00143.$SwitchMap$unluac$decompile$Op[this.code.m11op(i).ordinal()];
        if (i3 == 1) {
            return iM7B;
        }
        if (i3 == 14 || i3 == 15) {
            return iM5A;
        }
        switch (i3) {
            case 22:
            case 26:
                if (this.f20f.isConstant(iM9C)) {
                    throw new IllegalStateException();
                }
                return iM9C;
            case 23:
            case Common.MIN_SDK_VERSION /* 24 */:
            case 25:
            case 27:
                if (this.code.m10k(i)) {
                    throw new IllegalStateException();
                }
                return iM9C;
            default:
                throw new IllegalStateException();
        }
    }

    private void handle50BinOp(List<Operation> list, State state, int i, Expression.BinaryOperation binaryOperation) {
        list.add(new RegisterSet(i, this.code.m5A(i), Expression.make(binaryOperation, state.f21r.getKExpression(this.code.m7B(i), i), state.f21r.getKExpression(this.code.m9C(i), i))));
    }

    private void handle54BinKOp(List<Operation> list, State state, int i, Expression.BinaryOperation binaryOperation) {
        int i2 = i + 1;
        Code code = this.code;
        if (i2 > code.length || code.m11op(i2) != EnumC0015Op.MMBINK) {
            throw new IllegalStateException();
        }
        Expression expression = state.f21r.getExpression(this.code.m7B(i), i);
        Expression constantExpression = this.f20f.getConstantExpression(this.code.m9C(i));
        if (this.code.m10k(i2)) {
            constantExpression = expression;
            expression = constantExpression;
        }
        list.add(new RegisterSet(i, this.code.m5A(i), Expression.make(binaryOperation, expression, constantExpression)));
    }

    private void handle54BinOp(List<Operation> list, State state, int i, Expression.BinaryOperation binaryOperation) {
        list.add(new RegisterSet(i, this.code.m5A(i), Expression.make(binaryOperation, state.f21r.getExpression(this.code.m7B(i), i), state.f21r.getExpression(this.code.m9C(i), i))));
    }

    private void handleInitialDeclares(Output output) {
        ArrayList arrayList = new ArrayList(this.declList.length);
        int i = this.params;
        int i2 = C00143.$SwitchMap$unluac$Version$VarArgType[getVersion().varargtype.get().ordinal()];
        if (i2 == 1 || i2 == 2) {
            i += this.vararg & 1;
        }
        while (true) {
            Declaration[] declarationArr = this.declList;
            if (i >= declarationArr.length) {
                break;
            }
            Declaration declaration = declarationArr[i];
            if (declaration.begin == 0) {
                arrayList.add(declaration);
            }
            i++;
        }
        if (arrayList.size() > 0) {
            output.print("local ");
            output.print(((Declaration) arrayList.get(0)).name);
            for (int i3 = 1; i3 < arrayList.size(); i3++) {
                output.print(", ");
                output.print(((Declaration) arrayList.get(i3)).name);
            }
            output.println();
        }
    }

    private void handleSetList(List<Operation> list, State state, int i, int i2, int i3, int i4) {
        Expression value = state.f21r.getValue(i2, i);
        for (int i5 = 1; i5 <= i3; i5++) {
            int i6 = i2 + i5;
            list.add(new TableSet(i, value, ConstantExpression.createInteger(i4 + i5), state.f21r.getExpression(i6, i), false, state.f21r.getUpdated(i6, i)));
        }
    }

    private void handleUnaryOp(List<Operation> list, State state, int i, Expression.UnaryOperation unaryOperation) {
        list.add(new RegisterSet(i, this.code.m5A(i), Expression.make(unaryOperation, state.f21r.getExpression(this.code.m7B(i), i))));
    }

    private void handleUnusedConstants(Block block) {
        final HashSet hashSet = new HashSet(this.function.constants.length);
        block.walk(new Walker() { // from class: unluac.decompile.Decompiler.1
            private int nextConstant = 0;

            @Override // unluac.decompile.Walker
            public void visitExpression(Expression expression) {
                int constantIndex;
                int i;
                if (!expression.isConstant() || (constantIndex = expression.getConstantIndex()) < 0) {
                    return;
                }
                while (true) {
                    i = this.nextConstant;
                    if (constantIndex <= i) {
                        break;
                    }
                    Set set = hashSet;
                    this.nextConstant = i + 1;
                    set.add(Integer.valueOf(i));
                }
                if (constantIndex == i) {
                    this.nextConstant = i + 1;
                }
            }
        });
        block.walk(new Walker() { // from class: unluac.decompile.Decompiler.2
            private int nextConstant = 0;

            @Override // unluac.decompile.Walker
            public void visitExpression(Expression expression) {
                int constantIndex;
                if (!expression.isConstant() || (constantIndex = expression.getConstantIndex()) < this.nextConstant) {
                    return;
                }
                this.nextConstant = constantIndex + 1;
            }

            @Override // unluac.decompile.Walker
            public void visitStatement(Statement statement) {
                if (hashSet.contains(Integer.valueOf(this.nextConstant)) && statement.useConstant(Decompiler.this.f20f, this.nextConstant)) {
                    this.nextConstant++;
                }
            }
        });
    }

    private Expression initialExpression(State state, int i, int i2) {
        if (i2 != 1) {
            return state.f21r.getExpression(i, i2 - 1);
        }
        if (i >= this.function.numParams) {
            return ConstantExpression.createNil(i2);
        }
        throw new IllegalStateException();
    }

    private boolean isMoveIntoTarget(Registers registers, int i) {
        boolean zIsLocal;
        if (this.code.isUpvalueDeclaration(i)) {
            return false;
        }
        int i2 = C00143.$SwitchMap$unluac$decompile$Op[this.code.m11op(i).ordinal()];
        if (i2 == 1) {
            return registers.isAssignable(this.code.m5A(i), i) && !registers.isLocal(this.code.m7B(i), i);
        }
        if (i2 == 14 || i2 == 15) {
            zIsLocal = registers.isLocal(this.code.m5A(i), i);
        } else {
            switch (i2) {
                case 22:
                case 26:
                    int iM9C = this.code.m9C(i);
                    if (this.f20f.isConstant(iM9C)) {
                        return false;
                    }
                    zIsLocal = registers.isLocal(iM9C, i);
                    break;
                case 23:
                case Common.MIN_SDK_VERSION /* 24 */:
                case 25:
                case 27:
                    if (this.code.m10k(i)) {
                        return false;
                    }
                    zIsLocal = registers.isLocal(this.code.m9C(i), i);
                    break;
                default:
                    return false;
            }
        }
        return !zIsLocal;
    }

    /* JADX WARN: Code restructure failed: missing block: B:96:0x0210, code lost:
    
        if (r2.isNewLocal(r0, r18) == false) goto L97;
     */
    /* JADX WARN: Multi-variable type inference failed */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private java.util.List<unluac.decompile.operation.Operation> processLine(unluac.decompile.Decompiler.State r17, int r18) {
        /*
            Method dump skipped, instruction units count: 2536
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: unluac.decompile.Decompiler.processLine(unluac.decompile.Decompiler$State, int):java.util.List");
    }

    private Assignment processOperation(State state, Operation operation, int i, int i2, Block block) {
        Registers registers = state.f21r;
        byte[] bArr = state.flags;
        List<Statement> listProcess = operation.process(registers, block);
        Assignment assignment = null;
        boolean z = true;
        if (listProcess.size() == 1) {
            Statement statement = listProcess.get(0);
            assignment = statement instanceof Assignment ? (Assignment) statement : null;
            if (assignment != null) {
                Iterator<Declaration> it = registers.getNewLocals(i, block.closeRegister).iterator();
                do {
                    if (!it.hasNext()) {
                        z = false;
                        break;
                    }
                } while (!assignment.getFirstTarget().isDeclaration(it.next()));
                while (!z && i2 < block.end) {
                    EnumC0015Op enumC0015OpM11op = this.code.m11op(i2);
                    if (!isMoveIntoTarget(registers, i2)) {
                        if (enumC0015OpM11op != EnumC0015Op.MMBIN && enumC0015OpM11op != EnumC0015Op.MMBINI && enumC0015OpM11op != EnumC0015Op.MMBINK && !this.code.isUpvalueDeclaration(i2)) {
                            break;
                        }
                    } else {
                        int i3 = i + 1;
                        assignment.addFirst(getMoveIntoTargetTarget(registers, i2, i3), getMoveIntoTargetValue(registers, i2, i3), i2);
                        bArr[i2] = (byte) (bArr[i2] | Flag.SKIP.bit);
                    }
                    i2++;
                }
                if (i >= 2 && isMoveIntoTarget(registers, i)) {
                    int moveIntoTargetValueRegister = getMoveIntoTargetValueRegister(registers, i, i);
                    int i4 = i - 1;
                    int register = getRegister(i4);
                    if (!registers.isLocal(register, i4)) {
                        while (moveIntoTargetValueRegister < register) {
                            moveIntoTargetValueRegister++;
                            assignment.addExcessValue(registers.getValue(moveIntoTargetValueRegister, i), registers.getUpdated(moveIntoTargetValueRegister, i), moveIntoTargetValueRegister);
                        }
                    }
                }
            }
        }
        Iterator<Statement> it2 = listProcess.iterator();
        while (it2.hasNext()) {
            block.addStatement(it2.next());
        }
        return assignment;
    }

    /* JADX WARN: Code duplicated, block: B:107:0x028f  */
    /* JADX WARN: Code duplicated, block: B:113:0x02a5 A[PHI: r21
      0x02a5: PHI (r21v2 int) = (r21v0 int), (r21v3 int) binds: [B:115:0x02ae, B:112:0x02a3] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:114:0x02a8  */
    /* JADX WARN: Code duplicated, block: B:116:0x02b0  */
    /* JADX WARN: Code duplicated, block: B:121:0x02df  */
    /* JADX WARN: Code duplicated, block: B:123:0x02e7 A[LOOP:4: B:122:0x02e5->B:123:0x02e7, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:124:0x02f7  */
    /* JADX WARN: Code duplicated, block: B:135:0x02f9 A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:82:0x0214  */
    /* JADX WARN: Code duplicated, block: B:84:0x0226  */
    /* JADX WARN: Code duplicated, block: B:85:0x0229  */
    /* JADX WARN: Code duplicated, block: B:91:0x0237  */
    private void processSequence(State state, List<Block> list, int i, int i2) {
        boolean z;
        ArrayList arrayList;
        List<Operation> listAsList;
        List<Declaration> newLocals;
        ArrayList arrayList2;
        List<Declaration> newLocals2;
        int i3;
        List<Operation> listProcessLine;
        Iterator<Operation> it;
        Assignment assignment;
        int i4;
        int i5;
        boolean zIsDeclaration;
        int i6;
        int i7;
        int register;
        int i8;
        int i9;
        Assignment assignment2;
        Assignment assignmentProcessOperation;
        Decompiler decompiler = this;
        Registers registers = state.f21r;
        ArrayList arrayList3 = new ArrayList(list.size());
        ArrayList arrayList4 = new ArrayList(list.size());
        for (Block block : list) {
            if (block.isContainer()) {
                arrayList3.add(block);
            } else {
                arrayList4.add(block);
            }
        }
        Stack stack = new Stack();
        int i10 = 0;
        stack.push((Block) arrayList3.get(0));
        byte[] bArr = state.flags;
        boolean z2 = true;
        boolean[] zArr = new boolean[decompiler.code.length + 1];
        int i11 = 0;
        int i12 = 1;
        int i13 = 1;
        while (true) {
            Assignment assignment3 = null;
            if (((Block) stack.peek()).end <= i13) {
                Operation operationProcess = ((Block) stack.pop()).process(decompiler);
                if (stack.isEmpty()) {
                    return;
                }
                if (operationProcess == null) {
                    throw new IllegalStateException();
                }
                listAsList = Arrays.asList(operationProcess);
                z = z2;
                newLocals = registers.getNewLocals(i13 - 1);
                arrayList = arrayList3;
            } else {
                z = z2;
                List<Declaration> newLocals3 = registers.getNewLocals(i13, ((Block) stack.peek()).closeRegister);
                while (i12 < arrayList3.size() && ((Block) arrayList3.get(i12)).begin <= i13) {
                    int i14 = i12 + 1;
                    Block block2 = (Block) arrayList3.get(i12);
                    if (newLocals3.isEmpty() || !block2.allowsPreDeclare()) {
                        arrayList2 = arrayList3;
                    } else {
                        arrayList2 = arrayList3;
                        if (newLocals3.get(i10).end > block2.scopeEnd() || newLocals3.get(i10).register < block2.closeRegister) {
                            Assignment assignment4 = new Assignment();
                            int i15 = newLocals3.get(i10).end;
                            assignment4.declare(newLocals3.get(i10).begin);
                            while (!newLocals3.isEmpty() && newLocals3.get(0).end == i15) {
                                int i16 = i15;
                                if (block2.closeRegister != -1 && newLocals3.get(0).register >= block2.closeRegister) {
                                    break;
                                }
                                assignment4.addLast(new VariableTarget(newLocals3.get(0)), ConstantExpression.createNil(i13), i13);
                                newLocals3.remove(0);
                                i15 = i16;
                            }
                            ((Block) stack.peek()).addStatement(assignment4);
                        }
                    }
                    if (!block2.hasHeader() && !zArr[i13] && (bArr[i13] & Flag.LABELS.bit) != 0) {
                        ((Block) stack.peek()).addStatement(new Label(i13));
                        zArr[i13] = z;
                    }
                    stack.push(block2);
                    i12 = i14;
                    arrayList3 = arrayList2;
                    i10 = 0;
                }
                arrayList = arrayList3;
                if (!zArr[i13] && (bArr[i13] & Flag.LABELS.bit) != 0) {
                    ((Block) stack.peek()).addStatement(new Label(i13));
                    zArr[i13] = z;
                }
                listAsList = null;
                newLocals = null;
            }
            int i17 = i12;
            Block block3 = (Block) stack.peek();
            registers.startLine(i13);
            if (listAsList == null) {
                if (i11 >= arrayList4.size() || ((Block) arrayList4.get(i11)).begin > i13) {
                    int i18 = i13 + 1;
                    if ((bArr[i13] & Flag.SKIP.bit) != 0 || i13 < i || i13 > i2) {
                        state = state;
                        listProcessLine = Collections.EMPTY_LIST;
                    } else {
                        state = state;
                        listProcessLine = decompiler.processLine(state, i13);
                    }
                    newLocals2 = (i13 < i || i13 > i2) ? null : registers.getNewLocals(i13, block3.closeRegister);
                    i3 = i18;
                } else {
                    listAsList = Arrays.asList(((Block) arrayList4.get(i11)).process(decompiler));
                    i11++;
                }
                it = listProcessLine.iterator();
                while (it.hasNext()) {
                    State state2 = state;
                    assignment2 = assignment3;
                    assignmentProcessOperation = processOperation(state2, it.next(), i13, i3, block3);
                    if (assignmentProcessOperation != null) {
                        assignment3 = assignmentProcessOperation;
                    } else {
                        assignment3 = assignment2;
                    }
                    state = state;
                }
                decompiler = this;
                assignment = assignment3;
                if (assignment != null || newLocals == null) {
                    newLocals = newLocals2;
                }
                if (newLocals != null || newLocals.isEmpty()) {
                    i4 = i3;
                } else {
                    if (assignment == null) {
                        Assignment assignment5 = new Assignment();
                        block3.addStatement(assignment5);
                        assignment = assignment5;
                    } else {
                        Iterator<Declaration> it2 = newLocals.iterator();
                        while (true) {
                            if (it2.hasNext()) {
                                Declaration next = it2.next();
                                if (assignment.assigns(next)) {
                                    i5 = next.end;
                                    break;
                                }
                            }
                        }
                        zIsDeclaration = assignment.isDeclaration();
                        assignment.declare(newLocals.get(0).begin);
                        i6 = newLocals.get(0).register;
                        for (Declaration declaration : newLocals) {
                            int i19 = i6;
                            int i20 = i3;
                            if (i5 != -1 || declaration.end == i5) {
                                i9 = i5;
                                if (declaration.register >= block3.closeRegister) {
                                    assignment.addLast(new VariableTarget(declaration), registers.getValue(declaration.register, i13 + 1), registers.getUpdated(declaration.register, i13 - 1));
                                    i6 = declaration.register;
                                }
                                i3 = i20;
                                i5 = i9;
                                block3 = block3;
                            } else {
                                i9 = i5;
                            }
                            i6 = i19;
                            i3 = i20;
                            i5 = i9;
                            block3 = block3;
                        }
                        i7 = i6;
                        i4 = i3;
                        if (!zIsDeclaration) {
                            register = decompiler.getRegister(i13);
                            i8 = i7;
                            while (i8 < register) {
                                i8++;
                                assignment.addExcessValue(registers.getValue(i8, i13 + 1), registers.getUpdated(i8, i13), i8);
                            }
                        }
                    }
                    i5 = -1;
                    zIsDeclaration = assignment.isDeclaration();
                    assignment.declare(newLocals.get(0).begin);
                    i6 = newLocals.get(0).register;
                    while (r14.hasNext()) {
                        int i110 = i6;
                        int i21 = i3;
                        if (i5 != -1) {
                            i9 = i5;
                            if (declaration.register >= block3.closeRegister) {
                                assignment.addLast(new VariableTarget(declaration), registers.getValue(declaration.register, i13 + 1), registers.getUpdated(declaration.register, i13 - 1));
                                i6 = declaration.register;
                            } else {
                                i6 = i110;
                            }
                        } else {
                            i9 = i5;
                            if (declaration.register >= block3.closeRegister) {
                                assignment.addLast(new VariableTarget(declaration), registers.getValue(declaration.register, i13 + 1), registers.getUpdated(declaration.register, i13 - 1));
                                i6 = declaration.register;
                            } else {
                                i6 = i110;
                            }
                        }
                        i3 = i21;
                        i5 = i9;
                        block3 = block3;
                    }
                    i7 = i6;
                    i4 = i3;
                    if (!zIsDeclaration) {
                        register = decompiler.getRegister(i13);
                        i8 = i7;
                        while (i8 < register) {
                            i8++;
                            assignment.addExcessValue(registers.getValue(i8, i13 + 1), registers.getUpdated(i8, i13), i8);
                        }
                    }
                }
                z2 = z;
                i12 = i17;
                arrayList3 = arrayList;
                i13 = i4;
                i11 = i11;
                i10 = 0;
            } else {
                i11 = i11;
            }
            listProcessLine = listAsList;
            newLocals2 = null;
            i3 = i13;
            it = listProcessLine.iterator();
            while (it.hasNext()) {
                State state3 = state;
                assignment2 = assignment3;
                assignmentProcessOperation = processOperation(state3, it.next(), i13, i3, block3);
                if (assignmentProcessOperation != null) {
                    assignment3 = assignmentProcessOperation;
                } else {
                    assignment3 = assignment2;
                }
                state = state;
            }
            decompiler = this;
            assignment = assignment3;
            if (assignment != null) {
                newLocals = newLocals2;
            } else {
                newLocals = newLocals2;
            }
            if (newLocals != null) {
                i4 = i3;
            } else {
                i4 = i3;
            }
            z2 = z;
            i12 = i17;
            arrayList3 = arrayList;
            i13 = i4;
            i11 = i11;
            i10 = 0;
        }
    }

    public State decompile() {
        int i;
        State state = new State();
        state.f21r = new Registers(this.registers, this.length, this.declList, this.f20f, getNoDebug());
        ControlFlowHandler.Result resultProcess = ControlFlowHandler.process(this, state.f21r);
        List<Block> list = resultProcess.blocks;
        state.outer = list.get(0);
        state.flags = new byte[this.code.length + 1];
        int i2 = 1;
        while (true) {
            i = this.code.length;
            if (i2 > i) {
                break;
            }
            if (resultProcess.labels[i2]) {
                byte[] bArr = state.flags;
                bArr[i2] = (byte) (bArr[i2] | Flag.LABELS.bit);
            }
            i2++;
        }
        processSequence(state, list, 1, i);
        Iterator<Block> it = list.iterator();
        while (it.hasNext()) {
            it.next().resolve(state.f21r);
        }
        handleUnusedConstants(state.outer);
        return state;
    }

    public Configuration getConfiguration() {
        return this.function.header.config;
    }

    public boolean getNoDebug() {
        LFunction lFunction = this.function;
        Configuration.VariableMode variableMode = lFunction.header.config.variable;
        if (variableMode != Configuration.VariableMode.NODEBUG) {
            return lFunction.stripped && variableMode == Configuration.VariableMode.DEFAULT;
        }
        return true;
    }

    public int getRegister(int i) {
        while (true) {
            if (!this.code.isUpvalueDeclaration(i) && this.code.m11op(i) != EnumC0015Op.EXTRAARG && this.code.m11op(i) != EnumC0015Op.EXTRABYTE) {
                return this.code.register(i);
            }
            if (i == 1) {
                return -1;
            }
            i--;
        }
    }

    public Version getVersion() {
        return this.function.header.version;
    }

    public boolean hasStatement(int i, int i2) {
        if (i > i2) {
            return false;
        }
        State state = new State();
        state.f21r = new Registers(this.registers, this.length, this.declList, this.f20f, getNoDebug());
        state.outer = new OuterBlock(this.function, this.code.length);
        DoEndBlock doEndBlock = new DoEndBlock(this.function, i, i2 + 1);
        state.flags = new byte[this.code.length + 1];
        processSequence(state, Arrays.asList(state.outer, doEndBlock), 1, this.code.length);
        return !doEndBlock.isEmpty();
    }

    public void print(State state) {
        print(state, new Output());
    }

    public Decompiler(LFunction lFunction, Declaration[] declarationArr, int i) {
        this.f20f = new Function(lFunction);
        this.function = lFunction;
        this.registers = lFunction.maximumStackSize;
        int length = lFunction.code.length;
        this.length = length;
        this.code = new Code(lFunction);
        int i2 = 0;
        if (!lFunction.stripped && getConfiguration().variable != Configuration.VariableMode.NODEBUG) {
            LLocal[] lLocalArr = lFunction.locals;
            int length2 = lLocalArr.length;
            int i3 = lFunction.numParams;
            if (length2 < i3) {
                this.declList = new Declaration[i3];
                int i4 = 0;
                while (true) {
                    Declaration[] declarationArr2 = this.declList;
                    if (i4 >= declarationArr2.length) {
                        break;
                    }
                    declarationArr2[i4] = new Declaration("_ARG_" + i4 + "_", 0, this.length - 1);
                    i4++;
                }
            } else {
                this.declList = new Declaration[lLocalArr.length];
                while (true) {
                    Declaration[] declarationArr3 = this.declList;
                    if (i2 >= declarationArr3.length) {
                        break;
                    }
                    declarationArr3[i2] = new Declaration(lFunction.locals[i2], this.code);
                    i2++;
                }
            }
        } else if (getConfiguration().variable == Configuration.VariableMode.FINDER) {
            this.declList = VariableFinder.process(this, lFunction.numParams, lFunction.maximumStackSize);
        } else {
            this.declList = new Declaration[lFunction.maximumStackSize];
            int iIntValue = lFunction.header.version.outerblockscopeadjustment.get().intValue() + length;
            int i5 = 0;
            while (i5 < Math.min(lFunction.numParams, lFunction.maximumStackSize)) {
                this.declList[i5] = new Declaration("A" + i5 + "_" + lFunction.level, 0, iIntValue);
                i5++;
            }
            if (getVersion().varargtype.get() != Version.VarArgType.ELLIPSIS && (lFunction.vararg & 1) != 0 && i5 < lFunction.maximumStackSize) {
                this.declList[i5] = new Declaration("arg", 0, iIntValue);
                i5++;
            }
            while (i5 < lFunction.maximumStackSize) {
                this.declList[i5] = new Declaration("L" + i5 + "_" + lFunction.level, 0, iIntValue);
                i5++;
            }
        }
        this.upvalues = new Upvalues(lFunction, declarationArr, i);
        this.functions = lFunction.functions;
        this.params = lFunction.numParams;
        this.vararg = lFunction.vararg;
    }

    public void print(State state, OutputProvider outputProvider) {
        print(state, new Output(outputProvider));
    }

    public void print(State state, Output output) {
        handleInitialDeclares(output);
        state.outer.print(this, output);
    }
}
