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
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="eating_animation", name="\u0415\u0434\u0430 \u0432 \u0440\u0443\u043a\u0435", description="\u0415\u0434\u0430 \u0443\u043c\u0435\u043d\u044c\u0448\u0430\u0435\u0442\u0441\u044f \u0441 \u043a\u0430\u0436\u0434\u044b\u043c \u0443\u043a\u0443\u0441\u043e\u043c \u0438 \u0441\u044b\u043f\u043b\u0435\u0442 \u043a\u0440\u043e\u0448\u043a\u0430\u043c\u0438, \u0431\u0443\u0442\u044b\u043b\u043a\u0430 \u0437\u0430\u043f\u0440\u043e\u043a\u0438\u0434\u044b\u0432\u0430\u0435\u0442\u0441\u044f \u043f\u043e \u043c\u0435\u0440\u0435 \u043f\u0438\u0442\u044c\u044f", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.eating")
public final class EatingAnimation
extends Visual {
    final IntSetting bites = this.slider("bites", "\u0423\u043a\u0443\u0441\u043e\u0432", 2, 8, 1, 4, "");
    final IntSetting shrink = this.slider("shrink", "\u0423\u043c\u0435\u043d\u044c\u0448\u0435\u043d\u0438\u0435 \u043a \u043a\u043e\u043d\u0446\u0443", 0, 90, 10, 60, "%");
    final BoolSetting crumbs = this.bool("crumbs", "\u041a\u0440\u043e\u0448\u043a\u0438", true);
    final IntSetting crumbAmount = this.slider("crumbAmount", "\u041a\u0440\u043e\u0448\u0435\u043a \u0437\u0430 \u0443\u043a\u0443\u0441", 1, 10, 1, 4, "");
    final BoolSetting chew = this.bool("chew", "\u0416\u0435\u0432\u0430\u043d\u0438\u0435", true);
    final BoolSetting drinks = this.bool("drinks", "\u0417\u0435\u043b\u044c\u044f \u0438 \u043d\u0430\u043f\u0438\u0442\u043a\u0438", true);

    public EatingAnimation() {
        this.crumbAmount.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)EatingAnimation.this.crumbs.get();
            }
        });
    }
}

