/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

public final class FxPaint {
    public final String style;
    public final int first;
    public final int second;

    private FxPaint(String style, int first, int second) {
        this.style = style;
        this.first = first;
        this.second = second;
    }

    public static FxPaint of(String worn) {
        if (worn == null) {
            return null;
        }
        switch (worn) {
            case "runes": {
                return new FxPaint("runes", -15811, -38369);
            }
            case "runesFlame": {
                return new FxPaint("runes", -26081, -2082294);
            }
            case "runesFrost": {
                return new FxPaint("runes", -6559489, -12743425);
            }
            case "runesToxic": {
                return new FxPaint("runes", -4784323, -14702518);
            }
            case "runesVoid": {
                return new FxPaint("runes", -3703297, -10870849);
            }
            case "fireTail": {
                return new FxPaint("plasma", -11715, -2082806);
            }
        }
        return null;
    }
}

