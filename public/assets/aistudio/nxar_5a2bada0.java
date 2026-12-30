package p000r;

import android.content.SharedPreferences;
import android.widget.CompoundButton;
import cn.rjtool.mobile.MainActivity;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class nxar implements CompoundButton.OnCheckedChangeListener {
    public final /* synthetic */ int qvax;
    public final /* synthetic */ Object zemu;

    public /* synthetic */ nxar(int i, Object obj) {
        this.qvax = i;
        this.zemu = obj;
    }

    @Override // android.widget.CompoundButton.OnCheckedChangeListener
    public final void onCheckedChanged(CompoundButton compoundButton, boolean z) {
        switch (this.qvax) {
            case Expression.ASSOCIATIVITY_NONE /* 0 */:
                SharedPreferences sharedPreferences = (SharedPreferences) this.zemu;
                MainActivity mainActivity = MainActivity.vorn;
                sharedPreferences.edit().putBoolean("pak_lua_only", z).apply();
                break;
            case 1:
                SharedPreferences sharedPreferences2 = (SharedPreferences) this.zemu;
                MainActivity mainActivity2 = MainActivity.vorn;
                sharedPreferences2.edit().putBoolean("pak_decompile_lua", z).apply();
                break;
            default:
                MainActivity mainActivity3 = (MainActivity) this.zemu;
                MainActivity mainActivity4 = MainActivity.vorn;
                mainActivity3.getSharedPreferences("rjtool_preferences", 0).edit().putBoolean("lua_decompile_tolerant", z).apply();
                break;
        }
    }
}
