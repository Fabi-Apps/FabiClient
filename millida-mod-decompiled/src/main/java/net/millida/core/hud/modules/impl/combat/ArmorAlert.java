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
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="armor_alert", name="\u0418\u0437\u043d\u043e\u0441 \u0431\u0440\u043e\u043d\u0438", description="\u041f\u0440\u0435\u0434\u0443\u043f\u0440\u0435\u0436\u0434\u0430\u0435\u0442, \u043a\u043e\u0433\u0434\u0430 \u0432\u0430\u0448\u0430 \u0431\u0440\u043e\u043d\u044f \u043f\u043e\u0447\u0442\u0438 \u0441\u043b\u043e\u043c\u0430\u043d\u0430", category=HudCategory.PVP, group=HudGroup.HUD, at={Anchor.CENTER}, x=0, y=30)
public final class ArmorAlert
extends TextModule {
    static final String[] PARTS = new String[]{"hud.armor.helmet", "hud.armor.chestplate", "hud.armor.leggings", "hud.armor.boots"};
    static final long BLINK_MILLIS = 500L;
    private final IntSetting threshold = this.slider("threshold", "\u041f\u043e\u0440\u043e\u0433", 5, 50, 5, 15, "%");
    private final BoolSetting hand = this.bool("hand", "\u041f\u0440\u0435\u0434\u043c\u0435\u0442 \u0432 \u0440\u0443\u043a\u0435", false);
    private final BoolSetting blink = this.bool("blink", "\u041c\u0438\u0433\u0430\u0442\u044c", true);

    @Override
    protected List<String> lines(HudContext context) {
        ArrayList<String> out = new ArrayList<String>();
        if (context.preview && !context.game.inWorld) {
            out.add(Lang.tr("hud.armor.helmet") + ": 12%");
            return out;
        }
        int limit = (Integer)this.threshold.get(context);
        HudSnapshot game = context.game;
        for (int i = 0; i < PARTS.length; ++i) {
            ArmorAlert.warn(out, Lang.tr(PARTS[i]), game.armor[i], limit);
        }
        if (((Boolean)this.hand.get(context)).booleanValue() && game.mainHand != null) {
            ArmorAlert.warn(out, game.mainHand.name.isEmpty() ? Lang.tr("hud.armor.in_hand") : game.mainHand.name, game.mainHand, limit);
        }
        if (out.isEmpty() && context.preview) {
            out.add(Lang.tr("hud.armor.helmet") + ": 12%");
        }
        return out;
    }

    private static void warn(List<String> out, String label, HudSnapshot.Item item, int limit) {
        if (item == null || !item.damageable()) {
            return;
        }
        int percent = item.durability() * 100 / item.maxDamage;
        if (percent <= limit) {
            out.add(label + ": " + percent + "%");
        }
    }

    @Override
    protected int lineColor(HudContext context, int line) {
        if (((Boolean)this.blink.get(context)).booleanValue() && !context.preview && context.now / 500L % 2L == 1L) {
            return -24243;
        }
        return -38050;
    }
}

