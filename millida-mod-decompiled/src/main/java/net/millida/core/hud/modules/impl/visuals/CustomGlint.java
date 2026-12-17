/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.glint.GlintEffects;

@ModuleInfo(id="custom_glint", name="\u0411\u043b\u0435\u0441\u043a \u0437\u0430\u0447\u0430\u0440\u043e\u0432\u0430\u043d\u0438\u0439", description="\u0421\u0432\u043e\u0439 \u0446\u0432\u0435\u0442 \u043f\u0435\u0440\u0435\u043b\u0438\u0432\u043e\u0432 \u043d\u0430 \u0437\u0430\u0447\u0430\u0440\u043e\u0432\u0430\u043d\u043d\u044b\u0445 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430\u0445 \u0438 \u0431\u0440\u043e\u043d\u0435: \u043e\u0434\u0438\u043d \u0446\u0432\u0435\u0442, \u0433\u0440\u0430\u0434\u0438\u0435\u043d\u0442 \u0438\u043b\u0438 \u0440\u0430\u0434\u0443\u0433\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, premium=true, capability="visual.glint")
public final class CustomGlint
extends Visual {
    final ChoiceSetting colorMode = this.colorMode("gradient");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566401);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033);
    final IntSetting strength = this.slider("strength", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c", 20, 100, 10, 80, "%");
    final ChoiceSetting pattern = this.choice("pattern", "\u0423\u0437\u043e\u0440", "classic", GlintEffects.patterns());
    final ChoiceSetting foilOn = this.choice("foilOn", "\u0411\u043b\u0435\u0441\u043a \u043d\u0430", "enchanted", GlintEffects.foilTargets());

    public CustomGlint() {
        this.foilOn.visibleWhen(HudHooks.whenProvided("visual.glint_any"));
    }
}

