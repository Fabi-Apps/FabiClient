/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_4184
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudFreeLook;
import net.minecraft.class_1297;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={class_4184.class}, priority=500)
public abstract class HudFreeCameraMixin {
    @Redirect(method={"method_19321", "alignWithEntity"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_1297;method_5705(F)F"), require=0)
    private float millida$yaw(class_1297 entity, float partial) {
        return HudFreeLook.yaw(entity, partial);
    }

    @Redirect(method={"method_19321", "alignWithEntity"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_1297;method_5695(F)F"), require=0)
    private float millida$pitch(class_1297 entity, float partial) {
        return HudFreeLook.pitch(entity, partial);
    }
}

