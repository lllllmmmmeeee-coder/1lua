package unluac.test;

import java.io.File;
import java.io.IOException;
import unluac.Configuration;
import unluac.Main;
import unluac.assemble.AssemblerException;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class TestSuite {
    private static String compiled = "luac.out";
    private static String decompiled = "unluac.out";
    private static String recompiled = "test.out";
    private static String working_dir = "./test/working/";
    private String ext = ".lua";
    private TestFile[] files;
    private String name;
    private String path;

    /* JADX INFO: renamed from: unluac.test.TestSuite$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00421 {
        static final /* synthetic */ int[] $SwitchMap$unluac$test$TestResult;

        static {
            int[] iArr = new int[TestResult.values().length];
            $SwitchMap$unluac$test$TestResult = iArr;
            try {
                iArr[TestResult.OK.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$test$TestResult[TestResult.SKIPPED.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    public TestSuite(String str, String str2, TestFile[] testFileArr) {
        this.name = str;
        this.path = str2;
        this.files = testFileArr;
    }

    private Configuration configure(TestFile testFile, Configuration configuration) {
        Configuration configurationExtend = null;
        if (testFile.getFlag(1) && configuration.strict_scope) {
            configurationExtend = extend(configuration, null);
            configurationExtend.strict_scope = false;
        }
        return configurationExtend != null ? configurationExtend : configuration;
    }

    private Configuration extend(Configuration configuration, Configuration configuration2) {
        return configuration2 != null ? configuration2 : new Configuration(configuration);
    }

    private TestResult test(LuaSpec luaSpec, UnluacSpec unluacSpec, String str, Configuration configuration) {
        try {
            LuaC.compile(luaSpec, str, working_dir + compiled);
            try {
                unluacSpec.run(working_dir + compiled, working_dir + decompiled, configuration);
                if (unluacSpec.disassemble) {
                    Main.assemble(working_dir + decompiled, working_dir + recompiled);
                } else {
                    LuaC.compile(luaSpec, working_dir + decompiled, working_dir + recompiled);
                }
                Compare compare = !unluacSpec.disassemble ? new Compare(Compare.Mode.NORMAL) : new Compare(Compare.Mode.FULL);
                String str2 = working_dir + compiled;
                String str3 = working_dir;
                String str4 = recompiled;
                StringBuilder sb = new StringBuilder();
                sb.append(str3);
                sb.append(str4);
                return compare.bytecode_equal(str2, sb.toString()) ? TestResult.OK : TestResult.FAILED;
            } catch (IOException unused) {
                return TestResult.FAILED;
            } catch (RuntimeException e) {
                e.printStackTrace();
                return TestResult.FAILED;
            } catch (AssemblerException e2) {
                e2.printStackTrace();
                return TestResult.FAILED;
            }
        } catch (IOException unused2) {
            return TestResult.SKIPPED;
        }
    }

    private TestResult testc(LuaSpec luaSpec, UnluacSpec unluacSpec, String str, Configuration configuration) {
        try {
            unluacSpec.run(str, working_dir + decompiled, configuration);
            LuaC.compile(luaSpec, working_dir + decompiled, working_dir + recompiled);
            Compare compare = new Compare(Compare.Mode.NORMAL);
            String str2 = working_dir;
            String str3 = recompiled;
            StringBuilder sb = new StringBuilder();
            sb.append(str2);
            sb.append(str3);
            return compare.bytecode_equal(str, sb.toString()) ? TestResult.OK : TestResult.FAILED;
        } catch (IOException unused) {
            return TestResult.FAILED;
        } catch (RuntimeException e) {
            e.printStackTrace();
            return TestResult.FAILED;
        }
    }

    public boolean run(LuaSpec luaSpec, UnluacSpec unluacSpec, TestReport testReport, Configuration configuration) {
        File file = new File(working_dir);
        if (!file.exists()) {
            file.mkdir();
        }
        int i = 0;
        for (TestFile testFile : this.files) {
            if (luaSpec.compatible(testFile)) {
                String str = testFile.name;
                TestResult testResultTest = test(luaSpec, unluacSpec, this.path + str + this.ext, configure(testFile, configuration));
                testReport.result(testName(luaSpec, str), testResultTest);
                int i2 = C00421.$SwitchMap$unluac$test$TestResult[testResultTest.ordinal()];
                if (i2 == 1) {
                    System.out.print(".");
                } else if (i2 != 2) {
                    System.out.print("!");
                    i++;
                } else {
                    System.out.print(",");
                }
            }
        }
        return i == 0;
    }

    public String testName(LuaSpec luaSpec, String str) {
        if (this.name == null) {
            return luaSpec.m14id() + ": " + str;
        }
        return luaSpec.m14id() + ": " + this.name + "/" + str.replace('\\', '/');
    }

    /* JADX WARN: Multi-variable type inference failed */
    public boolean run(LuaSpec luaSpec, UnluacSpec unluacSpec, String str, boolean z, Configuration configuration) {
        String str2;
        TestResult testResultTestc;
        int i;
        int i2;
        File file = new File(working_dir);
        if (!file.exists()) {
            file.mkdir();
        }
        if (str.contains("/")) {
            str2 = str;
        } else {
            str2 = this.path + str + this.ext;
        }
        if (!z) {
            testResultTestc = test(luaSpec, unluacSpec, str2, configuration);
        } else {
            testResultTestc = testc(luaSpec, unluacSpec, str2, configuration);
        }
        int i3 = C00421.$SwitchMap$unluac$test$TestResult[testResultTestc.ordinal()];
        int i4 = 0;
        if (i3 == 1) {
            System.out.println("Passed: ".concat(str));
            i = 1;
            i2 = 0;
        } else if (i3 != 2) {
            System.out.println("Failed: ".concat(str));
            i2 = 0;
            i = 0;
            i4 = 1;
        } else {
            System.out.println("Skipped: ".concat(str));
            i2 = 1;
            i = 0;
        }
        if (i4 == 0 && i2 == 0) {
            System.out.println(luaSpec.getLuaCName() + ": All tests passed!");
        } else {
            System.out.println(luaSpec.getLuaCName() + ": Failed " + i4 + " of " + (i + i4) + " tests, skipped " + i2 + " tests.");
        }
        return i4 ^ 1;
    }
}
