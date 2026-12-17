/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="item_counter", name="\u0421\u0447\u0451\u0442\u0447\u0438\u043a \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432", description="\u0421\u0442\u0440\u0435\u043b\u044b, \u0436\u0435\u043c\u0447\u0443\u0433, \u0442\u043e\u0442\u0435\u043c\u044b \u0438 \u044f\u0431\u043b\u043e\u043a\u0438 \u0432 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0435", category=HudCategory.PVP, group=HudGroup.HUD, at={Anchor.BOTTOM_RIGHT}, x=-2, y=-2)
public final class ItemCounter
extends TextModule {
    private final Counted[] counted = new Counted[]{new Counted("arrows", "\u0421\u0442\u0440\u0435\u043b\u044b", true, "arrow", "tipped_arrow", "spectral_arrow"), new Counted("pearls", "\u0416\u0435\u043c\u0447\u0443\u0433", true, "ender_pearl"), new Counted("totems", "\u0422\u043e\u0442\u0435\u043c\u044b", true, "totem_of_undying"), new Counted("gapples", "\u0417\u043e\u043b\u043e\u0442\u044b\u0435 \u044f\u0431\u043b\u043e\u043a\u0438", true, "golden_apple", "enchanted_golden_apple"), new Counted("potions", "\u0412\u0437\u0440\u044b\u0432\u043d\u044b\u0435 \u0437\u0435\u043b\u044c\u044f", true, "splash_potion"), new Counted("blocks", "\u0428\u0435\u0440\u0441\u0442\u044c", false, "white_wool", "orange_wool", "magenta_wool", "light_blue_wool", "yellow_wool", "lime_wool", "pink_wool", "gray_wool", "light_gray_wool", "cyan_wool", "purple_wool", "blue_wool", "brown_wool", "green_wool", "red_wool", "black_wool", "wool", "cloth")};
    private final BoolSetting zero = this.bool("zero", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u043d\u0443\u043b\u0438", false);

    @Override
    protected List<String> lines(HudContext context) {
        ArrayList<String> out = new ArrayList<String>();
        for (Counted each : this.counted) {
            if (!((Boolean)each.shown.get(context)).booleanValue()) continue;
            int count = 0;
            for (String item : each.items) {
                count += context.game.counted(item);
            }
            if (count <= 0 && !((Boolean)this.zero.get(context)).booleanValue()) continue;
            out.add(ModuleText.option(this, each.shown.option()) + ": " + count);
        }
        return out;
    }

    private final class Counted {
        final BoolSetting shown;
        final String[] items;

        Counted(String id, String name, boolean fallback, String ... items) {
            this.shown = ItemCounter.this.bool(id, name, fallback);
            this.items = items;
        }
    }
}

