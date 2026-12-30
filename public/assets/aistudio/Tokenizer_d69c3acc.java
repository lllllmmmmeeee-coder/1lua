package unluac.assemble;

import java.io.IOException;
import java.io.InputStream;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Tokenizer {

    /* JADX INFO: renamed from: b */
    private StringBuilder f7b = new StringBuilder();

    /* JADX INFO: renamed from: in */
    private InputStream f8in;

    public Tokenizer(InputStream inputStream) {
        this.f8in = inputStream;
    }

    public String next() throws IOException {
        this.f7b.setLength(0);
        boolean z = false;
        boolean z2 = false;
        boolean z3 = false;
        boolean z4 = false;
        boolean z5 = false;
        while (true) {
            int i = this.f8in.read();
            if (i == -1) {
                break;
            }
            char c = (char) i;
            if (z) {
                if (c == '\\' && !z3) {
                    this.f7b.append(c);
                    z3 = true;
                } else {
                    if (c == '\"' && !z3) {
                        this.f7b.append(c);
                        break;
                    }
                    this.f7b.append(c);
                    z3 = false;
                }
            } else if (z2) {
                if (c == '\n' || c == '\r') {
                    if (z4) {
                        break;
                    }
                    z2 = false;
                }
            } else if (c == ';') {
                z2 = true;
            } else if (!Character.isWhitespace(c)) {
                if ((!z4 || z5) && c == '\"') {
                    z = true;
                } else {
                    z5 = !z4 && c == 'L';
                }
                this.f7b.append(c);
                z4 = true;
            } else if (z4) {
                break;
            }
        }
        if (this.f7b.length() == 0) {
            return null;
        }
        return this.f7b.toString();
    }
}
