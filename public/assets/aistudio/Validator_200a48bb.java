package unluac.decompile;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class Validator {

    /* JADX INFO: renamed from: unluac.decompile.Validator$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00191 {
        static final /* synthetic */ int[] $SwitchMap$unluac$decompile$Op;

        static {
            int[] iArr = new int[EnumC0015Op.values().length];
            $SwitchMap$unluac$decompile$Op = iArr;
            try {
                iArr[EnumC0015Op.f22EQ.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$decompile$Op[EnumC0015Op.f24LT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    private Validator() {
    }

    public static void process(Decompiler decompiler) {
        Code code = decompiler.code;
        for (int i = 1; i <= code.length; i++) {
            int i2 = C00191.$SwitchMap$unluac$decompile$Op[code.m11op(i).ordinal()];
        }
    }
}
