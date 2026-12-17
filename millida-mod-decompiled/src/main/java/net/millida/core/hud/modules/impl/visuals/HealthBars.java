/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="health_bars", name="\u041f\u043e\u043b\u043e\u0441\u043a\u0438 \u0437\u0434\u043e\u0440\u043e\u0432\u044c\u044f", description="\u041f\u043e\u043b\u043e\u0441\u043a\u0430 \u043d\u0430\u0434 \u0433\u043e\u043b\u043e\u0432\u043e\u0439 \u0440\u0430\u043d\u0435\u043d\u044b\u0445 \u043c\u043e\u0431\u043e\u0432 \u0438 \u0438\u0433\u0440\u043e\u043a\u043e\u0432", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.health_bars")
public final class HealthBars
extends Visual {
    final ChoiceSetting when = this.choice("when", "\u041a\u043e\u0433\u0434\u0430 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c", "hurt_or_aim", "hurt", "\u0420\u0430\u043d\u0435\u043d", "aim", "\u0412 \u043f\u0440\u0438\u0446\u0435\u043b\u0435", "hurt_or_aim", "\u0420\u0430\u043d\u0435\u043d \u0438\u043b\u0438 \u0432 \u043f\u0440\u0438\u0446\u0435\u043b\u0435", "always", "\u0412\u0441\u0435\u0433\u0434\u0430");
    final BoolSetting players = this.bool("players", "\u0418\u0433\u0440\u043e\u043a\u0438", true);
    final BoolSetting mobs = this.bool("mobs", "\u041c\u043e\u0431\u044b", true);
    final IntSetting range = this.slider("range", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 8, 64, 4, 32, "\u0431\u043b.");
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 50, 200, 10, 100, "%");
    final BoolSetting gradient = this.bool("gradient", "\u041e\u0442 \u0437\u0435\u043b\u0451\u043d\u043e\u0433\u043e \u043a \u043a\u0440\u0430\u0441\u043d\u043e\u043c\u0443", true);
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566067);
    final BoolSetting chip = this.bool("chip", "\u041f\u0440\u043e\u0441\u0430\u0434\u043a\u0430 \u043f\u0440\u0438 \u0443\u0440\u043e\u043d\u0435", true);
    final BoolSetting absorption = this.bool("absorption", "\u041f\u043e\u0433\u043b\u043e\u0449\u0435\u043d\u0438\u0435 \u0437\u043e\u043b\u043e\u0442\u043e\u043c", true);

    public HealthBars() {
        this.color.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)HealthBars.this.gradient.get() == false;
            }
        });
    }
}

