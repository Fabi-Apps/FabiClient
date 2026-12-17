/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="direction", name="\u041d\u0430\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u0438\u0435", description="\u041a\u0443\u0434\u0430 \u0432\u044b \u0441\u043c\u043e\u0442\u0440\u0438\u0442\u0435", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.TOP_CENTER}, x=0, y=2)
public final class Direction
extends TextModule {
    private static final String[] NAMES = new String[]{"hud.direction.south", "hud.direction.south_west", "hud.direction.west", "hud.direction.north_west", "hud.direction.north", "hud.direction.north_east", "hud.direction.east", "hud.direction.south_east"};
    private static final String[] SHORT = new String[]{"hud.direction.s", "hud.direction.sw", "hud.direction.w", "hud.direction.nw", "hud.direction.n", "hud.direction.ne", "hud.direction.e", "hud.direction.se"};
    private static final String[] AXES = new String[]{"+Z", "-X", "-Z", "+X"};
    private final ModeSetting<Style> style = this.mode("style", "\u0412\u0438\u0434", Style.class, Style.COMPASS);
    private final BoolSetting degrees = this.bool("degrees", "\u0413\u0440\u0430\u0434\u0443\u0441\u044b", false);

    static int octant(float yaw) {
        float wrapped = (yaw % 360.0f + 360.0f) % 360.0f;
        return Math.round(wrapped / 45.0f) % 8;
    }

    static String facing(float yaw) {
        return Lang.tr(NAMES[Direction.octant(yaw)]);
    }

    static String axis(float yaw) {
        float wrapped = (yaw % 360.0f + 360.0f) % 360.0f;
        return AXES[Math.round(wrapped / 90.0f) % 4];
    }

    @Override
    protected List<String> lines(HudContext context) {
        String shownDegrees;
        float yaw = context.game.yaw;
        String string = shownDegrees = (Boolean)this.degrees.get(context) != false ? " " + Math.round((yaw % 360.0f + 360.0f) % 360.0f) + "\u00b0" : "";
        if (this.style.get(context) == Style.TEXT) {
            return Direction.one(Direction.facing(yaw) + shownDegrees);
        }
        int at = Direction.octant(yaw);
        StringBuilder strip = new StringBuilder();
        for (int i = -2; i <= 2; ++i) {
            String name = Lang.tr(SHORT[(at + i + 8) % 8]);
            strip.append(i == 0 ? "[" + name + "]" : name);
            if (i >= 2) continue;
            strip.append("  ");
        }
        return Direction.one(strip.toString() + shownDegrees);
    }

    static enum Style implements Labeled
    {
        COMPASS("\u041a\u043e\u043c\u043f\u0430\u0441"),
        TEXT("\u0422\u0435\u043a\u0441\u0442");

        private final String label;

        private Style(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

