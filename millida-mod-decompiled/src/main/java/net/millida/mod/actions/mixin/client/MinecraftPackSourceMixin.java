/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_3283
 *  net.minecraft.class_3285
 *  net.minecraft.class_542
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.client;

import java.util.LinkedHashSet;
import net.millida.mod.actions.ActionsPackSource;
import net.millida.mod.actions.mixin.client.PackRepositoryAccessor;
import net.minecraft.class_310;
import net.minecraft.class_3283;
import net.minecraft.class_3285;
import net.minecraft.class_542;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_310.class})
public abstract class MinecraftPackSourceMixin {
    @Shadow
    @Final
    private class_3283 field_1715;

    @Inject(method={"<init>"}, at={@At(value="FIELD", target="Lnet/minecraft/class_310;field_1715:Lnet/minecraft/class_3283;", opcode=181, shift=At.Shift.AFTER)})
    private void actions$addPackSource(class_542 gameConfig, CallbackInfo ci) {
        PackRepositoryAccessor repository = (PackRepositoryAccessor)this.field_1715;
        LinkedHashSet<class_3285> sources = new LinkedHashSet<class_3285>(repository.actions$sources());
        sources.add(new ActionsPackSource());
        repository.actions$setSources(sources);
    }
}

