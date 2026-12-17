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

@ModuleInfo(id="boss_bar", name="\u041f\u043e\u043b\u043e\u0441\u0430 \u0431\u043e\u0441\u0441\u0430", description="\u041f\u043e\u043b\u043e\u0441\u044b \u0431\u043e\u0441\u0441\u043e\u0432 \u0438 \u0441\u043e\u0431\u044b\u0442\u0438\u0439: \u043c\u0435\u0441\u0442\u043e \u0438 \u0440\u0430\u0437\u043c\u0435\u0440", category=HudCategory.INFO, group=HudGroup.HUD, capability="boss_bar", at={Anchor.TOP_CENTER}, x=0, y=0)
public final class BossBar
extends OverlayModule {
    @Override
    protected int[] footprint(HudContext context) {
        return new int[]{182, 19 * Math.max(1, context.game.bossBars)};
    }

    @Override
    protected int[] origin(int screenWidth, int screenHeight) {
        return new int[]{screenWidth / 2 - 91, 0};
    }

    @Override
    protected String sample() {
        return Lang.tr("hud.boss_bar.sample");
    }
}

