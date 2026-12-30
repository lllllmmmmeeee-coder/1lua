package unluac.parse;

import unluac.Version;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class LUpvalueType extends BObjectType<LUpvalue> {

    /* JADX INFO: renamed from: unluac.parse.LUpvalueType$1 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00391 {
        static final /* synthetic */ int[] $SwitchMap$unluac$Version$UpvalueType;

        static {
            int[] iArr = new int[Version.UpvalueType.values().length];
            $SwitchMap$unluac$Version$UpvalueType = iArr;
            try {
                iArr[Version.UpvalueType.LUA50.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$Version$UpvalueType[Version.UpvalueType.LUA54.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
        }
    }

    public static LUpvalueType get(Version.UpvalueType upvalueType) {
        int i = C00391.$SwitchMap$unluac$Version$UpvalueType[upvalueType.ordinal()];
        if (i == 1) {
            return new LUpvalueType50();
        }
        if (i == 2) {
            return new LUpvalueType54();
        }
        throw new IllegalStateException();
    }
}
