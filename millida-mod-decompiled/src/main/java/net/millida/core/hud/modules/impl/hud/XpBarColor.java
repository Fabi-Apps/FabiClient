/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;

@ModuleInfo(id="xp_color", name="\u0426\u0432\u0435\u0442 \u043f\u043e\u043b\u043e\u0441\u043a\u0438 \u043e\u043f\u044b\u0442\u0430", description="\u041f\u043e\u043b\u043e\u0441\u043a\u0430 \u043e\u043f\u044b\u0442\u0430 \u0438 \u0443\u0440\u043e\u0432\u0435\u043d\u044c \u0441\u0432\u043e\u0438\u043c \u0446\u0432\u0435\u0442\u043e\u043c: FabiClient, \u0440\u0430\u0434\u0443\u0433\u0430 \u0438\u043b\u0438 \u043b\u044e\u0431\u043e\u0439", category=HudCategory.VISUAL, group=HudGroup.HUD, capability="xp_color")
public final class XpBarColor
extends HudModule {
    final ModeSetting<Look> mode = this.mode("mode", "\u0426\u0432\u0435\u0442 \u043f\u043e\u043b\u043e\u0441\u043a\u0438", Look.class, Look.MILLIDA);
    final ColorSetting color = this.color("color", "\u0421\u0432\u043e\u0439 \u0446\u0432\u0435\u0442", -10566401, -10566067, -11170, -4748033, -38050, -1);

    public XpBarColor() {
        this.color.visibleWhen(new Callable<Boolean>(){

            @Override
            public Boolean call() {
                return XpBarColor.this.mode.get() == Look.CUSTOM;
            }
        });
    }

    static enum Look implements Labeled
    {
        VANILLA("\u041e\u0431\u044b\u0447\u043d\u044b\u0439"),
        MILLIDA("FabiClient"),
        RAINBOW("\u0420\u0430\u0434\u0443\u0433\u0430"),
        CUSTOM("\u0421\u0432\u043e\u0439 \u0446\u0432\u0435\u0442");

        private final String label;

        private Look(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

