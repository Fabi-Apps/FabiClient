/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="film_look", name="\u041a\u0438\u043d\u043e-\u043a\u0430\u0440\u0442\u0438\u043d\u043a\u0430", description="\u041a\u0430\u0434\u0440 \u043a\u0430\u043a \u0438\u0437 \u0444\u0438\u043b\u044c\u043c\u0430: \u0446\u0432\u0435\u0442\u043d\u0430\u044f \u043a\u0430\u0439\u043c\u0430 \u043f\u043e \u043a\u0440\u0430\u044f\u043c, \u043f\u043b\u0451\u043d\u043e\u0447\u043d\u043e\u0435 \u0437\u0435\u0440\u043d\u043e, \u0432\u0438\u043d\u044c\u0435\u0442\u043a\u0430 \u0438 \u0431\u043b\u0438\u043a\u0438 \u0441\u043e\u043b\u043d\u0446\u0430. \u041e\u0434\u043d\u0438\u043c \u043f\u043e\u043b\u0437\u0443\u043d\u043a\u043e\u043c", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.post_fx")
public final class FilmLookModule
extends HudModule {
    final IntSetting strength = this.slider("strength", "\u0421\u0438\u043b\u0430", 10, 100, 10, 60, "%");
    final BoolSetting chroma = this.bool("chroma", "\u0426\u0432\u0435\u0442\u043d\u0430\u044f \u043a\u0430\u0439\u043c\u0430", true);
    final BoolSetting grain = this.bool("grain", "\u0417\u0435\u0440\u043d\u043e", true);
    final BoolSetting vignette = this.bool("vignette", "\u0412\u0438\u043d\u044c\u0435\u0442\u043a\u0430", true);
    final BoolSetting flare = this.bool("flare", "\u0411\u043b\u0438\u043a\u0438 \u0441\u043e\u043b\u043d\u0446\u0430", true);
}

