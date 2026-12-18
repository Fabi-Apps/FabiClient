/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1664
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 *  net.minecraft.class_742
 *  net.minecraft.class_8685
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 */
package net.millida.mod.actions.mixin.viewmodel;

import java.util.ArrayList;
import java.util.List;
import net.millida.mod.actions.attachable.Attachables;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1664;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_742;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;
import net.millida.mod.actions.attachable.Attachables.Frame;

@Mixin(value={Attachables.class}, remap=false)
public abstract class ElytraCapeMixin {
    @Inject(method={"tick"}, at={@At(value="RETURN")}, cancellable=true)
    private static void ansViewmodel$capeOnElytra(class_1309 var0, class_1304 var1, class_1799 var2, float var3, GeoRenderState var4, boolean var5, CallbackInfoReturnable<Attachables.Frame> var6) {
        class_742 var8;
        class_2960 var9;
        Attachables.Frame var7 = (Attachables.Frame)var6.getReturnValue();
        if (var7 != null && var1 == class_1304.field_6174 && var0 instanceof class_742 && (var9 = ElytraCapeMixin.capeTexture(var8 = (class_742)var0)) != null) {
            FrameResult var10 = var7.frame();
            ArrayList<RenderLayer> var11 = null;
            for (int var12 = 0; var12 < var10.layers().size(); ++var12) {
                RenderLayer var13 = var10.layers().get(var12);
                String var14 = var13.texture().method_12832();
                if (!var14.endsWith("models_armor_elytra.png") && !var14.endsWith("equipment/wings/elytra.png")) continue;
                if (var11 == null) {
                    var11 = new ArrayList<RenderLayer>(var10.layers());
                }
                var11.set(var12, new RenderLayer(var13.model(), var9, var13.materials(), var13.visibility(), var13.tint(), var13.hurtOverlay(), var13.ignoreLighting(), var13.uvOffsetU(), var13.uvOffsetV(), var13.changeColor(), var13.overlay(), var13.uvScaleU(), var13.uvScaleV()));
            }
            if (var11 != null) {
                FrameResult var15 = new FrameResult(var10.pose(), List.copyOf(var11), var10.scaleX(), var10.scaleY(), var10.scaleZ());
                var6.setReturnValue((Frame)((Object)new Attachables.Frame(var7.slot(), var7.javaSlot(), var7.bundle(), var7.runtime(), var15, var7.bindings())));
            }
        }
    }

    private static class_2960 capeTexture(class_742 var0) {
        class_8685 var1 = var0.method_52814();
        if (var1.comp_1628() != null) {
            return var1.comp_1628().comp_3627();
        }
        return var1.comp_1627() != null && var0.method_74091(class_1664.field_7559) ? var1.comp_1627().comp_3627() : null;
    }
}

