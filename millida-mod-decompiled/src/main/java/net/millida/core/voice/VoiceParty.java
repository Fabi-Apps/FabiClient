/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import net.millida.core.voice.VoiceSettings;

public final class VoiceParty {
    public static final String ENV = "MILLIDA_PARTY";

    private VoiceParty() {
    }

    public static String valid(String raw) {
        if (raw == null) {
            return null;
        }
        String id = raw.trim();
        return id.matches("[A-Za-z0-9_-]{1,64}") ? id : null;
    }

    public static String fromEnvironment() {
        try {
            return VoiceParty.valid(System.getenv(ENV));
        }
        catch (SecurityException denied) {
            return null;
        }
    }

    public static String room(VoiceSettings settings, String party) {
        return settings.partyChannel() ? VoiceParty.valid(party) : null;
    }
}

