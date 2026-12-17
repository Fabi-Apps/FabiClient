/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.visual.ArmorTint;

@ModuleInfo(id="armor_color", name="\u0426\u0432\u0435\u0442 \u0431\u0440\u043e\u043d\u0438", description="\u041f\u0435\u0440\u0435\u043a\u0440\u0430\u0448\u0438\u0432\u0430\u0435\u0442 \u0431\u0440\u043e\u043d\u044e \u0432 \u043e\u0434\u0438\u043d \u0446\u0432\u0435\u0442, \u0433\u0440\u0430\u0434\u0438\u0435\u043d\u0442 \u043e\u0442 \u0448\u043b\u0435\u043c\u0430 \u043a \u0431\u043e\u0442\u0438\u043d\u043a\u0430\u043c, \u043f\u0435\u0440\u0435\u043b\u0438\u0432\u0430\u043d\u0438\u0435 \u0438\u043b\u0438 \u043f\u043e \u043f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u0438", category=HudCategory.VISUAL, group=HudGroup.VISUALS, premium=true, capability="visual.armor_color")
public final class ArmorColor
extends Visual {
    final ChoiceSetting who = this.choice("who", "\u041a\u043e\u043c\u0443", "self", ArmorTint.who());
    final ChoiceSetting style = this.choice("style", "\u041e\u043a\u0440\u0430\u0441\u043a\u0430", "gradient", ArmorTint.styles());
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -38050);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033);

    public ArmorColor() {
        this.color.visibleWhen(() -> !"chroma".equals(this.style.get()) && !"durability".equals(this.style.get()));
        this.color2.visibleWhen(() -> "gradient".equals(this.style.get()) || "flow".equals(this.style.get()));
    }
}

