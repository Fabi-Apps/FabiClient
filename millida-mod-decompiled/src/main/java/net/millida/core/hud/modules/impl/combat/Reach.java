/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="reach_display", name="\u0414\u0438\u0441\u0442\u0430\u043d\u0446\u0438\u044f \u0443\u0434\u0430\u0440\u0430", description="\u0420\u0430\u0441\u0441\u0442\u043e\u044f\u043d\u0438\u0435 \u0432\u0430\u0448\u0435\u0433\u043e \u043f\u043e\u0441\u043b\u0435\u0434\u043d\u0435\u0433\u043e \u0443\u0434\u0430\u0440\u0430", category=HudCategory.PVP, group=HudGroup.HUD, capability="reach_display", at={Anchor.TOP_LEFT}, x=2, y=86)
public final class Reach
extends TextModule {
    @Override
    protected List<String> lines(HudContext context) {
        double reach = context.hud.tracker().reach(context.now);
        if (context.preview && reach < 0.0) {
            reach = 2.87;
        }
        return Reach.one(reach < 0.0 ? Lang.tr("hud.reach.none") : Lang.tr("hud.reach.blocks", String.format(Locale.ROOT, "%.2f", reach)));
    }
}

