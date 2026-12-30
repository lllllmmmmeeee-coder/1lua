package unluac.parse;

import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.Objects;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LBooleanType extends BObjectType<LBoolean> {
    @Override // unluac.parse.BObjectType
    public LBoolean parse(ByteBuffer byteBuffer, BHeader bHeader) {
        byte b = byteBuffer.get();
        if ((b & (-2)) != 0) {
            throw new IllegalStateException();
        }
        LBoolean lBoolean = b == 0 ? LBoolean.LFALSE : LBoolean.LTRUE;
        Objects.requireNonNull(bHeader);
        return lBoolean;
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LBoolean lBoolean) {
        outputStream.write(lBoolean.value() ? 1 : 0);
    }
}
