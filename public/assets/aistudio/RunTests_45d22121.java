package unluac.test;

import unluac.Configuration;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class RunTests {
    public static void main(String[] strArr) {
        TestReport testReport = new TestReport();
        Configuration configuration = new Configuration();
        configuration.strict_scope = true;
        LuaSpec[] luaSpecArr = {new LuaSpec(80), new LuaSpec(81), new LuaSpec(81, 4), new LuaSpec(82), new LuaSpec(83), new LuaSpec(84)};
        boolean zRun = true;
        for (int i = 0; i < 6; i++) {
            LuaSpec luaSpec = luaSpecArr[i];
            UnluacSpec unluacSpec = new UnluacSpec();
            System.out.print(luaSpec.m14id());
            zRun &= TestFiles.suite.run(luaSpec, unluacSpec, testReport, configuration);
            System.out.println();
        }
        testReport.report(System.out);
        if (zRun) {
            System.exit(0);
        } else {
            System.exit(1);
        }
    }
}
