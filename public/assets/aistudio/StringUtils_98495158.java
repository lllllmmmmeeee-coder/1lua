package unluac.util;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class StringUtils {
    private StringUtils() {
    }

    public static String fromPrintString(String str) {
        if (str.equals("null")) {
            return null;
        }
        if (str.charAt(0) != '\"') {
            throw new IllegalStateException("Bad string ".concat(str));
        }
        if (str.charAt(str.length() - 1) != '\"') {
            throw new IllegalStateException("Bad string ".concat(str));
        }
        StringBuilder sb = new StringBuilder();
        int i = 1;
        while (i < str.length() - 1) {
            int i2 = i + 1;
            char cCharAt = str.charAt(i);
            if (cCharAt == '\\') {
                if (i2 < str.length() - 1) {
                    int i3 = i + 2;
                    char cCharAt2 = str.charAt(i2);
                    if (cCharAt2 == '\"') {
                        sb.append('\"');
                    } else if (cCharAt2 == '\\') {
                        sb.append('\\');
                    } else if (cCharAt2 == 'n') {
                        sb.append('\n');
                    } else if (cCharAt2 == 't') {
                        sb.append('\t');
                    } else if (cCharAt2 == 'r') {
                        sb.append('\r');
                    } else if (cCharAt2 == 'b') {
                        sb.append('\b');
                    } else if (cCharAt2 == 'f') {
                        sb.append('\f');
                    } else if (cCharAt2 == 'v') {
                        sb.append((char) 11);
                    } else if (cCharAt2 == 'a') {
                        sb.append((char) 7);
                    } else if (cCharAt2 == 'x' && i + 3 < str.length() - 1) {
                        i += 4;
                        sb.append((char) Integer.parseInt(str.substring(i3, i), 16));
                    }
                    i = i3;
                }
                return null;
            }
            sb.append(cCharAt);
            i = i2;
        }
        return sb.toString();
    }

    public static String toPrintString(String str) {
        return toPrintString(str, -1);
    }

    public static String toPrintString(String str, int i) {
        if (str == null) {
            return "null";
        }
        if (i < 0) {
            i = str.length();
        }
        int iMin = Math.min(i, str.length());
        StringBuilder sb = new StringBuilder("\"");
        for (int i2 = 0; i2 < iMin; i2++) {
            char cCharAt = str.charAt(i2);
            if (cCharAt == '\"') {
                sb.append("\\\"");
            } else if (cCharAt == '\\') {
                sb.append("\\\\");
            } else if (cCharAt >= ' ' && cCharAt <= '~') {
                sb.append(cCharAt);
            } else if (cCharAt == '\n') {
                sb.append("\\n");
            } else if (cCharAt == '\t') {
                sb.append("\\t");
            } else if (cCharAt == '\r') {
                sb.append("\\r");
            } else if (cCharAt == '\b') {
                sb.append("\\b");
            } else if (cCharAt == '\f') {
                sb.append("\\f");
            } else if (cCharAt == 11) {
                sb.append("\\v");
            } else if (cCharAt == 7) {
                sb.append("\\a");
            } else {
                sb.append(String.format("\\x%02x", Integer.valueOf(cCharAt)));
            }
        }
        sb.append('\"');
        return sb.toString();
    }
}
