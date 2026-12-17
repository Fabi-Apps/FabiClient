/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="inventory_hud", name="\u0418\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044c", description="\u0412\u0435\u0449\u0438 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u044f \u043d\u0430\u0434 \u0445\u043e\u0442\u0431\u0430\u0440\u043e\u043c, \u0441\u0435\u0442\u043a\u043e\u0439 9 \u043d\u0430 3", category=HudCategory.INFO, group=HudGroup.HUD, capability="inventory_hud", at={Anchor.BOTTOM_LEFT}, x=2, y=-2)
public final class Inventory
extends HudModule {
    private static final String TITLE = "hud.inventory.title";
    private static final int CELL = 18;
    private static final int COLUMNS = 9;
    final BoolSetting header = this.bool("header", "\u0417\u0430\u0433\u043e\u043b\u043e\u0432\u043e\u043a", true);
    private final BoolSetting slots = this.bool("slots", "\u042f\u0447\u0435\u0439\u043a\u0438", true);
    private final BoolSetting empty = this.bool("empty", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u043f\u0443\u0441\u0442\u043e\u0439", false);

    @Override
    public boolean visible(HudContext context) {
        if (((Boolean)this.empty.get(context)).booleanValue()) {
            return true;
        }
        for (HudSnapshot.Item item : context.game.storage) {
            if (item == null) continue;
            return true;
        }
        return false;
    }

    @Override
    public int[] measure(HudContext context) {
        int rows = context.game.storage.length / 9;
        return new int[]{Plates.width(context, Lang.tr(TITLE), 162), Plates.top(context) + rows * 18 + 5};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        Plates.plate(context, width, height, 57590, Lang.tr(TITLE));
        int top = Plates.top(context);
        int left = (width - 162) / 2;
        HudSnapshot.Item[] storage = context.game.storage;
        boolean framed = (Boolean)this.slots.get(context);
        for (int i = 0; i < storage.length; ++i) {
            HudSnapshot.Item item;
            int x = left + i % 9 * 18;
            int y = top + i / 9 * 18;
            if (framed) {
                context.theme.keyTile(context.canvas, x + 1, y + 1, 16, 16, false, context.style);
            }
            if ((item = storage[i]) == null) continue;
            Plates.item(context, item.stack, item.name, x + 2, y + 2, 14);
            if (item.count <= 1) continue;
            String count = String.valueOf(item.count);
            float size = 6.0f;
            float w = Plates.labelWidth(context, count, size, true);
            context.theme.label(context.canvas, count, (float)(x + 18) - 1.5f - w, (float)(y + 18) - 1.5f - size * 1.2f, size, true, context.style.textColor);
        }
    }
}

