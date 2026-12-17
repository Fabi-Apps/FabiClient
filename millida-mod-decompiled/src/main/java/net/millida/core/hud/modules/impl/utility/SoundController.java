/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.IntSetting;

@ModuleInfo(id="sound_controller", name="\u0417\u0432\u0443\u043a\u0438", description="\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c \u043a\u0430\u0436\u0434\u043e\u0439 \u0433\u0440\u0443\u043f\u043f\u044b \u0437\u0432\u0443\u043a\u043e\u0432 \u043f\u043e\u0432\u0435\u0440\u0445 \u043d\u0430\u0441\u0442\u0440\u043e\u0435\u043a \u0438\u0433\u0440\u044b; \u043d\u043e\u0432\u044b\u0435 \u0437\u0432\u0443\u043a\u0438 \u0438\u0433\u0440\u0430\u044e\u0442 \u0441 \u043d\u0435\u0439 \u0441\u0440\u0430\u0437\u0443", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="sound_controller")
public final class SoundController
extends HudModule {
    final IntSetting music = this.volume("music", "\u041c\u0443\u0437\u044b\u043a\u0430");
    final IntSetting record = this.volume("record", "\u041f\u0440\u043e\u0438\u0433\u0440\u044b\u0432\u0430\u0442\u0435\u043b\u0438");
    final IntSetting weather = this.volume("weather", "\u041f\u043e\u0433\u043e\u0434\u0430");
    final IntSetting block = this.volume("block", "\u0411\u043b\u043e\u043a\u0438");
    final IntSetting hostile = this.volume("hostile", "\u0412\u0440\u0430\u0436\u0434\u0435\u0431\u043d\u044b\u0435 \u043c\u043e\u0431\u044b");
    final IntSetting neutral = this.volume("neutral", "\u041c\u0438\u0440\u043d\u044b\u0435 \u043c\u043e\u0431\u044b");
    final IntSetting player = this.volume("player", "\u0418\u0433\u0440\u043e\u043a\u0438");
    final IntSetting ambient = this.volume("ambient", "\u041e\u043a\u0440\u0443\u0436\u0435\u043d\u0438\u0435");
    final IntSetting voice = this.volume("voice", "\u0413\u043e\u043b\u043e\u0441 \u0438 \u0440\u0435\u0447\u044c");

    private IntSetting volume(String optionId, String label) {
        return this.slider(optionId, label, 0, 100, 5, 100, "%");
    }
}

