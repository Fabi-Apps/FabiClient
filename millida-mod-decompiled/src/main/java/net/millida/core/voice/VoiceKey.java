/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

public final class VoiceKey {
    private boolean down;

    public static boolean polled(boolean simpleVoiceChatPaused, String keyType, int code) {
        return simpleVoiceChatPaused && code >= 0 && ("KEYSYM".equals(keyType) || "KEYBOARD".equals(keyType));
    }

    public static boolean held(boolean mappedDown, boolean polled, boolean physicallyDown) {
        return mappedDown || polled && physicallyDown;
    }

    public int presses(int clicks, boolean polled, boolean physicallyDown, boolean blocked) {
        boolean was = this.down;
        boolean bl = this.down = polled && physicallyDown;
        if (!polled) {
            return clicks;
        }
        return this.down && !was && !blocked ? 1 : 0;
    }
}

