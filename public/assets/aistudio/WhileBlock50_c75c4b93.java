package unluac.decompile.block;

import unluac.decompile.CloseType;
import unluac.decompile.condition.Condition;
import unluac.parse.LFunction;

/* JADX INFO: compiled from: r8-map-id-b0685e3b2691e2acc3265fc1ad04a9a29a745bd6c3f514360d0a0a3a7ac2a2ee */
/* JADX INFO: loaded from: classes.dex */
public class WhileBlock50 extends WhileBlock {
    private final int enterTarget;

    public WhileBlock50(LFunction lFunction, Condition condition, int i, int i2, int i3, CloseType closeType, int i4) {
        super(lFunction, condition, i, i2, closeType, i4);
        this.enterTarget = i3;
    }

    @Override // unluac.decompile.block.Block
    public boolean isUnprotected() {
        return false;
    }

    @Override // unluac.decompile.block.Block
    public int scopeEnd() {
        return ((!this.usingClose || this.closeType == CloseType.NONE) ? this.enterTarget : this.closeLine) - 1;
    }
}
