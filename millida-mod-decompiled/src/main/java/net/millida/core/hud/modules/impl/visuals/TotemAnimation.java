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
import net.millida.core.hud.visual.fx.totem.TotemScenes;

@ModuleInfo(id="totem_animation", name="\u0410\u043d\u0438\u043c\u0430\u0446\u0438\u044f \u0442\u043e\u0442\u0435\u043c\u0430", description="\u0422\u043e\u0442\u0435\u043c \u0431\u0435\u0441\u0441\u043c\u0435\u0440\u0442\u0438\u044f \u043b\u0435\u0442\u0438\u0442 \u043f\u043e \u044d\u043a\u0440\u0430\u043d\u0443 \u043f\u043e-\u0441\u0432\u043e\u0435\u043c\u0443: \u043a\u0440\u0443\u0433\u043e\u043c, \u0441\u043f\u0438\u0440\u0430\u043b\u044c\u044e, \u043a\u0443\u0432\u044b\u0440\u043a\u043e\u043c \u0438\u043b\u0438 \u0432 \u043f\u043e\u0440\u0442\u0430\u043b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.totem")
public final class TotemAnimation
extends Visual {
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "circle", "circle", "\u041a\u0440\u0443\u0433", "pulse", "\u041f\u0443\u043b\u044c\u0441", "spiral", "\u0421\u043f\u0438\u0440\u0430\u043b\u044c", "bounce", "\u041f\u0440\u044b\u0436\u043a\u0438", "wave", "\u0412\u043e\u043b\u043d\u0430", "flip", "\u041a\u0443\u0432\u044b\u0440\u043e\u043a", "drift", "\u0417\u0430\u043d\u043e\u0441", "blast", "\u0412\u0437\u0440\u044b\u0432", "portal", "\u041f\u043e\u0440\u0442\u0430\u043b");
    final IntSetting speed = this.slider("speed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    final BoolSetting burst = this.bool("burst", "\u0412\u0441\u043f\u044b\u0448\u043a\u0430 \u0432\u043e\u043a\u0440\u0443\u0433", true);
    final ChoiceSetting burstStyle = this.choice("burstStyle", "\u0412\u0438\u0434 \u0432\u0441\u043f\u044b\u0448\u043a\u0438", "classic", TotemScenes.choices()).plus(TotemScenes.plus());
    final ChoiceSetting sound = this.choice("sound", "\u0421\u0432\u043e\u0439 \u0437\u0432\u0443\u043a", "none", TotemScenes.sounds()).plus(TotemScenes.plusSounds());
    final ChoiceSetting colorMode = this.colorMode("gradient");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -11170);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -10566067);
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 5, "");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");

    public TotemAnimation() {
        this.burstStyle.visibleWhen(this.shown());
        this.colorMode.visibleWhen(this.tinted());
        this.color.visibleWhen(this.tinted());
        this.color2.visibleWhen(this.tinted());
        this.size.visibleWhen(this.shown());
        this.glow.visibleWhen(this.shown());
    }

    private Callable<Boolean> tinted() {
        return () -> (Boolean)this.burst.get() != false && !TotemScenes.ownColors((String)this.burstStyle.get());
    }

    private Callable<Boolean> shown() {
        return new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)TotemAnimation.this.burst.get();
            }
        };
    }
}

