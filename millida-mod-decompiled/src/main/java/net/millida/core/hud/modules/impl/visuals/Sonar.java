/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="sonar", name="\u0421\u043e\u043d\u0430\u0440", description="\u0412\u043e\u043b\u043d\u0430 \u0441\u0432\u0435\u0442\u0430 \u0431\u0435\u0436\u0438\u0442 \u043f\u043e \u0437\u0435\u043c\u043b\u0435 \u0432\u043e\u043a\u0440\u0443\u0433 \u0432\u0430\u0441 \u0438 \u043f\u043e\u0434\u0441\u0432\u0435\u0447\u0438\u0432\u0430\u0435\u0442 \u0431\u043b\u043e\u043a\u0438 \u043d\u0430 \u0441\u0432\u043e\u0451\u043c \u043f\u0443\u0442\u0438", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.sonar")
public final class Sonar
extends Visual {
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -10566401);
    final ColorSetting color2 = this.tint("color2", "\u0426\u0432\u0435\u0442 \u043d\u0430 \u043a\u0440\u0430\u044e", -4748033);
    final IntSetting radius = this.slider("radius", "\u0420\u0430\u0434\u0438\u0443\u0441", 16, 64, 8, 32, " \u0431\u043b.");
    final IntSetting speed = this.slider("speed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    final IntSetting interval = this.slider("interval", "\u041f\u043e\u0432\u0442\u043e\u0440", 0, 30, 5, 10, " \u0441");
    final BoolSetting onJump = this.bool("onJump", "\u041f\u0440\u0438 \u043f\u0440\u044b\u0436\u043a\u0435", true);
    final BoolSetting onHit = this.bool("onHit", "\u041f\u0440\u0438 \u0443\u0434\u0430\u0440\u0435", false);
    final BoolSetting onMenu = this.bool("onMenu", "\u041f\u0440\u0438 \u043e\u0442\u043a\u0440\u044b\u0442\u0438\u0438 \u043c\u0435\u043d\u044e", false);
    final IntSetting strength = this.slider("strength", "\u042f\u0440\u043a\u043e\u0441\u0442\u044c", 10, 100, 10, 70, "%");
    final IntSetting power = this.slider("power", "\u0421\u0438\u043b\u0430", 100, 400, 50, 100, "%");
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440 \u0431\u043b\u043e\u043a\u0430", 50, 120, 10, 100, "%");
    final IntSetting band = this.slider("band", "\u0428\u0438\u0440\u0438\u043d\u0430 \u0432\u043e\u043b\u043d\u044b", 2, 10, 1, 4, " \u0431\u043b.");
    final IntSetting fade = this.slider("fade", "\u0417\u0430\u0442\u0443\u0445\u0430\u043d\u0438\u0435", 1, 10, 1, 5, "");
    final IntSetting height = this.slider("height", "\u0412\u044b\u0441\u043e\u0442\u0430", 4, 24, 2, 10, " \u0431\u043b.");
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "both", "both", "\u0420\u0430\u043c\u043a\u0430 \u0438 \u0437\u0430\u043b\u0438\u0432\u043a\u0430", "frame", "\u0422\u043e\u043b\u044c\u043a\u043e \u0440\u0430\u043c\u043a\u0430", "fill", "\u0422\u043e\u043b\u044c\u043a\u043e \u0437\u0430\u043b\u0438\u0432\u043a\u0430");
}

