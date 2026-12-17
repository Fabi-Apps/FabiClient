/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.view.Hub;

@ModuleInfo(id="milli", name="\u041c\u0438\u043b\u043b\u0438", description="\u041f\u043e\u043c\u043e\u0449\u043d\u0438\u0446\u0430 \u0438\u0437 \u043b\u0430\u0443\u043d\u0447\u0435\u0440\u0430: \u043f\u043e\u0434\u0441\u043a\u0430\u0436\u0435\u0442 \u0438 \u043d\u0430\u0441\u0442\u0440\u043e\u0438\u0442 \u043c\u043e\u0434\u0443\u043b\u0438, \u043d\u0438\u0447\u0435\u0433\u043e \u043d\u0435 \u043c\u0435\u043d\u044f\u0435\u0442 \u0431\u0435\u0437 \u00ab\u041f\u0440\u0438\u043c\u0435\u043d\u0438\u0442\u044c\u00bb", category=HudCategory.INFO, group=HudGroup.UTILITIES, enabled=true)
public final class MilliModule
extends HudModule {
    public static final String OPTION_SHOW = "show";
    public static final String OPTION_PEEK = "peek";
    public static final String OPTION_KEY = "key";
    public static final String OPTION_SIZE = "size";
    public static final String SIZE_SMALL = "small";
    public static final String SIZE_NORMAL = "normal";
    public static final String SIZE_BIG = "big";
    public static final String DEFAULT_KEY = KeyBinding.of("glfw", 89);
    final BoolSetting show = this.bool("show", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0432 \u043c\u0435\u043d\u044e \u0438 \u0445\u0430\u0431\u0435", true);
    final BoolSetting peek = this.bool("peek", "\u0412\u044b\u0433\u043b\u044f\u0434\u044b\u0432\u0430\u0442\u044c, \u043a\u043e\u0433\u0434\u0430 \u0441\u043f\u0440\u044f\u0442\u0430\u043d\u0430", true);
    final KeySetting key = this.key("key", "\u041a\u043b\u0430\u0432\u0438\u0448\u0430 \u0432 \u0438\u0433\u0440\u0435", DEFAULT_KEY);
    final ChoiceSetting size = this.choice("size", "\u0420\u0430\u0437\u043c\u0435\u0440", "normal", "small", "\u041c\u0430\u043b\u0435\u043d\u044c\u043a\u0430\u044f", "normal", "\u041e\u0431\u044b\u0447\u043d\u0430\u044f", "big", "\u0411\u043e\u043b\u044c\u0448\u0430\u044f");

    @Override
    public boolean bindable() {
        return false;
    }

    @Override
    public void keyPressed(String optionId) {
        if (OPTION_KEY.equals(optionId)) {
            Hub.openMilli();
        }
    }
}

