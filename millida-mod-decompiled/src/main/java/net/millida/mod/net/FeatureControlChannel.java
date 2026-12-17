/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
 *  net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry
 *  net.minecraft.class_310
 *  net.minecraft.class_8710
 */
package net.millida.mod.net;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.millida.core.hud.FeatureControl;
import net.millida.core.hud.HudHooks;
import net.millida.mod.net.FeatureControlPayload;
import net.minecraft.class_310;
import net.minecraft.class_8710;

public final class FeatureControlChannel
implements FeatureControl.Link {
    private FeatureControlChannel() {
    }

    public static void register() {
        try {
            PayloadTypeRegistry.playS2C().register(FeatureControlPayload.ID, FeatureControlPayload.CODEC);
            PayloadTypeRegistry.playC2S().register(FeatureControlPayload.ID, FeatureControlPayload.CODEC);
        }
        catch (RuntimeException alreadyTaken) {
            return;
        }
        ClientPlayNetworking.registerGlobalReceiver(FeatureControlPayload.ID, (payload, context) -> HudHooks.featureControlReceived(payload.body()));
        HudHooks.featureControl(new FeatureControlChannel());
    }

    @Override
    public Object connection() {
        return class_310.method_1551().method_1562();
    }

    @Override
    public boolean ready() {
        return true;
    }

    @Override
    public void send(byte[] body) {
        ClientPlayNetworking.send((class_8710)new FeatureControlPayload(body));
    }
}

