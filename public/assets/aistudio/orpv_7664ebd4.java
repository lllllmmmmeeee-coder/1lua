package p000r;

import android.widget.TextView;
import cn.rjtool.mobile.MainActivity;
import unluac.decompile.expression.Expression;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final class orpv implements Runnable {
    public final /* synthetic */ int qvax;
    public final /* synthetic */ MainActivity zemu;

    public /* synthetic */ orpv(MainActivity mainActivity, int i) {
        this.qvax = i;
        this.zemu = mainActivity;
    }

    @Override // java.lang.Runnable
    public final void run() {
        switch (this.qvax) {
            case Expression.ASSOCIATIVITY_NONE /* 0 */:
                MainActivity mainActivity = this.zemu;
                TextView textView = mainActivity.hirq;
                if (textView != null) {
                    textView.setText(mainActivity.mxel());
                    mainActivity.juxa.postDelayed(this, 1000L);
                    break;
                }
                break;
            default:
                if (this.zemu.pluq && !this.zemu.isFinishing()) {
                    if (!this.zemu.lexa()) {
                        this.zemu.pluq = false;
                        MainActivity mainActivity2 = this.zemu;
                        mainActivity2.zova(mainActivity2.jexa("安装包完整性校验失败", "Package integrity check failed"));
                    } else {
                        this.zemu.brum(false);
                        this.zemu.juxa.postDelayed(this, 21600000L);
                    }
                    break;
                }
                break;
        }
    }
}
