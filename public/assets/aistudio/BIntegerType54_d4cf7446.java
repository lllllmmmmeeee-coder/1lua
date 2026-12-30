package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.ByteBuffer;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class BIntegerType54 extends BIntegerType {
    @Override // unluac.parse.BObjectType
    public BInteger parse(ByteBuffer byteBuffer, BHeader bHeader) {
        byte b;
        long j = 0;
        do {
            b = byteBuffer.get();
            j = (j << 7) | ((long) (b & 127));
        } while ((b & 128) == 0);
        return (-2147483648L > j || j > 2147483647L) ? new BInteger(BigInteger.valueOf(j)) : new BInteger((int) j);
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, BInteger bInteger) throws IOException {
        byte[] bArrCompressedBytes = bInteger.compressedBytes();
        for (int length = bArrCompressedBytes.length - 1; length >= 1; length--) {
            outputStream.write(bArrCompressedBytes[length]);
        }
        outputStream.write(bArrCompressedBytes[0] | 128);
    }
}
