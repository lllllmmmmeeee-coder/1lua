package unluac.decompile;

import com.chaquo.python.internal.Common;
import java.lang.reflect.Array;
import java.util.ArrayList;
import unluac.Version;
import unluac.decompile.expression.Expression;
import unluac.parse.LFloatNumber;
import unluac.parse.LUpvalue;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class VariableFinder {

    /* JADX INFO: renamed from: lc */
    static int f51lc;

    /* JADX INFO: renamed from: unluac.decompile.VariableFinder$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00201 {
        static final /* synthetic */ int[] $SwitchMap$unluac$Version$VarArgType;
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$Op;

        static {
            int[] iArr = new int[Version.VarArgType.values().length];
            $SwitchMap$unluac$Version$VarArgType = iArr;
            try {
                iArr[Version.VarArgType.ARG.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$Version$VarArgType[Version.VarArgType.HYBRID.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$Version$VarArgType[Version.VarArgType.ELLIPSIS.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            int[] iArr2 = new int[EnumC0015Op.values().length];
            $SwitchMap$unluac$decompile$Op = iArr2;
            try {
                iArr2[EnumC0015Op.MOVE.ordinal()] = 1;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADK.ordinal()] = 2;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADBOOL.ordinal()] = 3;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETUPVAL.ordinal()] = 4;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETGLOBAL.ordinal()] = 5;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE.ordinal()] = 6;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NEWTABLE50.ordinal()] = 7;
            } catch (NoSuchFieldError unused10) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADNIL.ordinal()] = 8;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LOADNIL52.ordinal()] = 9;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.GETTABLE.ordinal()] = 10;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETGLOBAL.ordinal()] = 11;
            } catch (NoSuchFieldError unused14) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETUPVAL.ordinal()] = 12;
            } catch (NoSuchFieldError unused15) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETTABLE.ordinal()] = 13;
            } catch (NoSuchFieldError unused16) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.ADD.ordinal()] = 14;
            } catch (NoSuchFieldError unused17) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SUB.ordinal()] = 15;
            } catch (NoSuchFieldError unused18) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MUL.ordinal()] = 16;
            } catch (NoSuchFieldError unused19) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.DIV.ordinal()] = 17;
            } catch (NoSuchFieldError unused20) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.MOD.ordinal()] = 18;
            } catch (NoSuchFieldError unused21) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.POW.ordinal()] = 19;
            } catch (NoSuchFieldError unused22) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SELF.ordinal()] = 20;
            } catch (NoSuchFieldError unused23) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.UNM.ordinal()] = 21;
            } catch (NoSuchFieldError unused24) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.NOT.ordinal()] = 22;
            } catch (NoSuchFieldError unused25) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.LEN.ordinal()] = 23;
            } catch (NoSuchFieldError unused26) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CONCAT.ordinal()] = 24;
            } catch (NoSuchFieldError unused27) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.SETLIST.ordinal()] = 25;
            } catch (NoSuchFieldError unused28) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP.ordinal()] = 26;
            } catch (NoSuchFieldError unused29) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.JMP52.ordinal()] = 27;
            } catch (NoSuchFieldError unused30) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f22EQ.ordinal()] = 28;
            } catch (NoSuchFieldError unused31) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f24LT.ordinal()] = 29;
            } catch (NoSuchFieldError unused32) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f23LE.ordinal()] = 30;
            } catch (NoSuchFieldError unused33) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TEST.ordinal()] = 31;
            } catch (NoSuchFieldError unused34) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TESTSET.ordinal()] = 32;
            } catch (NoSuchFieldError unused35) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CLOSURE.ordinal()] = 33;
            } catch (NoSuchFieldError unused36) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.CALL.ordinal()] = 34;
            } catch (NoSuchFieldError unused37) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.TAILCALL.ordinal()] = 35;
            } catch (NoSuchFieldError unused38) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.RETURN.ordinal()] = 36;
            } catch (NoSuchFieldError unused39) {
            }
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class RegisterState {
        int last_written = 1;
        int last_read = -1;
        int read_count = 0;
        boolean temporary = false;
        boolean local = false;
        boolean read = false;
        boolean written = false;
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class RegisterStates {
        private int lines;
        private int registers;
        private RegisterState[][] states;

        public RegisterStates(int i, int i2) {
            this.registers = i;
            this.lines = i2;
            this.states = (RegisterState[][]) Array.newInstance((Class<?>) RegisterState.class, i2, i);
            for (int i3 = 0; i3 < i2; i3++) {
                for (int i4 = 0; i4 < i; i4++) {
                    this.states[i3][i4] = new RegisterState();
                }
            }
        }

        public RegisterState get(int i, int i2) {
            return this.states[i2 - 1][i];
        }

        public void nextLine(int i) {
            int i2 = i + 1;
            if (i2 < this.lines) {
                for (int i3 = 0; i3 < this.registers; i3++) {
                    if (get(i3, i).last_written > get(i3, i2).last_written) {
                        get(i3, i2).last_written = get(i3, i).last_written;
                    }
                }
            }
        }

        public void setLocalRead(int i, int i2) {
            for (int i3 = 0; i3 <= i; i3++) {
                get(i3, get(i3, i2).last_written).local = true;
            }
        }

        public void setLocalWrite(int i, int i2, int i3) {
            for (int i4 = 0; i4 < i; i4++) {
                get(i4, get(i4, i3).last_written).local = true;
            }
            while (i <= i2) {
                get(i, i3).local = true;
                i++;
            }
        }

        public void setRead(int i, int i2) {
            get(i, i2).read = true;
            get(i, get(i, i2).last_written).read_count++;
            get(i, get(i, i2).last_written).last_read = i2;
        }

        public void setTemporaryRead(int i, int i2) {
            while (i < this.registers) {
                get(i, get(i, i2).last_written).temporary = true;
                i++;
            }
        }

        public void setTemporaryWrite(int i, int i2, int i3) {
            for (int i4 = i2 + 1; i4 < this.registers; i4++) {
                get(i4, get(i4, i3).last_written).temporary = true;
            }
            while (i <= i2) {
                get(i, i3).temporary = true;
                i++;
            }
        }

        public void setWritten(int i, int i2) {
            get(i, i2).written = true;
            get(i, i2 + 1).last_written = i2;
        }
    }

    private VariableFinder() {
    }

    private static boolean isConstantReference(Decompiler decompiler, int i) {
        return decompiler.function.header.extractor.is_k(i);
    }

    /* JADX WARN: Code duplicated, block: B:145:0x027c  */
    /* JADX WARN: Code duplicated, block: B:262:0x028a A[SYNTHETIC] */
    /* JADX WARN: Code duplicated, block: B:264:0x027a A[SYNTHETIC] */
    public static Declaration[] process(Decompiler decompiler, int i, int i2) {
        String str;
        int i3;
        int i4;
        int i5;
        boolean z;
        int i6;
        int i7;
        String str2;
        int i8;
        int size;
        int i9;
        int iIntValue;
        int i10;
        Code code = decompiler.code;
        RegisterStates registerStates = new RegisterStates(i2, code.length());
        boolean[] zArr = new boolean[code.length()];
        int i11 = 1;
        for (int i12 = 1; i12 <= code.length(); i12++) {
            registerStates.nextLine(i12);
            if (!zArr[i12 - 1]) {
                int iM5A = code.m5A(i12);
                int iM7B = code.m7B(i12);
                int iM9C = code.m9C(i12);
                switch (C00201.$SwitchMap$unluac$decompile$Op[code.m11op(i12).ordinal()]) {
                    case 1:
                        registerStates.setWritten(iM5A, i12);
                        registerStates.setRead(iM7B, i12);
                        if (iM5A < iM7B) {
                            registerStates.setLocalWrite(iM5A, iM5A, i12);
                        } else if (iM7B < iM5A) {
                            registerStates.setLocalRead(iM7B, i12);
                        }
                        break;
                    case 2:
                    case Expression.PRECEDENCE_COMPARE /* 3 */:
                    case 4:
                    case Expression.PRECEDENCE_BXOR /* 5 */:
                    case Expression.PRECEDENCE_BAND /* 6 */:
                    case Expression.PRECEDENCE_SHIFT /* 7 */:
                        registerStates.setWritten(iM5A, i12);
                        break;
                    case 8:
                        for (int iM5A2 = code.m5A(i12); iM5A2 <= iM7B; iM5A2++) {
                            registerStates.setWritten(iM5A2, i12);
                        }
                        break;
                    case Expression.PRECEDENCE_ADD /* 9 */:
                        int i13 = iM5A + iM7B;
                        for (int iM5A3 = code.m5A(i12); iM5A3 <= i13; iM5A3++) {
                            registerStates.setWritten(iM5A3, i12);
                        }
                        break;
                    case Expression.PRECEDENCE_MUL /* 10 */:
                        registerStates.setWritten(iM5A, i12);
                        if (!isConstantReference(decompiler, code.m7B(i12))) {
                            registerStates.setRead(iM7B, i12);
                        }
                        if (!isConstantReference(decompiler, code.m9C(i12))) {
                            registerStates.setRead(iM9C, i12);
                        }
                        break;
                    case Expression.PRECEDENCE_UNARY /* 11 */:
                    case Expression.PRECEDENCE_POW /* 12 */:
                        registerStates.setRead(iM5A, i12);
                        break;
                    case Expression.PRECEDENCE_ATOMIC /* 13 */:
                    case 14:
                    case 15:
                    case OpV.LUA54 /* 16 */:
                    case 17:
                    case 18:
                    case 19:
                        registerStates.setWritten(iM5A, i12);
                        if (!isConstantReference(decompiler, code.m7B(i12))) {
                            registerStates.setRead(iM7B, i12);
                        }
                        if (!isConstantReference(decompiler, code.m9C(i12))) {
                            registerStates.setRead(iM9C, i12);
                        }
                        break;
                    case 20:
                        registerStates.setWritten(iM5A, i12);
                        registerStates.setWritten(iM5A + 1, i12);
                        registerStates.setRead(iM7B, i12);
                        if (!isConstantReference(decompiler, code.m9C(i12))) {
                            registerStates.setRead(iM9C, i12);
                        }
                        break;
                    case 21:
                    case 22:
                    case 23:
                        registerStates.get(code.m5A(i12), i12).written = true;
                        registerStates.get(code.m7B(i12), i12).read = true;
                        break;
                    case Common.MIN_SDK_VERSION /* 24 */:
                        registerStates.setWritten(iM5A, i12);
                        while (iM7B <= iM9C) {
                            registerStates.setRead(iM7B, i12);
                            registerStates.setTemporaryRead(iM7B, i12);
                            iM7B++;
                        }
                        break;
                    case 25:
                        registerStates.setTemporaryRead(iM5A + 1, i12);
                        break;
                    case 28:
                    case LFloatNumber.NAN_SHIFT_OFFSET /* 29 */:
                    case 30:
                        if (!isConstantReference(decompiler, code.m7B(i12))) {
                            registerStates.setRead(iM7B, i12);
                        }
                        if (!isConstantReference(decompiler, code.m9C(i12))) {
                            registerStates.setRead(iM9C, i12);
                        }
                        break;
                    case 31:
                        registerStates.setRead(iM5A, i12);
                        break;
                    case 32:
                        registerStates.setWritten(iM5A, i12);
                        registerStates.setLocalWrite(iM5A, iM5A, i12);
                        registerStates.setRead(iM7B, i12);
                        break;
                    case 33:
                        for (LUpvalue lUpvalue : decompiler.function.functions[code.m8Bx(i12)].upvalues) {
                            if (lUpvalue.instack) {
                                registerStates.setLocalRead(lUpvalue.idx, i12);
                            }
                        }
                        registerStates.get(code.m5A(i12), i12).written = true;
                        break;
                    case 34:
                    case 35:
                        if (code.m11op(i12) != EnumC0015Op.TAILCALL && iM9C >= 2) {
                            for (int i14 = iM5A; i14 <= (iM5A + iM9C) - 2; i14++) {
                                registerStates.setWritten(i14, i12);
                            }
                        }
                        for (int i15 = iM5A; i15 <= (iM5A + iM7B) - 1; i15++) {
                            registerStates.setRead(i15, i12);
                            registerStates.setTemporaryRead(i15, i12);
                        }
                        if (iM9C >= 2) {
                            int i16 = (iM9C + iM5A) - 2;
                            for (int i17 = i12 + 1; i16 >= iM5A && i17 <= code.length(); i17++) {
                                if (code.m11op(i17) == EnumC0015Op.MOVE && code.m7B(i17) == i16) {
                                    registerStates.setWritten(code.m5A(i17), i17);
                                    registerStates.setRead(code.m7B(i17), i17);
                                    registerStates.setLocalWrite(code.m5A(i17), code.m5A(i17), i17);
                                    zArr[i17 - 1] = true;
                                }
                                i16--;
                            }
                        }
                        break;
                    case Common.COMPILE_SDK_VERSION /* 36 */:
                        if (iM7B == 0) {
                            iM7B = (i2 - code.m5A(i12)) + 1;
                        }
                        for (int i18 = iM5A; i18 <= (iM5A + iM7B) - 2; i18++) {
                            registerStates.get(i18, i12).read = true;
                        }
                        break;
                }
            }
        }
        for (int i19 = 0; i19 < i2; i19++) {
            registerStates.setWritten(i19, 1);
        }
        for (int i20 = 1; i20 <= code.length(); i20++) {
            for (int i21 = 0; i21 < i2; i21++) {
                RegisterState registerState = registerStates.get(i21, i20);
                if (registerState.written && ((i10 = registerState.read_count) >= 2 || (i20 >= 2 && i10 == 0))) {
                    registerStates.setLocalWrite(i21, i21, i20);
                }
            }
        }
        for (int i22 = 1; i22 <= code.length(); i22++) {
            for (int i23 = 0; i23 < i2; i23++) {
                RegisterState registerState2 = registerStates.get(i23, i22);
                if (registerState2.written && registerState2.temporary) {
                    ArrayList arrayList = new ArrayList();
                    for (int i24 = 0; i24 < i2; i24++) {
                        RegisterState registerState3 = registerStates.get(i24, i22);
                        if (registerState3.read && !registerState3.local) {
                            arrayList.add(Integer.valueOf(i24));
                        }
                    }
                    for (int i25 = i22 - 1; i25 >= 1; i25--) {
                        boolean z2 = false;
                        for (int i26 = 0; i26 < i2; i26++) {
                            if (registerStates.get(i26, i25).written && arrayList.contains(Integer.valueOf(i26))) {
                                arrayList.remove(Integer.valueOf(i26));
                                z2 = true;
                            }
                        }
                        if (z2) {
                            for (int i27 = 0; i27 < i2; i27++) {
                                RegisterState registerState4 = registerStates.get(i27, i25);
                                if (registerState4.read && !registerState4.local) {
                                    arrayList.add(Integer.valueOf(i27));
                                }
                            }
                        } else {
                            size = arrayList.size();
                            i9 = 0;
                            while (i9 < size) {
                                Object obj = arrayList.get(i9);
                                i9++;
                                iIntValue = ((Integer) obj).intValue();
                                if (i25 >= 1) {
                                    registerStates.setLocalRead(iIntValue, i25);
                                }
                            }
                        }
                    }
                    size = arrayList.size();
                    i9 = 0;
                    while (i9 < size) {
                        Object obj2 = arrayList.get(i9);
                        i9++;
                        iIntValue = ((Integer) obj2).intValue();
                        if (i25 >= 1) {
                            registerStates.setLocalRead(iIntValue, i25);
                        }
                    }
                }
            }
        }
        ArrayList arrayList2 = new ArrayList(i2);
        int i28 = 0;
        while (i28 < i2) {
            if (i28 < i) {
                str = "A";
                i3 = i11;
            } else {
                str = "L";
                i3 = 0;
            }
            if (i28 != i || (!((i8 = C00201.$SwitchMap$unluac$Version$VarArgType[decompiler.getVersion().varargtype.get().ordinal()]) == i11 || i8 == 2) || (decompiler.function.vararg & i11) == 0)) {
                i4 = 0;
            } else {
                i3 = i11;
                i4 = i3;
            }
            if (i3 == 0) {
                z = false;
                i6 = 0;
                i7 = 0;
                int i29 = 0;
                for (int i30 = i11; i30 <= code.length(); i30++) {
                    RegisterState registerState5 = registerStates.get(i28, i30);
                    if (registerState5.local) {
                        i3 = 1;
                        z = false;
                    }
                    if (registerState5.temporary) {
                        i29 = i30 + 1;
                        z = true;
                    }
                    if (registerState5.read) {
                        i6++;
                        i7 = 0;
                    }
                    if (registerState5.written) {
                        if (i7 > 0 && i6 == 0) {
                            i3 = 1;
                            z = false;
                        }
                        i7++;
                        i6 = 0;
                    }
                }
                i5 = i29;
            } else {
                i5 = 0;
                z = false;
                i6 = 0;
                i7 = 0;
            }
            if (i3 == 0 && !z && (i6 >= 2 || (i6 == 0 && i7 != 0))) {
                i3 = 1;
            }
            if (i3 != 0) {
                if (i4 != 0) {
                    str2 = "arg";
                } else {
                    int i31 = f51lc;
                    f51lc = i31 + 1;
                    str2 = str + i28 + "_" + i31;
                }
                Declaration declaration = new Declaration(str2, i5, decompiler.getVersion().outerblockscopeadjustment.get().intValue() + code.length());
                declaration.register = i28;
                arrayList2.add(declaration);
            }
            i28++;
            i11 = 1;
        }
        return (Declaration[]) arrayList2.toArray(new Declaration[arrayList2.size()]);
    }
}
