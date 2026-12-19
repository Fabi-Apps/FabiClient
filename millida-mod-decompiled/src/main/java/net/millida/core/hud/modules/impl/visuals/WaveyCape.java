/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="wavey_cape", name="\u0416\u0438\u0432\u043e\u0439 \u043f\u043b\u0430\u0449", description="\u041f\u043b\u0430\u0449 \u043a\u043e\u043b\u044b\u0448\u0435\u0442\u0441\u044f \u043e\u0442 \u0432\u0435\u0442\u0440\u0430 \u0438 \u0431\u0435\u0433\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="wavey_cape")
public final class WaveyCape
extends Visual {
    final ChoiceSetting style = this.choice("style", "\u0421\u0442\u0438\u043b\u044c", "smooth", "smooth", "\u041f\u043b\u0430\u0432\u043d\u044b\u0439", "blocky", "\u0411\u043b\u043e\u0447\u043d\u044b\u0439");
    final ChoiceSetting movement = this.choice("movement", "\u0414\u0432\u0438\u0436\u0435\u043d\u0438\u0435", "millida", "millida", "\u041c\u044f\u0433\u043a\u0430\u044f (FabiClient)", "vanilla", "\u041a\u0430\u043a \u0432 \u0438\u0433\u0440\u0435", "simulation", "\u041f\u0440\u043e\u0441\u0442\u0430\u044f \u0444\u0438\u0437\u0438\u043a\u0430", "simulation_3d", "\u0424\u0438\u0437\u0438\u043a\u0430 3D", "dungeons", "Dungeons");
    final IntSetting wind = this.slider("wind", "\u0412\u0435\u0442\u0435\u0440", 0, 100, 10, 50, "%");
    final IntSetting response = this.slider("response", "\u041e\u0442\u043a\u043b\u0438\u043a \u043d\u0430 \u0434\u0432\u0438\u0436\u0435\u043d\u0438\u0435", 0, 200, 10, 100, "%");
    final IntSetting gravity = this.slider("gravity", "\u0413\u0440\u0430\u0432\u0438\u0442\u0430\u0446\u0438\u044f", 5, 32, 1, 25, "");
    final IntSetting height = this.slider("height", "\u041f\u043e\u0434\u044a\u0451\u043c \u043f\u0440\u0438 \u043f\u0440\u044b\u0436\u043a\u0435/\u043f\u0430\u0434\u0435\u043d\u0438\u0438", 4, 16, 1, 6, "");
    final IntSetting strafe = this.slider("strafe", "\u041e\u0442\u043a\u043b\u043e\u043d\u0435\u043d\u0438\u0435 \u0432\u0431\u043e\u043a", 0, 8, 1, 2, "");

    public WaveyCape() {
        Callable<Boolean> simulated = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                String chosen = (String)WaveyCape.this.movement.get();
                return "simulation".equals(chosen) || "simulation_3d".equals(chosen) || "dungeons".equals(chosen);
            }
        };
        Callable<Boolean> drivenByGame = new Callable<Boolean>(){

            @Override
            public Boolean call() {
                String chosen = (String)WaveyCape.this.movement.get();
                return !"simulation".equals(chosen) && !"simulation_3d".equals(chosen) && !"dungeons".equals(chosen);
            }
        };
        this.response.visibleWhen(drivenByGame);
        this.gravity.visibleWhen(simulated);
        this.height.visibleWhen(simulated);
        this.strafe.visibleWhen(simulated);
    }
}

