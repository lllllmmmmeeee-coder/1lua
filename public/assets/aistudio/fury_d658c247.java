package p000r;

import android.view.View;
import cn.rjtool.mobile.MainActivity;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final /* synthetic */ class fury implements View.OnClickListener {
    public final /* synthetic */ int krif;
    public final /* synthetic */ int qvax;
    public final /* synthetic */ MainActivity zemu;

    public /* synthetic */ fury(MainActivity mainActivity, int i, int i2) {
        this.qvax = i2;
        this.zemu = mainActivity;
        this.krif = i;
    }

    @Override // android.view.View.OnClickListener
    public final void onClick(View view) {
        int i;
        switch (this.qvax) {
            case Expression.ASSOCIATIVITY_NONE /* 0 */:
                MainActivity mainActivity = this.zemu;
                int i2 = this.krif;
                MainActivity mainActivity2 = MainActivity.vorn;
                if (i2 == 0) {
                    i = 0;
                } else {
                    i = i2 == 1 ? 60 : 100;
                }
                int i3 = i2 != 2 ? 0 : 100;
                boolean z = i2 >= 1;
                boolean z2 = i2 >= 2;
                mainActivity.getSharedPreferences("rjtool_preferences", 0).edit().putInt("lua_first_layer_strength", i).putInt("lua_string_strength", i).putInt("lua_decoy_padding", i3).putBoolean("lua_payload_protection", z2).putBoolean("lua_control_flow_traps", z).putBoolean("lua_protected_jumps", z2).apply();
                mainActivity.bexu();
                break;
            default:
                MainActivity mainActivity3 = this.zemu;
                int i4 = this.krif;
                MainActivity mainActivity4 = MainActivity.vorn;
                mainActivity3.tyqa(i4);
                break;
        }
    }
}
