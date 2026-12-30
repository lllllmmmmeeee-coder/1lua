package unluac;

import java.io.FileOutputStream;
import java.io.IOException;
import unluac.decompile.FileOutputProvider;
import unluac.decompile.Output;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Configuration {
    public boolean is_standard;
    public boolean luaj;
    public Mode mode;
    public String opmap;
    public String output;
    public boolean rawstring;
    public boolean strict_scope;
    public String typemap;
    public VariableMode variable;

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum Mode {
        DECOMPILE,
        DISASSEMBLE,
        ASSEMBLE,
        REMAP,
        HELP,
        VERSION
    }

    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public enum VariableMode {
        NODEBUG,
        DEFAULT,
        FINDER
    }

    public Configuration() {
        this.is_standard = false;
        this.rawstring = false;
        this.mode = Mode.DECOMPILE;
        this.variable = VariableMode.DEFAULT;
        this.strict_scope = false;
        this.luaj = false;
        this.opmap = null;
        this.output = null;
    }

    public Output getOutput() {
        if (this.output == null) {
            return new Output();
        }
        try {
            return new Output(new FileOutputProvider(new FileOutputStream(this.output)));
        } catch (IOException e) {
            Main.error(e.getMessage(), false);
            return null;
        }
    }

    public Configuration(Configuration configuration) {
        this.is_standard = false;
        this.rawstring = configuration.rawstring;
        this.mode = configuration.mode;
        this.variable = configuration.variable;
        this.strict_scope = configuration.strict_scope;
        this.opmap = configuration.opmap;
        this.output = configuration.output;
    }
}
