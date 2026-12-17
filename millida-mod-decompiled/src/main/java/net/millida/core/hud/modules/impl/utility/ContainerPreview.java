/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="container_preview", name="\u041f\u0440\u043e\u0441\u043c\u043e\u0442\u0440 \u043a\u043e\u043d\u0442\u0435\u0439\u043d\u0435\u0440\u0430", description="\u0421\u043e\u0434\u0435\u0440\u0436\u0438\u043c\u043e\u0435 \u0448\u0430\u043b\u043a\u0435\u0440\u0430 \u0441\u0435\u0442\u043a\u043e\u0439 \u043f\u0440\u0435\u0434\u043c\u0435\u0442\u043e\u0432 \u0440\u044f\u0434\u043e\u043c \u0441 \u0435\u0433\u043e \u043f\u043e\u0434\u0441\u043a\u0430\u0437\u043a\u043e\u0439", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="container_preview")
public final class ContainerPreview
extends HudModule {
    final BoolSetting shift = this.bool("shift", "\u0422\u043e\u043b\u044c\u043a\u043e \u0441 Shift", false);
    final BoolSetting compact = this.bool("compact", "\u0411\u0435\u0437 \u043f\u0443\u0441\u0442\u044b\u0445 \u0440\u044f\u0434\u043e\u0432", false);
}

