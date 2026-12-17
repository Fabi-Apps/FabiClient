/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import net.millida.core.cosmetics.PlayerBadge;
import net.millida.core.cosmetics.PlayerFlair;

public final class BadgeMark {
    public static final String LAUNCHER_FONT_GLYPH = "\ue000";
    public static final String PLUS_FONT_GLYPH = "\ue001";
    public static final String DIAMOND_FONT_GLYPH = "\ue003";
    public static final String GAP_FONT_GLYPH = "\ue004";
    public static final String LAUNCHER_GLYPH = "\u25c6";
    public static final String PLUS_GLYPH = "\u2605";
    public static final char LAUNCHER_COLOR = 'a';
    public static final char PLUS_COLOR = '6';
    public static final char DIAMOND_COLOR = 'b';
    public static final String TENURE_COLORS = "6ea3b9d5c42";

    private BadgeMark() {
    }

    public static String fontGlyph(PlayerBadge badge) {
        if (badge == PlayerBadge.DIAMOND) {
            return DIAMOND_FONT_GLYPH;
        }
        if (badge == PlayerBadge.PLUS) {
            return PLUS_FONT_GLYPH;
        }
        if (badge == PlayerBadge.LAUNCHER) {
            return LAUNCHER_FONT_GLYPH;
        }
        return "";
    }

    public static String glyph(PlayerBadge badge) {
        if (badge.subscriber()) {
            return PLUS_GLYPH;
        }
        if (badge == PlayerBadge.LAUNCHER) {
            return LAUNCHER_GLYPH;
        }
        return "";
    }

    public static char color(PlayerBadge badge) {
        if (badge == PlayerBadge.DIAMOND) {
            return 'b';
        }
        if (badge == PlayerBadge.PLUS) {
            return '6';
        }
        if (badge == PlayerBadge.LAUNCHER) {
            return 'a';
        }
        return '\u0000';
    }

    public static String suffix(String mark, PlayerBadge badge) {
        if (mark == null || mark.isEmpty() || !badge.subscriber()) {
            return "";
        }
        return " \u00a76" + mark + "\u00a7r";
    }

    public static int unlockedColors(int plusMonths) {
        return Math.max(1, Math.min(TENURE_COLORS.length(), plusMonths));
    }

    public static char tenureColor(int plusMonths, char chosen) {
        int at;
        int unlocked = BadgeMark.unlockedColors(plusMonths);
        int n = at = chosen == '\u0000' ? -1 : TENURE_COLORS.indexOf(chosen);
        if (at >= 0 && at < unlocked) {
            return chosen;
        }
        return TENURE_COLORS.charAt(unlocked - 1);
    }

    public static char color(PlayerBadge badge, PlayerFlair flair) {
        if (badge != PlayerBadge.PLUS || flair == null || flair.empty() || flair.plusMonths() <= 0) {
            return BadgeMark.color(badge);
        }
        return BadgeMark.tenureColor(flair.plusMonths(), flair.plusColor());
    }

    public static String suffix(String mark, PlayerBadge badge, PlayerFlair flair) {
        if (mark == null || mark.isEmpty() || !badge.subscriber()) {
            return "";
        }
        char tint = badge == PlayerBadge.PLUS ? (char)BadgeMark.color(badge, flair) : (char)'6';
        return " \u00a7" + tint + mark + "\u00a7r";
    }

    public static String flair(PlayerFlair flair) {
        if (flair == null || flair.empty()) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        if (flair.tag() != null) {
            out.append(" \u00a77[").append(flair.tag()).append("]\u00a7r");
        }
        for (PlayerFlair.EventBadge event : flair.events()) {
            out.append(" \u00a7").append(event.color).append(event.glyph).append("\u00a7r");
        }
        return out.toString();
    }

    public static String prefix(PlayerBadge badge) {
        if (!badge.shown()) {
            return "";
        }
        return "\u00a7" + BadgeMark.color(badge) + BadgeMark.glyph(badge) + "\u00a7r ";
    }
}

