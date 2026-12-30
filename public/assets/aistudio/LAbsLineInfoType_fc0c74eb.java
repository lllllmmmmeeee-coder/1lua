package unluac.parse;

import java.io.OutputStream;
import java.nio.ByteBuffer;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LAbsLineInfoType extends BObjectType<LAbsLineInfo> {
    @Override // unluac.parse.BObjectType
    public LAbsLineInfo parse(ByteBuffer byteBuffer, BHeader bHeader) {
        return new LAbsLineInfo(bHeader.integer.parse(byteBuffer, bHeader).asInt(), bHeader.integer.parse(byteBuffer, bHeader).asInt());
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LAbsLineInfo lAbsLineInfo) {
        bHeader.integer.write(outputStream, bHeader, new BInteger(lAbsLineInfo.f72pc));
        bHeader.integer.write(outputStream, bHeader, new BInteger(lAbsLineInfo.line));
    }
}
