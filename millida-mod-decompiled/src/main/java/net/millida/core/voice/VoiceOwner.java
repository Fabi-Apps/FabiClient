/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

public enum VoiceOwner {
    MILLIDA,
    MILLIDA_OVER_SVC,
    SVC;


    public static VoiceOwner of(boolean simpleVoiceChatInstalled, boolean simpleVoiceChatPausable) {
        return simpleVoiceChatInstalled ? SVC : MILLIDA;
    }

    public boolean pausesSimpleVoiceChat(boolean voiceEnabled, String serverAddress) {
        return this == MILLIDA_OVER_SVC && voiceEnabled && serverAddress != null;
    }

    public boolean registersChannels() {
        return this == MILLIDA;
    }
}

