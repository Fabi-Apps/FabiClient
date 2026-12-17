/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.hand.HandFxLook;

@ModuleInfo(id="hand_shaders", name="\u0428\u0435\u0439\u0434\u0435\u0440\u043d\u044b\u0435 \u0440\u0443\u043a\u0438", description="\u0420\u0443\u043a\u0438 \u0438 \u043f\u0440\u0435\u0434\u043c\u0435\u0442 \u0432 \u0440\u0443\u043a\u0430\u0445 \u0438\u0437 \u0441\u0442\u0435\u043a\u043b\u0430, \u0434\u044b\u043c\u0430, \u0430\u0432\u0440\u043e\u0440\u044b \u0438\u043b\u0438 \u043a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u0430, \u0441\u043e \u0441\u0432\u0435\u0442\u044f\u0449\u0438\u043c\u0441\u044f \u043a\u043e\u043d\u0442\u0443\u0440\u043e\u043c", category=HudCategory.VISUAL, group=HudGroup.VISUALS, premium=true, capability="visual.hand_fx")
public final class HandShaders
extends Visual {
    final ChoiceSetting style = this.choice("style", "\u042d\u0444\u0444\u0435\u043a\u0442", "aurora", HandFxLook.styles());
    final ChoiceSetting colorMode = this.colorMode("gradient");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566401);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033);
    final IntSetting intensity = this.slider("intensity", "\u0421\u0438\u043b\u0430", 10, 200, 10, 100, "%");
    final IntSetting speed = this.slider("speed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c", 10, 400, 10, 100, "%");
    final BoolSetting outline = this.bool("outline", "\u0421\u0432\u0435\u0442\u044f\u0449\u0438\u0439\u0441\u044f \u043a\u043e\u043d\u0442\u0443\u0440", true);
    final IntSetting thickness = this.slider("thickness", "\u0422\u043e\u043b\u0449\u0438\u043d\u0430 \u043a\u043e\u043d\u0442\u0443\u0440\u0430", 1, 8, 1, 2, "");
    final IntSetting softness = this.slider("softness", "\u041c\u044f\u0433\u043a\u043e\u0441\u0442\u044c \u043a\u043e\u043d\u0442\u0443\u0440\u0430", 1, 10, 1, 4, "");
    final BoolSetting stars = this.bool("stars", "\u0417\u0432\u0451\u0437\u0434\u044b \u043d\u0430 \u043a\u043e\u043d\u0442\u0443\u0440\u0435", true);
    final BoolSetting itemsOnly = this.bool("itemsOnly", "\u0422\u043e\u043b\u044c\u043a\u043e \u0441 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u043c \u0432 \u0440\u0443\u043a\u0435", false);

    public HandShaders() {
        this.color2.visibleWhen(() -> "gradient".equals(this.colorMode.get()));
        this.thickness.visibleWhen(() -> (Boolean)this.outline.get() != false || "outline".equals(this.style.get()));
        this.softness.visibleWhen(() -> (Boolean)this.outline.get() != false || "outline".equals(this.style.get()));
        this.stars.visibleWhen(() -> (Boolean)this.outline.get() != false || "outline".equals(this.style.get()));
    }
}

