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
import net.millida.core.hud.visual.sky.SkyPresets;

@ModuleInfo(id="sky", name="\u041d\u0435\u0431\u043e", description="\u0416\u0438\u0432\u043e\u0435 \u043d\u0435\u0431\u043e: \u0442\u0443\u043c\u0430\u043d\u043d\u043e\u0441\u0442\u044c, \u0441\u0438\u044f\u043d\u0438\u0435, \u0437\u0430\u043a\u0430\u0442, \u043b\u0430\u0432\u0430, \u043a\u043e\u0441\u043c\u043e\u0441 \u0438 \u0434\u0440\u0443\u0433\u0438\u0435 \u0432\u0438\u0434\u044b, \u0437\u0432\u0451\u0437\u0434\u044b, \u0441\u043e\u0437\u0432\u0435\u0437\u0434\u0438\u044f \u0438 \u043c\u0435\u0442\u0435\u043e\u0440\u044b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.sky")
public final class Sky
extends Visual {
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434 \u043d\u0435\u0431\u0430", "nebula", "nebula", "\u0422\u0443\u043c\u0430\u043d\u043d\u043e\u0441\u0442\u044c", "aurora", "\u0421\u0435\u0432\u0435\u0440\u043d\u043e\u0435 \u0441\u0438\u044f\u043d\u0438\u0435", "vortex", "\u0412\u0438\u0445\u0440\u044c", "galaxy", "\u041c\u043b\u0435\u0447\u043d\u044b\u0439 \u043f\u0443\u0442\u044c", "clouds", "\u041e\u0431\u043b\u0430\u043a\u0430", "gradient", "\u0413\u0440\u0430\u0434\u0438\u0435\u043d\u0442", "sunset", "\u0417\u0430\u043a\u0430\u0442", "moonlit", "\u041b\u0443\u043d\u043d\u0430\u044f \u043d\u043e\u0447\u044c", "lava", "\u041b\u0430\u0432\u0430", "embers", "\u0423\u0433\u043b\u0438", "void", "\u041f\u0443\u0441\u0442\u043e\u0442\u0430", "juice", "\u0421\u043e\u0447\u043d\u043e\u0435", "ethereal", "\u042d\u0444\u0438\u0440\u043d\u043e\u0435", "space", "\u041a\u043e\u0441\u043c\u043e\u0441").plus(SkyPresets.plus());
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -4748033);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -10566401);
    final IntSetting strength = this.slider("strength", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c", 10, 100, 10, 70, "%");
    final IntSetting speed = this.slider("speed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c", 1, 10, 1, 4, "");
    final BoolSetting stars = this.bool("stars", "\u0417\u0432\u0451\u0437\u0434\u044b", true);
    final IntSetting starCount = this.slider("starCount", "\u0427\u0438\u0441\u043b\u043e \u0437\u0432\u0451\u0437\u0434", 1, 10, 1, 5, "");
    final BoolSetting meteors = this.bool("meteors", "\u041f\u0430\u0434\u0430\u044e\u0449\u0438\u0435 \u0437\u0432\u0451\u0437\u0434\u044b", true);
    final ChoiceSetting constellations = this.choice("constellations", "\u0421\u043e\u0437\u0432\u0435\u0437\u0434\u0438\u044f", "off", "off", "\u041d\u0435\u0442", "classic", "\u0417\u0432\u0451\u0437\u0434\u043d\u0430\u044f \u043a\u0430\u0440\u0442\u0430", "friends", "\u041d\u0435\u0431\u043e \u0434\u0440\u0443\u0437\u0435\u0439").plus("friends");
    final BoolSetting friendStar = this.bool("friendStar", "\u0417\u0432\u0435\u0437\u0434\u0430, \u043a\u043e\u0433\u0434\u0430 \u0434\u0440\u0443\u0433 \u0437\u0430\u0445\u043e\u0434\u0438\u0442", true);
    final BoolSetting tone = this.bool("tone", "\u041e\u043a\u0440\u0430\u0441\u0438\u0442\u044c \u043d\u0435\u0431\u043e", true);
    final IntSetting day = this.slider("day", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c \u0434\u043d\u0451\u043c", 0, 100, 10, 30, "%");

    public Sky() {
        Callable<Boolean> ownColors = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return !SkyPresets.has((String)Sky.this.style.get());
            }
        };
        this.color.visibleWhen(ownColors);
        this.color2.visibleWhen(ownColors);
        this.friendStar.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return "friends".equals(Sky.this.constellations.get());
            }
        });
    }
}

