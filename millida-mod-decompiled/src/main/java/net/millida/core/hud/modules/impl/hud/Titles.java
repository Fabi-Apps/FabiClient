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

@ModuleInfo(id="titles", name="\u0422\u0438\u0442\u0440\u044b", description="\u0417\u0430\u0433\u043e\u043b\u043e\u0432\u043e\u043a \u0438 \u043f\u043e\u0434\u0437\u0430\u0433\u043e\u043b\u043e\u0432\u043e\u043a \u0441\u0435\u0440\u0432\u0435\u0440\u0430: \u043c\u0435\u0441\u0442\u043e \u0438 \u0440\u0430\u0437\u043c\u0435\u0440", category=HudCategory.INFO, group=HudGroup.HUD, capability="titles", at={Anchor.CENTER}, x=0, y=-6)
public final class Titles
extends OverlayModule {
    static final int WIDTH = 240;
    static final int HEIGHT = 68;
    static final int ABOVE_CENTER = 40;

    @Override
    protected int[] footprint(HudContext context) {
        return new int[]{240, 68};
    }

    @Override
    protected int[] origin(int screenWidth, int screenHeight) {
        return new int[]{screenWidth / 2 - 120, screenHeight / 2 - 40};
    }

    @Override
    protected String sample() {
        return Lang.tr("hud.titles.sample");
    }
}

