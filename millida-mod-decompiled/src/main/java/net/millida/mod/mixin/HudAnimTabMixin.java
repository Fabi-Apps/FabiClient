/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_266
 *  net.minecraft.class_269
 *  net.minecraft.class_332
 *  net.minecraft.class_355
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.anim.GameMotion;
import net.millida.mod.hud.HudMotion;
import net.minecraft.class_266;
import net.minecraft.class_269;
import net.minecraft.class_332;
import net.minecraft.class_355;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_355.class})
public abstract class HudAnimTabMixin {
    private static final float TOP = 10.0f;
    private static boolean millida$pushed;
    @Shadow
    private boolean field_2158;

    @Inject(method={"method_1921"}, at={@At(value="HEAD")}, require=0)
    private void millida$shown(boolean shown, CallbackInfo info) {
        GameMotion.tabShown(shown, this.field_2158);
    }

    @Inject(method={"method_1919"}, at={@At(value="HEAD")}, require=0)
    private void millida$start(class_332 graphics, int width, class_269 scoreboard, class_266 objective, CallbackInfo info) {
        millida$pushed = HudMotion.pose(graphics, (float)width / 2.0f, 10.0f, GameMotion.tabPose());
    }

    @Inject(method={"method_1919"}, at={@At(value="RETURN")}, require=0)
    private void millida$end(class_332 graphics, int width, class_269 scoreboard, class_266 objective, CallbackInfo info) {
        HudMotion.pop(graphics, millida$pushed);
        millida$pushed = false;
    }
}

