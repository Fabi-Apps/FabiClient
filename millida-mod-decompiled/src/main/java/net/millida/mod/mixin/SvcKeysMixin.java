/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.voice.VoiceHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets={"de/maxhenkel/voicechat/voice/client/KeyEvents"}, remap=false)
public abstract class SvcKeysMixin {
    @Inject(method={"handleKeybinds"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$pauseKeys(CallbackInfo ci) {
        if (VoiceHooks.simpleVoiceChatPaused()) {
            ci.cancel();
        }
    }
}

