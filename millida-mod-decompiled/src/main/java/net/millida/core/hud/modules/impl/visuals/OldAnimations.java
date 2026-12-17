/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;

@ModuleInfo(id="old_animations", name="\u0410\u043d\u0438\u043c\u0430\u0446\u0438\u0438 1.7", description="\u0411\u043b\u043e\u043a \u043c\u0435\u0447\u043e\u043c, \u0443\u0434\u0430\u0440 \u0432\u043e \u0432\u0440\u0435\u043c\u044f \u0435\u0434\u044b \u0438 \u043b\u0443\u043a\u0430", category=HudCategory.VISUAL, group=HudGroup.VISUALS, capability="old_animations")
public final class OldAnimations
extends HudModule {
    final BoolSetting block = this.bool("block", "\u0411\u043b\u043e\u043a \u043c\u0435\u0447\u043e\u043c", true);
    final BoolSetting swing = this.bool("swing", "\u0412\u0437\u043c\u0430\u0445 \u0432\u043e \u0432\u0440\u0435\u043c\u044f \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u044f", true);
}

