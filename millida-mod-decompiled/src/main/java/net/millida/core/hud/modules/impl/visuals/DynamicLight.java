/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.visual.light.LightQuality;

@ModuleInfo(id="dynamic_light", name="\u0414\u0438\u043d\u0430\u043c\u0438\u0447\u0435\u0441\u043a\u0438\u0439 \u0441\u0432\u0435\u0442", description="\u0424\u0430\u043a\u0435\u043b \u0438\u043b\u0438 \u043b\u0430\u0432\u0430 \u0432 \u0440\u0443\u043a\u0435 \u043e\u0441\u0432\u0435\u0449\u0430\u044e\u0442 \u0432\u043e\u043a\u0440\u0443\u0433", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="dynamic_light")
public final class DynamicLight
extends HudModule {
    final IntSetting level = this.slider("level", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c", 1, 15, 1, 15, "");
    final BoolSetting held = this.bool("held", "\u041f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u0432 \u0440\u0443\u043a\u0430\u0445", true);
    final BoolSetting dropped = this.bool("dropped", "\u041f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u043d\u0430 \u0437\u0435\u043c\u043b\u0435", true);
    final BoolSetting mobs = this.bool("mobs", "\u0413\u043e\u0440\u044f\u0449\u0438\u0435 \u0441\u0443\u0449\u0435\u0441\u0442\u0432\u0430", true);
    final BoolSetting underwater = this.bool("underwater", "\u0424\u0430\u043a\u0435\u043b\u044b \u043f\u043e\u0434 \u0432\u043e\u0434\u043e\u0439", false);
    final ModeSetting<LightQuality> quality = this.mode("quality", "\u041f\u043b\u0430\u0432\u043d\u043e\u0441\u0442\u044c", LightQuality.class, LightQuality.MEDIUM);
    final ChoiceSetting tint = this.choice("tint", "\u0426\u0432\u0435\u0442\u043d\u043e\u0439 \u0441\u0432\u0435\u0442", "off", "off", "\u041d\u0435\u0442", "source", "\u041f\u043e \u0438\u0441\u0442\u043e\u0447\u043d\u0438\u043a\u0443").plus("source");
    final BoolSetting tintBlocks = this.bool("tintBlocks", "\u0426\u0432\u0435\u0442 \u0443 \u0444\u0430\u043a\u0435\u043b\u043e\u0432 \u0438 \u043b\u0430\u043c\u043f \u0440\u044f\u0434\u043e\u043c", true);
    final IntSetting tintStrength = this.slider("tintStrength", "\u0421\u0438\u043b\u0430 \u0446\u0432\u0435\u0442\u0430", 10, 100, 10, 60, "%");

    public DynamicLight() {
        Callable<Boolean> drawn = HudHooks.whenProvided("visual.world");
        Callable<Boolean> colored = () -> (Boolean)drawn.call() != false && "source".equals(this.tint.get());
        this.tint.visibleWhen(drawn);
        this.tintBlocks.visibleWhen(colored);
        this.tintStrength.visibleWhen(colored);
    }
}

