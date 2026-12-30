package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.Objects;
import unluac.Version;
import unluac.assemble.Directive;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class LFunctionType extends BObjectType<LFunction> {

    /* JADX INFO: renamed from: unluac.parse.LFunctionType$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00321 {
        static final /* synthetic */ int[] $SwitchMap$unluac$Version$FunctionType;

        static {
            int[] iArr = new int[Version.FunctionType.values().length];
            $SwitchMap$unluac$Version$FunctionType = iArr;
            try {
                iArr[Version.FunctionType.LUA50.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$Version$FunctionType[Version.FunctionType.LUA51.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$Version$FunctionType[Version.FunctionType.LUA52.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$Version$FunctionType[Version.FunctionType.LUA53.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$Version$FunctionType[Version.FunctionType.LUA54.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class LFunctionParseState {
        BList<LAbsLineInfo> abslineinfo;
        int[] code;
        BList<LObject> constants;
        BList<LFunction> functions;
        int lenParameter;
        int lenUpvalues;
        int length;
        int lineBegin;
        int lineEnd;
        BList<BInteger> lines;
        BList<LLocal> locals;
        int maximumStackSize;
        public LString name;
        LUpvalue[] upvalues;
        int vararg;
    }

    public static LFunctionType get(Version.FunctionType functionType) {
        int i = C00321.$SwitchMap$unluac$Version$FunctionType[functionType.ordinal()];
        if (i == 1) {
            return new LFunctionType50();
        }
        if (i == 2) {
            return new LFunctionType51();
        }
        if (i == 3) {
            return new LFunctionType52();
        }
        if (i == 4) {
            return new LFunctionType53();
        }
        if (i == 5) {
            return new LFunctionType54();
        }
        throw new IllegalStateException();
    }

    public void create_upvalues(ByteBuffer byteBuffer, BHeader bHeader, LFunctionParseState lFunctionParseState) {
        lFunctionParseState.upvalues = new LUpvalue[lFunctionParseState.lenUpvalues];
        for (int i = 0; i < lFunctionParseState.lenUpvalues; i++) {
            lFunctionParseState.upvalues[i] = new LUpvalue();
        }
    }

    public abstract List<Directive> get_directives();

    public void parse_code(ByteBuffer byteBuffer, BHeader bHeader, LFunctionParseState lFunctionParseState) {
        Objects.requireNonNull(bHeader);
        int iAsInt = bHeader.integer.parse(byteBuffer, bHeader).asInt();
        lFunctionParseState.length = iAsInt;
        lFunctionParseState.code = new int[iAsInt];
        for (int i = 0; i < lFunctionParseState.length; i++) {
            lFunctionParseState.code[i] = byteBuffer.getInt();
        }
    }

    public void parse_constants(ByteBuffer byteBuffer, BHeader bHeader, LFunctionParseState lFunctionParseState) {
        Objects.requireNonNull(bHeader);
        lFunctionParseState.constants = bHeader.constant.parseList(byteBuffer, bHeader);
        lFunctionParseState.functions = bHeader.function.parseList(byteBuffer, bHeader);
    }

    public void parse_debug(ByteBuffer byteBuffer, BHeader bHeader, LFunctionParseState lFunctionParseState) {
        Objects.requireNonNull(bHeader);
        lFunctionParseState.lines = bHeader.integer.parseList(byteBuffer, bHeader);
        lFunctionParseState.locals = bHeader.local.parseList(byteBuffer, bHeader, bHeader.version.locallengthmode.get());
        parse_upvalue_names(byteBuffer, bHeader, lFunctionParseState);
    }

    public abstract void parse_main(ByteBuffer byteBuffer, BHeader bHeader, LFunctionParseState lFunctionParseState);

    public void parse_upvalue_names(ByteBuffer byteBuffer, BHeader bHeader, LFunctionParseState lFunctionParseState) {
        Objects.requireNonNull(bHeader);
        BList<LString> list = bHeader.string.parseList(byteBuffer, bHeader, bHeader.version.upvaluelengthmode.get(), new BInteger(lFunctionParseState.lenUpvalues));
        for (int i = 0; i < Math.min(lFunctionParseState.upvalues.length, list.length.asInt()); i++) {
            lFunctionParseState.upvalues[i].bname = (LString) list.get(i);
            LUpvalue lUpvalue = lFunctionParseState.upvalues[i];
            lUpvalue.name = lUpvalue.bname.deref();
        }
    }

    public void parse_upvalues(ByteBuffer byteBuffer, BHeader bHeader, LFunctionParseState lFunctionParseState) {
        BList<LUpvalue> list = bHeader.upvalue.parseList(byteBuffer, bHeader);
        int iAsInt = list.length.asInt();
        lFunctionParseState.lenUpvalues = iAsInt;
        lFunctionParseState.upvalues = (LUpvalue[]) list.asArray(new LUpvalue[iAsInt]);
    }

    public void write_code(OutputStream outputStream, BHeader bHeader, LFunction lFunction) throws IOException {
        bHeader.integer.write(outputStream, bHeader, new BInteger(lFunction.code.length));
        int i = 0;
        while (true) {
            int[] iArr = lFunction.code;
            if (i >= iArr.length) {
                return;
            }
            int i2 = iArr[i];
            if (bHeader.lheader.endianness == LHeader.LEndianness.LITTLE) {
                outputStream.write((byte) (i2 & 255));
                outputStream.write((byte) ((i2 >> 8) & 255));
                outputStream.write((byte) ((i2 >> 16) & 255));
                outputStream.write((byte) ((i2 >> 24) & 255));
            } else {
                outputStream.write((byte) ((i2 >> 24) & 255));
                outputStream.write((byte) ((i2 >> 16) & 255));
                outputStream.write((byte) ((i2 >> 8) & 255));
                outputStream.write((byte) (i2 & 255));
            }
            i++;
        }
    }

    public void write_constants(OutputStream outputStream, BHeader bHeader, LFunction lFunction) {
        bHeader.constant.writeList(outputStream, bHeader, lFunction.constants);
        bHeader.function.writeList(outputStream, bHeader, lFunction.functions);
    }

    public void write_debug(OutputStream outputStream, BHeader bHeader, LFunction lFunction) {
        bHeader.integer.write(outputStream, bHeader, new BInteger(lFunction.lines.length));
        int i = 0;
        while (true) {
            int[] iArr = lFunction.lines;
            if (i >= iArr.length) {
                break;
            }
            bHeader.integer.write(outputStream, bHeader, new BInteger(iArr[i]));
            i++;
        }
        bHeader.local.writeList(outputStream, bHeader, lFunction.locals);
        int i2 = 0;
        for (LUpvalue lUpvalue : lFunction.upvalues) {
            LString lString = lUpvalue.bname;
            if (lString == null || lString == LString.NULL) {
                break;
            }
            i2++;
        }
        bHeader.integer.write(outputStream, bHeader, new BInteger(i2));
        for (int i3 = 0; i3 < i2; i3++) {
            bHeader.string.write(outputStream, bHeader, lFunction.upvalues[i3].bname);
        }
    }

    public void write_upvalues(OutputStream outputStream, BHeader bHeader, LFunction lFunction) {
        bHeader.upvalue.writeList(outputStream, bHeader, lFunction.upvalues);
    }

    @Override // unluac.parse.BObjectType
    public LFunction parse(ByteBuffer byteBuffer, BHeader bHeader) {
        Objects.requireNonNull(bHeader);
        LFunctionParseState lFunctionParseState = new LFunctionParseState();
        parse_main(byteBuffer, bHeader, lFunctionParseState);
        int iAsInt = lFunctionParseState.lines.length.asInt();
        int[] iArr = new int[iAsInt];
        for (int i = 0; i < iAsInt; i++) {
            iArr[i] = ((BInteger) lFunctionParseState.lines.get(i)).asInt();
        }
        BList<LAbsLineInfo> bList = lFunctionParseState.abslineinfo;
        LAbsLineInfo[] lAbsLineInfoArr = bList != null ? (LAbsLineInfo[]) bList.asArray(new LAbsLineInfo[bList.length.asInt()]) : null;
        LString lString = lFunctionParseState.name;
        int i2 = lFunctionParseState.lineBegin;
        int i3 = lFunctionParseState.lineEnd;
        int[] iArr2 = lFunctionParseState.code;
        BList<LLocal> bList2 = lFunctionParseState.locals;
        LLocal[] lLocalArr = (LLocal[]) bList2.asArray(new LLocal[Math.max(0, bList2.length.asInt())]);
        BList<LObject> bList3 = lFunctionParseState.constants;
        LObject[] lObjectArr = (LObject[]) bList3.asArray(new LObject[Math.max(0, bList3.length.asInt())]);
        LUpvalue[] lUpvalueArr = lFunctionParseState.upvalues;
        BList<LFunction> bList4 = lFunctionParseState.functions;
        LFunction lFunction = new LFunction(bHeader, lString, i2, i3, iArr2, iArr, lAbsLineInfoArr, lLocalArr, lObjectArr, lUpvalueArr, (LFunction[]) bList4.asArray(new LFunction[Math.max(0, bList4.length.asInt())]), lFunctionParseState.maximumStackSize, lFunctionParseState.lenUpvalues, lFunctionParseState.lenParameter, lFunctionParseState.vararg);
        for (LFunction lFunction2 : lFunction.functions) {
            lFunction2.parent = lFunction;
        }
        if (lFunctionParseState.lines.length.asInt() == 0 && lFunctionParseState.locals.length.asInt() == 0) {
            lFunction.stripped = true;
        }
        return lFunction;
    }
}
