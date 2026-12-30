package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class LUpvalueType54 extends LUpvalueType {
    @Override // unluac.parse.BObjectType
    public LUpvalue parse(ByteBuffer byteBuffer, BHeader bHeader) {
        LUpvalue lUpvalue = new LUpvalue();
        lUpvalue.instack = byteBuffer.get() != 0;
        lUpvalue.idx = byteBuffer.get() & 255;
        lUpvalue.kind = byteBuffer.get() & 255;
        return lUpvalue;
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LUpvalue lUpvalue) throws IOException {
        outputStream.write(lUpvalue.instack ? (byte) 1 : (byte) 0);
        outputStream.write(lUpvalue.idx);
        outputStream.write(lUpvalue.kind);
    }
}
