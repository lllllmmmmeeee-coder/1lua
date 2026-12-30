package p000r;

import android.view.View;
import cn.rjtool.mobile.MainActivity;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class kevo implements View.OnClickListener {
    public final /* synthetic */ String krif;
    public final /* synthetic */ int qvax;
    public final /* synthetic */ MainActivity zemu;

    public /* synthetic */ kevo(MainActivity mainActivity, String str, int i) {
        this.qvax = i;
        this.zemu = mainActivity;
        this.krif = str;
    }

    @Override // android.view.View.OnClickListener
    public final void onClick(View view) {
        switch (this.qvax) {
            case Expression.ASSOCIATIVITY_NONE /* 0 */:
                MainActivity mainActivity = this.zemu;
                String str = this.krif;
                MainActivity mainActivity2 = MainActivity.vorn;
                mainActivity.getSharedPreferences("rjtool_preferences", 0).edit().putString("lua_sort_order", str).apply();
                mainActivity.cylo();
                break;
            default:
                MainActivity mainActivity3 = this.zemu;
                String str2 = this.krif;
                MainActivity mainActivity4 = MainActivity.vorn;
                mainActivity3.getSharedPreferences("rjtool_preferences", 0).edit().putString("language_mode", str2).apply();
                mainActivity3.cylo();
                break;
        }
    }
}
