package unluac.test;

import java.io.File;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import p000r.sylk;
import unluac.Configuration;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class RunExtendedTests {
    private static void gatherTests(Path path, Path path2, List<TestFile> list) {
        Iterator it = Files.newDirectoryStream(path2, "*.lua").iterator();
        while (it.hasNext()) {
            String string = path.relativize(sylk.nyxo(it.next())).toString();
            list.add(new TestFile(string.substring(0, string.length() - 4)));
        }
        Iterator it2 = Files.newDirectoryStream(path2).iterator();
        while (it2.hasNext()) {
            Path pathNyxo = sylk.nyxo(it2.next());
            if (Files.isDirectory(pathNyxo, new LinkOption[0])) {
                gatherTests(path, pathNyxo, list);
            }
        }
    }

    public static void main(String[] strArr) {
        Path path = FileSystems.getDefault().getPath(strArr[0], new String[0]);
        TestReport testReport = new TestReport();
        Configuration configuration = new Configuration();
        for (int i = 80; i <= 84; i++) {
            LuaSpec luaSpec = new LuaSpec(i);
            UnluacSpec unluacSpec = new UnluacSpec();
            System.out.println(luaSpec.m14id());
            Iterator it = Files.newDirectoryStream(path).iterator();
            while (it.hasNext()) {
                Path pathNyxo = sylk.nyxo(it.next());
                if (Files.isDirectory(pathNyxo, new LinkOption[0]) && luaSpec.compatible(pathNyxo.getFileName().toString())) {
                    ArrayList arrayList = new ArrayList();
                    gatherTests(pathNyxo, pathNyxo, arrayList);
                    TestSuite testSuite = new TestSuite(pathNyxo.getFileName().toString(), pathNyxo.toString() + File.separator, (TestFile[]) arrayList.toArray(new TestFile[arrayList.size()]));
                    System.out.print("\t" + pathNyxo.getFileName().toString());
                    testSuite.run(luaSpec, unluacSpec, testReport, configuration);
                    System.out.println();
                }
            }
        }
        testReport.report(System.out);
    }
}
