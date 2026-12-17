/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="hotbar_keys", name="\u041a\u043b\u0430\u0432\u0438\u0448\u0438 \u043d\u0430 \u0445\u043e\u0442\u0431\u0430\u0440\u0435", description="\u041d\u0430\u0437\u043d\u0430\u0447\u0435\u043d\u043d\u0430\u044f \u043a\u043b\u0430\u0432\u0438\u0448\u0430 \u0432 \u0443\u0433\u043b\u0443 \u043a\u0430\u0436\u0434\u043e\u0433\u043e \u0441\u043b\u043e\u0442\u0430 \u0445\u043e\u0442\u0431\u0430\u0440\u0430", category=HudCategory.INFO, group=HudGroup.HUD, capability="hotbar_keys")
public final class HotbarKeyLabels
extends HudModule {
    final BoolSetting changedOnly = this.bool("changedOnly", "\u0422\u043e\u043b\u044c\u043a\u043e \u043f\u0435\u0440\u0435\u043d\u0430\u0437\u043d\u0430\u0447\u0435\u043d\u043d\u044b\u0435", false);
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 50, 100, 10, 70, "%");
    final ColorSetting color = this.color("color", "\u0426\u0432\u0435\u0442", -855638017, -1, -10566067, -11170, -10566401, -4748033);
}

