/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1113
 *  net.minecraft.class_1140
 *  net.minecraft.class_1140$class_11518
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.client;

import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.sound.SoundMuting;
import net.minecraft.class_1113;
import net.minecraft.class_1140;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_1140.class})
public abstract class SoundEngineMixin {
    @Inject(method={"method_4854(Lnet/minecraft/class_1113;)Lnet/minecraft/class_1140$class_11518;"}, at={@At(value="HEAD")}, cancellable=true)
    private void actions$mutePackReplacedSounds(class_1113 sound, CallbackInfoReturnable<class_1140.class_11518> cir) {
        if (!ActionsSwitch.live()) {
            return;
        }
        try {
            if (SoundMuting.shouldMute(sound)) {
                cir.setReturnValue((class_1140.class_11518)((Object)class_1140.class_11518.field_60956));
            }
        }
        catch (RuntimeException var4) {
            ActionsCommon.LOGGER.debug("[ans] sound filter failed for {}", (Object)sound.method_4775(), (Object)var4);
        }
    }
}

