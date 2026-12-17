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
 *  net.minecraft.class_1802
 *  net.minecraft.class_1937
 *  net.minecraft.class_811
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudSkinTotem;
import net.millida.mod.hud.HudSkinTotemDraw;
import net.millida.mod.hud.HudSkinTotemModel;
import net.millida.mod.mixin.HudSkinTotemStateMixin;
import net.minecraft.class_10442;
import net.minecraft.class_10444;
import net.minecraft.class_10515;
import net.minecraft.class_11566;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1937;
import net.minecraft.class_811;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_10442.class})
public abstract class HudSkinTotemMixin {
    @Inject(method={"method_65596"}, at={@At(value="TAIL")}, require=0)
    private void millida$skinTotem(class_10444 state, class_1799 stack, class_811 context, class_1937 level, class_11566 owner, int seed, CallbackInfo info) {
        HudSkinTotem.seen();
        if (stack.method_7909() != class_1802.field_8288 || !HudSkinTotem.wanted()) {
            return;
        }
        HudSkinTotemStateMixin layers = (HudSkinTotemStateMixin)state;
        if (layers.millida$activeLayerCount() != 1) {
            return;
        }
        HudSkinTotemDraw.Picture picture = HudSkinTotemDraw.choose();
        if (picture == null) {
            return;
        }
        class_10444.class_10446 layer = layers.millida$layers()[0];
        layer.method_65617((class_10515)HudSkinTotemModel.INSTANCE, (Object)picture);
        layer.method_67996(picture.solid);
        state.method_70946((Object)picture);
    }
}

