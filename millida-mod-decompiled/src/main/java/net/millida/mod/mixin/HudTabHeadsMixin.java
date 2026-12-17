/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2535
 *  net.minecraft.class_355
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.ChatHeads;
import net.millida.mod.hud.HudTabFlags;
import net.minecraft.class_2535;
import net.minecraft.class_355;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={class_355.class})
public abstract class HudTabHeadsMixin {
    @Redirect(method={"method_1919", "extractRenderState"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_2535;method_10771()Z"), require=0)
    private boolean millida$encrypted(class_2535 connection) {
        return HudTabFlags.encrypted(connection) || ChatHeads.tabHeads();
    }

    @Redirect(method={"method_1919", "extractRenderState"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_634;onlineMode()Z"), require=0)
    private boolean millida$online(class_634 listener) {
        return HudTabFlags.online(listener) || ChatHeads.tabHeads();
    }
}

