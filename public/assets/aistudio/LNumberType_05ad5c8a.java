package unluac.parse;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.util.Objects;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LNumberType extends BObjectType<LNumber> {
    public final boolean integral;
    public final NumberMode mode;
    public final int size;

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum NumberMode {
        MODE_NUMBER,
        MODE_FLOAT,
        MODE_INTEGER
    }

    public LNumberType(int i, boolean z, NumberMode numberMode) {
        this.size = i;
        this.integral = z;
        this.mode = numberMode;
        if (i == 4 || i == 8) {
            return;
        }
        throw new IllegalStateException("The input chunk has an unsupported Lua number size: " + i);
    }

    public double convert(double d) {
        if (this.integral) {
            int i = this.size;
            if (i == 4) {
                return (int) d;
            }
            if (i == 8) {
                return (long) d;
            }
        } else {
            int i2 = this.size;
            if (i2 == 4) {
                return (float) d;
            }
            if (i2 == 8) {
                return d;
            }
        }
        throw new IllegalStateException("The input chunk has an unsupported Lua number format");
    }

    public LNumber create(double d) {
        if (this.integral) {
            int i = this.size;
            if (i == 4) {
                return new LIntNumber((int) d);
            }
            if (i == 8) {
                return new LLongNumber((long) d);
            }
            throw new IllegalStateException();
        }
        int i2 = this.size;
        if (i2 == 4) {
            return new LFloatNumber((float) d, this.mode);
        }
        if (i2 == 8) {
            return new LDoubleNumber(d, this.mode);
        }
        throw new IllegalStateException();
    }

    public LNumber createNaN(long j) {
        if (this.integral) {
            throw new IllegalStateException();
        }
        int i = this.size;
        if (i != 4) {
            if (i == 8) {
                return new LDoubleNumber(Double.longBitsToDouble(j ^ Double.doubleToRawLongBits(Double.NaN)), this.mode);
            }
            throw new IllegalStateException();
        }
        int iFloatToRawIntBits = Float.floatToRawIntBits(Float.NaN);
        if (j < 0) {
            j ^= Long.MIN_VALUE;
            iFloatToRawIntBits ^= Integer.MIN_VALUE;
        }
        return new LFloatNumber(Float.intBitsToFloat((int) ((j >> 29) | ((long) iFloatToRawIntBits))), this.mode);
    }

    @Override // unluac.parse.BObjectType
    public LNumber parse(ByteBuffer byteBuffer, BHeader bHeader) {
        LNumber lFloatNumber = null;
        if (this.integral) {
            int i = this.size;
            if (i == 4) {
                lFloatNumber = new LIntNumber(byteBuffer.getInt());
            } else if (i == 8) {
                lFloatNumber = new LLongNumber(byteBuffer.getLong());
            }
        } else {
            int i2 = this.size;
            if (i2 == 4) {
                lFloatNumber = new LFloatNumber(byteBuffer.getFloat(), this.mode);
            } else if (i2 == 8) {
                lFloatNumber = new LDoubleNumber(byteBuffer.getDouble(), this.mode);
            }
        }
        if (lFloatNumber == null) {
            throw new IllegalStateException("The input chunk has an unsupported Lua number format");
        }
        Objects.requireNonNull(bHeader);
        return lFloatNumber;
    }

    @Override // unluac.parse.BObjectType
    public void write(OutputStream outputStream, BHeader bHeader, LNumber lNumber) throws IOException {
        long jBits = lNumber.bits();
        if (bHeader.lheader.endianness != LHeader.LEndianness.LITTLE) {
            for (int i = this.size - 1; i >= 0; i--) {
                outputStream.write((byte) ((jBits >> (i * 8)) & 255));
            }
            return;
        }
        for (int i2 = 0; i2 < this.size; i2++) {
            outputStream.write((byte) (jBits & 255));
            jBits >>>= 8;
        }
    }

    public LNumber create(BigInteger bigInteger) {
        if (this.integral) {
            int i = this.size;
            if (i == 4) {
                return new LIntNumber(bigInteger.intValueExact());
            }
            if (i == 8) {
                return new LLongNumber(bigInteger.longValueExact());
            }
            throw new IllegalStateException();
        }
        int i2 = this.size;
        if (i2 == 4) {
            return new LFloatNumber(bigInteger.floatValue(), this.mode);
        }
        if (i2 == 8) {
            return new LDoubleNumber(bigInteger.doubleValue(), this.mode);
        }
        throw new IllegalStateException();
    }
}
