/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_124
 *  net.minecraft.class_2561
 *  net.minecraft.class_303
 *  net.minecraft.class_338
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import java.util.List;
import net.millida.core.hud.visual.anim.GameMotion;
import net.millida.mod.hud.ChatShownLines;
import net.millida.mod.hud.HudChatTabs;
import net.millida.mod.hud.HudMotion;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_303;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_338.class})
public abstract class HudAnimChatMixin
implements ChatShownLines {
    private static Object millida$newest;
    @Shadow
    @Final
    private List<Object> field_2064;
    @Shadow
    private int field_2066;

    @Override
    public int millida$shownLines() {
        return Math.max(0, this.field_2064.size() - this.field_2066);
    }

    @Inject(method={"<init>"}, at={@At(value="RETURN")})
    private void millida$tabsAttach(CallbackInfo info) {
        HudChatTabs.attach((class_338)(Object)this);
    }

    @ModifyVariable(method={"method_44811(Lnet/minecraft/class_2561;Lnet/minecraft/class_7469;Lnet/minecraft/class_7591;)V"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private class_2561 millida$tabsArrive(class_2561 message) {
        int count = HudChatTabs.arrive(message);
        return count > 1 ? class_2561.method_43470((String)"").method_10852(message).method_10852((class_2561)class_2561.method_43470((String)(" x" + count)).method_27692(class_124.field_1063)) : message;
    }

    @Inject(method={"method_1815"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$tabsShown(class_303 message, CallbackInfo info) {
        if (HudChatTabs.hidden(message, message.comp_893())) {
            info.cancel();
        }
    }

    @Inject(method={"method_58744"}, at={@At(value="HEAD")}, require=0)
    private void millida$tabsStored(class_303 message, CallbackInfo info) {
        HudChatTabs.stored(message, message.comp_893());
    }

    @Inject(method={"method_1815"}, at={@At(value="HEAD")}, require=0)
    private void millida$before(CallbackInfo info) {
        millida$newest = this.field_2064.isEmpty() ? null : this.field_2064.get(0);
    }

    @Inject(method={"method_1815"}, at={@At(value="RETURN")}, require=0)
    private void millida$after(CallbackInfo info) {
        int added;
        for (added = 0; added < this.field_2064.size() && this.field_2064.get(added) != millida$newest; ++added) {
        }
        millida$newest = null;
        if (this.field_2066 == 0) {
            GameMotion.chatLines(added, HudMotion.chatLine());
        }
    }
}

