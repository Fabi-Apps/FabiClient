/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.List;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;

public final class ModuleStyle {
    public static final int FG = -1183762;
    public static final int FG_MUTED = -5723223;
    public static final int ACCENT = -10566067;
    public static final int DANGER = -38050;
    public static final int GOLD = -11170;
    public static final int SKY = -10566401;
    public static final int VIOLET = -4748033;
    public static final int WHITE = -1;
    public static final int PLATE = -1726605544;
    public static final int PLATE_DARK = -871165164;
    public static final int PLATE_LIGHT = 0x66000000;
    public static final int SURFACE = -434233568;
    public static final int EDGE = 0x24FFFFFF;
    public static final int EDGE_ACCENT = 1935590989;
    public static final int EDGE_SOLID = -13947859;
    public static final String BACKGROUND = "background";
    public static final String BACKGROUND_COLOR = "backgroundColor";
    public static final String BORDER = "border";
    public static final String BORDER_COLOR = "borderColor";
    public static final String TEXT_COLOR = "textColor";
    public static final String TEXT_SHADOW = "textShadow";
    public static final String CHROMA = "chroma";
    public static final String BRACKETS = "brackets";
    public static final String BRACKET_COLOR = "bracketColor";
    public static final String BORDER_WIDTH = "borderWidth";
    static final List<HudOption> OPTIONS = HudOption.list(HudOption.toggle("background", "\u0424\u043e\u043d", true), HudOption.color("backgroundColor", "\u0426\u0432\u0435\u0442 \u0444\u043e\u043d\u0430", -1726605544, 0x66000000, -871165164, -434233568), HudOption.toggle("border", "\u0420\u0430\u043c\u043a\u0430", false), HudOption.color("borderColor", "\u0426\u0432\u0435\u0442 \u0440\u0430\u043c\u043a\u0438", 0x24FFFFFF, 1935590989, -13947859, -1183762), HudOption.range("borderWidth", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430 \u0440\u0430\u043c\u043a\u0438", 1, 3, 1, 1, "px"), HudOption.color("textColor", "\u0426\u0432\u0435\u0442 \u0442\u0435\u043a\u0441\u0442\u0430", -1183762, -5723223, -10566067, -11170, -10566401, -4748033, -38050, -1), HudOption.toggle("textShadow", "\u0422\u0435\u043d\u044c \u0442\u0435\u043a\u0441\u0442\u0430", true), HudOption.toggle("chroma", "\u0420\u0430\u0434\u0443\u0436\u043d\u044b\u0439 \u0442\u0435\u043a\u0441\u0442", false), HudOption.toggle("brackets", "\u0421\u043a\u043e\u0431\u043a\u0438", false), HudOption.color("bracketColor", "\u0426\u0432\u0435\u0442 \u0441\u043a\u043e\u0431\u043e\u043a", -5723223, -1183762, -10566067, -11170, -1));
    public final boolean background;
    public final int backgroundColor;
    public final boolean border;
    public final int borderColor;
    public final int textColor;
    public final boolean textShadow;
    public final boolean chroma;
    public final boolean brackets;
    public final int bracketColor;
    public final int borderWidth;
    public final int square;

    ModuleStyle(ModuleState state) {
        this.background = state.bool(BACKGROUND);
        this.backgroundColor = state.integer(BACKGROUND_COLOR);
        this.border = state.bool(BORDER);
        this.borderColor = state.integer(BORDER_COLOR);
        this.textColor = state.integer(TEXT_COLOR);
        this.textShadow = state.bool(TEXT_SHADOW);
        this.chroma = state.bool(CHROMA);
        this.brackets = state.bool(BRACKETS);
        this.bracketColor = state.integer(BRACKET_COLOR);
        this.borderWidth = Math.max(1, state.integer(BORDER_WIDTH));
        this.square = 0;
    }

    private ModuleStyle(ModuleStyle own, ModuleStyle plate, int square) {
        this.background = plate.background;
        this.backgroundColor = plate.backgroundColor;
        this.border = plate.border;
        this.borderColor = plate.borderColor;
        this.borderWidth = plate.borderWidth;
        this.textColor = own.textColor;
        this.textShadow = own.textShadow;
        this.chroma = own.chroma;
        this.brackets = own.brackets;
        this.bracketColor = own.bracketColor;
        this.square = square & 0xF;
    }

    public static ModuleStyle joined(ModuleStyle own, ModuleStyle plate, int square) {
        if (plate == own && square == own.square) {
            return own;
        }
        return new ModuleStyle(own, plate == null ? own : plate, square);
    }

    public static List<HudOption> options() {
        return OPTIONS;
    }
}

