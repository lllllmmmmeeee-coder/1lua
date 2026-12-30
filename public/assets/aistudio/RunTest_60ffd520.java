package unluac.test;

import unluac.Configuration;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class RunTest {
    public static void main(String[] strArr) {
        LuaSpec luaSpec = new LuaSpec(84);
        UnluacSpec unluacSpec = new UnluacSpec();
        Configuration configuration = new Configuration();
        configuration.strict_scope = true;
        if (TestFiles.suite.run(luaSpec, unluacSpec, strArr[0], false, configuration)) {
            System.exit(0);
        } else {
            System.exit(1);
        }
    }
}
