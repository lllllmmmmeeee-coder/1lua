package unluac.decompile;

import unluac.Version;
import unluac.assemble.Directive;
import unluac.parse.BHeader;
import unluac.parse.LAbsLineInfo;
import unluac.parse.LFunction;
import unluac.parse.LLocal;
import unluac.parse.LObject;
import unluac.parse.LUpvalue;
import unluac.util.StringUtils;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Disassembler {
    private final Code code;
    private final LFunction function;
    private final String name;
    private final String parent;

    public Disassembler(LFunction lFunction) {
        this(lFunction, "main", null);
    }

    public void disassemble(Output output) {
        disassemble(output, 0, 0);
    }

    private Disassembler(LFunction lFunction, String str, String str2) {
        this.function = lFunction;
        this.code = new Code(lFunction);
        this.name = str;
        this.parent = str2;
    }

    private void disassemble(Output output, int i, int i2) {
        int[] iArr;
        LFunction lFunction;
        LAbsLineInfo lAbsLineInfo;
        int i3;
        int iM8Bx;
        int i4;
        int iTarget;
        LAbsLineInfo lAbsLineInfo2;
        int i5;
        int iTarget2;
        if (this.parent == null) {
            output.println(".version\t" + this.function.header.version.getName());
            output.println();
            for (Directive directive : this.function.header.lheader_type.get_directives()) {
                BHeader bHeader = this.function.header;
                directive.disassemble(output, bHeader, bHeader.lheader);
            }
            output.println();
            BHeader bHeader2 = this.function.header;
            if (bHeader2.typemap != bHeader2.version.getTypeMap()) {
                TypeMap typeMap = this.function.header.typemap;
                for (int i6 = 0; i6 < typeMap.size(); i6++) {
                    Type type = typeMap.get(i6);
                    if (type != null) {
                        output.println(Directive.TYPE.token + "\t" + i6 + "\t" + type.name);
                    }
                }
                output.println();
            }
            BHeader bHeader3 = this.function.header;
            if (bHeader3.opmap != bHeader3.version.getOpcodeMap()) {
                OpcodeMap opcodeMap = this.function.header.opmap;
                for (int i7 = 0; i7 < opcodeMap.size(); i7++) {
                    EnumC0015Op enumC0015Op = opcodeMap.get(i7);
                    if (enumC0015Op != null) {
                        output.println(Directive.f6OP.token + "\t" + i7 + "\t" + enumC0015Op.name);
                    }
                }
                output.println();
            }
        }
        String str = this.parent;
        String str2 = str == null ? this.name : str + "/" + this.name;
        output.println(".function\t" + str2);
        output.println();
        for (Directive directive2 : this.function.header.function.get_directives()) {
            LFunction lFunction2 = this.function;
            directive2.disassemble(output, lFunction2.header, lFunction2, 1);
        }
        output.println();
        if (this.function.locals.length > 0) {
            int i8 = 1;
            while (true) {
                LLocal[] lLocalArr = this.function.locals;
                if (i8 > lLocalArr.length) {
                    break;
                }
                LLocal lLocal = lLocalArr[i8 - 1];
                output.println(".local\t" + lLocal.name.toPrintString(1) + "\t" + lLocal.start + "\t" + lLocal.end);
                i8++;
            }
            output.println();
        }
        if (this.function.upvalues.length > 0) {
            int i9 = 1;
            while (true) {
                LUpvalue[] lUpvalueArr = this.function.upvalues;
                if (i9 > lUpvalueArr.length) {
                    break;
                }
                LUpvalue lUpvalue = lUpvalueArr[i9 - 1];
                output.println(".upvalue\t" + StringUtils.toPrintString(lUpvalue.name) + "\t" + lUpvalue.idx + "\t" + lUpvalue.instack);
                i9++;
            }
            output.println();
        }
        if (this.function.constants.length > 0) {
            int i10 = 1;
            while (true) {
                LObject[] lObjectArr = this.function.constants;
                if (i10 > lObjectArr.length) {
                    break;
                }
                int i11 = i10 - 1;
                output.println(".constant\tk" + i11 + "\t" + lObjectArr[i11].toPrintString(1));
                i10++;
            }
            output.println();
        }
        int length = this.function.code.length;
        boolean[] zArr = new boolean[length];
        for (int i12 = 1; i12 <= this.function.code.length; i12++) {
            EnumC0015Op enumC0015OpM11op = this.code.m11op(i12);
            if (enumC0015OpM11op != null && enumC0015OpM11op.hasJump() && (iTarget2 = this.code.target(i12)) >= 1 && iTarget2 <= length) {
                zArr[iTarget2 - 1] = true;
            }
        }
        int i13 = 0;
        int i14 = 0;
        int i15 = 1;
        while (true) {
            iArr = this.function.code;
            if (i15 > iArr.length) {
                break;
            }
            int i16 = i15 - 1;
            if (zArr[i16]) {
                output.println(".label\tl" + i15);
            }
            LAbsLineInfo[] lAbsLineInfoArr = this.function.abslineinfo;
            if (lAbsLineInfoArr != null && i13 < lAbsLineInfoArr.length && (i5 = (lAbsLineInfo2 = lAbsLineInfoArr[i13]).f72pc) == i16) {
                i13++;
                output.println(".abslineinfo\t" + i5 + "\t" + lAbsLineInfo2.line);
            }
            int[] iArr2 = this.function.lines;
            if (i15 <= iArr2.length) {
                output.print(".line\t" + iArr2[i16] + "\t");
            }
            EnumC0015Op enumC0015OpM11op2 = this.code.m11op(i15);
            String str3 = (enumC0015OpM11op2 == null || !enumC0015OpM11op2.hasJump() || (iTarget = this.code.target(i15)) < 1 || iTarget > this.code.length) ? null : "l" + iTarget;
            if (enumC0015OpM11op2 == null) {
                output.println(EnumC0015Op.defaultToString(1, this.function, this.code.codepoint(i15), this.function.header.version, this.code.getExtractor(), i14 > 0));
            } else {
                output.println(enumC0015OpM11op2.codePointToString(1, this.function, this.code.codepoint(i15), this.code.getExtractor(), str3, i14 > 0));
            }
            if (i14 > 0) {
                i14--;
            } else if (enumC0015OpM11op2 == EnumC0015Op.CLOSURE && this.function.header.version.upvaluedeclarationtype.get() == Version.UpvalueDeclarationType.INLINE && (iM8Bx = this.code.m8Bx(i15)) >= 0) {
                LFunction[] lFunctionArr = this.function.functions;
                if (iM8Bx < lFunctionArr.length && (i4 = lFunctionArr[iM8Bx].numUpvalues) > 0) {
                    i14 = i4;
                }
            }
            i15++;
        }
        int length2 = iArr.length + 1;
        while (true) {
            lFunction = this.function;
            if (length2 > lFunction.lines.length) {
                break;
            }
            LAbsLineInfo[] lAbsLineInfoArr2 = lFunction.abslineinfo;
            if (lAbsLineInfoArr2 != null && i13 < lAbsLineInfoArr2.length && (i3 = (lAbsLineInfo = lAbsLineInfoArr2[i13]).f72pc) == length2 - 1) {
                i13++;
                output.println(".abslineinfo\t" + i3 + "\t" + lAbsLineInfo.line);
            }
            output.println(".line\t" + this.function.lines[length2 - 1]);
            length2++;
        }
        if (lFunction.abslineinfo != null) {
            while (true) {
                LAbsLineInfo[] lAbsLineInfoArr3 = this.function.abslineinfo;
                if (i13 >= lAbsLineInfoArr3.length) {
                    break;
                }
                LAbsLineInfo lAbsLineInfo3 = lAbsLineInfoArr3[i13];
                output.println(".abslineinfo\t" + lAbsLineInfo3.f72pc + "\t" + lAbsLineInfo3.line);
                i13++;
            }
        }
        output.println();
        int i17 = 0;
        for (LFunction lFunction3 : this.function.functions) {
            new Disassembler(lFunction3, "f" + i17, str2).disassemble(output, i + 1, i17);
            i17++;
        }
    }
}
