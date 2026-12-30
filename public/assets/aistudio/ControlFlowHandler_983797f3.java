package unluac.decompile;

import com.chaquo.python.internal.Common;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import unluac.Version;
import unluac.decompile.block.AlwaysLoop;
import unluac.decompile.block.Block;
import unluac.decompile.block.Break;
import unluac.decompile.block.DoEndBlock;
import unluac.decompile.block.ElseEndBlock;
import unluac.decompile.block.ForBlock50;
import unluac.decompile.block.ForBlock51;
import unluac.decompile.block.Goto;
import unluac.decompile.block.IfThenElseBlock;
import unluac.decompile.block.IfThenEndBlock;
import unluac.decompile.block.OnceLoop;
import unluac.decompile.block.OuterBlock;
import unluac.decompile.block.RepeatBlock;
import unluac.decompile.block.SetBlock;
import unluac.decompile.block.TForBlock;
import unluac.decompile.block.WhileBlock50;
import unluac.decompile.block.WhileBlock51;
import unluac.decompile.condition.AndCondition;
import unluac.decompile.condition.BinaryCondition;
import unluac.decompile.condition.Condition;
import unluac.decompile.condition.ConstantCondition;
import unluac.decompile.condition.FinalSetCondition;
import unluac.decompile.condition.FixedCondition;
import unluac.decompile.condition.OrCondition;
import unluac.decompile.condition.TestCondition;
import unluac.decompile.expression.Expression;
import unluac.parse.LFloatNumber;
import unluac.parse.LFunction;
import unluac.test.TestFile;
import unluac.util.Stack;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class ControlFlowHandler {
    public static boolean verbose;

    /* JADX INFO: renamed from: unluac.decompile.ControlFlowHandler$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00111 {
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$Op;

        static {
            int[] iArr = new int[EnumC0015Op.values().length];
            $SwitchMap$unluac$decompile$Op = iArr;
            try {
                iArr[EnumC0015Op.f22EQ.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f24LT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f23LE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EQ54.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LT54.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LE54.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EQK.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EQI.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LTI.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LEI.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GTI.ordinal()] = 11;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GEI.ordinal()] = 12;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TEST50.ordinal()] = 13;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TEST.ordinal()] = 14;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TEST54.ordinal()] = 15;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TESTSET.ordinal()] = 16;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TESTSET54.ordinal()] = 17;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP.ordinal()] = 18;
            } catch (NoSuchFieldError unused18) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP52.ordinal()] = 19;
            } catch (NoSuchFieldError unused19) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP54.ordinal()] = 20;
            } catch (NoSuchFieldError unused20) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORPREP.ordinal()] = 21;
            } catch (NoSuchFieldError unused21) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORPREP54.ordinal()] = 22;
            } catch (NoSuchFieldError unused22) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORPREP.ordinal()] = 23;
            } catch (NoSuchFieldError unused23) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORPREP54.ordinal()] = 24;
            } catch (NoSuchFieldError unused24) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MOVE.ordinal()] = 25;
            } catch (NoSuchFieldError unused25) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADI.ordinal()] = 26;
            } catch (NoSuchFieldError unused26) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADF.ordinal()] = 27;
            } catch (NoSuchFieldError unused27) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADK.ordinal()] = 28;
            } catch (NoSuchFieldError unused28) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADKX.ordinal()] = 29;
            } catch (NoSuchFieldError unused29) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADBOOL.ordinal()] = 30;
            } catch (NoSuchFieldError unused30) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADFALSE.ordinal()] = 31;
            } catch (NoSuchFieldError unused31) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADTRUE.ordinal()] = 32;
            } catch (NoSuchFieldError unused32) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LFALSESKIP.ordinal()] = 33;
            } catch (NoSuchFieldError unused33) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETGLOBAL.ordinal()] = 34;
            } catch (NoSuchFieldError unused34) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETUPVAL.ordinal()] = 35;
            } catch (NoSuchFieldError unused35) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABUP.ordinal()] = 36;
            } catch (NoSuchFieldError unused36) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABUP54.ordinal()] = 37;
            } catch (NoSuchFieldError unused37) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABLE.ordinal()] = 38;
            } catch (NoSuchFieldError unused38) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABLE54.ordinal()] = 39;
            } catch (NoSuchFieldError unused39) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETI.ordinal()] = 40;
            } catch (NoSuchFieldError unused40) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETFIELD.ordinal()] = 41;
            } catch (NoSuchFieldError unused41) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE50.ordinal()] = 42;
            } catch (NoSuchFieldError unused42) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE.ordinal()] = 43;
            } catch (NoSuchFieldError unused43) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE54.ordinal()] = 44;
            } catch (NoSuchFieldError unused44) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADD.ordinal()] = 45;
            } catch (NoSuchFieldError unused45) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SUB.ordinal()] = 46;
            } catch (NoSuchFieldError unused46) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MUL.ordinal()] = 47;
            } catch (NoSuchFieldError unused47) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DIV.ordinal()] = 48;
            } catch (NoSuchFieldError unused48) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.IDIV.ordinal()] = 49;
            } catch (NoSuchFieldError unused49) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MOD.ordinal()] = 50;
            } catch (NoSuchFieldError unused50) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.POW.ordinal()] = 51;
            } catch (NoSuchFieldError unused51) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BAND.ordinal()] = 52;
            } catch (NoSuchFieldError unused52) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BOR.ordinal()] = 53;
            } catch (NoSuchFieldError unused53) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BXOR.ordinal()] = 54;
            } catch (NoSuchFieldError unused54) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHL.ordinal()] = 55;
            } catch (NoSuchFieldError unused55) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHR.ordinal()] = 56;
            } catch (NoSuchFieldError unused56) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.UNM.ordinal()] = 57;
            } catch (NoSuchFieldError unused57) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NOT.ordinal()] = 58;
            } catch (NoSuchFieldError unused58) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LEN.ordinal()] = 59;
            } catch (NoSuchFieldError unused59) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BNOT.ordinal()] = 60;
            } catch (NoSuchFieldError unused60) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CONCAT.ordinal()] = 61;
            } catch (NoSuchFieldError unused61) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CONCAT54.ordinal()] = 62;
            } catch (NoSuchFieldError unused62) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CLOSURE.ordinal()] = 63;
            } catch (NoSuchFieldError unused63) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADD54.ordinal()] = 64;
            } catch (NoSuchFieldError unused64) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SUB54.ordinal()] = 65;
            } catch (NoSuchFieldError unused65) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MUL54.ordinal()] = 66;
            } catch (NoSuchFieldError unused66) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DIV54.ordinal()] = 67;
            } catch (NoSuchFieldError unused67) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.IDIV54.ordinal()] = 68;
            } catch (NoSuchFieldError unused68) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MOD54.ordinal()] = 69;
            } catch (NoSuchFieldError unused69) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.POW54.ordinal()] = 70;
            } catch (NoSuchFieldError unused70) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BAND54.ordinal()] = 71;
            } catch (NoSuchFieldError unused71) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BOR54.ordinal()] = 72;
            } catch (NoSuchFieldError unused72) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BXOR54.ordinal()] = 73;
            } catch (NoSuchFieldError unused73) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHL54.ordinal()] = 74;
            } catch (NoSuchFieldError unused74) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHR54.ordinal()] = 75;
            } catch (NoSuchFieldError unused75) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADDK.ordinal()] = 76;
            } catch (NoSuchFieldError unused76) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SUBK.ordinal()] = 77;
            } catch (NoSuchFieldError unused77) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MULK.ordinal()] = 78;
            } catch (NoSuchFieldError unused78) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DIVK.ordinal()] = 79;
            } catch (NoSuchFieldError unused79) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.IDIVK.ordinal()] = 80;
            } catch (NoSuchFieldError unused80) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MODK.ordinal()] = 81;
            } catch (NoSuchFieldError unused81) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.POWK.ordinal()] = 82;
            } catch (NoSuchFieldError unused82) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BANDK.ordinal()] = 83;
            } catch (NoSuchFieldError unused83) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BORK.ordinal()] = 84;
            } catch (NoSuchFieldError unused84) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.BXORK.ordinal()] = 85;
            } catch (NoSuchFieldError unused85) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADDI.ordinal()] = 86;
            } catch (NoSuchFieldError unused86) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHLI.ordinal()] = 87;
            } catch (NoSuchFieldError unused87) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SHRI.ordinal()] = 88;
            } catch (NoSuchFieldError unused88) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MMBIN.ordinal()] = 89;
            } catch (NoSuchFieldError unused89) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MMBINI.ordinal()] = 90;
            } catch (NoSuchFieldError unused90) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MMBINK.ordinal()] = 91;
            } catch (NoSuchFieldError unused91) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADNIL.ordinal()] = 92;
            } catch (NoSuchFieldError unused92) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADNIL52.ordinal()] = 93;
            } catch (NoSuchFieldError unused93) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETGLOBAL.ordinal()] = 94;
            } catch (NoSuchFieldError unused94) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETUPVAL.ordinal()] = 95;
            } catch (NoSuchFieldError unused95) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABUP.ordinal()] = 96;
            } catch (NoSuchFieldError unused96) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABUP54.ordinal()] = 97;
            } catch (NoSuchFieldError unused97) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TAILCALL.ordinal()] = 98;
            } catch (NoSuchFieldError unused98) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TAILCALL54.ordinal()] = 99;
            } catch (NoSuchFieldError unused99) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN.ordinal()] = 100;
            } catch (NoSuchFieldError unused100) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN54.ordinal()] = 101;
            } catch (NoSuchFieldError unused101) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN0.ordinal()] = 102;
            } catch (NoSuchFieldError unused102) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN1.ordinal()] = 103;
            } catch (NoSuchFieldError unused103) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORLOOP.ordinal()] = 104;
            } catch (NoSuchFieldError unused104) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.FORLOOP54.ordinal()] = 105;
            } catch (NoSuchFieldError unused105) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORCALL.ordinal()] = 106;
            } catch (NoSuchFieldError unused106) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORCALL54.ordinal()] = 107;
            } catch (NoSuchFieldError unused107) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORLOOP.ordinal()] = 108;
            } catch (NoSuchFieldError unused108) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORLOOP52.ordinal()] = 109;
            } catch (NoSuchFieldError unused109) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TFORLOOP54.ordinal()] = 110;
            } catch (NoSuchFieldError unused110) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CLOSE.ordinal()] = 111;
            } catch (NoSuchFieldError unused111) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TBC.ordinal()] = 112;
            } catch (NoSuchFieldError unused112) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SELF.ordinal()] = 113;
            } catch (NoSuchFieldError unused113) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SELF54.ordinal()] = 114;
            } catch (NoSuchFieldError unused114) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST50.ordinal()] = 115;
            } catch (NoSuchFieldError unused115) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLISTO.ordinal()] = 116;
            } catch (NoSuchFieldError unused116) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST.ordinal()] = 117;
            } catch (NoSuchFieldError unused117) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST52.ordinal()] = 118;
            } catch (NoSuchFieldError unused118) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST54.ordinal()] = 119;
            } catch (NoSuchFieldError unused119) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.VARARGPREP.ordinal()] = 120;
            } catch (NoSuchFieldError unused120) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EXTRAARG.ordinal()] = 121;
            } catch (NoSuchFieldError unused121) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.EXTRABYTE.ordinal()] = 122;
            } catch (NoSuchFieldError unused122) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CALL.ordinal()] = 123;
            } catch (NoSuchFieldError unused123) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.VARARG.ordinal()] = 124;
            } catch (NoSuchFieldError unused124) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.VARARG54.ordinal()] = 125;
            } catch (NoSuchFieldError unused125) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABLE.ordinal()] = 126;
            } catch (NoSuchFieldError unused126) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABLE54.ordinal()] = 127;
            } catch (NoSuchFieldError unused127) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETI.ordinal()] = 128;
            } catch (NoSuchFieldError unused128) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETFIELD.ordinal()] = 129;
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
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class Branch implements Comparable<Branch> {
        public Condition cond;
        public FinalSetCondition finalset;
        public int line;
        public int line2;
        public Branch next;
        public Branch previous;
        public int targetFirst;
        public int targetSecond;
        public Type type;
        public boolean inverseValue = false;
        public int target = -1;

        /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
        public enum Type {
            comparison,
            test,
            testset,
            finalset,
            jump
        }

        public Branch(int i, int i2, Type type, Condition condition, int i3, int i4, FinalSetCondition finalSetCondition) {
            this.line = i;
            this.line2 = i2;
            this.type = type;
            this.cond = condition;
            this.targetFirst = i3;
            this.targetSecond = i4;
            this.finalset = finalSetCondition;
        }

        @Override // java.lang.Comparable
        public int compareTo(Branch branch) {
            return this.line - branch.line;
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class Result {
        public List<Block> blocks;
        public boolean[] labels;

        public Result(State state) {
            this.blocks = state.blocks;
            this.labels = state.labels;
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class State {
        public Branch begin_branch;
        public List<Block> blocks;
        public Branch[] branches;
        public Code code;

        /* JADX INFO: renamed from: d */
        public Decompiler f18d;
        public Branch end_branch;
        public ArrayList<List<Branch>> finalsetbranches;
        public LFunction function;
        public boolean[] labels;

        /* JADX INFO: renamed from: r */
        public Registers f19r;
        public int[] resolved;
        public boolean[] reverse_targets;
        public Branch[] setbranches;

        private State() {
        }

        public /* synthetic */ State(int i) {
            this();
        }
    }

    private ControlFlowHandler() {
    }

    private static boolean adjacent(State state, Branch branch, Branch branch2) {
        FinalSetCondition finalSetCondition = branch2.finalset;
        if (finalSetCondition != null && branch.finalset == finalSetCondition) {
            return true;
        }
        if (branch == null) {
            return false;
        }
        int i = branch.targetFirst;
        int i2 = branch2.line;
        boolean z = i <= i2;
        if (z) {
            return (has_statement(state, i, i2 - 1) || state.reverse_targets[branch2.line]) ? false : true;
        }
        return z;
    }

    private static Branch combine_assignment(State state, Branch branch) {
        Branch branchCombine_assignment_helper = branch;
        for (Branch branch2 = branch.previous; branch2 != null && branchCombine_assignment_helper == branch; branch2 = branch2.previous) {
            branchCombine_assignment_helper = combine_assignment_helper(state, branch2, branch);
            if (branch.cond != branch.finalset && branch2.cond != branch2.finalset && branch2.targetSecond > branch.targetFirst) {
                return branchCombine_assignment_helper;
            }
        }
        return branchCombine_assignment_helper;
    }

    private static Branch combine_assignment_helper(State state, Branch branch, Branch branch2) {
        Branch branchCombine_assignment;
        String str;
        boolean z;
        Branch branchCombine_assignment2;
        if (adjacent(state, branch, branch2)) {
            int i = branch2.target;
            if (i == -1) {
                throw new IllegalStateException();
            }
            if (is_conditional(branch) && is_assignment(branch2) && branch.targetSecond == branch2.targetFirst) {
                boolean z2 = branch.inverseValue;
                if (verbose) {
                    PrintStream printStream = System.err;
                    str = z2 ? "or" : "and";
                    printStream.println("bridge " + str + " " + branch2.line + " " + branch.line);
                }
                Branch branchCombine_conditional = combine_conditional(state, branch);
                if (z2 != branchCombine_conditional.inverseValue) {
                    throw new IllegalStateException();
                }
                Branch branch3 = new Branch(branchCombine_conditional.line, branch2.line2, branch2.type, !branch2.inverseValue ? new OrCondition(branchCombine_conditional.cond.inverse(), branch2.cond) : new AndCondition(branchCombine_conditional.cond, branch2.cond), branch2.targetFirst, branch2.targetSecond, branch2.finalset);
                branch3.inverseValue = branch2.inverseValue;
                branch3.target = i;
                replace_branch(state, branchCombine_conditional, branch2, branch3);
                return combine_assignment(state, branch3);
            }
            if (is_assignment(branch, i) && is_assignment(branch2) && (z = branch.inverseValue) == branch2.inverseValue && branch.targetSecond == branch2.targetSecond) {
                if (verbose) {
                    PrintStream printStream2 = System.err;
                    str = z ? "or" : "and";
                    printStream2.println("assign " + str + " " + branch2.line + " " + branch.line);
                }
                if (is_conditional(branch)) {
                    branchCombine_assignment2 = combine_conditional(state, branch);
                    if (branchCombine_assignment2.inverseValue) {
                        branchCombine_assignment2.cond = branchCombine_assignment2.cond.inverse();
                    }
                } else {
                    boolean z3 = branch.inverseValue;
                    branchCombine_assignment2 = combine_assignment(state, branch);
                    if (z3 != branchCombine_assignment2.inverseValue) {
                        throw new IllegalStateException();
                    }
                }
                Branch branch4 = new Branch(branchCombine_assignment2.line, branch2.line2, branch2.type, branchCombine_assignment2.inverseValue ? new OrCondition(branchCombine_assignment2.cond, branch2.cond) : new AndCondition(branchCombine_assignment2.cond, branch2.cond), branch2.targetFirst, branch2.targetSecond, branch2.finalset);
                branch4.inverseValue = branch2.inverseValue;
                branch4.target = i;
                replace_branch(state, branchCombine_assignment2, branch2, branch4);
                return combine_assignment(state, branch4);
            }
            if (is_assignment(branch, i) && branch2.type == Branch.Type.finalset && branch.targetSecond == branch2.targetSecond) {
                FinalSetCondition finalSetCondition = branch.finalset;
                if (finalSetCondition != null && finalSetCondition != branch2.finalset) {
                    for (Branch branch5 = branch.next; branch5 != null; branch5 = branch5.next) {
                        if (branch5.cond == branch.finalset) {
                            remove_branch(state, branch5);
                            break;
                        }
                    }
                }
                if (is_conditional(branch)) {
                    branchCombine_assignment = combine_conditional(state, branch);
                    if (branchCombine_assignment.inverseValue) {
                        branchCombine_assignment.cond = branchCombine_assignment.cond.inverse();
                    }
                } else {
                    boolean z4 = branch.inverseValue;
                    branchCombine_assignment = combine_assignment(state, branch);
                    if (z4 != branchCombine_assignment.inverseValue) {
                        throw new IllegalStateException();
                    }
                }
                if (verbose) {
                    PrintStream printStream3 = System.err;
                    str = branchCombine_assignment.inverseValue ? "or" : "and";
                    printStream3.println("final assign " + str + " " + branch2.line + " " + branchCombine_assignment.line);
                }
                Branch branch6 = new Branch(branchCombine_assignment.line, branch2.line2, Branch.Type.finalset, branchCombine_assignment.inverseValue ? new OrCondition(branchCombine_assignment.cond, branch2.cond) : new AndCondition(branchCombine_assignment.cond, branch2.cond), branch2.targetFirst, branch2.targetSecond, branch2.finalset);
                branch6.target = i;
                replace_branch(state, branchCombine_assignment, branch2, branch6);
                return combine_assignment(state, branch6);
            }
        }
        return branch2;
    }

    private static void combine_branches(State state) {
        Branch branch = state.end_branch;
        while (branch != null) {
            branch = combine_left(state, branch).previous;
        }
    }

    private static Branch combine_conditional(State state, Branch branch) {
        Branch branch2 = branch.previous;
        while (branch2 != null && branch2.line > branch.line) {
            branch2 = branch2.previous;
        }
        Branch branchCombine_conditional_helper = branch;
        while (branch2 != null && branchCombine_conditional_helper == branch && adjacent(state, branch2, branch)) {
            branchCombine_conditional_helper = combine_conditional_helper(state, branch2, branch);
            if (branch2.targetSecond > branch.targetFirst) {
                return branchCombine_conditional_helper;
            }
            branch2 = branch2.previous;
        }
        return branchCombine_conditional_helper;
    }

    private static Branch combine_conditional_helper(State state, Branch branch, Branch branch2) {
        if (is_conditional(branch) && is_conditional(branch2)) {
            int i = branch.targetSecond;
            if (is_jmp(state, branch2.targetFirst) && state.code.target(branch2.targetFirst) == i) {
                i = branch2.targetFirst;
            }
            if (i == branch2.targetFirst) {
                Branch branchCombine_conditional = combine_conditional(state, branch);
                Branch branch3 = new Branch(branchCombine_conditional.line, branch2.line2, Branch.Type.comparison, new OrCondition(branchCombine_conditional.cond.inverse(), branch2.cond), branch2.targetFirst, branch2.targetSecond, branch2.finalset);
                branch3.inverseValue = branch2.inverseValue;
                if (verbose) {
                    System.err.println("conditional or " + branch3.line);
                }
                replace_branch(state, branchCombine_conditional, branch2, branch3);
                return combine_conditional(state, branch3);
            }
            if (i == branch2.targetSecond) {
                Branch branchCombine_conditional2 = combine_conditional(state, branch);
                Branch branch4 = new Branch(branchCombine_conditional2.line, branch2.line2, Branch.Type.comparison, new AndCondition(branchCombine_conditional2.cond, branch2.cond), branch2.targetFirst, branch2.targetSecond, branch2.finalset);
                branch4.inverseValue = branch2.inverseValue;
                if (verbose) {
                    System.err.println("conditional and " + branch4.line);
                }
                replace_branch(state, branchCombine_conditional2, branch2, branch4);
                return combine_conditional(state, branch4);
            }
        }
        return branch2;
    }

    private static Branch combine_left(State state, Branch branch) {
        if (is_conditional(branch)) {
            return combine_conditional(state, branch);
        }
        return (is_assignment(branch) || branch.type == Branch.Type.finalset) ? combine_assignment(state, branch) : branch;
    }

    private static Block enclosing_block(State state, int i) {
        Block block = null;
        for (Block block2 : state.blocks) {
            if (block2.contains(i) && (block == null || block.contains(block2))) {
                block = block2;
            }
        }
        return block;
    }

    private static Block enclosing_breakable_block(State state, int i) {
        Block block = null;
        for (Block block2 : state.blocks) {
            if (block2.contains(i) && block2.breakable() && (block == null || block.contains(block2))) {
                block = block2;
            }
        }
        return block;
    }

    private static Block enclosing_unprotected_block(State state, int i) {
        Block block = null;
        for (Block block2 : state.blocks) {
            if (block2.contains(i) && block2.isUnprotected() && (block == null || block.contains(block2))) {
                block = block2;
            }
        }
        return block;
    }

    private static void find_branches(State state) {
        Code code = state.code;
        int i = code.length;
        state.branches = new Branch[i + 1];
        state.setbranches = new Branch[i + 1];
        state.finalsetbranches = new ArrayList<>(state.code.length + 1);
        for (int i2 = 0; i2 <= state.code.length; i2++) {
            state.finalsetbranches.add(null);
        }
        boolean[] zArr = new boolean[code.length + 1];
        int i3 = 1;
        while (i3 <= code.length) {
            if (!zArr[i3]) {
                switch (C00111.$SwitchMap$unluac$decompile$Op[code.m11op(i3).ordinal()]) {
                    case 1:
                    case 2:
                    case Expression.PRECEDENCE_COMPARE /* 3 */:
                        state = state;
                        BinaryCondition.Operator operator = BinaryCondition.Operator.EQ;
                        if (code.m11op(i3) == EnumC0015Op.f24LT) {
                            operator = BinaryCondition.Operator.LT;
                        }
                        if (code.m11op(i3) == EnumC0015Op.f23LE) {
                            operator = BinaryCondition.Operator.LE;
                        }
                        Condition.OperandType operandType = Condition.OperandType.RK;
                        process_condition(state, zArr, i3, new BinaryCondition(operator, i3, new Condition.Operand(operandType, code.m7B(i3)), new Condition.Operand(operandType, code.m9C(i3))), code.m5A(i3) != 0);
                        continue;
                        i3++;
                        state = state;
                        break;
                    case 4:
                    case Expression.PRECEDENCE_BXOR /* 5 */:
                    case Expression.PRECEDENCE_BAND /* 6 */:
                        state = state;
                        BinaryCondition.Operator operator2 = BinaryCondition.Operator.EQ;
                        if (code.m11op(i3) == EnumC0015Op.LT54) {
                            operator2 = BinaryCondition.Operator.LT;
                        }
                        if (code.m11op(i3) == EnumC0015Op.LE54) {
                            operator2 = BinaryCondition.Operator.LE;
                        }
                        Condition.OperandType operandType2 = Condition.OperandType.R;
                        process_condition(state, zArr, i3, new BinaryCondition(operator2, i3, new Condition.Operand(operandType2, code.m5A(i3)), new Condition.Operand(operandType2, code.m7B(i3))), code.m10k(i3));
                        continue;
                        i3++;
                        state = state;
                        break;
                    case Expression.PRECEDENCE_SHIFT /* 7 */:
                        state = state;
                        process_condition(state, zArr, i3, new BinaryCondition(BinaryCondition.Operator.EQ, i3, new Condition.Operand(Condition.OperandType.K, code.m7B(i3)), new Condition.Operand(Condition.OperandType.R, code.m5A(i3))), code.m10k(i3));
                        continue;
                        i3++;
                        state = state;
                        break;
                    case 8:
                    case Expression.PRECEDENCE_ADD /* 9 */:
                    case Expression.PRECEDENCE_MUL /* 10 */:
                    case Expression.PRECEDENCE_UNARY /* 11 */:
                    case Expression.PRECEDENCE_POW /* 12 */:
                        state = state;
                        BinaryCondition.Operator operator3 = BinaryCondition.Operator.EQ;
                        BinaryCondition.Operator operator4 = code.m11op(i3) == EnumC0015Op.LTI ? BinaryCondition.Operator.LT : operator3;
                        if (code.m11op(i3) == EnumC0015Op.LEI) {
                            operator4 = BinaryCondition.Operator.LE;
                        }
                        if (code.m11op(i3) == EnumC0015Op.GTI) {
                            operator4 = BinaryCondition.Operator.GT;
                        }
                        if (code.m11op(i3) == EnumC0015Op.GEI) {
                            operator4 = BinaryCondition.Operator.GE;
                        }
                        Condition.OperandType operandType3 = code.m9C(i3) != 0 ? Condition.OperandType.F : Condition.OperandType.I;
                        Condition.Operand operand = new Condition.Operand(Condition.OperandType.R, code.m5A(i3));
                        Condition.Operand operand2 = new Condition.Operand(operandType3, code.m12sB(i3));
                        if (operator4 == operator3) {
                            operand2 = operand;
                            operand = operand2;
                        }
                        process_condition(state, zArr, i3, new BinaryCondition(operator4, i3, operand, operand2), code.m10k(i3));
                        continue;
                        i3++;
                        state = state;
                        break;
                    case Expression.PRECEDENCE_ATOMIC /* 13 */:
                        state = state;
                        TestCondition testCondition = new TestCondition(i3, code.m7B(i3));
                        int iTarget = code.target(i3 + 1);
                        if (code.m5A(i3) == code.m7B(i3)) {
                            handle_test(state, zArr, i3, testCondition, iTarget, code.m9C(i3) != 0);
                            continue;
                        } else {
                            handle_testset(state, zArr, i3, testCondition, iTarget, code.m5A(i3), code.m9C(i3) != 0);
                        }
                        i3++;
                        state = state;
                        break;
                    case 14:
                        state = state;
                        handle_test(state, zArr, i3, new TestCondition(i3, code.m5A(i3)), code.target(i3 + 1), code.m9C(i3) != 0);
                        continue;
                        i3++;
                        state = state;
                        break;
                    case 15:
                        state = state;
                        handle_test(state, zArr, i3, new TestCondition(i3, code.m5A(i3)), code.target(i3 + 1), code.m10k(i3));
                        continue;
                        i3++;
                        state = state;
                        break;
                    case OpV.LUA54 /* 16 */:
                        state = state;
                        handle_testset(state, zArr, i3, new TestCondition(i3, code.m7B(i3)), code.target(i3 + 1), code.m5A(i3), code.m9C(i3) != 0);
                        continue;
                        i3++;
                        state = state;
                        break;
                    case 17:
                        state = state;
                        handle_testset(state, zArr, i3, new TestCondition(i3, code.m7B(i3)), code.target(i3 + 1), code.m5A(i3), code.m10k(i3));
                        continue;
                        i3++;
                        state = state;
                        break;
                    case 18:
                    case 19:
                    case 20:
                        if (!is_jmp(state, i3)) {
                            break;
                        } else {
                            int iTarget2 = code.target(i3);
                            int i4 = i3;
                            int iFind_loadboolblock = find_loadboolblock(state, iTarget2);
                            if (iFind_loadboolblock >= 1) {
                                state = state;
                                handle_loadboolblock(state, zArr, iFind_loadboolblock, new ConstantCondition(-1, false), i4, iTarget2);
                                i3 = i4;
                            } else {
                                state = state;
                                i3 = i4;
                                insert_branch(state, new Branch(i4, i4, Branch.Type.jump, null, iTarget2, iTarget2, null));
                            }
                        }
                        i3++;
                        state = state;
                        break;
                }
            }
            i3++;
            state = state;
        }
        link_branches(state);
    }

    private static void find_do_blocks(State state, Declaration[] declarationArr) {
        int i;
        int closeLine;
        Block blockEnclosing_block;
        ArrayList arrayList = new ArrayList();
        Iterator<Block> it = state.blocks.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            Block next = it.next();
            if (next.hasCloseLine() && next.getCloseLine() >= 1 && ((blockEnclosing_block = enclosing_block(state, (closeLine = next.getCloseLine()))) == next || blockEnclosing_block.contains(next))) {
                if (is_close(state, closeLine)) {
                    int i2 = get_close_value(state, closeLine);
                    Declaration declaration = null;
                    boolean z = true;
                    for (Declaration declaration2 : declarationArr) {
                        if (!declaration2.forLoop && !declaration2.forLoopExplicit && next.contains(declaration2.begin)) {
                            int i3 = declaration2.register;
                            if (i3 < i2) {
                                z = false;
                            } else if (i3 == i2) {
                                declaration = declaration2;
                            }
                        }
                    }
                    if (z) {
                        next.useClose();
                    } else if (declaration != null) {
                        DoEndBlock doEndBlock = new DoEndBlock(state.function, declaration.begin, declaration.end + 1);
                        doEndBlock.closeRegister = i2;
                        arrayList.add(doEndBlock);
                        strictScopeCheck(state);
                    }
                }
            }
        }
        state.blocks.addAll(arrayList);
        for (Declaration declaration3 : declarationArr) {
            int iMin = declaration3.begin;
            if (!declaration3.forLoop && !declaration3.forLoopExplicit) {
                Iterator<Block> it2 = state.blocks.iterator();
                while (true) {
                    if (!it2.hasNext()) {
                        state.blocks.add(new DoEndBlock(state.function, iMin, declaration3.end + 1));
                        strictScopeCheck(state);
                        break;
                    }
                    Block next2 = it2.next();
                    if (next2.contains(declaration3.begin)) {
                        if (next2.scopeEnd() == declaration3.end) {
                            next2.useScope();
                            break;
                        } else if (next2.scopeEnd() < declaration3.end) {
                            iMin = Math.min(iMin, next2.begin);
                        }
                    }
                }
            }
        }
    }

    private static void find_fixed_blocks(State state) {
        boolean z;
        boolean z2;
        boolean z3;
        List<Block> list = state.blocks;
        Registers registers = state.f19r;
        Code code = state.code;
        EnumC0015Op enumC0015Op = state.function.header.version.tfortarget.get();
        EnumC0015Op enumC0015Op2 = state.function.header.version.fortarget.get();
        list.add(new OuterBlock(state.function, state.code.length));
        boolean[] zArr = new boolean[state.code.length + 1];
        for (Branch branch = state.begin_branch; branch != null; branch = branch.next) {
            if (branch.type == Branch.Type.jump) {
                int i = branch.line;
                int i2 = branch.targetFirst;
                if (code.m11op(i2) == enumC0015Op && !zArr[i2]) {
                    zArr[i2] = true;
                    int iM5A = code.m5A(i2);
                    int iM9C = code.m9C(i2);
                    if (iM9C == 0) {
                        throw new IllegalStateException();
                    }
                    remove_branch(state, state.branches[i]);
                    Branch branch2 = state.branches[i2 + 1];
                    if (branch2 != null) {
                        remove_branch(state, branch2);
                    }
                    int i3 = i2 - 1;
                    int i4 = i + 1;
                    if (i3 >= i4 && is_close(state, i3) && get_close_value(state, i3) == iM5A + 3) {
                        i3 = i2 - 2;
                        z3 = true;
                    } else {
                        z3 = false;
                    }
                    TForBlock tForBlockMake51 = TForBlock.make51(state.function, i4, i2 + 2, iM5A, iM9C, z3, i3 >= i4 && is_close(state, i3) && get_close_value(state, i3) <= (iM5A + 3) + iM9C);
                    tForBlockMake51.handleVariableDeclarations(registers);
                    list.add(tForBlockMake51);
                } else if (code.m11op(i2) == enumC0015Op2 && !zArr[i2]) {
                    zArr[i2] = true;
                    int iM5A2 = code.m5A(i2);
                    int i5 = i2 + 1;
                    int i6 = i2 - 1;
                    ForBlock50 forBlock50 = new ForBlock50(state.function, i + 1, i5, iM5A2, get_close_type(state, i6), i6);
                    forBlock50.handleVariableDeclarations(registers);
                    list.add(forBlock50);
                    remove_branch(state, branch);
                }
            }
        }
        for (int i7 = 1; i7 <= code.length; i7++) {
            switch (C00111.$SwitchMap$unluac$decompile$Op[code.m11op(i7).ordinal()]) {
                case 21:
                case 22:
                    int iM5A3 = code.m5A(i7);
                    int iTarget = code.target(i7);
                    int i8 = i7 + 1;
                    int i9 = iTarget + 1;
                    int i10 = iTarget - 1;
                    if (i10 >= i8 && is_close(state, i10) && get_close_value(state, i10) == iM5A3 + 3) {
                        i10 = iTarget - 2;
                        z = true;
                        z2 = false;
                    } else if (i9 <= code.length && is_close(state, i9) && get_close_value(state, i9) == iM5A3 + 3) {
                        z2 = true;
                        z = false;
                    } else {
                        z = false;
                        z2 = false;
                    }
                    ForBlock51 forBlock51 = new ForBlock51(state.function, i8, i9, iM5A3, get_close_type(state, i10), i10, z, z2);
                    forBlock51.handleVariableDeclarations(registers);
                    list.add(forBlock51);
                    break;
                case 23:
                    int iTarget2 = code.target(i7);
                    int iM5A4 = code.m5A(iTarget2);
                    int iM9C2 = code.m9C(iTarget2);
                    int i11 = iTarget2 - 1;
                    int i12 = i7 + 1;
                    TForBlock tForBlockMake50 = TForBlock.make50(state.function, i12, iTarget2 + 2, iM5A4, iM9C2 + 1, i11 >= i12 && is_close(state, i11) && get_close_value(state, i11) == (iM5A4 + 3) + iM9C2);
                    tForBlockMake50.handleVariableDeclarations(registers);
                    list.add(tForBlockMake50);
                    remove_branch(state, state.branches[iTarget2 + 1]);
                    break;
                case Common.MIN_SDK_VERSION /* 24 */:
                    int iTarget3 = code.target(i7);
                    int iM5A5 = code.m5A(i7);
                    int i13 = iTarget3 - 1;
                    int i14 = i7 + 1;
                    TForBlock tForBlockMake54 = TForBlock.make54(state.function, i14, iTarget3 + 2, iM5A5, code.m9C(iTarget3), i13 >= i14 && is_close(state, i13) && get_close_value(state, i13) == iM5A5 + 4);
                    tForBlockMake54.handleVariableDeclarations(registers);
                    list.add(tForBlockMake54);
                    break;
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:124:0x0288  */
    /* JADX WARN: Code duplicated, block: B:129:0x02cd  */
    /* JADX WARN: Code duplicated, block: B:166:0x0389  */
    /* JADX WARN: Code duplicated, block: B:169:0x0395 A[LOOP:6: B:139:0x02e7->B:169:0x0395, LOOP_END] */
    /* JADX WARN: Code duplicated, block: B:170:0x039e A[PHI: r2 r3 r4 r22
      0x039e: PHI (r2v4 unluac.util.Stack) = 
      (r2v1 unluac.util.Stack)
      (r2v1 unluac.util.Stack)
      (r2v1 unluac.util.Stack)
      (r2v1 unluac.util.Stack)
      (r2v1 unluac.util.Stack)
      (r2v6 unluac.util.Stack)
     binds: [B:130:0x02d0, B:131:0x02d2, B:133:0x02d9, B:135:0x02dd, B:137:0x02e3, B:307:0x039e] A[DONT_GENERATE, DONT_INLINE]
      0x039e: PHI (r3v10 unluac.decompile.block.Block) = 
      (r3v9 unluac.decompile.block.Block)
      (r3v9 unluac.decompile.block.Block)
      (r3v9 unluac.decompile.block.Block)
      (r3v9 unluac.decompile.block.Block)
      (r3v9 unluac.decompile.block.Block)
      (r3v13 unluac.decompile.block.Block)
     binds: [B:130:0x02d0, B:131:0x02d2, B:133:0x02d9, B:135:0x02dd, B:137:0x02e3, B:307:0x039e] A[DONT_GENERATE, DONT_INLINE]
      0x039e: PHI (r4v46 boolean) = (r4v45 boolean), (r4v45 boolean), (r4v45 boolean), (r4v45 boolean), (r4v45 boolean), (r4v79 boolean) binds: [B:130:0x02d0, B:131:0x02d2, B:133:0x02d9, B:135:0x02dd, B:137:0x02e3, B:307:0x039e] A[DONT_GENERATE, DONT_INLINE]
      0x039e: PHI (r22v2 unluac.util.Stack) = 
      (r22v1 unluac.util.Stack)
      (r22v1 unluac.util.Stack)
      (r22v1 unluac.util.Stack)
      (r22v1 unluac.util.Stack)
      (r22v1 unluac.util.Stack)
      (r22v5 unluac.util.Stack)
     binds: [B:130:0x02d0, B:131:0x02d2, B:133:0x02d9, B:135:0x02dd, B:137:0x02e3, B:307:0x039e] A[DONT_GENERATE, DONT_INLINE]] */
    /* JADX WARN: Code duplicated, block: B:306:0x03a3 A[EDGE_INSN: B:306:0x03a3->B:171:0x03a3 BREAK  A[LOOP:6: B:139:0x02e7->B:169:0x0395], SYNTHETIC] */
    private static void find_if_break(State state, Declaration[] declarationArr) {
        boolean z;
        Block block;
        Block block2;
        boolean z2;
        Branch branch;
        Branch branch2;
        Branch branch3;
        Branch branch4;
        Branch branch5;
        int i;
        int i2;
        Stack stack = new Stack();
        Stack stack2 = new Stack();
        Stack stack3 = new Stack();
        Branch branch6 = state.begin_branch;
        Stack stack4 = new Stack();
        for (Branch branch7 = branch6; branch7 != null; branch7 = branch7.next) {
            while (resolve_if_stack(state, stack, branch7.line2) != null) {
            }
            while (!stack3.isEmpty() && ((ElseEndBlock) stack3.peek()).end <= branch7.line) {
                stack3.pop();
            }
            while (!stack4.isEmpty() && !enclosing_block(state, ((Branch) stack4.peek()).line).contains(branch7.line)) {
                resolve_hangers(state, declarationArr, stack, stack2, (Branch) stack4.pop());
            }
            if (is_conditional(branch7)) {
                Block blockEnclosing_unprotected_block = enclosing_unprotected_block(state, branch7.line);
                int i3 = branch7.targetFirst;
                int i4 = branch7.targetSecond;
                if (i3 > i4) {
                    throw new IllegalStateException();
                }
                if (blockEnclosing_unprotected_block != null && !blockEnclosing_unprotected_block.contains(i4) && branch7.targetSecond == blockEnclosing_unprotected_block.getUnprotectedTarget()) {
                    branch7.targetSecond = blockEnclosing_unprotected_block.getUnprotectedLine();
                }
                Block blockEnclosing_breakable_block = enclosing_breakable_block(state, branch7.line);
                if ((stack.isEmpty() || ((Branch) stack.peek()).targetSecond >= branch7.targetSecond) && (blockEnclosing_breakable_block == null || blockEnclosing_breakable_block.contains(branch7.targetSecond))) {
                    stack.push(branch7);
                } else {
                    stack2.push(branch7);
                }
            } else if (branch7.type == Branch.Type.jump) {
                int i5 = branch7.line;
                Block blockEnclosing_block = enclosing_block(state, i5);
                int unprotectedLine = branch7.targetSecond;
                Block blockEnclosing_unprotected_block2 = enclosing_unprotected_block(state, branch7.line);
                if (blockEnclosing_unprotected_block2 != null && !blockEnclosing_unprotected_block2.contains(branch7.targetSecond) && unprotectedLine == state.resolved[blockEnclosing_unprotected_block2.getUnprotectedTarget()]) {
                    unprotectedLine = blockEnclosing_unprotected_block2.getUnprotectedLine();
                }
                int i6 = unprotectedLine;
                Block blockEnclosing_breakable_block2 = enclosing_breakable_block(state, i5);
                if (blockEnclosing_breakable_block2 == null || !((i = branch7.targetFirst) == (i2 = blockEnclosing_breakable_block2.end) || i == state.resolved[i2])) {
                    z = false;
                } else {
                    Break r13 = new Break(state.function, branch7.line, i);
                    if (!stack2.isEmpty() && ((Branch) stack2.peek()).targetSecond == branch7.targetFirst && enclosing_block(state, ((Branch) stack2.peek()).line) == blockEnclosing_block && (stack.isEmpty() || ((Branch) stack.peek()).line < ((Branch) stack2.peek()).line || ((Branch) stack2.peek()).line > ((Branch) stack.peek()).line)) {
                        stack4.push(branch7);
                    }
                    unredirect_finalsets(state, branch7.targetFirst, i5, blockEnclosing_breakable_block2.begin);
                    state.blocks.add(r13);
                    remove_branch(state, branch7);
                    z = true;
                }
                if (!z && state.function.header.version.usegoto.get().booleanValue() && blockEnclosing_breakable_block2 != null && !blockEnclosing_breakable_block2.contains(branch7.targetFirst)) {
                    int[] iArr = state.resolved;
                    int i7 = branch7.targetFirst;
                    if (iArr[i7] != iArr[blockEnclosing_breakable_block2.end]) {
                        Goto r4 = new Goto(state.function, branch7.line, i7);
                        if (!stack2.isEmpty() && ((Branch) stack2.peek()).targetSecond == branch7.targetFirst && enclosing_block(state, ((Branch) stack2.peek()).line) == blockEnclosing_block && (stack.isEmpty() || ((Branch) stack2.peek()).line > ((Branch) stack.peek()).line)) {
                            stack4.push(branch7);
                        }
                        unredirect_finalsets(state, branch7.targetFirst, i5, 1);
                        state.blocks.add(r4);
                        state.labels[branch7.targetFirst] = true;
                        remove_branch(state, branch7);
                        z = true;
                    }
                }
                if (z || stack.isEmpty()) {
                    stack3 = stack3;
                    block = blockEnclosing_breakable_block2;
                } else {
                    int i8 = ((Branch) stack.peek()).targetSecond - 1;
                    int i9 = branch7.line;
                    if (i8 == i9 && blockEnclosing_block.contains(i9, branch7.targetSecond) && branch7.targetSecond > branch7.line) {
                        Branch branch8 = (Branch) stack.peek();
                        while (branch8 != null) {
                            int i10 = branch8.targetSecond;
                            if (i10 - 1 != branch7.line || !splits_decl(branch8.line, branch8.targetFirst, i10, declarationArr)) {
                                break;
                            } else {
                                if (resolve_if_stack(state, stack, branch8.targetSecond) == null) {
                                    throw new IllegalStateException();
                                }
                                branch8 = stack.isEmpty() ? null : (Branch) stack.peek();
                            }
                        }
                        if (branch8 != null) {
                            int i11 = branch8.targetSecond;
                            if (i11 - 1 != branch7.line) {
                                block = blockEnclosing_breakable_block2;
                            } else {
                                if (i11 != branch7.targetSecond) {
                                    while (!stack4.isEmpty() && !stack2.isEmpty() && is_hanger_resolvable(state, declarationArr, (Branch) stack2.peek(), (Branch) stack4.peek())) {
                                        resolve_hanger(state, declarationArr, stack, (Branch) stack2.pop(), (Branch) stack4.peek());
                                    }
                                    resolve_else(state, stack, stack2, stack3, branch8, branch7, i6);
                                    stack.pop();
                                } else if (!splits_decl(branch8.line, branch8.targetFirst, i11 - 1, declarationArr)) {
                                    branch7.targetSecond = i6;
                                    List<Block> list = state.blocks;
                                    LFunction lFunction = state.function;
                                    Condition condition = branch8.cond;
                                    int i12 = branch8.targetFirst;
                                    int i13 = branch8.targetSecond;
                                    block = blockEnclosing_breakable_block2;
                                    list.add(new IfThenElseBlock(lFunction, condition, i12, i13, i6, get_close_type(state, i13 - 2), branch8.targetSecond - 2));
                                    remove_branch(state, branch7);
                                    stack.pop();
                                }
                                block = blockEnclosing_breakable_block2;
                            }
                        } else {
                            block = blockEnclosing_breakable_block2;
                        }
                        z = true;
                    } else {
                        stack3 = stack3;
                        block = blockEnclosing_breakable_block2;
                    }
                }
                if (!z && block != null) {
                    int i14 = i5 + 1;
                    Branch[] branchArr = state.branches;
                    if (i14 >= branchArr.length || (branch4 = branchArr[i14]) == null || branch4.type != Branch.Type.jump) {
                        block2 = block;
                        z2 = z;
                        stack3 = stack3;
                        break;
                    }
                    int i15 = 0;
                    while (true) {
                        if (i15 >= stack2.size()) {
                            block2 = block;
                            z2 = z;
                            stack3 = stack3;
                            break;
                        }
                        Branch branch9 = (Branch) stack2.peek(i15);
                        int[] iArr2 = state.resolved;
                        int i16 = branch9.targetSecond;
                        Stack stack5 = stack2;
                        z2 = z;
                        if (iArr2[i16] == iArr2[block.end]) {
                            Branch[] branchArr2 = state.branches;
                            if (i14 < branchArr2.length && (branch5 = branchArr2[i14]) != null && branch5.targetFirst == i16 && !splits_decl(branch9.line, branch9.targetFirst, branch7.line, declarationArr)) {
                                int i17 = branch7.line;
                                if (!splits_decl(i17, i17 + 1, i17 + 2, declarationArr) && !splits_decl(branch9.line, branch9.targetFirst, branch7.line + 2, declarationArr)) {
                                    while (i15 > 0) {
                                        while (!is_hanger_resolvable(state, declarationArr, (Branch) stack5.peek(), (Branch) stack4.peek())) {
                                            stack4.pop();
                                        }
                                        resolve_hanger(state, declarationArr, stack, (Branch) stack5.pop(), (Branch) stack4.peek());
                                        i15--;
                                    }
                                    Branch branch10 = (Branch) stack5.pop();
                                    if (!stack4.isEmpty() && ((Branch) stack4.peek()).targetFirst == branch10.targetSecond) {
                                        stack4.pop();
                                    }
                                    branch10.targetSecond = i14;
                                    block2 = block;
                                    stack2 = stack5;
                                    stack3 = stack3;
                                    resolve_else(state, stack, stack2, stack3, branch10, branch7, i6);
                                    z2 = true;
                                    break;
                                }
                                block2 = block;
                                stack2 = stack5;
                                stack3 = stack3;
                                if (!is_hanger_resolvable(state, declarationArr, branch9, (Stack<Branch>) stack4)) {
                                    break;
                                    break;
                                }
                                i15++;
                                stack3 = stack3;
                                block = block2;
                                z = z2;
                            } else {
                                block2 = block;
                                stack2 = stack5;
                                stack3 = stack3;
                                if (!is_hanger_resolvable(state, declarationArr, branch9, (Stack<Branch>) stack4)) {
                                    break;
                                }
                                i15++;
                                stack3 = stack3;
                                block = block2;
                                z = z2;
                            }
                        } else {
                            block2 = block;
                            stack2 = stack5;
                            stack3 = stack3;
                            if (!is_hanger_resolvable(state, declarationArr, branch9, (Stack<Branch>) stack4)) {
                                break;
                                break;
                            }
                            i15++;
                            stack3 = stack3;
                            block = block2;
                            z = z2;
                        }
                    }
                } else {
                    block2 = block;
                    z2 = z;
                    stack3 = stack3;
                    break;
                }
                if (!z2 && block2 != null && block2.isSplitable() && state.resolved[branch7.targetFirst] == block2.getUnprotectedTarget()) {
                    int i18 = i5 + 1;
                    Branch[] branchArr3 = state.branches;
                    if (i18 < branchArr3.length && (branch3 = branchArr3[i18]) != null && branch3.type == Branch.Type.jump) {
                        int[] iArr3 = state.resolved;
                        if (iArr3[branch3.targetFirst] == iArr3[block2.end]) {
                            int i19 = branch7.line;
                            for (Block block3 : block2.split(i19, get_close_type(state, i19 - 1))) {
                                state.blocks.add(block3);
                            }
                            remove_branch(state, branch7);
                            z2 = true;
                        }
                    }
                }
                if (!z2 && !stack.isEmpty()) {
                    int i20 = ((Branch) stack.peek()).targetSecond;
                    int i21 = branch7.targetFirst;
                    if (i20 == i21) {
                        int i22 = i5 + 1;
                        Branch[] branchArr4 = state.branches;
                        if (i22 < branchArr4.length && (branch2 = branchArr4[i22]) != null && branch2.type == Branch.Type.jump && branch2.targetFirst == i21) {
                            Branch branch11 = (Branch) stack.peek();
                            if (!splits_decl(branch11.line, branch11.targetFirst, branch7.line, declarationArr)) {
                                branch11.targetSecond = i22;
                                branch7.targetSecond = i22;
                                int i23 = i5 - 1;
                                state.blocks.add(new IfThenElseBlock(state.function, branch11.cond, branch11.targetFirst, branch11.targetSecond, i22, get_close_type(state, i23), i23));
                                remove_branch(state, branch7);
                                stack.pop();
                            }
                            z2 = true;
                        }
                    }
                }
                if (!z2 && !stack2.isEmpty()) {
                    int i24 = ((Branch) stack2.peek()).targetSecond;
                    int i25 = branch7.targetFirst;
                    if (i24 == i25) {
                        int i26 = i5 + 1;
                        Branch[] branchArr5 = state.branches;
                        if (i26 < branchArr5.length && (branch = branchArr5[i26]) != null && branch.type == Branch.Type.jump && branch.targetFirst == i25) {
                            Branch branch12 = (Branch) stack2.peek();
                            if (!splits_decl(branch12.line, branch12.targetFirst, branch7.line, declarationArr)) {
                                if (!stack4.isEmpty() && ((Branch) stack4.peek()).targetFirst == branch12.targetSecond) {
                                    stack4.pop();
                                }
                                branch12.targetSecond = i26;
                                branch7.targetSecond = i26;
                                int i27 = i5 - 1;
                                state.blocks.add(new IfThenElseBlock(state.function, branch12.cond, branch12.targetFirst, branch12.targetSecond, i26, get_close_type(state, i27), i27));
                                remove_branch(state, branch7);
                                stack2.pop();
                            }
                            z2 = true;
                        }
                    }
                }
                if (!z2 && (state.function.header.version.usegoto.get().booleanValue() || state.f19r.isNoDebug)) {
                    Goto r5 = new Goto(state.function, branch7.line, branch7.targetFirst);
                    if (!stack2.isEmpty() && ((Branch) stack2.peek()).targetSecond == branch7.targetFirst && enclosing_block(state, ((Branch) stack2.peek()).line) == blockEnclosing_block) {
                        stack4.push(branch7);
                    }
                    state.blocks.add(r5);
                    state.labels[branch7.targetFirst] = true;
                    remove_branch(state, branch7);
                }
            } else {
                continue;
            }
        }
        while (!stack4.isEmpty()) {
            resolve_hangers(state, declarationArr, stack, stack2, (Branch) stack4.pop());
        }
        while (!stack2.isEmpty()) {
            Branch branch13 = (Branch) stack2.pop();
            Block blockEnclosing_breakable_block3 = enclosing_breakable_block(state, branch13.line);
            if (blockEnclosing_breakable_block3 == null || blockEnclosing_breakable_block3.end != branch13.targetSecond) {
                if (!state.function.header.version.usegoto.get().booleanValue() && !state.f19r.isNoDebug) {
                    throw new IllegalStateException();
                }
                if (!state.function.header.version.useifbreakrewrite.get().booleanValue() && !state.f19r.isNoDebug) {
                    throw new IllegalStateException();
                }
                LFunction lFunction2 = state.function;
                Registers registers = state.f19r;
                Condition conditionInverse = branch13.cond.inverse();
                int i28 = branch13.targetFirst;
                IfThenEndBlock ifThenEndBlock = new IfThenEndBlock(lFunction2, registers, conditionInverse, i28 - 1, i28 - 1);
                ifThenEndBlock.addStatement(new Goto(state.function, branch13.targetFirst - 1, branch13.targetSecond));
                state.blocks.add(ifThenEndBlock);
                state.labels[branch13.targetSecond] = true;
            } else {
                if (!state.function.header.version.useifbreakrewrite.get().booleanValue() && !state.f19r.isNoDebug) {
                    throw new IllegalStateException();
                }
                LFunction lFunction3 = state.function;
                Registers registers2 = state.f19r;
                Condition conditionInverse2 = branch13.cond.inverse();
                int i29 = branch13.targetFirst;
                IfThenEndBlock ifThenEndBlock2 = new IfThenEndBlock(lFunction3, registers2, conditionInverse2, i29 - 1, i29 - 1);
                ifThenEndBlock2.addStatement(new Break(state.function, branch13.targetFirst - 1, branch13.targetSecond));
                state.blocks.add(ifThenEndBlock2);
            }
            remove_branch(state, branch13);
        }
        while (resolve_if_stack(state, stack, Integer.MAX_VALUE) != null) {
        }
    }

    /* JADX WARN: Code duplicated, block: B:27:0x0041 A[RETURN] */
    private static int find_loadboolblock(State state, int i) {
        if (i < 1) {
            return -1;
        }
        EnumC0015Op enumC0015OpM11op = state.code.m11op(i);
        EnumC0015Op enumC0015Op = EnumC0015Op.LOADBOOL;
        if (enumC0015OpM11op == enumC0015Op) {
            if (state.code.m9C(i) == 0) {
                int i2 = i - 1;
                if (i2 < 1 || state.code.m11op(i2) != enumC0015Op || state.code.m9C(i2) == 0) {
                    return -1;
                }
                return i2;
            }
            return i;
        }
        EnumC0015Op enumC0015Op2 = EnumC0015Op.LFALSESKIP;
        if (enumC0015OpM11op != enumC0015Op2) {
            int i3 = i - 1;
            if (i3 >= 1 && enumC0015OpM11op == EnumC0015Op.LOADTRUE && state.code.m11op(i3) == enumC0015Op2) {
                return i3;
            }
            return -1;
        }
        return i;
    }

    private static void find_pseudo_goto_statements(State state, Declaration[] declarationArr) {
        int i;
        int i2;
        int i3;
        int i4;
        int i5;
        Branch branch = state.begin_branch;
        while (branch != null) {
            if (branch.type == Branch.Type.jump && (i = branch.targetFirst) > branch.line) {
                Block block = null;
                Block block2 = null;
                for (Block block3 : state.blocks) {
                    if (block3.contains(branch.line) && block3.contains(i - 1) && (block2 == null || block2.contains(block3))) {
                        block2 = block3;
                    }
                }
                if (block2 != null) {
                    for (Block block4 : state.blocks) {
                        if (block4 != block2 && block2.contains(block4) && block4.contains(branch.line) && (block == null || block4.contains(block))) {
                            block = block4;
                        }
                    }
                    int iMax = block2.begin;
                    if (block != null) {
                        iMax = Math.max(block.begin - 1, iMax);
                    }
                    int iMax2 = Integer.MIN_VALUE;
                    int iMin = Integer.MAX_VALUE;
                    for (Declaration declaration : declarationArr) {
                        int i6 = declaration.end;
                        if (i6 >= iMax && i6 <= i - 1 && (i5 = declaration.begin) < iMax) {
                            iMin = Math.min(i5, iMin);
                        }
                        int i7 = declaration.begin;
                        if (i7 >= iMax && i7 <= (i4 = i - 1) && declaration.end > i4) {
                            iMax2 = Math.max(i7 + 1, iMax2);
                            iMax = declaration.begin + 1;
                        }
                    }
                    if (iMax2 > iMin) {
                        throw new IllegalStateException();
                    }
                    int iMin2 = Math.min(iMin, Math.max(iMax2, iMax));
                    Block blockEnclosing_breakable_block = enclosing_breakable_block(state, branch.line);
                    if (blockEnclosing_breakable_block != null) {
                        iMin2 = Math.max(blockEnclosing_breakable_block.begin, iMin2);
                    }
                    OnceLoop onceLoop = new OnceLoop(state.function, iMin2, i);
                    Iterator<Block> it = state.blocks.iterator();
                    while (true) {
                        if (!it.hasNext()) {
                            state.blocks.add(onceLoop);
                            Branch branch2 = branch;
                            while (branch != null) {
                                if (branch.type == Branch.Type.jump && (i2 = branch.targetFirst) > (i3 = branch.line) && i2 == branch2.targetFirst) {
                                    Break r4 = new Break(state.function, i3, i2);
                                    state.blocks.add(r4);
                                    r4.comment = "pseudo-goto";
                                    remove_branch(state, branch);
                                    if (branch2.next == branch) {
                                        branch2 = branch;
                                    }
                                }
                                branch = branch.next;
                            }
                            branch = branch2;
                            break;
                        }
                        Block next = it.next();
                        if (onceLoop.contains(next) && (next instanceof Break)) {
                            List<Block> list = state.blocks;
                            LFunction lFunction = state.function;
                            FixedCondition fixedCondition = FixedCondition.TRUE;
                            int i8 = branch.line + 1;
                            CloseType closeType = CloseType.NONE;
                            list.add(new IfThenElseBlock(lFunction, fixedCondition, iMin2, i8, i, closeType, -1));
                            state.blocks.add(new ElseEndBlock(state.function, branch.line + 1, i, closeType, -1));
                            remove_branch(state, branch);
                            break;
                        }
                    }
                } else {
                    continue;
                }
            }
            branch = branch.next;
        }
    }

    private static void find_repeat_loops(State state) {
        int i;
        int i2;
        Branch branch;
        int i3;
        int i4;
        List<Block> list = state.blocks;
        for (Branch branch2 = state.begin_branch; branch2 != null; branch2 = branch2.next) {
            if (is_conditional(branch2) && branch2.targetSecond < branch2.targetFirst) {
                Block repeatBlock = null;
                if (state.function.header.version.whileformat.get() == Version.WhileFormat.BOTTOM_CONDITION && (i2 = (i = branch2.targetSecond) - 1) >= 1 && (branch = state.branches[i2]) != null && branch.type == Branch.Type.jump && (i3 = branch.targetSecond) <= (i4 = branch2.line)) {
                    if (has_statement(state, i3, i4 - 1)) {
                        branch = null;
                    }
                    if (branch != null) {
                        LFunction lFunction = state.function;
                        Condition conditionInverse = branch2.cond.inverse();
                        int i5 = branch2.targetFirst;
                        int i6 = branch.targetFirst;
                        WhileBlock50 whileBlock50 = new WhileBlock50(lFunction, conditionInverse, i, i5, i6, get_close_type(state, i6 - 1), branch.targetFirst - 1);
                        remove_branch(state, branch);
                        int i7 = branch.line;
                        unredirect(state, 1, i7, i7, branch.targetSecond);
                        repeatBlock = whileBlock50;
                    }
                }
                if (repeatBlock == null) {
                    if (state.function.header.version.extendedrepeatscope.get().booleanValue()) {
                        int i8 = branch2.line - 1;
                        while (i8 >= 1 && !is_statement(state, i8)) {
                            i8--;
                        }
                        repeatBlock = new RepeatBlock(state.function, branch2.cond, branch2.targetSecond, branch2.targetFirst, get_close_type(state, i8), i8, true, i8);
                    } else if (state.function.header.version.closesemantics.get() == Version.CloseSemantics.JUMP) {
                        LFunction lFunction2 = state.function;
                        Condition condition = branch2.cond;
                        int i9 = branch2.targetSecond;
                        int i10 = branch2.targetFirst;
                        repeatBlock = new RepeatBlock(lFunction2, condition, i9, i10, get_close_type(state, i10), branch2.targetFirst, false, -1);
                    } else {
                        repeatBlock = new RepeatBlock(state.function, branch2.cond, branch2.targetSecond, branch2.targetFirst, CloseType.NONE, -1, false, -1);
                    }
                }
                remove_branch(state, branch2);
                list.add(repeatBlock);
            }
        }
    }

    private static void find_reverse_targets(State state) {
        int iTarget;
        Code code = state.code;
        boolean[] zArr = new boolean[code.length + 1];
        state.reverse_targets = zArr;
        for (int i = 1; i <= code.length; i++) {
            if (is_jmp(state, i) && (iTarget = code.target(i)) <= i) {
                zArr[iTarget] = true;
            }
        }
    }

    private static void find_set_blocks(State state) {
        List<Block> list = state.blocks;
        for (Branch branch = state.begin_branch; branch != null; branch = branch.next) {
            if (is_assignment(branch) || branch.type == Branch.Type.finalset) {
                FinalSetCondition finalSetCondition = branch.finalset;
                if (finalSetCondition != null) {
                    EnumC0015Op enumC0015OpM11op = state.code.m11op(finalSetCondition.line);
                    int i = finalSetCondition.line;
                    if (i >= 2 && (enumC0015OpM11op == EnumC0015Op.MMBIN || enumC0015OpM11op == EnumC0015Op.MMBINI || enumC0015OpM11op == EnumC0015Op.MMBINK || enumC0015OpM11op == EnumC0015Op.EXTRAARG)) {
                        int i2 = i - 1;
                        finalSetCondition.line = i2;
                        if (branch.targetFirst == i) {
                            branch.targetFirst = i2;
                        }
                    }
                    while (state.code.isUpvalueDeclaration(finalSetCondition.line)) {
                        int i3 = finalSetCondition.line;
                        int i4 = i3 - 1;
                        finalSetCondition.line = i4;
                        if (branch.targetFirst == i3) {
                            branch.targetFirst = i4;
                        }
                    }
                    if (is_jmp_raw(state, finalSetCondition.line)) {
                        finalSetCondition.type = FinalSetCondition.Type.REGISTER;
                    } else {
                        finalSetCondition.type = FinalSetCondition.Type.VALUE;
                    }
                }
                Condition condition = branch.cond;
                if (condition == branch.finalset) {
                    remove_branch(state, branch);
                } else {
                    list.add(new SetBlock(state.function, condition, branch.target, branch.line, branch.targetFirst, branch.targetSecond, state.f19r));
                    remove_branch(state, branch);
                }
            }
        }
    }

    private static void find_while_loops(State state, Declaration[] declarationArr) {
        int i;
        int i2;
        int i3;
        boolean z;
        Branch branch;
        int i4;
        List<Block> list = state.blocks;
        for (Branch branch2 = state.end_branch; branch2 != null; branch2 = branch2.previous) {
            if (branch2.type == Branch.Type.jump && (i = branch2.targetFirst) <= (i2 = branch2.line)) {
                if (splits_decl(i, i, i2 + 1, declarationArr)) {
                    continue;
                } else {
                    int i5 = branch2.targetFirst;
                    int i6 = branch2.line;
                    int i7 = i6 + 1;
                    Branch branch3 = state.begin_branch;
                    int iMax = -1;
                    while (branch3 != null) {
                        if (is_conditional(branch3) && (i4 = branch3.line) >= i5 && i4 < branch2.line) {
                            int[] iArr = state.resolved;
                            if (iArr[branch3.targetSecond] == iArr[i7] && iMax <= i4) {
                                break;
                            }
                        }
                        if (branch3.line >= i5) {
                            iMax = Math.max(iMax, branch3.targetSecond);
                        }
                        branch3 = branch3.next;
                    }
                    Block block = null;
                    if (branch3 != null) {
                        boolean[] zArr = state.reverse_targets;
                        boolean z2 = zArr[i5];
                        zArr[i5] = false;
                        if (has_statement(state, i5, branch3.line - 1)) {
                            branch3 = null;
                        }
                        state.reverse_targets[i5] = z2;
                    }
                    if (state.function.header.version.whileformat.get() == Version.WhileFormat.BOTTOM_CONDITION) {
                        branch3 = null;
                    }
                    if (branch3 != null) {
                        branch3.targetSecond = i7;
                        remove_branch(state, branch3);
                        i3 = i5;
                        int i8 = i6 - 1;
                        WhileBlock51 whileBlock51 = new WhileBlock51(state.function, branch3.cond, branch3.targetFirst, branch3.targetSecond, i3, get_close_type(state, i8), i8);
                        unredirect(state, i3, i7, branch2.line, i3);
                        block = whileBlock51;
                    } else {
                        i3 = i5;
                    }
                    if (block == null) {
                        int i9 = branch2.line;
                        if (i9 - 5 >= 1) {
                            EnumC0015Op enumC0015OpM11op = state.code.m11op(i9 - 3);
                            EnumC0015Op enumC0015Op = EnumC0015Op.CLOSE;
                            if (enumC0015OpM11op == enumC0015Op && is_jmp_raw(state, branch2.line - 2) && state.code.target(branch2.line - 2) == i7 && state.code.m11op(branch2.line - 1) == enumC0015Op) {
                                Branch branch4 = branch2.previous;
                                while (branch4 != null && (!is_conditional(branch4) || branch4.line2 != branch2.line - 5)) {
                                    branch4 = branch4.previous;
                                }
                                if (branch4 != null) {
                                    Branch[] branchArr = state.branches;
                                    int i10 = branch2.line;
                                    Branch branch5 = branchArr[i10 - 2];
                                    if (branch5 == null) {
                                        throw new IllegalStateException();
                                    }
                                    int i11 = i10 - 3;
                                    if (state.function.header.version.closeinscope.get().booleanValue()) {
                                        i11 = branch2.line - 2;
                                    }
                                    RepeatBlock repeatBlock = new RepeatBlock(state.function, branch4.cond, branch2.targetFirst, branch2.line + 1, CloseType.NONE, -1, true, i11);
                                    remove_branch(state, branch4);
                                    remove_branch(state, branch5);
                                    block = repeatBlock;
                                }
                            }
                        }
                    }
                    if (block == null) {
                        if (state.function.header.version.whileformat.get() != Version.WhileFormat.BOTTOM_CONDITION) {
                            z = false;
                        } else {
                            int i12 = i3 - 1;
                            if (i12 < 1 || (branch = state.branches[i12]) == null || branch.type != Branch.Type.jump || branch.targetFirst != branch2.line) {
                                z = true;
                            } else {
                                remove_branch(state, branch);
                                z = false;
                            }
                        }
                        int i13 = i6 - 1;
                        int i14 = i3;
                        AlwaysLoop alwaysLoop = new AlwaysLoop(state.function, i14, i7, get_close_type(state, i13), i13, z);
                        unredirect(state, i14, i7, branch2.line, i14);
                        block = alwaysLoop;
                    }
                    remove_branch(state, branch2);
                    list.add(block);
                }
            }
        }
    }

    private static CloseType get_close_type(State state, int i) {
        if (i < 1 || !is_close(state, i)) {
            return CloseType.NONE;
        }
        if (state.code.m11op(i) == EnumC0015Op.CLOSE) {
            return state.function.header.version.closesemantics.get() == Version.CloseSemantics.LUA54 ? CloseType.CLOSE54 : CloseType.CLOSE;
        }
        return CloseType.JMP;
    }

    private static int get_close_value(State state, int i) {
        Code code = state.code;
        EnumC0015Op enumC0015OpM11op = code.m11op(i);
        if (enumC0015OpM11op == EnumC0015Op.CLOSE) {
            return code.m5A(i);
        }
        if (enumC0015OpM11op == EnumC0015Op.JMP52) {
            return code.m5A(i) - 1;
        }
        throw new IllegalStateException();
    }

    /* JADX WARN: Code duplicated, block: B:24:0x0051  */
    /* JADX WARN: Code duplicated, block: B:9:0x001f  */
    private static void handle_loadboolblock(State state, boolean[] zArr, int i, Condition condition, int i2, int i3) {
        boolean z;
        int i4;
        Condition conditionInverse;
        boolean z2;
        int i5;
        Branch branch;
        Branch branch2;
        EnumC0015Op enumC0015OpM11op = state.code.m11op(i3);
        if (enumC0015OpM11op == EnumC0015Op.LOADBOOL) {
            if (state.code.m7B(i3) != 0) {
                z = true;
            } else {
                z = false;
            }
        } else if (enumC0015OpM11op == EnumC0015Op.LFALSESKIP) {
            z = false;
        } else {
            if (enumC0015OpM11op != EnumC0015Op.LOADTRUE) {
                throw new IllegalStateException();
            }
            z = true;
        }
        int i6 = i - 1;
        if (i6 < 1 || !is_jmp(state, i6)) {
            i4 = -1;
        } else {
            int iTarget = state.code.target(i6);
            int i7 = i + 2;
            int iTarget2 = is_jmp_raw(state, i7) ? state.code.target(i7) : -1;
            if (iTarget == i7 || iTarget == iTarget2) {
                zArr[i6] = true;
                i4 = i - 2;
            } else {
                i4 = -1;
            }
        }
        if (z) {
            conditionInverse = condition.inverse();
            z2 = true;
        } else {
            conditionInverse = condition;
            z2 = false;
        }
        boolean zIs_jmp = is_jmp(state, i2);
        int i8 = i2 + 2;
        if (zIs_jmp) {
            int i9 = i2 + 1;
            branch2 = new Branch(i2, i2, Branch.Type.testset, conditionInverse, i9, i + 2, null);
            i5 = i;
            i8 = i9;
        } else {
            if (i8 == i) {
                branch = new Branch(i, i, Branch.Type.finalset, conditionInverse, i8, i + 2, null);
                i5 = i;
            } else {
                i5 = i;
                branch = new Branch(i2, i2, Branch.Type.testset, conditionInverse, i8, i5 + 2, null);
            }
            branch2 = branch;
        }
        branch2.target = state.code.m5A(i5);
        branch2.inverseValue = z2;
        insert_branch(state, branch2);
        if (i4 != -1) {
            if (zIs_jmp && i4 < i8) {
                i4++;
            }
            int i10 = i4;
            FinalSetCondition finalSetCondition = new FinalSetCondition(i10, branch2.target);
            Branch branch3 = new Branch(i10, i10, Branch.Type.finalset, finalSetCondition, i10, i5 + 2, finalSetCondition);
            branch3.target = branch2.target;
            insert_branch(state, branch3);
            branch2.finalset = finalSetCondition;
        }
    }

    private static void handle_test(State state, boolean[] zArr, int i, Condition condition, int i2, boolean z) {
        Code code = state.code;
        int i3 = i;
        int iFind_loadboolblock = find_loadboolblock(state, i2);
        if (iFind_loadboolblock >= 1) {
            if (z) {
                condition = condition.inverse();
            }
            handle_loadboolblock(state, zArr, iFind_loadboolblock, condition, i3, i2);
            i3 = i3;
        } else {
            int i4 = i2 - 2;
            int iFind_loadboolblock2 = i4 >= 1 ? find_loadboolblock(state, i4) : -1;
            if (iFind_loadboolblock2 == -1 || iFind_loadboolblock2 != i4 || code.m5A(i4) != condition.register() || has_statement(state, i3 + 2, i2 - 3)) {
                Branch branch = new Branch(i3, i3, Branch.Type.test, z ? condition.inverse() : condition, i3 + 2, i2, null);
                branch.target = code.m5A(i3);
                if (z) {
                    branch.inverseValue = true;
                }
                insert_branch(state, branch);
            } else {
                handle_testset(state, zArr, i3, condition, i2, condition.register(), z);
                i3 = i3;
            }
        }
        zArr[i3 + 1] = true;
    }

    /* JADX WARN: Code duplicated, block: B:32:0x0091  */
    private static void handle_testset(State state, boolean[] zArr, int i, Condition condition, int i2, int i3, boolean z) {
        int i4;
        int i5;
        if (state.f19r.isNoDebug && find_loadboolblock(state, i2) == -1) {
            Branch branch = new Branch(i, i, Branch.Type.test, z ? condition.inverse() : condition, i + 2, i2, null);
            branch.target = state.code.m5A(i);
            if (z) {
                branch.inverseValue = true;
            }
            insert_branch(state, branch);
            zArr[i + 1] = true;
            return;
        }
        int i6 = i + 2;
        Branch branch2 = new Branch(i, i, Branch.Type.testset, condition, i6, i2, null);
        branch2.target = i3;
        if (z) {
            branch2.inverseValue = true;
        }
        zArr[i + 1] = true;
        insert_branch(state, branch2);
        int i7 = i2 - 1;
        int iFind_loadboolblock = find_loadboolblock(state, i2 - 2);
        if (iFind_loadboolblock == -1 || state.code.m5A(iFind_loadboolblock) != i3) {
            int iMax = Math.max(i7, i6);
            i4 = i7;
            i5 = iMax;
        } else {
            int i8 = iFind_loadboolblock - 2;
            if (i8 >= 1) {
                int i9 = iFind_loadboolblock - 1;
                if (!is_jmp(state, i9) || (state.code.target(i9) != i2 && (!is_jmp_raw(state, i2) || state.code.target(i9) != state.code.target(i2)))) {
                    i8 = iFind_loadboolblock;
                }
            } else {
                i8 = iFind_loadboolblock;
            }
            i5 = i8;
            i4 = i5;
        }
        FinalSetCondition finalSetCondition = new FinalSetCondition(i4, i3);
        Branch branch3 = new Branch(i5, i5, Branch.Type.finalset, finalSetCondition, i4, i2, finalSetCondition);
        branch3.target = i3;
        insert_branch(state, branch3);
        branch2.finalset = finalSetCondition;
    }

    private static boolean has_statement(State state, int i, int i2) {
        for (int i3 = i; i3 <= i2; i3++) {
            if (is_statement(state, i3)) {
                return true;
            }
        }
        return state.f18d.hasStatement(i, i2);
    }

    private static void initialize_blocks(State state) {
        state.blocks = new LinkedList();
    }

    private static void insert_branch(State state, Branch branch) {
        raw_add_branch(state, branch);
    }

    private static boolean is_assignment(Branch branch) {
        return branch.type == Branch.Type.testset;
    }

    private static boolean is_close(State state, int i) {
        Code code = state.code;
        EnumC0015Op enumC0015OpM11op = code.m11op(i);
        if (enumC0015OpM11op == EnumC0015Op.CLOSE) {
            return true;
        }
        EnumC0015Op enumC0015Op = EnumC0015Op.JMP52;
        if (enumC0015OpM11op == enumC0015Op) {
            int iTarget = code.target(i);
            int i2 = i + 1;
            if (iTarget == i2) {
                return code.m5A(i) != 0;
            }
            if (i2 <= code.length && code.m11op(i2) == enumC0015Op && iTarget == code.target(i2) && code.m5A(i) != 0) {
                return true;
            }
        }
        return false;
    }

    private static boolean is_conditional(Branch branch) {
        Branch.Type type = branch.type;
        return type == Branch.Type.comparison || type == Branch.Type.test;
    }

    private static boolean is_hanger_resolvable(State state, Declaration[] declarationArr, Branch branch, Branch branch2) {
        if (branch.targetSecond != branch2.targetFirst || enclosing_block(state, branch.line) != enclosing_block(state, branch2.line) || splits_decl(branch.line, branch.targetFirst, branch2.line, declarationArr)) {
            return false;
        }
        if (state.function.header.version.useifbreakrewrite.get().booleanValue()) {
            int i = branch.targetFirst;
            int i2 = branch2.line;
            if (i == i2 - 1 && is_jmp(state, i2 - 1)) {
                return false;
            }
        }
        return true;
    }

    private static boolean is_jmp(State state, int i) {
        EnumC0015Op enumC0015OpM11op = state.code.m11op(i);
        if (enumC0015OpM11op == EnumC0015Op.JMP || enumC0015OpM11op == EnumC0015Op.JMP54) {
            return true;
        }
        if (enumC0015OpM11op == EnumC0015Op.JMP52) {
            return !is_close(state, i);
        }
        return false;
    }

    private static boolean is_jmp_raw(State state, int i) {
        EnumC0015Op enumC0015OpM11op = state.code.m11op(i);
        return enumC0015OpM11op == EnumC0015Op.JMP || enumC0015OpM11op == EnumC0015Op.JMP52 || enumC0015OpM11op == EnumC0015Op.JMP54;
    }

    private static boolean is_statement(State state, int i) {
        if (state.reverse_targets[i]) {
            return true;
        }
        Registers registers = state.f19r;
        if (!registers.getNewLocals(i).isEmpty()) {
            return true;
        }
        Code code = state.code;
        if (code.isUpvalueDeclaration(i)) {
            return false;
        }
        switch (C00111.$SwitchMap$unluac$decompile$Op[code.m11op(i).ordinal()]) {
            case Expression.PRECEDENCE_ATOMIC /* 13 */:
                if (code.m5A(i) != code.m7B(i) && registers.isLocal(code.m5A(i), i)) {
                    return true;
                }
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
            case Expression.PRECEDENCE_POW /* 12 */:
            case 14:
            case 15:
            case 115:
            case 116:
            case 117:
            case 118:
            case 119:
            case 120:
            case 121:
            case 122:
                return false;
            case OpV.LUA54 /* 16 */:
            case 17:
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
                return registers.isLocal(code.m5A(i), i);
            case 18:
            case 19:
            case 20:
                if (i == 1) {
                    return true;
                }
                EnumC0015Op enumC0015OpM11op = i >= 2 ? code.m11op(i - 1) : null;
                int i2 = i + 1;
                EnumC0015Op enumC0015OpM11op2 = i2 <= code.length ? code.m11op(i2) : null;
                if (enumC0015OpM11op == EnumC0015Op.f22EQ || enumC0015OpM11op == EnumC0015Op.f24LT || enumC0015OpM11op == EnumC0015Op.f23LE || enumC0015OpM11op == EnumC0015Op.EQ54 || enumC0015OpM11op == EnumC0015Op.LT54 || enumC0015OpM11op == EnumC0015Op.LE54 || enumC0015OpM11op == EnumC0015Op.EQK || enumC0015OpM11op == EnumC0015Op.EQI || enumC0015OpM11op == EnumC0015Op.LTI || enumC0015OpM11op == EnumC0015Op.LEI || enumC0015OpM11op == EnumC0015Op.GTI || enumC0015OpM11op == EnumC0015Op.GEI || enumC0015OpM11op == EnumC0015Op.TEST50 || enumC0015OpM11op == EnumC0015Op.TEST || enumC0015OpM11op == EnumC0015Op.TEST54 || enumC0015OpM11op == EnumC0015Op.TESTSET || enumC0015OpM11op == EnumC0015Op.TESTSET54) {
                    return false;
                }
                return (enumC0015OpM11op2 != EnumC0015Op.LOADBOOL || code.m9C(i2) == 0) && enumC0015OpM11op2 != EnumC0015Op.LFALSESKIP;
            case 21:
            case 22:
            case 23:
            case Common.MIN_SDK_VERSION /* 24 */:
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
                return true;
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
            case 79:
            case TestFile.DEFAULT_VERSION /* 80 */:
            case 81:
            case 82:
            case 83:
            case 84:
            case 85:
            case 86:
            case 87:
            case 88:
                return false;
            case 89:
            case 90:
            case 91:
                if (i <= 1) {
                    throw new IllegalStateException();
                }
                int i3 = i - 1;
                return registers.isLocal(code.m5A(i3), i3);
            case 92:
                for (int iM5A = code.m5A(i); iM5A <= code.m7B(i); iM5A++) {
                    if (registers.isLocal(iM5A, i)) {
                        return true;
                    }
                }
                return false;
            case 93:
                for (int iM5A2 = code.m5A(i); iM5A2 <= code.m7B(i) + code.m5A(i); iM5A2++) {
                    if (registers.isLocal(iM5A2, i)) {
                        return true;
                    }
                    break;
                }
                return false;
            case 113:
            case 114:
                return registers.isLocal(code.m5A(i), i) || registers.isLocal(code.m5A(i) + 1, i);
            case 123:
                int iM5A3 = code.m5A(i);
                int iM9C = code.m9C(i);
                if (iM9C == 1) {
                    return true;
                }
                if (iM9C == 0) {
                    iM9C = (registers.registers - iM5A3) + 1;
                }
                for (int i4 = iM5A3; i4 < (iM5A3 + iM9C) - 1; i4++) {
                    if (registers.isLocal(i4, i)) {
                        return true;
                    }
                }
                return false;
            case 124:
                int iM5A4 = code.m5A(i);
                int iM7B = code.m7B(i);
                if (iM7B == 0) {
                    iM7B = (registers.registers - iM5A4) + 1;
                }
                for (int i5 = iM5A4; i5 < (iM5A4 + iM7B) - 1; i5++) {
                    if (registers.isLocal(i5, i)) {
                        return true;
                    }
                }
                return false;
            case 125:
                int iM5A5 = code.m5A(i);
                int iM9C2 = code.m9C(i);
                if (iM9C2 == 0) {
                    iM9C2 = (registers.registers - iM5A5) + 1;
                }
                for (int i6 = iM5A5; i6 < (iM5A5 + iM9C2) - 1; i6++) {
                    if (registers.isLocal(i6, i)) {
                        return true;
                    }
                }
                return false;
            case 126:
            case 127:
            case 128:
            case 129:
                return false;
            case 130:
            case 131:
                throw new IllegalStateException();
            default:
                throw new IllegalStateException("Illegal opcode: ".concat(String.valueOf(code.m11op(i))));
        }
    }

    private static void link_branches(State state) {
        Branch branch = null;
        for (int i = 0; i < state.branches.length; i++) {
            int i2 = 0;
            while (i2 < 3) {
                if (i2 == 0) {
                    List<Branch> list = state.finalsetbranches.get(i);
                    if (list != null) {
                        for (Branch branch2 : list) {
                            branch2.previous = branch;
                            if (branch != null) {
                                branch.next = branch2;
                            } else {
                                state.begin_branch = branch2;
                            }
                            branch = branch2;
                        }
                    }
                } else {
                    Branch branch3 = (i2 == 1 ? state.setbranches : state.branches)[i];
                    if (branch3 != null) {
                        branch3.previous = branch;
                        if (branch != null) {
                            branch.next = branch3;
                        } else {
                            state.begin_branch = branch3;
                        }
                        branch = branch3;
                    }
                }
                i2++;
            }
        }
        state.end_branch = branch;
    }

    public static Result process(Decompiler decompiler, Registers registers) {
        State state = new State(0);
        state.f18d = decompiler;
        state.function = decompiler.function;
        state.f19r = registers;
        Code code = decompiler.code;
        state.code = code;
        state.labels = new boolean[code.length + 1];
        find_reverse_targets(state);
        find_branches(state);
        combine_branches(state);
        resolve_lines(state);
        initialize_blocks(state);
        find_fixed_blocks(state);
        find_while_loops(state, decompiler.declList);
        find_repeat_loops(state);
        find_if_break(state, decompiler.declList);
        find_set_blocks(state);
        find_pseudo_goto_statements(state, decompiler.declList);
        find_do_blocks(state, decompiler.declList);
        Collections.sort(state.blocks);
        return new Result(state);
    }

    private static void process_condition(State state, boolean[] zArr, int i, Condition condition, boolean z) {
        boolean[] zArr2;
        int i2 = i + 1;
        int iTarget = state.code.target(i2);
        if (z) {
            condition = condition.inverse();
        }
        Condition condition2 = condition;
        int iFind_loadboolblock = find_loadboolblock(state, iTarget);
        if (iFind_loadboolblock >= 1) {
            handle_loadboolblock(state, zArr, iFind_loadboolblock, condition2, i, iTarget);
            zArr2 = zArr;
        } else {
            zArr2 = zArr;
            Branch branch = new Branch(i, i, Branch.Type.comparison, condition2, i + 2, iTarget, null);
            if (z) {
                branch.inverseValue = true;
            }
            insert_branch(state, branch);
        }
        zArr2[i2] = true;
    }

    private static void raw_add_branch(State state, Branch branch) {
        Branch.Type type = branch.type;
        if (type != Branch.Type.finalset) {
            if (type == Branch.Type.testset) {
                state.setbranches[branch.line] = branch;
                return;
            } else {
                state.branches[branch.line] = branch;
                return;
            }
        }
        List<Branch> linkedList = state.finalsetbranches.get(branch.line);
        if (linkedList == null) {
            linkedList = new LinkedList<>();
            state.finalsetbranches.set(branch.line, linkedList);
        }
        linkedList.add(branch);
    }

    private static void raw_remove_branch(State state, Branch branch) {
        Branch.Type type = branch.type;
        if (type == Branch.Type.finalset) {
            List<Branch> list = state.finalsetbranches.get(branch.line);
            if (list == null) {
                throw new IllegalStateException();
            }
            list.remove(branch);
            return;
        }
        if (type == Branch.Type.testset) {
            state.setbranches[branch.line] = null;
        } else {
            state.branches[branch.line] = null;
        }
    }

    private static void remove_branch(State state, Branch branch) {
        raw_remove_branch(state, branch);
        Branch branch2 = branch.previous;
        Branch branch3 = branch.next;
        if (branch2 != null) {
            branch2.next = branch3;
        } else {
            state.begin_branch = branch3;
        }
        if (branch3 != null) {
            branch3.previous = branch2;
        } else {
            state.end_branch = branch2;
        }
    }

    private static void replace_branch(State state, Branch branch, Branch branch2, Branch branch3) {
        remove_branch(state, branch);
        raw_remove_branch(state, branch2);
        Branch branch4 = branch2.previous;
        branch3.previous = branch4;
        if (branch4 == null) {
            state.begin_branch = branch3;
        } else {
            branch4.next = branch3;
        }
        Branch branch5 = branch2.next;
        branch3.next = branch5;
        if (branch5 == null) {
            state.end_branch = branch3;
        } else {
            branch5.previous = branch3;
        }
        raw_add_branch(state, branch3);
    }

    private static void resolve_else(State state, Stack<Branch> stack, Stack<Branch> stack2, Stack<ElseEndBlock> stack3, Branch branch, Branch branch2, int i) {
        while (!stack3.isEmpty() && stack3.peek().end == i && stack3.peek().begin >= branch.targetFirst) {
            stack3.pop().end = branch2.line;
        }
        Stack stack4 = new Stack();
        while (!stack2.isEmpty() && stack2.peek().targetSecond == i && stack2.peek().line > branch.line) {
            Branch branchPop = stack2.pop();
            branchPop.targetSecond = branch2.line;
            Block blockEnclosing_breakable_block = enclosing_breakable_block(state, branchPop.line);
            if (blockEnclosing_breakable_block == null || branchPop.targetSecond < blockEnclosing_breakable_block.end) {
                stack.push(branchPop);
                if (resolve_if_stack(state, stack, branch2.line) == null) {
                    throw new IllegalStateException();
                }
            } else {
                stack4.push(branchPop);
            }
        }
        while (!stack4.isEmpty()) {
            stack2.push((Branch) stack4.pop());
        }
        unredirect_finalsets(state, i, branch2.line, branch.targetFirst);
        Stack stack5 = new Stack();
        while (!stack.isEmpty() && stack.peek().line > branch.line && stack.peek().targetSecond == branch2.targetSecond) {
            stack.peek().targetSecond = branch2.line;
            stack5.push(stack.pop());
        }
        while (!stack5.isEmpty()) {
            stack.push((Branch) stack5.pop());
        }
        branch2.targetSecond = i;
        List<Block> list = state.blocks;
        LFunction lFunction = state.function;
        Condition condition = branch.cond;
        int i2 = branch.targetFirst;
        int i3 = branch.targetSecond;
        list.add(new IfThenElseBlock(lFunction, condition, i2, i3, i, get_close_type(state, i3 - 2), branch.targetSecond - 2));
        LFunction lFunction2 = state.function;
        int i4 = branch.targetSecond;
        int i5 = branch2.targetSecond;
        ElseEndBlock elseEndBlock = new ElseEndBlock(lFunction2, i4, i5, get_close_type(state, i5 - 1), branch2.targetSecond - 1);
        state.blocks.add(elseEndBlock);
        stack3.push(elseEndBlock);
        remove_branch(state, branch2);
    }

    private static void resolve_hanger(State state, Declaration[] declarationArr, Stack<Branch> stack, Branch branch, Branch branch2) {
        branch.targetSecond = branch2.line;
        stack.push(branch);
        if (resolve_if_stack(state, stack, branch2.line) == null) {
            throw new IllegalStateException();
        }
    }

    private static void resolve_hangers(State state, Declaration[] declarationArr, Stack<Branch> stack, Stack<Branch> stack2, Branch branch) {
        while (!stack2.isEmpty() && is_hanger_resolvable(state, declarationArr, stack2.peek(), branch)) {
            resolve_hanger(state, declarationArr, stack, stack2.pop(), branch);
        }
    }

    /* JADX WARN: Code duplicated, block: B:15:0x007d  */
    /* JADX WARN: Code duplicated, block: B:18:0x0097  */
    private static Block resolve_if_stack(State state, Stack<Branch> stack, int i) {
        IfThenEndBlock ifThenEndBlock;
        if (stack.isEmpty() || stack_reach(state, stack) > i) {
            return null;
        }
        Branch branchPop = stack.pop();
        int iTarget = state.code.target(branchPop.targetFirst - 1);
        if (state.function.header.version.useifbreakrewrite.get().booleanValue() && state.function.header.version.usegoto.get().booleanValue()) {
            int i2 = branchPop.targetFirst;
            if (i2 + 1 == branchPop.targetSecond && is_jmp(state, i2)) {
                LFunction lFunction = state.function;
                Registers registers = state.f19r;
                Condition conditionInverse = branchPop.cond.inverse();
                int i3 = branchPop.targetFirst;
                ifThenEndBlock = new IfThenEndBlock(lFunction, registers, conditionInverse, i3 - 1, i3 - 1);
                ifThenEndBlock.addStatement(new Goto(state.function, branchPop.targetFirst - 1, branchPop.targetSecond));
                state.labels[branchPop.targetSecond] = true;
            } else {
                LFunction lFunction2 = state.function;
                Registers registers2 = state.f19r;
                Condition condition = branchPop.cond;
                int i4 = branchPop.targetFirst;
                int i5 = branchPop.targetSecond;
                CloseType closeType = get_close_type(state, i5 - 1);
                int i6 = branchPop.targetSecond;
                ifThenEndBlock = new IfThenEndBlock(lFunction2, registers2, condition, i4, i5, closeType, i6 - 1, iTarget != i6);
            }
        } else {
            LFunction lFunction3 = state.function;
            Registers registers3 = state.f19r;
            Condition condition2 = branchPop.cond;
            int i7 = branchPop.targetFirst;
            int i8 = branchPop.targetSecond;
            CloseType closeType2 = get_close_type(state, i8 - 1);
            int i9 = branchPop.targetSecond;
            ifThenEndBlock = new IfThenEndBlock(lFunction3, registers3, condition2, i7, i8, closeType2, i9 - 1, iTarget != i9);
        }
        state.blocks.add(ifThenEndBlock);
        remove_branch(state, branchPop);
        return ifThenEndBlock;
    }

    private static void resolve_lines(State state) {
        int[] iArr = new int[state.code.length + 1];
        Arrays.fill(iArr, -1);
        for (int i = 1; i <= state.code.length; i++) {
            Branch branch = state.branches[i];
            int i2 = i;
            while (branch != null && branch.type == Branch.Type.jump) {
                int i3 = iArr[i2];
                if (i3 >= 1) {
                    i2 = i3;
                    break;
                } else if (i3 == -2) {
                    i2 = branch.targetSecond;
                    break;
                } else {
                    iArr[i2] = -2;
                    i2 = branch.targetSecond;
                    branch = state.branches[i2];
                }
            }
            if (i2 == i && state.code.m11op(i) == EnumC0015Op.JMP52 && is_close(state, i)) {
                i2 = i + 1;
            }
            iArr[i] = i2;
        }
        state.resolved = iArr;
    }

    private static boolean splits_decl(int i, int i2, int i3, Declaration[] declarationArr) {
        for (Declaration declaration : declarationArr) {
            if (declaration.isSplitBy(i, i2, i3)) {
                return true;
            }
        }
        return false;
    }

    private static int stack_reach(State state, Stack<Branch> stack) {
        for (int i = 0; i < stack.size(); i++) {
            Branch branchPeek = stack.peek(i);
            Block blockEnclosing_breakable_block = enclosing_breakable_block(state, branchPeek.line);
            if (blockEnclosing_breakable_block == null || blockEnclosing_breakable_block.end != branchPeek.targetSecond) {
                return branchPeek.targetSecond;
            }
        }
        return Integer.MAX_VALUE;
    }

    private static void strictScopeCheck(State state) {
        if (state.function.header.config.strict_scope) {
            throw new RuntimeException("Violation of strict scope rule");
        }
    }

    private static void unredirect(State state, int i, int i2, int i3, int i4) {
        for (Branch branch = state.begin_branch; branch != null; branch = branch.next) {
            int i5 = branch.line;
            if (i5 >= i && i5 < i2 && branch.targetSecond == i4) {
                if (branch.type == Branch.Type.finalset) {
                    int i6 = i3 - 1;
                    branch.targetFirst = i6;
                    branch.targetSecond = i3;
                    FinalSetCondition finalSetCondition = branch.finalset;
                    if (finalSetCondition != null) {
                        finalSetCondition.line = i6;
                    }
                } else {
                    branch.targetSecond = i3;
                    if (branch.targetFirst == i4) {
                        branch.targetFirst = i3;
                    }
                }
            }
        }
    }

    private static void unredirect_finalsets(State state, int i, int i2, int i3) {
        int i4;
        for (Branch branch = state.begin_branch; branch != null; branch = branch.next) {
            if (branch.type == Branch.Type.finalset && branch.targetSecond == i && (i4 = branch.line) < i2 && i4 >= i3) {
                int i5 = i2 - 1;
                branch.targetFirst = i5;
                branch.targetSecond = i2;
                FinalSetCondition finalSetCondition = branch.finalset;
                if (finalSetCondition != null) {
                    finalSetCondition.line = i5;
                }
            }
        }
    }

    private static boolean is_assignment(Branch branch, int i) {
        Branch.Type type = branch.type;
        if (type != Branch.Type.testset) {
            return type == Branch.Type.test && branch.target == i;
        }
        return true;
    }

    private static boolean is_hanger_resolvable(State state, Declaration[] declarationArr, Branch branch, Stack<Branch> stack) {
        for (int i = 0; i < stack.size(); i++) {
            if (is_hanger_resolvable(state, declarationArr, branch, stack.peek(i))) {
                return true;
            }
        }
        return false;
    }
}
