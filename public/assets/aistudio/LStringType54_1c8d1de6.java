package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class LStringType54 extends LStringType {
    @Override // unluac.parse.BObjectType
    public LString parse(final ByteBuffer byteBuffer, BHeader bHeader) {
        BInteger bInteger = bHeader.sizeT.parse(byteBuffer, bHeader);
        if (bInteger.asInt() == 0) {
            return LString.NULL;
        }
        final StringBuilder sb = this.f73b.get();
        sb.setLength(0);
        bInteger.iterate(new Runnable() { // from class: unluac.parse.LStringType54.1
            boolean first = true;

            @Override // java.lang.Runnable
            public void run() {
                if (this.first) {
                    this.first = false;
                } else {
                    sb.append((char) (byteBuffer.get() & 255));
                }
            }
        });
        return new LString(sb.toString());
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LString lString) throws IOException {
        if (lString == LString.NULL) {
            BIntegerType bIntegerType = bHeader.sizeT;
            bIntegerType.write(outputStream, bHeader, bIntegerType.create(0));
            return;
        }
        BIntegerType bIntegerType2 = bHeader.sizeT;
        bIntegerType2.write(outputStream, bHeader, bIntegerType2.create(lString.value.length() + 1));
        for (int i = 0; i < lString.value.length(); i++) {
            outputStream.write(lString.value.charAt(i));
        }
    }
}
