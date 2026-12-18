/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.attachable.TrimTextures;
import net.millida.mod.actions.tune.TrimCompat;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={TrimTextures.class}, remap=false)
public abstract class TrimDiagMixin {
    @Unique
    private static final Logger ANS_LOG = LoggerFactory.getLogger((String)"ans_trim");
    @Unique
    private static final boolean ANS_LOGON = Boolean.getBoolean("ans.trimLog");
    @Unique
    private static long actions$last;

    @Inject(method={"texture(Lnet/minecraft/class_1799;Lnet/minecraft/class_1304;Lnet/minecraft/class_2960;)Lnet/minecraft/class_2960;"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private static void actions$texture(class_1799 var0, class_1304 var1, class_2960 var2, CallbackInfoReturnable<class_2960> var3) {
        long var5;
        class_2960 var4 = TrimCompat.texture(var0, var1, var2);
        if (ANS_LOGON && (var5 = System.currentTimeMillis()) - actions$last > 3000L) {
            actions$last = var5;
            ANS_LOG.info("[ans_trim] {} {} -> {}", new Object[]{var0, var1, var4});
        }
        var3.setReturnValue((class_2960)((Object)var4));
    }
}

