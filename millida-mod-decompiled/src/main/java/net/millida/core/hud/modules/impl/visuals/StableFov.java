/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="fov_dynamic", name="\u0421\u0442\u0430\u0431\u0438\u043b\u044c\u043d\u044b\u0439 FOV", description="\u041e\u0431\u0437\u043e\u0440 \u043d\u0435 \u0441\u043a\u0430\u0447\u0435\u0442 \u043e\u0442 \u0431\u0435\u0433\u0430, \u0441\u043a\u043e\u0440\u043e\u0441\u0442\u0438 \u0438 \u043d\u0430\u0442\u044f\u043d\u0443\u0442\u043e\u0433\u043e \u043b\u0443\u043a\u0430", category=HudCategory.CAMERA, group=HudGroup.VISUALS, capability="fov_dynamic")
public final class StableFov
extends HudModule {
    final IntSetting strength = this.slider("strength", "\u0421\u0438\u043b\u0430 \u044d\u0444\u0444\u0435\u043a\u0442\u0430", 0, 100, 5, 0, "%");
}

