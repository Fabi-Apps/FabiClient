/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="death_point", name="\u0422\u043e\u0447\u043a\u0430 \u0441\u043c\u0435\u0440\u0442\u0438", description="\u0413\u0434\u0435 \u0432\u044b \u0443\u043c\u0435\u0440\u043b\u0438 \u043f\u043e\u0441\u043b\u0435\u0434\u043d\u0438\u0439 \u0440\u0430\u0437 \u0438 \u043a\u0430\u043a \u0434\u0430\u043b\u0435\u043a\u043e", category=HudCategory.INFO, group=HudGroup.HUD, at={Anchor.TOP_RIGHT}, x=-2, y=58)
public final class DeathPoint
extends TextModule {
    @Override
    protected List<String> lines(HudContext context) {
        double[] death = context.hud.tracker().death();
        if (!context.preview && PlayTweaks.streamerHides(context.hud, "coordinates")) {
            return new ArrayList<String>();
        }
        if (death == null) {
            return context.preview ? DeathPoint.one(Lang.tr("hud.death.at", "120 64 -340") + " (" + Lang.tr("hud.blocks", 85) + ")") : new ArrayList<String>();
        }
        HudSnapshot game = context.game;
        String place = Lang.tr("hud.death.at", "") + (long)Math.floor(death[0]) + " " + (long)Math.floor(death[1]) + " " + (long)Math.floor(death[2]);
        String dimension = context.hud.tracker().deathDimension();
        if (dimension != null && !dimension.equals(game.dimension)) {
            return DeathPoint.one(place + " (" + Lang.tr("hud.death.other_world") + ")");
        }
        double dx = death[0] - game.x;
        double dz = death[2] - game.z;
        return DeathPoint.one(place + " (" + Lang.tr("hud.blocks", Math.round(Math.sqrt(dx * dx + dz * dz))) + ")");
    }
}

