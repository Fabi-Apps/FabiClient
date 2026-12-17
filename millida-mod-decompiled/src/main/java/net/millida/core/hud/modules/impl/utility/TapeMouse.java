/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="tape_mouse", name="\u041c\u0435\u0434\u043b\u0435\u043d\u043d\u0430\u044f \u043c\u044b\u0448\u044c", description="\u0421\u0432\u043e\u044f \u0447\u0443\u0432\u0441\u0442\u0432\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u043c\u044b\u0448\u0438; \u043a\u043b\u0430\u0432\u0438\u0448\u0430 \u0432 \u0440\u0435\u0436\u0438\u043c\u0435 \u00ab\u0423\u0434\u0435\u0440\u0436\u0430\u043d\u0438\u0435\u00bb \u0432\u043a\u043b\u044e\u0447\u0430\u0435\u0442 \u0435\u0451 \u043d\u0430 \u0432\u0440\u0435\u043c\u044f", category=HudCategory.CAMERA, group=HudGroup.UTILITIES)
public final class TapeMouse
extends HudModule {
    final IntSetting sensitivity = this.slider("sensitivity", "\u0427\u0443\u0432\u0441\u0442\u0432\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c", 5, 100, 5, 30, "%");
}

