package unluac.parse;

import unluac.decompile.CodeExtract;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LHeader extends BObject {
    public final LAbsLineInfoType abslineinfo;
    public final LBooleanType bool;
    public final LConstantType constant;
    public final LEndianness endianness;
    public final CodeExtract extractor;
    public final int format;
    public final LFunctionType function;
    public final BIntegerType integer;
    public final LNumberType lfloat;
    public final LNumberType linteger;
    public final LLocalType local;
    public final LNumberType number;
    public final BIntegerType sizeT;
    public final LStringType string;
    public final LUpvalueType upvalue;

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum LEndianness {
        BIG,
        LITTLE
    }

    public LHeader(int i, LEndianness lEndianness, BIntegerType bIntegerType, BIntegerType bIntegerType2, LBooleanType lBooleanType, LNumberType lNumberType, LNumberType lNumberType2, LNumberType lNumberType3, LStringType lStringType, LConstantType lConstantType, LAbsLineInfoType lAbsLineInfoType, LLocalType lLocalType, LUpvalueType lUpvalueType, LFunctionType lFunctionType, CodeExtract codeExtract) {
        this.format = i;
        this.endianness = lEndianness;
        this.integer = bIntegerType;
        this.sizeT = bIntegerType2;
        this.bool = lBooleanType;
        this.number = lNumberType;
        this.linteger = lNumberType2;
        this.lfloat = lNumberType3;
        this.string = lStringType;
        this.constant = lConstantType;
        this.abslineinfo = lAbsLineInfoType;
        this.local = lLocalType;
        this.upvalue = lUpvalueType;
        this.function = lFunctionType;
        this.extractor = codeExtract;
    }
}
