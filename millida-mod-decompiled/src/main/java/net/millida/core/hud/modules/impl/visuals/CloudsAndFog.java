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
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="clouds_fog", name="\u041e\u0431\u043b\u0430\u043a\u0430 \u0438 \u0442\u0443\u043c\u0430\u043d", description="\u041c\u044f\u0433\u043a\u0438\u0435 \u043e\u0431\u044a\u0451\u043c\u043d\u044b\u0435 \u043e\u0431\u043b\u0430\u043a\u0430 \u0438 \u0442\u0443\u043c\u0430\u043d \u043f\u043e \u0431\u0438\u043e\u043c\u0443: \u0434\u044b\u043c\u043a\u0430 \u0432 \u043f\u0443\u0441\u0442\u044b\u043d\u0435, \u0442\u0443\u043c\u0430\u043d \u043d\u0430 \u0431\u043e\u043b\u043e\u0442\u0435, \u0440\u043e\u0437\u043e\u0432\u044b\u0439 \u0443 \u0432\u0438\u0448\u0435\u043d", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.atmosphere")
public final class CloudsAndFog
extends Visual {
    final BoolSetting clouds = this.bool("clouds", "\u041e\u0431\u043b\u0430\u043a\u0430", true);
    final IntSetting amount = this.slider("amount", "\u041e\u0431\u043b\u0430\u0447\u043d\u043e\u0441\u0442\u044c", 10, 100, 10, 50, "%");
    final IntSetting height = this.slider("height", "\u0412\u044b\u0441\u043e\u0442\u0430 \u043e\u0431\u043b\u0430\u043a\u043e\u0432", 64, 320, 8, 192, "");
    final IntSetting wind = this.slider("wind", "\u0412\u0435\u0442\u0435\u0440", 0, 10, 1, 3, "");
    final BoolSetting shadows = this.bool("shadows", "\u0422\u0435\u043d\u0438 \u043e\u0442 \u043e\u0431\u043b\u0430\u043a\u043e\u0432", false);
    final IntSetting shadowStrength = this.slider("shadowStrength", "\u0413\u0443\u0441\u0442\u043e\u0442\u0430 \u0442\u0435\u043d\u0435\u0439", 10, 100, 10, 60, "%");
    final BoolSetting fog = this.bool("fog", "\u0422\u0443\u043c\u0430\u043d \u043f\u043e \u0431\u0438\u043e\u043c\u0443", true);
    final IntSetting fogStrength = this.slider("fogStrength", "\u0421\u0438\u043b\u0430 \u0442\u0443\u043c\u0430\u043d\u0430", 10, 100, 10, 60, "%");

    public CloudsAndFog() {
        final Callable<Boolean> provided = HudHooks.whenProvided("visual.clouds");
        Callable<Boolean> shaded = HudHooks.whenProvided("visual.cloud_shadows");
        Callable<Boolean> shown = new Callable<Boolean>(){

            @Override
            public Boolean call() throws Exception {
                return (Boolean)provided.call() != false && CloudsAndFog.this.clouds.on();
            }
        };
        this.clouds.visibleWhen(provided);
        this.amount.visibleWhen(shown);
        this.height.visibleWhen(shown);
        this.wind.visibleWhen(shown);
        Callable<Boolean> shadowed = () -> (Boolean)shown.call() != false && (Boolean)shaded.call() != false;
        this.shadows.visibleWhen(shadowed);
        this.shadowStrength.visibleWhen(() -> (Boolean)shadowed.call() != false && (Boolean)this.shadows.get() != false);
        this.fogStrength.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return CloudsAndFog.this.fog.on();
            }
        });
    }
}

