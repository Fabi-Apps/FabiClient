/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="culling", name="\u0423\u043c\u043d\u043e\u0435 \u0441\u043a\u0440\u044b\u0442\u0438\u0435", description="\u041d\u0435 \u0440\u0438\u0441\u0443\u0435\u0442 \u0442\u043e, \u0447\u0442\u043e \u0437\u0430\u043a\u0440\u044b\u0442\u043e \u0441\u0442\u0435\u043d\u0430\u043c\u0438 \u0438 \u0437\u0435\u043c\u043b\u0451\u0439: \u043c\u043e\u0431\u043e\u0432, \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b, \u0441\u0443\u043d\u0434\u0443\u043a\u0438 \u0438 \u0442\u0430\u0431\u043b\u0438\u0447\u043a\u0438. \u0411\u043e\u043b\u044c\u0448\u0435 FPS \u0432 \u0434\u043e\u043c\u0430\u0445, \u0448\u0430\u0445\u0442\u0430\u0445 \u0438 \u043d\u0430 \u0441\u043f\u0430\u0432\u043d\u0435", category=HudCategory.VISUAL, group=HudGroup.OPTIMIZATION, capability="culling")
public final class Culling
extends HudModule {
    final BoolSetting entities = this.bool("entities", "\u041c\u043e\u0431\u044b \u0438 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u044b \u0437\u0430 \u0441\u0442\u0435\u043d\u0430\u043c\u0438", true);
    final BoolSetting blockEntities = this.bool("blockEntities", "\u0421\u0443\u043d\u0434\u0443\u043a\u0438, \u0442\u0430\u0431\u043b\u0438\u0447\u043a\u0438 \u0438 \u0431\u0430\u043d\u043d\u0435\u0440\u044b \u0437\u0430 \u0441\u0442\u0435\u043d\u0430\u043c\u0438", true);
    final BoolSetting players = this.bool("players", "\u0418\u0433\u0440\u043e\u043a\u043e\u0432 \u0437\u0430 \u0441\u0442\u0435\u043d\u0430\u043c\u0438 \u0442\u043e\u0436\u0435", false);
}

