/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.OverlayModule;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="action_bar", name="\u0421\u0442\u0440\u043e\u043a\u0430 \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u0439", description="\u0421\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u0435 \u043d\u0430\u0434 \u0445\u043e\u0442\u0431\u0430\u0440\u043e\u043c: \u043c\u0435\u0441\u0442\u043e \u0438 \u0440\u0430\u0437\u043c\u0435\u0440", category=HudCategory.INFO, group=HudGroup.HUD, capability="action_bar", at={Anchor.BOTTOM_CENTER}, x=0, y=-60)
public final class ActionBar
extends OverlayModule {
    static final int WIDTH = 182;
    static final int HEIGHT = 12;
    static final int ABOVE_BOTTOM = 72;

    @Override
    protected int[] footprint(HudContext context) {
        return new int[]{182, 12};
    }

    @Override
    protected int[] origin(int screenWidth, int screenHeight) {
        return new int[]{screenWidth / 2 - 91, screenHeight - 72};
    }

    @Override
    protected String sample() {
        return Lang.tr("hud.action_bar.sample");
    }
}

