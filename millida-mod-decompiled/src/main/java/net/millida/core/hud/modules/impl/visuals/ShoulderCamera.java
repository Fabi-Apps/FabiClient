/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.KeySetting;

@ModuleInfo(id="shoulder_camera", name="\u041a\u0430\u043c\u0435\u0440\u0430 \u0447\u0435\u0440\u0435\u0437 \u043f\u043b\u0435\u0447\u043e", description="\u0422\u0440\u0435\u0442\u044c\u0435 \u043b\u0438\u0446\u043e \u0441\u043e \u0441\u043c\u0435\u0449\u0435\u043d\u0438\u0435\u043c \u0432\u0431\u043e\u043a; \u043a\u043b\u0430\u0432\u0438\u0448\u0430 \u043c\u0435\u043d\u044f\u0435\u0442 \u043f\u043b\u0435\u0447\u043e, \u043f\u0440\u0438\u0446\u0435\u043b \u0431\u044c\u0451\u0442 \u0442\u0443\u0434\u0430 \u0436\u0435, \u043a\u0443\u0434\u0430 \u0441\u043c\u043e\u0442\u0440\u0438\u0442\u0435", category=HudCategory.CAMERA, group=HudGroup.VISUALS, capability="visual.shoulder")
public final class ShoulderCamera
extends Visual {
    static final String SWAP_KEY = "swap";
    final ChoiceSetting side = this.choice("side", "\u041f\u043b\u0435\u0447\u043e", "right", "right", "\u041f\u0440\u0430\u0432\u043e\u0435", "left", "\u041b\u0435\u0432\u043e\u0435");
    final KeySetting swap = this.key("swap", "\u0421\u043c\u0435\u043d\u0438\u0442\u044c \u043f\u043b\u0435\u0447\u043e", KeyBinding.of("glfw", 72));
    final IntSetting offset = this.slider("offset", "\u0421\u043c\u0435\u0449\u0435\u043d\u0438\u0435 \u0432\u0431\u043e\u043a", 0, 30, 1, 10, " \u0434\u043c");
    final IntSetting height = this.slider("height", "\u0412\u044b\u0448\u0435 \u0433\u043e\u043b\u043e\u0432\u044b", -5, 15, 1, 3, " \u0434\u043c");
    final IntSetting smoothing = this.slider("smoothing", "\u041f\u043b\u0430\u0432\u043d\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    final IntSetting focus = this.slider("focus", "\u0414\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0441\u0445\u043e\u0436\u0434\u0435\u043d\u0438\u044f", 4, 64, 2, 24, " \u0431\u043b.");

    @Override
    public void keyPressed(String optionId) {
        if (!SWAP_KEY.equals(optionId)) {
            return;
        }
        ModuleState state = HudHooks.state("shoulder_camera");
        if (state == null) {
            return;
        }
        state.set("side", "left".equals(state.text("side")) ? "right" : "left");
        if (HudHooks.hud() != null) {
            HudHooks.hud().save();
        }
    }
}

