/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;

@ModuleInfo(id="new_item_mark", name="\u041c\u0435\u0442\u043a\u0430 \u043d\u043e\u0432\u043e\u0433\u043e", description="\u041e\u0442\u043c\u0435\u0442\u043a\u0430 \u043d\u0430 \u043d\u0435\u0434\u0430\u0432\u043d\u043e \u043f\u043e\u0434\u043e\u0431\u0440\u0430\u043d\u043d\u044b\u0445 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u0430\u0445 \u0432 \u0438\u043d\u0432\u0435\u043d\u0442\u0430\u0440\u0435", category=HudCategory.INFO, group=HudGroup.HUD, capability="new_item_mark")
public final class NewItemMark
extends HudModule {
    final ModeSetting<Clear> clear = this.mode("clear", "\u0421\u043d\u0438\u043c\u0430\u0442\u044c", Clear.class, Clear.HOVER);
    final ColorSetting color = this.color("color", "\u0426\u0432\u0435\u0442", -11713, -11170, -10566067, -10566401, -4748033, -38050, -1);

    static enum Clear implements Labeled
    {
        HOVER("\u041f\u0440\u0438 \u043d\u0430\u0432\u0435\u0434\u0435\u043d\u0438\u0438"),
        CLOSE("\u041f\u0440\u0438 \u0437\u0430\u043a\u0440\u044b\u0442\u0438\u0438");

        private final String label;

        private Clear(String label) {
            this.label = label;
        }

        @Override
        public String label() {
            return this.label;
        }
    }
}

