/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.voice;

import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoiceState;
import net.millida.mod.voice.VoiceGlue;
import net.millida.mod.voice.VoiceText;

public final class VoiceMutePlayer {
    private VoiceMutePlayer() {
    }

    public static boolean ready() {
        VoiceState state = VoiceHooks.state();
        return state == VoiceState.SVC || state == VoiceState.MILLIDA;
    }

    public static String toggleAimed() {
        VoiceGlue.Nearby target = VoiceGlue.aimed();
        if (target == null) {
            return VoiceText.t("millida.voice.mute_player.nobody", "\u041d\u0430\u0432\u0435\u0434\u0438 \u043f\u0440\u0438\u0446\u0435\u043b \u043d\u0430 \u0438\u0433\u0440\u043e\u043a\u0430, \u0447\u0442\u043e\u0431\u044b \u0437\u0430\u0433\u043b\u0443\u0448\u0438\u0442\u044c \u0435\u0433\u043e", new Object[0]);
        }
        if (VoiceHooks.toggleMutePlayer(target.id)) {
            return VoiceText.t("millida.voice.mute_player.muted", "%s \u0437\u0430\u0433\u043b\u0443\u0448\u0451\u043d \u0434\u043b\u044f \u0442\u0435\u0431\u044f. %s \u2014 \u0432\u0435\u0440\u043d\u0443\u0442\u044c", target.name, VoiceText.keyName("key.millida.voice_mute_player", "U"));
        }
        return VoiceText.t("millida.voice.mute_player.unmuted", "%s \u0441\u043d\u043e\u0432\u0430 \u0441\u043b\u044b\u0448\u0435\u043d", target.name);
    }
}

