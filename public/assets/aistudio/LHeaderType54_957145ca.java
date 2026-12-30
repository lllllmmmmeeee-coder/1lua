package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import unluac.assemble.Directive;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class LHeaderType54 extends LHeaderType {
    @Override // unluac.parse.LHeaderType
    public List<Directive> get_directives() {
        return Arrays.asList(Directive.FORMAT, Directive.INSTRUCTION_SIZE, Directive.INTEGER_FORMAT, Directive.FLOAT_FORMAT, Directive.ENDIANNESS);
    }

    @Override // unluac.parse.LHeaderType
    public void parse_main(ByteBuffer byteBuffer, BHeader bHeader, LHeaderType.LHeaderParseState lHeaderParseState) {
        parse_format(byteBuffer, bHeader, lHeaderParseState);
        parse_tail(byteBuffer, bHeader, lHeaderParseState);
        parse_instruction_size(byteBuffer, bHeader, lHeaderParseState);
        parse_integer_size(byteBuffer, bHeader, lHeaderParseState);
        parse_float_size(byteBuffer, bHeader, lHeaderParseState);
        parse_number_format_53(byteBuffer, bHeader, lHeaderParseState);
        lHeaderParseState.integer = new BIntegerType54();
        lHeaderParseState.sizeT = new BIntegerType54();
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LHeader lHeader) throws IOException {
        write_format(outputStream, bHeader, lHeader);
        write_tail(outputStream, bHeader, lHeader);
        write_instruction_size(outputStream, bHeader, lHeader);
        outputStream.write(bHeader.linteger.size);
        outputStream.write(bHeader.lfloat.size);
        LNumberType lNumberType = bHeader.linteger;
        lNumberType.write(outputStream, bHeader, lNumberType.create(22136.0d));
        LNumberType lNumberType2 = bHeader.lfloat;
        lNumberType2.write(outputStream, bHeader, lNumberType2.create(370.5d));
    }
}
