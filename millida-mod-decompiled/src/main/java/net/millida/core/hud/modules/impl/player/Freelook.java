/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.player;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="freelook", name="\u0421\u0432\u043e\u0431\u043e\u0434\u043d\u044b\u0439 \u043e\u0431\u0437\u043e\u0440", description="\u041e\u0441\u043c\u043e\u0442\u0440\u0435\u0442\u044c\u0441\u044f, \u043d\u0435 \u043f\u043e\u0432\u043e\u0440\u0430\u0447\u0438\u0432\u0430\u044f \u0438\u0433\u0440\u043e\u043a\u0430. \u0421\u0435\u0440\u0432\u0435\u0440 \u043c\u043e\u0436\u0435\u0442 \u0437\u0430\u043f\u0440\u0435\u0442\u0438\u0442\u044c", category=HudCategory.CAMERA, group=HudGroup.UTILITIES, enabled=true, capability="freelook", glfwKey=342, holdKey=true)
public final class Freelook
extends HudModule {
    final BoolSetting thirdPerson = this.bool("thirdPerson", "\u041e\u0442 \u0442\u0440\u0435\u0442\u044c\u0435\u0433\u043e \u043b\u0438\u0446\u0430", true);
    final BoolSetting invertPitch = this.bool("invertPitch", "\u0418\u043d\u0432\u0435\u0440\u0442\u0438\u0440\u043e\u0432\u0430\u0442\u044c \u0432\u0435\u0440\u0442\u0438\u043a\u0430\u043b\u044c", false);
}

