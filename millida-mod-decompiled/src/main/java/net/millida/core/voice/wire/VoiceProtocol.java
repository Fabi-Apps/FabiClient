/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.wire;

import net.millida.core.voice.wire.VoiceCipher;

public enum VoiceProtocol {
    V17(17, 16, false, false),
    V18(18, 16, false, true),
    V19(19, 32, true, true),
    V20(20, 16, true, true);

    private final int compatibility;
    private final int secretBytes;
    private final boolean gcm;
    private final boolean soundChannel;

    private VoiceProtocol(int compatibility, int secretBytes, boolean gcm, boolean soundChannel) {
        this.compatibility = compatibility;
        this.secretBytes = secretBytes;
        this.gcm = gcm;
        this.soundChannel = soundChannel;
    }

    public int compatibility() {
        return this.compatibility;
    }

    public int secretBytes() {
        return this.secretBytes;
    }

    public boolean gcm() {
        return this.gcm;
    }

    public boolean soundChannel() {
        return this.soundChannel;
    }

    public boolean groupHiddenFlag() {
        return this.compatibility >= 18;
    }

    public VoiceCipher cipher(byte[] secret) {
        return this.gcm ? VoiceCipher.gcm(secret) : VoiceCipher.cbc(secret);
    }

    public static VoiceProtocol of(int compatibility) {
        for (VoiceProtocol protocol : VoiceProtocol.values()) {
            if (protocol.compatibility != compatibility) continue;
            return protocol;
        }
        return null;
    }
}

