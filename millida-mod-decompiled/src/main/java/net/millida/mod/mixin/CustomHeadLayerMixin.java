/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10042
 *  net.minecraft.class_11659
 *  net.minecraft.class_4587
 *  net.minecraft.class_976
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.cosmetics.ArmorPart;
import net.millida.mod.compat.ArmorCover;
import net.minecraft.class_10017;
import net.minecraft.class_10042;
import net.minecraft.class_11659;
import net.minecraft.class_4587;
import net.minecraft.class_976;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_976.class})
public abstract class CustomHeadLayerMixin {
    @Inject(method={"method_17159"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$hideUnderCosmetic(class_4587 matrices, class_11659 queue, int light, class_10042 state, float limbAngle, float limbDistance, CallbackInfo info) {
        if (ArmorCover.hiddenOn((class_10017)state).contains((Object)ArmorPart.HEAD)) {
            info.cancel();
        }
    }
}

