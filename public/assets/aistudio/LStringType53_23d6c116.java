package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.Objects;
import unluac.Configuration;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class LStringType53 extends LStringType {
    private static final int[] DECRYPT_KEY = {17, 33, 54, 71, 70, 87, 167, 141, 157, 132, 144, 216, 171, 0, 140, 53, 38, 26, 247, 228, 88, 5, 184, 179, 21, 7, 208, 44, 30, 143, 246, 200};

    @Override // unluac.parse.BObjectType
    public LString parse(final ByteBuffer byteBuffer, final BHeader bHeader) {
        int i = byteBuffer.get() & 255;
        if (i == 0) {
            return LString.NULL;
        }
        BInteger bInteger = i == 255 ? bHeader.sizeT.parse(byteBuffer, bHeader) : new BInteger(i);
        final StringBuilder sb = this.f73b.get();
        sb.setLength(0);
        bInteger.iterate(new Runnable() { // from class: unluac.parse.LStringType53.1
            boolean first = true;
            int index = 0;

            @Override // java.lang.Runnable
            public void run() {
                if (this.first) {
                    this.first = false;
                    return;
                }
                int i2 = byteBuffer.get() & 255;
                Configuration configuration = bHeader.config;
                if (configuration == null || !configuration.is_standard) {
                    i2 ^= LStringType53.DECRYPT_KEY[this.index % 32];
                }
                sb.append((char) i2);
                this.index++;
            }
        });
        String string = sb.toString();
        Objects.requireNonNull(bHeader);
        return new LString(string);
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LString lString) throws IOException {
        if (lString == LString.NULL) {
            outputStream.write(0);
            return;
        }
        int length = lString.value.length() + 1;
        if (length < 255) {
            outputStream.write((byte) length);
        } else {
            outputStream.write(255);
            BIntegerType bIntegerType = bHeader.sizeT;
            bIntegerType.write(outputStream, bHeader, bIntegerType.create(length));
        }
        for (int i = 0; i < lString.value.length(); i++) {
            outputStream.write(lString.value.charAt(i) ^ DECRYPT_KEY[i % 32]);
        }
    }
}
