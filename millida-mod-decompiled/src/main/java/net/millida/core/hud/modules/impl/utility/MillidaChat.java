/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.utility;

import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;

@ModuleInfo(id="millida_chat", name="\u0427\u0430\u0442 FabiClient", description="\u041e\u0431\u0449\u0438\u0439 \u0447\u0430\u0442 \u0438\u0433\u0440\u043e\u043a\u043e\u0432 FabiClient: $\u0442\u0435\u043a\u0441\u0442, .irc toggle, .help", category=HudCategory.CHAT, group=HudGroup.UTILITIES, enabled=false)
public final class MillidaChat
extends HudModule {
    @Override
    public boolean bindable() {
        return false;
    }
}

