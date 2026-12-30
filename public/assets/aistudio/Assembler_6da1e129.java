package unluac.assemble;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import p000r.revo;
import unluac.Configuration;
import unluac.Version;
import unluac.decompile.EnumC0015Op;
import unluac.decompile.OpcodeMap;
import unluac.util.StringUtils;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Assembler {
    private Configuration config;
    private OutputStream out;

    /* JADX INFO: renamed from: t */
    private Tokenizer f3t;
    private Version version;

    /* JADX INFO: renamed from: unluac.assemble.Assembler$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00051 {
        static final /* synthetic */ int[] $SwitchMap$unluac$assemble$DirectiveType;

        static {
            int[] iArr = new int[DirectiveType.values().length];
            $SwitchMap$unluac$assemble$DirectiveType = iArr;
            try {
                iArr[DirectiveType.HEADER.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$assemble$DirectiveType[DirectiveType.NEWFUNCTION.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$assemble$DirectiveType[DirectiveType.FUNCTION.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static class RKInfo {
        boolean constant;

        /* JADX INFO: renamed from: x */
        int f4x;
    }

    public Assembler(Configuration configuration, InputStream inputStream, OutputStream outputStream) {
        this.config = configuration;
        this.f3t = new Tokenizer(inputStream);
        this.out = outputStream;
    }

    public void assemble() {
        String next = this.f3t.next();
        if (!next.equals(".version")) {
            throw new AssemblerException(revo.nyxo("First directive must be .version, instead was \"", next, "\""));
        }
        String next2 = this.f3t.next();
        String[] strArrSplit = next2.split("\\.");
        if (strArrSplit.length != 2) {
            throw new AssemblerException("Unsupported version ".concat(next2));
        }
        try {
            int iIntValue = Integer.valueOf(strArrSplit[0]).intValue();
            int iIntValue2 = Integer.valueOf(strArrSplit[1]).intValue();
            if (iIntValue < 0 || iIntValue > 15 || iIntValue2 < 0 || iIntValue2 > 15) {
                throw new AssemblerException("Unsupported version ".concat(next2));
            }
            Version version = Version.getVersion(this.config, iIntValue, iIntValue2);
            this.version = version;
            if (version == null) {
                throw new AssemblerException("Unsupported version ".concat(next2));
            }
            AssemblerChunk assemblerChunk = new AssemblerChunk(version);
            HashMap map = null;
            HashMap map2 = null;
            boolean z = false;
            while (true) {
                String next3 = this.f3t.next();
                if (next3 == null) {
                    assemblerChunk.fixup();
                    assemblerChunk.write(this.out);
                    return;
                }
                Directive directive = Directive.lookup.get(next3);
                if (directive != null) {
                    int i = C00051.$SwitchMap$unluac$assemble$DirectiveType[directive.type.ordinal()];
                    if (i == 1) {
                        assemblerChunk.processHeaderDirective(this, directive);
                    } else if (i == 2) {
                        if (!z) {
                            Map<Integer, EnumC0015Op> map3 = assemblerChunk.useropmap;
                            OpcodeMap opcodeMap = map3 != null ? new OpcodeMap(map3) : this.version.getOpcodeMap();
                            map = new HashMap();
                            HashMap map4 = new HashMap();
                            for (int i2 = 0; i2 < opcodeMap.size(); i2++) {
                                EnumC0015Op enumC0015Op = opcodeMap.get(i2);
                                if (enumC0015Op != null) {
                                    map.put(enumC0015Op.name, enumC0015Op);
                                    map4.put(enumC0015Op, Integer.valueOf(i2));
                                }
                            }
                            EnumC0015Op enumC0015Op2 = EnumC0015Op.EXTRABYTE;
                            map.put(enumC0015Op2.name, enumC0015Op2);
                            map4.put(enumC0015Op2, -1);
                            map2 = map4;
                            z = true;
                        }
                        assemblerChunk.processNewFunction(this);
                    } else {
                        if (i != 3) {
                            throw new IllegalStateException();
                        }
                        assemblerChunk.processFunctionDirective(this, directive);
                    }
                } else {
                    EnumC0015Op enumC0015Op3 = (EnumC0015Op) map.get(next3);
                    if (enumC0015Op3 == null) {
                        throw new AssemblerException(revo.nyxo("Unexpected token \"", next3, "\""));
                    }
                    assemblerChunk.processOp(this, enumC0015Op3, ((Integer) map2.get(enumC0015Op3)).intValue());
                }
            }
        } catch (NumberFormatException unused) {
            throw new AssemblerException("Unsupported version ".concat(next2));
        }
    }

    public String getAny() throws AssemblerException, IOException {
        String next = this.f3t.next();
        if (next != null) {
            return next;
        }
        throw new AssemblerException("Unexcepted end of file");
    }

    public boolean getBoolean() throws AssemblerException, IOException {
        String next = this.f3t.next();
        if (next == null) {
            throw new AssemblerException("Unexcepted end of file");
        }
        if (next.equals("true")) {
            return true;
        }
        if (next.equals("false")) {
            return false;
        }
        throw new AssemblerException(revo.nyxo("Expected boolean, got \"", next, "\""));
    }

    public int getConstant() throws AssemblerException, IOException {
        String next = this.f3t.next();
        if (next == null) {
            throw new AssemblerException("Unexpected end of file");
        }
        if (next.length() < 2 || next.charAt(0) != 'k') {
            throw new AssemblerException(revo.nyxo("Excepted constant, got \"", next, "\""));
        }
        try {
            return Integer.parseInt(next.substring(1));
        } catch (NumberFormatException unused) {
            throw new AssemblerException(revo.nyxo("Excepted constant, got \"", next, "\""));
        }
    }

    public int getInteger() throws AssemblerException, IOException {
        String next = this.f3t.next();
        if (next == null) {
            throw new AssemblerException("Unexcepted end of file");
        }
        try {
            return Integer.parseInt(next);
        } catch (NumberFormatException unused) {
            throw new AssemblerException(revo.nyxo("Excepted number, got \"", next, "\""));
        }
    }

    public String getName() throws AssemblerException, IOException {
        String next = this.f3t.next();
        if (next != null) {
            return next;
        }
        throw new AssemblerException("Unexcepted end of file");
    }

    public int getRegister() throws AssemblerException, IOException {
        String next = this.f3t.next();
        if (next == null) {
            throw new AssemblerException("Unexcepted end of file");
        }
        if (next.length() < 2 || next.charAt(0) != 'r') {
            throw new AssemblerException(revo.nyxo("Excepted register, got \"", next, "\""));
        }
        try {
            return Integer.parseInt(next.substring(1));
        } catch (NumberFormatException unused) {
            throw new AssemblerException(revo.nyxo("Excepted register, got \"", next, "\""));
        }
    }

    public RKInfo getRegisterK54() throws AssemblerException, IOException {
        String next = this.f3t.next();
        if (next == null) {
            throw new AssemblerException("Unexcepted end of file");
        }
        RKInfo rKInfo = new RKInfo();
        if (next.length() >= 2 && next.charAt(0) == 'r') {
            rKInfo.constant = false;
            try {
                rKInfo.f4x = Integer.parseInt(next.substring(1));
                return rKInfo;
            } catch (NumberFormatException unused) {
                throw new AssemblerException(revo.nyxo("Excepted register, got \"", next, "\""));
            }
        }
        if (next.length() < 2 || next.charAt(0) != 'k') {
            throw new AssemblerException(revo.nyxo("Excepted register or constant, got \"", next, "\""));
        }
        rKInfo.constant = true;
        try {
            rKInfo.f4x = Integer.parseInt(next.substring(1));
            return rKInfo;
        } catch (NumberFormatException unused2) {
            throw new AssemblerException(revo.nyxo("Excepted constant, got \"", next, "\""));
        }
    }

    public String getString() throws AssemblerException, IOException {
        String next = this.f3t.next();
        if (next != null) {
            return StringUtils.fromPrintString(next);
        }
        throw new AssemblerException("Unexcepted end of file");
    }

    public int getUpvalue() throws AssemblerException, IOException {
        String next = this.f3t.next();
        if (next == null) {
            throw new AssemblerException("Unexcepted end of file");
        }
        if (next.length() < 2 || next.charAt(0) != 'u') {
            throw new AssemblerException(revo.nyxo("Excepted register, got \"", next, "\""));
        }
        try {
            return Integer.parseInt(next.substring(1));
        } catch (NumberFormatException unused) {
            throw new AssemblerException(revo.nyxo("Excepted register, got \"", next, "\""));
        }
    }
}
