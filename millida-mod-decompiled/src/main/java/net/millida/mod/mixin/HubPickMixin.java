/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_312
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.view.HubMiddle;
import net.millida.mod.hub.HubPick;
import net.minecraft.class_310;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_310.class})
public abstract class HubPickMixin
implements HubPick {
    @Shadow
    @Final
    public class_312 field_1729;
    @Unique
    private boolean millida$replayed;

    @Shadow
    private void method_1511() {
    }

    @Inject(method={"method_1511"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$holdForWheel(CallbackInfo info) {
        if (!this.millida$replayed && HubMiddle.shared().defersPick(this.field_1729.method_35707())) {
            info.cancel();
        }
    }

    @Override
    public void millida$pick() {
        this.millida$replayed = true;
        try {
            this.method_1511();
        }
        finally {
            this.millida$replayed = false;
        }
    }
}

