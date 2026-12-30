package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import unluac.decompile.Type;
import unluac.decompile.TypeMap;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LConstantType extends BObjectType<LObject> {

    /* JADX INFO: renamed from: unluac.parse.LConstantType$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00311 {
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
        }
    }

    @Override // unluac.parse.BObjectType
    public LObject parse(ByteBuffer byteBuffer, BHeader bHeader) {
        int i = byteBuffer.get() & 255;
        Type type = bHeader.typemap.get(i);
        if (type == null) {
            throw new RuntimeException("unmapped type code " + i);
        }
        switch (C00311.$SwitchMap$unluac$decompile$Type[type.ordinal()]) {
            case 1:
                return LNil.NIL;
            case 2:
                return bHeader.bool.parse(byteBuffer, bHeader);
            case Expression.PRECEDENCE_COMPARE /* 3 */:
                return LBoolean.LFALSE;
            case 4:
                return LBoolean.LTRUE;
            case Expression.PRECEDENCE_BXOR /* 5 */:
                return bHeader.number.parse(byteBuffer, bHeader);
            case Expression.PRECEDENCE_BAND /* 6 */:
                return bHeader.lfloat.parse(byteBuffer, bHeader);
            case Expression.PRECEDENCE_SHIFT /* 7 */:
                return bHeader.linteger.parse(byteBuffer, bHeader);
            case 8:
            case Expression.PRECEDENCE_ADD /* 9 */:
                return bHeader.string.parse(byteBuffer, bHeader);
            case Expression.PRECEDENCE_MUL /* 10 */:
                LString lString = bHeader.string.parse(byteBuffer, bHeader);
                lString.islong = true;
                return lString;
            default:
                throw new IllegalStateException();
        }
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LObject lObject) throws IOException {
        int i;
        int i2;
        if (lObject instanceof LNil) {
            int i3 = bHeader.typemap.NIL;
            if (i3 == -1) {
                throw new IllegalStateException();
            }
            outputStream.write(i3);
            return;
        }
        if (lObject instanceof LBoolean) {
            LBoolean lBoolean = (LBoolean) lObject;
            boolean zValue = lBoolean.value();
            if (zValue && (i2 = bHeader.typemap.TRUE) != -1) {
                outputStream.write(i2);
                return;
            }
            if (!zValue && (i = bHeader.typemap.FALSE) != -1) {
                outputStream.write(i);
                return;
            }
            int i4 = bHeader.typemap.BOOLEAN;
            if (i4 == -1) {
                throw new IllegalStateException();
            }
            outputStream.write(i4);
            bHeader.bool.write(outputStream, bHeader, lBoolean);
            return;
        }
        if (lObject instanceof LNumber) {
            LNumber lNumber = (LNumber) lObject;
            if (bHeader.typemap.FLOAT != -1 && !lNumber.integralType()) {
                outputStream.write(bHeader.typemap.FLOAT);
                bHeader.lfloat.write(outputStream, bHeader, lNumber);
                return;
            } else {
                if (bHeader.typemap.INTEGER != -1 && lNumber.integralType()) {
                    outputStream.write(bHeader.typemap.INTEGER);
                    bHeader.linteger.write(outputStream, bHeader, lNumber);
                    return;
                }
                int i5 = bHeader.typemap.NUMBER;
                if (i5 == -1) {
                    throw new IllegalStateException();
                }
                outputStream.write(i5);
                bHeader.number.write(outputStream, bHeader, lNumber);
                return;
            }
        }
        if (!(lObject instanceof LString)) {
            throw new IllegalStateException();
        }
        LString lString = (LString) lObject;
        TypeMap typeMap = bHeader.typemap;
        int i6 = typeMap.SHORT_STRING;
        if (i6 == -1 || lString.islong) {
            int i7 = typeMap.LONG_STRING;
            if (i7 == -1 || !lString.islong) {
                int i8 = typeMap.STRING;
                if (i8 != -1) {
                    outputStream.write(i8);
                }
            } else {
                outputStream.write(i7);
            }
        } else {
            outputStream.write(i6);
        }
        bHeader.string.write(outputStream, bHeader, lString);
    }
}
