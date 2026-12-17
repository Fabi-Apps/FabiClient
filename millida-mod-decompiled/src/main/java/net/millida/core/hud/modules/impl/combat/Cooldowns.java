/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="item_cooldowns", name="\u0417\u0430\u0434\u0435\u0440\u0436\u043a\u0438", description="\u041f\u0435\u0440\u0435\u0437\u0430\u0440\u044f\u0434\u043a\u0430 \u0436\u0435\u043c\u0447\u0443\u0433\u0430, \u0449\u0438\u0442\u0430 \u0438 \u0434\u0440\u0443\u0433\u0438\u0445 \u0432\u0430\u0448\u0438\u0445 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432", category=HudCategory.PVP, group=HudGroup.HUD, capability="item_cooldowns", at={Anchor.TOP_RIGHT}, x=-2, y=128)
public final class Cooldowns
extends HudModule {
    private static final String TITLE = "hud.cooldowns.title";
    private static final int BAR_ROW = 16;
    final BoolSetting header = this.bool("header", "\u0417\u0430\u0433\u043e\u043b\u043e\u0432\u043e\u043a", true);
    private final BoolSetting bars = this.bool("bars", "\u041f\u043e\u043b\u043e\u0441\u043a\u0438", true);
    private final ModeSetting<Value> value = this.mode("value", "\u0417\u043d\u0430\u0447\u0435\u043d\u0438\u0435", Value.class, Value.TIME);

    private int row(HudContext context) {
        return (Boolean)this.bars.get(context) != false ? 16 : 12;
    }

    private String value(HudContext context, HudSnapshot.Cooldown cooldown) {
        long remaining = context.hud.feed().remaining(cooldown, context.now);
        if (this.value.get(context) == Value.PERCENT || remaining < 0L) {
            return Math.round(cooldown.fraction * 100.0f) + "%";
        }
        return Plates.seconds(remaining);
    }

    @Override
    public boolean visible(HudContext context) {
        return !context.game.cooldowns.isEmpty();
    }

    @Override
    public int[] measure(HudContext context) {
        int names = 0;
        int values = context.width(Lang.tr("hud.seconds_short", "00,0"));
        for (HudSnapshot.Cooldown cooldown : context.game.cooldowns) {
            names = Math.max(names, context.width(cooldown.name));
            values = Math.max(values, context.width(this.value(context, cooldown)));
        }
        int rows = Math.max(1, context.game.cooldowns.size());
        return new int[]{Plates.width(context, Lang.tr(TITLE), 13 + names + 8 + values), Plates.top(context) + rows * this.row(context) + 5 - 2};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        Plates.plate(context, width, height, 57824, Lang.tr(TITLE));
        int y = Plates.top(context);
        for (HudSnapshot.Cooldown cooldown : context.game.cooldowns) {
            Plates.item(context, cooldown.stack, cooldown.name, 5, y + 1, 9);
            context.text(cooldown.name, 18, Plates.textY(y));
            Plates.right(context, this.value(context, cooldown), width, y, Plates.muted(context));
            if (((Boolean)this.bars.get(context)).booleanValue()) {
                int barX = 18;
                context.theme.meter(context.canvas, barX, y + 12 + 1, width - 5 - barX, 2, cooldown.fraction, context.theme.accentColor() | 0xFF000000);
            }
            y += this.row(context);
        }
    }

    static enum Value implements Labeled
    {
        TIME("\u0421\u0435\u043a\u0443\u043d\u0434\u044b"),
        PERCENT("\u041f\u0440\u043e\u0446\u0435\u043d\u0442\u044b");

        private final String label;

        private Value(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

