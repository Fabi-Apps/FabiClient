/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.world.FogStyle;

@ModuleInfo(id="atmosphere", name="\u0410\u0442\u043c\u043e\u0441\u0444\u0435\u0440\u0430", description="\u0421\u0432\u043e\u0439 \u043e\u0442\u0442\u0435\u043d\u043e\u043a \u043d\u0435\u0431\u0430 \u0438 \u0442\u0443\u043c\u0430\u043d\u0430: \u043e\u0434\u043d\u043e\u0442\u043e\u043d\u043d\u044b\u0439, \u043f\u0435\u0440\u0435\u043b\u0438\u0432\u0430\u044e\u0449\u0438\u0439\u0441\u044f, \u0442\u0443\u043c\u0430\u043d-\u0430\u0432\u0440\u043e\u0440\u0430 \u0438\u043b\u0438 \u0447\u0451\u0440\u043d\u0430\u044f \u0434\u044b\u0440\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.atmosphere")
public final class Atmosphere
extends Visual {
    final BoolSetting sky = this.bool("sky", "\u041e\u0442\u0442\u0435\u043d\u043e\u043a \u043d\u0435\u0431\u0430", true);
    final ColorSetting skyColor = this.tint("skyColor", "\u0426\u0432\u0435\u0442 \u043d\u0435\u0431\u0430", -4748033);
    final IntSetting skyStrength = this.slider("skyStrength", "\u0421\u0438\u043b\u0430 \u043e\u0442\u0442\u0435\u043d\u043a\u0430 \u043d\u0435\u0431\u0430", 10, 100, 10, 50, "%");
    final BoolSetting fog = this.bool("fog", "\u041e\u0442\u0442\u0435\u043d\u043e\u043a \u0442\u0443\u043c\u0430\u043d\u0430", true);
    final ChoiceSetting fogStyle = this.choice("fogStyle", "\u0412\u0438\u0434 \u0442\u0443\u043c\u0430\u043d\u0430", "solid", "solid", "\u041e\u0434\u043d\u043e\u0442\u043e\u043d\u043d\u044b\u0439", "gradient", "\u041f\u0435\u0440\u0435\u043b\u0438\u0432\u0430\u044e\u0449\u0438\u0439\u0441\u044f", "aurora", "\u0410\u0432\u0440\u043e\u0440\u0430", "blackhole", "\u0427\u0451\u0440\u043d\u0430\u044f \u0434\u044b\u0440\u0430").plus(FogStyle.plus());
    final ColorSetting fogColor = this.tint("fogColor", "\u0426\u0432\u0435\u0442 \u0442\u0443\u043c\u0430\u043d\u0430", -37986);
    final ColorSetting fogColor2 = this.tint("fogColor2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442 \u0442\u0443\u043c\u0430\u043d\u0430", -10566401);
    final IntSetting fogStrength = this.slider("fogStrength", "\u0421\u0438\u043b\u0430 \u043e\u0442\u0442\u0435\u043d\u043a\u0430 \u0442\u0443\u043c\u0430\u043d\u0430", 10, 100, 10, 50, "%");
    final IntSetting fogDistance = this.slider("fogDistance", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0442\u0443\u043c\u0430\u043d\u0430", 20, 100, 5, 100, "%");
    final BoolSetting waterDepth = this.bool("waterDepth", "\u0412\u043e\u0434\u0430 \u0442\u0435\u043c\u043d\u0435\u0435 \u043d\u0430 \u0433\u043b\u0443\u0431\u0438\u043d\u0435", false);
    final IntSetting waterStrength = this.slider("waterStrength", "\u0421\u0438\u043b\u0430 \u0433\u043b\u0443\u0431\u0438\u043d\u044b", 10, 100, 10, 60, "%");

    public Atmosphere() {
        Callable<Boolean> depth = HudHooks.whenProvided("visual.water_depth");
        this.waterDepth.visibleWhen(depth);
        this.waterStrength.visibleWhen(() -> (Boolean)depth.call() != false && (Boolean)this.waterDepth.get() != false);
        this.fogStyle.visibleWhen(() -> (Boolean)this.fog.get());
        this.fogColor.visibleWhen(() -> (Boolean)this.fog.get() != false && !"aurora".equals(this.fogStyle.get()) && !"blackhole".equals(this.fogStyle.get()));
        this.fogColor2.visibleWhen(() -> (Boolean)this.fog.get() != false && ("gradient".equals(this.fogStyle.get()) || "blackhole".equals(this.fogStyle.get())));
    }
}

