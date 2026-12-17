/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import java.util.concurrent.Callable;
import net.millida.core.event.Subscribe;
import net.millida.core.event.TickEvent;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.visuals.Visual;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.cinema.Cinema;
import net.millida.core.hud.visual.cinema.TiltMotion;

@ModuleInfo(id="camera_tilt", name="\u041d\u0430\u043a\u043b\u043e\u043d \u043a\u0430\u043c\u0435\u0440\u044b", description="\u041a\u0430\u043c\u0435\u0440\u0430 \u043a\u0440\u0435\u043d\u0438\u0442\u0441\u044f \u043d\u0430 \u0441\u0442\u0440\u0435\u0439\u0444\u0435 \u0438 \u043f\u043e\u0432\u043e\u0440\u043e\u0442\u0435 \u0438 \u043c\u044f\u0433\u043a\u043e \u043f\u0440\u0438\u0441\u0435\u0434\u0430\u0435\u0442 \u043f\u0440\u0438 \u043f\u0440\u0438\u0437\u0435\u043c\u043b\u0435\u043d\u0438\u0438", category=HudCategory.CAMERA, group=HudGroup.VISUALS, capability="visual.cinema")
public final class CameraTilt
extends Visual {
    final ChoiceSetting preset = this.choice("preset", "\u041f\u0440\u0435\u0441\u0435\u0442", "normal", "soft", "\u041c\u044f\u0433\u043a\u0438\u0439", "normal", "\u041e\u0431\u044b\u0447\u043d\u044b\u0439", "strong", "\u0421\u0438\u043b\u044c\u043d\u044b\u0439", "custom", "\u0421\u0432\u043e\u0439");
    final IntSetting strafe = this.custom(this.slider("strafe", "\u041a\u0440\u0435\u043d \u043d\u0430 \u0441\u0442\u0440\u0435\u0439\u0444\u0435", 0, 100, 5, 70, "%"));
    final IntSetting turn = this.custom(this.slider("turn", "\u041a\u0440\u0435\u043d \u043d\u0430 \u043f\u043e\u0432\u043e\u0440\u043e\u0442\u0435", 0, 100, 5, 60, "%"));
    final IntSetting landing = this.custom(this.slider("landing", "\u041f\u0440\u0438\u0437\u0435\u043c\u043b\u0435\u043d\u0438\u0435", 0, 100, 5, 70, "%"));
    final IntSetting smoothing = this.slider("smoothing", "\u041f\u043b\u0430\u0432\u043d\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    final BoolSetting thirdPerson = this.bool("thirdPerson", "\u0418 \u043e\u0442 \u0442\u0440\u0435\u0442\u044c\u0435\u0433\u043e \u043b\u0438\u0446\u0430", true);
    private final TiltMotion.Strength strength = new TiltMotion.Strength();

    private IntSetting custom(IntSetting setting) {
        setting.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return "custom".equals(CameraTilt.this.preset.get());
            }
        });
        return setting;
    }

    @Subscribe
    void tick(TickEvent event) {
        HudSnapshot game = event.game;
        this.strength.preset((String)this.preset.get(), (Integer)this.strafe.get(), (Integer)this.turn.get(), (Integer)this.landing.get());
        this.strength.smoothing = (Integer)this.smoothing.get();
        boolean moving = !(!game.inWorld || game.gliding || game.sleeping || game.health > -0.5f && game.health <= 0.0f || (Boolean)this.thirdPerson.get() == false && game.thirdPerson);
        Cinema.tilt().observe(moving, game.x, game.y, game.z, game.yaw, this.strength, event.now);
    }
}

