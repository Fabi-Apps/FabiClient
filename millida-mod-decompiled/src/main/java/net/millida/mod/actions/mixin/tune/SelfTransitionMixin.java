/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.actions.mixin.tune;

import java.util.List;
import net.millida.mod.actions.bedrock.EntityBundle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets={"net/millida/mod/actions/bedrock/EntityRuntime$ControllerPlayer"}, remap=false)
public abstract class SelfTransitionMixin {
    @Unique
    private static final boolean ANS_ON = !"false".equalsIgnoreCase(System.getProperty("ans.selfTransitionKeepsEntry", "true"));
    @Unique
    private EntityBundle.State actions$entered;

    @Redirect(method={"enter"}, at=@At(value="INVOKE", target="Lcom/ans/client/bedrock/EntityBundle$State;onEntry()Ljava/util/List;"))
    private List<?> actions$onEntry(EntityBundle.State var1) {
        boolean var2 = ANS_ON && var1 == this.actions$entered;
        this.actions$entered = var1;
        return var2 ? List.of() : var1.onEntry();
    }
}

