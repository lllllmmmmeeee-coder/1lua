package unluac;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.HashMap;
import unluac.assemble.Tokenizer;
import unluac.decompile.CodeExtract;
import unluac.decompile.EnumC0015Op;
import unluac.decompile.OpcodeMap;
import unluac.parse.BHeader;
import unluac.parse.LAbsLineInfo;
import unluac.parse.LFunction;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Remapper {
    private static void fixTencentData(LFunction lFunction) {
        if (lFunction.abslineinfo == null) {
            lFunction.abslineinfo = new LAbsLineInfo[0];
        }
        for (LFunction lFunction2 : lFunction.functions) {
            fixTencentData(lFunction2);
        }
    }

    public static void remap(String str, String str2, String str3) {
        RandomAccessFile randomAccessFile = new RandomAccessFile(str, "r");
        ByteBuffer byteBufferAllocate = ByteBuffer.allocate((int) randomAccessFile.length());
        byteBufferAllocate.order(ByteOrder.LITTLE_ENDIAN);
        randomAccessFile.getChannel().read(byteBufferAllocate);
        randomAccessFile.close();
        Configuration configuration = new Configuration();
        configuration.is_standard = true;
        BHeader bHeader = new BHeader(byteBufferAllocate, configuration);
        LFunction lFunction = bHeader.main;
        OpcodeMap opcodeMap = bHeader.version.getOpcodeMap();
        HashMap map = new HashMap();
        Tokenizer tokenizer = new Tokenizer(new FileInputStream(new File(str3)));
        while (true) {
            String next = tokenizer.next();
            if (next == null) {
                remapFunction(lFunction, opcodeMap, new OpcodeMap(map), bHeader.extractor);
                fixTencentData(lFunction);
                BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(new File(str2)));
                bHeader.write(bufferedOutputStream);
                bufferedOutputStream.flush();
                bufferedOutputStream.close();
                return;
            }
            if (next.equals(".op")) {
                int i = Integer.parseInt(tokenizer.next());
                EnumC0015Op enumC0015Op = bHeader.version.getOpcodeMap().get(tokenizer.next());
                if (enumC0015Op != null) {
                    map.put(Integer.valueOf(i), enumC0015Op);
                }
            }
        }
    }

    private static void remapFunction(LFunction lFunction, OpcodeMap opcodeMap, OpcodeMap opcodeMap2, CodeExtract codeExtract) {
        int i = 0;
        while (true) {
            int[] iArr = lFunction.code;
            if (i >= iArr.length) {
                break;
            }
            int i2 = iArr[i];
            EnumC0015Op enumC0015Op = opcodeMap.get(codeExtract.f15op.extract(i2));
            if (enumC0015Op != null) {
                int i3 = 0;
                while (true) {
                    if (i3 >= opcodeMap2.size()) {
                        i3 = -1;
                        break;
                    } else if (opcodeMap2.get(i3) == enumC0015Op) {
                        break;
                    } else {
                        i3++;
                    }
                }
                if (i3 != -1) {
                    lFunction.code[i] = codeExtract.f15op.clear(i2) | codeExtract.f15op.encode(i3);
                }
            }
            i++;
        }
        for (LFunction lFunction2 : lFunction.functions) {
            remapFunction(lFunction2, opcodeMap, opcodeMap2, codeExtract);
        }
    }
}
