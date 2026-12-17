/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.player;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.TextModule;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(id="toggle_sprint", name="\u041f\u0435\u0440\u0435\u043a\u043b\u044e\u0447\u0435\u043d\u0438\u0435 \u0431\u0435\u0433\u0430", description="\u0411\u0435\u0433 \u0438 \u043f\u0440\u0438\u0441\u0435\u0434 \u043f\u043e \u043d\u0430\u0436\u0430\u0442\u0438\u044e, \u0430 \u043d\u0435 \u0443\u0434\u0435\u0440\u0436\u0430\u043d\u0438\u0435\u043c", category=HudCategory.MOVEMENT, group=HudGroup.UTILITIES, capability="toggle_sprint", at={Anchor.BOTTOM_LEFT}, x=2, y=-2)
public final class ToggleSprint
extends TextModule {
    final BoolSetting sprint = this.bool("sprint", "\u0411\u0435\u0433 \u043f\u043e \u043d\u0430\u0436\u0430\u0442\u0438\u044e", true);
    final BoolSetting sneak = this.bool("sneak", "\u041f\u0440\u0438\u0441\u0435\u0434 \u043f\u043e \u043d\u0430\u0436\u0430\u0442\u0438\u044e", false);
    private final BoolSetting hud = this.bool("hud", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0441\u043e\u0441\u0442\u043e\u044f\u043d\u0438\u0435", true);

    @Override
    protected List<String> lines(HudContext context) {
        if (!((Boolean)this.hud.get(context)).booleanValue()) {
            return new ArrayList<String>();
        }
        ArrayList<String> out = new ArrayList<String>();
        if (context.hud.sneakToggle().on()) {
            out.add(Lang.tr("hud.sprint.sneak_toggled"));
        } else if (context.game.sneaking) {
            out.add(Lang.tr("hud.sprint.sneak"));
        }
        if (context.hud.sprintToggle().on()) {
            out.add(Lang.tr("hud.sprint.sprint_toggled"));
        } else if (context.game.sprinting) {
            out.add(Lang.tr("hud.sprint.sprint"));
        }
        if (out.isEmpty() && context.preview) {
            out.add(Lang.tr("hud.sprint.sprint_toggled"));
        }
        return out;
    }
}

