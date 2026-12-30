package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class BIntegerType50 extends BIntegerType {
    public final boolean allownegative;
    public final int intSize;
    public final boolean signed;

    public BIntegerType50(boolean z, int i, boolean z2) {
        this.signed = z;
        this.intSize = i;
        this.allownegative = z2;
    }

    @Override // unluac.parse.BIntegerType
    public int getSize() {
        return this.intSize;
    }

    public BInteger raw_parse(ByteBuffer byteBuffer, BHeader bHeader) {
        int i;
        BInteger bInteger;
        int i2;
        int i3 = 0;
        if (!this.signed || ((i2 = this.intSize) != 0 && i2 != 1 && i2 != 2 && i2 != 4)) {
            byte[] bArr = new byte[this.intSize];
            if (byteBuffer.order() == ByteOrder.LITTLE_ENDIAN) {
                i3 = this.intSize - 1;
                i = -1;
            } else {
                i = 1;
            }
            while (i3 >= 0 && i3 < this.intSize) {
                bArr[i3] = byteBuffer.get();
                i3 += i;
            }
            bInteger = this.signed ? new BInteger(new BigInteger(bArr)) : new BInteger(new BigInteger(1, bArr));
        } else if (i2 == 0) {
            bInteger = new BInteger(0);
        } else if (i2 == 1) {
            bInteger = new BInteger(byteBuffer.get());
        } else if (i2 == 2) {
            bInteger = new BInteger(byteBuffer.getShort());
        } else {
            if (i2 != 4) {
                throw new IllegalStateException();
            }
            bInteger = new BInteger(byteBuffer.getInt());
        }
        if (this.allownegative || bInteger.signum() >= 0) {
            return bInteger;
        }
        throw new IllegalStateException("Illegal number");
    }

    public void raw_write(OutputStream outputStream, BHeader bHeader, BInteger bInteger) throws IOException {
        byte[] bArrLittleEndianBytes = bInteger.littleEndianBytes(this.intSize);
        if (bHeader.lheader.endianness != LHeader.LEndianness.LITTLE) {
            for (int length = bArrLittleEndianBytes.length - 1; length >= 0; length--) {
                outputStream.write(bArrLittleEndianBytes[length]);
            }
            return;
        }
        for (byte b : bArrLittleEndianBytes) {
            outputStream.write(b);
        }
    }

    @Override // unluac.parse.BObjectType
    public BInteger parse(ByteBuffer byteBuffer, BHeader bHeader) {
        BInteger bIntegerRaw_parse = raw_parse(byteBuffer, bHeader);
        Objects.requireNonNull(bHeader);
        return bIntegerRaw_parse;
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, BInteger bInteger) throws IOException {
        raw_write(outputStream, bHeader, bInteger);
    }
}
