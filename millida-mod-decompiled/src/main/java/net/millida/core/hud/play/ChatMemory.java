/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class ChatMemory {
    public static final String LINES = "lines";
    public static final String KEEP = "keep";

    private ChatMemory() {
    }

    private static ModuleState on() {
        Hud hud = HudHooks.hud();
        return hud != null && hud.active("chat_history") ? hud.state("chat_history") : null;
    }

    public static int lines(int vanilla) {
        return ChatMemory.lines(ChatMemory.on(), vanilla);
    }

    public static boolean keeps(boolean sentHistoryToo) {
        return ChatMemory.keeps(ChatMemory.on(), sentHistoryToo);
    }

    static int lines(ModuleState state, int vanilla) {
        return state == null ? vanilla : Math.max(vanilla, state.integer(LINES));
    }

    static boolean keeps(ModuleState state, boolean sentHistoryToo) {
        return state != null && sentHistoryToo && state.bool(KEEP);
    }
}

