/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="footsteps", name="\u0428\u0430\u0433\u0438 \u043f\u043e \u043c\u0430\u0442\u0435\u0440\u0438\u0430\u043b\u0430\u043c", description="\u0428\u0430\u0433, \u0431\u0435\u0433, \u043f\u0440\u0438\u0437\u0435\u043c\u043b\u0435\u043d\u0438\u0435 \u0438 \u0431\u0440\u043e\u0434 \u0437\u0432\u0443\u0447\u0430\u0442 \u043f\u043e-\u0441\u0432\u043e\u0435\u043c\u0443 \u043d\u0430 \u043a\u0430\u0436\u0434\u043e\u043c \u043c\u0430\u0442\u0435\u0440\u0438\u0430\u043b\u0435", category=HudCategory.VISUAL, group=HudGroup.UTILITIES, capability="footsteps")
public final class MaterialFootsteps
extends HudModule {
    final IntSetting volume = this.slider("volume", "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c", 0, 200, 5, 100, "%");
    final BoolSetting others = this.bool("others", "\u0428\u0430\u0433\u0438 \u0434\u0440\u0443\u0433\u0438\u0445 \u0438\u0433\u0440\u043e\u043a\u043e\u0432", false);
}

