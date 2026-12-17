/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="potion_counter", name="\u0421\u0447\u0451\u0442\u0447\u0438\u043a \u0437\u0435\u043b\u0438\u0439", description="\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0437\u0435\u043b\u0438\u0439 \u0432 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0435", category=HudCategory.PVP, group=HudGroup.HUD, at={Anchor.BOTTOM_RIGHT}, x=-2, y=-30)
public final class PotionCounter
extends TextModule {
    private static final String[] POTIONS = new String[]{"potion", "splash_potion", "lingering_potion"};

    @Override
    protected List<String> lines(HudContext context) {
        int count = 0;
        for (String id : POTIONS) {
            count += context.game.counted(id);
        }
        return PotionCounter.one(Lang.tr("hud.potions.count", count));
    }
}

