/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.font.GameFont;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.ChoiceSetting;

@ModuleInfo(id="custom_font", name="\u0428\u0440\u0438\u0444\u0442", description="\u041f\u043b\u0430\u0432\u043d\u044b\u0439 \u0441\u043e\u0432\u0440\u0435\u043c\u0435\u043d\u043d\u044b\u0439 \u0448\u0440\u0438\u0444\u0442 \u0432 \u0447\u0430\u0442\u0435, \u043f\u043e\u0434\u0441\u043a\u0430\u0437\u043a\u0430\u0445, \u043c\u0435\u043d\u044e \u0438 \u043d\u0438\u043a\u0430\u0445", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="custom_font")
public final class CustomFont
extends HudModule {
    public static final String FONT = "font";
    final ChoiceSetting font;

    public CustomFont() {
        this.font = this.choice(FONT, "\u0428\u0440\u0438\u0444\u0442", GameFont.GEIST.id, GameFont.choices());
    }
}

