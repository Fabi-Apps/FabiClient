/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_5195
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.ui.MenuMusic;
import net.minecraft.class_310;
import net.minecraft.class_5195;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_310.class})
public abstract class MenuMusicMixin {
    @Inject(method={"method_1544"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$menuMusic(CallbackInfoReturnable<class_5195> info) {
        class_5195 next = MenuMusic.situational((class_310)(Object)this, (class_5195)info.getReturnValue());
        if (next != info.getReturnValue()) {
            info.setReturnValue((class_5195)((Object)next));
        }
    }

    @Inject(method={"method_75759"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$menuVolume(CallbackInfoReturnable<Float> info) {
        float volume = MenuMusic.volume((class_310)(Object)this);
        if (!Float.isNaN(volume)) {
            info.setReturnValue((Float)((Object)Float.valueOf(volume)));
        }
    }
}

