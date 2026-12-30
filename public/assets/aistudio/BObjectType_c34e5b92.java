package unluac.parse;

import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Iterator;
import unluac.Version;
import unluac.parse.BObject;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public abstract class BObjectType<T extends BObject> {

    /* JADX INFO: renamed from: unluac.parse.BObjectType$2 */
    /* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
    public static /* synthetic */ class C00302 {
        static final /* synthetic */ int[] $SwitchMap$unluac$Version$ListLengthMode;

        static {
            int[] iArr = new int[Version.ListLengthMode.values().length];
            $SwitchMap$unluac$Version$ListLengthMode = iArr;
            try {
                iArr[Version.ListLengthMode.STRICT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$unluac$Version$ListLengthMode[Version.ListLengthMode.ALLOW_NEGATIVE.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$unluac$Version$ListLengthMode[Version.ListLengthMode.IGNORE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    public abstract T parse(ByteBuffer byteBuffer, BHeader bHeader);

    public final BList<T> parseList(ByteBuffer byteBuffer, BHeader bHeader) {
        return parseList(byteBuffer, bHeader, Version.ListLengthMode.STRICT, null);
    }

    public abstract void write(OutputStream outputStream, BHeader bHeader, T t);

    public final void writeList(OutputStream outputStream, BHeader bHeader, T[] tArr) {
        bHeader.integer.write(outputStream, bHeader, new BInteger(tArr.length));
        for (T t : tArr) {
            write(outputStream, bHeader, t);
        }
    }

    public final BList<T> parseList(ByteBuffer byteBuffer, BHeader bHeader, Version.ListLengthMode listLengthMode) {
        return parseList(byteBuffer, bHeader, listLengthMode, null);
    }

    /* JADX WARN: Code duplicated, block: B:16:0x0033  */
    public final BList<T> parseList(ByteBuffer byteBuffer, BHeader bHeader, Version.ListLengthMode listLengthMode, BInteger bInteger) {
        BInteger bInteger2 = bHeader.integer.parse(byteBuffer, bHeader);
        int i = C00302.$SwitchMap$unluac$Version$ListLengthMode[listLengthMode.ordinal()];
        if (i != 2) {
            if (i != 3) {
                bInteger = bInteger2;
            } else if (bInteger != null) {
                if (bInteger2.signum() == 0) {
                    bInteger = bInteger2;
                }
            } else {
                throw new IllegalStateException();
            }
        } else if (bInteger2.signum() < 0) {
            bInteger = new BInteger(0);
        } else {
            bInteger = bInteger2;
        }
        return parseList(byteBuffer, bHeader, bInteger);
    }

    public final void writeList(OutputStream outputStream, BHeader bHeader, BList<T> bList) {
        bHeader.integer.write(outputStream, bHeader, bList.length);
        Iterator<T> it = bList.iterator();
        while (it.hasNext()) {
            write(outputStream, bHeader, it.next());
        }
    }

    public final BList<T> parseList(final ByteBuffer byteBuffer, final BHeader bHeader, BInteger bInteger) {
        final ArrayList arrayList = new ArrayList();
        bInteger.iterate(new Runnable() { // from class: unluac.parse.BObjectType.1
            @Override // java.lang.Runnable
            public void run() {
                arrayList.add(BObjectType.this.parse(byteBuffer, bHeader));
            }
        });
        return new BList<>(bInteger, arrayList);
    }
}
