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

@ModuleInfo(id="effect_particles", name="\u0427\u0430\u0441\u0442\u0438\u0446\u044b \u044d\u0444\u0444\u0435\u043a\u0442\u043e\u0432", description="\u0421\u0432\u043e\u0438 \u0447\u0430\u0441\u0442\u0438\u0446\u044b \u0443 \u044d\u0444\u0444\u0435\u043a\u0442\u043e\u0432 \u0437\u0435\u043b\u0438\u0439, \u0443\u0441\u0442\u0430\u043d\u043e\u0432\u043a\u0438 \u0431\u043b\u043e\u043a\u0430, \u0432\u043e\u0441\u043a\u0430 \u0438 \u043e\u0431\u0442\u0451\u0441\u044b\u0432\u0430\u043d\u0438\u044f", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.world")
public final class EffectParticles
extends Visual {
    final IntSetting density = this.slider("density", "\u041f\u043b\u043e\u0442\u043d\u043e\u0441\u0442\u044c", 1, 10, 1, 4, "");
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 5, "");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 50, "%");
    final BoolSetting firstPerson = this.bool("firstPerson", "\u0412\u0438\u0434\u043d\u043e \u043e\u0442 \u043f\u0435\u0440\u0432\u043e\u0433\u043e \u043b\u0438\u0446\u0430", false);
    final BoolSetting place = this.bool("place", "\u0423\u0441\u0442\u0430\u043d\u043e\u0432\u043a\u0430 \u0431\u043b\u043e\u043a\u0430", true);
    final BoolSetting wax = this.bool("wax", "\u0412\u043e\u0441\u043a \u0438 \u043e\u0447\u0438\u0441\u0442\u043a\u0430 \u043c\u0435\u0434\u0438", true);
    final BoolSetting strip = this.bool("strip", "\u041e\u0431\u0442\u0451\u0441\u044b\u0432\u0430\u043d\u0438\u0435 \u0431\u0440\u0451\u0432\u0435\u043d", true);

    public EffectParticles() {
        Callable<Boolean> events = HudHooks.whenProvided("visual.block_events");
        this.place.visibleWhen(events);
        this.wax.visibleWhen(events);
        this.strip.visibleWhen(events);
    }
}

