/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonObject
 *  com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod
 *  com.llamalad7.mixinextras.injector.wrapoperation.Operation
 *  net.minecraft.class_2960
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  software.bernie.geckolib.cache.GeckoLibResources
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.loading.object.BakedAnimations
 */
package net.millida.mod.actions.mixing;

import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.gecko.ActionsGeckoLoader;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.cache.GeckoLibResources;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.loading.object.BakedAnimations;

@Mixin(value={GeckoLibResources.class}, remap=false)
public abstract class GeckoResourcesMixin {
    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @WrapMethod(method={"bakeAnimations"})
    private static BakedAnimations actions$packMolang(class_2960 path, JsonObject json, Operation<BakedAnimations> original) {
        ActionsGeckoLoader.begin("ans".equals(path.method_12836()));
        try {
            BakedAnimations bakedAnimations = (BakedAnimations)original.call(new Object[]{path, json});
            return bakedAnimations;
        }
        finally {
            ActionsGeckoLoader.end();
        }
    }

    @Inject(method={"bakeModel"}, at={@At(value="RETURN")})
    private static void actions$locators(class_2960 path, JsonObject json, CallbackInfoReturnable<BakedGeoModel> cir) {
        if ("ans".equals(path.method_12836())) {
            Geo.capture((BakedGeoModel)cir.getReturnValue(), json);
        }
    }
}

