/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;

@ModuleInfo(id="playtime", name="\u0412\u0440\u0435\u043c\u044f \u0432 \u0438\u0433\u0440\u0435", description="\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0432\u044b \u0432 \u044d\u0442\u043e\u043c \u043c\u0438\u0440\u0435", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.TOP_RIGHT}, x=-2, y=58)
public final class Playtime
extends TextModule {
    @Override
    protected List<String> lines(HudContext context) {
        long seconds = context.hud.tracker().sessionMillis(context.now) / 1000L;
        if (context.preview && seconds == 0L) {
            seconds = 3725L;
        }
        return Playtime.one(String.format(Locale.ROOT, "%d:%02d:%02d", seconds / 3600L, seconds / 60L % 60L, seconds % 60L));
    }
}

