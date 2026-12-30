package unluac.test;

import unluac.Configuration;
import unluac.Main;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class UnluacSpec {
    public boolean disassemble = false;

    public void run(String str, String str2, Configuration configuration) {
        if (this.disassemble) {
            Main.disassemble(str, str2);
        } else {
            Main.decompile(str, str2, configuration);
        }
    }
}
