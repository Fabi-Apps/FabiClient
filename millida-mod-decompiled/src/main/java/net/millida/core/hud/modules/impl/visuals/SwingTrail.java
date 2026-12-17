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
import net.millida.core.hud.setting.Setting;

@ModuleInfo(id="swing_trail", name="\u0421\u043b\u0435\u0434 \u043c\u0435\u0447\u0430", description="\u0421\u0432\u0435\u0442\u044f\u0449\u0430\u044f\u0441\u044f \u043b\u0435\u043d\u0442\u0430 \u0437\u0430 \u043a\u043b\u0438\u043d\u043a\u043e\u043c \u043f\u0440\u0438 \u0432\u0437\u043c\u0430\u0445\u0435: \u0446\u0432\u0435\u0442 \u043f\u043e \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430 \u0432 \u0440\u0443\u043a\u0435, \u0442\u0430\u0435\u0442 \u0437\u0430 \u0434\u043e\u043b\u0438 \u0441\u0435\u043a\u0443\u043d\u0434\u044b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, cosmetic=true, capability="visual.particles")
public final class SwingTrail
extends Visual {
    final ChoiceSetting source = this.choice("source", "\u0426\u0432\u0435\u0442", "rarity", "rarity", "\u041f\u043e \u0440\u0435\u0434\u043a\u043e\u0441\u0442\u0438 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430", "own", "\u0421\u0432\u043e\u0439");
    final ChoiceSetting colorMode = this.own(this.colorMode("gradient"));
    final ColorSetting color = this.own(this.tint("color", "\u0426\u0432\u0435\u0442", -10566401));
    final ColorSetting color2 = this.own(this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033));
    final IntSetting life = this.slider("life", "\u0422\u0430\u0435\u0442 \u0437\u0430", 200, 400, 20, 300, " \u043c\u0441");
    final IntSetting width = this.slider("width", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430", 1, 10, 1, 5, "");
    final IntSetting opacity = this.slider("opacity", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c", 10, 100, 10, 90, "%");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");
    final BoolSetting weaponsOnly = this.bool("weaponsOnly", "\u0422\u043e\u043b\u044c\u043a\u043e \u043e\u0440\u0443\u0436\u0438\u0435", true);
    final BoolSetting firstPerson = this.bool("firstPerson", "\u0412\u0438\u0434\u043d\u043e \u043e\u0442 \u043f\u0435\u0440\u0432\u043e\u0433\u043e \u043b\u0438\u0446\u0430", true);

    private <T extends Setting<?>> T own(T setting) {
        setting.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return "own".equals(SwingTrail.this.source.get());
            }
        });
        return setting;
    }
}

