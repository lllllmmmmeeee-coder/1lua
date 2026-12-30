package unluac.decompile;

import unluac.Version;
import unluac.parse.LBoolean;
import unluac.parse.LNil;
import unluac.parse.LNumber;
import unluac.parse.LObject;
import unluac.parse.LString;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Constant {
    private final boolean bool;
    private final LNumber number;
    private final String string;
    private final Type type;

    /* JADX INFO: renamed from: unluac.decompile.Constant$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00101 {
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$Constant$Type;

        static {
            int[] iArr = new int[Type.values().length];
            $SwitchMap$unluac$decompile$Constant$Type = iArr;
            try {
                iArr[Type.NIL.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$decompile$Constant$Type[Type.BOOLEAN.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$decompile$Constant$Type[Type.NUMBER.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$decompile$Constant$Type[Type.STRING.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum Type {
        NIL,
        BOOLEAN,
        NUMBER,
        STRING
    }

    public Constant(int i) {
        this.type = Type.NUMBER;
        this.bool = false;
        this.number = LNumber.makeInteger(i);
        this.string = null;
    }

    public int asInteger() {
        if (isInteger()) {
            return (int) this.number.value();
        }
        throw new IllegalStateException();
    }

    public String asName() {
        if (this.type == Type.STRING) {
            return this.string;
        }
        throw new IllegalStateException();
    }

    public boolean isBoolean() {
        return this.type == Type.BOOLEAN;
    }

    public boolean isIdentifier(Version version) {
        if (!isIdentifierPermissive(version)) {
            return false;
        }
        char cCharAt = this.string.charAt(0);
        if (cCharAt != '_' && !Character.isLetter(cCharAt)) {
            return false;
        }
        for (int i = 1; i < this.string.length(); i++) {
            char cCharAt2 = this.string.charAt(i);
            if (!Character.isLetter(cCharAt2) && !Character.isDigit(cCharAt2) && cCharAt2 != '_') {
                return false;
            }
        }
        return true;
    }

    public boolean isIdentifierPermissive(Version version) {
        if (!isString() || version.isReserved(this.string) || this.string.length() == 0) {
            return false;
        }
        char cCharAt = this.string.charAt(0);
        return !Character.isDigit(cCharAt) || cCharAt == ' ' || Character.isLetter(cCharAt);
    }

    public boolean isInteger() {
        return this.number.value() == ((double) Math.round(this.number.value()));
    }

    public boolean isNegative() {
        return String.valueOf(this.number.value()).startsWith("-");
    }

    public boolean isNil() {
        return this.type == Type.NIL;
    }

    public boolean isNumber() {
        return this.type == Type.NUMBER;
    }

    public boolean isString() {
        return this.type == Type.STRING;
    }

    public void print(Decompiler decompiler, Output output, boolean z) {
        int i = C00101.$SwitchMap$unluac$decompile$Constant$Type[this.type.ordinal()];
        if (i == 1) {
            output.print("nil");
            return;
        }
        if (i == 2) {
            output.print(this.bool ? "true" : "false");
            return;
        }
        if (i == 3) {
            output.print(this.number.toPrintString(0));
            return;
        }
        if (i != 4) {
            throw new IllegalStateException();
        }
        boolean z2 = decompiler.getConfiguration().rawstring;
        int i2 = 0;
        int i3 = 0;
        for (int i4 = 0; i4 < this.string.length(); i4++) {
            char cCharAt = this.string.charAt(i4);
            if (cCharAt == '\n') {
                i2++;
            } else if ((cCharAt <= 31 && cCharAt != '\t') || cCharAt >= 127) {
                i3++;
            }
        }
        boolean z3 = (i2 > 1 || (i2 == 1 && this.string.indexOf(10) != this.string.length() - 1)) && i3 == 0 && !this.string.contains("[[");
        String str = "]]";
        if (decompiler.function.header.version.usenestinglongstrings.get().booleanValue()) {
            z3 = (!z3 || this.string.contains("]]") || this.string.endsWith("]")) ? false : true;
        }
        if (z3) {
            int i5 = 0;
            String str2 = "]";
            while (true) {
                if (!this.string.endsWith(str2) && this.string.indexOf(str) < 0) {
                    break;
                }
                i5++;
                int i6 = i5;
                str2 = "]";
                while (true) {
                    int i7 = i6 - 1;
                    if (i6 > 0) {
                        str2 = str2 + "=";
                        i6 = i7;
                    }
                }
                str = str2 + "]";
            }
            if (z) {
                output.print("(");
            }
            output.print("[");
            while (true) {
                int i8 = i5 - 1;
                if (i5 <= 0) {
                    break;
                }
                output.print("=");
                i5 = i8;
            }
            output.print("[");
            int indentationLevel = output.getIndentationLevel();
            output.setIndentationLevel(0);
            output.println();
            output.print(this.string);
            output.print(str);
            if (z) {
                output.print(")");
            }
            output.setIndentationLevel(indentationLevel);
            return;
        }
        output.print("\"");
        for (int i9 = 0; i9 < this.string.length(); i9++) {
            char cCharAt2 = this.string.charAt(i9);
            if (cCharAt2 <= 31 || cCharAt2 >= 127) {
                if (cCharAt2 == 7) {
                    output.print("\\a");
                } else if (cCharAt2 == '\b') {
                    output.print("\\b");
                } else if (cCharAt2 == '\f') {
                    output.print("\\f");
                } else if (cCharAt2 == '\n') {
                    output.print("\\n");
                } else if (cCharAt2 == '\r') {
                    output.print("\\r");
                } else if (cCharAt2 == '\t') {
                    output.print("\\t");
                } else if (cCharAt2 == 11) {
                    output.print("\\v");
                } else if (!z2 || cCharAt2 <= 127) {
                    String string = Integer.toString(cCharAt2);
                    int length = string.length();
                    output.print("\\");
                    while (true) {
                        int i10 = length + 1;
                        if (length >= 3) {
                            break;
                        }
                        output.print("0");
                        length = i10;
                    }
                    output.print(string);
                } else {
                    output.print((byte) cCharAt2);
                }
            } else if (cCharAt2 == '\"') {
                output.print("\\\"");
            } else if (cCharAt2 == '\\') {
                output.print("\\\\");
            } else {
                output.print(Character.toString(cCharAt2));
            }
        }
        output.print("\"");
    }

    public Constant(double d) {
        this.type = Type.NUMBER;
        this.bool = false;
        this.number = LNumber.makeDouble(d);
        this.string = null;
    }

    public Constant(LObject lObject) {
        if (lObject instanceof LNil) {
            this.type = Type.NIL;
            this.bool = false;
            this.number = null;
            this.string = null;
            return;
        }
        if (lObject instanceof LBoolean) {
            this.type = Type.BOOLEAN;
            this.bool = lObject == LBoolean.LTRUE;
            this.number = null;
            this.string = null;
            return;
        }
        if (lObject instanceof LNumber) {
            this.type = Type.NUMBER;
            this.bool = false;
            this.number = (LNumber) lObject;
            this.string = null;
            return;
        }
        if (lObject instanceof LString) {
            this.type = Type.STRING;
            this.bool = false;
            this.number = null;
            this.string = ((LString) lObject).deref();
            return;
        }
        throw new IllegalArgumentException("Illegal constant type: " + lObject.toString());
    }
}
