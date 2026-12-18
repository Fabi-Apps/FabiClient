/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_7923
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import java.util.Locale;
import net.millida.mod.actions.attachable.AttachableQueries;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.molang.MolangQueries;
import net.minecraft.class_7923;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={AttachableQueries.class}, remap=false)
public abstract class OwnerIdentifierMixin {
    @Inject(method={"install"}, at={@At(value="TAIL")})
    private static void actions$ownerIdentifier(CallbackInfo var0) {
        MolangQueries.register("is_owner_identifier_any", var0x -> var1 -> {
            String var2;
            String var3 = null;
            if (var1.attachable != null) {
                var2 = var1.attachable.ownerIdentifier();
            } else {
                String string;
                if (var1.actor == null) {
                    return 0.0;
                }
                Object patt0$temp = var1.owner;
                if (patt0$temp instanceof EntityRuntime) {
                    EntityRuntime var4 = (EntityRuntime)patt0$temp;
                    string = "minecraft:" + var4.mobId();
                } else {
                    string = null;
                }
                var2 = string;
                var3 = class_7923.field_41177.method_10221((class_1299<?>)((Object)var1.actor.method_5864())).toString();
                if (var2 == null) {
                    var2 = var3;
                }
            }
            for (String var7 : MolangQueries.strings(var0x, 0, var1)) {
                String var8 = ((String)(var7.contains(":") ? var7 : "minecraft:" + var7)).toLowerCase(Locale.ROOT);
                if (!var8.equals(var2) && !var8.equals(var3)) continue;
                return 1.0;
            }
            return 0.0;
        });
    }
}

