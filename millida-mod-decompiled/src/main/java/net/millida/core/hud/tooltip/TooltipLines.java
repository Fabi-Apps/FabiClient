/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.tooltip;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.i18n.Lang;

public final class TooltipLines {
    static final int GOOD = 0x55FF55;
    static final int FAIR = 0xFFFF55;
    static final int POOR = 0xFFAA00;
    static final int BAD = 0xFF5555;
    static final int NOTE = 0xAAAAAA;

    private TooltipLines() {
    }

    static List<Line> build(boolean durability, boolean food, int maxDamage, int damage, boolean advanced, boolean edible, int nutrition, float saturation) {
        ArrayList<Line> lines = new ArrayList<Line>(2);
        if (durability && TooltipLines.durabilityShown(maxDamage, damage, advanced)) {
            int left = Math.max(0, maxDamage - damage);
            lines.add(new Line(Lang.tr("hud.tooltip.durability", left, maxDamage), TooltipLines.wearColor((float)left / (float)maxDamage)));
        }
        if (food && edible) {
            lines.add(new Line(Lang.tr("hud.tooltip.food", nutrition, TooltipLines.number(saturation)), 0xAAAAAA));
        }
        return lines;
    }

    static boolean durabilityShown(int maxDamage, int damage, boolean advanced) {
        return maxDamage > 0 && (!advanced || damage <= 0);
    }

    static int wearColor(float left) {
        if (left > 0.5f) {
            return 0x55FF55;
        }
        if (left > 0.25f) {
            return 0xFFFF55;
        }
        return left > 0.1f ? 0xFFAA00 : 0xFF5555;
    }

    static String number(float value) {
        int tenths = Math.round(value * 10.0f);
        return tenths % 10 == 0 ? String.valueOf(tenths / 10) : tenths / 10 + "." + Math.abs(tenths % 10);
    }

    public static final class Line {
        public final String text;
        public final int rgb;

        Line(String text, int rgb) {
            this.text = text;
            this.rgb = rgb;
        }
    }
}

