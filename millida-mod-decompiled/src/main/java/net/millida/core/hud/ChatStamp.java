/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import net.millida.core.hud.HudHooks;

public final class ChatStamp {
    private ChatStamp() {
    }

    public static String prefix(long now) {
        if (!HudHooks.active("chat") || !HudHooks.bool("chat", "timestamps")) {
            return null;
        }
        String pattern = HudHooks.bool("chat", "seconds") ? "HH:mm:ss" : "HH:mm";
        return "\u00a77[" + new SimpleDateFormat(pattern, Locale.ROOT).format(new Date(now)) + "]\u00a7r ";
    }
}

