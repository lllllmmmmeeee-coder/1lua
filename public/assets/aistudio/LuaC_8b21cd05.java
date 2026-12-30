package unluac.test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class LuaC {
    public static void compile(LuaSpec luaSpec, String str, String str2) throws IOException {
        String line;
        String luaCName = luaSpec.getLuaCName();
        String property = System.getProperty(luaCName, luaCName);
        if (System.getProperty("os.name").contains("Windows")) {
            property = property + ".exe";
        }
        String[] args = luaSpec.getArgs();
        String[] strArr = new String[args.length + 4];
        int i = 0;
        strArr[0] = property;
        int length = args.length;
        int i2 = 1;
        while (i < length) {
            strArr[i2] = args[i];
            i++;
            i2++;
        }
        strArr[i2] = "-o";
        strArr[i2 + 1] = str2;
        strArr[i2 + 2] = str;
        ProcessBuilder processBuilder = new ProcessBuilder(strArr);
        processBuilder.directory(null);
        Process processStart = processBuilder.start();
        while (processStart.waitFor() != 0) {
            try {
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(processStart.getErrorStream()));
                do {
                    line = bufferedReader.readLine();
                    if (line != null) {
                        System.err.println(line);
                    }
                } while (line != null);
                throw new IOException("luac failed on file: " + str);
            } catch (InterruptedException unused) {
            }
        }
    }
}
