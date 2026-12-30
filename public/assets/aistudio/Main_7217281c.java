package unluac;

import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.RandomAccessFile;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;
import unluac.assemble.Assembler;
import unluac.assemble.AssemblerException;
import unluac.decompile.Decompiler;
import unluac.decompile.Disassembler;
import unluac.decompile.FileOutputProvider;
import unluac.decompile.Output;
import unluac.decompile.expression.Expression;
import unluac.parse.BHeader;
import unluac.parse.LFunction;
import unluac.util.FileUtils;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Main {
    public static String version = "1.2.3.530";

    /* JADX INFO: renamed from: unluac.Main$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00041 {
        static final /* synthetic */ int[] $SwitchMap$unluac$Configuration$Mode;

        static {
            int[] iArr = new int[Configuration.Mode.values().length];
            $SwitchMap$unluac$Configuration$Mode = iArr;
            try {
                iArr[Configuration.Mode.HELP.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$Configuration$Mode[Configuration.Mode.VERSION.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$Configuration$Mode[Configuration.Mode.DECOMPILE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$unluac$Configuration$Mode[Configuration.Mode.DISASSEMBLE.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$unluac$Configuration$Mode[Configuration.Mode.ASSEMBLE.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$unluac$Configuration$Mode[Configuration.Mode.REMAP.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
        }
    }

    public static void assemble(String str, String str2) throws IOException {
        BufferedOutputStream bufferedOutputStream = new BufferedOutputStream(new FileOutputStream(new File(str2)));
        new Assembler(new Configuration(), FileUtils.createSmartTextFileReader(new File(str)), bufferedOutputStream).assemble();
        bufferedOutputStream.flush();
        bufferedOutputStream.close();
    }

    public static void decompile(String str, String str2, Configuration configuration) {
        Decompiler decompiler = new Decompiler(file_to_function(str, configuration));
        Decompiler.State stateDecompile = decompiler.decompile();
        Output output = new Output(new FileOutputProvider(new FileOutputStream(str2)));
        decompiler.print(stateDecompile, output);
        output.finish();
    }

    public static void disassemble(String str, String str2) {
        Disassembler disassembler = new Disassembler(file_to_function(str, new Configuration()));
        Output output = new Output(new FileOutputProvider(new FileOutputStream(str2)));
        disassembler.disassemble(output);
        output.finish();
    }

    public static void error(String str, boolean z) {
        print_unluac_string(System.err);
        System.err.print("  error: ");
        System.err.println(str);
        if (z) {
            print_usage(System.err);
            System.err.println("For information about options, use option: --help");
        }
        System.exit(1);
    }

    private static LFunction file_to_function(String str, Configuration configuration) throws Throwable {
        RandomAccessFile randomAccessFile = null;
        try {
            RandomAccessFile randomAccessFile2 = new RandomAccessFile(str, "r");
            try {
                ByteBuffer byteBufferAllocate = ByteBuffer.allocate((int) randomAccessFile2.length());
                byteBufferAllocate.order(ByteOrder.LITTLE_ENDIAN);
                FileChannel channel = randomAccessFile2.getChannel();
                for (int length = (int) randomAccessFile2.length(); length > 0; length -= channel.read(byteBufferAllocate)) {
                }
                LFunction lFunction = new BHeader(byteBufferAllocate, configuration).main;
                randomAccessFile2.close();
                return lFunction;
            } catch (Throwable th) {
                th = th;
                randomAccessFile = randomAccessFile2;
                if (randomAccessFile != null) {
                    randomAccessFile.close();
                }
                throw th;
            }
        } catch (Throwable th2) {
            th = th2;
        }
    }

    public static void help() {
        print_unluac_string(System.out);
        print_usage(System.out);
        System.out.println("Available options are:");
        System.out.println("  --assemble        assemble given disassembly listing");
        System.out.println("  --disassemble     disassemble instead of decompile");
        System.out.println("  --nodebug         ignore debugging information in input file");
        System.out.println("  --typemap <file>  use type mapping specified in <file>");
        System.out.println("  --opmap <file>    use opcode mapping specified in <file>");
        System.out.println("  --output <file>   output to <file> instead of stdout");
        System.out.println("  --rawstring       copy string bytes directly to output");
        System.out.println("  --luaj            emulate Luaj's permissive parser");
    }

    public static void main(String[] strArr) throws Throwable {
        String str;
        Configuration.Mode mode;
        int i;
        Configuration configuration = new Configuration();
        LFunction lFunctionFile_to_function = null;
        String str2 = null;
        int i2 = 0;
        while (i2 < strArr.length) {
            String str3 = strArr[i2];
            if (str3.startsWith("-")) {
                if (str3.equals("--rawstring")) {
                    configuration.rawstring = true;
                } else if (str3.equals("--luaj")) {
                    configuration.luaj = true;
                } else if (str3.equals("--nodebug")) {
                    configuration.variable = Configuration.VariableMode.NODEBUG;
                } else if (str3.equals("--disassemble")) {
                    configuration.mode = Configuration.Mode.DISASSEMBLE;
                } else if (str3.equals("--assemble")) {
                    configuration.mode = Configuration.Mode.ASSEMBLE;
                } else if (str3.equals("--remap")) {
                    configuration.mode = Configuration.Mode.REMAP;
                } else if (str3.equals("--help")) {
                    configuration.mode = Configuration.Mode.HELP;
                } else if (str3.equals("--version")) {
                    configuration.mode = Configuration.Mode.VERSION;
                } else if (str3.equals("--output") || str3.equals("-o")) {
                    i = i2 + 1;
                    if (i < strArr.length) {
                        configuration.output = strArr[i];
                        i2 = i;
                    } else {
                        error("option \"" + str3 + "\" doesn't have an argument", true);
                    }
                } else if (str3.equals("--typemap")) {
                    i = i2 + 1;
                    if (i < strArr.length) {
                        configuration.typemap = strArr[i];
                        i2 = i;
                    } else {
                        error("option \"" + str3 + "\" doesn't have an argument", true);
                    }
                } else if (str3.equals("--opmap")) {
                    i = i2 + 1;
                    if (i < strArr.length) {
                        configuration.opmap = strArr[i];
                        i2 = i;
                    } else {
                        error("option \"" + str3 + "\" doesn't have an argument", true);
                    }
                } else {
                    error("unrecognized option: ".concat(str3), true);
                }
            } else if (str2 == null) {
                str2 = str3;
            } else {
                error("too many arguments: ".concat(str3), true);
            }
            i2++;
        }
        if (str2 == null && (mode = configuration.mode) != Configuration.Mode.HELP && mode != Configuration.Mode.VERSION) {
            error("no input file provided", true);
            return;
        }
        switch (C00041.$SwitchMap$unluac$Configuration$Mode[configuration.mode.ordinal()]) {
            case 1:
                help();
                break;
            case 2:
                System.out.println(version);
                break;
            case Expression.PRECEDENCE_COMPARE /* 3 */:
                try {
                    lFunctionFile_to_function = file_to_function(str2, configuration);
                } catch (IOException e) {
                    error(e.getMessage(), false);
                }
                Decompiler decompiler = new Decompiler(lFunctionFile_to_function);
                Decompiler.State stateDecompile = decompiler.decompile();
                Output output = configuration.getOutput();
                decompiler.print(stateDecompile, output);
                output.finish();
                break;
            case 4:
                try {
                    lFunctionFile_to_function = file_to_function(str2, configuration);
                } catch (IOException e2) {
                    error(e2.getMessage(), false);
                }
                Disassembler disassembler = new Disassembler(lFunctionFile_to_function);
                Output output2 = configuration.getOutput();
                disassembler.disassemble(output2);
                output2.finish();
                break;
            case Expression.PRECEDENCE_BXOR /* 5 */:
                if (configuration.output != null) {
                    try {
                        new Assembler(configuration, FileUtils.createSmartTextFileReader(new File(str2)), new FileOutputStream(configuration.output)).assemble();
                    } catch (IOException e3) {
                        error(e3.getMessage(), false);
                    } catch (AssemblerException e4) {
                        error(e4.getMessage(), false);
                    }
                } else {
                    error("assembler mode requires an output file", true);
                }
                break;
            case Expression.PRECEDENCE_BAND /* 6 */:
                String str4 = configuration.output;
                if (str4 == null || (str = configuration.opmap) == null) {
                    error("Chế độ remap yêu cầu cờ --output và --opmap", true);
                } else {
                    try {
                        Remapper.remap(str2, str4, str);
                    } catch (Exception e5) {
                        e5.printStackTrace();
                        error(e5.getMessage(), false);
                    }
                }
                break;
            default:
                throw new IllegalStateException();
        }
        System.exit(0);
    }

    private static void print_unluac_string(PrintStream printStream) {
        printStream.println("unluac v" + version);
    }

    private static void print_usage(PrintStream printStream) {
        printStream.println("  usage: java -jar unluac.jar [options] <file>");
    }
}
