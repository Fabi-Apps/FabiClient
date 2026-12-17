/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.modules.impl.hud.Direction;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="coordinates", name="\u041a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u044b", description="XYZ, \u043d\u0430\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u0438\u0435 \u0438 \u0431\u0438\u043e\u043c", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.TOP_LEFT}, x=2, y=44)
public final class Coordinates
extends TextModule {
    private final BoolSetting decimals = this.bool("decimals", "\u0414\u0435\u0441\u044f\u0442\u044b\u0435 \u0434\u043e\u043b\u0438", false);
    private final BoolSetting facing = this.bool("facing", "\u0421\u0442\u043e\u0440\u043e\u043d\u0430 \u0441\u0432\u0435\u0442\u0430", true);
    private final BoolSetting biome = this.bool("biome", "\u0411\u0438\u043e\u043c", false);
    private final ModeSetting<Layout> layout = this.mode("layout", "\u0412\u0438\u0434", Layout.class, Layout.LINES);

    @Override
    protected List<String> lines(HudContext context) {
        HudSnapshot game = context.game;
        if (!context.preview && PlayTweaks.streamerHides(context.hud, "coordinates")) {
            return new ArrayList<String>();
        }
        boolean tenths = (Boolean)this.decimals.get(context);
        String x = Coordinates.number(game.x, tenths);
        String y = Coordinates.number(game.y, tenths);
        String z = Coordinates.number(game.z, tenths);
        ArrayList<String> out = new ArrayList<String>();
        if (this.layout.get(context) == Layout.ROW) {
            out.add(x + " " + y + " " + z);
        } else {
            out.add("X: " + x);
            out.add("Y: " + y);
            out.add("Z: " + z);
        }
        if (((Boolean)this.facing.get(context)).booleanValue()) {
            out.add(Direction.facing(game.yaw) + " (" + Direction.axis(game.yaw) + ")");
        }
        if (((Boolean)this.biome.get(context)).booleanValue()) {
            out.add(game.biome == null ? Lang.tr("hud.coordinates.biome_unknown", "\u2014") : game.biome);
        }
        return out;
    }

    static String number(double value, boolean decimals) {
        return decimals ? String.format(Locale.ROOT, "%.1f", value) : String.valueOf((long)Math.floor(value));
    }

    static enum Layout implements Labeled
    {
        LINES("\u0421\u0442\u043e\u043b\u0431\u0438\u043a\u043e\u043c"),
        ROW("\u0412 \u0441\u0442\u0440\u043e\u043a\u0443");

        private final String label;

        private Layout(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

