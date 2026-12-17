/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="motion_blur", name="\u0420\u0430\u0437\u043c\u044b\u0442\u0438\u0435 \u0434\u0432\u0438\u0436\u0435\u043d\u0438\u044f", description="\u0428\u043b\u0435\u0439\u0444 \u043f\u0440\u0438 \u043f\u043e\u0432\u043e\u0440\u043e\u0442\u0435 \u043a\u0430\u043c\u0435\u0440\u044b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="motion_blur")
public final class MotionBlur
extends HudModule {
    final IntSetting strength = this.slider("strength", "\u0421\u0438\u043b\u0430", 1, 10, 1, 4, "");
}

