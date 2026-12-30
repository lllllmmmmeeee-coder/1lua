package unluac.parse;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
class LLongNumber extends LNumber {
    public final long number;

    public LLongNumber(long j) {
        this.number = j;
    }

    @Override // unluac.parse.LNumber
    public long bits() {
        return this.number;
    }

    @Override // unluac.parse.LObject
    public boolean equals(Object obj) {
        if (obj instanceof LLongNumber) {
            return this.number == ((LLongNumber) obj).number;
        }
        return (obj instanceof LNumber) && value() == ((LNumber) obj).value();
    }

    @Override // unluac.parse.LNumber
    public boolean integralType() {
        return true;
    }

    @Override // unluac.parse.LNumber, unluac.parse.LObject
    public String toPrintString(int i) {
        return Long.toString(this.number);
    }

    @Override // unluac.parse.LNumber
    public double value() {
        return this.number;
    }
}
