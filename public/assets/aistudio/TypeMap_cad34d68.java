package unluac.decompile;

import java.util.Iterator;
import java.util.Map;
import unluac.Version;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class TypeMap {
    public static final int UNMAPPED = -1;
    private static final int VARIANT = 16;
    public final int BOOLEAN;
    public final int FALSE;
    public final int FLOAT;
    public final int INTEGER;
    public final int LONG_STRING;
    public final int NIL;
    public final int NUMBER;
    public final int SHORT_STRING;
    public final int STRING;
    public final int TRUE;
    private Type[] types;

    /* JADX INFO: renamed from: unluac.decompile.TypeMap$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00181 {
        static final /* synthetic */ int[] $SwitchMap$unluac$Version$TypeMapType;
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$Type;

        static {
            int[] iArr = new int[Type.values().length];
            $SwitchMap$unluac$decompile$Type = iArr;
            try {
                iArr[Type.NIL.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$decompile$Type[Type.BOOLEAN.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$decompile$Type[Type.FALSE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$decompile$Type[Type.TRUE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$decompile$Type[Type.NUMBER.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$unluac$decompile$Type[Type.FLOAT.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$unluac$decompile$Type[Type.INTEGER.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$unluac$decompile$Type[Type.STRING.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$unluac$decompile$Type[Type.SHORT_STRING.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
            try {
                $SwitchMap$unluac$decompile$Type[Type.LONG_STRING.ordinal()] = 10;
            } catch (NoSuchFieldError unused10) {
            }
            int[] iArr2 = new int[Version.TypeMapType.values().length];
            $SwitchMap$unluac$Version$TypeMapType = iArr2;
            try {
                iArr2[Version.TypeMapType.LUA50.ordinal()] = 1;
            } catch (NoSuchFieldError unused11) {
            }
            try {
                $SwitchMap$unluac$Version$TypeMapType[Version.TypeMapType.LUA52.ordinal()] = 2;
            } catch (NoSuchFieldError unused12) {
            }
            try {
                $SwitchMap$unluac$Version$TypeMapType[Version.TypeMapType.LUA53.ordinal()] = 3;
            } catch (NoSuchFieldError unused13) {
            }
            try {
                $SwitchMap$unluac$Version$TypeMapType[Version.TypeMapType.LUA54.ordinal()] = 4;
            } catch (NoSuchFieldError unused14) {
            }
        }
    }

    /* JADX WARN: Code duplicated, block: B:13:0x0027  */
    /* JADX WARN: Code duplicated, block: B:14:0x002a  */
    /* JADX WARN: Code duplicated, block: B:17:0x0038  */
    /* JADX WARN: Code duplicated, block: B:18:0x0043  */
    /* JADX WARN: Code duplicated, block: B:20:0x0055  */
    /* JADX WARN: Code duplicated, block: B:21:0x0060  */
    /* JADX WARN: Code duplicated, block: B:23:0x0066  */
    /* JADX WARN: Code duplicated, block: B:24:0x006b  */
    /* JADX WARN: Code duplicated, block: B:27:0x007d  */
    /* JADX WARN: Code duplicated, block: B:29:0x0088  */
    public TypeMap(Version.TypeMapType typeMapType) {
        boolean z;
        boolean z2;
        boolean z3;
        boolean z4;
        int i;
        Type[] typeArr;
        int i2 = C00181.$SwitchMap$unluac$Version$TypeMapType[typeMapType.ordinal()];
        if (i2 != 2) {
            if (i2 != 3) {
                z = i2 == 4;
                z2 = z;
            } else {
                z = true;
                z4 = true;
                z2 = false;
                z3 = false;
            }
            if (z) {
                i = 21;
            } else {
                i = 5;
            }
            typeArr = new Type[i];
            this.types = typeArr;
            typeArr[0] = Type.NIL;
            this.NIL = 0;
            if (z2) {
                this.BOOLEAN = -1;
                this.FALSE = 1;
                this.TRUE = 17;
                typeArr[1] = Type.FALSE;
                typeArr[17] = Type.TRUE;
            } else {
                this.BOOLEAN = 1;
                this.FALSE = -1;
                this.TRUE = -1;
                typeArr[1] = Type.BOOLEAN;
            }
            if (z4) {
                this.NUMBER = -1;
                if (z3) {
                    this.INTEGER = 3;
                    this.FLOAT = 19;
                } else {
                    this.FLOAT = 3;
                    this.INTEGER = 19;
                }
                typeArr[this.FLOAT] = Type.FLOAT;
                typeArr[this.INTEGER] = Type.INTEGER;
            } else {
                this.NUMBER = 3;
                this.FLOAT = -1;
                this.INTEGER = -1;
                typeArr[3] = Type.NUMBER;
            }
            if (!z) {
                this.STRING = 4;
                this.SHORT_STRING = -1;
                this.LONG_STRING = -1;
                typeArr[4] = Type.STRING;
                return;
            }
            this.STRING = -1;
            this.SHORT_STRING = 4;
            this.LONG_STRING = 20;
            typeArr[4] = Type.SHORT_STRING;
            typeArr[20] = Type.LONG_STRING;
        }
        z = true;
        z2 = false;
        z4 = z2;
        z3 = z4;
        if (z) {
            i = 21;
        } else {
            i = 5;
        }
        typeArr = new Type[i];
        this.types = typeArr;
        typeArr[0] = Type.NIL;
        this.NIL = 0;
        if (z2) {
            this.BOOLEAN = 1;
            this.FALSE = -1;
            this.TRUE = -1;
            typeArr[1] = Type.BOOLEAN;
        } else {
            this.BOOLEAN = -1;
            this.FALSE = 1;
            this.TRUE = 17;
            typeArr[1] = Type.FALSE;
            typeArr[17] = Type.TRUE;
        }
        if (z4) {
            this.NUMBER = 3;
            this.FLOAT = -1;
            this.INTEGER = -1;
            typeArr[3] = Type.NUMBER;
        } else {
            this.NUMBER = -1;
            if (z3) {
                this.FLOAT = 3;
                this.INTEGER = 19;
            } else {
                this.INTEGER = 3;
                this.FLOAT = 19;
            }
            typeArr[this.FLOAT] = Type.FLOAT;
            typeArr[this.INTEGER] = Type.INTEGER;
        }
        if (!z) {
            this.STRING = 4;
            this.SHORT_STRING = -1;
            this.LONG_STRING = -1;
            typeArr[4] = Type.STRING;
            return;
        }
        this.STRING = -1;
        this.SHORT_STRING = 4;
        this.LONG_STRING = 20;
        typeArr[4] = Type.SHORT_STRING;
        typeArr[20] = Type.LONG_STRING;
    }

    public Type get(int i) {
        if (i < 0) {
            return null;
        }
        Type[] typeArr = this.types;
        if (i < typeArr.length) {
            return typeArr[i];
        }
        return null;
    }

    public int size() {
        return this.types.length;
    }

    public TypeMap(Map<Integer, Type> map) {
        Iterator<Integer> it = map.keySet().iterator();
        int iMax = 0;
        while (it.hasNext()) {
            iMax = Math.max(iMax, it.next().intValue());
        }
        this.types = new Type[iMax + 1];
        int i = -1;
        int i2 = -1;
        int i3 = -1;
        int i4 = -1;
        int i5 = -1;
        int i6 = -1;
        int i7 = -1;
        int i8 = -1;
        int i9 = -1;
        int i10 = -1;
        for (Map.Entry<Integer, Type> entry : map.entrySet()) {
            int iIntValue = entry.getKey().intValue();
            Type value = entry.getValue();
            this.types[iIntValue] = value;
            switch (C00181.$SwitchMap$unluac$decompile$Type[value.ordinal()]) {
                case 1:
                    i = iIntValue;
                    break;
                case 2:
                    i2 = iIntValue;
                    break;
                case Expression.PRECEDENCE_COMPARE /* 3 */:
                    i3 = iIntValue;
                    break;
                case 4:
                    i4 = iIntValue;
                    break;
                case Expression.PRECEDENCE_BXOR /* 5 */:
                    i5 = iIntValue;
                    break;
                case Expression.PRECEDENCE_BAND /* 6 */:
                    i6 = iIntValue;
                    break;
                case Expression.PRECEDENCE_SHIFT /* 7 */:
                    i7 = iIntValue;
                    break;
                case 8:
                    i8 = iIntValue;
                    break;
                case Expression.PRECEDENCE_ADD /* 9 */:
                    i9 = iIntValue;
                    break;
                case Expression.PRECEDENCE_MUL /* 10 */:
                    i10 = iIntValue;
                    break;
            }
        }
        this.NIL = i;
        this.BOOLEAN = i2;
        this.FALSE = i3;
        this.TRUE = i4;
        this.NUMBER = i5;
        this.FLOAT = i6;
        this.INTEGER = i7;
        this.STRING = i8;
        this.SHORT_STRING = i9;
        this.LONG_STRING = i10;
    }
}
