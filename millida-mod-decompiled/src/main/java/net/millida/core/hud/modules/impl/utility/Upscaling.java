/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.visual.FrameBoost;

@ModuleInfo(id="upscaling", name="\u0410\u043f\u0441\u043a\u0435\u0439\u043b\u0438\u043d\u0433", description="\u041c\u0438\u0440 \u0440\u0438\u0441\u0443\u0435\u0442\u0441\u044f \u0432 \u043c\u0435\u043d\u044c\u0448\u0435\u043c \u0440\u0430\u0437\u0440\u0435\u0448\u0435\u043d\u0438\u0438 \u0438 \u0441\u043e\u0431\u0438\u0440\u0430\u0435\u0442\u0441\u044f \u0434\u043e \u043f\u043e\u043b\u043d\u043e\u0433\u043e. \u041f\u0440\u0438\u0431\u0430\u0432\u043b\u044f\u0435\u0442 FPS, \u043a\u043e\u0433\u0434\u0430 \u0443\u043f\u043e\u0440 \u0432 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u0443: \u0441 \u0448\u0435\u0439\u0434\u0435\u0440\u0430\u043c\u0438, \u043d\u0430 \u0441\u043b\u0430\u0431\u043e\u0439 \u0432\u0438\u0434\u0435\u043e\u043a\u0430\u0440\u0442\u0435, \u0432 4K", category=HudCategory.VISUAL, group=HudGroup.OPTIMIZATION, capability="upscaling")
public final class Upscaling
extends HudModule {
    final BoolSetting auto = this.bool("auto", "\u0422\u043e\u043b\u044c\u043a\u043e \u043a\u043e\u0433\u0434\u0430 \u043f\u0440\u0438\u0431\u0430\u0432\u043b\u044f\u0435\u0442 FPS", true);
    final ModeSetting<FrameBoost.Preset> preset = this.mode("preset", "\u041f\u0440\u0435\u0441\u0435\u0442", FrameBoost.Preset.class, FrameBoost.Preset.QUALITY);
    final IntSetting scale = this.slider("scale", "\u0420\u0430\u0437\u0440\u0435\u0448\u0435\u043d\u0438\u0435 \u0440\u0435\u043d\u0434\u0435\u0440\u0430", 30, 100, 5, 70, "%");
    final ModeSetting<FrameBoost.Method> method = this.mode("method", "\u0422\u0438\u043f \u0430\u043f\u0441\u043a\u0435\u0439\u043b\u0430", FrameBoost.Method.class, FrameBoost.Method.TEMPORAL);
    final IntSetting sharpness = this.slider("sharpness", "\u0420\u0435\u0437\u043a\u043e\u0441\u0442\u044c", 0, 200, 10, 100, "%");
    final IntSetting motionSharpness = this.slider("motionSharpness", "\u0420\u0435\u0437\u043a\u043e\u0441\u0442\u044c \u0432 \u0434\u0432\u0438\u0436\u0435\u043d\u0438\u0438", 0, 100, 10, 100, "%");
    final IntSetting textureSharpness = this.slider("textureSharpness", "\u0427\u0451\u0442\u043a\u043e\u0441\u0442\u044c \u0442\u0435\u043a\u0441\u0442\u0443\u0440", 0, 150, 5, 75, "%");
    final BoolSetting blockTexels = this.bool("blockTexels", "\u0427\u0451\u0442\u043a\u0438\u0435 \u0442\u0435\u043a\u0441\u0442\u0443\u0440\u044b \u0431\u043b\u043e\u043a\u043e\u0432", false);
    final BoolSetting compare = this.bool("compare", "\u0421\u0440\u0430\u0432\u043d\u0435\u043d\u0438\u0435 \u0434\u043e \u0438 \u043f\u043e\u0441\u043b\u0435", false);

    public Upscaling() {
        this.scale.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return Upscaling.this.preset.is(FrameBoost.Preset.CUSTOM);
            }
        });
        Callable<Boolean> temporal = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return Upscaling.this.method.is(FrameBoost.Method.TEMPORAL);
            }
        };
        this.motionSharpness.visibleWhen(temporal);
        this.textureSharpness.visibleWhen(temporal);
        this.blockTexels.visibleWhen(temporal);
    }
}

