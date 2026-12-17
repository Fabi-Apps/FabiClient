/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.hud;

import net.millida.core.hud.view.HudInline;
import net.millida.mod.hud.HudChatTabs;

public final class HudChatInput {
    private HudChatInput() {
    }

    public static boolean press(double x, double y, int button) {
        if (HudChatTabs.press(x, y, button)) {
            return true;
        }
        HudInline inline = HudInline.get();
        return inline != null && inline.press((int)x, (int)y, button, System.currentTimeMillis());
    }

    public static void released(int button) {
        HudInline inline = HudInline.get();
        if (inline != null) {
            inline.released(button);
        }
    }

    public static boolean scroll(double x, double y, double amount) {
        HudInline inline = HudInline.get();
        return inline != null && inline.scroll((int)x, (int)y, amount);
    }

    public static void closed() {
        HudChatTabs.closed();
        HudInline inline = HudInline.get();
        if (inline != null) {
            inline.closed();
        }
    }

    public static boolean leftDown() {
        HudInline inline = HudInline.get();
        return inline != null && inline.leftHeld();
    }
}

