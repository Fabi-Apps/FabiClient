/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.visual.HeartRows;
import net.millida.core.hud.visual.HeartShape;
import net.millida.core.hud.visual.HeartsHook;
import net.millida.core.hud.visual.Palette;

@ModuleInfo(id="colored_hearts", name="\u0426\u0432\u0435\u0442\u043d\u044b\u0435 \u0441\u0435\u0440\u0434\u0446\u0430", description="\u0417\u0434\u043e\u0440\u043e\u0432\u044c\u0435 \u0431\u043e\u043b\u044c\u0448\u0435 20: \u043a\u0430\u0436\u0434\u044b\u0439 \u0441\u043b\u0435\u0434\u0443\u044e\u0449\u0438\u0439 \u0440\u044f\u0434 \u0441\u0432\u043e\u0438\u043c \u0446\u0432\u0435\u0442\u043e\u043c \u0432 \u043e\u0434\u043d\u043e\u0439 \u0441\u0442\u0440\u043e\u043a\u0435", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="colored_hearts")
public final class ColoredHearts
extends HudModule {
    static final int LEFT_FROM_CENTRE = 91;
    static final int ABOVE_BOTTOM = 39;
    static final int LOW_POINTS = 6;
    private final BoolSetting absorption = this.bool("absorption", "\u041f\u043e\u0433\u043b\u043e\u0449\u0435\u043d\u0438\u0435 \u0437\u043e\u043b\u043e\u0442\u043e\u043c", true);
    private final BoolSetting pulse = this.bool("pulse", "\u041f\u0443\u043b\u044c\u0441 \u043f\u0440\u0438 \u043c\u0430\u043b\u043e\u043c \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u0435", true);
    private final HeartRows.Slot[] health = HeartRows.slots();
    private final HeartRows.Slot[] extra = HeartRows.slots();

    @Override
    public void draw(HudContext context, int screenWidth, int screenHeight) {
        float max;
        float points = context.preview ? 47.0f : context.game.health;
        float f = max = context.preview ? 60.0f : context.game.maxHealth;
        if (points < 0.0f || max <= 0.0f || !context.preview && !HeartsHook.live()) {
            return;
        }
        float gold = context.preview ? 14.0f : context.game.absorption;
        int x = screenWidth / 2 - 91;
        int y = screenHeight - 39;
        if (context.preview) {
            x = 4;
            y = 18;
        }
        float fade = (Boolean)this.pulse.get(context) != false && points <= 6.0f ? 0.6f + 0.4f * (float)Math.abs(Math.cos((double)context.now / 240.0)) : 1.0f;
        HeartRows.layout(points, max, this.health);
        ColoredHearts.row(context, this.health, x, y, false, fade);
        if (((Boolean)this.absorption.get(context)).booleanValue() && gold > 0.0f) {
            HeartRows.layout(gold, gold, this.extra);
            ColoredHearts.row(context, this.extra, x, y - 8 - 2, true, 1.0f);
        }
    }

    private static void row(HudContext context, HeartRows.Slot[] slots, int x, int y, boolean golden, float fade) {
        for (int i = 0; i < slots.length; ++i) {
            HeartRows.Slot slot = slots[i];
            if (!slot.present) continue;
            int at = x + i * 8;
            if (!golden) {
                HeartShape.whole(context.canvas, at, y, -12967388);
            }
            if (slot.under >= 0) {
                HeartShape.halves(context.canvas, at, y, slot.underHalves, ColoredHearts.tone(slot.under, golden, fade));
            }
            if (slot.top < 0) continue;
            HeartShape.halves(context.canvas, at, y, slot.topHalves, ColoredHearts.tone(slot.top, golden, fade));
        }
    }

    private static int tone(int lap, boolean golden, float fade) {
        int color = golden ? HeartRows.absorptionColor(lap) : HeartRows.healthColor(lap);
        return fade >= 1.0f ? color : Palette.lerp(-12967388, color, fade);
    }
}

