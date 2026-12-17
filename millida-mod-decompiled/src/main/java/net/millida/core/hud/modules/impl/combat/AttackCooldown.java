/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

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

@ModuleInfo(id="attack_cooldown", name="\u0417\u0430\u0440\u044f\u0434 \u0443\u0434\u0430\u0440\u0430", description="\u0421\u043a\u043e\u043b\u044c\u043a\u043e \u0437\u0430\u0440\u044f\u0436\u0435\u043d \u0432\u0430\u0448 \u0441\u043b\u0435\u0434\u0443\u044e\u0449\u0438\u0439 \u0443\u0434\u0430\u0440", category=HudCategory.PVP, group=HudGroup.HUD, at={Anchor.CENTER}, x=0, y=14)
public final class AttackCooldown
extends TextModule {
    private final BoolSetting hideFull = this.bool("hideFull", "\u041f\u0440\u044f\u0442\u0430\u0442\u044c \u043f\u0440\u0438 \u043f\u043e\u043b\u043d\u043e\u043c \u0437\u0430\u0440\u044f\u0434\u0435", true);

    @Override
    protected List<String> lines(HudContext context) {
        float strength = context.game.attackStrength;
        if (strength < 0.0f) {
            return context.preview ? AttackCooldown.one(Lang.tr("hud.attack.charge", "70%")) : new ArrayList<String>();
        }
        if (strength >= 1.0f && ((Boolean)this.hideFull.get(context)).booleanValue() && !context.preview) {
            return new ArrayList<String>();
        }
        return AttackCooldown.one(Lang.tr("hud.attack.charge", Math.round(Math.min(1.0f, strength) * 100.0f) + "%"));
    }
}

