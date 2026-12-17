/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_329
 *  net.minecraft.class_332
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudOverlayPose;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_329.class})
public abstract class HudOverlayMoveMixin {
    private static boolean millida$title;
    private static boolean millida$actionBar;
    private static boolean millida$boss;

    @Inject(method={"method_55801"}, at={@At(value="HEAD")})
    private void millida$titleStart(class_332 graphics, class_9779 delta, CallbackInfo info) {
        millida$title = HudOverlayPose.push(graphics, "titles");
    }

    @Inject(method={"method_55801"}, at={@At(value="RETURN")})
    private void millida$titleEnd(class_332 graphics, class_9779 delta, CallbackInfo info) {
        HudOverlayPose.pop(graphics, millida$title);
        millida$title = false;
    }

    @Inject(method={"method_55800"}, at={@At(value="HEAD")})
    private void millida$actionBarStart(class_332 graphics, class_9779 delta, CallbackInfo info) {
        millida$actionBar = HudOverlayPose.push(graphics, "action_bar");
    }

    @Inject(method={"method_55800"}, at={@At(value="RETURN")})
    private void millida$actionBarEnd(class_332 graphics, class_9779 delta, CallbackInfo info) {
        HudOverlayPose.pop(graphics, millida$actionBar);
        millida$actionBar = false;
    }

    @Inject(method={"method_70837"}, at={@At(value="HEAD")})
    private void millida$bossStart(class_332 graphics, class_9779 delta, CallbackInfo info) {
        millida$boss = HudOverlayPose.push(graphics, "boss_bar");
    }

    @Inject(method={"method_70837"}, at={@At(value="RETURN")})
    private void millida$bossEnd(class_332 graphics, class_9779 delta, CallbackInfo info) {
        HudOverlayPose.pop(graphics, millida$boss);
        millida$boss = false;
    }
}

