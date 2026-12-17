/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
 *  net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
 *  net.minecraft.class_8710
 *  net.minecraft.class_8710$class_9154
 */
package net.millida.mod.voice;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.millida.core.voice.VoiceHooks;
import net.millida.mod.voice.VoiceChannels;
import net.millida.mod.voice.VoicePayload;
import net.minecraft.class_8710;

public final class VoiceChannel {
    private static final Map<String, class_8710.class_9154<VoicePayload>> OUTGOING = new HashMap<String, class_8710.class_9154<VoicePayload>>();

    private VoiceChannel() {
    }

    public static void register() {
        class_8710.class_9154<VoicePayload> kind;
        for (String channel : VoiceHooks.incomingChannels()) {
            kind = VoicePayload.type(channel);
            try {
                PayloadTypeRegistry.playS2C().register(kind, VoicePayload.codec(kind));
            }
            catch (RuntimeException alreadyTaken) {
                continue;
            }
            ClientPlayNetworking.registerGlobalReceiver(kind, (payload, context) -> {
                byte[] data = payload.data();
                context.client().execute(() -> VoiceHooks.onPluginMessage(channel, data));
            });
        }
        for (String channel : VoiceChannels.outgoing()) {
            kind = VoicePayload.type(channel);
            try {
                PayloadTypeRegistry.playC2S().register(kind, VoicePayload.codec(kind));
            }
            catch (RuntimeException alreadyTaken) {
                continue;
            }
            OUTGOING.put(channel, kind);
        }
    }

    public static boolean canSend(String channel) {
        class_8710.class_9154<VoicePayload> kind = VoiceHooks.overSimpleVoiceChat() ? VoicePayload.type(channel) : OUTGOING.get(channel);
        return kind != null && ClientPlayNetworking.canSend(kind);
    }

    public static void send(String channel, byte[] data) {
        class_8710.class_9154<VoicePayload> kind = OUTGOING.get(channel);
        if (kind != null && ClientPlayNetworking.canSend(kind)) {
            ClientPlayNetworking.send((class_8710)new VoicePayload(kind, data));
        }
    }
}

