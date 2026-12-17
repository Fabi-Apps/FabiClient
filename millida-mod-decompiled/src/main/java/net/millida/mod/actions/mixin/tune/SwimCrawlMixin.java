/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_3486
 *  net.minecraft.class_4050
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.tune.WaterNear;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_3486;
import net.minecraft.class_4050;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net/millida/mod/actions/molang/BedrockQueries"}, remap=false)
public abstract class SwimCrawlMixin {
    @Unique
    private static final boolean ANS_BEDROCK = !"false".equalsIgnoreCase(System.getProperty("ans.bedrockInWater", "true"));

    @Inject(method={"movement"}, at={@At(value="TAIL")}, require=0)
    private static void actions$crawl(CallbackInfo var0) {
        if (!"false".equals(System.getProperty("ans.swimSurface", "true"))) {
            MolangQueries.flag("is_crawling", var0x -> var0x.method_18376() == class_4050.field_18079 && !WaterNear.near((class_1297)var0x));
            MolangQueries.actorFlag("is_in_water", var0x -> {
                class_1309 var2;
                boolean var1;
                boolean bl = var1 = var0x instanceof class_1309 && ((var2 = (class_1309)var0x).method_5681() || var2.method_20232());
                return var1 && WaterNear.near(var0x) ? true : var0x.method_5799() && (!ANS_BEDROCK || var0x.method_5861(class_3486.field_15517) >= 0.4);
            });
            MolangQueries.flag("is_gliding", var0x -> var0x.method_6128() && !WaterNear.touching((class_1297)var0x));
        }
    }
}

