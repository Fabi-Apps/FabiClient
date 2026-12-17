/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 */
package net.millida.mod.voice;

import net.millida.core.voice.VoiceHooks;
import net.millida.mod.voice.VoiceMc;
import net.minecraft.class_2561;

public final class VoiceChat {
    public static final String NOTICE_KEY = "message.voicechat.incompatible_version";

    private VoiceChat() {
    }

    public static boolean hide(class_2561 message) {
        if (message == null || !VoiceHooks.available()) {
            return false;
        }
        String version = VoiceMc.incompatibleVersion(message);
        return version != null && VoiceHooks.onIncompatibleNotice(version);
    }

    static String argument(Object value) {
        if (value instanceof class_2561) {
            return ((class_2561)value).getString();
        }
        return value == null ? "" : String.valueOf(value);
    }
}

