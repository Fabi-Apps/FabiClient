/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10799
 *  net.minecraft.class_11659$class_11660
 *  net.minecraft.class_11785
 *  net.minecraft.class_1921
 *  net.minecraft.class_4587
 *  net.minecraft.class_4588
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.bedrock.RenderKind;
import net.millida.mod.actions.render.LayerSubmitter;
import net.millida.mod.actions.tune.FlatLightConsumer;
import net.millida.mod.actions.tune.PassKind;
import net.minecraft.class_10799;
import net.minecraft.class_11659;
import net.minecraft.class_11785;
import net.minecraft.class_1921;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={LayerSubmitter.class}, remap=false)
public abstract class EmissiveFlatMixin {
    @Unique
    private static final boolean ANS_ON = !"false".equals(System.getProperty("ans.flatEmissive", "true"));
    @Unique
    private static final boolean ANS_GLASS = !"false".equals(System.getProperty("ans.flatGlass", "true"));

    @Redirect(method={"submitPass(Lsoftware/bernie/geckolib/renderer/base/RenderPassInfo;Lnet/minecraft/class_11785;Lnet/millida/mod/actions/bedrock/FrameResult;Lnet/millida/mod/actions/bedrock/RenderLayer;Lsoftware/bernie/geckolib/cache/model/BakedGeoModel;Lnet/millida/mod/actions/render/LayerSubmitter$Pass;Lnet/millida/mod/actions/bedrock/RenderKind;Lnet/minecraft/class_2960;ZIIIZLnet/millida/mod/actions/render/LayerSubmitter$ModelDrawer;)V"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_11785;method_73483(Lnet/minecraft/class_4587;Lnet/minecraft/class_1921;Lnet/minecraft/class_11659$class_11660;)V"), require=0)
    private static void actions$flat(class_11785 var0, class_4587 var1, class_1921 var2, class_11659.class_11660 var3) {
        boolean var4 = ANS_GLASS && PassKind.last == RenderKind.TRANSLUCENT_CULL;
        PassKind.last = null;
        if (!(ANS_ON && EmissiveFlatMixin.actions$emissive(var2) || var4)) {
            var0.method_73483(var1, var2, var3);
        } else {
            var0.method_73483(var1, var2, (var1x, var2x) -> var3.render(var1x, (class_4588)new FlatLightConsumer(var2x)));
        }
    }

    @Unique
    private static boolean actions$emissive(class_1921 var0) {
        if (var0.method_73243() == class_10799.field_56907) {
            return true;
        }
        String var1 = var0.toString();
        return var1 != null && var1.contains("translucent_emissive");
    }
}

