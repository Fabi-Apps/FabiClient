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
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.combat.Wear;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;

@ModuleInfo(id="armor_status", name="\u0421\u043e\u0441\u0442\u043e\u044f\u043d\u0438\u0435 \u0431\u0440\u043e\u043d\u0438", description="\u041f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c \u0431\u0440\u043e\u043d\u0438 \u0438 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430 \u0432 \u0440\u0443\u043a\u0435", category=HudCategory.PVP, group=HudGroup.HUD, at={Anchor.MIDDLE_RIGHT}, x=-2, y=0)
public final class ArmorStatus
extends HudModule {
    private static final int ICON = 16;
    private final ModeSetting<Format> format = this.mode("format", "\u041f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u044c", Format.class, Format.VALUE);
    private final BoolSetting hand = this.bool("hand", "\u041f\u0440\u0435\u0434\u043c\u0435\u0442 \u0432 \u0440\u0443\u043a\u0435", true);
    private final BoolSetting colored = this.bool("colored", "\u0426\u0432\u0435\u0442 \u043f\u043e \u0438\u0437\u043d\u043e\u0441\u0443", true);
    private final ModeSetting<Order> order = this.mode("order", "\u041f\u043e\u0440\u044f\u0434\u043e\u043a", Order.class, Order.HELMET);

    private List<HudSnapshot.Item> items(HudContext context) {
        ArrayList<HudSnapshot.Item> out = new ArrayList<HudSnapshot.Item>();
        boolean bootsFirst = this.order.get(context) == Order.BOOTS;
        for (int i = 0; i < 4; ++i) {
            HudSnapshot.Item item = context.game.armor[bootsFirst ? 3 - i : i];
            if (item == null) continue;
            out.add(item);
        }
        if (((Boolean)this.hand.get(context)).booleanValue() && context.game.mainHand != null) {
            out.add(context.game.mainHand);
        }
        return out;
    }

    private String value(HudContext context, HudSnapshot.Item item) {
        if (!item.damageable()) {
            return item.count > 1 ? String.valueOf(item.count) : "";
        }
        Format shown = (Format)this.format.get(context);
        if (shown == Format.PERCENT) {
            return item.durability() * 100 / item.maxDamage + "%";
        }
        if (shown == Format.BOTH) {
            return item.durability() + "/" + item.maxDamage;
        }
        return String.valueOf(item.durability());
    }

    @Override
    public boolean visible(HudContext context) {
        return !this.items(context).isEmpty();
    }

    @Override
    public int[] measure(HudContext context) {
        int pad = context.theme.padding();
        int width = 0;
        List<HudSnapshot.Item> items = this.items(context);
        for (HudSnapshot.Item item : items) {
            width = Math.max(width, context.width(this.value(context, item)));
        }
        int rows = Math.max(1, items.size());
        return new int[]{pad * 2 + 16 + 3 + width, pad * 2 + rows * 16 + (rows - 1)};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        int pad;
        context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
        int y = pad = context.theme.padding();
        for (HudSnapshot.Item item : this.items(context)) {
            if (!context.canvas.item(item.stack, pad, y)) {
                String initial = item.name.isEmpty() ? "?" : item.name.substring(0, 1);
                context.text(initial, pad + (16 - context.width(initial)) / 2, y + 4);
            }
            String text = this.value(context, item);
            int color = (Boolean)this.colored.get(context) != false && item.damageable() ? Wear.color((float)item.durability() / (float)item.maxDamage) : context.style.textColor;
            context.text(text, pad + 16 + 3, y + 4, color);
            y += 17;
        }
    }

    static enum Format implements Labeled
    {
        VALUE("\u0427\u0438\u0441\u043b\u043e"),
        PERCENT("\u041f\u0440\u043e\u0446\u0435\u043d\u0442\u044b"),
        BOTH("\u0427\u0438\u0441\u043b\u043e / \u043c\u0430\u043a\u0441\u0438\u043c\u0443\u043c");

        private final String label;

        private Format(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }

    static enum Order implements Labeled
    {
        HELMET("\u0428\u043b\u0435\u043c \u0441\u0432\u0435\u0440\u0445\u0443"),
        BOOTS("\u0411\u043e\u0442\u0438\u043d\u043a\u0438 \u0441\u0432\u0435\u0440\u0445\u0443");

        private final String label;

        private Order(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

