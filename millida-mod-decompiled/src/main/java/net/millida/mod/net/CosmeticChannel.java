/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
 *  net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
 */
package net.millida.mod.net;

import java.util.Map;
import java.util.UUID;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.millida.core.cosmetics.CosmeticCodec;
import net.millida.core.cosmetics.CosmeticSet;
import net.millida.core.hud.HudHooks;
import net.millida.mod.Millida;
import net.millida.mod.net.CosmeticPayload;
import net.millida.mod.net.FeatureControlChannel;

public final class CosmeticChannel {
    private CosmeticChannel() {
    }

    public static void register() {
        PayloadTypeRegistry.playS2C().register(CosmeticPayload.ID, CosmeticPayload.CODEC);
        ClientPlayNetworking.registerGlobalReceiver(CosmeticPayload.ID, (payload, context) -> {
            String json = payload.json();
            context.client().execute(() -> CosmeticChannel.accept(json));
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (Millida.started()) {
                Millida.core().channel().connected(ClientPlayNetworking.canSend(CosmeticPayload.ID));
            }
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            if (Millida.started()) {
                Millida.core().channel().connected(false);
                Millida.leftServer();
            }
        });
        FeatureControlChannel.register();
    }

    static void accept(String json) {
        if (!Millida.started() || json == null || json.isBlank()) {
            return;
        }
        Millida.core().channel().connected(true);
        HudHooks.channel(json);
        Map<UUID, CosmeticSet> players = CosmeticCodec.parseEquipped(json);
        for (Map.Entry<UUID, CosmeticSet> entry : players.entrySet()) {
            Millida.core().channel().accept(entry.getKey(), entry.getValue());
            Millida.core().cosmetics().accept(entry.getKey(), entry.getValue());
        }
    }
}

