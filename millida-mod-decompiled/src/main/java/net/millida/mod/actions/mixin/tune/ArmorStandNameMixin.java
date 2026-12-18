/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1531
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 *  software.bernie.geckolib.renderer.GeoReplacedEntityRenderer
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.compat.Client;
import net.minecraft.class_1297;
import net.minecraft.class_1531;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;

@Mixin(value={GeoReplacedEntityRenderer.class}, remap=false)
public abstract class ArmorStandNameMixin {
    @Inject(method={"method_3921"}, at={@At(value="HEAD")}, cancellable=true)
    private void actions$armorStandName(class_1297 var1, double var2, CallbackInfoReturnable<Boolean> var4) {
        if (ActionsSwitch.live() && var1 instanceof class_1531) {
            class_1531 var5 = (class_1531)var1;
            if (!var5.method_16914()) {
                var4.setReturnValue((Boolean)((Object)false));
            } else {
                String var6 = var5.method_5797().getString();
                if (!(var6.equalsIgnoreCase("prop") || var6.equalsIgnoreCase("item") || var6.startsWith("\u00a7"))) {
                    class_310 var7 = class_310.method_1551();
                    var4.setReturnValue((Boolean)((Object)(!Client.hudHidden(var7) && var7.method_1561().field_4678 == var5 ? 1 : 0)));
                } else {
                    var4.setReturnValue((Boolean)((Object)false));
                }
            }
        }
    }
}

