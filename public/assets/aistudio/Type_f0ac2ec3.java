package unluac.decompile;

import java.util.HashMap;
import java.util.Map;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public enum Type {
    NIL("nil"),
    BOOLEAN("boolean"),
    FALSE("false"),
    TRUE("true"),
    NUMBER("number"),
    FLOAT("float"),
    INTEGER("integer"),
    STRING("string"),
    SHORT_STRING("short_string"),
    LONG_STRING("long_string");

    private static Map<String, Type> lookup = null;
    public final String name;

    Type(String str) {
        this.name = str;
    }

    public static Type get(String str) {
        initialize_lookup();
        return lookup.get(str);
    }

    private static void initialize_lookup() {
        if (lookup == null) {
            lookup = new HashMap();
            for (Type type : values()) {
                lookup.put(type.name, type);
            }
        }
    }
}
