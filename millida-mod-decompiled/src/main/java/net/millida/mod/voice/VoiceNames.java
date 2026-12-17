/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 */
package net.millida.mod.voice;

import java.util.UUID;
import net.millida.core.voice.VoiceHooks;
import net.millida.mod.compat.Compat;
import net.minecraft.class_2561;

public final class VoiceNames {
    public static final String SPEAKER_FONT_GLYPH = "\ue002";
    public static final String SPEAKER_TEXT_GLYPH = "\u266a";
    public static final char SPEAKER_COLOR = 'f';

    private VoiceNames() {
    }

    public static class_2561 mark(UUID player, class_2561 name) {
        if (name == null || player == null || !VoiceHooks.isSpeaking(player)) {
            return null;
        }
        return Compat.prefixedBy(Compat.badge(SPEAKER_FONT_GLYPH, SPEAKER_TEXT_GLYPH, 'f'), name);
    }
}

