/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.play.PickupFeed;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="pickup_log", name="\u041f\u043e\u0434\u043e\u0431\u0440\u0430\u043d\u043d\u044b\u0435 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b", description="\u041b\u0435\u043d\u0442\u0430 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432, \u043a\u043e\u0442\u043e\u0440\u044b\u0435 \u043f\u043e\u043f\u0430\u043b\u0438 \u0432 \u0432\u0430\u0448 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.MIDDLE_RIGHT}, x=-2, y=90)
public final class PickupLog
extends HudModule {
    private static final int ICON = 16;
    private static final int ROW_GAP = 1;
    private final IntSetting seconds = this.slider("seconds", "\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0434\u0435\u0440\u0436\u0430\u0442\u044c", 2, 15, 1, 5, " \u0441");
    private final IntSetting rows = this.slider("rows", "\u0421\u0442\u0440\u043e\u043a", 1, 10, 1, 5, "");
    private final BoolSetting icons = this.bool("icons", "\u0417\u043d\u0430\u0447\u043a\u0438", true);

    private List<PickupFeed.Entry> entries(HudContext context) {
        if (context.preview && !context.game.inWorld) {
            ArrayList<PickupFeed.Entry> sample = new ArrayList<PickupFeed.Entry>();
            sample.add(PickupFeed.sample("cobblestone", Lang.tr("preview.item.cobblestone"), 12, context.now));
            sample.add(PickupFeed.sample("diamond", Lang.tr("preview.item.diamond"), 2, context.now));
            return sample;
        }
        return context.hud.pickups().recent(context.now, (long)((Integer)this.seconds.get(context)).intValue() * 1000L, (Integer)this.rows.get(context));
    }

    private static String line(PickupFeed.Entry entry) {
        return "+" + entry.amount + " " + entry.name;
    }

    private int rowHeight(HudContext context) {
        return (Boolean)this.icons.get(context) != false ? 16 : 9;
    }

    @Override
    public boolean visible(HudContext context) {
        return !this.entries(context).isEmpty();
    }

    @Override
    public int[] measure(HudContext context) {
        int pad = context.theme.padding();
        List<PickupFeed.Entry> list = this.entries(context);
        int width = 0;
        for (PickupFeed.Entry entry : list) {
            width = Math.max(width, context.width(PickupLog.line(entry)));
        }
        int count = Math.max(1, list.size());
        int iconWidth = (Boolean)this.icons.get(context) != false ? 19 : 0;
        return new int[]{pad * 2 + iconWidth + width, pad * 2 + count * this.rowHeight(context) + (count - 1) * 1};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
        int pad = context.theme.padding();
        boolean showIcons = (Boolean)this.icons.get(context);
        int row = this.rowHeight(context);
        int y = pad;
        for (PickupFeed.Entry entry : this.entries(context)) {
            int x = pad;
            if (showIcons) {
                Plates.item(context, entry.stack, entry.name, x, y, 16);
                x += 19;
            }
            context.text(PickupLog.line(entry), x, y + (row - 9) / 2);
            y += row + 1;
        }
    }
}

