/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.visual.FrameBoost;

@ModuleInfo(id="frame_generation", name="\u0413\u0435\u043d\u0435\u0440\u0430\u0446\u0438\u044f \u043a\u0430\u0434\u0440\u043e\u0432", description="\u0414\u043e\u0440\u0438\u0441\u043e\u0432\u044b\u0432\u0430\u0435\u0442 \u043a\u0430\u0434\u0440\u044b \u043c\u0435\u0436\u0434\u0443 \u043d\u0430\u0441\u0442\u043e\u044f\u0449\u0438\u043c\u0438: \u0434\u0432\u0438\u0436\u0435\u043d\u0438\u0435 \u043f\u043b\u0430\u0432\u043d\u0435\u0435, FPS \u043d\u0430 \u043c\u043e\u043d\u0438\u0442\u043e\u0440\u0435 \u0432\u044b\u0448\u0435", category=HudCategory.VISUAL, group=HudGroup.OPTIMIZATION, capability="frame_generation")
public final class FrameGeneration
extends HudModule {
    final ModeSetting<FrameBoost.Multiplier> mode = this.mode("mode", "\u041c\u043d\u043e\u0436\u0438\u0442\u0435\u043b\u044c", FrameBoost.Multiplier.class, FrameBoost.Multiplier.AUTO);
    final BoolSetting lockToRefresh = this.bool("lockToMonitor", "\u041f\u0440\u0438\u0432\u044f\u0437\u043a\u0430 \u043a \u0447\u0430\u0441\u0442\u043e\u0442\u0435 \u043c\u043e\u043d\u0438\u0442\u043e\u0440\u0430", false);
    final BoolSetting lowLatency = this.bool("lowLatency", "\u0421\u043d\u0438\u0436\u0435\u043d\u0438\u0435 \u0437\u0430\u0434\u0435\u0440\u0436\u043a\u0438 \u0432\u0432\u043e\u0434\u0430", true);
    final BoolSetting autoDisable = this.bool("autoDisable", "\u041f\u0430\u0443\u0437\u0430, \u043a\u043e\u0433\u0434\u0430 \u043a\u0430\u0434\u0440\u043e\u0432 \u0445\u0432\u0430\u0442\u0430\u0435\u0442", false);
    final BoolSetting smoothHand = this.bool("smoothHand", "\u041f\u043b\u0430\u0432\u043d\u0430\u044f \u0440\u0443\u043a\u0430", true);
    final BoolSetting heavyShaders = this.bool("heavyShaders", "\u0420\u043e\u0432\u043d\u0435\u0435 \u0441 \u0442\u044f\u0436\u0451\u043b\u044b\u043c\u0438 \u0448\u0435\u0439\u0434\u0435\u0440\u0430\u043c\u0438", true);
    final BoolSetting separateThread = this.bool("separateThread", "\u041f\u043e\u043a\u0430\u0437 \u0438\u0437 \u043e\u0442\u0434\u0435\u043b\u044c\u043d\u043e\u0433\u043e \u043f\u043e\u0442\u043e\u043a\u0430", true);
}

