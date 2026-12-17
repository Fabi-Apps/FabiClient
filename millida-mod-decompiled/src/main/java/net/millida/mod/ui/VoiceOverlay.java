/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.ui;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoiceState;
import net.millida.mod.ui.Paint;
import net.millida.mod.voice.VoiceText;

public final class VoiceOverlay {
    static final String MIC = "textures/voice/voice_mic.png";
    static final String MIC_MUTED = "textures/voice/voice_mic_muted.png";
    static final String DEAFENED = "textures/voice/voice_deafened.png";
    static final String CONNECTING = "textures/voice/voice_connecting.png";
    static final String FAILED = "textures/voice/voice_failed.png";
    static final int SIZE = 24;
    static final int MARGIN = 4;
    static final long FAILED_SHOWN_MILLIS = 10000L;
    static final int HINT_PAD = 3;
    static final int HINT_LINE = 9;
    static final int HINT_BACK = -1610612736;
    static final int HINT_TEXT = -1183762;
    static final int PARTY_NAMES = 3;
    private static final Map<String, Object> TEXTURES = new HashMap<String, Object>();
    private static VoiceState seen = VoiceState.DISABLED;
    private static long failedSince;

    private VoiceOverlay() {
    }

    public static void draw(Paint paint, int guiWidth, int guiHeight) {
        String icon;
        List<String> party;
        if (!VoiceHooks.available()) {
            return;
        }
        int bottom = guiHeight - 24 - 8;
        if (VoiceHooks.setupHint()) {
            VoiceOverlay.drawHint(paint, VoiceText.setupHint(), bottom);
            bottom -= 19;
        }
        if (!(party = VoiceHooks.partySpeakers()).isEmpty()) {
            VoiceOverlay.drawHint(paint, VoiceText.partySpeaking(party.subList(0, Math.min(3, party.size()))), bottom);
        }
        if ((icon = VoiceOverlay.icon(System.currentTimeMillis())) == null) {
            return;
        }
        paint.image(VoiceOverlay.texture(paint, icon), 4, guiHeight - 24 - 4, 24, 24);
    }

    private static void drawHint(Paint paint, String text, int bottom) {
        int x = 4;
        int top = bottom - 9 - 6;
        paint.fill(x, top, x + paint.width(text, false) + 6, bottom, -1610612736);
        paint.text(text, x + 3, top + 3, -1183762, 1, false);
    }

    static String icon(long now) {
        VoiceState state = VoiceHooks.state();
        if (state != seen) {
            seen = state;
            failedSince = now;
        }
        if (state == VoiceState.CONNECTING) {
            return CONNECTING;
        }
        if (state == VoiceState.FAILED) {
            return now - failedSince < 10000L ? FAILED : null;
        }
        if (state != VoiceState.SVC && state != VoiceState.MILLIDA) {
            return null;
        }
        if (VoiceHooks.isDeafened()) {
            return DEAFENED;
        }
        if (VoiceHooks.isMicMuted() || VoiceHooks.microphoneFailed() || VoiceHooks.microphoneSilent()) {
            return MIC_MUTED;
        }
        return VoiceHooks.isTalking() ? MIC : null;
    }

    static Object texture(Paint paint, String path) {
        Object known = TEXTURES.get(path);
        if (known == null) {
            known = paint.texture(path);
            TEXTURES.put(path, known);
        }
        return known;
    }
}

