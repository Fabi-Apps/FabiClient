/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;

@ModuleInfo(id="light_level", name="\u0423\u0440\u043e\u0432\u0435\u043d\u044c \u0441\u0432\u0435\u0442\u0430", description="\u041c\u0435\u0442\u043a\u0438 \u043d\u0430 \u0431\u043b\u043e\u043a\u0430\u0445, \u0433\u0434\u0435 \u0438\u0437-\u0437\u0430 \u0442\u0435\u043c\u043d\u043e\u0442\u044b \u043c\u043e\u0433\u0443\u0442 \u043f\u043e\u044f\u0432\u0438\u0442\u044c\u0441\u044f \u043c\u043e\u043d\u0441\u0442\u0440\u044b", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.marks")
public final class LightLevel
extends Visual {
    final ModeSetting<Mode> mode = this.mode("mode", "\u0412\u0438\u0434", Mode.class, Mode.MARKS);
    final IntSetting radius = this.slider("radius", "\u0420\u0430\u0434\u0438\u0443\u0441", 4, 16, 2, 8, " \u0431\u043b.");
    final IntSetting threshold = this.slider("threshold", "\u041e\u043f\u0430\u0441\u043d\u044b\u0439 \u0441\u0432\u0435\u0442 \u0434\u043e", 0, 14, 1, 0, "");
    final ColorSetting danger = this.tint("danger", "\u0426\u0432\u0435\u0442 \u043e\u043f\u0430\u0441\u043d\u044b\u0445", -50373);
    final BoolSetting safe = this.bool("safe", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0431\u0435\u0437\u043e\u043f\u0430\u0441\u043d\u044b\u0435", false);
    final ColorSetting safeColor = this.tint("safeColor", "\u0426\u0432\u0435\u0442 \u0431\u0435\u0437\u043e\u043f\u0430\u0441\u043d\u044b\u0445", -10566067);

    public LightLevel() {
        this.safeColor.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return (Boolean)LightLevel.this.safe.get();
            }
        });
    }

    static enum Mode implements Labeled
    {
        MARKS("\u041c\u0435\u0442\u043a\u0438"),
        NUMBERS("\u0426\u0438\u0444\u0440\u044b");

        private final String label;

        private Mode(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

