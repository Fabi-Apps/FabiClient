/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback
 */
package net.millida.mod.voice;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.millida.mod.ui.VoiceHud;
import net.millida.mod.voice.VoiceChannel;

public final class VoiceLoader {
    private VoiceLoader() {
    }

    public static void register() {
        VoiceChannel.register();
        HudRenderCallback.EVENT.register((graphics, tick) -> VoiceHud.render(graphics));
    }
}

