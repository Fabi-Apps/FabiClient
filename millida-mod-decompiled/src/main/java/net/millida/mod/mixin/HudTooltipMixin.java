/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1657
 *  net.minecraft.class_1792$class_9635
 *  net.minecraft.class_1799
 *  net.minecraft.class_1836
 *  net.minecraft.class_2561
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import java.util.List;
import net.millida.mod.hud.HudTooltips;
import net.minecraft.class_1657;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1836;
import net.minecraft.class_2561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_1799.class})
public abstract class HudTooltipMixin {
    @Inject(method={"method_7950"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$lines(class_1792.class_9635 context, class_1657 player, class_1836 flag, CallbackInfoReturnable<List<class_2561>> info) {
        List lines = (List)info.getReturnValue();
        List<class_2561> grown = HudTooltips.lines((class_1799)(Object)this, lines, flag.method_8035());
        if (grown != lines) {
            info.setReturnValue(grown);
        }
    }
}

