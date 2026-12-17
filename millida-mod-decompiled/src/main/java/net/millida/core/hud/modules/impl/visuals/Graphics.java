/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="graphics", name="\u0413\u0440\u0430\u0444\u0438\u043a\u0430", description="\u0428\u0435\u0439\u0434\u0435\u0440\u044b \u0431\u0435\u0437 \u0448\u0435\u0439\u0434\u0435\u0440\u043f\u0430\u043a\u0430: \u0440\u0435\u0437\u043a\u043e\u0441\u0442\u044c, \u0441\u0432\u0435\u0447\u0435\u043d\u0438\u0435 \u044f\u0440\u043a\u043e\u0433\u043e, \u043c\u0443\u043b\u044c\u0442\u044f\u0448\u043d\u044b\u0439 \u0440\u0435\u0436\u0438\u043c, \u0433\u043b\u0443\u0431\u0438\u043d\u0430 \u0440\u0435\u0437\u043a\u043e\u0441\u0442\u0438 \u0438 \u043a\u0430\u043f\u043b\u0438 \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435. \u0421 \u0448\u0435\u0439\u0434\u0435\u0440\u043f\u0430\u043a\u043e\u043c \u0432\u044b\u043a\u043b\u044e\u0447\u0430\u0435\u0442\u0441\u044f", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.post_fx")
public final class Graphics
extends Visual {
    final IntSetting sharpen = this.slider("sharpen", "\u0420\u0435\u0437\u043a\u043e\u0441\u0442\u044c", 0, 100, 10, 40, "%");
    final ChoiceSetting bloom = this.choice("bloom", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435 \u044f\u0440\u043a\u043e\u0433\u043e", "off", "off", "\u0412\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u043e", "soft", "\u041c\u044f\u0433\u043a\u043e\u0435", "bright", "\u042f\u0440\u043a\u043e\u0435").plus("soft", "bright");
    final IntSetting bloomStrength = this.slider("bloomStrength", "\u0421\u0438\u043b\u0430 \u0441\u0432\u0435\u0447\u0435\u043d\u0438\u044f", 10, 100, 10, 50, "%");
    final ChoiceSetting toon = this.choice("toon", "\u041c\u0443\u043b\u044c\u0442\u044f\u0448\u043d\u044b\u0439 \u0440\u0435\u0436\u0438\u043c", "off", "off", "\u0412\u044b\u043a\u043b\u044e\u0447\u0435\u043d", "outline", "\u041a\u043e\u043d\u0442\u0443\u0440\u044b", "cartoon", "\u041a\u043e\u043d\u0442\u0443\u0440\u044b \u0438 \u0446\u0432\u0435\u0442 \u0434\u043d\u044f").plus("outline", "cartoon");
    final ChoiceSetting dof = this.choice("dof", "\u0413\u043b\u0443\u0431\u0438\u043d\u0430 \u0440\u0435\u0437\u043a\u043e\u0441\u0442\u0438", "off", "off", "\u0412\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u0430", "far", "\u0420\u0430\u0437\u043c\u044b\u0442\u0438\u0435 \u0434\u0430\u043b\u0438", "focus", "\u0424\u043e\u043a\u0443\u0441 \u043f\u043e \u043f\u0440\u0438\u0446\u0435\u043b\u0443").plus("far", "focus");
    final IntSetting dofStrength = this.slider("dofStrength", "\u0421\u0438\u043b\u0430", 10, 100, 10, 70, "%");
    final IntSetting dofFocus = this.slider("dofFocus", "\u0424\u043e\u043a\u0443\u0441", 0, 100, 10, 40, "%");
    final ChoiceSetting drops = this.choice("drops", "\u041a\u0430\u043f\u043b\u0438 \u0438 \u0438\u043d\u0435\u0439 \u043d\u0430 \u044d\u043a\u0440\u0430\u043d\u0435", "off", "off", "\u0412\u044b\u043a\u043b\u044e\u0447\u0435\u043d\u044b", "weather", "\u041f\u043e \u043f\u043e\u0433\u043e\u0434\u0435").plus("weather");

    public Graphics() {
        this.bloomStrength.visibleWhen(() -> !"off".equals(this.bloom.get()));
        this.dofStrength.visibleWhen(() -> !"off".equals(this.dof.get()));
        this.dofFocus.visibleWhen(() -> "focus".equals(this.dof.get()));
    }
}

