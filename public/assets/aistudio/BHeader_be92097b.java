package unluac.parse;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.HashMap;
import unluac.Configuration;
import unluac.Version;
import unluac.assemble.Tokenizer;
import unluac.decompile.CodeExtract;
import unluac.decompile.EnumC0015Op;
import unluac.decompile.OpcodeMap;
import unluac.decompile.Type;
import unluac.decompile.TypeMap;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class BHeader {
    private static final byte[] signature = {27, 76, 117, 97};
    public final LAbsLineInfoType abslineinfo;
    public final LBooleanType bool;
    public final Configuration config;
    public final LConstantType constant;
    public final boolean debug;
    public final CodeExtract extractor;
    public final LFunctionType function;
    public final BIntegerType integer;
    public final LNumberType lfloat;
    public final LHeader lheader;
    public final LHeaderType lheader_type;
    public final LNumberType linteger;
    public final LLocalType local;
    public final LFunction main;
    public final LNumberType number;
    public final OpcodeMap opmap;
    public final BIntegerType sizeT;
    public final LStringType string;
    public final TypeMap typemap;
    public final LUpvalueType upvalue;
    public final Version version;

    public BHeader(Version version, LHeader lHeader, TypeMap typeMap) {
        this(version, lHeader, typeMap, null);
    }

    public void write(OutputStream outputStream) throws IOException {
        outputStream.write(signature);
        outputStream.write((this.version.getVersionMajor() << 4) | this.version.getVersionMinor());
        this.version.getLHeaderType().write(outputStream, this, this.lheader);
        if (this.version.useupvaluecountinheader.get().booleanValue()) {
            outputStream.write(this.main.numUpvalues);
        }
        this.function.write(outputStream, this, this.main);
    }

    public BHeader(Version version, LHeader lHeader, TypeMap typeMap, LFunction lFunction) {
        this.debug = false;
        this.config = null;
        this.version = version;
        this.lheader = lHeader;
        this.lheader_type = version.getLHeaderType();
        this.integer = lHeader.integer;
        this.sizeT = lHeader.sizeT;
        this.bool = lHeader.bool;
        this.number = lHeader.number;
        this.linteger = lHeader.linteger;
        this.lfloat = lHeader.lfloat;
        this.string = lHeader.string;
        this.constant = lHeader.constant;
        this.abslineinfo = lHeader.abslineinfo;
        this.local = lHeader.local;
        this.upvalue = lHeader.upvalue;
        this.function = lHeader.function;
        this.extractor = lHeader.extractor;
        this.typemap = typeMap;
        this.opmap = version.getOpcodeMap();
        this.main = lFunction;
    }

    public BHeader(ByteBuffer byteBuffer, Configuration configuration) {
        String str;
        this.debug = false;
        this.config = configuration;
        int i = 0;
        while (true) {
            byte[] bArr = signature;
            if (i < bArr.length) {
                if (byteBuffer.get() != bArr[i]) {
                    throw new IllegalStateException("The input file does not have the signature of a valid Lua file.");
                }
                i++;
            } else {
                byte b = byteBuffer.get();
                int i2 = b & 255;
                int i3 = i2 >> 4;
                int i4 = b & 15;
                Version version = Version.getVersion(configuration, i3, i4);
                this.version = version;
                if (version != null) {
                    LHeaderType lHeaderType = version.getLHeaderType();
                    this.lheader_type = lHeaderType;
                    LHeader lHeader = lHeaderType.parse(byteBuffer, this);
                    this.lheader = lHeader;
                    this.integer = lHeader.integer;
                    this.sizeT = lHeader.sizeT;
                    this.bool = lHeader.bool;
                    this.number = lHeader.number;
                    this.linteger = lHeader.linteger;
                    this.lfloat = lHeader.lfloat;
                    this.string = lHeader.string;
                    this.constant = lHeader.constant;
                    this.abslineinfo = lHeader.abslineinfo;
                    this.local = lHeader.local;
                    this.upvalue = lHeader.upvalue;
                    this.function = lHeader.function;
                    this.extractor = lHeader.extractor;
                    try {
                        if (configuration.typemap != null) {
                            Tokenizer tokenizer = new Tokenizer(new FileInputStream(new File(configuration.typemap)));
                            HashMap map = new HashMap();
                            while (true) {
                                String next = tokenizer.next();
                                if (next != null) {
                                    if (next.equals(".type")) {
                                        String next2 = tokenizer.next();
                                        if (next2 != null) {
                                            try {
                                                int i5 = Integer.parseInt(next2);
                                                String next3 = tokenizer.next();
                                                if (next3 != null) {
                                                    Type type = Type.get(next3);
                                                    if (type != null) {
                                                        map.put(Integer.valueOf(i5), type);
                                                    } else {
                                                        throw new RuntimeException("Unknown type name \"" + next3 + "\" in typemap file.");
                                                    }
                                                } else {
                                                    throw new RuntimeException("Unexpected end of typemap file.");
                                                }
                                            } catch (NumberFormatException unused) {
                                                throw new RuntimeException("Excepted number in typemap file, got \"" + next2 + "\".");
                                            }
                                        } else {
                                            throw new RuntimeException("Unexpected end of typemap file.");
                                        }
                                    } else {
                                        throw new RuntimeException("Unexpected token \"" + next + "\" + in typemap file.");
                                    }
                                } else {
                                    this.typemap = new TypeMap(map);
                                    break;
                                }
                                throw new RuntimeException(e.getMessage());
                            }
                        }
                        this.typemap = version.getTypeMap();
                        if (configuration.opmap != null) {
                            Tokenizer tokenizer2 = new Tokenizer(new FileInputStream(new File(configuration.opmap)));
                            HashMap map2 = new HashMap();
                            while (true) {
                                String next4 = tokenizer2.next();
                                if (next4 != null) {
                                    if (next4.equals(".op")) {
                                        String next5 = tokenizer2.next();
                                        if (next5 != null) {
                                            try {
                                                int i6 = Integer.parseInt(next5);
                                                String next6 = tokenizer2.next();
                                                if (next6 != null) {
                                                    EnumC0015Op enumC0015Op = this.version.getOpcodeMap().get(next6);
                                                    if (enumC0015Op != null) {
                                                        map2.put(Integer.valueOf(i6), enumC0015Op);
                                                    } else {
                                                        throw new RuntimeException("Unknown op name \"" + next6 + "\" in opmap file.");
                                                    }
                                                } else {
                                                    throw new RuntimeException("Unexpected end of opmap file.");
                                                }
                                            } catch (NumberFormatException unused2) {
                                                throw new RuntimeException("Excepted number in opmap file, got \"" + next5 + "\".");
                                            }
                                        } else {
                                            throw new RuntimeException("Unexpected end of opmap file.");
                                        }
                                    } else {
                                        throw new RuntimeException("Unexpected token \"" + next4 + "\" + in opmap file.");
                                    }
                                } else {
                                    this.opmap = new OpcodeMap(map2);
                                    break;
                                }
                            }
                        } else {
                            this.opmap = this.version.getOpcodeMap();
                        }
                        int i7 = i2 >= 83 ? byteBuffer.get() & 255 : -1;
                        LFunction lFunction = this.function.parse(byteBuffer, this);
                        this.main = lFunction;
                        if (i7 >= 0 && lFunction.numUpvalues != i7) {
                            throw new IllegalStateException("The main chunk has the wrong number of upvalues: " + lFunction.numUpvalues + " (" + i7 + " expected)");
                        }
                        if (lFunction.numUpvalues >= 1 && i2 >= 82 && (((str = lFunction.upvalues[0].name) == null || str.isEmpty()) && configuration.mode == Configuration.Mode.DECOMPILE)) {
                            lFunction.upvalues[0].name = "_ENV";
                        }
                        lFunction.setLevel(1);
                        return;
                    } catch (IOException e) {
                        throw new RuntimeException(e.getMessage());
                    }
                }
                throw new IllegalStateException("The input chunk's Lua version is " + i3 + "." + i4 + "; unluac can only handle Lua 5.0 - Lua 5.4.");
            }
        }
    }
}
