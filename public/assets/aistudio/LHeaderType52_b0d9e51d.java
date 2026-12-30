package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.Arrays;
import java.util.List;
import unluac.assemble.Directive;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class LHeaderType52 extends LHeaderType {
    @Override // unluac.parse.LHeaderType
    public List<Directive> get_directives() {
        return Arrays.asList(Directive.FORMAT, Directive.ENDIANNESS, Directive.INT_SIZE, Directive.SIZE_T_SIZE, Directive.INSTRUCTION_SIZE, Directive.NUMBER_FORMAT);
    }

    @Override // unluac.parse.LHeaderType
    public void parse_main(ByteBuffer byteBuffer, BHeader bHeader, LHeaderType.LHeaderParseState lHeaderParseState) {
        parse_format(byteBuffer, bHeader, lHeaderParseState);
        parse_endianness(byteBuffer, bHeader, lHeaderParseState);
        parse_int_size(byteBuffer, bHeader, lHeaderParseState);
        parse_size_t_size(byteBuffer, bHeader, lHeaderParseState);
        parse_instruction_size(byteBuffer, bHeader, lHeaderParseState);
        parse_number_size(byteBuffer, bHeader, lHeaderParseState);
        parse_number_integrality(byteBuffer, bHeader, lHeaderParseState);
        parse_tail(byteBuffer, bHeader, lHeaderParseState);
        lHeaderParseState.number = new LNumberType(lHeaderParseState.lNumberSize, lHeaderParseState.lNumberIntegrality, LNumberType.NumberMode.MODE_NUMBER);
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LHeader lHeader) throws IOException {
        write_format(outputStream, bHeader, lHeader);
        write_endianness(outputStream, bHeader, lHeader);
        write_int_size(outputStream, bHeader, lHeader);
        write_size_t_size(outputStream, bHeader, lHeader);
        write_instruction_size(outputStream, bHeader, lHeader);
        write_number_size(outputStream, bHeader, lHeader);
        write_number_integrality(outputStream, bHeader, lHeader);
        write_tail(outputStream, bHeader, lHeader);
    }
}
