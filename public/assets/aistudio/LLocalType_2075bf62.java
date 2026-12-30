package unluac.parse;

import java.io.OutputStream;
import java.nio.ByteBuffer;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LLocalType extends BObjectType<LLocal> {
    @Override // unluac.parse.BObjectType
    public LLocal parse(ByteBuffer byteBuffer, BHeader bHeader) {
        return new LLocal(bHeader.string.parse(byteBuffer, bHeader), bHeader.integer.parse(byteBuffer, bHeader), bHeader.integer.parse(byteBuffer, bHeader));
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LLocal lLocal) {
        bHeader.string.write(outputStream, bHeader, lLocal.name);
        bHeader.integer.write(outputStream, bHeader, new BInteger(lLocal.start));
        bHeader.integer.write(outputStream, bHeader, new BInteger(lLocal.end));
    }
}
