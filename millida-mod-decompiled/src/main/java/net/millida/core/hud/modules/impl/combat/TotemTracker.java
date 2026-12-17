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
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="totem_tracker", name="\u0422\u043e\u0442\u0435\u043c\u044b", description="\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0442\u043e\u0442\u0435\u043c\u043e\u0432 \u0431\u0435\u0441\u0441\u043c\u0435\u0440\u0442\u0438\u044f \u0443 \u0432\u0430\u0441 \u0441 \u0441\u043e\u0431\u043e\u0439", category=HudCategory.PVP, group=HudGroup.HUD, capability="totem_tracker", at={Anchor.MIDDLE_RIGHT}, x=-2, y=60)
public final class TotemTracker
extends HudModule {
    static final String TOTEM = "totem_of_undying";
    private static final int ICON = 16;
    private final BoolSetting hideEmpty = this.bool("hideEmpty", "\u0421\u043a\u0440\u044b\u0432\u0430\u0442\u044c \u0431\u0435\u0437 \u0442\u043e\u0442\u0435\u043c\u043e\u0432", false);
    private final BoolSetting offhand = this.bool("offhand", "\u041e\u0442\u043c\u0435\u0447\u0430\u0442\u044c \u0442\u043e\u0442\u0435\u043c \u0432\u043e \u0432\u0442\u043e\u0440\u043e\u0439 \u0440\u0443\u043a\u0435", true);

    private static int count(HudContext context) {
        return context.game.counted(TOTEM);
    }

    private static boolean held(HudContext context) {
        return context.game.offHand != null && TOTEM.equals(context.game.offHand.id);
    }

    private String text(HudContext context) {
        return TotemTracker.count(context) + ((Boolean)this.offhand.get(context) != false && TotemTracker.held(context) ? " " + Lang.tr("hud.totems.in_hand_suffix") : "");
    }

    @Override
    public boolean visible(HudContext context) {
        return (Boolean)this.hideEmpty.get(context) == false || TotemTracker.count(context) > 0;
    }

    @Override
    public int[] measure(HudContext context) {
        int pad = context.theme.padding();
        return new int[]{pad * 2 + 16 + 3 + context.width(this.text(context)), pad * 2 + 16};
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        Object stack;
        context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
        int pad = context.theme.padding();
        HudSnapshot.Item kind = context.game.kinds.get(TOTEM);
        Object object = kind != null ? kind.stack : (stack = TotemTracker.held(context) ? context.game.offHand.stack : null);
        if (!context.canvas.item(stack, pad, pad)) {
            context.text(Lang.tr("hud.totems.letter"), pad + (16 - context.width(Lang.tr("hud.totems.letter"))) / 2, pad + 4);
        }
        int color = TotemTracker.count(context) == 0 ? -38050 : context.style.textColor;
        context.text(this.text(context), pad + 16 + 3, pad + 4, color);
    }
}

