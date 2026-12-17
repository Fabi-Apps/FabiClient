/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="third_person_anims", name="\u0410\u043d\u0438\u043c\u0430\u0446\u0438\u0438 \u043f\u0435\u0440\u0441\u043e\u043d\u0430\u0436\u0430", description="\u0415\u0434\u0430, \u043a\u0430\u0440\u0442\u0430, \u0444\u0430\u043a\u0435\u043b, \u043b\u0435\u0441\u0442\u043d\u0438\u0446\u0430 \u0438 \u043b\u043e\u0434\u043a\u0430 \u0432\u0438\u0434\u043d\u044b \u043d\u0430 \u043c\u043e\u0434\u0435\u043b\u0438 \u0438\u0433\u0440\u043e\u043a\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.body_anims")
public final class ThirdPersonAnims
extends HudModule {
    final BoolSetting eating = this.bool("eating", "\u0415\u0434\u0430 \u0438 \u043f\u0438\u0442\u044c\u0451", true);
    final BoolSetting held = this.bool("held", "\u041f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u0432 \u0440\u0443\u043a\u0430\u0445", true);
    final BoolSetting ladder = this.bool("ladder", "\u041b\u0435\u0441\u0442\u043d\u0438\u0446\u0430", true);
    final BoolSetting vehicles = this.bool("vehicles", "\u041b\u043e\u0434\u043a\u0430 \u0438 \u0432\u0435\u0440\u0445\u043e\u0432\u0430\u044f \u0435\u0437\u0434\u0430", true);
    final BoolSetting falling = this.bool("falling", "\u041f\u0430\u0434\u0435\u043d\u0438\u0435", true);
    final IntSetting smoothing = this.slider("smoothing", "\u041f\u043b\u0430\u0432\u043d\u043e\u0441\u0442\u044c", 0, 100, 5, 60, "%");
}

