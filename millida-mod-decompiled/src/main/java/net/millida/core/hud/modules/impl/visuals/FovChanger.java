/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="fov_changer", name="\u0423\u0433\u043e\u043b \u043e\u0431\u0437\u043e\u0440\u0430", description="\u0428\u0438\u0440\u0435 \u0438\u043b\u0438 \u0443\u0436\u0435, \u0447\u0435\u043c \u043f\u043e\u0437\u0432\u043e\u043b\u044f\u044e\u0442 \u043d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 \u0438\u0433\u0440\u044b", category=HudCategory.CAMERA, group=HudGroup.VISUALS)
public final class FovChanger
extends HudModule {
    final IntSetting fov = this.slider("fov", "\u0423\u0433\u043e\u043b \u043e\u0431\u0437\u043e\u0440\u0430", 50, 110, 5, 110, "%");
}

