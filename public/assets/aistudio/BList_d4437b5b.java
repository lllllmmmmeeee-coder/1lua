package unluac.parse;

import java.util.Iterator;
import java.util.List;
import unluac.parse.BObject;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class BList<T extends BObject> extends BObject {
    public final BInteger length;
    private final List<T> values;

    public BList(BInteger bInteger, List<T> list) {
        this.length = bInteger;
        this.values = list;
    }

    public T[] asArray(final T[] tArr) {
        this.length.iterate(new Runnable() { // from class: unluac.parse.BList.1

            /* JADX INFO: renamed from: i */
            private int f71i = 0;

            @Override // java.lang.Runnable
            public void run() {
                tArr[this.f71i] = (BObject) BList.this.values.get(this.f71i);
                this.f71i++;
            }
        });
        return tArr;
    }

    public T get(int i) {
        return this.values.get(i);
    }

    public Iterator<T> iterator() {
        return this.values.iterator();
    }
}
