package unluac.parse;

import java.math.BigInteger;
import java.util.ArrayList;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class BInteger extends BObject {
    private static BigInteger MAX_INT;
    private static BigInteger MIN_INT;
    private final BigInteger big;

    /* JADX INFO: renamed from: n */
    private final int f70n;

    public BInteger(BInteger bInteger) {
        this.big = bInteger.big;
        this.f70n = bInteger.f70n;
    }

    public int asInt() {
        BigInteger bigInteger = this.big;
        if (bigInteger == null) {
            return this.f70n;
        }
        if (bigInteger.compareTo(MAX_INT) > 0 || this.big.compareTo(MIN_INT) < 0) {
            throw new IllegalStateException("The size of an integer is outside the range that unluac can handle.");
        }
        return this.big.intValue();
    }

    public byte[] compressedBytes() {
        BigInteger bigIntegerShiftRight = this.big;
        if (bigIntegerShiftRight == null) {
            bigIntegerShiftRight = BigInteger.valueOf(this.f70n);
        }
        if (bigIntegerShiftRight.compareTo(BigInteger.ZERO) == 0) {
            return new byte[]{0};
        }
        ArrayList arrayList = new ArrayList((bigIntegerShiftRight.bitCount() + 6) / 7);
        BigInteger bigIntegerValueOf = BigInteger.valueOf(127L);
        while (bigIntegerShiftRight.compareTo(BigInteger.ZERO) > 0) {
            arrayList.add(Byte.valueOf((byte) bigIntegerShiftRight.and(bigIntegerValueOf).intValue()));
            bigIntegerShiftRight = bigIntegerShiftRight.shiftRight(7);
        }
        byte[] bArr = new byte[arrayList.size()];
        for (int i = 0; i < arrayList.size(); i++) {
            bArr[i] = ((Byte) arrayList.get(i)).byteValue();
        }
        return bArr;
    }

    public void iterate(Runnable runnable) {
        BigInteger bigIntegerSubtract = this.big;
        if (bigIntegerSubtract != null) {
            if (bigIntegerSubtract.signum() < 0) {
                throw new IllegalStateException("Illegal negative list length");
            }
            while (bigIntegerSubtract.signum() > 0) {
                runnable.run();
                bigIntegerSubtract = bigIntegerSubtract.subtract(BigInteger.ONE);
            }
            return;
        }
        int i = this.f70n;
        if (i < 0) {
            i = 0;
        }
        while (true) {
            int i2 = i - 1;
            if (i == 0) {
                return;
            }
            runnable.run();
            i = i2;
        }
    }

    public byte[] littleEndianBytes(int i) {
        ArrayList arrayList = new ArrayList();
        BigInteger bigIntegerDivide = this.big;
        boolean z = true;
        if (bigIntegerDivide == null) {
            if (i >= 1) {
                arrayList.add(Byte.valueOf((byte) (this.f70n & 255)));
            }
            if (i >= 2) {
                arrayList.add(Byte.valueOf((byte) ((this.f70n >>> 8) & 255)));
            }
            if (i >= 3) {
                arrayList.add(Byte.valueOf((byte) ((this.f70n >>> 16) & 255)));
            }
            if (i >= 4) {
                arrayList.add(Byte.valueOf((byte) ((this.f70n >>> 24) & 255)));
            }
        } else {
            if (bigIntegerDivide.signum() < 0) {
                bigIntegerDivide = bigIntegerDivide.negate().subtract(BigInteger.ONE);
            } else {
                z = false;
            }
            BigInteger bigIntegerValueOf = BigInteger.valueOf(256L);
            BigInteger bigIntegerValueOf2 = BigInteger.valueOf(255L);
            while (bigIntegerDivide.compareTo(bigIntegerValueOf) < 0 && i > 0) {
                int iIntValue = bigIntegerDivide.and(bigIntegerValueOf2).intValue();
                if (z) {
                    iIntValue = ~iIntValue;
                }
                arrayList.add(Byte.valueOf((byte) iIntValue));
                bigIntegerDivide = bigIntegerDivide.divide(bigIntegerValueOf);
                i--;
            }
        }
        while (i > arrayList.size()) {
            arrayList.add((byte) 0);
        }
        byte[] bArr = new byte[arrayList.size()];
        for (int i2 = 0; i2 < arrayList.size(); i2++) {
            bArr[i2] = ((Byte) arrayList.get(i2)).byteValue();
        }
        return bArr;
    }

    public int signum() {
        BigInteger bigInteger = this.big;
        if (bigInteger != null) {
            return bigInteger.signum();
        }
        int i = this.f70n;
        if (i > 0) {
            return 1;
        }
        if (i < 0) {
            return -1;
        }
        if (i == 0) {
            return 0;
        }
        throw new IllegalStateException();
    }

    public BInteger(int i) {
        this.big = null;
        this.f70n = i;
    }

    public BInteger(BigInteger bigInteger) {
        this.big = bigInteger;
        this.f70n = 0;
        if (MAX_INT == null) {
            MAX_INT = BigInteger.valueOf(2147483647L);
            MIN_INT = BigInteger.valueOf(-2147483648L);
        }
    }
}
