/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.TextSetting;

@ModuleInfo(id="chat_tabs", name="\u0423\u043b\u0443\u0447\u0448\u0435\u043d\u043d\u044b\u0439 \u0447\u0430\u0442", description="\u0412\u043a\u043b\u0430\u0434\u043a\u0438 \u043d\u0430\u0434 \u0447\u0430\u0442\u043e\u043c: \u0441\u0435\u0440\u0432\u0435\u0440, FabiClient, \u0434\u0440\u0443\u0437\u044c\u044f \u0438 \u0441\u0432\u043e\u0438 \u0444\u0438\u043b\u044c\u0442\u0440\u044b, \u043f\u043e\u0438\u0441\u043a, \u0441\u0432\u043e\u0440\u0430\u0447\u0438\u0432\u0430\u043d\u0438\u0435 \u043f\u043e\u0432\u0442\u043e\u0440\u043e\u0432 \u0438 \u0444\u0438\u043b\u044c\u0442\u0440 \u0441\u043f\u0430\u043c\u0430", category=HudCategory.CHAT, group=HudGroup.UTILITIES, capability="chat_tabs")
public final class ImprovedChat
extends HudModule {
    public static final String TABS = "tabs";
    public static final String MILLIDA = "millida";
    public static final String FRIENDS = "friends";
    public static final String SEARCH = "search";
    public static final String STACKING = "stacking";
    public static final String CUSTOM = "custom";
    public static final String HIDE = "hide";
    public static final int CUSTOM_LENGTH = 120;
    final BoolSetting tabs = this.bool("tabs", "\u041f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0442\u044c \u0432\u043a\u043b\u0430\u0434\u043a\u0438", true);
    final BoolSetting millida = this.bool("millida", "\u0412\u043a\u043b\u0430\u0434\u043a\u0430 FabiClient", true);
    final BoolSetting friends = this.bool("friends", "\u0412\u043a\u043b\u0430\u0434\u043a\u0438 \u0434\u0440\u0443\u0437\u0435\u0439", true);
    final BoolSetting search = this.bool("search", "\u041f\u043e\u0438\u0441\u043a", true);
    final BoolSetting stacking = this.bool("stacking", "\u0421\u0432\u043e\u0440\u0430\u0447\u0438\u0432\u0430\u0442\u044c \u043f\u043e\u0432\u0442\u043e\u0440\u044b", true);
    final TextSetting custom = this.text("custom", "\u0421\u0432\u043e\u0438 \u0432\u043a\u043b\u0430\u0434\u043a\u0438: \u0418\u043c\u044f=\u0441\u043b\u043e\u0432\u043e|\u0441\u043b\u043e\u0432\u043e", 120);
    final TextSetting hide = this.text("hide", "\u0421\u043a\u0440\u044b\u0432\u0430\u0442\u044c \u0441\u043e \u0441\u043b\u043e\u0432\u0430\u043c\u0438: \u0441\u043b\u043e\u0432\u043e|\u0441\u043b\u043e\u0432\u043e", 120);
}

