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

@ModuleInfo(id="streamer_mode", name="\u0420\u0435\u0436\u0438\u043c \u0441\u0442\u0440\u0438\u043c\u0435\u0440\u0430", description="\u041f\u0440\u044f\u0447\u0435\u0442 \u043d\u0438\u043a\u0438 \u0432 \u0447\u0430\u0442\u0435, \u0442\u0430\u0431\u0435, \u0441\u043a\u043e\u0440\u0431\u043e\u0440\u0434\u0435 \u0438 \u043d\u0430\u0434 \u0433\u043e\u043b\u043e\u0432\u0430\u043c\u0438, \u0430\u0434\u0440\u0435\u0441 \u0441\u0435\u0440\u0432\u0435\u0440\u0430 \u0438 \u043a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u044b \u0432 HUD", category=HudCategory.INFO, group=HudGroup.UTILITIES, capability="streamer_mode")
public final class StreamerMode
extends HudModule {
    static final int REPLACEMENT_LENGTH = 16;
    static final int MORE_NAMES_LENGTH = 64;
    final BoolSetting ownName = this.bool("ownName", "\u0421\u0432\u043e\u0439 \u043d\u0438\u043a \u043d\u0430\u0434 \u0433\u043e\u043b\u043e\u0432\u043e\u0439", true);
    final BoolSetting otherNames = this.bool("otherNames", "\u041d\u0438\u043a\u0438 \u0434\u0440\u0443\u0433\u0438\u0445 \u0438\u0433\u0440\u043e\u043a\u043e\u0432", false);
    final BoolSetting server = this.bool("server", "\u0410\u0434\u0440\u0435\u0441 \u0441\u0435\u0440\u0432\u0435\u0440\u0430", true);
    final BoolSetting coordinates = this.bool("coordinates", "\u041a\u043e\u043e\u0440\u0434\u0438\u043d\u0430\u0442\u044b \u0438 \u0442\u043e\u0447\u043a\u0430 \u0441\u043c\u0435\u0440\u0442\u0438", true);
    final BoolSetting target = this.bool("target", "\u041d\u0438\u043a \u0446\u0435\u043b\u0438 \u0432 HUD", false);
    final BoolSetting chatOwn = this.bool("chatOwn", "\u0421\u0432\u043e\u0439 \u043d\u0438\u043a \u0432 \u0447\u0430\u0442\u0435", true);
    final BoolSetting chatOthers = this.bool("chatOthers", "\u041d\u0438\u043a\u0438 \u0434\u0440\u0443\u0433\u0438\u0445 \u0432 \u0447\u0430\u0442\u0435", false);
    final BoolSetting scoreboardOwn = this.bool("scoreboardOwn", "\u0421\u0432\u043e\u0439 \u043d\u0438\u043a \u0432 \u0441\u043a\u043e\u0440\u0431\u043e\u0440\u0434\u0435", true);
    final BoolSetting scoreboardOthers = this.bool("scoreboardOthers", "\u041d\u0438\u043a\u0438 \u0434\u0440\u0443\u0433\u0438\u0445 \u0432 \u0441\u043a\u043e\u0440\u0431\u043e\u0440\u0434\u0435", false);
    final BoolSetting tabOwn = this.bool("tabOwn", "\u0421\u0432\u043e\u0439 \u043d\u0438\u043a \u0432 \u0442\u0430\u0431\u0435", true);
    final BoolSetting tabOthers = this.bool("tabOthers", "\u041d\u0438\u043a\u0438 \u0434\u0440\u0443\u0433\u0438\u0445 \u0432 \u0442\u0430\u0431\u0435", false);
    final BoolSetting titlesOwn = this.bool("titlesOwn", "\u0421\u0432\u043e\u0439 \u043d\u0438\u043a \u0432 \u0442\u0438\u0442\u0440\u0430\u0445 \u0438 \u0441\u0442\u0440\u043e\u043a\u0435 \u0434\u0435\u0439\u0441\u0442\u0432\u0438\u0439", true);
    final TextSetting replacement = this.text("replacement", "\u0427\u0435\u043c \u0437\u0430\u043c\u0435\u043d\u044f\u0442\u044c \u0441\u0432\u043e\u0439 \u043d\u0438\u043a", 16);
    final TextSetting moreOwnNames = this.text("moreOwnNames", "\u0415\u0449\u0451 \u0441\u0432\u043e\u0438 \u043d\u0438\u043a\u0438 \u0447\u0435\u0440\u0435\u0437 \u0437\u0430\u043f\u044f\u0442\u0443\u044e", 64);
}

