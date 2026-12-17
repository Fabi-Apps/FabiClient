/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="first_person_body", name="\u0422\u0435\u043b\u043e \u0432 1-\u043c \u043b\u0438\u0446\u0435", description="\u0412\u0438\u0434\u043d\u043e \u0441\u0432\u043e\u0451 \u0442\u0435\u043b\u043e \u0438 \u043d\u043e\u0433\u0438 \u043f\u0440\u0438 \u0432\u0437\u0433\u043b\u044f\u0434\u0435 \u0432\u043d\u0438\u0437", category=HudCategory.CAMERA, group=HudGroup.VISUALS, capability="visual.body_view")
public final class FirstPersonBody
extends HudModule {
    final BoolSetting vanillaHands = this.bool("vanilla_hands", "\u0412\u0430\u043d\u0438\u043b\u044c\u043d\u044b\u0435 \u0440\u0443\u043a\u0438", false);
    final IntSetting offset = this.slider("offset", "\u0421\u0434\u0432\u0438\u0433 \u0442\u0435\u043b\u0430", -20, 20, 1, 0, "");
    final BoolSetting vehicles = this.bool("vehicles", "\u0412 \u0442\u0440\u0430\u043d\u0441\u043f\u043e\u0440\u0442\u0435", true);

    public FirstPersonBody() {
        this.vanillaHands.visibleWhen(HudHooks.whenProvided("visual.body_arms"));
    }
}

