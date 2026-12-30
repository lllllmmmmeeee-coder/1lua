package unluac.decompile;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import unluac.Version;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class OpcodeMap {
    private Map<String, EnumC0015Op> lookup;
    private EnumC0015Op[] map;

    /* JADX INFO: renamed from: unluac.decompile.OpcodeMap$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00161 {
        static final /* synthetic */ int[] $SwitchMap$unluac$Version$OpcodeMapType;

        static {
            int[] iArr = new int[Version.OpcodeMapType.values().length];
            $SwitchMap$unluac$Version$OpcodeMapType = iArr;
            try {
                iArr[Version.OpcodeMapType.LUA50.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$Version$OpcodeMapType[Version.OpcodeMapType.LUA51.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$Version$OpcodeMapType[Version.OpcodeMapType.LUA52.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$Version$OpcodeMapType[Version.OpcodeMapType.LUA53.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$Version$OpcodeMapType[Version.OpcodeMapType.LUA54.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
        }
    }

    public OpcodeMap(Map<Integer, EnumC0015Op> map) {
        Iterator<Integer> it = map.keySet().iterator();
        int iMax = -1;
        while (it.hasNext()) {
            iMax = Math.max(it.next().intValue(), iMax);
        }
        this.map = new EnumC0015Op[iMax + 1];
        for (Map.Entry<Integer, EnumC0015Op> entry : map.entrySet()) {
            this.map[entry.getKey().intValue()] = entry.getValue();
        }
        init_lookup();
        setup_lookup(false);
    }

    private void allow_51_math_lookup() {
        allow_ops_lookup(new EnumC0015Op[]{EnumC0015Op.MOD, EnumC0015Op.LEN});
    }

    private void allow_53_math_lookup() {
        allow_ops_lookup(new EnumC0015Op[]{EnumC0015Op.IDIV, EnumC0015Op.BAND, EnumC0015Op.BOR, EnumC0015Op.BXOR, EnumC0015Op.SHL, EnumC0015Op.SHR, EnumC0015Op.BNOT});
    }

    private void allow_ops_lookup(EnumC0015Op[] enumC0015OpArr) {
        for (EnumC0015Op enumC0015Op : enumC0015OpArr) {
            String str = enumC0015Op.name;
            if (this.lookup.containsKey(str)) {
                throw new IllegalStateException();
            }
            this.lookup.put(str, enumC0015Op);
        }
    }

    private void init_lookup() {
        this.lookup = new HashMap();
    }

    private void setup_lookup(boolean z) {
        int i = 0;
        while (true) {
            EnumC0015Op[] enumC0015OpArr = this.map;
            if (i >= enumC0015OpArr.length) {
                return;
            }
            EnumC0015Op enumC0015Op = enumC0015OpArr[i];
            if (enumC0015Op != null) {
                String str = enumC0015Op.name;
                if (!this.lookup.containsKey(str)) {
                    this.lookup.put(str, this.map[i]);
                } else if (z) {
                    throw new IllegalStateException(str);
                }
            } else if (z) {
                throw new IllegalStateException();
            }
            i++;
        }
    }

    public EnumC0015Op get(int i) {
        if (i < 0) {
            return null;
        }
        EnumC0015Op[] enumC0015OpArr = this.map;
        if (i < enumC0015OpArr.length) {
            return enumC0015OpArr[i];
        }
        return null;
    }

    public int size() {
        return this.map.length;
    }

    public EnumC0015Op get(String str) {
        return this.lookup.get(str);
    }

    public OpcodeMap(Version.OpcodeMapType opcodeMapType) {
        init_lookup();
        int i = C00161.$SwitchMap$unluac$Version$OpcodeMapType[opcodeMapType.ordinal()];
        if (i == 1) {
            this.map = new EnumC0015Op[]{EnumC0015Op.MOVE, EnumC0015Op.LOADK, EnumC0015Op.LOADBOOL, EnumC0015Op.LOADNIL, EnumC0015Op.GETUPVAL, EnumC0015Op.GETGLOBAL, EnumC0015Op.GETTABLE, EnumC0015Op.SETGLOBAL, EnumC0015Op.SETUPVAL, EnumC0015Op.SETTABLE, EnumC0015Op.NEWTABLE50, EnumC0015Op.SELF, EnumC0015Op.ADD, EnumC0015Op.SUB, EnumC0015Op.MUL, EnumC0015Op.DIV, EnumC0015Op.POW, EnumC0015Op.UNM, EnumC0015Op.NOT, EnumC0015Op.CONCAT, EnumC0015Op.JMP, EnumC0015Op.f22EQ, EnumC0015Op.f24LT, EnumC0015Op.f23LE, EnumC0015Op.TEST50, EnumC0015Op.CALL, EnumC0015Op.TAILCALL, EnumC0015Op.RETURN, EnumC0015Op.FORLOOP, EnumC0015Op.TFORLOOP, EnumC0015Op.TFORPREP, EnumC0015Op.SETLIST50, EnumC0015Op.SETLISTO, EnumC0015Op.CLOSE, EnumC0015Op.CLOSURE};
            allow_51_math_lookup();
            allow_53_math_lookup();
        } else if (i == 2) {
            this.map = new EnumC0015Op[]{EnumC0015Op.MOVE, EnumC0015Op.LOADK, EnumC0015Op.LOADBOOL, EnumC0015Op.LOADNIL, EnumC0015Op.GETUPVAL, EnumC0015Op.GETGLOBAL, EnumC0015Op.GETTABLE, EnumC0015Op.SETGLOBAL, EnumC0015Op.SETUPVAL, EnumC0015Op.SETTABLE, EnumC0015Op.NEWTABLE, EnumC0015Op.SELF, EnumC0015Op.ADD, EnumC0015Op.SUB, EnumC0015Op.MUL, EnumC0015Op.DIV, EnumC0015Op.MOD, EnumC0015Op.POW, EnumC0015Op.UNM, EnumC0015Op.NOT, EnumC0015Op.LEN, EnumC0015Op.CONCAT, EnumC0015Op.JMP, EnumC0015Op.f22EQ, EnumC0015Op.f24LT, EnumC0015Op.f23LE, EnumC0015Op.TEST, EnumC0015Op.TESTSET, EnumC0015Op.CALL, EnumC0015Op.TAILCALL, EnumC0015Op.RETURN, EnumC0015Op.FORLOOP, EnumC0015Op.FORPREP, EnumC0015Op.TFORLOOP, EnumC0015Op.SETLIST, EnumC0015Op.CLOSE, EnumC0015Op.CLOSURE, EnumC0015Op.VARARG};
            allow_53_math_lookup();
        } else if (i == 3) {
            this.map = new EnumC0015Op[]{EnumC0015Op.MOVE, EnumC0015Op.LOADK, EnumC0015Op.LOADKX, EnumC0015Op.LOADBOOL, EnumC0015Op.LOADNIL52, EnumC0015Op.GETUPVAL, EnumC0015Op.GETTABUP, EnumC0015Op.GETTABLE, EnumC0015Op.SETTABUP, EnumC0015Op.SETUPVAL, EnumC0015Op.SETTABLE, EnumC0015Op.NEWTABLE, EnumC0015Op.SELF, EnumC0015Op.ADD, EnumC0015Op.SUB, EnumC0015Op.MUL, EnumC0015Op.DIV, EnumC0015Op.MOD, EnumC0015Op.POW, EnumC0015Op.UNM, EnumC0015Op.NOT, EnumC0015Op.LEN, EnumC0015Op.CONCAT, EnumC0015Op.JMP52, EnumC0015Op.f22EQ, EnumC0015Op.f24LT, EnumC0015Op.f23LE, EnumC0015Op.TEST, EnumC0015Op.TESTSET, EnumC0015Op.CALL, EnumC0015Op.TAILCALL, EnumC0015Op.RETURN, EnumC0015Op.FORLOOP, EnumC0015Op.FORPREP, EnumC0015Op.TFORCALL, EnumC0015Op.TFORLOOP52, EnumC0015Op.SETLIST52, EnumC0015Op.CLOSURE, EnumC0015Op.VARARG, EnumC0015Op.EXTRAARG};
            allow_53_math_lookup();
        } else if (i == 4) {
            this.map = new EnumC0015Op[]{EnumC0015Op.MOVE, EnumC0015Op.LOADK, EnumC0015Op.LOADKX, EnumC0015Op.LOADBOOL, EnumC0015Op.LOADNIL52, EnumC0015Op.GETUPVAL, EnumC0015Op.GETTABUP, EnumC0015Op.GETTABLE, EnumC0015Op.SETTABUP, EnumC0015Op.SETUPVAL, EnumC0015Op.SETTABLE, EnumC0015Op.NEWTABLE, EnumC0015Op.SELF, EnumC0015Op.ADD, EnumC0015Op.SUB, EnumC0015Op.MUL, EnumC0015Op.MOD, EnumC0015Op.POW, EnumC0015Op.DIV, EnumC0015Op.IDIV, EnumC0015Op.BAND, EnumC0015Op.BOR, EnumC0015Op.BXOR, EnumC0015Op.SHL, EnumC0015Op.SHR, EnumC0015Op.UNM, EnumC0015Op.BNOT, EnumC0015Op.NOT, EnumC0015Op.LEN, EnumC0015Op.CONCAT, EnumC0015Op.JMP52, EnumC0015Op.f22EQ, EnumC0015Op.f24LT, EnumC0015Op.f23LE, EnumC0015Op.TEST, EnumC0015Op.TESTSET, EnumC0015Op.CALL, EnumC0015Op.TAILCALL, EnumC0015Op.RETURN, EnumC0015Op.FORLOOP, EnumC0015Op.FORPREP, EnumC0015Op.TFORCALL, EnumC0015Op.TFORLOOP52, EnumC0015Op.SETLIST52, EnumC0015Op.CLOSURE, EnumC0015Op.VARARG, EnumC0015Op.EXTRAARG};
        } else if (i == 5) {
            this.map = new EnumC0015Op[]{EnumC0015Op.MOVE, EnumC0015Op.LOADI, EnumC0015Op.LOADF, EnumC0015Op.LOADK, EnumC0015Op.LOADKX, EnumC0015Op.LOADFALSE, EnumC0015Op.LFALSESKIP, EnumC0015Op.LOADTRUE, EnumC0015Op.LOADNIL52, EnumC0015Op.GETUPVAL, EnumC0015Op.SETUPVAL, EnumC0015Op.GETTABUP54, EnumC0015Op.GETTABLE54, EnumC0015Op.GETI, EnumC0015Op.GETFIELD, EnumC0015Op.SETTABUP54, EnumC0015Op.SETTABLE54, EnumC0015Op.SETI, EnumC0015Op.SETFIELD, EnumC0015Op.NEWTABLE54, EnumC0015Op.SELF54, EnumC0015Op.ADDI, EnumC0015Op.ADDK, EnumC0015Op.SUBK, EnumC0015Op.MULK, EnumC0015Op.MODK, EnumC0015Op.POWK, EnumC0015Op.DIVK, EnumC0015Op.IDIVK, EnumC0015Op.BANDK, EnumC0015Op.BORK, EnumC0015Op.BXORK, EnumC0015Op.SHRI, EnumC0015Op.SHLI, EnumC0015Op.ADD54, EnumC0015Op.SUB54, EnumC0015Op.MUL54, EnumC0015Op.MOD54, EnumC0015Op.POW54, EnumC0015Op.DIV54, EnumC0015Op.IDIV54, EnumC0015Op.BAND54, EnumC0015Op.BOR54, EnumC0015Op.BXOR54, EnumC0015Op.SHL54, EnumC0015Op.SHR54, EnumC0015Op.MMBIN, EnumC0015Op.MMBINI, EnumC0015Op.MMBINK, EnumC0015Op.UNM, EnumC0015Op.BNOT, EnumC0015Op.NOT, EnumC0015Op.LEN, EnumC0015Op.CONCAT54, EnumC0015Op.CLOSE, EnumC0015Op.TBC, EnumC0015Op.JMP54, EnumC0015Op.EQ54, EnumC0015Op.LT54, EnumC0015Op.LE54, EnumC0015Op.EQK, EnumC0015Op.EQI, EnumC0015Op.LTI, EnumC0015Op.LEI, EnumC0015Op.GTI, EnumC0015Op.GEI, EnumC0015Op.TEST54, EnumC0015Op.TESTSET54, EnumC0015Op.CALL, EnumC0015Op.TAILCALL54, EnumC0015Op.RETURN54, EnumC0015Op.RETURN0, EnumC0015Op.RETURN1, EnumC0015Op.FORLOOP54, EnumC0015Op.FORPREP54, EnumC0015Op.TFORPREP54, EnumC0015Op.TFORCALL54, EnumC0015Op.TFORLOOP54, EnumC0015Op.SETLIST54, EnumC0015Op.CLOSURE, EnumC0015Op.VARARG54, EnumC0015Op.VARARGPREP, EnumC0015Op.EXTRAARG};
        } else {
            throw new IllegalStateException();
        }
        setup_lookup(true);
    }
}
