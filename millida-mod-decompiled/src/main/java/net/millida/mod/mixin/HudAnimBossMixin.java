/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_337
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import java.util.Map;
import net.millida.core.hud.visual.anim.GameMotion;
import net.millida.mod.hud.HudMotion;
import net.minecraft.class_332;
import net.minecraft.class_337;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_337.class})
public abstract class HudAnimBossMixin {
    private static boolean millida$pushed;
    @Shadow
    @Final
    Map<Object, Object> field_2060;

    @Inject(method={"method_1796"}, at={@At(value="HEAD")}, require=0)
    private void millida$start(class_332 graphics, CallbackInfo info) {
        millida$pushed = HudMotion.shift(graphics, 0.0f, GameMotion.bossOffset(this.field_2060.size()));
    }

    @Inject(method={"method_1796"}, at={@At(value="RETURN")}, require=0)
    private void millida$end(class_332 graphics, CallbackInfo info) {
        HudMotion.pop(graphics, millida$pushed);
        millida$pushed = false;
    }
}

