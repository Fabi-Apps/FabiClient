/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_634
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudSocial;
import net.millida.mod.hud.IrcHooked;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
public abstract class IrcSendMixin
implements IrcHooked {
    @Inject(method={"method_45729"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$ircChat(String message, CallbackInfo info) {
        if (HudSocial.outgoing(message)) {
            info.cancel();
        }
    }

    @Inject(method={"method_45730"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$ircCommand(String command, CallbackInfo info) {
        if (HudSocial.outgoing("/" + command)) {
            info.cancel();
        }
    }
}

