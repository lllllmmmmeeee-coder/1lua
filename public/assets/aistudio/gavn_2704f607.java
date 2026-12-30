package p000r;

import cn.rjtool.mobile.MainActivity;
import java.io.File;
import java.util.Comparator;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class gavn implements Comparator {
    @Override // java.util.Comparator
    public final int compare(Object obj, Object obj2) {
        MainActivity mainActivity = MainActivity.vorn;
        return ((File) obj).getName().compareToIgnoreCase(((File) obj2).getName());
    }
}
