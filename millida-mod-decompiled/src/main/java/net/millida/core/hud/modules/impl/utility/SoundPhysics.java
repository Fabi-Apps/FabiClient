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

@ModuleInfo(id="sound_physics", name="\u0420\u0435\u0432\u0435\u0440\u0431\u0435\u0440\u0430\u0446\u0438\u044f \u0437\u0432\u0443\u043a\u0430", description="\u042d\u0445\u043e \u0432 \u043f\u0435\u0449\u0435\u0440\u0430\u0445 \u0438 \u0437\u0430\u043b\u0430\u0445, \u0433\u043b\u0443\u0445\u043e\u0439 \u0437\u0432\u0443\u043a \u0437\u0430 \u0441\u0442\u0435\u043d\u0430\u043c\u0438 \u0438 \u043f\u043e\u0434 \u0432\u043e\u0434\u043e\u0439", category=HudCategory.VISUAL, group=HudGroup.UTILITIES, capability="sound_physics")
public final class SoundPhysics
extends HudModule {
    final IntSetting reverb = this.slider("reverb", "\u042d\u0445\u043e", 0, 200, 5, 100, "%");
    final IntSetting occlusion = this.slider("occlusion", "\u0413\u043b\u0443\u0448\u0435\u043d\u0438\u0435 \u0441\u0442\u0435\u043d\u0430\u043c\u0438", 0, 200, 5, 100, "%");
    final BoolSetting water = this.bool("water", "\u0413\u043b\u0443\u0445\u043e\u0439 \u0437\u0432\u0443\u043a \u043f\u043e\u0434 \u0432\u043e\u0434\u043e\u0439", true);
}

