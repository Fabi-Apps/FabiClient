/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_2583
 *  net.minecraft.class_5250
 */
package net.millida.mod.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.millida.core.hud.play.NameMask;
import net.millida.core.hud.play.StreamerNames;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudStreamerRoster;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_5250;

public final class HudStreamerText {
    private static volatile Thread sidebar;

    private HudStreamerText() {
    }

    public static class_2561 chat(class_2561 message) {
        return HudStreamerText.mask(message, 0);
    }

    public static class_2561 tab(class_2561 name) {
        return HudStreamerText.mask(name, 2);
    }

    public static class_2561 title(class_2561 text) {
        return HudStreamerText.mask(text, 3);
    }

    public static void sidebar(boolean building) {
        sidebar = building ? Thread.currentThread() : null;
    }

    public static class_2561 sidebarLine(class_2561 line) {
        Thread building = sidebar;
        return building != null && building == Thread.currentThread() ? HudStreamerText.mask(line, 1) : line;
    }

    static class_2561 mask(class_2561 text, int place) {
        if (text == null) {
            return null;
        }
        NameMask mask = StreamerNames.mask(place, HudStreamerRoster.ROSTER);
        if (mask == null) {
            return text;
        }
        ArrayList<String> runs = new ArrayList<String>();
        ArrayList styles = new ArrayList();
        text.method_27658((style, run) -> {
            runs.add(run);
            styles.add(style);
            return Optional.empty();
        }, class_2583.field_24360);
        List<NameMask.Piece> pieces = mask.apply(runs);
        if (pieces == null) {
            return text;
        }
        class_5250 rebuilt = Compat.text("").method_27661();
        for (NameMask.Piece piece : pieces) {
            rebuilt.method_10852((class_2561)Compat.text(piece.text).method_27661().method_10862((class_2583)styles.get(piece.run)));
        }
        return rebuilt;
    }
}

