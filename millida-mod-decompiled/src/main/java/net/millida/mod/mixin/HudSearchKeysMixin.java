/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11905
 *  net.minecraft.class_11908
 *  net.minecraft.class_309
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.ui.HudSlotLook;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_309.class})
public abstract class HudSearchKeysMixin {
    private static final int RELEASE = 0;

    @Inject(method={"method_1466"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$key(long window, int action, class_11908 event, CallbackInfo info) {
        if (action != 0 && HudSlotLook.key(event.comp_4795(), event.comp_4797())) {
            info.cancel();
        }
    }

    @Inject(method={"method_1457"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$char(long window, class_11905 event, CallbackInfo info) {
        if (HudSlotLook.typed(event.comp_4793())) {
            info.cancel();
        }
    }
}

