/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_243
 *  net.minecraft.class_4224
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.sound.SoundField;
import net.millida.mod.hud.HudAcoustics;
import net.minecraft.class_243;
import net.minecraft.class_4224;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_4224.class})
public abstract class HudAcousticsMixin {
    @Shadow
    @Final
    private int field_18893;
    @Unique
    private SoundField.Voice millida$voice;

    @Inject(method={"method_19641(Lnet/minecraft/class_243;)V"}, at={@At(value="TAIL")}, require=0)
    private void millida$placed(class_243 position, CallbackInfo info) {
        this.millida$voice = HudAcoustics.placed(this.millida$voice, this.field_18893, position.field_1352, position.field_1351, position.field_1350);
    }

    @Inject(method={"method_19658()V"}, at={@At(value="HEAD")}, require=0)
    private void millida$refresh(CallbackInfo info) {
        if (this.millida$voice != null) {
            this.millida$voice = HudAcoustics.refresh(this.millida$voice, this.field_18893);
        }
    }

    @Inject(method={"method_19646()V"}, at={@At(value="HEAD")}, require=0)
    private void millida$closed(CallbackInfo info) {
        if (this.millida$voice != null) {
            HudAcoustics.closed(this.millida$voice);
            this.millida$voice = null;
        }
    }
}

