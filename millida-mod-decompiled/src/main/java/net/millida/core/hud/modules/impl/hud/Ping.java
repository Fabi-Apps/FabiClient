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
import net.millida.core.hud.modules.impl.hud.Readouts;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="ping", name="\u041f\u0438\u043d\u0433", description="\u0417\u0430\u0434\u0435\u0440\u0436\u043a\u0430 \u0434\u043e \u0441\u0435\u0440\u0432\u0435\u0440\u0430", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.TOP_LEFT}, x=2, y=30)
public final class Ping
extends TextModule {
    private final BoolSetting label = this.bool("label", "\u041f\u043e\u0434\u043f\u0438\u0441\u044c", true);
    private final BoolSetting colored = this.bool("colored", "\u0426\u0432\u0435\u0442 \u043f\u043e \u0437\u0430\u0434\u0435\u0440\u0436\u043a\u0435", true);

    @Override
    protected List<String> lines(HudContext context) {
        int ping = context.game.ping;
        String value = ping == Integer.MIN_VALUE ? "\u2014" : ping + " " + Lang.tr("hud.ping.ms");
        return Ping.one(Readouts.labelled((Boolean)this.label.get(context), Lang.tr("hud.ping.label"), value));
    }

    @Override
    protected int lineColor(HudContext context, int line) {
        int ping = context.game.ping;
        if (!((Boolean)this.colored.get(context)).booleanValue() || ping == Integer.MIN_VALUE) {
            return context.style.textColor;
        }
        return ping < 60 ? -10566067 : (ping < 120 ? -11170 : (ping < 250 ? -24243 : -38050));
    }
}

