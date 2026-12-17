/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10442
 *  net.minecraft.class_10444
 *  net.minecraft.class_10444$class_10446
 *  net.minecraft.class_10515
 *  net.minecraft.class_11566
 *  net.minecraft.class_1799
 *  net.minecraft.class_1937
 *  net.minecraft.class_310
 *  net.minecraft.class_746
 *  net.minecraft.class_811
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudBiteDraw;
import net.millida.mod.hud.HudBiteModel;
import net.millida.mod.mixin.HudSkinTotemStateMixin;
import net.minecraft.class_10442;
import net.minecraft.class_10444;
import net.minecraft.class_10515;
import net.minecraft.class_11566;
import net.minecraft.class_1799;
import net.minecraft.class_1937;
import net.minecraft.class_310;
import net.minecraft.class_746;
import net.minecraft.class_811;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_10442.class})
public abstract class HudBiteMixin {
    @Inject(method={"method_65596"}, at={@At(value="TAIL")}, require=0)
    private void millida$bitten(class_10444 state, class_1799 stack, class_811 context, class_1937 level, class_11566 owner, int seed, CallbackInfo info) {
        if (!context.method_29998()) {
            return;
        }
        class_746 player = class_310.method_1551().field_1724;
        if (player == null || owner != player || !player.method_6115() || !class_1799.method_7984((class_1799)player.method_6030(), (class_1799)stack)) {
            return;
        }
        HudSkinTotemStateMixin layers = (HudSkinTotemStateMixin)state;
        int count = layers.millida$activeLayerCount();
        if (count < 1) {
            return;
        }
        HudBiteDraw.Picture picture = HudBiteDraw.choose(stack);
        if (picture == null) {
            return;
        }
        class_10444.class_10446[] all = layers.millida$layers();
        all[0].method_65617((class_10515)HudBiteModel.INSTANCE, (Object)picture);
        for (int i = 1; i < count; ++i) {
            all[i].method_65612();
        }
        state.method_70946((Object)picture);
    }
}

