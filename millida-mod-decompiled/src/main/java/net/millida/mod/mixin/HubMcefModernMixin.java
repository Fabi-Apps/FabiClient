/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 */
package net.millida.mod.mixin;

import net.millida.core.web.WebIsolation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Pseudo
@Mixin(targets={"net/dimaskama/mcef/impl/MCEFApiImpl"}, remap=false)
public abstract class HubMcefModernMixin {
    @ModifyArg(method={"<init>"}, at=@At(value="INVOKE", target="Lme/friwi/jcefmaven/CefAppBuilder;addJcefArgs([Ljava/lang/String;)V", remap=false), index=0, require=0, remap=false)
    private static String[] millida$keepSameOrigin(String[] args) {
        return WebIsolation.enforce(args);
    }
}

