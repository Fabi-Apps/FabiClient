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
import net.millida.core.i18n.Lang;

@ModuleInfo(id="day_counter", name="\u0421\u0447\u0451\u0442\u0447\u0438\u043a \u0434\u043d\u0435\u0439", description="\u0414\u0435\u043d\u044c \u043c\u0438\u0440\u0430", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.TOP_RIGHT}, x=-2, y=44)
public final class Day
extends TextModule {
    @Override
    protected List<String> lines(HudContext context) {
        long time = context.game.dayTime;
        return Day.one(Lang.tr("hud.day.count", time < 0L ? "\u2014" : String.valueOf(time / 24000L + 1L)));
    }
}

