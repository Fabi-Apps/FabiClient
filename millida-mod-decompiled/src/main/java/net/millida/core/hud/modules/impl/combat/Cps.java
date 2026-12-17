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
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="cps", name="CPS", description="\u041a\u043b\u0438\u043a\u0438 \u0432 \u0441\u0435\u043a\u0443\u043d\u0434\u0443: \u043b\u0435\u0432\u0430\u044f \u0438 \u043f\u0440\u0430\u0432\u0430\u044f \u043a\u043d\u043e\u043f\u043a\u0430", category=HudCategory.PVP, group=HudGroup.HUD, at={Anchor.TOP_LEFT}, x=2, y=16)
public final class Cps
extends TextModule {
    private final BoolSetting right = this.bool("right", "\u041f\u0440\u0430\u0432\u0430\u044f \u043a\u043d\u043e\u043f\u043a\u0430", true);
    private final BoolSetting label = this.bool("label", "\u041f\u043e\u0434\u043f\u0438\u0441\u044c", true);

    @Override
    protected List<String> lines(HudContext context) {
        int left = context.hud.leftCps(context.now);
        String value = (Boolean)this.right.get(context) != false ? left + " | " + context.hud.rightCps(context.now) : String.valueOf(left);
        return Cps.one((Boolean)this.label.get(context) != false ? value + " CPS" : value);
    }
}

