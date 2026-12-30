package unluac.decompile;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Output {
    private int indentationLevel;
    private OutputProvider out;
    private boolean paragraph;
    private int position;
    private boolean start;

    public Output() {
        this(new OutputProvider() { // from class: unluac.decompile.Output.1
            @Override // unluac.decompile.OutputProvider
            public void finish() {
                System.out.flush();
            }

            @Override // unluac.decompile.OutputProvider
            public void print(String str) {
                System.out.print(str);
            }

            @Override // unluac.decompile.OutputProvider
            public void println() {
                System.out.println();
            }

            @Override // unluac.decompile.OutputProvider
            public void print(byte b) {
                System.out.write(b);
            }
        });
    }

    private void start() {
        if (this.position == 0) {
            for (int i = this.indentationLevel; i != 0; i--) {
                this.out.print(" ");
                this.position++;
            }
            if (this.paragraph && !this.start) {
                this.paragraph = false;
                this.out.println();
                this.position = 0;
                start();
            }
        }
        this.start = false;
    }

    public void dedent() {
        this.paragraph = false;
        this.indentationLevel -= 2;
    }

    public void finish() {
        this.out.finish();
    }

    public int getIndentationLevel() {
        return this.indentationLevel;
    }

    public int getPosition() {
        return this.position;
    }

    public void indent() {
        this.start = true;
        this.indentationLevel += 2;
    }

    public void paragraph() {
        this.paragraph = true;
    }

    public void print(String str) {
        start();
        for (int i = 0; i < str.length(); i++) {
            this.out.print((byte) str.charAt(i));
        }
        this.position = str.length() + this.position;
    }

    public void println() {
        start();
        this.out.println();
        this.position = 0;
    }

    public void setIndentationLevel(int i) {
        this.indentationLevel = i;
    }

    public Output(OutputProvider outputProvider) {
        this.indentationLevel = 0;
        this.position = 0;
        this.start = true;
        this.paragraph = false;
        this.out = outputProvider;
    }

    public void println(String str) {
        print(str);
        println();
    }

    public void print(byte b) {
        start();
        this.out.print(b);
        this.position++;
    }
}
