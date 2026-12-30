package unluac.test;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class TestReport {
    private int passed = 0;
    private int failed = 0;
    private int skipped = 0;
    private List<String> failedTests = new ArrayList();
    private List<String> skippedTests = new ArrayList();

    /* JADX INFO: renamed from: unluac.test.TestReport$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00411 {
        static final /* synthetic */ int[] $SwitchMap$unluac$test$TestResult;

        static {
            int[] iArr = new int[TestResult.values().length];
            $SwitchMap$unluac$test$TestResult = iArr;
            try {
                iArr[TestResult.OK.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$test$TestResult[TestResult.FAILED.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$test$TestResult[TestResult.SKIPPED.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    public void report(PrintStream printStream) {
        if (this.failed == 0 && this.skipped == 0) {
            printStream.println("All tests passed!");
            return;
        }
        Iterator<String> it = this.failedTests.iterator();
        while (it.hasNext()) {
            printStream.println("Failed: " + it.next());
        }
        Iterator<String> it2 = this.skippedTests.iterator();
        while (it2.hasNext()) {
            printStream.println("Skipped: " + it2.next());
        }
        int i = this.failed;
        printStream.println("Failed " + i + " of " + (this.passed + i) + " tests, skipped " + this.skipped + " tests.");
    }

    public void result(String str, TestResult testResult) {
        int i = C00411.$SwitchMap$unluac$test$TestResult[testResult.ordinal()];
        if (i == 1) {
            this.passed++;
            return;
        }
        if (i == 2) {
            this.failedTests.add(str);
            this.failed++;
        } else {
            if (i != 3) {
                throw new IllegalStateException();
            }
            this.skippedTests.add(str);
            this.skipped++;
        }
    }
}
