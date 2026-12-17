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

@ModuleInfo(id="world_particles", name="\u0427\u0430\u0441\u0442\u0438\u0446\u044b \u043c\u0438\u0440\u0430", description="\u0421\u043d\u0435\u0433, \u0441\u0432\u0435\u0442\u043b\u044f\u0447\u043a\u0438, \u043b\u0435\u043f\u0435\u0441\u0442\u043a\u0438, \u0437\u0432\u0451\u0437\u0434\u044b \u0441 \u043a\u043e\u043c\u0435\u0442\u0430\u043c\u0438 \u0438\u043b\u0438 3D-\u043a\u0430\u0440\u043a\u0430\u0441\u044b \u043a\u0443\u0431\u043e\u0432 \u0438 \u0440\u043e\u043c\u0431\u043e\u0432 \u0432\u043e\u043a\u0440\u0443\u0433 \u0432\u0430\u0441", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.particles")
public final class WorldParticles
extends Visual {
    final ChoiceSetting mode = this.choice("mode", "\u0427\u0442\u043e \u043b\u0435\u0442\u0430\u0435\u0442", "snow", "snow", "\u0421\u043d\u0435\u0433", "fireflies", "\u0421\u0432\u0435\u0442\u043b\u044f\u0447\u043a\u0438", "petals", "\u041b\u0435\u043f\u0435\u0441\u0442\u043a\u0438", "stars", "\u0417\u0432\u0451\u0437\u0434\u044b \u0438 \u043a\u043e\u043c\u0435\u0442\u044b", "hearts", "\u0421\u0435\u0440\u0434\u0446\u0430", "cubes", "\u041a\u0443\u0431\u044b", "embers", "\u0418\u0441\u043a\u0440\u044b \u043a\u043e\u0441\u0442\u0440\u0430", "bubbles", "\u041f\u0443\u0437\u044b\u0440\u0438", "wire_cubes", "\u041a\u0430\u0440\u043a\u0430\u0441\u044b \u043a\u0443\u0431\u043e\u0432", "diamonds", "\u0420\u043e\u043c\u0431\u044b").plus("wire_cubes", "diamonds");
    final ChoiceSetting blend = this.choice("blend", "\u0421\u043c\u0435\u0448\u0430\u0442\u044c \u0441", "none", "none", "\u041d\u0438 \u0441 \u0447\u0435\u043c", "snow", "\u0421\u043d\u0435\u0433", "fireflies", "\u0421\u0432\u0435\u0442\u043b\u044f\u0447\u043a\u0438", "petals", "\u041b\u0435\u043f\u0435\u0441\u0442\u043a\u0438", "stars", "\u0417\u0432\u0451\u0437\u0434\u044b", "hearts", "\u0421\u0435\u0440\u0434\u0446\u0430", "cubes", "\u041a\u0443\u0431\u044b", "embers", "\u0418\u0441\u043a\u0440\u044b \u043a\u043e\u0441\u0442\u0440\u0430", "bubbles", "\u041f\u0443\u0437\u044b\u0440\u0438", "wire_cubes", "\u041a\u0430\u0440\u043a\u0430\u0441\u044b \u043a\u0443\u0431\u043e\u0432", "diamonds", "\u0420\u043e\u043c\u0431\u044b").plus("snow", "fireflies", "petals", "stars", "hearts", "cubes", "embers", "bubbles", "wire_cubes", "diamonds");
    final ChoiceSetting turbulence = this.choice("turbulence", "\u0422\u0443\u0440\u0431\u0443\u043b\u0435\u043d\u0442\u043d\u043e\u0441\u0442\u044c", "calm", "calm", "\u041d\u0435\u0442", "light", "\u041b\u0451\u0433\u043a\u0430\u044f", "strong", "\u0421\u0438\u043b\u044c\u043d\u0430\u044f").plus("light", "strong");
    final IntSetting density = this.slider("density", "\u041f\u043b\u043e\u0442\u043d\u043e\u0441\u0442\u044c", 1, 10, 1, 4, "");
    final IntSetting radius = this.slider("radius", "\u0420\u0430\u0434\u0438\u0443\u0441", 4, 24, 2, 12, " \u0431\u043b.");
    final BoolSetting ownColor = this.bool("ownColor", "\u0421\u0432\u043e\u0439 \u0446\u0432\u0435\u0442", false);
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -1);
    final ChoiceSetting colorMode = this.colorMode("solid");
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -4748033);
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 5, "");
    final IntSetting speed = this.slider("speed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");
}

