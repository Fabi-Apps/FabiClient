/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.post.PostLook;

@ModuleInfo(id="color_saturation", name="\u041d\u0430\u0441\u044b\u0449\u0435\u043d\u043d\u043e\u0441\u0442\u044c \u0446\u0432\u0435\u0442\u0430", description="\u0421\u0438\u043b\u0430 \u0446\u0432\u0435\u0442\u0430 \u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0438 \u0438\u0433\u0440\u044b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="color_saturation")
public final class ColorSaturation
extends HudModule {
    final IntSetting saturation = this.slider("saturation", "\u041d\u0430\u0441\u044b\u0449\u0435\u043d\u043d\u043e\u0441\u0442\u044c", 0, 200, 10, 130, "%");
    final IntSetting contrast = this.slider("contrast", "\u041a\u043e\u043d\u0442\u0440\u0430\u0441\u0442", 50, 150, 10, 100, "%");
    final ChoiceSetting look = this.choice("look", "\u041e\u0431\u0440\u0430\u0437", "none", PostLook.choices()).plus(PostLook.plusChoices());
    final IntSetting lookStrength = this.slider("lookStrength", "\u0421\u0438\u043b\u0430 \u043e\u0431\u0440\u0430\u0437\u0430", 10, 100, 10, 90, "%");

    public ColorSaturation() {
        this.look.visibleWhen(HudHooks.whenProvided("visual.post_fx"));
        this.lookStrength.visibleWhen(HudHooks.whenProvided("visual.post_fx"));
    }
}

