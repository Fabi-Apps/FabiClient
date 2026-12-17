/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.voice;

import java.util.List;
import net.millida.core.voice.VoiceHooks;

public final class VoiceChannels {
    private VoiceChannels() {
    }

    public static List<String> outgoing() {
        return VoiceHooks.outgoingChannels();
    }
}

