package unluac.decompile;

import java.io.BufferedOutputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class FileOutputProvider implements OutputProvider {
    private final String eol = System.lineSeparator();
    private final OutputStream out;

    public FileOutputProvider(FileOutputStream fileOutputStream) {
        this.out = new BufferedOutputStream(fileOutputStream);
    }

    @Override // unluac.decompile.OutputProvider
    public void finish() {
        try {
            this.out.flush();
            this.out.close();
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }

    @Override // unluac.decompile.OutputProvider
    public void print(String str) {
        for (int i = 0; i < str.length(); i++) {
            char cCharAt = str.charAt(i);
            if (cCharAt < 0 || cCharAt > 255) {
                throw new IllegalStateException();
            }
            print((byte) cCharAt);
        }
    }

    @Override // unluac.decompile.OutputProvider
    public void println() {
        print(this.eol);
    }

    @Override // unluac.decompile.OutputProvider
    public void print(byte b) {
        try {
            this.out.write(b);
        } catch (IOException e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
