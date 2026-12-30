package unluac.parse;

import java.nio.ByteBuffer;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LSourceLines {
    public static LSourceLines parse(ByteBuffer byteBuffer) {
        int i = byteBuffer.getInt();
        while (true) {
            int i2 = i - 1;
            if (i <= 0) {
                return null;
            }
            byteBuffer.getInt();
            i = i2;
        }
    }
}
