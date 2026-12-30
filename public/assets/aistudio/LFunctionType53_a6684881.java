package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import unluac.Configuration;
import unluac.assemble.Directive;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class LFunctionType53 extends LFunctionType {
    @Override // unluac.parse.LFunctionType
    public List<Directive> get_directives() {
        return Arrays.asList(Directive.SOURCE, Directive.LINEDEFINED, Directive.LASTLINEDEFINED, Directive.NUMPARAMS, Directive.IS_VARARG, Directive.MAXSTACKSIZE);
    }

    @Override // unluac.parse.LFunctionType
    public void parse_debug(ByteBuffer byteBuffer, BHeader bHeader, LFunctionType.LFunctionParseState lFunctionParseState) {
        Configuration configuration = bHeader.config;
        if (configuration != null && configuration.is_standard) {
            lFunctionParseState.lines = bHeader.integer.parseList(byteBuffer, bHeader);
            lFunctionParseState.locals = bHeader.local.parseList(byteBuffer, bHeader);
            parse_upvalue_names(byteBuffer, bHeader, lFunctionParseState);
        } else {
            lFunctionParseState.lines = new BIntegerType50(false, 1, false).parseList(byteBuffer, bHeader);
            lFunctionParseState.abslineinfo = bHeader.abslineinfo.parseList(byteBuffer, bHeader);
            lFunctionParseState.locals = bHeader.local.parseList(byteBuffer, bHeader);
            parse_upvalue_names(byteBuffer, bHeader, lFunctionParseState);
        }
    }

    @Override // unluac.parse.LFunctionType
    public void parse_main(ByteBuffer byteBuffer, BHeader bHeader, LFunctionType.LFunctionParseState lFunctionParseState) {
        lFunctionParseState.name = bHeader.string.parse(byteBuffer, bHeader);
        lFunctionParseState.lineBegin = bHeader.integer.parse(byteBuffer, bHeader).asInt();
        lFunctionParseState.lineEnd = bHeader.integer.parse(byteBuffer, bHeader).asInt();
        lFunctionParseState.lenParameter = byteBuffer.get() & 255;
        lFunctionParseState.vararg = byteBuffer.get() & 255;
        lFunctionParseState.maximumStackSize = byteBuffer.get() & 255;
        parse_code(byteBuffer, bHeader, lFunctionParseState);
        lFunctionParseState.constants = bHeader.constant.parseList(byteBuffer, bHeader);
        parse_upvalues(byteBuffer, bHeader, lFunctionParseState);
        lFunctionParseState.functions = bHeader.function.parseList(byteBuffer, bHeader);
        parse_debug(byteBuffer, bHeader, lFunctionParseState);
    }

    @Override // unluac.parse.LFunctionType
    public void write_debug(OutputStream outputStream, BHeader bHeader, LFunction lFunction) throws IOException {
        bHeader.integer.write(outputStream, bHeader, new BInteger(lFunction.lines.length));
        int i = 0;
        while (true) {
            int[] iArr = lFunction.lines;
            if (i >= iArr.length) {
                break;
            }
            outputStream.write(iArr[i]);
            i++;
        }
        bHeader.abslineinfo.writeList(outputStream, bHeader, lFunction.abslineinfo);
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

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LFunction lFunction) throws IOException {
        bHeader.string.write(outputStream, bHeader, lFunction.name);
        bHeader.integer.write(outputStream, bHeader, new BInteger(lFunction.linedefined));
        bHeader.integer.write(outputStream, bHeader, new BInteger(lFunction.lastlinedefined));
        outputStream.write(lFunction.numParams);
        outputStream.write(lFunction.vararg);
        outputStream.write(lFunction.maximumStackSize);
        write_code(outputStream, bHeader, lFunction);
        bHeader.constant.writeList(outputStream, bHeader, lFunction.constants);
        write_upvalues(outputStream, bHeader, lFunction);
        bHeader.function.writeList(outputStream, bHeader, lFunction.functions);
        write_debug(outputStream, bHeader, lFunction);
    }
}
