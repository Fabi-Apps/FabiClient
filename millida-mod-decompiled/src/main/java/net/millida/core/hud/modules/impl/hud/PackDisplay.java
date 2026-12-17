/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="pack_display", name="\u0420\u0435\u0441\u0443\u0440\u0441\u043f\u0430\u043a\u0438", description="\u041a\u0430\u043a\u0438\u0435 \u043d\u0430\u0431\u043e\u0440\u044b \u0440\u0435\u0441\u0443\u0440\u0441\u043e\u0432 \u0441\u0435\u0439\u0447\u0430\u0441 \u0432\u043a\u043b\u044e\u0447\u0435\u043d\u044b", category=HudCategory.INFO, group=HudGroup.HUD, capability="pack_display", at={Anchor.BOTTOM_LEFT}, x=2, y=-2)
public final class PackDisplay
extends TextModule {
    private static final List<String> SAMPLE = Arrays.asList("Faithful 32x", "Default Dark Mode");
    private final BoolSetting title = this.bool("title", "\u041f\u043e\u0434\u043f\u0438\u0441\u044c \u00ab\u0420\u0435\u0441\u0443\u0440\u0441\u043f\u0430\u043a\u0438\u00bb", true);
    private final IntSetting rows = this.slider("rows", "\u041d\u0435 \u0431\u043e\u043b\u044c\u0448\u0435 \u0441\u0442\u0440\u043e\u043a", 1, 10, 1, 4, "");

    @Override
    protected List<String> lines(HudContext context) {
        List<String> packs = context.game.inWorld ? context.game.packs : SAMPLE;
        ArrayList<String> out = new ArrayList<String>();
        if (packs.isEmpty()) {
            return out;
        }
        if (((Boolean)this.title.get(context)).booleanValue()) {
            out.add(Lang.tr("hud.packs.title") + ":");
        }
        int limit = (Integer)this.rows.get(context);
        for (int i = packs.size() - 1; i >= 0 && out.size() < limit + ((Boolean)this.title.get(context) != false ? 1 : 0); --i) {
            out.add(packs.get(i));
        }
        return out;
    }
}

