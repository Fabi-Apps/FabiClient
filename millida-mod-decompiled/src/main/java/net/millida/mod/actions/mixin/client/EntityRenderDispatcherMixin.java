/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_742
 *  net.minecraft.class_897
 *  net.minecraft.class_898
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.client;

import java.util.Map;
import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.mob.player.PlayerRenderState;
import net.millida.mod.actions.mob.player.PlayerRendering;
import net.millida.mod.actions.render.EffectsOnlyRuntimes;
import net.minecraft.class_10017;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_742;
import net.minecraft.class_897;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_898.class})
public abstract class EntityRenderDispatcherMixin {
    @Shadow
    private Map<class_1299<?>, class_897<?, ?>> field_4696;

    @Inject(method={"method_3953(Lnet/minecraft/class_1297;)Lnet/minecraft/class_897;"}, at={@At(value="HEAD")}, cancellable=true)
    private void actions$playerRenderer(class_1297 var1, CallbackInfoReturnable<class_897<?, ?>> var2) {
        class_897<?, ?> var4;
        class_742 var3;
        if (!ActionsSwitch.live()) {
            return;
        }
        if (var1 instanceof class_742 && PlayerRendering.replaces(var3 = (class_742)var1) && (var4 = this.field_4696.get(var1.method_5864())) != null) {
            var2.setReturnValue(var4);
        }
    }

    @Inject(method={"method_68832(Lnet/minecraft/class_10017;)Lnet/minecraft/class_897;"}, at={@At(value="HEAD")}, cancellable=true)
    private void actions$playerStateRenderer(class_10017 var1, CallbackInfoReturnable<class_897<?, ?>> var2) {
        class_897<?, ?> var3;
        if (!ActionsSwitch.live()) {
            return;
        }
        if (var1 instanceof PlayerRenderState && (var3 = this.field_4696.get(var1.field_58171)) != null) {
            var2.setReturnValue(var3);
        }
    }

    @Inject(method={"method_72977(Lnet/minecraft/class_1297;F)Lnet/minecraft/class_10017;"}, at={@At(value="HEAD")})
    private void actions$effectsOnly(class_1297 var1, float var2, CallbackInfoReturnable<class_10017> var3) {
        if (!ActionsSwitch.live()) {
            return;
        }
        EffectsOnlyRuntimes.extracted(var1, var2);
    }
}

