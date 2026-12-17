/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="chunk_fade", name="\u041f\u043e\u044f\u0432\u043b\u0435\u043d\u0438\u0435 \u0447\u0430\u043d\u043a\u043e\u0432", description="\u041d\u043e\u0432\u044b\u0435 \u0447\u0430\u043d\u043a\u0438 \u043f\u043b\u0430\u0432\u043d\u043e \u043f\u0440\u043e\u044f\u0432\u043b\u044f\u044e\u0442\u0441\u044f \u0438\u0437 \u0442\u0443\u043c\u0430\u043d\u0430, \u0430 \u043d\u0435 \u0432\u043e\u0437\u043d\u0438\u043a\u0430\u044e\u0442 \u0440\u044b\u0432\u043a\u043e\u043c", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="visual.chunk_fade")
public final class ChunkFadeIn
extends HudModule {
    final IntSetting time = this.slider("time", "\u0414\u043b\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 2, 20, 1, 8, "");
}

