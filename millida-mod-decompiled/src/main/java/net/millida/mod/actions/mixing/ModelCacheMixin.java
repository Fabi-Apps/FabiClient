/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  software.bernie.geckolib.cache.BakedModelCache
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 */
package net.millida.mod.actions.mixing;

import java.util.Map;
import net.millida.mod.actions.compat.Geo;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.cache.BakedModelCache;
import software.bernie.geckolib.cache.model.BakedGeoModel;

@Mixin(value={BakedModelCache.class}, remap=false)
public abstract class ModelCacheMixin {
    @Shadow
    public abstract Map<class_2960, BakedGeoModel> cache();

    @Inject(method={"getModel"}, at={@At(value="HEAD")}, cancellable=true)
    private void actions$missingPackModel(class_2960 file, CallbackInfoReturnable<BakedGeoModel> cir) {
        if ("ans".equals(file.method_12836()) && !this.cache().containsKey(file)) {
            cir.setReturnValue((BakedGeoModel)((Object)Geo.MISSING));
        }
    }
}

