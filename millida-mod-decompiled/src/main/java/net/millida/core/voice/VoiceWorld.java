/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import java.net.InetSocketAddress;
import java.util.UUID;

public interface VoiceWorld {
    public UUID localPlayerUuid();

    public String localPlayerName();

    public String serverAddress();

    default public InetSocketAddress connectionAddress() {
        return null;
    }

    public String dimension();

    public double x();

    public double y();

    public double z();

    public float yaw();

    public double[] positionOf(UUID var1);

    public boolean canSend(String var1);

    public void sendPluginMessage(String var1, byte[] var2);

    public boolean joinSession(String var1);

    default public boolean pausesSimpleVoiceChat() {
        return false;
    }

    default public int simpleVoiceChatVersion() {
        return 0;
    }
}

