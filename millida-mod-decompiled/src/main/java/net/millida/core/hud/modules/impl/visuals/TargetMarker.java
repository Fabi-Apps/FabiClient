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
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.fx.marker.MarkerModes;

@ModuleInfo(id="target_marker", name="\u041c\u0430\u0440\u043a\u0435\u0440 \u0446\u0435\u043b\u0438", description="\u041c\u0435\u0442\u043a\u0430 \u043d\u0430 \u0442\u043e\u043c, \u043a\u043e\u0433\u043e \u0432\u044b \u0443\u0434\u0430\u0440\u0438\u043b\u0438: 4 \u0441\u0435\u043a\u0443\u043d\u0434\u044b \u0438 \u0442\u043e\u043b\u044c\u043a\u043e \u043f\u043e\u043a\u0430 \u043e\u043d \u043d\u0430 \u0432\u0438\u0434\u0443", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.combat")
public final class TargetMarker
extends Visual {
    final ChoiceSetting style = this.choice("style", "\u0412\u0438\u0434", "ring", "ring", "\u041a\u043e\u043b\u044c\u0446\u0430", "ghosts", "\u041f\u0440\u0438\u0437\u0440\u0430\u043a\u0438", "comets", "\u041a\u043e\u043c\u0435\u0442\u044b", "square", "\u041a\u0432\u0430\u0434\u0440\u0430\u0442", "electric", "\u041c\u043e\u043b\u043d\u0438\u0438", "crystals", "\u041a\u0440\u0438\u0441\u0442\u0430\u043b\u043b\u044b", "spiral", "\u0421\u043f\u0438\u0440\u0430\u043b\u044c", "souls", "\u0414\u0443\u0448\u0438", "chain", "\u0426\u0435\u043f\u044c", "chainRing", "\u041a\u043e\u043b\u044c\u0446\u043e-\u0446\u0435\u043f\u044c", "pentagram", "\u041f\u0435\u043d\u0442\u0430\u0433\u0440\u0430\u043c\u043c\u0430", "sakura", "\u0421\u0430\u043a\u0443\u0440\u0430", "constellation", "\u0421\u043e\u0437\u0432\u0435\u0437\u0434\u0438\u0435", "swords", "\u041c\u0435\u0447\u0438", "vortex", "\u0412\u0438\u0445\u0440\u044c", "garland", "\u0413\u0438\u0440\u043b\u044f\u043d\u0434\u0430 3D", "blackHole", "\u0427\u0451\u0440\u043d\u0430\u044f \u0434\u044b\u0440\u0430", "ghostTrail", "\u041f\u0440\u0438\u0437\u0440\u0430\u043a\u0438 \u0441 \u0442\u0440\u0435\u0439\u043b\u043e\u043c", "triangle", "\u0422\u0440\u0435\u0443\u0433\u043e\u043b\u044c\u043d\u0438\u043a", "skull", "\u0427\u0435\u0440\u0435\u043f", "cards", "\u041a\u0430\u0440\u0442\u044b", "pigs", "\u0421\u0432\u0438\u043d\u043a\u0438", "cat", "\u041a\u043e\u0442", "bloom", "\u0411\u043b\u044e\u043c", "jello", "\u041a\u043e\u043b\u044c\u0446\u043e \u0441\u043e \u0448\u043b\u0435\u0439\u0444\u043e\u043c", "texture", "\u0422\u0435\u043a\u0441\u0442\u0443\u0440\u0430").plus(MarkerModes.plus());
    final ChoiceSetting texture = this.choice("texture", "\u0422\u0435\u043a\u0441\u0442\u0443\u0440\u0430", "star", MarkerModes.textures());
    final ChoiceSetting colorMode = this.colorMode("gradient");
    final ColorSetting color = this.tint("color", "\u0426\u0432\u0435\u0442", -38050);
    final ColorSetting color2 = this.tint("color2", "\u0412\u0442\u043e\u0440\u043e\u0439 \u0446\u0432\u0435\u0442", -11170);
    final IntSetting speed = this.slider("speed", "\u0421\u043a\u043e\u0440\u043e\u0441\u0442\u044c", 1, 10, 1, 5, "");
    final IntSetting size = this.slider("size", "\u0420\u0430\u0437\u043c\u0435\u0440", 1, 10, 1, 5, "");
    final IntSetting points = this.slider("points", "\u0427\u0438\u0441\u043b\u043e \u0438 \u0445\u0432\u043e\u0441\u0442\u044b", 4, 32, 2, 16, "");
    final IntSetting glow = this.slider("glow", "\u0421\u0432\u0435\u0447\u0435\u043d\u0438\u0435", 0, 100, 10, 60, "%");
    final BoolSetting redOnHit = this.bool("redOnHit", "\u041a\u0440\u0430\u0441\u043d\u0435\u0442\u044c \u043f\u0440\u0438 \u0443\u0434\u0430\u0440\u0435", false);

    public TargetMarker() {
        this.texture.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return "texture".equals(TargetMarker.this.style.get());
            }
        });
    }
}

