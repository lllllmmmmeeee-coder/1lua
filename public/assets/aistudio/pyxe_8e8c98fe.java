package p000r;

import android.widget.SeekBar;
import android.widget.TextView;
import cn.rjtool.mobile.MainActivity;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public final class pyxe implements SeekBar.OnSeekBarChangeListener {
    public final /* synthetic */ MainActivity krif;
    public final /* synthetic */ TextView qvax;
    public final /* synthetic */ String zemu;

    public pyxe(MainActivity mainActivity, TextView textView, String str) {
        this.krif = mainActivity;
        this.qvax = textView;
        this.zemu = str;
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public final void onProgressChanged(SeekBar seekBar, int i, boolean z) {
        this.qvax.setText(i + "%");
        if (z) {
            this.krif.getSharedPreferences("rjtool_preferences", 0).edit().putInt(this.zemu, i).apply();
        }
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public final void onStartTrackingTouch(SeekBar seekBar) {
    }

    @Override // android.widget.SeekBar.OnSeekBarChangeListener
    public final void onStopTrackingTouch(SeekBar seekBar) {
    }
}
