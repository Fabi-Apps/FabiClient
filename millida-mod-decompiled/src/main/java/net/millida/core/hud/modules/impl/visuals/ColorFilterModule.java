/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.post.ColorFilter;

@ModuleInfo(id="color_filter", name="\u0424\u0438\u043b\u044c\u0442\u0440 \u0446\u0432\u0435\u0442\u0430", description="\u0414\u043b\u044f \u0434\u0430\u043b\u044c\u0442\u043e\u043d\u0438\u043a\u043e\u0432: \u0446\u0432\u0435\u0442\u0430, \u043a\u043e\u0442\u043e\u0440\u044b\u0435 \u0433\u043b\u0430\u0437 \u043f\u0443\u0442\u0430\u0435\u0442, \u0441\u0434\u0432\u0438\u0433\u0430\u044e\u0442\u0441\u044f \u0432 \u0442\u0435, \u0447\u0442\u043e \u043e\u043d \u0440\u0430\u0437\u043b\u0438\u0447\u0430\u0435\u0442. \u0418\u043b\u0438 \u0447\u0451\u0440\u043d\u043e-\u0431\u0435\u043b\u0430\u044f \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.post_fx")
public final class ColorFilterModule
extends HudModule {
    final ChoiceSetting mode = this.choice("mode", "\u0412\u0438\u0434", "deutan", ColorFilter.choices());
    final IntSetting strength = this.slider("strength", "\u0421\u0438\u043b\u0430", 10, 100, 10, 100, "%");
}

