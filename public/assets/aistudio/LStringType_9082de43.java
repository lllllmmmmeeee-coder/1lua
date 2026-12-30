package unluac.parse;

import unluac.Version;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class LStringType extends BObjectType<LString> {

    /* JADX INFO: renamed from: b */
    protected ThreadLocal<StringBuilder> f73b = new ThreadLocal<StringBuilder>() { // from class: unluac.parse.LStringType.1
        @Override // java.lang.ThreadLocal
        public StringBuilder initialValue() {
            return new StringBuilder();
        }
    };

    /* JADX INFO: renamed from: unluac.parse.LStringType$2 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00352 {
        static final /* synthetic */ int[] $SwitchMap$unluac$Version$StringType;

        static {
            int[] iArr = new int[Version.StringType.values().length];
            $SwitchMap$unluac$Version$StringType = iArr;
            try {
                iArr[Version.StringType.LUA50.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$Version$StringType[Version.StringType.LUA53.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$Version$StringType[Version.StringType.LUA54.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    public static LStringType get(Version.StringType stringType) {
        int i = C00352.$SwitchMap$unluac$Version$StringType[stringType.ordinal()];
        if (i == 1) {
            return new LStringType50();
        }
        if (i == 2) {
            return new LStringType53();
        }
        if (i == 3) {
            return new LStringType54();
        }
        throw new IllegalStateException();
    }
}
